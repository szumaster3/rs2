package content.region.kandarin.guild.legends.dialogue

import core.api.getVarbit
import core.api.sendMessage
import core.api.setVarbit
import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs
import shared.consts.Vars

/**
 *  Represents the Radimus Erkle dialogue.
 */
@Initializable
class RadimusErkleDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(FaceAnim.HALF_GUILTY, "Excuse me a moment won't you. Do feel free to explore the rest of the building.")
        stage = 0
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                end()
                sendMessage(player, "Radimus looks busy...")
                if (getVarbit(player, Vars.VARBIT_QUEST_WHILE_GUTHIX_SLEEPS_TRAPDOOR_STATE_5511) < 2) {
                    setVarbit(player, Vars.VARBIT_QUEST_WHILE_GUTHIX_SLEEPS_TRAPDOOR_STATE_5511, 2, true)
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = RadimusErkleDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.RADIMUS_ERKLE_400)
}
