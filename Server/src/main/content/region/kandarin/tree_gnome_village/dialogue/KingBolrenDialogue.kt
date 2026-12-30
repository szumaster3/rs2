package content.region.kandarin.tree_gnome_village.dialogue

import content.data.Quests

import content.region.kandarin.tree_gnome_village.quest.tree_gnome_village.dialogue.KingBolrenDialogueFile
import core.api.addItemOrDrop
import core.api.hasAnItem
import core.api.isQuestComplete
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the King Bolren dialogue.
 */
@Initializable
class KingBolrenDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (isQuestComplete(player, Quests.TREE_GNOME_VILLAGE.questName)) {
            playerl(Chathead.FRIENDLY, "Hello again Bolren.")
        } else {
            end()
            openDialogue(player, KingBolrenDialogueFile())
        }
        return true
    }

    override fun handle(
        componentID: Int,
        buttonID: Int,
    ): Boolean {
        var hasAnGnomeAmulet = hasAnItem(player, Items.GNOME_AMULET_589).container != null
        when (stage) {
            0 -> if (!hasAnGnomeAmulet) {
                npc(Chathead.OLD_NORMAL, "Well hello, it's good to see you again.").also { stage++ }
            } else {
                npcl(Chathead.OLD_NORMAL, "Thank you for your help traveler.").also { stage = END_DIALOGUE }
            }
            1 -> player(Chathead.SAD, "I've lost my amulet.").also { stage++ }
            2 -> npc(Chathead.OLD_NORMAL, "Oh dear. Here, take another. We are truly indebted", "to you.").also { stage++ }
            3 -> {
                end()
                if (hasAnItem(player, Items.GNOME_AMULET_589).container == null) {
                    addItemOrDrop(player, Items.GNOME_AMULET_589)
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = KingBolrenDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.KING_BOLREN_469)
}