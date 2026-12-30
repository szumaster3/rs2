package content.region.islands.mos_le_harmless.dialogue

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
 * Represents the Joe dialogue.
 */
@Initializable
class JoeDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player("Hello!")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> if (!inInventory(player, Items.BOOK_O_PIRACY_7144)) {
                npcl(Chathead.HALF_ASKING, "Arr? Be ye wantin' te go on account with our gang o' fillibusters?").also { stage++ }
            } else {
                npc("Whadda ya want?").also { stage = 4 }
            }
            1 -> npcl(Chathead.FRIENDLY, "The powder monkey be takin' a caulk after gettin' rowdy on bumboo, so there be plenty of room for ye.").also { stage++ }
            2 -> player(Chathead.STRUGGLE, "Riiiiight...").also { stage++ }
            3 -> playerl(Chathead.STRUGGLE, "I'll just be over here if you need me.").also { stage = END_DIALOGUE }
            4 -> options("Whadda ya got?", "Nothing! Honest!", "I wanted to know where you got that harpoon hand.").also { stage++ }
            5 -> when (buttonId) {
                1 -> npc("We gots grog and we gots food. Here, take a look.").also { stage = 16 }
                2 -> player("Nothing! Honest!").also { stage = 17 }
                3 -> playerl(Chathead.HAPPY, "I wanted to know where you got that harpoon hand.").also { stage = 6 }
            }
            6 -> npcl(Chathead.HALF_ASKING, "Yer new in town aintcha?").also { stage++ }
            7 -> playerl(Chathead.STRUGGLE, "Newish certainly.").also { stage++ }
            8 -> npcl(Chathead.FRIENDLY, "Well, if ye wants te hear the story, here goes.").also { stage++ }
            9 -> npcl(Chathead.FRIENDLY, "See, I was walkin' along the docks one day, and this fierce storm blew up.").also { stage++ }
            10 -> npcl(Chathead.FRIENDLY, "All of a sudden I turn an there, bearin' down on me is this albatross...").also { stage++ }
            11 -> playerl(Chathead.NEUTRAL, "Sorry to interrupt, but I would just like to clear something up.").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "What? I was just gettin' to the good bit.").also { stage++ }
            13 -> playerl(Chathead.NEUTRAL, "When I said 'I wanted to know where you got that harpoon hand', I meant where did you get it made, or buy it from?").also { stage++ }
            14 -> npcl(Chathead.FRIENDLY, "If ye don't wants to hear the story then I ain't gonna tell ye!").also { stage = END_DIALOGUE }

            16 -> {
                end()
                openNpcShop(player, NPCs.FEVER_HARPOON_JOE_3163)
            }
            17 -> npc("Then stop takin' up me floor space!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = JoeDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FEVER_HARPOON_JOE_3163)
}
