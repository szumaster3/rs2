package content.region.fremennik.dialogue

import content.data.Quests

import content.region.fremennik.diary.dialogue.CouncilWorkmanDiaryDialogue
import content.region.fremennik.rellekka.dialogue.CouncilWorkerDialogue
import core.api.getQuestStage
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Council Workman dialogue.
 */
@Initializable
class CouncilWorkmanDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        if (getQuestStage(player, Quests.THE_FREMENNIK_TRIALS.questName) in 1..99) {
            openDialogue(player, CouncilWorkerDialogue(1), npc)
        } else {
            openDialogue(player, CouncilWorkmanDiaryDialogue(), npc)
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean = true

    override fun newInstance(player: Player?): Dialogue = CouncilWorkmanDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.VT_COUNCIL_WORKMEN_1287)
}
