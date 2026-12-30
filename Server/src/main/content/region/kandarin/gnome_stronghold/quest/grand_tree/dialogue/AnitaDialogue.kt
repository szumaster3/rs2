package content.region.kandarin.gnome_stronghold.quest.grand_tree.dialogue

import content.data.Quests

import core.api.addItemOrDrop
import core.api.getQuestStage
import core.api.sendDialogue
import core.api.sendItemDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Anita dialogue.
 *
 * # Relations
 * [The Grand Tree][content.region.kandarin.gnome_stronghold.quest.grand_tree.TheGrandTree]
 */
@Initializable
class AnitaDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (getQuestStage(player!!, Quests.THE_GRAND_TREE.questName)) {
            in 0..59 -> sendDialogue(player!!, "Anita seems too busy to talk.").also { stage = END_DIALOGUE }
            60 -> {
                if (player!!.hasItem(Item(Items.GLOUGHS_KEY_788)) && stage in 0..2){
                    when (stage) {
                        0 -> npcl(Chathead.OLD_DEFAULT, "Have you taken that key to Glough yet?").also { stage++ }
                        1 -> playerl(Chathead.NEUTRAL, "No, I'm still carrying it around.").also { stage++ }
                        2 -> npcl(Chathead.OLD_DEFAULT, "Oh. Please take it to Glough!").also { stage = END_DIALOGUE }
                    }
                } else {
                    when (stage) {
                        0 -> playerl(Chathead.FRIENDLY, "Hello there.").also { stage++ }
                        1 -> npcl(Chathead.OLD_DEFAULT, "Oh hello, I've seen you with the King.").also { stage++ }
                        2 -> playerl(Chathead.FRIENDLY, "Yes, I'm helping him with a problem.").also { stage++ }
                        3 -> npcl(Chathead.OLD_DEFAULT, "You must know my boyfriend Glough then?").also { stage++ }
                        4 -> playerl(Chathead.FRIENDLY, "Indeed!").also { stage++ }
                        5 -> npcl(Chathead.OLD_DEFAULT, "Could you do me a favour?").also { stage++ }
                        6 -> playerl(Chathead.THINKING, "I suppose so.").also { stage++ }
                        7 -> npcl(Chathead.OLD_DEFAULT, "Please give this key to Glough, he left it here last night.").also { stage++ }
                        8 -> {
                            addItemOrDrop(player!!, Items.GLOUGHS_KEY_788)
                            sendItemDialogue(player!!, Items.GLOUGHS_KEY_788, "Anita gives you a key.")
                            stage = 9
                        }
                        9 -> npcl(Chathead.OLD_DEFAULT, "Thanks a lot.").also { stage++ }
                        10 -> playerl(Chathead.HAPPY, "No...thank you!").also { stage = END_DIALOGUE }
                    }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GRANDTREE_ANITA_672)
}
