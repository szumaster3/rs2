package content.region.fremennik.pirates_cove.dialogue

import content.region.fremennik.rellekka.plugin.FremennikBoat
import content.region.fremennik.rellekka.plugin.Travel
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Captain Bentley dialogue.
 * @author Vexia
 */
@Initializable
class CaptainBentleyDialogue(player: Player? = null) : Dialogue(player) {

    companion object {
        fun route(regionId: Int): Travel? = when (regionId) {
            Travel.PIRATES_COVE_TO_LUNAR.location.regionId -> Travel.LUNAR_TO_PIRATES_COVE
            Travel.LUNAR_TO_PIRATES_COVE.location.regionId -> Travel.PIRATES_COVE_TO_LUNAR
            else -> null
        }
    }

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val destination = route(npc.location.regionId) ?: return false
        if (destination == Travel.PIRATES_COVE_TO_LUNAR) {
            player("Can we head to Lunar Isle?")
        } else {
            player("Hi.")
            stage = 2
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc("Sure matey!").also { stage++ }
            1 -> {
                end()
                FremennikBoat.sail(player, Travel.PIRATES_COVE_TO_LUNAR)
            }
            2 -> npc("And you're wanting what now?").also { stage++ }
            3 -> options("Can you take me back to Rellekka please?", "So we're here?").also { stage++ }
            4 -> when (buttonId) {
                1 -> player("Can you take me back to Rellekka please?").also { stage++ }
                2 -> player("So we're here?").also { stage = 7 }
            }
            5 -> npc("I'll take you as far as Pirates' Cove. You'll have to find", "the rest of the way back yourself.").also { stage++ }
            6 -> {
                end()
                FremennikBoat.sail(player, Travel.LUNAR_TO_PIRATES_COVE)
            }
            7 -> npc("Yep. You're free to explore the island. Be careful though,", "the Moon Clan are very powerful, it wouldn't be wise to", "wrong them.").also { stage++ }
            8 -> player("Thanks, i'll keep that seal of passage close.").also { stage++ }
            9 -> end()
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = CaptainBentleyDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.CAPTAIN_BENTLEY_414, NPCs.LUNAR_PIRATE_CAPTAIN_1OP_407, NPCs.LUNAR_PIRATE_CAPTAIN_2OPS_408)
}
