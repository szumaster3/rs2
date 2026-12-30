package content.region.morytania.port_phasmatys.dialogue

import content.data.Quests

import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.dialogue.OldManAhoyDialogue
import core.api.getQuestStage
import core.api.isQuestComplete
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Old Man dialogue.
 */
@Initializable
class OldManDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        when {
            isQuestComplete(player, Quests.GHOSTS_AHOY.questName) -> player("How is it going?").also { stage = 5 }
            getQuestStage(player, Quests.GHOSTS_AHOY.questName) >= 4 -> openDialogue(player, OldManAhoyDialogue())
            else -> player("What are you doing on this shipwreck?")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.HALF_GUILTY, "Shipwreck?!? Not shipwreck, surely not! Just in port, that's all!").also { stage++ }
            1 -> player("Don't be silly - half the ship's missing!").also { stage++ }
            2 -> npcl(Chathead.HALF_GUILTY, "No no no - the captain's just waiting for the wind to change, then we're off!").also { stage++ }
            3 -> player("You mean the skeleton sitting here in this chair?").also { stage++ }
            4 -> npcl(Chathead.HALF_GUILTY, "You must show more respect to the Captain.").also { stage = END_DIALOGUE }
            5 -> npcl(Chathead.HAPPY, "Wonderful, wonderful! Mother's coming to get me!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = OldManDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.AHOY_OLDMAN_1696)
}
