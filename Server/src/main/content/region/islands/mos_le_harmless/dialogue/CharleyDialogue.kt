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
 * Represents the Charley dialogue.
 * @author qmqz
 */
@Initializable
class CharleyDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (!inInventory(player, Items.BOOK_O_PIRACY_7144)) {
            player(Chathead.FRIENDLY, "Hello!")
        } else {
            npc(Chathead.HALF_ASKING, "I got fish, you got gold?").also { stage = 10 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.HALF_ASKING, "Arr? Be ye wantin' te go on account with our gang o' fillibusters?").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "The powder monkey be takin' a caulk after gettin' rowdy on bumboo, so there be plenty of room for ye.").also { stage++ }
            2 -> player(Chathead.FRIENDLY, "Riiiiight...").also { stage++ }
            3 -> player(Chathead.FRIENDLY, "I'll just be over here if you need me.").also { stage = END_DIALOGUE }
            10 -> options("Yes.", "Yes, but I don't want your fish.", "What happened to your legs?").also { stage++ }
            11 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "Yes.").also { stage = 80 }
                2 -> player(Chathead.FRIENDLY, "Yes, but I don't want your fish.").also { stage = 20 }
                3 -> player(Chathead.HALF_ASKING, "What happened to your legs?").also { stage = 30 }
            }
            20 -> npcl(Chathead.FRIENDLY, "Then what are ye doin' in a fish shop? Looking fer work?").also { stage++ }
            21 -> player(Chathead.HALF_ASKING, "Possibly, do you have any quests?").also { stage++ }
            22 -> npcl(Chathead.HALF_ASKING, "I dunno, I haven't gone through the last catch yet. What sort of a fish is it?").also { stage++ }
            23 -> player(Chathead.FRIENDLY, "A quest isn't a type of fish!").also { stage++ }
            24 -> npcl(Chathead.FRIENDLY, "Then I don't have any, and yer wastin' my time!").also { stage = END_DIALOGUE }
            30 -> npcl(Chathead.HALF_ASKING, "Ye wanna know what happened to my legs?").also { stage++ }
            31 -> npcl(Chathead.FRIENDLY, "Yer too much of a lilly-livered, hat wearin' landlubber to know what happened to my legs!").also { stage++ }
            32 -> playerl(Chathead.FRIENDLY, "No I'm not! I've seen some freaky stuff! I can take it!").also { stage++ }
            33 -> npcl(Chathead.FRIENDLY, "All right, lad, since yer so insistent, I'll tell ye.").also { stage++ }
            34 -> npcl(Chathead.FRIENDLY, "See, I was clingin' onto a barrel, me ship havin' just had an encounter with this albatross.").also { stage++ }
            35 -> npcl(Chathead.FRIENDLY, "The sea was thrashin' and wild, but not so wild that I didn't see the fins of some sharks closin' in on me.").also { stage++ }
            36 -> npcl(Chathead.FRIENDLY, "I managed to yank a sliver of wood from the barrel just as one of them grabbed me from below, but I slipped down the things throat by about two feet before I managed te kill it.").also { stage++ }
            37 -> player(Chathead.FRIENDLY, "How did you survive?").also { stage++ }
            38 -> npcl(Chathead.FRIENDLY, "A passin' ship saw the sharks and knew there would be survivors in the water. They sent a longboat and picked me up, but not before the sharks had taken off my legs.").also { stage++ }
            39 -> npcl(Chathead.FRIENDLY, "And that lad is why they call me two feet Charley, because they found me jammed two feet down a shark's throat.").also { stage++ }
            40 -> player(Chathead.DISGUSTED, "I think I'm gonna be sick...").also { stage++ }
            41 -> npcl(Chathead.FRIENDLY, "I knew ye couldn't handle the truth!").also { stage = END_DIALOGUE }
            80 -> {
                end()
                openNpcShop(player, NPCs.FEVER_PIRATE_TWO_FEET_CHARLEY_3161)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = CharleyDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FEVER_PIRATE_TWO_FEET_CHARLEY_3161)
}
