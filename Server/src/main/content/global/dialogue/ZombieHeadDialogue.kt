package content.global.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Represents the Zombie head dialogue.
 * @author Vexia
 */
class ZombieHeadDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.BREAK_ZOMB_HEAD_2868)
        when (stage) {
            0 -> options(
                "How did you die?",
                "What is your name?",
                "Can you do any tricks?",
                "Want a new hat?",
                "Want to go scare some people?",
            ).also {
                stage++
            }

            1 -> {
                val nextStages = arrayOf(2, 7, 15, 27, 33)
                val index = buttonID - 1
                if (index in nextStages.indices) {
                    playerl(Chathead.ASKING, "Hey, Head?")
                    stage = nextStages[index]
                }
            }

            2 -> npcl(Chathead.FRIENDLY, "What?").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "How did you die?").also { stage++ }
            4 -> npcl(Chathead.FRIENDLY, "I stuck my neck out for an old friend.").also { stage++ }
            5 -> playerl(Chathead.FRIENDLY, "You shouldn't get so cut up about it.").also { stage++ }
            6 -> npcl(Chathead.FRIENDLY, "Well if I keep it all bottled up I'll turn into a total head case.").also { stage = 40 }

            7 -> npcl(Chathead.ANNOYED, "What?").also { stage++ }
            8 -> playerl(Chathead.FRIENDLY, "What is your name?").also { stage++ }
            9 -> npcl(Chathead.FRIENDLY, "Mumblemumblemumble...").also { stage++ }
            10 -> playerl(Chathead.HALF_ASKING, "What was that?").also { stage++ }
            11 -> npcl(Chathead.ANNOYED, "My name is Edward Cranium.").also { stage++ }
            12 -> playerl(Chathead.HALF_ASKING, "Edd Cranium?").also { stage++ }
            13 -> playerl(Chathead.LAUGH, "Hahahahahahahahahahaha!").also { stage++ }
            14 -> npcl(Chathead.FRIENDLY, "Har har...").also { stage = 40 }

            15 -> npcl(Chathead.ANGRY_WITH_SMILE, "What now?").also { stage++ }
            16 -> playerl(Chathead.FRIENDLY, "Can you do any tricks?").also { stage++ }
            17 -> npcl(Chathead.ANNOYED, "Not any more...").also { stage++ }
            18 -> playerl(Chathead.HALF_ASKING, "How come?").also { stage++ }
            19 -> npcl(Chathead.ANNOYED, "Because I used to be able to do a handstand for over an hour while juggling cannon balls with my feet...").also { stage++ }
            20 -> playerl(Chathead.FRIENDLY, "Wow, you were quite the entertainer.").also { stage++ }
            21 -> npcl(Chathead.ANNOYED, "Yep. Now I can barely roll my eyes...").also { stage++ }
            22 -> playerl(Chathead.FRIENDLY, "I know what you can do!").also { stage++ }
            23 -> npcl(Chathead.HALF_ASKING, "What?").also { stage++ }
            24 -> playerl(Chathead.FRIENDLY, "Vent...").also { stage++ }
            25 -> npcl(Chathead.ANNOYED, "Don't even suggest it!").also { stage++ }
            26 -> playerl(Chathead.FRIENDLY, "Ok.").also { stage = 40 }

            27 -> npcl(Chathead.ANGRY, "Can't I rest in peace?").also { stage++ }
            28 -> playerl(Chathead.FRIENDLY, "No!").also { stage++ }
            29 -> playerl(Chathead.HALF_ASKING, "Would you like a new hat?").also { stage++ }
            30 -> npcl(Chathead.ANGRY, "No, but could you screw a handle into the top of my head?").also { stage++ }
            31 -> playerl(Chathead.FRIENDLY, "A handle? Why?").also { stage++ }
            32 -> npcl(Chathead.ANNOYED, "Because currently you wave me about by my hair, and it hurts.").also { stage = 40 }

            33 -> npcl(Chathead.ROLLING_EYES, "Will you ever leave me alone?").also { stage++ }
            34 -> playerl(Chathead.HAPPY, "No!").also { stage++ }
            35 -> playerl(Chathead.HALF_ASKING, "Want to go scare some people?").also { stage++ }
            36 -> npcl(Chathead.OLD_NOT_INTERESTED, "Let's leave it for now.").also { stage++ }
            37 -> playerl(Chathead.ANNOYED, "All right...").also { stage++ }
            38 -> playerl(Chathead.ANNOYED, "We'll quit while we're ahead!").also { stage++ }
            39 -> npcl(Chathead.ANNOYED, "If I try really hard I might be able to will myself deader...").also { stage = 40 }
            40 -> end()
        }
    }
}
