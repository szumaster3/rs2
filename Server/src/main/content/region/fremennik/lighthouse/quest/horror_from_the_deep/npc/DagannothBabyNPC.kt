package content.region.fremennik.lighthouse.quest.horror_from_the_deep.npc

import content.data.Quests

import content.region.fremennik.lighthouse.quest.horror_from_the_deep.dialogue.JossikLighthouseDialogue
import core.api.*
import core.game.node.entity.combat.CombatStyle
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

@Initializable
class DagannothBabyNPC(id: Int = 0, location: Location? = null, private val session: DagannothSession? = null) : AbstractNPC(id, location) {

    companion object {
        private const val AGGRESSION_RADIUS = 20
    }

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = DagannothBabyNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.HORROR_DAGANNOTH_JR4_1347)

    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean =
        (session == null || session.player === entity) && super.isAttackable(entity, style, message)

    override fun canSelectTarget(target: Entity): Boolean =
        (session == null || session.player === target) && super.canSelectTarget(target)

    override fun handleTickActions() {
        if (session != null && !session.isCurrent()) {
            session.close()
            return
        }
        super.handleTickActions()
    }

    override fun setDefaultBehavior() {
        isAggressive = true
        super.setDefaultBehavior()
        combatRange = AGGRESSION_RADIUS
        aggressiveHandler?.apply {
            radius = AGGRESSION_RADIUS
            chanceRatio = 10
            isAllowTolerance = false
        }
    }

    override fun finalizeDeath(killer: Entity?) {
        val victory = session != null && session.isCurrent() && session.player === killer
        if (killer != null) super.finalizeDeath(killer) else clear()
        session?.close()
        if (victory && killer is Player) {
            setQuestStage(killer, Quests.HORROR_FROM_THE_DEEP.questName, 60)
            queueScript(killer, 1, QueueStrength.SOFT) {
                if (DagannothSession.inCavern(killer)) openDialogue(killer, JossikLighthouseDialogue())
                return@queueScript stopExecuting(killer)
            }
        }
    }
}
