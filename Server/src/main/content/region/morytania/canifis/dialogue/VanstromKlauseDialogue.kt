package content.region.morytania.canifis.dialogue

import content.data.Quests

import content.region.morytania.canifis.quest.route.dialogue.VanstromKlauseQuestDialogue
import core.api.getQuestStage
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Vanstrom Klause dialogue.
 * @author 'Vexia (original VanstromKlause)
 */
@Initializable
class VanstromKlauseDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HALF_GUILTY, "Hello there, how goes it stranger?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> playerl(Chathead.HALF_GUILTY, "Quite well thanks for asking, how about you?").also { stage++ }
            1 -> npcl(Chathead.HALF_GUILTY, "Quite well my self.").also { stage++ }
            2 -> {
                when {
                    getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE.questName) in 1..2 -> {
                        openDialogue(player, VanstromKlauseQuestDialogue(), npc)
                    }
                    else -> end()
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = VanstromKlauseDialogue(player)

    override fun getIds(): IntArray = intArrayOf(2020, NPCs.ROUTE_VANSTROM_KLAUSE_SITTING_1577)
}
