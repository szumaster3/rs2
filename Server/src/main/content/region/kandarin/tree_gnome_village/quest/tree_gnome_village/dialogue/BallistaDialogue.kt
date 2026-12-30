package content.region.kandarin.tree_gnome_village.quest.tree_gnome_village.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE
import shared.consts.Sounds

class BallistaDialogue : DialogueFile() {
    override fun handle(
        componentID: Int,
        buttonID: Int,
    ) {
        val questStage = getQuestStage(player!!, Quests.TREE_GNOME_VILLAGE.questName)
        if (questStage > 30) {
            when (stage) {
                0 -> sendDialogue(player!!, "The Khazard stronghold has already been breached.").also { stage = END_DIALOGUE }
            }
        } else if (questStage != 30) {
            return
        }

        val tracker1 = getAttribute(player!!, "/save:treegnome:tracker1", false)
        val tracker2 = getAttribute(player!!, "/save:treegnome:tracker2", false)
        val tracker3 = getAttribute(player!!, "/save:treegnome:tracker3", false)

        if (tracker1 && tracker2 && tracker3) {
            when (stage) {
                0 -> playerl("That tracker gnome was a bit vague about the x coordinate! What could it be?").also { stage++ }

                1 -> {
                    setTitle(player!!, 4)
                    sendOptions(player!!, "Enter the x-coordinate of the stronghold", "0001", "0002", "0003", "0004").also { stage++ }
                }
                2 -> {
                    sendDialogue(player!!, "You entered the height and y coordinates you got from the tracker gnomes.")
                    val answer = getAttribute(player!!, "treegnome:xcoord", 1)
                    playAudio(player!!, Sounds.TREEVILLAGE_CATABOW_LAUNCH_3488)
                    when (buttonID) {
                        answer -> {
                            playAudio(player!!, Sounds.TREEVILLAGE_CATABOW_HIT_3487, 1)
                            sendDialogue(player!!, "The huge spear flies through the air and screams down directly into the Khazard stronghold. A deafening crash echoes over the battlefield as the front entrance is reduced to rubble.")
                            setQuestStage(player!!, Quests.TREE_GNOME_VILLAGE.questName, 31)
                        }

                        else -> {
                            sendDialogue(player!!, "The huge spear completely misses the Khazard stronghold!")
                        }
                    }
                    stage = END_DIALOGUE
                }
            }
        } else {
            when (stage) {
                0 -> sendDialogue(player!!, "You enter some random coordinates.").also { stage++ }
                1 -> sendDialogue(player!!, "The huge spear completely misses the Khazard stronghold!").also { stage++ }
                2 -> playerl("I've got no hope of hitting the stronghold without knowing any of the coordinates. Maybe I should ask Montai's tracker gnomes for more coordinates.").also { stage = END_DIALOGUE }
            }
        }
    }
}
