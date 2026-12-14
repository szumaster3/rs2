package content.region.fremennik.miscellania.dialogue

import content.region.fremennik.rellekka.plugin.FremennikBoat
import core.game.node.entity.npc.NPC
import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class SailorDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        playerl(FaceAnim.ASKING, "Hello. Can I get a ride on your ship?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(FaceAnim.HAPPY, "Hello ${if (player.isMale) "brother" else "sister"} ${player.username}. If you are ready to jump aboard, we're all ready to set sail with the tide!").also { stage++ }
            1 -> options("Let's go!", "Actually no.").also { stage++ }
            2 -> when (buttonId) {
                1 -> {
                    val sailorId = npc.id
                    end()
                    FremennikBoat.sailWithMiscellaniaSailor(player, sailorId)
                }

                2 -> npc("Okay. Suit yourself.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SailorDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.MISC_SAILOR_1385)
}
