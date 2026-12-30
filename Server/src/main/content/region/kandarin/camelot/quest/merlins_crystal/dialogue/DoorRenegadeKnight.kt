package content.region.kandarin.camelot.quest.merlins_crystal.dialogue

import core.api.sendDialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Door Renegade Knight dialogue.
 *
 * # Relations
 * - [Merlin Crystal][content.region.kandarin.camelot.quest.merlins_crystal.MerlinCrystal]
 */
class DoorRenegadeKnight : DialogueFile() {
    var STAGE_NO = 10

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.RENEGADE_KNIGHT_237)

        when (stage) {
            0 -> {
                if (player!!.location.x >= 2764) {
                    playerl(
                        Chathead.THINKING,
                        "Uh... I don't think anyone outside will answer me if I knock on the door...",
                    )
                    stage = END_DIALOGUE
                } else {
                    sendDialogue(player!!, "You knock at the door. You hear a voice from inside...")
                    stage++
                }
            }

            1 -> {
                npcl(Chathead.ANGRY, "Yes? What do you want?")
                stage++
            }

            2 -> {
                playerl(Chathead.NEUTRAL, "Um...")
                stage++
            }

            3 -> {
                showTopics(
                    Topic(Chathead.ANGRY, "Pizza Delivery!", 5),
                    Topic("Have you ever thought about letting Saradomin into your life?", STAGE_NO),
                    Topic("Can I interest you in some double glazing?", 15),
                    Topic("Would you like to buy some lucky heather?", STAGE_NO),
                )
            }

            5 -> {
                npcl(Chathead.NEUTRAL, "We didn't order any Pizza. Get lost!")
                stage = END_DIALOGUE
            }

            10 -> {
                npcl(Chathead.ANGRY, "No. Go away.")
                stage = END_DIALOGUE
            }

            15 -> {
                npc(Chathead.ANGRY, "No. Get out of here before I run you through.")
                stage++
            }

            16 -> {
                sendDialogue(player!!, "It looks like you'll have to find another way in...")
                stage = END_DIALOGUE
            }
        }
    }
}
