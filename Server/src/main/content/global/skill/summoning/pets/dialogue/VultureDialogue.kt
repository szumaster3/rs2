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
 * Represents the VultureDialogue.
 * Source: https://runescape.wiki/index.php?oldid=36567907
 */
@Initializable
class VultureDialogue(player: Player? = null) : Dialogue(player) {

    private var branch = -1

    private val babyIds = intArrayOf(
        NPCs.LORE_VULTURE_CHICK_1_6945,
        NPCs.LORE_VULTURE_CHICK_2_7319,
        NPCs.LORE_VULTURE_CHICK_3_7321,
        NPCs.LORE_VULTURE_CHICK_4_7323,
        NPCs.LORE_VULTURE_CHICK_5_7325,
        NPCs.LORE_VULTURE_CHICK_6_7327
    )

    private val adultIds = intArrayOf(
        NPCs.LORE_VULTURE_1_6946,
        NPCs.LORE_VULTURE_2_7320,
        NPCs.LORE_VULTURE_3_7322,
        NPCs.LORE_VULTURE_4_7324,
        NPCs.LORE_VULTURE_5_7326,
        NPCs.LORE_VULTURE_6_7328
    )

    private val adultResidentIds = intArrayOf(
        NPCs.POH_VULTURE_1_9256,
        NPCs.POH_VULTURE_2_9257,
        NPCs.POH_VULTURE_3_9258,
        NPCs.POH_VULTURE_4_9259,
        NPCs.POH_VULTURE_5_9260,
        NPCs.POH_VULTURE_6_9261
    )

    override fun newInstance(player: Player?): Dialogue = VultureDialogue(player)

    override fun open(vararg args: Any?): Boolean {
        val target = args.firstOrNull() as? NPC ?: return false
        npc = target
        val candidates = when {
            target.id in babyIds -> intArrayOf(0)
            target.id in adultIds || target.id in adultResidentIds -> intArrayOf(1, 2, 3, 4)
            else -> return false
        }
        if (candidates.isEmpty()) return false
        branch = candidates[RandomFunction.randomInclusive(0, candidates.lastIndex)]
        stage = 0
        when (branch) {
            0 -> { npc(FaceAnim.CHILD_NORMAL, "Chirrup!", "(Carry me!)") }
            1 -> { npc(FaceAnim.CHILD_NORMAL, "Awk craaaawawk! Awk craaaawawk!", "(Pay attention to me!)") }
            2 -> { npc(FaceAnim.CHILD_NORMAL, "Craaaawawk?", "(Do you smell that?)") }
            3 -> { npc(FaceAnim.CHILD_NORMAL, "Craaaawk awwwk craaaw?", "(Can we go digging up dead things?)") }
            4 -> { npc(FaceAnim.CHILD_NORMAL, "Awk! Awk!", "(I smell dead people!)") }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Are you tired already?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Chirrrrup twitter!", "(I likes the bag!)"); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Do you have to be that noisy?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Craaaaw!", "(Yes!)"); stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Smell what?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Crawcawwww.", "(Dead Stuff.)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "No, thankfully."); stage = END_DIALOGUE }
            }
            3 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Well, if we do will you stop making that racket?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Craaaawk.", "(I makes no promises.)"); stage = END_DIALOGUE }
            }
            4 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "How often do you smell them?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Craaaaw crawk!", "(All the time...)"); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(*babyIds, *adultIds)
}
