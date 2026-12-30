package content.region.kandarin.port_khazard.quest.fight_arena.dialogue

import core.api.allInEquipment
import core.api.sendNPCDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Kelvin & Joe dialogue.
 *
 * # Relations
 * - [Fight Arena][content.region.kandarin.port_khazard.quest.fight_arena.FightArena]
 */
@Initializable
class KelvinAndJoeDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.FRIENDLY, "Do you know of a Justin or Jeremy in this arena?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                if (!allInEquipment(player, Items.KHAZARD_HELMET_74, Items.KHAZARD_ARMOUR_75)) {
                    sendNPCDialogue(player, NPCs.FIGHTSLAVE_KELVIN_260, "I have heard of those of whom you speak. But I fear it may be too late.", Chathead.HALF_GUILTY).also { stage = 3 }
                } else {
                    sendNPCDialogue(player, NPCs.FIGHTSLAVE_JOE_261, "If we did, why would we tell you guard?", Chathead.ANNOYED).also { stage++ }
                }
            }
            1 -> sendNPCDialogue(player, NPCs.FIGHTSLAVE_KELVIN_260, "Until our last breath, our every action will be against Khazard. Never will we help you.", Chathead.ANNOYED).also { stage++ }
            2 -> sendNPCDialogue(player, NPCs.FIGHTSLAVE_JOE_261, "I spit on Khazard's grave, and all who do his bidding.", Chathead.ANNOYED).also { stage = END_DIALOGUE }
            3 -> sendNPCDialogue(player, NPCs.FIGHTSLAVE_JOE_261, "It is said that Khazard has a personal vendetta against those two, their time is therefore short.", Chathead.FRIENDLY).also { stage++ }
            4 -> sendNPCDialogue(player, NPCs.FIGHTSLAVE_KELVIN_260, "You're a brave " + (if (player!!.isMale) "Sir" else "Madam") + ". If the guards get you, you'll be in here next.", Chathead.HALF_WORRIED).also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.FIGHTSLAVE_KELVIN_260, NPCs.FIGHTSLAVE_JOE_261)
}
