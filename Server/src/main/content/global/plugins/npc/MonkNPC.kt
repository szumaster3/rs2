package content.global.plugins.npc

import core.api.animate
import core.api.stopWalk
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.MeleeSwingHandler
import core.game.node.entity.npc.AbstractNPC
import core.game.world.map.Location
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.NPCs

/**
 * @author Emperor
 */
@Initializable
class MonkNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {

    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any,
    ): AbstractNPC = MonkNPC(id, location)

    override fun getSwingHandler(swing: Boolean): CombatSwingHandler = CombatAction()

    /**
     * @author Emperor
     */
    private class CombatAction : MeleeSwingHandler() {
        override fun swing(
            entity: Entity?,
            victim: Entity?,
            state: BattleState?,
        ): Int {
            if (entity!!.getSkills().lifepoints != entity.getSkills().maximumLifepoints &&
                RandomFunction.randomize(10) < 2
            ) {
                stopWalk(entity)
                animate(entity, Animations.HUMAN_CASTHEAL_709)
                entity.getSkills().heal(2)
                entity.properties.combatPulse.setNextAttack(4)
                return -1
            }
            return super.swing(entity, victim, state)
        }
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.ICEMT_MONK_7727)
}
