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
 * Handles the Abyssal whips Energy drain special attack.
 *
 * @author Emperor
 */
@Initializable
public final class EnergyDrainSpecialHandler extends MeleeSwingHandler implements Plugin<Object> {

    /**
     * The special energy required.
     */
    private static final int SPECIAL_ENERGY = 50;

    /**
     * The attack animation.
     */
    private static final Animation ANIMATION = new Animation(Animations.SLAYER_ABYSSAL_WHIP_ATTACK_1658, Priority.HIGH);

    /**
     * The graphic.
     */
    private static final Graphics GRAPHIC = new Graphics(shared.consts.Graphics.SIGHERO_ARIANE_CASUAL_READY_341, 96);

    @Override
    public Object fireEvent(String identifier, Object... args) {
        return null;
    }

    @Override
    public Plugin<Object> newInstance(Object arg) throws Throwable {
        CombatStyle.MELEE.getSwingHandler().register(4151, this);
        return this;
    }

    @Override
    public int swing(Entity entity, Entity victim, BattleState state) {
        if (!((Player) entity).getSettings().drainSpecial(SPECIAL_ENERGY)) {
            return -1;
        }
        state.setStyle(CombatStyle.MELEE);
        int hit = 0;
        if (isAccurateImpact(entity, victim, CombatStyle.MELEE, 1.25, 1.0)) {
            hit = RandomFunction.random(calculateHit(entity, victim, 1) + 1);
        }
        if (victim instanceof Player) {
            ((Player) victim).getSettings().updateRunEnergy(10);
            ((Player) entity).getSettings().updateRunEnergy(-10);
        }
        state.setEstimatedHit(hit);
        return 1;
    }

    @Override
    public void visualize(Entity entity, Entity victim, BattleState state) {
        playGlobalAudio(entity.getLocation(), Sounds.ENERGYDRAIN_2713);
        entity.animate(ANIMATION);
        victim.graphics(GRAPHIC);
    }
}
