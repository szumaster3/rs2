package content.region.misthalin.silvarea.npc

import content.data.Quests

import core.api.getQuestStage
import core.api.sendMessage
import core.api.setQuestStage
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * @author 'Vexia
 */
@Initializable
class TempleGuardianNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = TempleGuardianNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.TEMPLE_GUARDIAN_7711)

    override fun checkImpact(state: BattleState) {
        super.checkImpact(state)
        val player = state.attacker
        if (player is Player) {
            if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) != 11) {
                state.neutralizeHits()
                return
            }
            if (state.style == CombatStyle.MAGIC) {
                sendMessage(player, "The dog doesn't seem to be affected.")
                state.neutralizeHits()
            }
        }
    }

    override fun finalizeDeath(killer: Entity) {
        super.finalizeDeath(killer)
        val player = killer as? Player ?: return
        if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) == 11) {
            setQuestStage(player, Quests.PRIEST_IN_PERIL.questName, 12)
        }
    }
}
