package content.region.kandarin.camelot.quest.grail.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.world.map.Location
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Fisherman dialogue.
 *
 * # Relations
 * - [Holy Grail][content.region.kandarin.camelot.quest.grail.HolyGrail]
 */
class FishermanDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.GRAIL_FISHERMAN_219)

        when (stage) {
            0 -> npcl(Chathead.NEUTRAL, "Hi! I don't get many visitors here!").also { stage++ }
            1 -> showTopics(
                Topic(Chathead.NEUTRAL, "How's the fishing?", 2),
                Topic(Chathead.NEUTRAL, "Any idea how to get into the castle?", 5),
                Topic(Chathead.NEUTRAL, "Yes, well, this place is a dump.", 10),
            )
            2 -> npcl(Chathead.NEUTRAL, "Not amazing. Not many fish can live in this gungey stuff. I remember when this was a pleasant river teeming with every sort of fish...").also { stage = END_DIALOGUE }
            5 -> npcl(Chathead.NEUTRAL, "Why, that's easy!").also { stage++ }
            6 -> npcl(Chathead.NEUTRAL, "Just ring one of the bells outside.").also { stage++ }
            7 -> playerl(Chathead.NEUTRAL, "...I didn't see any bells.").also { stage++ }
            8 -> npcl(Chathead.NEUTRAL, "You must be blind then. There's ALWAYS bells there when I go to the castle.").also {
                val loc = Location.create(2762, 4694, 0)
                if (GroundItemManager.get(Items.GRAIL_BELL_17, loc, player!!) == null) {
                    GroundItemManager.create(Item(Items.GRAIL_BELL_17, 1), loc, player!!)
                }
                stage = END_DIALOGUE
            }
            10 -> npcl(Chathead.NEUTRAL, "This place used to be very beautiful, however, as our king grows old and weak, the land seems to be dying too.").also { stage = END_DIALOGUE }
        }
    }
}
