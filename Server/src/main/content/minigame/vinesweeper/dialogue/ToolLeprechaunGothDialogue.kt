package content.minigame.vinesweeper.dialogue

import content.global.activity.evil_tree.EvilTreeRewards
import content.minigame.vinesweeper.plugin.VinesweeperPlugin
import core.api.openInterface
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.NPCs

/**
 * Represents the Tool Leprechaun Goth (Wilderness) dialogue.
 */
@Initializable
class ToolLeprechaunGothDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HAPPY, "Ah, 'tis a foine day to be sure! Can I help ye with tool", "storage, or a trip to Winkin's Farm, or what?")
        stage = 1
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            90 -> {
                end()
                EvilTreeRewards.claim(player!!)
            }
            1 -> showTopics(
                Topic(Chathead.FRIENDLY, "Yes, please.", 10),
                Topic("What tools can you store?", 2, true),
                Topic(Chathead.FRIENDLY, "No thanks, I'll keep hold of my stuff.", 20),
                Topic(Chathead.HALF_ASKING, "Can you take me to Winkin's Farm?", 30),
                Topic("Claim an evil tree reward.", 90, true),
            )
            2 -> playerl(Chathead.HALF_ASKING, "What can you store?").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "We'll hold onto yer rake, yer seed dibber, yer spade, yer secateurs, yer waterin' can and yer trowel - but mind it's not one of them fancy trowels only archaeologists use!").also { stage++ }
            4 -> npcl(Chathead.FRIENDLY, "We'll take a few buckets off yer hands too, and even yer compost and supercompost! There's room in our shed for plenty of compost, so bring it on.").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "Also if ye hands us yer farming produce, we might be able to change it into banknotes.").also { stage++ }
            6 -> npcl(Chathead.FRIENDLY, "So... do ye want to be using the store?").also { stage++ }
            7 -> showTopics(
                Topic(Chathead.FRIENDLY, "Yes, please.", 10),
                Topic("What do you do with the tools you're storing?", 11, true),
                Topic(Chathead.FRIENDLY, "No thanks, I'll keep hold of my stuff.", 20),
                Topic("Can you take me to Winkin's Farm?", 30),
            )
            10 -> {
                end()
                openInterface(player, Components.FARMING_TOOLS_125)
            }
            11 -> playerl(Chathead.HALF_THINKING, "What do you do with the tools you're storing? They can't possibly all fit in your pockets!").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "We leprechauns have a shed where we keep 'em. It's a magic shed, so ye can get yer items back from any of us leprechauns whenever ye want. Saves ye havin' to carry loads of stuff around the country!").also { stage++ }
            13 -> npcl(Chathead.ASKING, "So... do ye want to be using the store?").also { stage = 1 }
            20 -> npcl(Chathead.FRIENDLY, "Ye must be dafter than ye look if ye likes luggin' yer tools everywhere ye goes!").also { stage = END_DIALOGUE }
            30 -> {
                end()
                VinesweeperPlugin.Companion.VinesweeperTeleport.teleport(npc!!, player!!)
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.SUM1_GOTH_LEPRECHAUN_8000)
}