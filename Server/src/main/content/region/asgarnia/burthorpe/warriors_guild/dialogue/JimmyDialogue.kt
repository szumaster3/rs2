package content.region.asgarnia.burthorpe.warriors_guild.dialogue

import core.api.removeAttribute
import core.api.sendDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Jimmy dialogue.
 */
@Initializable
class JimmyDialogue(player: Player? = null) : Dialogue(player) {
    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val earned = player.getAttribute("wg:keg-tokens", 0)
        if (earned > 0) {
            player.savedData.activityData.updateWarriorTokens(earned)
            removeAttribute(player, "wg:keg-tokens")
            npcl(Chathead.DRUNK, "You've earned $earned tokensh! Ask a games master to collect 'em.")
        } else npc(Chathead.DRUNK, "'Ello there.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> showTopics(
                Topic("Tell me about this room.", 1, false),
                Topic("Tell me how to balance kegs.", 8, false),
                Topic("How do I earn tokens?", 14, false),
                Topic("Bye!", 20, false),
            )
            1 -> npcl(Chathead.DRUNK, "Well... s'like thish... Thish here'sh a shtore room right?").also { stage++ }
            2 -> playerl(Chathead.HALF_THINKING, "A store room, you mean?").also { stage++ }
            3 -> npcl(Chathead.DRUNK, "That'sh what I shaid! *HIC* A shtore room.... Now technic'ly shpeaking, I should be outshide guarding it...").also { stage++ }
            4 -> playerl(Chathead.HALF_THINKING, "But you just nipped in to have a quick drink?").also { stage++ }
            5 -> npcl(Chathead.DRUNK, "Yep... and to practish.").also { stage++ }
            6 -> playerl(Chathead.HALF_THINKING, "Practish? I mean.. practise what?").also { stage++ }
            7 -> npcl(Chathead.DRUNK, "Keg balancin. I'm the besht.").also { stage = 0 }

            8 -> npcl(Chathead.DRUNK, "Yer very very shtrange. But.... you pick the keg up, and balance it on yer head, then you pick another keg up and put that on top. S'really very eashy.").also { stage++ }
            9 -> playerl(Chathead.HALF_THINKING, "Eashy?").also { stage++ }
            10 -> npcl(Chathead.DRUNK, "Yesh. Eashy.").also { stage++ }
            11 -> sendDialogue(player, "Jimmy pauses for a short moment, causing the dialogue bar to briefly disappear, before continuing.").also { stage++ }
            12 -> npcl(Chathead.DRUNK, "But you couldn't ever balansh ash many ash meee!").also { stage++ }
            13 -> playerl(Chathead.NOD_YES, "That sounds like a challenge, I'll show you!").also { stage = 0 }

            14 -> npcl(Chathead.DRUNK, "Keg balancin'. S'my challenge.").also { stage++ }
            15 -> playerl(Chathead.HALF_THINKING, "How does that work?").also { stage++ }
            16 -> npcl(Chathead.DRUNK, "Pick up to five kegsh. Keep yer balance and watch yer energy!").also { stage++ }
            17 -> playerl(Chathead.HALF_THINKING, "What do I get for balancing them?").also { stage++ }
            18 -> npcl(Chathead.DRUNK, "Two tokensh per keg. Talk to me when yer done, then claim 'em from a games master.").also { stage++ }
            19 -> playerl(Chathead.NEUTRAL, "Right, I'll give it a try.").also { stage = 0 }

            20 -> npcl(Chathead.DRUNK, "Shure you wouldn't like an ickle drinkie fore yer go?").also { stage++ }
            21 -> player("No thanks, got things to do, people to see, tokens", "to earn...").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.JIMMY_4298)
}
