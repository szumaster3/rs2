package content.region.fremennik.lunar_isle.dialogue

import core.api.addItem
import core.api.hasAnItem
import core.api.sendMessage
import core.api.sendChat
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author qmqz
 */
@Initializable
class CabinBoyDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (hasAnItem(player, Items.EMERALD_LENS_9066).exists()) {
            playerl(Chathead.FRIENDLY, "So you've plucked up the courage to come and confront that girl!")
        } else {
            player(Chathead.FRIENDLY, "Hi.").also { stage = 20 }
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.CHILD_FRIENDLY, "That I did, that I did!").also { stage++ }
            1 -> player(Chathead.ASKING, "And?").also { stage++ }
            2 -> npcl(Chathead.CHILD_FRIENDLY, "She turned out to be really nice! She's joining us to become a pirate!").also { stage++ }
            3 -> playerl(Chathead.HALF_WORRIED, "Really? And you're not sceptical about this? You know, after what she did last time?").also { stage++ }
            4 -> npc(Chathead.CHILD_SUSPICIOUS, "She---has---no---spell---on---me.").also { stage++ }
            5 -> player(Chathead.HALF_THINKING, "Huh? Why are you talking like that?").also { stage++ }
            6 -> npc(Chathead.CHILD_THINKING, "Like what?").also { stage++ }
            7 -> playerl(Chathead.HALF_ASKING, "Like someone else was talking for you. Are you sure she hasn't put a spell on you again? Did she wave a watch in front of your face? You know, tell you to look deep into her eyes?").also { stage++ }

            8 -> npc(Chathead.CHILD_SUSPICIOUS, "She---has---no---spell---on---me.").also { stage++ }
            9 -> playerl(Chathead.HALF_THINKING, "I think you've been hypnotised. I wonder what happens if I click my fingers?").also {
                sendChat(player, "*click*").also { stage++ }
            }
            10 -> npc(Chathead.CHILD_SAD, "*Cluck* *cluck* *bwaarrk*").also { stage++ }
            11 -> player(Chathead.WORRIED, "Oh dear. Oh well, I'm sure you'll learn one day.").also { stage = END_DIALOGUE }
            20 -> npc(Chathead.CHILD_FRIENDLY, "I bet you're after another lens!").also { stage++ }
            21 -> player(Chathead.HALF_THINKING, "How could you possibly know that?").also { stage++ }
            22 -> npcl(Chathead.CHILD_FRIENDLY, "Hey, I think I'm learning a thing or two from these Moon Clan ladies.").also { stage++ }
            23 -> options("Please", "No thanks").also { stage++ }
            24 -> when (buttonId) {
                1 -> player(Chathead.HALF_ASKING, "Oi! I need another lens, boy.").also { stage = 25 }
                2 -> player(Chathead.SUSPICIOUS, "I think I'll pass. But thanks..").also { stage = END_DIALOGUE }
            }
            25 -> {
                if (hasAnItem(player, Items.EMERALD_LENS_9066).exists()) {
                    end()
                } else if (!addItem(player, Items.EMERALD_LENS_9066)) {
                    end()
                    sendMessage(player, "You don't have enough inventory space.")
                } else {
                    npc(Chathead.CHILD_FRIENDLY, "Huh, oh ok, I suppose I owe you one.")
                    stage = END_DIALOGUE
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = CabinBoyDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.LUNAR_PIRATE_CABIN_BOY_BASE_CONFIG_4539)
}
