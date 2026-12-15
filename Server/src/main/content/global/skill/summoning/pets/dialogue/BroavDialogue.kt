package content.global.skill.summoning.pets.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.NPCs

/**
 * Represents the BroavDialogue.
 * Source: https://runescape.wiki/index.php?oldid=36565762
 */
@Initializable
class BroavDialogue(player: Player? = null) : Dialogue(player) {

    private var branch = -1

    private val allIds = intArrayOf(
        NPCs.LORE_BROAV_8491
    )

    private val allResidentIds = intArrayOf(
        NPCs.POH_BROAV_9188
    )

    override fun newInstance(player: Player?): Dialogue = BroavDialogue(player)

    override fun open(vararg args: Any?): Boolean {
        val target = args.firstOrNull() as? NPC ?: return false
        npc = target
        val candidates = when {
            target.id in allIds || target.id in allResidentIds -> intArrayOf(0, 1)
            else -> return false
        }
        if (candidates.isEmpty()) return false
        branch = candidates[RandomFunction.randomInclusive(0, candidates.lastIndex)]
        stage = 0
        when (branch) {
            0 -> { npc(FaceAnim.CHILD_NORMAL, "Oink snort oink squeal oink snort squeal?", "(What would you get if you pushed me down a hill?)") }
            1 -> { npc(FaceAnim.CHILD_NORMAL, "Oink oink snort squeal oink?", "(Why doesn't my tail like mornings?)") }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "I don't know, what?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Oink snort!", "(A bacon roll!)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "..."); stage++ }
                3 -> { npc(FaceAnim.CHILD_NORMAL, "Oink snort oink oink, snort oink.", "(Your jokes aren't much better, you know.)"); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "I don't know, why?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Oink oink snort snort!", "(Because it's t-wirly!)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "..."); stage++ }
                3 -> { npc(FaceAnim.CHILD_NORMAL, "Oink snort oink oink, snort oink.", "(Oh, come on, that's a good joke.)"); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(*allIds)
}
