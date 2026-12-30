package content.region.kandarin.witchaven.dialogue

import content.data.Quests

import content.region.kandarin.witchaven.quest.sea_slug.dialogue.CarolineDialogueFile
import core.api.isQuestComplete
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Caroline dialogue.
 *
 * # Relations
 * - [Sea Slug quest][content.region.kandarin.witchaven.quest.sea_slug.SeaSlugQuest]
 */
@Initializable
class CarolineDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        // Sea slug dialogue.
        if (!isQuestComplete(player, Quests.SEA_SLUG.questName)) {
            openDialogue(player, CarolineDialogueFile())
        }
        // Post-Quest Dialogue.
        else {
            player(Chathead.FRIENDLY, "Hello again.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.FRIENDLY, "Hello traveller, how are you?").also { stage++ }
            1 -> player(Chathead.FRIENDLY, "Not bad thanks, yourself?").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "I'm good. Busy as always looking after Kent and Kennith but no complaints.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = CarolineDialogue(player)
    override fun getIds(): IntArray = intArrayOf(NPCs.CAROLINE_696)
}
