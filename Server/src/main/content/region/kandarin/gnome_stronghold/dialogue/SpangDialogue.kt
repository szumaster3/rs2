package content.region.kandarin.gnome_stronghold.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Spang dialogue.
 */
@Initializable
class SpangDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.OLD_NORMAL, "I hate this job. All the other staff are so happy all the time. It depresses me.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> playerl(Chathead.FRIENDLY, "Why don't you get a new job?").also { stage++ }
            1 -> npcl(Chathead.OLD_NORMAL, "I can't find any other work. I wanted to be a Gnomeball player but I wasn't big enough. I came up with some clever tricks using my feet, but I was told they weren't fit for gnomeball.").also { stage++ }
            2 -> npcl(Chathead.OLD_NORMAL, "'Gnomeball is played with the hands,' they said. Well, even Mad Donna isn't as good as I am with my feet.").also { stage++ }
            3 -> options("Can you show me your tricks?", "Who is Mad Donna?", "Goodbye.").also { stage++ }
            4 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Can you show me your tricks?").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "Who is Mad Donna?").also { stage = 6 }
                3 -> playerl(Chathead.FRIENDLY, "Goodbye.").also { stage = 8 }
            }
            5 -> npcl(Chathead.OLD_NORMAL, "I'd love to, but I'm supposed to be at work right now. Besides, the other gnomes laugh at me. They don't appreciate skill when they see it!").also { stage = 3 }
            6 -> npcl(Chathead.OLD_NORMAL, "Mad Donna is a genius with a gnomeball! She invented a trick using everything except the hands to control a gnomeball. It's called the Mad Donna Seven.").also { stage++ }
            7 -> npcl(Chathead.OLD_NORMAL, "Other gnomes call her mad because her trick doesn't involve holding the gnomeball. But she's my inspiration to invent new and exciting tricks!").also { stage = 3 }
            8 -> npcl(Chathead.OLD_NORMAL, "OK, whatever.").also { stage++ }
            9 -> playerl(Chathead.HALF_ASKING, "Aren't you going to wish me a nice day?").also { stage++ }
            10 -> npcl(Chathead.OLD_NORMAL, "Have a day. It can be nice if you can be bothered. I know I can't.").also { stage++ }
            11 -> playerl(Chathead.NEUTRAL, "... nice.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SpangDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SPANG_4575)
}