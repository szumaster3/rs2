package core.game.node.entity.combat.equipment.special

import core.api.playAudio
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.MeleeSwingHandler
import core.game.node.entity.combat.equipment.Weapon
import core.game.node.entity.impl.Animator.Priority
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.Sounds
import shared.consts.Animations

/**
 * Handles the Dragon axe special attack.
 * @author Crash
 */
@Initializable
class ClobberSpecialHandler : MeleeSwingHandler(), Plugin<Any> {
    override fun newInstance(arg: Any?): Plugin<Any> {
        CombatStyle.MELEE.swingHandler.register(ITEM.id, this)
        return this
    }

    override fun fireEvent(identifier: String, vararg args: Any): Any = Unit

    override fun visualize(entity: Entity, victim: Entity?, state: BattleState?) {
        entity.visualize(ANIMATION, Graphics)
    }

    override fun swing(entity: Entity?, victim: Entity?, state: BattleState?): Int {
        val player = entity as? Player ?: return -1
        if (victim == null) return -1
        if (state == null) return -1
        if (!player.settings.drainSpecial(SPECIAL_ENERGY)) return -1

        state.style = CombatStyle.MELEE
        state.weapon = Weapon(player.equipment[EquipmentContainer.SLOT_WEAPON])
        var hit = 0
        if (isAccurateImpact(entity, victim, CombatStyle.MELEE)) {
            val max = calculateHit(entity, victim, 1.0)
            state.maximumHit = max
            hit = RandomFunction.random(max + 1)
        }
        state.estimatedHit = hit

        victim.skills.updateLevel(Skills.DEFENCE, -hit, 0)
        victim.skills.updateLevel(Skills.MAGIC, -hit, 0)

        playAudio(player, Sounds.CLOBBER_2531, 20)
        return 1
    }

    companion object {
        private const val SPECIAL_ENERGY = 100
        private val ANIMATION = Animation(Animations.DRAGON_SMALLAXE_ANIM_2876, Priority.HIGH)
        private val Graphics = Graphics(shared.consts.Graphics.DRAGON_SMALLAXE_SWOOSH_479, 96)
        private val ITEM = Item(Items.DRAGON_HATCHET_6739)
    }
}
