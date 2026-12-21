package content.region.morytania.canifis.dialogue

import core.api.inEquipment
import core.game.dialogue.Chathead
import core.game.dialogue.Dialogue
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the random Canifis citizens dialogue.
 */
@Initializable
class CanifisCitizenDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            1 -> player(Chathead.HALF_ASKING, "Strange how?").also { stage++ }
            2 -> npc(Chathead.HALF_GUILTY, "Like a human!").also { stage++ }
            3 -> player(Chathead.STRUGGLE, "Oh! Er... I just ate one is why!").also { stage = END_DIALOGUE }
        }
        if (stage != 0) return true

        val randomWithRing = RandomFunction.random(0, 10)
        val randomWithoutRing = RandomFunction.random(10, 18)
        if (inEquipment(player, Items.RING_OF_CHAROS_4202) || inEquipment(player, Items.RING_OF_CHAROS_A_6465)) {
            when (randomWithRing) {
                0 -> npc(Chathead.HALF_GUILTY, "I haven't smelt you around here before...").also { stage = END_DIALOGUE }
                1 -> npc(Chathead.HALF_GUILTY, "If you catch anyone promise me you'll share.").also { stage = END_DIALOGUE }
                2 -> npcl(Chathead.HALF_GUILTY, "You look to me like someone with a healthy taste for blood.").also { stage = END_DIALOGUE }
                3 -> npc(Chathead.HALF_GUILTY, "Fancy going up to the castle for a bit of a snack?").also { stage = END_DIALOGUE }
                4 -> npc(Chathead.HALF_GUILTY, "I have no interest in talking to a pathetic", "meat bag like yourself.").also { stage = END_DIALOGUE }
                5 -> npc(Chathead.HALF_GUILTY, "I bet you have wonderful paws.").also { stage = END_DIALOGUE }
                6 -> npc(Chathead.HALF_GUILTY, "Seen any humans around here?", "I'm v-e-r-y hungry.").also { stage = END_DIALOGUE }
                7 -> npc(Chathead.HALF_GUILTY, "Good day to you, my friend.").also { stage = END_DIALOGUE }
                8 -> npc(Chathead.HALF_GUILTY, "You smell familiar...").also { stage = END_DIALOGUE }
                9 -> npc(Chathead.HALF_GUILTY, "A very miserable day, altogether...", "enjoy it while it lasts.").also { stage = END_DIALOGUE }
            }
        } else {
            when (randomWithoutRing) {
                10 -> npc(Chathead.HALF_GUILTY, "I have no interest in talking to a pathetic", "meat bag like yourself.").also { stage = END_DIALOGUE }
                11 -> npc(Chathead.HALF_GUILTY, "Get lost!").also { stage = END_DIALOGUE }
                12 -> npc(Chathead.HALF_GUILTY, "Leave me alone.").also { stage = END_DIALOGUE }
                13 -> npc(Chathead.HALF_GUILTY, "Have you no manners?").also { stage = END_DIALOGUE }
                14 -> npc(Chathead.HALF_GUILTY, "I don't have anything to give you so leave me alone,", "mendicant.").also { stage = END_DIALOGUE }
                15 -> npc(Chathead.HALF_GUILTY, "I don't have time for this right now.").also { stage = END_DIALOGUE }
                16 -> npc(Chathead.HALF_GUILTY, "Don't talk to me again if you value your life!").also { stage = END_DIALOGUE }
                17 -> npc(Chathead.HALF_GUILTY, "Hmm... you smell strange...").also { stage++ }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = CanifisCitizenDialogue(player)

    override fun getIds(): IntArray = intArrayOf(
        NPCs.BORIS_6026,
        NPCs.IMRE_6027,
        NPCs.YURI_6028,
        NPCs.JOSEPH_6029,
        NPCs.NIKOLAI_6030,
        NPCs.EDUARD_6031,
        NPCs.LEV_6032,
        NPCs.GEORGY_6033,
        NPCs.SVETLANA_6034,
        NPCs.IRINA_6035,
        NPCs.ALEXIS_6036,
        NPCs.MILLA_6037,
        NPCs.GALINA_6038,
        NPCs.SOFIYA_6039,
        NPCs.KSENIA_6040,
        NPCs.YADVIGA_6041,
        NPCs.NIKITA_6042,
        NPCs.VERA_6043,
        NPCs.ZOJA_6044,
        NPCs.LILIYA_6045
    )
}
