package core.game.node.entity.npc;

import content.global.skill.magic.spells.ModernSpells;
import content.data.GameAttributes;
import content.global.skill.slayer.Tasks;
import content.global.skill.summoning.familiar.Familiar;
import core.api.utils.PlayerStatsCounter;
import core.api.utils.Vector;
import core.cache.def.impl.NPCDefinition;
import core.game.dialogue.Dialogue;
import core.game.dialogue.DialogueInterpreter;
import core.game.event.NPCKillEvent;
import core.game.interaction.InteractPlugin;
import core.game.interaction.MovementPulse;
import core.game.node.entity.Entity;
import core.game.node.entity.combat.BattleState;
import core.game.node.entity.combat.CombatStyle;
import core.game.node.entity.combat.CombatSwingHandler;
import core.game.node.entity.combat.DeathTask;
import core.game.node.entity.combat.equipment.WeaponInterface;
import core.game.node.entity.combat.spell.CombatSpell;
import core.game.node.entity.combat.spell.DefaultCombatSpell;
import core.game.node.entity.npc.agg.AggressiveBehavior;
import core.game.node.entity.npc.agg.AggressiveHandler;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.SpellBookManager;
import core.game.node.entity.player.link.audio.Audio;
import core.game.node.entity.skill.Skills;
import core.game.shops.Shops;
import core.game.system.config.NPCConfigParser;
import core.game.world.GameWorld;
import core.game.world.map.Direction;
import core.game.world.map.Location;
import core.game.world.map.RegionManager;
import core.game.world.map.path.Pathfinder;
import core.game.world.map.path.EntityCollision;
import core.game.world.repository.Repository;
import core.game.world.update.flag.EFlagType;
import core.game.world.update.flag.EntityFlag;
import core.game.world.update.flag.EntityFlags;
import core.game.world.update.flag.context.Animation;
import core.game.world.update.flag.context.Graphics;
import core.tools.RandomFunction;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a non-player character.
 *
 * @author Emperor
 */
public class NPC extends Entity {
    private int id;
    private final int originalId;
    private NPCDefinition definition;
    private boolean walks;
    private boolean aggressive;
    private boolean respawn = true;
    /**
     * The Movement path.
     */
    protected Location[] movementPath;
    /**
     * The Walk radius.
     */
    protected int walkRadius = 11;
    /**
     * The Movement index.
     */
    protected int movementIndex;
    private int respawnTick = -1;
    /**
     * The Path bound movement.
     */
    protected boolean pathBoundMovement;
    /**
     * The Dialogue player.
     */
    protected Player dialoguePlayer;
    private NPC morphOwner;
    private InteractionContext interactionContext;

    // A respawn reuses the NPC object. Pending actions must retain the original life.
    public final class InteractionContext {
        private Set<DialogueInterpreter> dialogue;

        public boolean isValid() {
            return this == interactionContext && canInteract();
        }

        public void attach(DialogueInterpreter interpreter) {
            if (dialogue == null) dialogue = new HashSet<>();
            dialogue.add(interpreter);
        }

        public void detach(DialogueInterpreter interpreter) {
            if (dialogue != null) dialogue.remove(interpreter);
        }

        private void closeDialogue() {
            if (dialogue == null) return;
            // Close callbacks can unregister or replace other dialogues.
            for (DialogueInterpreter interpreter : List.copyOf(dialogue)) {
                interpreter.closeIfInvalid();
            }
        }
    }

    public InteractionContext getInteractionContext() {
        if (morphOwner != null) return morphOwner.getInteractionContext();
        if (interactionContext == null) interactionContext = new InteractionContext();
        return interactionContext;
    }

    public boolean canInteract() {
        if (morphOwner != null) return morphOwner.canInteract();
        // Non-combat NPCs may have zero base HP from initConfig().
        return isActive() && !isRespawning && !DeathTask.isDead(this)
                && (getSkills().getLifepoints() > 0 || getSkills().getMaximumLifepoints() == 0);
    }

    public void resetInteractionContext() {
        InteractionContext previous = interactionContext;
        interactionContext = null;
        if (previous != null) previous.closeDialogue();
    }
    /**
     * The Aggressive handler.
     */
    protected AggressiveHandler aggressiveHandler;
    /**
     * The Next walk.
     */
    protected int nextWalk;
    private static final int DEFAULT_COMBAT_RANGE = 7;
    private static final int SPAWN_RETURN_RETRY_TICKS = 5;
    private static final int SPAWN_RETURN_STUCK_TICKS = 500;
    private Integer combatRange;
    private int nextSpawnReturn;
    private NPC[] children;
    private double slayerExperience;
    private Tasks task;
    private boolean neverWalks;
    @SuppressWarnings("unchecked")
    private List<String> forceTalk;
    /**
     * The Behavior.
     */
    public NPCBehavior behavior;

    /**
     * Behavior used for the current collision registration.
     */
    private NPCBehavior collisionBehavior;

    /**
     * Optional per-NPC collision profile overriding its behavior.
     */
    private NpcCollision collisionOverride;
    /**
     * The Is respawning.
     */
    public boolean isRespawning = false;

    /**
     * Instantiates a new Npc.
     *
     * @param id the id
     */
    public NPC(int id) {
        this(id, null);
    }

    /**
     * Instantiates a new Npc.
     *
     * @param id        the id
     * @param location  the location
     * @param direction the direction
     */
    protected NPC(int id, Location location, Direction direction) {
        super(NPCDefinition.forId(id).getName(), location);
        this.id = id;
        this.originalId = id;
        this.definition = NPCDefinition.forId(id);
        super.size = definition.size;
        super.direction = direction;
        super.interactPlugin = new InteractPlugin(this);
        this.behavior = NPCBehavior.forId(id);
    }

    /**
     * Instantiates a new Npc.
     *
     * @param id       the id
     * @param location the location
     */
    public NPC(int id, Location location) {
        this(id, location, Direction.SOUTH);
    }

    /**
     * Create npc.
     *
     * @param id        the id
     * @param location  the location
     * @param direction the direction
     * @param objects   the objects
     * @return the npc
     */
    public static NPC create(int id, Location location, Direction direction, Object... objects) {
        NPC n = AbstractNPC.forId(id);

        if (n != null) {
            n = ((AbstractNPC) n).construct(id, location, objects);
        }
        if (n == null) {
            n = new NPC(id, location, direction);
        }
        return n;
    }

    /**
     * Create npc.
     *
     * @param id       the id
     * @param location the location
     * @param objects  the objects
     * @return the npc
     */
    public static NPC create(int id, Location location, Object... objects) {
        return create(id, location, Direction.SOUTH, objects);
    }

    @Override
    public void init() {
        super.init();
        getProperties().setSpawnLocation(getLocation());
        initConfig();
        Repository.getNpcs().add(this);
        RegionManager.move(this);
        interactPlugin.setDefault();
        configure();
        setDefaultBehavior();
        refreshMorphChildren();
        behavior.onCreation(this);
        if (combatRange == null) {
            combatRange = walkRadius > 0 && walkRadius <= 20 ? DEFAULT_COMBAT_RANGE : 0;
        }
        refreshCollision();
        // FIXME: hack around MovementPulse's constructor getting run while behavior is null when behavior is set between NPC constructor and init.
        // FIXME: Commented out as a fix. most npcs were not being able to attack with range/magic due to setting the combat pulse.
        // getProperties().setCombatPulse(new CombatPulse(this));
    }

    @Override
    public void clear() {
        MovementPulse returnPulse = getAttribute("return-to-spawn-pulse");
        if (returnPulse != null) returnPulse.stop();
        nextSpawnReturn = 0;
        super.clear();
        EntityCollision.unregister(this);
        collisionBehavior = null;
        Repository.removeRenderableNPC(this);
        Repository.getNpcs().remove(this);
        getViewport().setCurrentPlane(null);
        behavior.onRemoval(this);
        // getViewport().setRegion(null);
    }

    /**
     * Whether this NPC has any movement-blocking rule.
     */
    public boolean blocksMovement() {
        return blocksPlayers() || blocksNpcs();
    }

    /**
     * Whether this NPC blocks players.
     */
    public boolean blocksPlayers() {
        NpcCollision mode = getCollisionMode();
        return mode != null ? mode.getBlockPlayers() : behavior.getBlockPlayers();
    }

    /**
     * Whether this NPC blocks other NPCs.
     */
    public boolean blocksNpcs() {
        NpcCollision mode = getCollisionMode();
        return mode != null ? mode.getBlockNpcs() : behavior.getBlockNpcs();
    }

    /**
     * Whether this NPC blocks the specified mover, accounting for player-visible morphs.
     */
    public boolean blocksMovement(Entity mover) {
        if (mover instanceof Player) {
            Player player = (Player) mover;
            return blocksPlayers() && !isHidden(player) && definition.getVisibleMorphId(player) != -1;
        }
        return blocksNpcs();
    }

    /**
     * Whether this NPC blocks projectiles crossing its occupied tiles.
     */
    public boolean blocksLineOfSight() {
        NpcCollision mode = getCollisionMode();
        return mode != null ? mode.getBlockLineOfSight() : behavior.getBlockLineOfSight();
    }

    /**
     * Gets the effective collision profile, or null for individual behavior rules.
     */
    public NpcCollision getCollisionMode() {
        return collisionOverride != null ? collisionOverride : behavior.getCollisionMode();
    }

    /**
     * Overrides collision rules for this NPC. A null value restores behavior defaults.
     */
    public void setCollisionMode(NpcCollision mode) {
        collisionOverride = mode;
        refreshCollision();
    }

    /**
     * Whether player occupancy blocks this NPC's normal movement.
     */
    public boolean isBlockedByPlayers() {
        NpcCollision mode = getCollisionMode();
        return mode != null ? mode.getBlockedByPlayers() : behavior.getBlockedByPlayers();
    }

    /**
     * Whether blocking NPCs prevent this NPC's normal movement.
     */
    public boolean isBlockedByNpcs() {
        NpcCollision mode = getCollisionMode();
        return mode != null ? mode.getBlockedByNpcs() : behavior.getBlockedByNpcs();
    }

    /**
     * Refreshes collision registration after changing the NPC's collision options at runtime.
     */
    public void refreshCollision() {
        EntityCollision.refresh(this);
        collisionBehavior = behavior;
    }

    /**
     * Configure boss data.
     */
    public void configureBossData() {
        getProperties().setNPCWalkable(true);
        getProperties().setCombatTimeOut(2);
        if (!isAggressive()) {
            setAggressive(true);
            setDefaultBehavior();
        }
        if (getAggressiveHandler() != null) {
            getAggressiveHandler().setChanceRatio(6);
            getAggressiveHandler().setAllowTolerance(false);
            getAggressiveHandler().setTargetSwitching(true);
            getAggressiveHandler().setRadius(64);
        }
        walkRadius = 64;
        setCombatRange(0);
    }

    /**
     * Init config.
     */
    public void initConfig() {
        int defaultLevel = definition.getCombatLevel() / 2;
        getProperties().setCombatLevel(definition.getCombatLevel());
        getSkills().setStaticLevel(Skills.ATTACK, definition.getConfiguration(NPCConfigParser.ATTACK_LEVEL, defaultLevel));
        getSkills().setStaticLevel(Skills.STRENGTH, definition.getConfiguration(NPCConfigParser.STRENGTH_LEVEL, defaultLevel));
        getSkills().setStaticLevel(Skills.DEFENCE, definition.getConfiguration(NPCConfigParser.DEFENCE_LEVEL, defaultLevel));
        getSkills().setStaticLevel(Skills.RANGE, definition.getConfiguration(NPCConfigParser.RANGE_LEVEL, defaultLevel));
        getSkills().setStaticLevel(Skills.MAGIC, definition.getConfiguration(NPCConfigParser.MAGIC_LEVEL, defaultLevel));
        getSkills().setStaticLevel(Skills.HITPOINTS, definition.getConfiguration(NPCConfigParser.LIFEPOINTS, defaultLevel));
        int lp = getSkills().getMaximumLifepoints();
        if (this instanceof Familiar) {
            lp = getAttribute("hp", lp);
        }
        getSkills().setLevel(Skills.HITPOINTS, lp);
        aggressive = definition.getConfiguration(NPCConfigParser.AGGRESSIVE, aggressive);
        Animation anim = null;
        for (int i = 0; i < 3; i++) {
            if (definition.getCombatAnimation(i) != null) {
                getProperties().setAttackAnimation(anim = definition.getCombatAnimation(i));
                break;
            }
        }
        if (definition.getCombatAnimation(3) != null) {
            getProperties().setDefenceAnimation(definition.getCombatAnimation(3));
        }
        if (definition.getCombatAnimation(4) != null) {
            getProperties().setDeathAnimation(definition.getCombatAnimation(4));
        }
        if (definition.getCombatAnimation(1) != null) {
            getProperties().setMagicAnimation(definition.getCombatAnimation(1));
        }
        if (definition.getCombatAnimation(2) != null) {
            getProperties().setRangeAnimation(definition.getCombatAnimation(2));
        }
        if (getProperties().getAttackAnimation() == null && anim != null) {
            getProperties().setAttackAnimation(anim);
        }
        if (getProperties().getMagicAnimation() == null && anim != null) {
            getProperties().setMagicAnimation(anim);
        }
        if (getProperties().getRangeAnimation() == null && anim != null) {
            getProperties().setRangeAnimation(anim);
        }
        definition.initCombatGraphics(definition.getHandlers());
        getProperties().setBonuses(definition.getConfiguration(NPCConfigParser.BONUSES, new int[15]));
        getProperties().setAttackSpeed(definition.getConfiguration(NPCConfigParser.ATTACK_SPEED, 5));
        forceTalk = definition.getConfiguration("force_talk", null);
        if (definition.getConfiguration("movement_radius") != null) {
            this.setWalkRadius(definition.getConfiguration("movement_radius"));
        }
        Integer configuredCombatRange = definition.getConfiguration(NPCConfigParser.COMBAT_RANGE);
        if (configuredCombatRange != null) setCombatRange(configuredCombatRange);
        if (definition.getConfiguration("death_gfx") != null) {
            getProperties().setDeathGfx(new Graphics(definition.getConfiguration("death_gfx")));
        }
    }

    /**
     * Open shop boolean.
     *
     * @param player the player
     * @return the boolean
     */
    public boolean openShop(Player player) {
        if (getName().contains("assistant")) {
            NPC n = RegionManager.getNpc(this, getId() - 1);
            if (n != null) {
                return n.openShop(player);
            }
        }

        if (Shops.getShopsByNpc().get(id) == null) {
            return false;
        }
        Shops.getShopsByNpc().get(id).openFor(player);

        //Fix for issue #11 for shops keeping dialogue open.
        Dialogue dialogue = player.getDialogueInterpreter().getDialogue();
        if (dialogue != null) dialogue.end();
        return true;
    }

    @Override
    public boolean isInvisible() {
        if (!isActive() || getRespawnTick() > GameWorld.getTicks()) {
            return true;
        }
        return super.isInvisible();
    }

    /**
     * Checks whether this entity is hidden from the given player.
     *
     * @param player the player to check visibility against.
     * @return {@code true} if the entity is hidden, {@code false} otherwise
     */
    public boolean isHidden(Player player) {
        return isInvisible();
    }

    /**
     * Sets default behavior.
     */
    public void setDefaultBehavior() {
        if (aggressive && definition.getCombatLevel() > 0) {
            aggressiveHandler = new AggressiveHandler(this, AggressiveBehavior.DEFAULT);
            aggressiveHandler.setRadius(definition.getConfiguration(NPCConfigParser.AGGRESSIVE_RADIUS, 4));
        }
    }

    /**
     * Configure movement path.
     *
     * @param movementPath the movement path
     */
    public void configureMovementPath(Location... movementPath) {
        this.movementPath = movementPath;
        this.movementIndex = 0;
        this.pathBoundMovement = true;
    }

    @Override
    public void checkImpact(BattleState state) {
        super.checkImpact(state);
        Entity entity = state.getAttacker();
        behavior.beforeDamageReceived(this, entity, state);
        if (task != null && entity instanceof Player && task.levelReq > entity.getSkills().getLevel(Skills.SLAYER)) {
            state.neutralizeHits();
        }
    }

    @Override
    public boolean isAttackable(Entity entity, CombatStyle style, boolean message) {
        if (isInvisible()) {
            return false;
        }
        if (task != null && entity instanceof Player && task.levelReq > entity.getSkills().getLevel(Skills.SLAYER)) {
            if (message) {
                ((Player) entity).getPacketDispatch().sendMessage("You need a higher slayer level to know how to wound this monster.");
            }
        }
        if (!behavior.canBeAttackedBy(this, entity, style, message)) return false;
        return super.isAttackable(entity, style, message);
    }

    @Override
    public int getDragonfireProtection(boolean fire) {
        return 0;
    }

    @Override
    public void tick() {
        if (!isActive() || getLocation() == null || getViewport().getRegion() == null) return;
        if (getViewport().getCurrentPlane() == null
                || getViewport().getRegion().getId() != getLocation().getRegionId()
                || getViewport().getCurrentPlane().getPlane() != getLocation().getZ()) {
            RegionManager.move(this);
        }
        if (collisionBehavior != behavior) refreshCollision();
        if (respawnTick > GameWorld.getTicks()) {
            if (respawnTick - GameWorld.getTicks() == 2) teleport(getProperties().getSpawnLocation());
            return;
        }
        if (isRespawning && respawnTick <= GameWorld.getTicks()) {
            behavior.onRespawn(this);
            onRespawn();
            fullRestore();
            isRespawning = false;
        }
        handleTickActions();
        if (isActive()) super.tick();
    }

    /**
     * On respawn.
     */
    protected void onRespawn() {
    }

    /**
     * Handle tick actions.
     */
    public void handleTickActions() {
        if (!behavior.tick(this)) return;
        if (!isActive() || DeathTask.isDead(this) || getAttribute("return-to-spawn", false)) return;
        if (!getLocks().isInteractionLocked()) {
            if (!getLocks().isMovementLocked()) {
                if (GameWorld.getTicks() >= nextSpawnReturn) {
                    nextSpawnReturn = 0;
                    if (needsSpawnReturn()) {
                        startSpawnReturn();
                        return;
                    }
                }
                if (dialoguePlayer == null || !dialoguePlayer.isActive() || !dialoguePlayer.getInterfaceManager().hasChatbox()) {
                    dialoguePlayer = null;
                    if (walks && !getPulseManager().hasPulseRunning() && !getProperties().getCombatPulse().isAttacking() && !getProperties().getCombatPulse().isInCombat() && nextWalk < GameWorld.getTicks()) {
                        if (walkToNextDest()) return;
                    }
                }
            }
            if (aggressive && aggressiveHandler != null && aggressiveHandler.selectTarget()) {
                return;
            }
            if (getProperties().getCombatPulse().isAttacking()) {
                return;
            }
        }
        if (forceTalk != null && !forceTalk.isEmpty() && getAttribute("lastForceTalk", 0) < GameWorld.getTicks()) {
            String text = forceTalk.get(RandomFunction.random(forceTalk.size()));
            sendChat(text);
            setAttribute("lastForceTalk", GameWorld.getTicks() + RandomFunction.random(15, 30));
        }
    }

    /**
     * Returns the combat leash range; zero disables the leash.
     */
    public int getCombatRange() {
        return combatRange == null ? DEFAULT_COMBAT_RANGE : combatRange;
    }

    /**
     * Sets the combat leash independently of the wandering radius.
     */
    public void setCombatRange(int range) {
        combatRange = Math.max(0, range);
    }

    private boolean hasSpawnLeash() {
        return getProperties().getSpawnLocation() != null && !pathBoundMovement
                && !(this instanceof Familiar) && getCombatRange() > 0
                && !getAttribute("no-spawn-return", false);
    }

    /**
     * Checks whether a combat target is within the NPC's spawn leash.
     */
    public boolean canPursue(Entity target) {
        if (!hasSpawnLeash() || target instanceof Familiar) return true;
        Location spawn = getProperties().getSpawnLocation();
        Location tile = target.getLocation();
        if (tile == null || tile.getZ() != spawn.getZ()) return false;
        CombatStyle style = getProperties().getCombatPulse().getStyle();
        int attackRange = style == CombatStyle.MELEE ? 1 : style == CombatStyle.RANGE ? 7 : 10;
        if (style != CombatStyle.MELEE && definition.getCombatDistance() > 0) {
            attackRange = definition.getCombatDistance();
        }
        int range = getCombatRange() + attackRange;
        int dx = Math.abs(tile.getX() - spawn.getX());
        int dy = Math.abs(tile.getY() - spawn.getY());
        return dx <= range && dy <= range && !(attackRange == 1 && dx == range && dy == range);
    }

    /**
     * Checks whether an idle NPC is outside its permitted spawn area.
     */
    private boolean needsSpawnReturn() {
        if (!hasSpawnLeash() || neverWalks || getPulseManager().hasPulseRunning()
                || getProperties().getCombatPulse().isAttacking()) return false;
        int range = Math.max(getCombatRange(), walkRadius / 2);
        return !getLocation().withinMaxnormDistance(getProperties().getSpawnLocation(), range);
    }

    /**
     * Cancels a return route when the NPC resumes combat or is removed.
     */
    public void cancelSpawnReturn() {
        MovementPulse pulse = getAttribute("return-to-spawn-pulse");
        if (pulse != null) pulse.stop();
    }

    /**
     * Starts a clipped route back to the NPC's spawn location.
     */
    private void startSpawnReturn() {
        Location spawn = getProperties().getSpawnLocation();
        getWalkingQueue().reset(false);
        nextWalk = GameWorld.getTicks() + SPAWN_RETURN_RETRY_TICKS;

        MovementPulse returnPulse = new MovementPulse(this, spawn, Pathfinder.SMART) {
            private Location lastLocation = NPC.this.getLocation();
            private int lastProgress = GameWorld.getTicks();
            private int retryAt;
            private boolean updating;

            @Override
            public boolean update() {
                if (!isRunning()) return true;
                if (!NPC.this.isActive() || DeathTask.isDead(NPC.this) || currentMovement != this) {
                    stop();
                    return true;
                }
                Location current = NPC.this.getLocation();
                if (spawn.equals(current)) {
                    stop();
                    return true;
                }
                if (!current.equals(lastLocation)) {
                    lastLocation = current;
                    lastProgress = GameWorld.getTicks();
                }
                if (getLocks().isMovementLocked() || getLocks().isInteractionLocked()
                        || getUpdateMasks().isForceMoveActive()) {
                    pauseInteractionRoute();
                    lastProgress = GameWorld.getTicks();
                    return false;
                }
                if (GameWorld.getTicks() - lastProgress >= SPAWN_RETURN_STUCK_TICKS) {
                    NPC.this.teleport(spawn);
                    stop();
                    return true;
                }
                if (GameWorld.getTicks() < retryAt) return false;

                boolean finished;
                updating = true;
                try {
                    finished = super.update();
                } finally {
                    updating = false;
                }
                if (!finished) return false;
                if (spawn.equals(NPC.this.getLocation()) || currentMovement != this) {
                    stop();
                    return true;
                }
                setDestination(spawn);
                start();
                retryAt = GameWorld.getTicks() + SPAWN_RETURN_RETRY_TICKS;
                return false;
            }

            @Override
            public boolean pulse() {
                return true;
            }

            @Override
            public void stop() {
                super.stop();
                if (!updating && NPC.this.<MovementPulse>getAttribute("return-to-spawn-pulse") == this) {
                    removeAttribute("return-to-spawn");
                    removeAttribute("return-to-spawn-pulse");
                    nextSpawnReturn = GameWorld.getTicks() + SPAWN_RETURN_RETRY_TICKS;
                }
            }
        };
        setAttribute("return-to-spawn", true);
        setAttribute("return-to-spawn-pulse", returnPulse);
        GameWorld.getPulser().submit(returnPulse);
    }

    private boolean walkToNextDest() {
        if (RandomFunction.nextBool()) return true;
        setNextWalk();
        Location l = getMovementDestination();
        if (canMove(l)) {
            if ((Boolean) definition.getHandlers().getOrDefault("water_npc", false)) {
                Pathfinder.findWater(this, l, true, Pathfinder.DIRECT).walkValidated(this);
            } else {
                Pathfinder.find(this, l, true, Pathfinder.DIRECT).walkValidated(this);
            }
        }
        return false;
    }

    /**
     * Sets next walk.
     */
    public void setNextWalk() {
        nextWalk = GameWorld.getTicks() + 5 + RandomFunction.randomize(10);
    }

    /**
     * Reset walk.
     */
    public void resetWalk() {
        nextWalk = GameWorld.getTicks() - 1;
        getWalkingQueue().reset();
    }

    /**
     * On region inactivity.
     */
    public void onRegionInactivity() {
        Repository.removeRenderableNPC(this);
    }

    @Override
    public boolean isPoisonImmune() {
        return definition.getConfiguration(NPCConfigParser.POISON_IMMUNE, false);
    }

    public boolean isPoisonous() {
        return definition.getConfiguration(NPCConfigParser.POISONOUS, false);
    }

    public int poisonSeverity() {
        return definition.getConfiguration(NPCConfigParser.POISON_AMOUNT, 0);
    }

    @Override
    public void finalizeDeath(Entity killer) {
        super.finalizeDeath(killer);
        if (getZoneMonitor().handleDeath(killer)) {
            return;
        }
        Player p = !(killer instanceof Player) ? null : (Player) killer;
        if (p != null) {
            p.incrementAttribute(GameAttributes.NPC_KILLCOUNT);
            PlayerStatsCounter.incrementKills(p, originalId);
        }
        handleDrops(p, killer);
        if (!isRespawn()) clear();
        isRespawning = true;
        behavior.onDeathFinished(this, killer);
        killer.dispatch(new NPCKillEvent(this));
        setRespawnTick(GameWorld.getTicks() + definition.getConfiguration(NPCConfigParser.RESPAWN_DELAY, 17));
    }

    /**
     * Sets respawn ticks.
     *
     * @param ticks the ticks
     */
    public void setRespawnTicks(int ticks) {
        definition.getHandlers().put(NPCConfigParser.RESPAWN_DELAY, ticks);
    }

    @Override
    public void commenceDeath(Entity killer) {
        behavior.onDeathStarted(this, killer);
    }

    /**
     * Handle drops.
     *
     * @param p      the p
     * @param killer the killer
     */
    public void handleDrops(Player p, Entity killer) {
        if (getAttribute("disable:drop", false)) {
            return;
        }
        if (killer instanceof Player && p != null && getImpactHandler().getPlayerImpactLog().size() > 1) {
            return;
        }
        if (definition == null || definition.getDropTables() == null) {
            return;
        }
        definition.getDropTables().drop(this, killer);
    }

    @Override
    public void update() {
        super.update();
    }

    @Override
    public void reset() {
        super.reset();
    }

    @Override
    public CombatSwingHandler getSwingHandler(boolean swing) {
        CombatSwingHandler original = getProperties().getCombatPulse().getStyle().getSwingHandler();
        return behavior.getSwingHandlerOverride(this, original);
    }

    /**
     * Gets audio.
     *
     * @param index the index
     * @return the audio
     */
    public Audio getAudio(int index) {
        int[] audios = getDefinition().getConfiguration(NPCConfigParser.COMBAT_AUDIO, null);
        if (audios != null) {
            Audio audio = new Audio(audios[index]);
            if (audio != null && audio.id != 0) {
                return audio;
            }
        }
        return null;
    }

    /**
     * Configure.
     */
    public void configure() {
        int[] bonus = definition.getConfiguration(NPCConfigParser.BONUSES, new int[3]);
        int highest = 0;
        int index = 0;
        for (int i = 0; i < 3; i++) {
            if (bonus[i] > highest) {
                highest = bonus[i];
                index = i;
            }
        }
        CombatStyle protectStyle = definition.getConfiguration(NPCConfigParser.PROTECT_STYLE, null);
        if (protectStyle != null) {
            getProperties().setProtectStyle(protectStyle);
        }
        getProperties().setAttackStyle(new WeaponInterface.AttackStyle(WeaponInterface.STYLE_CONTROLLED, index));
        CombatStyle style = getDefinition().getConfiguration(NPCConfigParser.COMBAT_STYLE);
        if (style != null) {
            getProperties().getCombatPulse().setStyle(style);
        }
        if (style == CombatStyle.MAGIC) {
            getProperties().setAutocastSpell(new DefaultCombatSpell(this));
            int spell = definition.getConfiguration("spell_id", -1);
            if (spell != -1) {
                // NPC configuration retains the original spell IDs, including Weaken (7) and Curse (11).
                CombatSpell configuredSpell;
                if (spell == 7 || spell == 11) {
                    configuredSpell = (CombatSpell) SpellBookManager.SpellBook.MODERN.getSpell(
                            spell == 7 ? ModernSpells.WEAKEN : ModernSpells.CURSE);
                } else {
                    configuredSpell = SpellBookManager.SpellBook.MODERN.getSavedCombatSpell(spell);
                }
                if (configuredSpell != null) {
                    getProperties().setSpell(configuredSpell);
                    getProperties().setAutocastSpell(configuredSpell);
                }
            }
        }
        task = Tasks.forId(getId());
    }

    /**
     * Can attack boolean.
     *
     * @param victim the victim
     * @return the boolean
     */
    public boolean canAttack(final Entity victim) {
        return true;
    }

    @Override
    public boolean hasProtectionPrayer(CombatStyle style) {
        return getProperties().getProtectStyle() == style;
    }

    /**
     * Is ignore attack restrictions boolean.
     *
     * @param victim the victim
     * @return the boolean
     */
    public boolean isIgnoreAttackRestrictions(Entity victim) {
        return false;
    }

    @Override
    public String toString() {
        return "NPC " + id + ", " + getLocation() + ", " + getIndex();
    }

    /**
     * Transform npc.
     *
     * @param id the id
     * @return the npc
     */
    public NPC transform(int id) {
        this.id = id;
        this.definition = NPCDefinition.forId(id);
        super.name = definition.getName();
        super.size = definition.size;
        super.interactPlugin = new InteractPlugin(this);
        initConfig();
        configure();
        interactPlugin.setDefault();
        refreshMorphChildren();
        if (id == originalId) {
            int ordinal = EntityFlags.getOrdinal(EFlagType.NPC, EntityFlag.TypeSwap);
            getUpdateMasks().unregisterSynced(ordinal);
        }
        getUpdateMasks().register(EntityFlag.TypeSwap, id, id != originalId);
        return this;
    }

    /**
     * Re transform.
     */
    public void reTransform() {
        if (originalId == this.id) {
            return;
        }
        transform(originalId);
    }

    /**
     * Gets movement destination.
     *
     * @return the movement destination
     */
    protected Location getMovementDestination() {
        if (!pathBoundMovement || movementPath == null || movementPath.length < 1) {
            int width = Math.max(1, getWalkRadius());
            Location returnToSpawnLocation = getProperties().getSpawnLocation().transform(
                    RandomFunction.random(width) - width / 2,
                    RandomFunction.random(width) - width / 2,
                    0
            );
            int dist = (int) location.getDistance(returnToSpawnLocation);
            int pathLimit = 14;
            if (dist > pathLimit) {
                Vector normalizedDir = Vector.betweenLocs(this.location, returnToSpawnLocation).normalized();
                returnToSpawnLocation = this.location.transform(normalizedDir.times(pathLimit));
            }
            return returnToSpawnLocation;
        }
        Location l = movementPath[movementIndex++];
        if (movementIndex == movementPath.length) {
            movementIndex = 0;
        }
        return l;
    }

    /**
     * Gets drop location.
     *
     * @return the drop location
     */
    public Location getDropLocation() {
        return getLocation();
    }

    /**
     * Can start combat boolean.
     *
     * @param victim the victim
     * @return the boolean
     */
    public boolean canStartCombat(Entity victim) {
        return true;
    }

    /**
     * Gets definition.
     *
     * @return the definition
     */
    public NPCDefinition getDefinition() {
        return definition;
    }

    /**
     * Sets definition.
     *
     * @param definition the definition
     */
    public void setDefinition(NPCDefinition definition) {
        this.definition = definition;
    }

    public int getId() {
        return id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Is walks boolean.
     *
     * @return the boolean
     */
    public boolean isWalks() {
        return walks;
    }

    /**
     * Sets walks.
     *
     * @param walks the walks
     */
    public void setWalks(boolean walks) {
        this.walks = walks;
    }

    /**
     * Is aggressive boolean.
     *
     * @return the boolean
     */
    public boolean isAggressive() {
        return aggressive;
    }

    /**
     * Sets aggressive.
     *
     * @param aggressive the aggressive
     */
    public void setAggressive(boolean aggressive) {
        this.aggressive = aggressive;
    }

    /**
     * Sets name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get movement path location [ ].
     *
     * @return the location [ ]
     */
    public Location[] getMovementPath() {
        return movementPath;
    }

    /**
     * Is respawn boolean.
     *
     * @return the boolean
     */
    public boolean isRespawn() {
        return respawn;
    }

    /**
     * Sets respawn.
     *
     * @param respawn the respawn
     */
    public void setRespawn(boolean respawn) {
        this.respawn = respawn;
    }

    /**
     * Is path bound movement boolean.
     *
     * @return the boolean
     */
    public boolean isPathBoundMovement() {
        return pathBoundMovement;
    }

    /**
     * Sets path bound movement.
     *
     * @param pathBoundMovement the path bound movement
     */
    public void setPathBoundMovement(boolean pathBoundMovement) {
        this.pathBoundMovement = pathBoundMovement;
    }

    /**
     * Gets dialogue player.
     *
     * @return the dialogue player
     */
    public Player getDialoguePlayer() {
        return dialoguePlayer;
    }

    /**
     * Sets dialogue player.
     *
     * @param dialoguePlayer the dialogue player
     */
    public void setDialoguePlayer(Player dialoguePlayer) {
        this.dialoguePlayer = dialoguePlayer;
    }

    /**
     * Gets aggressive handler.
     *
     * @return the aggressive handler
     */
    public AggressiveHandler getAggressiveHandler() {
        return aggressiveHandler;
    }

    /**
     * Sets aggressive handler.
     *
     * @param handler the handler
     */
    public void setAggressiveHandler(AggressiveHandler handler) {
        this.aggressiveHandler = handler;
    }

    /**
     * Gets respawn tick.
     *
     * @return the respawn tick
     */
    public int getRespawnTick() {
        return respawnTick;
    }

    /**
     * Sets walk radius.
     *
     * @param radius the radius
     */
    public void setWalkRadius(int radius) {
        this.walkRadius = radius;
    }

    /**
     * Gets walk radius.
     *
     * @return the walk radius
     */
    public int getWalkRadius() {
        return walkRadius;
    }

    /**
     * Sets respawn tick.
     *
     * @param respawnTick the respawn tick
     */
    public void setRespawnTick(int respawnTick) {
        this.respawnTick = respawnTick;
    }

    /**
     * Gets original id.
     *
     * @return the original id
     */
    public int getOriginalId() {
        return originalId;
    }

    private void refreshMorphChildren() {
        int[] ids = definition.childNPCIds;
        children = ids == null ? null : new NPC[ids.length];
        if (ids == null) return;
        for (int i = 0; i < ids.length; i++) {
            if (ids[i] == -1 || ids[i] == id) continue;
            NPC child = children[i] = new NPC(ids[i]);
            child.morphOwner = this;
            child.interactPlugin.setDefault();
            child.index = index;
            child.size = size;
        }
    }

    public NPC getShownNPC(Player player) {
        if (children == null) {
            return this;
        }
        int npcId = definition.getVisibleMorphId(player);
        if (npcId == -1 || npcId == id) return this;
        for (NPC npc : children) {
            if (npc != null && npc.getId() == npcId) {
                return npc;
            }
        }
        return this;
    }

    /**
     * Gets slayer experience.
     *
     * @return the slayer experience
     */
    public double getSlayerExperience() {
        return slayerExperience;
    }

    /**
     * Sets slayer experience.
     *
     * @param slayerExperience the slayer experience
     */
    public void setSlayerExperience(double slayerExperience) {
        this.slayerExperience = slayerExperience;
    }

    /**
     * Gets task.
     *
     * @return the task
     */
    public Tasks getTask() {
        return task;
    }

    /**
     * Sets task.
     *
     * @param task the task
     */
    public void setTask(Tasks task) {
        this.task = task;
    }

    /**
     * Is never walks boolean.
     *
     * @return the boolean
     */
    public boolean isNeverWalks() {
        return neverWalks;
    }

    /**
     * Gets next walk.
     *
     * @return the next walk
     */
    public int getNextWalk() {
        return nextWalk;
    }

    /**
     * Sets never walks.
     *
     * @param neverWalks the never walks
     */
    public void setNeverWalks(boolean neverWalks) {
        this.neverWalks = neverWalks;
    }

}
