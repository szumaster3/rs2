package content.global.skill.summoning.pets.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.NPCs

/**
 * Represents the DalmatianDialogue.
 * Source: https://runescape.wiki/index.php?oldid=36345977
 */
@Initializable
class DalmatianDialogue(player: Player? = null) : Dialogue(player) {

    private var branch = -1

    private val babyIds = intArrayOf(
        NPCs.LORE_DOG_DALMATION_PUPPY_1_6964,
        NPCs.LORE_DOG_DALMATION_PUPPY_2_7249,
        NPCs.LORE_DOG_DALMATION_PUPPY_3_7251
    )

    private val adultIds = intArrayOf(
        NPCs.DALMATIAN_6965,
        NPCs.DALMATIAN_7250,
        NPCs.DALMATIAN_7252
    )

    private val adultResidentIds = intArrayOf(
        NPCs.DALMATIAN_9199,
        NPCs.DALMATIAN_9200,
        NPCs.DALMATIAN_9201
    )

    override fun newInstance(player: Player?): Dialogue = DalmatianDialogue(player)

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
            0 -> { npc(Chathead.CHILD_NORMAL, "Yipyipyip!", "(Hello!)") }
            1 -> { npc(Chathead.CHILD_NORMAL, "Woof!", "(Hey!)") }
            2 -> { npc(Chathead.CHILD_NORMAL, "Woofwoof woof?", "(Whatcha doin'?)") }
            3 -> { npc(Chathead.CHILD_NORMAL, "Woofwoof woof woof!", "(I'm a good dog!)") }
            4 -> { npc(Chathead.CHILD_NORMAL, "Woofwoof woof woof!", "(Pay attention to me!)") }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Hello there!"); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Yipyapyipyipyap!", "(Pay attention to me!)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "I am!"); stage++ }
                3 -> { npc(Chathead.CHILD_NORMAL, "Yapyapyapyap!", "(Yay!)"); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "What is it?"); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Woof woof!", "(Hello!)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "Hello?"); stage++ }
                3 -> { npc(Chathead.CHILD_NORMAL, "Woof! Woof!", "(Yay! Hello!)"); stage++ }
                4 -> { playerl(Chathead.FRIENDLY, "Simple things for simple minds, I suppose."); stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Nothing much. I'll be done in a little while."); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Woofwoofwoof woof woofwoof!", "(Then it's playtime?)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "It certainly will be."); stage = END_DIALOGUE }
            }
            3 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Yes, you are!"); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Woof!", "(Hooray!)"); stage = END_DIALOGUE }
            }
            4 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "I am, I am! What do you want?"); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Woof woof woofwoof woof woof!", "(For you to pay attention to me!)"); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(*babyIds, *adultIds)
}
