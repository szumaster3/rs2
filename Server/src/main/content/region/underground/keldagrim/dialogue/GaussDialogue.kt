package content.region.underground.keldagrim.dialogue

import core.api.addItemOrDrop
import core.api.inInventory
import core.api.removeItem
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Gauss dialogue.
 */
@Initializable
class GaussDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.OLD_DEFAULT, "I say, I say, a toast to this fine human!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player("What? I mean, err... why?").also { stage++ }
            1 -> npc(Chathead.OLD_DEFAULT, "Why not!").also { stage++ }
            2 -> if (inInventory(player, Items.DWARVEN_STOUT_1913) || inInventory(player, Items.BEER_1917)) {
                player(Chathead.HAPPY, "Why not indeed! Cheers!")
                stage = 4
            } else if (inInventory(player, Items.JUG_OF_WINE_1993)) {
                player(Chathead.FRIENDLY, "Well, I have this jug of wine...")
                stage = 7
            } else {
                player(Chathead.NEUTRAL, "I don't have anything suitable to toast with.").also { stage++ }
            }
            3 -> npc(Chathead.OLD_DEFAULT, "Then go get something from the bar!").also { stage = END_DIALOGUE }
            4 -> if (removeItem(player, Items.DWARVEN_STOUT_1913) || removeItem(player, Items.BEER_1917)) {
                end()
                npc(Chathead.OLD_DEFAULT, "Cheers!")
                addItemOrDrop(player, Items.BEER_GLASS_1919)
            }
            7 -> npc(Chathead.OLD_DEFAULT, "No no, get a pint of beer, jugs of wine aren't", "good to toast with Wine stains are terribly hard", "to wash out of a beard.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = GaussDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.GAUSS_2196)
}
