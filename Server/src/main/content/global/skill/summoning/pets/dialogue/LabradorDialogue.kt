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
 * Represents the LabradorDialogue.
 * Source: https://runescape.wiki/index.php?oldid=36345969
 */
@Initializable
class LabradorDialogue(player: Player? = null) : Dialogue(player) {

    private var branch = -1

    private val babyIds = intArrayOf(
        NPCs.LORE_DOG_LABRADOR_PUPPY_1_6962,
        NPCs.LORE_DOG_LABRADOR_PUPPY_2_7245,
        NPCs.LORE_DOG_LABRADOR_PUPPY_3_7247
    )

    private val adultIds = intArrayOf(
        NPCs.LORE_DOG_LABRADOR_1_6963,
        NPCs.LORE_DOG_LABRADOR_2_7246,
        NPCs.LORE_DOG_LABRADOR_3_7248
    )

    private val adultResidentIds = intArrayOf(
        NPCs.POH_DOG_LABRADOR_1_9196,
        NPCs.POH_DOG_LABRADOR_2_9197,
        NPCs.POH_DOG_LABRADOR_3_9198
    )

    override fun newInstance(player: Player?): Dialogue = LabradorDialogue(player)

    override fun open(vararg args: Any?): Boolean {
        val target = args.firstOrNull() as? NPC ?: return false
        npc = target
        val candidates = when {
            target.id in babyIds -> intArrayOf(0)
            target.id in adultIds || target.id in adultResidentIds -> intArrayOf(1, 2, 3)
            else -> return false
        }
        if (candidates.isEmpty()) return false
        branch = candidates[RandomFunction.randomInclusive(0, candidates.lastIndex)]
        stage = 0
        when (branch) {
            0 -> { npc(FaceAnim.CHILD_NORMAL, "Yipyip yip yap yipyap, yap!", "(What are we going to do now, eh?)") }
            1 -> { npcl(FaceAnim.CHILD_NORMAL, "Can we play now?") }
            2 -> { npcl(FaceAnim.CHILD_NORMAL, "It wouldn't kill you to throw a stick around, eh?") }
            3 -> { npcl(FaceAnim.CHILD_NORMAL, "I want to get something to eat!") }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "I'm sure I can find us something to do."); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Yapyapyap? Yapyap!", "(Can I play? I want to play!)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "Sure. We can play when I'm finished here, okay?"); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Give me a minute, I have to finish something before we can."); stage++ }
                1 -> { npcl(FaceAnim.CHILD_NORMAL, "What about afterwards?"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "Well we'll have to see, won't we?"); stage++ }
                3 -> { npcl(FaceAnim.CHILD_NORMAL, "Fair enough, eh!"); stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "That's true, and I will but right now I'm busy, okay?"); stage++ }
                1 -> { npcl(FaceAnim.CHILD_NORMAL, "Okay, I know you have biped stuff to get on with, eh."); stage = END_DIALOGUE }
            }
            3 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "You always want something to eat!"); stage++ }
                1 -> { npcl(FaceAnim.CHILD_NORMAL, "I'm a growing dog!"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "You'll have to lay off the food or the only way you will grow is outwards."); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(*babyIds, *adultIds)
}
