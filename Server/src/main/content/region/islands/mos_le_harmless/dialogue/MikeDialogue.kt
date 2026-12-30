package content.region.islands.mos_le_harmless.dialogue

import core.api.face
import core.api.inInventory
import core.api.openNpcShop
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Mike dialogue.
 */
@Initializable
class MikeDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        face(npc!!, player, 1)
        player("Hello!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> if (!inInventory(player, Items.BOOK_O_PIRACY_7144)) {
                npcl(Chathead.HALF_ASKING, "Arr? Be ye wantin' te go on account with our gang o' fillibusters?").also { stage++ }
            } else {
                npcl(Chathead.HALF_ASKING, "Wanna buy some clothes? Good quality, none of yer rags.").also {
                    stage = 4
                }
            }

            1 -> npcl(Chathead.FRIENDLY, "The powder monkey be takin' a caulk after gettin' rowdy on bumboo, so there be plenty of room for ye.").also { stage++ }
            2 -> player(Chathead.STRUGGLE, "Riiiiight...").also { stage++ }
            3 -> playerl(Chathead.STRUGGLE, "I'll just be over here if you need me.").also { stage = END_DIALOGUE }
            4 -> options("I'll take a look.", "No thanks.").also { stage++ }
            5 -> when (buttonId) {
                1 -> player("I'll take a look.").also { stage = 7 }
                2 -> player("No thanks.").also { stage = 6 }
            }
            6 -> npcl(Chathead.ANNOYED, "Then what are you doin' in my shop? Move along.").also { stage = END_DIALOGUE }
            7 -> {
                end()
                openNpcShop(player, NPCs.FEVER_DODGY_MIKE_3166)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = MikeDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FEVER_DODGY_MIKE_3166)
}
