package content.region.morytania.port_phasmatys.dialogue

import content.data.Quests

import content.region.morytania.port_phasmatys.quest.ghosts_ahoy.dialogue.AkharanuAhoyDialogue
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
 * Represents the Ak haranu dialogue.
 */
@Initializable
class AkharanuDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val questStage = getQuestStage(player, Quests.GHOSTS_AHOY.questName)
        val asked = getAttribute(player!!, GhostsAhoyUtils.akharanuAsked, false)
        // Quest talk: first meeting after the old woman's tea, or when handing over the signed bow.
        // Otherwise fall back to the normal chat/shop dialogue.
        if (questStage in 4..79 && (inInventory(player!!, Items.SIGNED_OAK_BOW_4236) || !asked)) {
            end()
            openDialogue(player, AkharanuAhoyDialogue())
        } else {
            npc(Chathead.FRIENDLY, "Hello, there, friend!")
        }
        return true
    }

    override fun handle(componentId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("Why are you, errr, so stiff?", "Do you sell anything?").also { stage++ }
            1 -> when (buttonId) {
                1 -> player("Why are you, errr, so stiff?").also { stage++ }
                2 -> player("Do you sell anything?").also { stage = 5 }
            }

            2 -> npc(Chathead.FRIENDLY, "I have extremely severe arthritis. It really sucks.").also { stage++ }
            3 -> player("Oh. Well I'm sorry to hear that.").also { stage++ }
            4 -> npc(Chathead.FRIENDLY, "Yes, thank you for your concern.").also { stage = END_DIALOGUE }
            5 -> npc(Chathead.FRIENDLY, "Why, yes I do!").also { stage++ }
            6 -> {
                end()
                openNpcShop(player, NPCs.AHOY_AKHARANU_1688)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = AkharanuDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.AHOY_AKHARANU_1688, NPCs.AK_HARANU_1689)
}
