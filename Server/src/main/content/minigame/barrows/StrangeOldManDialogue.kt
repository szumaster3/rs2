package content.minigame.barrows

import core.api.addItemOrDrop
import core.api.inEquipment
import core.api.inInventory
import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.Items

/**
 * Represents the Strange Old Man dialogue.
 */
class StrangeOldManDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> {
                if (inEquipment(player!!, Items.JENNICAS_RING_13566)) {
                    npcl(FaceAnim.NEUTRAL, "The...ring...Jennica...").also { stage++ }
                } else {
                    stage = 4
                    handle(componentID, buttonID)
                }
            }

            // With Jennica's ring in equipment.
            1 -> playerl(FaceAnim.ASKING, "How do you know about Jennica?").also { stage++ }
            2 -> npcl(FaceAnim.NEUTRAL, "Jennica... Dig, dig, dig... Dig...").also { stage++ }
            3 -> playerl(FaceAnim.ASKING, "Dig?").also { stage++ }

            // Default dialogue.
            4 -> {
                when {
                    !inInventory(player!!, Items.SPADE_952) ->
                        npcl(FaceAnim.HALF_ASKING, "Dig, dig, DIG! You want to dig? You need a spade!").also { stage = 50 }

                    RandomFunction.random(2) == 0 ->
                        npcl(FaceAnim.NEUTRAL, "Dig, dig, dig.").also { stage++ }

                    else -> {
                        stage = 5
                        handle(componentID, buttonID)
                    }
                }
            }

            /*
             * Random conversations.
             */

            5 -> when (RandomFunction.random(4)) {
                0 -> npcl(FaceAnim.FURIOUS, "AAAAAAAAARRRRRRGGGGGHHHHHHHH!").also { stage = 10 }
                1 -> npcl(FaceAnim.ASKING, "Pst, wanna hear a secret?").also { stage = 20 }
                2 -> npcl(FaceAnim.NEUTRAL, "Knock, knock.").also { stage = 30 }
                3 -> npcl(FaceAnim.HALF_ASKING, "What? I didn't ask for a book!").also { stage = 40 }
            }

            // 1.
            10 -> options("What's wrong?", "I'll leave you to it then...").also { stage++ }
            11 -> when (buttonID) {
                1 -> playerl(FaceAnim.ASKING, "What's wrong?").also { stage++ }
                2 -> playerl(FaceAnim.STRUGGLE, "I'll leave you to it then...").also { stage = END_DIALOGUE }
            }
            12 -> npcl(FaceAnim.FURIOUS, "AAAAAAAAARRRRRRGGGGGHHHHHHHH!").also { stage = 10 }

            // 2.
            20 -> options("Sure!", "No thanks.").also { stage++ }
            21 -> when (buttonID) {
                1 -> player("Sure!").also { stage++ }
                2 -> player("No thanks.").also { stage = END_DIALOGUE }
            }
            22 -> npcl(FaceAnim.LAUGH, "They're not normal!").also { stage = END_DIALOGUE }

            // 3.
            30 -> playerl(FaceAnim.ASKING, "Who's there?").also { stage++ }
            31 -> npcl(FaceAnim.LAUGH, "A big scary monster, HAHAHAHAHAHAHAHAHAHA!").also { stage++ }
            32 -> playerl(FaceAnim.HALF_ROLLING_EYES, "Okay...").also { stage = END_DIALOGUE }

            // 4.
            40 -> {
                end()
                addItemOrDrop(player!!, Items.CRUMBLING_TOME_4707, 1)
            }

            // Without a spade.
            50 -> playerl(FaceAnim.ASKING, "Yes you're right, I probably do. Where can I get one?").also { stage++ }
            51 -> npcl(FaceAnim.FRIENDLY, "Ohh... Spades have cost me so much hassle - always being pestered for them! I ended up giving in and just putting one at each mound for you forgetful adventurers to use.").also { stage = END_DIALOGUE }
        }
    }
}