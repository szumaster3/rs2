package content.region.kandarin.camelot.quest.holy_grail.dialogue

import content.global.activity.wise_old_man_tasks.WomDeliveryPlugin.Companion.handleNpcDelivery
import core.api.openDialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import shared.consts.NPCs

/**
 * Represents the High Priest dialogue.
 *
 * # Relations
 * - [Holy Grail][content.region.kandarin.camelot.quest.holy_grail.HolyGrail]
 */
class HighPriestDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl(Chathead.NEUTRAL, "Many greetings. Welcome to our fair island.").also { stage++ }
            1 -> showTopics(
                Topic("Talk about the Holy Grail.", 2, true),
                Topic("Talk about something else...", 6, true)
            )
            2 -> playerl(Chathead.NEUTRAL, "Hello, I am in search of the Holy Grail.").also { stage++ }
            3 -> npcl(Chathead.NEUTRAL, "The object of which you speak did once pass through holy Entrana. I know not where it is now however.").also { stage++ }
            4 -> npcl(Chathead.NEUTRAL, "Nor do I really care.").also { stage++ }
            5 -> {
                openDialogue(player!!, CroneDialogue(true), NPCs.GRAIL_CRONE_217)
            }
            6 -> {
                end()
                handleNpcDelivery(player!!, npc!!)
            }
        }
    }
}
