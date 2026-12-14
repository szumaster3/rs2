package content.region.fremennik.lighthouse.quest.horror.npc

import content.data.Quests

import content.region.fremennik.lighthouse.quest.horror.dialogue.JossikLighthouseDialogue
import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

@Initializable
class DagannothBabyNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {

    private var targetPlayer: Player? = null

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

    override fun handleTickActions() {
        val player = targetPlayer
        if (player != null && isActive && player.isActive &&
            !DeathTask.isDead(this) && !DeathTask.isDead(player) &&
            !player.locks.isInteractionLocked() &&
            !properties.combatPulse.isAttacking &&
            location.withinDistance(player.location, AGGRESSION_RADIUS)
        ) {
            attack(player)
        }
        super.handleTickActions()
    }

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = DagannothBabyNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.DAGANNOTH_3591)

    companion object {
        private const val AGGRESSION_RADIUS = 20
    }

    override fun finalizeDeath(killer: Entity?) {
        if (killer is Player) {
            setQuestStage(killer, Quests.HORROR_FROM_THE_DEEP.questName, 60)
            clearHintIcon(killer)
            queueScript(killer, 1, QueueStrength.SOFT) {
                face(findNPC(NPCs.JOSSIK_1335)).also {
                    openDialogue(killer, JossikLighthouseDialogue())
                }
                return@queueScript stopExecuting(killer)
            }
        }
        clear()
        super.finalizeDeath(killer)
    }
}
