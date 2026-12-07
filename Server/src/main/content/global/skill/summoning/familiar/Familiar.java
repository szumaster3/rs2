package content.global.skill.summoning.familiar;

import content.global.skill.summoning.SummoningPouch;
import content.global.skill.summoning.SummoningScroll;
import content.global.skill.summoning.pets.Pet;
import core.cache.def.impl.NPCDefinition;
import core.game.interaction.MovementPulse;
import core.game.node.entity.Entity;
import core.game.node.entity.combat.BattleState;
import core.game.node.entity.combat.CombatPulse;
import core.game.node.entity.combat.CombatStyle;
import core.game.node.entity.combat.DeathTask;
import core.game.node.entity.combat.ImpactHandler;
import core.game.node.entity.combat.CombatSwingHandler;
import core.game.node.entity.combat.equipment.WeaponInterface;
import core.game.node.entity.impl.Projectile;
import core.game.node.entity.impl.PulseType;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.node.entity.skill.SkillBonus;
import core.game.node.entity.skill.Skills;
import core.game.node.item.Item;
import core.game.system.task.Pulse;
import core.game.world.GameWorld;
import core.game.world.map.Location;
import core.game.world.map.RegionManager;
import core.game.world.map.path.Pathfinder;
import core.game.world.map.zone.ZoneRestriction;
import core.game.world.update.flag.context.Animation;
import core.game.world.update.flag.context.Graphics;
import core.plugin.Plugin;
import core.tools.Log;
import core.tools.RandomFunction;
import shared.consts.Animations;
import shared.consts.Sounds;
import shared.consts.Vars;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import static core.api.ContentAPIKt.*;

/**
 * Represents a familiar.
 * @author Emperor, Player Name
 */
public abstract class Familiar extends NPC implements Plugin<Object> {

    /**
     * The constant small summon graphics.
     */
    protected static final Graphics SMALL_SUMMON_GRAPHICS = Graphics.create(shared.consts.Graphics.LORE_SUMMON_SPOT_1_1314);
    /**
     * The constant large summon graphics.
     */
    protected static final Graphics LARGE_SUMMON_GRAPHICS = Graphics.create(shared.consts.Graphics.LORE_SUMMON_SPOT_2_1315);
    /**
     * The constant special animation.
     */
    protected static final Animation SPECIAL_ANIMATION = Animation.create(Animations.LORE_HUMAN_ANIMAL_SPECIAL_7660);
    /**
     * The constant special graphics.
     */
    protected static final Graphics SPECIAL_GRAPHICS = Graphics.create(shared.consts.Graphics.LORE_HUMAN_ANIMAL_SPECIAL_SPOT_1316);

    /**
     * The Owner.
     */
    protected Player owner;
    /**
     * The Ticks.
     */
    protected int ticks;
    /**
     * The Maximum ticks.
     */
    protected int maximumTicks;
    /**
     * The Special points.
     */
    protected int specialPoints = 60;
    private int specialRechargeTicks;
    private final int pouchId;
    private final int specialCost;
    private final SummoningPouch pouch;
    private CombatSwingHandler combatHandler;
    /**
     * The Combat familiar.
     */
    protected boolean combatFamiliar;
    /**
     * The Charged.
     */
    protected boolean charged;
    /**
     * The Boosts.
     */
    protected List<SkillBonus> boosts = new ArrayList<>(20);
    private final int attackStyle;
    private final double pointsPerTick;
    private double fracDrain = 0.0;
    private boolean firstCall = true;

    /**
     * Instantiates a new Familiar.
     *
     * @param owner       the owner
     * @param id          the id
     * @param ticks       the ticks
     * @param pouchId     the pouch id
     * @param specialCost the special cost
     * @param attackStyle the attack style
     */
    public Familiar(Player owner, int id, int ticks, int pouchId, int specialCost, final int attackStyle) {
        super(id, null);
        this.owner = owner;
        this.maximumTicks = ticks;
        this.ticks = ticks;
        this.pouchId = pouchId;
        this.pouch = SummoningPouch.get(pouchId);
        this.specialCost = specialCost;
        NPCDefinition combatDefinition = NPCDefinition.forId(getOriginalId() + 1);
        this.combatFamiliar = combatDefinition.getName().equals(getName()) && combatDefinition.hasAttackOption();
        this.attackStyle = attackStyle;

        if (pouchId == -1) {
            this.pointsPerTick = 0.0;
        } else {
            int drain = pouch.getRequiredLevel() - pouch.getSummonCost() + 1;
            this.pointsPerTick = (double) drain / maximumTicks;
        }
    }

    /**
     * Instantiates a new Familiar.
     *
     * @param owner       the owner
     * @param id          the id
     * @param ticks       the ticks
     * @param pouchId     the pouch id
     * @param specialCost the special cost
     */
    public Familiar(Player owner, int id, int ticks, int pouchId, int specialCost) {
        this(owner, id, ticks, pouchId, specialCost, WeaponInterface.STYLE_DEFENSIVE);
    }

    /**
     * Init.
     *
     * @param loc  the loc
     * @param call the call
     */
    public void init(Location loc, boolean call) {
        location = loc;
        if (location == null) {
            location = owner.getLocation();
            setInvisible(true);
        }
        super.init();
        startFollowing();
        // Attach the native follower interface before its varp-transmit hooks run.
        owner.getInterfaceManager().openInfoBars();
        sendConfiguration();
        if (call) {
            call();
        }
        if (getZoneMonitor().isInZone("Wilderness")) {
            transform();
        }
    }

    @Override
    public void init() {
        init(getSpawnLocation(), true);
    }

    @Override
    public void handleTickActions() {
        ticks--;
        fracDrain += pointsPerTick;
        if (fracDrain > 1.0 && ticks > 0) {
            fracDrain -= 1.0;
            owner.getSkills().updateLevel(Skills.SUMMONING, -1, 0);
        }
        if (ticks > 0 && ++specialRechargeTicks >= 50) {
            specialRechargeTicks = 0;
            updateSpecialPoints(-15);
        }
        if (ticks % 50 == 0) {
            if (!getText().isEmpty()) {
                super.sendChat(getText());
            }
        }
        sendTimeRemaining();
        switch (ticks) {
            case 100:
                owner.getPacketDispatch().sendMessage("<col=ff0000>You have 1 minute before your familiar vanishes.");
                break;
            case 50:
                owner.getPacketDispatch().sendMessage("<col=ff0000>You have 30 seconds before your familiar vanishes.");
                break;
            case 0:
                if (isBurdenBeast() && !((BurdenBeast) this).getContainer().isEmpty()) {
                    owner.getPacketDispatch().sendMessage("<col=ff0000>Your familiar has dropped all the items it was holding.");
                } else {
                    owner.getPacketDispatch().sendMessage("<col=ff0000>Your familiar has vanished.");
                }
                dismiss();
                return;
        }
        CombatPulse combat = owner.getProperties().getCombatPulse();
        if (!isInvisible() && !getProperties().getCombatPulse().isAttacking() && (combat.isAttacking() || owner.inCombat())) {
            Entity victim = combat.getVictim();
            if (victim == null) {
                victim = owner.getAttribute("combat-attacker");
            }
            if (combat.getVictim() != this && victim != null && !victim.isInvisible() && getProperties().isMultiZone() && owner.getProperties().isMultiZone() && isCombatFamiliar() && !isBurdenBeast() && !isPeacefulFamiliar()) {
                getProperties().getCombatPulse().attack(victim);
            }
        }
        if ((!isInvisible() && owner.getLocation().getDistance(getLocation()) > 12) || (isInvisible() && ticks % 25 == 0)) {
            if (!call()) {
                setInvisible(true);
            }
        } else if (!getPulseManager().hasPulseRunning()) {
            startFollowing();
        }
        handleFamiliarTick();
    }

    @Override
    public boolean isAttackable(Entity entity, CombatStyle style, boolean message) {
        if (entity == owner) {
            if (message) {
                owner.getPacketDispatch().sendMessage("You can't just betray your own familiar like that!");
            }
            return false;
        }
        if (entity instanceof Player) {
            if (!owner.isAttackable(entity, style, message)) {
                return false;
            }
        }
        if (!getProperties().isMultiZone()) {
            if (entity instanceof Player && !((Player) entity).getProperties().isMultiZone()) {
                if (message) {
                    ((Player) entity).getPacketDispatch().sendMessage("You have to be in multicombat to attack a player's familiar.");
                }
                return false;
            }
            if (entity instanceof Player) {
                if (message) {
                    ((Player) entity).getPacketDispatch().sendMessage("This familiar is not in the a multicombat zone.");
                }
            }
            return false;
        }
        if (entity instanceof Player) {
            if (!((Player) entity).getSkullManager().isWilderness()) {
                if (message) {
                    ((Player) entity).getPacketDispatch().sendMessage("You have to be in the wilderness to attack a player's familiar.");
                }
                return false;
            }
            if (!owner.getSkullManager().isWilderness()) {
                if (message) {
                    ((Player) entity).getPacketDispatch().sendMessage("This familiar's owner is not in the wilderness.");
                }
                return false;
            }
        }
        return super.isAttackable(entity, style, message);
    }

    @Override
    public void onRegionInactivity() {
        call();
    }

    @Override
    public CombatSwingHandler getSwingHandler(boolean swing) {
        if (combatHandler != null) {
            return combatHandler;
        }
        return super.getSwingHandler(swing);
    }

    /**
     * Construct familiar.
     *
     * @param owner the owner
     * @param id    the id
     * @return the familiar
     */
    public abstract Familiar construct(Player owner, int id);

    /**
     * Special move boolean.
     *
     * @param special the special
     * @return the boolean
     */
    protected abstract boolean specialMove(FamiliarSpecial special);

    /**
     * Handle familiar tick.
     */
    protected void handleFamiliarTick() {
    }

    /**
     * Configure familiar.
     */
    protected void configureFamiliar() {

    }

    /**
     * Gets text.
     *
     * @return the text
     */
    protected String getText() {
        return "";
    }

    /**
     * Transform.
     */
    public void transform() {
        if (isCombatFamiliar()) {
            transform(getOriginalId() + 1);
        }
    }

    /**
     * Refresh timer.
     */
    public void refreshTimer() {
        ticks = maximumTicks;
    }

    /**
     * Sends the remaining time to the client by setting appropriate varbits.
     */
    private void sendTimeRemaining() {
        int minutes = ticks / 100;
        int centiminutes = ticks % 100;
        setVarbit(owner, Vars.VARBIT_FOLLOWER_TIME_MINUTES_4534, minutes);
        setVarbit(owner, Vars.VARBIT_FOLLOWER_TIME_HALF_MINUTE_4290, centiminutes > 49 ? 1 : 0);
    }

    /**
     * Execute the special move of the familiar.
     */
    public boolean executeSpecialMove(FamiliarSpecial special) {
        if (!isCurrentFamiliar() || special.getNode() == this) {
            return false;
        }
        if (specialCost > specialPoints) {
            owner.getPacketDispatch().sendMessage("Your familiar does not have enough special move points left.");
            return false;
        }
        SummoningScroll scroll = SummoningScroll.forPouch(pouchId);
        if (scroll == null) {
            owner.getPacketDispatch().sendMessage("Invalid scroll for pouch " + pouchId + " - report!");
            return false;
        }
        if (!owner.getInventory().contains(scroll.getItemId(), 1)) {
            owner.getPacketDispatch().sendMessage("You do not have enough scrolls left to do this special move.");
            return false;
        }
        if (isInvisible() || !owner.getLocation().withinDistance(getLocation(), 15)) {
            owner.getPacketDispatch().sendMessage("Your familiar is too far away to use that scroll, or it cannot see you.");
            return false;
        }
        if (specialMove(special)) {
            setAttribute("special-delay", GameWorld.getTicks() + 3);
            owner.getInventory().remove(new Item(scroll.getItemId(), 1));
            playAudio(owner, Sounds.SPELL_4161);
            visualizeSpecialMove();
            updateSpecialPoints(specialCost);
            owner.getSkills().addExperience(Skills.SUMMONING, scroll.getXp(), true);
            return true;
        }
        return false;
    }

    /**
     * Checks whether this is still the owner's active familiar.
     */
    public boolean isCurrentFamiliar() {
        return owner != null && owner.isActive() && !DeathTask.isDead(owner)
                && isActive() && ticks > 0 && !DeathTask.isDead(this)
                && owner.getFamiliarManager().getFamiliar() == this;
    }

    /**
     * Visualize special move.
     */
    public void visualizeSpecialMove() {
        owner.visualize(Animation.create(Animations.LORE_HUMAN_ANIMAL_SPECIAL_7660), Graphics.create(shared.consts.Graphics.LORE_HUMAN_ANIMAL_SPECIAL_SPOT_1316));
    }

    /**
     * Send familiar hit.
     *
     * @param target   the target
     * @param maxHit   the max hit
     * @param graphics the graphics
     */
    public void sendFamiliarHit(final Entity target, final int maxHit, final Graphics graphics) {
        sendFamiliarHit(target, maxHit, graphics, getCombatStyle(), null);
    }

    /**
     * Schedules a style-specific familiar hit and an optional effect on a successful hit.
     */
    public void sendFamiliarHit(final Entity target, final int maxHit, final Graphics graphics,
                                final CombatStyle style, final IntConsumer onHit) {
        final int ticks = 2 + (int) Math.floor(getLocation().getDistance(target.getLocation()) * 0.5);
        final Location origin = Location.create(getLocation());
        getProperties().getCombatPulse().setNextAttack(4);
        GameWorld.getPulser().submit(new Pulse(ticks, this, target) {
            @Override
            public boolean pulse() {
                if (!canResolveSpecialTarget(target, origin, style)) {
                    return true;
                }
                BattleState state = new BattleState(Familiar.this, target);
                state.setStyle(style);
                int hit = 0;
                if (style.getSwingHandler().isAccurateImpact(Familiar.this, target)) {
                    hit = RandomFunction.randomize(maxHit + 1);
                }
                state.setEstimatedHit(hit);
                ImpactHandler.Impact impact = target.getImpactHandler().handleImpact(Familiar.this, hit, style, state);
                if (impact != null && impact.getAmount() > 0 && !DeathTask.isDead(target) && onHit != null) {
                    onHit.accept(impact.getAmount());
                }
                if (graphics != null) {
                    target.graphics(graphics);
                }
                return true;
            }
        });
    }

    /**
     * Checks that a delayed special move still has a valid familiar and target.
     */
    public boolean canResolveSpecialTarget(Entity target, Location origin, CombatStyle style) {
        return isCurrentFamiliar() && !isInvisible() && target != null && target != this && target != owner
                && target.isActive() && !target.isInvisible() && !DeathTask.isDead(target)
                && target.getLocation().withinDistance(origin, 15)
                && target.getLocation().withinDistance(owner.getLocation(), 15)
                && target.isAttackable(owner, style, false);
    }

    /**
     * Projectile.
     *
     * @param target       the target
     * @param projectileId the projectile id
     */
    public void projectile(final Entity target, final int projectileId) {
        Projectile.magic(this, target, projectileId, 40, 36, 51, 10).send();
    }

    /**
     * Send familiar hit.
     *
     * @param target the target
     * @param maxHit the max hit
     */
    public void sendFamiliarHit(final Entity target, final int maxHit) {
        sendFamiliarHit(target, maxHit, null);
    }

    /**
     * Can attack boolean.
     *
     * @param target  the target
     * @param message the message
     * @return the boolean
     */
    public boolean canAttack(Entity target, boolean message) {
        if (target == null || target == this || target == owner || !isCurrentFamiliar()
                || !target.isActive() || DeathTask.isDead(target) || target.isInvisible()) {
            return false;
        }
        if (!target.isAttackable(owner, owner.getProperties().getCombatPulse().getStyle(), message)) {
            return false;
        }
        if (!target.getLocation().withinDistance(getLocation(), 8)) {
            if (message) {
                owner.getPacketDispatch().sendMessage("That target is too far.");
            }
            return false;
        }
        if (target.getLocks().isInteractionLocked() || !target.isAttackable(this, CombatStyle.MAGIC, message)) {
            return false;
        }
        return isCombatFamiliar();
    }

    @Override
    public boolean canAttack(Entity target) {
        return canAttack(target, true);
    }

    /**
     * Can combat special boolean.
     *
     * @param target  the target
     * @param message the message
     * @return the boolean
     */
    public boolean canCombatSpecial(Entity target, boolean message) {
        if (!canAttack(target, message)) {
            return false;
        }
        if (!isOwnerAttackable()) {
            return false;
        }
        if (getAttribute("special-delay", 0) > GameWorld.getTicks()) {
            return false;
        }
        return true;
    }

    /**
     * Can combat special boolean.
     *
     * @param target the target
     * @return the boolean
     */
    public boolean canCombatSpecial(Entity target) {
        return canCombatSpecial(target, true);
    }

    /**
     * Is owner attackable boolean.
     *
     * @return the boolean
     */
    public boolean isOwnerAttackable() {
        if (!owner.getProperties().getCombatPulse().isAttacking() && !owner.inCombat() && !getProperties().getCombatPulse().isAttacking()) {
            owner.getPacketDispatch().sendMessage("Your familiar cannot fight whilst you are not in combat.");
            return false;
        }
        return true;
    }

    /**
     * Gets combat style.
     *
     * @return the combat style
     */
    public CombatStyle getCombatStyle() {
        return CombatStyle.MAGIC;
    }

    /**
     * Adjust player battle.
     *
     * @param state the state
     */
    public void adjustPlayerBattle(final BattleState state) {

    }

    /**
     * Start following.
     */
    public void startFollowing() {
        getPulseManager().run(new MovementPulse(this, owner, Pathfinder.DIRECT) {
            @Override
            public boolean pulse() {
                return false;
            }
        }, PulseType.STANDARD);
        face(owner);
    }

    @Override
    public void finalizeDeath(Entity killer) {
        dismiss();
    }

    /**
     * Is combat familiar boolean.
     *
     * @return the boolean
     */
    public boolean isCombatFamiliar() {
        return combatFamiliar;
    }

    /**
     * Send configuration.
     */
    public void sendConfiguration() {
        setVarp(owner, Vars.VARP_FOLLOWER_ITEM_448, getPouchId());
        setVarp(owner, Vars.VARP_FOLLOWER_NPC_1174, getOriginalId());
        setVarp(owner, Vars.VARP_FOLLOWER_DETAILS_1175, specialCost << 23);
        sendTimeRemaining();
        updateSpecialPoints(0);
    }

    /**
     * Call boolean.
     *
     * @return the boolean
     */
    public boolean call() {
        Location destination = getSpawnLocation();
        if (destination == null) {

            return false;
        }
        setInvisible(owner.getZoneMonitor().isRestricted(ZoneRestriction.FOLLOWERS) && !owner.getLocks().isLocked("enable_summoning"));
        if (isInvisible()) return true;
        getProperties().setTeleportLocation(destination);
        if (!(this instanceof Pet)) {
            if (firstCall) {

                playAudio(owner, Sounds.SUMMON_NPC_188);
                firstCall = false;
            } else {
                playAudio(owner, Sounds.SUMMON_NPC_188);
            }
            if (size() > 1) {
                graphics(LARGE_SUMMON_GRAPHICS);
            } else {
                graphics(SMALL_SUMMON_GRAPHICS);
            }
        }
        if (getProperties().getCombatPulse().isAttacking()) {
            startFollowing();
        } else {
            face(owner);
        }
        if (!isRenderable() && owner.isActive()) {

            getWalkingQueue().update();
            getUpdateMasks().prepare(this);
        }
        return true;
    }

    /**
     * Gets spawn location.
     *
     * @return the spawn location
     */
    public Location getSpawnLocation() {
        return RegionManager.getSpawnLocation(owner, this);
    }

    /**
     * Dismiss.
     */
    public void dismiss() {
        clear();
        getPulseManager().clear();
        // Do not close logical slot 7 (Objective). Reset the native follower tab instead.
        owner.getInterfaceManager().closeFollowerDetails();
        owner.getFamiliarManager().setFamiliar(null);
        setVarp(owner, Vars.VARP_FOLLOWER_ITEM_448, -1);
        setVarp(owner, Vars.VARP_FOLLOWER_TIME_REMAINING_1176, 0);
        setVarp(owner, Vars.VARP_FOLLOWER_DETAILS_1175, 182986);
        setVarp(owner, Vars.VARP_FOLLOWER_SPECIAL_POINTS_1177, 0);
        setVarp(owner, Vars.VARP_FOLLOWER_NPC_1174, -1);
        owner.getAppearance().sync();
        owner.getInterfaceManager().setViewedTab(3);
    }

    /**
     * Update special points.
     *
     * @param diff the diff
     */
    public void updateSpecialPoints(int diff) {
        specialPoints -= diff;
        if (specialPoints > 60) {
            specialPoints = 60;
        }
        setVarp(owner, Vars.VARP_FOLLOWER_SPECIAL_POINTS_1177, specialPoints);
    }

    @Override
    public Plugin<Object> newInstance(Object arg) throws Throwable {
        for (int id : getIds()) {
            if (FamiliarManager.getFamiliars().containsKey(id)) {
                log(this.getClass(), Log.ERR, "Familiar " + id + " was already registered!");
                return null;
            }
            FamiliarManager.getFamiliars().put(id, this);
        }
        configureFamiliar();
        return this;
    }

    @Override
    public Object fireEvent(String identifier, Object... args) {
        return null;
    }

    /**
     * Is charged boolean.
     *
     * @return the boolean
     */
    public boolean isCharged() {
        if (charged) {
            owner.getPacketDispatch().sendMessage("Your familiar is already charging its attack!");
            return true;
        }
        return false;
    }

    /**
     * Gets boost.
     *
     * @param skill the skill
     * @return the boost
     */
    public int getBoost(int skill) {
        SkillBonus bonus = null;
        for (SkillBonus b : boosts) {
            if (b.getSkillId() == skill) {
                bonus = b;
                break;
            }
        }
        if (bonus == null) {
            return 0;
        }
        return (int) bonus.getBonus();
    }

    /**
     * Charge.
     */
    public void charge() {
        setCharged(true);
    }

    /**
     * Sets charged.
     *
     * @param charged the charged
     */
    public void setCharged(boolean charged) {
        this.charged = charged;
    }

    /**
     * Is burden beast boolean.
     *
     * @return the boolean
     */
    public boolean isBurdenBeast() {
        return false;
    }

    /**
     * Is peaceful familiar boolean.
     *
     * @return the boolean
     */
    public boolean isPeacefulFamiliar() {
        return pouch.getPeaceful();
    }

    /**
     * Get ids int [ ].
     *
     * @return the int [ ]
     */
    public abstract int[] getIds();

    /**
     * Gets pouch id.
     *
     * @return the pouch id
     */
    public int getPouchId() {
        return pouchId;
    }

    /**
     * Gets owner.
     *
     * @return the owner
     */
    public Player getOwner() {
        return owner;
    }

    /**
     * Sets owner.
     *
     * @param owner the owner
     */
    public void setOwner(Player owner) {
        this.owner = owner;
    }

    /**
     * Gets combat handler.
     *
     * @return the combat handler
     */
    public CombatSwingHandler getCombatHandler() {
        return combatHandler;
    }

    /**
     * Sets combat handler.
     *
     * @param combatHandler the combat handler
     */
    public void setCombatHandler(CombatSwingHandler combatHandler) {
        this.combatHandler = combatHandler;
    }

    /**
     * Gets view animation.
     *
     * @return the view animation
     */
    public Animation getViewAnimation() {
        return null;
    }

    /**
     * Gets attack style.
     *
     * @return the attack style
     */
    public int getAttackStyle() {
        return attackStyle;
    }

    /**
     * Gets ticks.
     *
     * @return the ticks
     */
    public int getTicks() {
        return ticks;
    }

    /**
     * Gets special points.
     *
     * @return the special points
     */
    public int getSpecialPoints() {
        return specialPoints;
    }
}
