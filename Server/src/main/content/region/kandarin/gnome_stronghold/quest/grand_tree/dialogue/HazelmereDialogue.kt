package content.region.kandarin.gnome_stronghold.quest.grand_tree.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Hazelmere dialogue.
 *
 * # Relations
 * [The Grand Tree][content.region.kandarin.gnome_stronghold.quest.grand_tree.TheGrandTree]
 */
@Initializable
class HazelmereDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (getQuestStage(player!!, Quests.THE_GRAND_TREE.questName)) {
            10 -> {
                if (player!!.hasItem(Item(Items.BARK_SAMPLE_783))) {
                    when (stage) {
                        0 -> sendDialogue(player!!, "The mage starts to speak but all you hear is").also { stage++ }
                        1 -> npcl(Chathead.NEUTRAL, "Blah. Blah, blah, blah, blah...blah!").also { stage++ }
                        2 ->
                            sendDialogue(
                                player!!,
                                "You give the bark sample to Hazelmere. The mage carefully examines the sample.",
                            ).also {
                                stage++
                            }
                        3 -> npcl(Chathead.NEUTRAL, "Blah, blah...Daconia...blah, blah.").also { stage++ }
                        4 ->
                            playerl(
                                Chathead.ASKING,
                                "Can you write this down and I'll try and translate it?",
                            ).also { stage++ }
                        5 -> npcl(Chathead.NEUTRAL, "Blah, blah?").also { stage++ }
                        6 ->
                            sendDialogue(
                                player!!,
                                "You make a writing motion. The mages scribbles something down on a scroll. Hazelmere has given you the scroll.",
                            ).also {
                                if (removeItem(player!!, Items.BARK_SAMPLE_783)) {
                                    addItemOrDrop(player!!, Items.HAZELMERES_SCROLL_786)
                                    setQuestStage(player!!, Quests.THE_GRAND_TREE.questName, 20)
                                }
                                stage = END_DIALOGUE
                            }
                    }
                }
            }

            20 -> {
                when (stage) {
                    0 -> npcl(Chathead.NEUTRAL, "Blah, blah....Daconia...blah, blah.").also { stage++ }
                    1 ->
                        sendDialogue(
                            player!!,
                            "You still can't understand Hazelmere. The mage wrote it down for you on a scroll.",
                        ).also {
                            if (hasAnItem(player!!, Items.HAZELMERES_SCROLL_786).container == null) {
                                addItemOrDrop(player!!, Items.HAZELMERES_SCROLL_786)
                            }
                            stage = END_DIALOGUE
                        }
                }
            }

            else -> npcl(Chathead.NEUTRAL, "Blah, blah...blah, blah.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GRANDTREE_HAZELMERE_669)
}
