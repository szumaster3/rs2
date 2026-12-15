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
 * Represents the ExExParrotDialogue.
 * Source: https://runescape.wiki/index.php?oldid=36598958
 */
@Initializable
class ExExParrotDialogue(player: Player? = null) : Dialogue(player) {

    private var branch = -1

    private val allIds = intArrayOf(
        NPCs.LORE_EX_EX_PARROT_7844
    )

    private val allResidentIds = intArrayOf(
        NPCs.POH_EX_EX_PARROT_9212
    )

    override fun newInstance(player: Player?): Dialogue = ExExParrotDialogue(player)

    override fun open(vararg args: Any?): Boolean {
        val target = args.firstOrNull() as? NPC ?: return false
        npc = target
        val candidates = when {
            target.id in allIds || target.id in allResidentIds -> intArrayOf(0, 1, 2, 3)
            else -> return false
        }
        if (candidates.isEmpty()) return false
        branch = candidates[RandomFunction.randomInclusive(0, candidates.lastIndex)]
        stage = 0
        when (branch) {
            0 -> { npcl(FaceAnim.CHILD_NORMAL, "Braaaa.....cawwww...braaaaaawk..... (What evil looks I get from young and old.)") }
            1 -> { npcl(FaceAnim.CHILD_NORMAL, "Braaaawk kaaaaaw.....braaaaa......wk? (Are we going to a wedding?)") }
            2 -> { npcl(FaceAnim.CHILD_NORMAL, "Braaawk braaaa.....awk. (I have a story for you.)") }
            3 -> { npcl(FaceAnim.CHILD_NORMAL, "Braaaaawrk...braaaawrk craaaaw? (What use be the painted ship upon the painted ocean?)") }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Well, I can't see anything wrong with you, aside from the maggots. Oh, and the smell. And the whole 'blasphemy against life itself' thing."); stage++ }
                1 -> { npcl(FaceAnim.CHILD_NORMAL, "Braaaaaaawk....braaawk... (My Mistress finds me lovely.)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "Who is your mistress?"); stage++ }
                3 -> { npcl(FaceAnim.CHILD_NORMAL, "Bkraaaaaw....caw caw kraaaaaw... (Ye'll not know her; she lives in death.)"); stage++ }
                4 -> { playerl(FaceAnim.FRIENDLY, "Yeah, I tend not to visit there too often."); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Why would we be going to a wedding?"); stage++ }
                1 -> { npcl(FaceAnim.CHILD_NORMAL, "Braaaaawk....craaaaaaw.....k! (Because I like weddings!)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "Well, we aren't going to one today."); stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Oh, what is it?"); stage++ }
                1 -> { npcl(FaceAnim.CHILD_NORMAL, "Braaaaw... (A long one!)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "I don't think I have time for a long story."); stage++ }
                3 -> { npcl(FaceAnim.CHILD_NORMAL, "Braaaw...awk braaaaaaawk bwaaaaaaak. (You'll like it.)"); stage++ }
                4 -> { playerl(FaceAnim.FRIENDLY, "But I have to be somewhere."); stage++ }
                5 -> { npcl(FaceAnim.CHILD_NORMAL, "Craaaaaaaaw craaaaaw? (Why does nobody want to listen to the nightmares of the sea?)"); stage++ }
                6 -> { playerl(FaceAnim.FRIENDLY, "Maybe it makes them seasick?"); stage = END_DIALOGUE }
            }
            3 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Not much, that I can see."); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(*allIds)
}
