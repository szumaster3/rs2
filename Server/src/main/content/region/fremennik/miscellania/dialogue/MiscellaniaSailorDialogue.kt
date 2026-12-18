package content.region.fremennik.miscellania.dialogue

import content.region.fremennik.rellekka.plugin.FremennikBoat
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE

class MiscellaniaSailorDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> playerl(Chathead.ASKING, "Hello. Can I get a ride on your ship?").also { stage++ }
            1 -> npcl(Chathead.HAPPY, "Hello ${if (player!!.isMale) "brother" else "sister"} ${player?.username}. If you are ready to jump aboard, we're all ready to set sail with the tide!").also { stage++ }
            2 -> showTopics(
                Topic("Let's go!", 4),
                Topic("Actually no.", 3)
            )
            3 -> npc("Okay. Suit yourself.").also { stage = END_DIALOGUE }
            4 -> {
                val sailorId = npc!!.id
                end()
                FremennikBoat.sailWithMiscellaniaSailor(player!!, sailorId)
            }
        }
    }
}