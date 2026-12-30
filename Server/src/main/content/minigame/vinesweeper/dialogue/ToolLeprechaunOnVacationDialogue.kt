package content.minigame.vinesweeper.dialogue

import content.global.activity.evil_tree.EvilTreeRewards
import core.api.openInterface
import core.api.openNpcShop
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
 * Represents the Tool Leprechaun (Trollweis) dialogue.
 */
@Initializable
class ToolLeprechaunOnVacationDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.OLD_HAPPY, "Aye, top o' th' mornin' to ya!", "Are ye wantin' help with th' tool store?")
        stage = 2
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            90 -> {
                end()
                EvilTreeRewards.claim(player!!)
            }
            2 -> showTopics(
                Topic(Chathead.NEUTRAL, "Yes please.", 10),
                Topic(Chathead.THINKING, "Why are you sunbathing up a mountain?", 3),
                Topic(Chathead.NEUTRAL, "No thanks, I'll keep hold of my stuff.", 20),
                Topic("Would you like to trade?", 12),
                Topic("Claim an evil tree reward.", 90, true),
            )
            3 -> npcl(Chathead.OLD_HAPPY, "We tool leprechauns work hard, that we do. An'nary a penny do we get in return. So ye cannae begrudge me mah holiday an' a wee drink or twelve!").also { stage++ }
            4 -> playerl(Chathead.THINKING, "Yes, very nice, but why are you sunbathing up a mountain? Surely a beach would be more appropriate?").also { stage++ }
            5 -> npcl(Chathead.OLD_HAPPY, "Ahh, but I likes th' ruggedy mountain, ye see. Also, I ha' a terrible allergy to sand.").also { stage++ }
            6 -> playerl(Chathead.NEUTRAL, "Fair enough, I suppose.").also { stage++ }
            7 -> npcl(Chathead.OLD_HAPPY, "So were ye wantin' help with th' tool store?").also { stage++ }
            8 -> showTopics(
                Topic(Chathead.NEUTRAL, "Yes, please.", 10),
                Topic(Chathead.NEUTRAL, "No thanks, I'll keep hold of my stuff.", 20),
            )
            10 -> {
                end()
                openInterface(player, Components.FARMING_TOOLS_125)
            }
            12 -> npcl(Chathead.OLD_HAPPY, "Sure, have a look.").also { stage++ }
            13 -> {
                end()
                openNpcShop(player, NPCs.MYARM_LEPRECHAUN_4965)
            }
            20 -> npcl(Chathead.OLD_NORMAL, "Ye must be dafter than ye look if ye likes luggin' yer tools everywhere ye goes!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.MYARM_LEPRECHAUN_4965)
}