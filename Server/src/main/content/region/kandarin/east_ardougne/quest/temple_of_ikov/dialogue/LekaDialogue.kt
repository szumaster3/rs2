package content.region.kandarin.east_ardougne.quest.temple_of_ikov.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

@Initializable
class LekaDialogue(player: Player? = null) : Dialogue(player) {

    override fun newInstance(player: Player?): Dialogue = LekaDialogue(player)

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> npcl(Chathead.ANGRY, "Who dares to enter the Temple of Ikov!").also { stage++ }
            1 -> showTopics(
                Topic(Chathead.ANGRY, "A mighty hero!", 2),
                Topic(Chathead.FRIENDLY, "A humble pilgrim.", 4),
            )
            2 -> npcl(Chathead.ANGRY, "Pathetic fool! Prepare to die!").also { stage++ }
            3 -> {
                npc!!.attack(player)
                end()
            }
            4 -> npcl(Chathead.ANGRY, "I haven't seen a pilgrim for thousands of years!").also { stage++ }
            5 -> npcl(Chathead.ANGRY, "Temple is closed!").also { stage = END_DIALOGUE }
        }
        return false
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.IKOV_FIREWARRIOR_277)
}
