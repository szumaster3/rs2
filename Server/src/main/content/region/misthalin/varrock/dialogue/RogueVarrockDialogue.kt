package content.region.misthalin.varrock.dialogue

import content.data.Quests

import content.region.wilderness.plugin.rogue_castle.RogueCastleDialogue
import core.api.hasRequirement
import core.api.inBorders
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Rogue (Varrock) dialogue.
 */
@Initializable
class RogueVarrockDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (!hasRequirement(player, Quests.SUMMERS_END.questName)) return false
        if (inBorders(player, 3282, 3934, 3287, 3942)) {
            end()
            openDialogue(player, RogueCastleDialogue(), npc)
            return true
        }
        npcl(Chathead.FRIENDLY, "Welcome to my humble abode. What can I do for you?")
        stage = 0
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("You mentioned a business.", "Nothing.").also { stage++ }
            1 -> when (buttonId) {
                1 -> playerl(Chathead.HALF_ASKING, "Up at the Rogues' Castle, you mentioned a business. What was that about?").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "Nothing.").also { stage = END_DIALOGUE }
            }
            2 -> npcl(Chathead.FRIENDLY, "Ah, yes, I run...what do you call it? Something of a little jewellery business. So, if you happen to come across any unenchanted gold jewellery, I'll gladly take it off your hands for a decent sum of coins.").also { stage++ }
            3 -> playerl(Chathead.HALF_ASKING, "Only gold jewellery?").also { stage++ }
            4 -> npcl(Chathead.FRIENDLY, "Correct. I'm not buying anything that isn't beautiful, bright gold. My...eh...clients are picky about that.").also { stage++ }
            5 -> options("I have some right here.", "Alright, I'll remember that.").also { stage++ }
            6 -> when (buttonId) {
                1 -> playerl(Chathead.NEUTRAL, "I have some right here.").also { stage++ }
                2 -> playerl(Chathead.NEUTRAL, "Alright, I'll remember that.").also { stage = END_DIALOGUE }
            }

            7 -> npcl(Chathead.FRIENDLY, "Good, good. Just hand it over and I'll see what I can give for it.").also { stage = END_DIALOGUE }
        }

        return true
    }

    override fun newInstance(player: Player?): Dialogue = RogueVarrockDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SUM2_ROGUE_PRISONER_8122)
}
