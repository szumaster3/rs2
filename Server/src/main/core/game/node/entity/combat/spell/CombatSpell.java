package core.game.node.entity.combat.spell;

import core.game.node.entity.player.link.SpellBookManager.SpellBook;
import content.global.skill.magic.spells.ModernSpells;
import content.global.skill.summoning.familiar.Familiar;
import core.game.node.Node;
import core.game.node.entity.Entity;
import core.game.node.entity.combat.BattleState;
import core.game.node.entity.combat.CombatStyle;
import core.game.node.entity.combat.InteractionType;
import core.game.node.entity.impl.Animator.Priority;
import core.game.node.entity.impl.Projectile;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.SpellBookManager;
import core.game.node.entity.player.link.audio.Audio;
import core.game.node.item.Item;
import core.game.world.map.RegionManager;
import core.game.world.map.zone.impl.WildernessZone;
import core.game.world.update.flag.context.Animation;
import core.game.world.update.flag.context.Graphics;
import shared.consts.NPCs;
import shared.consts.Sounds;

import java.util.ArrayList;
import java.util.List;
import shared.consts.Animations;

import static core.api.ContentAPIKt.playGlobalAudio;

/**
 * Represents a combat magic spell.
 *
 * @author Emperor
 */
public abstract class CombatSpell extends MagicSpell {

    /**
     * The autocast animation.
     */
    public static final Animation AUTOCAST_ANIMATION = new Animation(Animations.FREMSAGA_ARIANE_WALK_1162, Priority.HIGH);

    /**
     * The splash graphics.
     */
    public static final Graphics SPLASH_GRAPHIC = new Graphics(shared.consts.Graphics.FAILEDSPELL_1_85, 96);

    /**
     * The current spell type.
     */
    protected final SpellType type;

    /**
     * The projectile.
     */
    protected Projectile projectile;

    /**
     * The end graphic.
     */
    protected final Graphics endGraphics;

    /**
     * The impact Audio.
     */
    protected final int impactAudio;

    /**
     * Constructs a new {@code CombatSpell} {@Code Object}
     */
    public CombatSpell() {
        this(SpellType.NULL, SpellBook.MODERN, 1, 0.0, -1, -1, null, null, null, null);
    }

    /**
     * Constructs a new {@code CombatSpell} {@Code Object}
     *
     * @param type           The spell type.
     * @param book           The spell book.
     * @param level          The level required.
     * @param baseExperience The base experience.
     * @param castAudio      The Audio id of the casting Audio.
     * @param impactAudio    The Audio id of the impact Audio.
     * @param animation      the cast animation.
     * @param startGraphic   The start graphic.
     * @param projectile     The projectile.
     * @param endGraphics    The end graphic.
     * @param runes          The runes required to cast this spell.
     */
    public CombatSpell(SpellType type, SpellBook book, int level, double baseExperience, int castAudio, int impactAudio, Animation animation, Graphics startGraphic, Projectile projectile, Graphics endGraphics, Item... runes) {
        super(book, level, baseExperience, animation, startGraphic, new Audio(castAudio, 1, 0), runes);
        this.type = type;
        this.impactAudio = impactAudio;
        this.projectile = projectile;
        this.endGraphics = endGraphics;
    }

    /**
     * Gets the maximum impact amount of this spell.
     *
     * @param entity The entity.
     * @param victim The victim.
     * @param state  The battle state.
     * @return The maximum impact amount.
     */
    public abstract int getMaximumImpact(Entity entity, Entity victim, BattleState state);

    /**
     * Starts the effect of this spell (if any).
     *
     * @param entity The entity.
     * @param victim The victim.
     * @param state  The battle state.
     */
    public void fireEffect(Entity entity, Entity victim, BattleState state) {

    }

    /**
     * Gets a list of possible targets for a multihitting spell.
     *
     * @param entity The caster of the spell.
     * @param target The victim.
     * @param max    The max amount of victims.
     * @return The list of targets.
     */
    public List<Entity> getMultihitTargets(Entity entity, Entity target, int max) {
        List<Entity> victims = new ArrayList<>(20);
        victims.add(target);

        List<Entity> surrounding = new ArrayList<>();
        surrounding.addAll(RegionManager.getSurroundingPlayers(target));
        surrounding.addAll(RegionManager.getSurroundingNPCs(target));

        for (Entity e : surrounding) {
            if (e == target || e == entity) {
                continue;
            }

            if ((e instanceof Player && ((Player) e).isArtificial()) || (e instanceof NPC && ((NPC) e).getId() == NPCs.PEST_VOIDKNIGHT_CONTROL4_3785)) {
                continue;
            }

            if (CombatStyle.MAGIC.getSwingHandler().canSwing(entity, e) == InteractionType.NO_INTERACT) {
                continue;
            }

            if (e instanceof Familiar) {
                Player owner = ((Familiar) e).getOwner();
                if (owner != entity && WildernessZone.Companion.getInstance().continueAttack(entity, owner, CombatStyle.MAGIC, true)) {
                    victims.add(e);
                }
            } else {
                victims.add(e);
            }

            if (--max < 1) {
                break;
            }
        }

        return victims;
    }


    /**
     * Visualizes the impact.
     *
     * @param entity The entity.
     * @param target The target.
     * @param state  The battle state.
     */
    public void visualizeImpact(Entity entity, Entity target, BattleState state) {
        if (state.getEstimatedHit() == -1) {
            playGlobalAudio(target.getLocation(), Sounds.SPELLFAIL_227, 20);
            target.graphics(SPLASH_GRAPHIC);
            return;
        }
        target.graphics(endGraphics);
        playGlobalAudio(target.getLocation(), impactAudio, 20);
    }

    @Override
    public void visualize(Entity entity, Node target) {
        entity.graphics(graphics);
        if (projectile != null) {
            if (target instanceof Entity) {
                projectile.transform(entity, (Entity) target, entity instanceof NPC, 58, 10).send();
            } else {
                projectile.transform(entity, target.getLocation(), entity instanceof NPC, 58, 10).send();
            }
        }
        if (entity.getProperties().getAutocastSpell() == this && (entity instanceof Player || animation == null)) {
            Player p = entity.asPlayer();
            if (getBook() == SpellBook.MODERN && spellId == ModernSpells.MAGIC_DART) {
                entity.animate(new Animation(Animations.SLAYER_MAGICDART_TRAVEL_1576));
            } else {
                entity.animate(AUTOCAST_ANIMATION);
            }
        } else {
            if (entity instanceof NPC) {
                NPC n = entity.asNpc();
                if (n.getProperties().getMagicAnimation() != null) {
                    entity.animate(n.getProperties().getMagicAnimation());
                } else {
                    entity.animate(animation);
                }
            } else {
                entity.animate(animation);
            }
        }
        playGlobalAudio(entity.getLocation(), audio.id, 20);
    }

    @Override
    public boolean cast(Entity entity, Node target) {
        if (!meetsRequirements(entity, true, false)) {
            return false;
        }
        if (target instanceof Entity) {
            entity.face((Entity) target);
        }
        entity.getProperties().setSpell(this);
        if (entity.getProperties().getCombatPulse().isAttacking()) {
            entity.getProperties().getCombatPulse().setVictim(target);
            entity.getProperties().getCombatPulse().updateStyle();
            entity.getProperties().getCombatPulse().start();
            return true;
        }
        entity.getProperties().getCombatPulse().attack(target);
        return true;
    }

    /**
     * Gets the targets list.
     *
     * @param entity The entity
     * @param target The target.
     * @return The targets array.
     */
    public BattleState[] getTargets(Entity entity, Entity target) {
        return new BattleState[]{new BattleState(entity, target)};
    }

    /**
     * Gets the accuracy modifier.
     *
     * @return The accuracy modifier.
     */
    public double getAccuracyMod() {
        return type.getAccuracyMod();
    }

    /**
     * @return the type.
     */
    public SpellType getType() {
        return type;
    }

    /**
     * @return the animation.
     */
    public Animation getAnimation() {
        return animation;
    }

    /**
     * Gets the splash graphic.
     *
     * @return The splash graphic.
     */
    public Graphics getSplashGraphic() {
        return SPLASH_GRAPHIC;
    }

}