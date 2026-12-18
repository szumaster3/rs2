package content.region.asgarnia.falador.dwarven_mine.dialogue

import core.api.getDynLevel
import core.api.sendOptions
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Mining Guild Dwarf (Mining guild) dialogue.
 * @author 'Vexia (original MiningGuildDwarf)
 */
@Initializable
class MiningGuildDwarfDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.OLD_NORMAL, "Welcome to the Mining Guild.", "Can I help you with anything?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> sendOptions(player, "What would you like to say?", "What have you got in the Guild?", "What do you dwarves do with the ore you mine?", "No thanks, I'm fine.").also { stage++ }
            1 -> when (buttonId) {
                1 -> playerl(Chathead.ASKING, "What have you got in the Guild?").also { stage++ }
                2 -> playerl(Chathead.ASKING, "What do you dwarves do with the ore you mine?").also { stage = 5 }
                3 -> playerl(Chathead.FRIENDLY, "No thanks, I'm fine.").also { stage = END_DIALOGUE }
            }
            2 -> npc(Chathead.OLD_HAPPY, "Ooh, it's WONDERFUL! There are lots of coal rocks,", "and even a few mithril rocks in the guild,", "all exclusively for people with at least level 60 mining", "There's no better mining site anywhere near here.").also { stage++ }
            3 -> playerl(Chathead.HALF_ASKING, "So you won't let me go in there?").also { stage++ }
            4 -> if (getDynLevel(player, Skills.MINING) >= 60) {
                npc(Chathead.OLD_NORMAL, "Yes, you can enter if you wish.").also { stage = END_DIALOGUE }
            } else {
                npc(Chathead.OLD_NORMAL, "Sorry, but the rules are rules. Do some more training", "first.").also { stage = END_DIALOGUE }
            }
            5 -> npc(Chathead.OLD_NORMAL, "What do you think? We smelt it into bars, smith the", "metal to make armour and weapons, then we exchange", "them for goods and services.").also { stage++ }
            6 -> playerl(Chathead.NEUTRAL, "I don't see many dwarves here.").also { stage++ }
            7 -> npc(Chathead.OLD_NORMAL, "No, this is only a mining outpost. We dwarves don't", "much like to settle in human cities. Most of the ore is", "carted off to Keldagrim, the great dwarven city - They've", "got a special blast furnace up there - it makes").also { stage++ }
            8 -> npc(Chathead.OLD_NORMAL, "smelting the ore so much easier. There are plenty of", "dwarven traders working in Keldagrim.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GUILDDWARF_382)
}
