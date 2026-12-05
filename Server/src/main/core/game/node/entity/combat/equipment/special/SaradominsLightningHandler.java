package core.game.node.entity.combat.equipment.special;

import core.game.node.entity.Entity;
import core.game.node.entity.combat.BattleState;
import core.game.node.entity.combat.CombatStyle;
import core.game.node.entity.combat.MeleeSwingHandler;
import core.game.node.entity.impl.Animator.Priority;
import core.game.node.entity.player.Player;
import core.game.world.update.flag.context.Animation;
import core.game.world.update.flag.context.Graphics;
import core.plugin.Initializable;
import core.plugin.Plugin;
import core.tools.RandomFunction;
import shared.consts.Sounds;
import shared.consts.Animations;

import static core.api.ContentAPIKt.playGlobalAudio;

/**
 * Handles the Saradomin sword special attack.
 *
 * @author Emperor
 */
@Initializable
public final class SaradominsLightningHandler extends MeleeSwingHandler implements Plugin<Object> {

    private static final int SPECIAL_ENERGY = 100;

    private static final Animation ANIMATION = new Animation(Animations.CLAN_PARTY_ROOM_DANCE_FLOOR_TILE_LIGHT_UP_7072, Priority.HIGH);

    private static final Graphics GRAPHICS = new Graphics(shared.consts.Graphics.HUMAN_ROPESWING_LONG_NPC_1224);

    @Override
    public Plugin<Object> newInstance(Object arg) throws Throwable {
        CombatStyle.MELEE.getSwingHandler().register(11730, this);
        return this;
    }

    @Override
    public int swing(Entity entity, Entity victim, BattleState state) {
        if (!((Player) entity).getSettings().drainSpecial(SPECIAL_ENERGY)) {
            return -1;
        }
        // TODO: target states to make the first hit melee and the second hit magic
        state.setStyle(CombatStyle.MAGIC);
        int hit = 0;
        int secondary = 0;
        if (isAccurateImpact(entity, victim, CombatStyle.MELEE, 1.10, 1.0)) {
            hit = RandomFunction.random(calculateHit(entity, victim, 1.1) + 1);
            secondary = 1 + RandomFunction.random(16);
        }
        state.setEstimatedHit(hit);
        state.setSecondaryHit(secondary);
        return 1;
    }

    @Override
    public void impact(Entity entity, Entity victim, BattleState s) {
        int hit = s.getEstimatedHit();
        if (hit > -1) {
            victim.getImpactHandler().handleImpact(entity, hit, CombatStyle.MELEE, s);
        }
        hit = s.getSecondaryHit();
        if (hit > -1) {
            victim.graphics(Graphics.create(shared.consts.Graphics.GODWARS_SARADOMIN_MAGIC_ATTACK_SPOTANIM_1194));
            victim.getImpactHandler().handleImpact(entity, hit, CombatStyle.MAGIC, s);
        }
    }

    @Override
    public void visualize(Entity entity, Entity victim, BattleState state) {
        playGlobalAudio(entity.getLocation(), Sounds.GODWARS_SARADOMIN_MAGIC_IMPACT_3853);
        entity.visualize(ANIMATION, GRAPHICS);
    }

    @Override
    public Object fireEvent(String identifier, Object... args) {
        return null;
    }
}
