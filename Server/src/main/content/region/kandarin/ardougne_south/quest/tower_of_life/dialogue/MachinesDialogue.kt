package content.region.kandarin.ardougne_south.quest.tower_of_life.dialogue

import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE

class MachinesDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl("The machine appears unfinished. You're going to need some materials:").also { stage++ }
            1 -> npcl("4 coloured balls, 3 pieces of metal sheeting and 4 valve wheels").also { stage++ }
            2 -> options("Yes", "No").also { stage++ }
            3 -> when (buttonID) {
                1 -> player("Yes").also { stage = 4 }
                2 -> player("No").also { stage = END_DIALOGUE }
            }
            4 -> npcl("You built the machine! It still needs calibrating, though.").also { stage++ }
            5 -> npcl("The pressure seems to be affected by holes in the pipes. Perhaps I can block them up with the balls.").also { stage = END_DIALOGUE }
            //?
            100 -> npc("The machine is working!").also { stage = END_DIALOGUE }
        }
    }

    class PipeMachineDialogue : DialogueFile() {
        override fun handle(componentID: Int, buttonID: Int, ) {
            when (stage) {
                0 -> npcl("The mahcine appears unfinished. You're going to need some materials:").also { stage++ }
                1 -> npc("6 rivets, 4 metal pipes, and 5 metal rings.").also { stage++ }
                2 -> options("Yes", "No").also { stage++ }
                3 -> when (buttonID) {
                    1 -> player("Yes").also { stage = 4 }
                    2 -> player("No").also { stage = END_DIALOGUE }
                }

                4 -> npcl("You built the machine! It still needs calibrating, though.").also { stage++ }
                5 -> npcl(
                    "Looks like the pipes need connecting, to allow the liquid to travel further up the tower!",
                ).also {
                    stage = END_DIALOGUE
                }

                100 -> npc("The machine is working!").also { stage = END_DIALOGUE }
            }
        }
    }

    class CageDialogue : DialogueFile() {
        override fun handle(
            componentID: Int,
            buttonID: Int,
        ) {
            when (stage) {
                0 -> npcl("The cage appears unfinished. You're going to need some materials:").also { stage++ }
                1 -> npc("5 metal bars and 4 bottles of binding fluid.").also { stage++ }
                2 -> options("Yes", "No").also { stage++ }
                3 -> when (buttonID) {
                    1 -> player("Yes").also { stage = 4 }
                    2 -> player("No").also { stage = END_DIALOGUE }
                }

                4 -> npc("You built the cage!").also { stage++ }
                5 -> npcl("Some of the bars need to be completed - you need to get the sizes correct, though.").also {
                    stage = END_DIALOGUE
                }

                100 -> npc("The cage is complete!").also { stage = END_DIALOGUE }
            }
        }
    }

    class TowerDialogue : DialogueFile() {
        override fun handle(
            componentID: Int,
            buttonID: Int,
        ) {
            when (stage) {
                0 -> npcl("The tower should be in working order now! Best go and tell Effigy!").also {
                    stage = END_DIALOGUE
                }
            }
        }
    }
}
