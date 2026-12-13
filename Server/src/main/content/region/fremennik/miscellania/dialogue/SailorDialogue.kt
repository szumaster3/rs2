package content.region.fremennik.miscellania.dialogue

import content.region.fremennik.rellekka.plugin.FremennikBoat
import content.region.fremennik.rellekka.plugin.Travel
import content.data.Quests
import core.api.requireQuest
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
            0 -> npcl(FaceAnim.HAPPY, "Hello brother ${player!!.username}. If you are ready to jump aboard, we're all ready to set sail with the tide!").also { stage++ }
            1 -> options("Let's go!", "Actually no.").also { stage++ }
            2 -> when (buttonId) {
                1 -> {
                    end()
                    if (!requireQuest(player, Quests.THE_FREMENNIK_TRIALS.questName, "")) return true
                    if (npc.id == NPCs.VIKING_SAILOR_1304) {
                        FremennikBoat.sail(player!!, Travel.MISC_TO_RELLEKKA)
                    } else {
                        FremennikBoat.sail(player!!, Travel.RELLEKKA_TO_MISC)
                    }
                }

                2 -> npc("Okay. Suit yourself.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SailorDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.VIKING_SAILOR_1304)
}
