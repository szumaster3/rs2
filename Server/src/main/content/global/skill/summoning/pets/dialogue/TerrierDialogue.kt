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
 * Represents the TerrierDialogue.
 * Source: https://runescape.wiki/index.php?oldid=36345973
 */
@Initializable
class TerrierDialogue(player: Player? = null) : Dialogue(player) {

    private var branch = -1

    private val babyIds = intArrayOf(
        NPCs.LORE_DOG_TERRIER_PUPPY_1_6958,
        NPCs.LORE_DOG_TERRIER_PUPPY_2_7237,
        NPCs.LORE_DOG_TERRIER_PUPPY_3_7239
    )

    private val adultIds = intArrayOf(
        NPCs.LORE_DOG_TERRIER_1_6959,
        NPCs.LORE_DOG_TERRIER_2_7238,
        NPCs.LORE_DOG_TERRIER_3_7240
    )

    private val adultResidentIds = intArrayOf(
        NPCs.POH_DOG_TERRIER_1_9190,
        NPCs.POH_DOG_TERRIER_2_9191,
        NPCs.POH_DOG_TERRIER_3_9192
    )

    override fun newInstance(player: Player?): Dialogue = TerrierDialogue(player)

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
            0 -> { npc(FaceAnim.CHILD_NORMAL, "Yipyip yip yap yip yip!", "(Are we going shomeplache intereshting?)") }
            1 -> { npc(FaceAnim.CHILD_NORMAL, "Yipyap yip yap yapyap yip yip?", "(Are we going to get shome shpecial equipment for thish misshion?)") }
            2 -> { npc(FaceAnim.CHILD_NORMAL, "Yap, yappity yap, yap?", "(Sho, what'sh the plan today, M?)") }
            3 -> { npc(FaceAnim.CHILD_NORMAL, "Yipyip yap yap yap yapyapyap!", "(Quickly, letsh get moving. Time ish washting!)") }
            4 -> { npc(FaceAnim.CHILD_NORMAL, "Arf arf yip yap yipyip yap?", "(How are we supposed to shave the world shtanding around here?)") }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Don't you think this place is interesting?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Yipyipyip yap yip yapyap.", "(It'sh hardly what i would call lively, thatsh fer shure.)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "Well, we'll head out in a bit."); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "I don't think I'll have to get anything special and, if I do, it won't be that hard to get a hold of."); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Yipyap.", "(Shure, M. Just checking.)"); stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Why do you keep calling me 'M'?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Yapyap yapyap yip yap.", "('M' ish for mishtress/mashter, of coarshe.)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "Well, that makes sense."); stage = END_DIALOGUE }
            }
            3 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Less haste, more speed!"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Yipyip! Yip yip yap!", "(More hashte AND shpeed! Off we go!)"); stage = END_DIALOGUE }
            }
            4 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "We're sort of shaving..sorry saving the world, if you think about it."); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Yapyap yip!", "(Whatever you shay, M.)"); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(*babyIds, *adultIds)
}
