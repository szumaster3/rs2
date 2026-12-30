package content.region.morytania.port_phasmatys.dialogue

import content.data.Quests

import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.dialogue.RobinDialogueFile
import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.plugin.GhostsAhoyUtils
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Robin dialogue.
 */
@Initializable
class RobinDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val questStage = getQuestStage(player, Quests.GHOSTS_AHOY.questName)
        val hasLongbow = inInventory(player!!, Items.OAK_LONGBOW_845)
        val wonRunedraw = getAttribute(player!!, GhostsAhoyUtils.getSignedBow, false)
        when {
            questStage in 4..79 && (hasLongbow || wonRunedraw) -> openDialogue(player, RobinDialogueFile())
            else -> playerl(Chathead.FRIENDLY, "It's nice to see another human face around here.").also { stage = 1 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            1 -> npcl(Chathead.FRIENDLY, "Leave me be, peasant - I am relaxing.").also { stage++ }
            2 -> playerl(Chathead.FRIENDLY, "Well, that's nice!").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "Do you know who I am?").also { stage++ }
            4 -> playerl(Chathead.FRIENDLY, "I'm sorry, I haven't had the privilege.").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "I, peasant, am Robin, Master Bowman. I am very famous you know.").also { stage++ }
            6 -> playerl(Chathead.FRIENDLY, "Oh, Robin, Master Bowman, I see.").also { stage++ }
            7 -> npcl(Chathead.FRIENDLY, "So have you heard of me?").also { stage++ }
            8 -> playerl(Chathead.FRIENDLY, "No.").also { stage++ }
            9 -> npcl(Chathead.FRIENDLY, "Would you do me a favour? I appear to have run out of bed linen. Can you run along to the innkeeper and get me a clean bedsheet?").also { stage++ }
            10 -> if (!inInventory(player, Items.BEDSHEET_4284)) {
                options("Anything for a famous person such as yourself.", "Go and get it yourself.").also { stage++ }
            } else {
                playerl(Chathead.FRIENDLY, "I've brought you a clean bedsheet, Robin.").also {
                    removeItem(player, Items.BEDSHEET_4284)
                    stage = 14
                }
            }
            11 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Anything for a famous person such as yourself.").also { stage++ }
                2 -> player(Chathead.FRIENDLY, "Go and get it yourself.").also { stage = 13 }
            }
            12 -> npcl(Chathead.FRIENDLY, "Now that sounds more like it. Run along now, get me my sheet.").also { stage = END_DIALOGUE }
            13 -> npcl(Chathead.FRIENDLY, "Oh charming. You just can't get the staff these days.").also { stage = END_DIALOGUE }
            14 -> npcl(Chathead.FRIENDLY, "Well it's about time. Run along now, I need some Robin time.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = RobinDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.AHOY_ROBIN_1694)
}
