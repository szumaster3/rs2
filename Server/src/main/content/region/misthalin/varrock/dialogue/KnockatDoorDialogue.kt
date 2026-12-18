package content.region.misthalin.varrock.dialogue

import core.api.lock
import core.api.sendNPCDialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.tools.BLUE
import core.tools.END_DIALOGUE

/**
 * Represents the Knock at Door dialogue.
 */
class KnockatDoorDialogue : DialogueFile() {
    override fun handle(
        componentID: Int,
        buttonID: Int,
    ) {
        val npcId = if (player!!.location.x == 3182) 45 else 44
        when (stage) {
            0 -> player("I don't think I'm ever going to be allowed in there.").also { stage++ }
            1 -> {
                lock(player!!, 3)
                interpreter!!.sendPlainMessage(true, "", BLUE + "Knock knock...")
                Pulser.submit(
                    object : Pulse(3, player) {
                        override fun pulse(): Boolean {
                            sendNPCDialogue(player!!, npcId, "Who's there?", Chathead.ANNOYED).also { stage++ }
                            return true
                        }
                    },
                )
            }
            2 -> options("I'm " + player!!.username + ". Please let me in.", "Boo.", "Kanga.", "Thank.", "Doctor.").also { stage++ }
            3 -> when (buttonID) {
                1 -> player(Chathead.NEUTRAL, "I'm " + player!!.username + ". Please let me in.").also { stage = 10 }
                2 -> player(Chathead.NEUTRAL, "Boo.").also { stage = 20 }
                3 -> player(Chathead.NEUTRAL, "Kanga.").also { stage = 30 }
                4 -> player(Chathead.NEUTRAL, "Thank.").also { stage = 40 }
                5 -> player(Chathead.NEUTRAL, "Doctor.").also { stage = 50 }
            }
            10 -> sendNPCDialogue(player!!, npcId, "No. Staff only beyond this point. You can't come in here.", Chathead.ANNOYED).also { stage = END_DIALOGUE }
            20 -> sendNPCDialogue(player!!, npcId, "Boo who?").also { stage++ }
            21 -> player(Chathead.NEUTRAL, "There's no need to cry!").also { stage++ }
            22 -> sendNPCDialogue(player!!, npcId, "What? I'm not... oh, just go away!", Chathead.ANNOYED).also { stage = END_DIALOGUE }
            30 -> sendNPCDialogue(player!!, npcId, "Kanga who?").also { stage++ }
            31 -> player(Chathead.NEUTRAL, "No, 'kangaroo'.").also { stage++ }
            32 -> sendNPCDialogue(player!!, npcId, "Stop messing about and go away!", Chathead.ANNOYED).also { stage = END_DIALOGUE }
            40 -> sendNPCDialogue(player!!, npcId, "Thank who?").also { stage++ }
            41 -> player(Chathead.NEUTRAL, "You're welcome!").also { stage++ }
            42 -> sendNPCDialogue(player!!, npcId, "Stop it!", Chathead.ANNOYED).also { stage = END_DIALOGUE }
            50 -> sendNPCDialogue(player!!, npcId, "Doctor. wh.. hang on, I'm not falling for that one again! Go away.", Chathead.ANNOYED).also { stage = END_DIALOGUE }
        }
    }
}
