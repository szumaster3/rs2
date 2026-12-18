package content.global.skill.summoning.familiar.dialogue.spirit

import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Spirit Dagannoth familiar dialogue.
 */
@Initializable
class SpiritDagannothDialogue(player: Player? = null) : Dialogue(player) {

    private var branch: Int = -1

    override fun newInstance(player: Player?): Dialogue = SpiritDagannothDialogue(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as? NPC ?: return false

        if (branch == -1) branch = (0..3).random()

        stage = when (branch) {
            0 -> 0
            1 -> 5
            2 -> 8
            3 -> 11
            else -> 0
        }

        when (branch) {
            0 -> npc(FaceAnim.CHILD_NEUTRAL, "Grooooooowl graaaaawl raaaawl?", "(Are you ready to surrender to the power of the Deep Waters?)")
            1 -> npc(FaceAnim.CHILD_NEUTRAL, "Groooooowl. Hsssssssssssssss!", "(The Deeps will swallow the lands. None will stand before us!)")
            2 -> npc(FaceAnim.CHILD_NEUTRAL, "Hssssss graaaawl grooooowl, growwwwwwwwwl!", "(Oh how the bleak gulfs hunger for the Day of Rising.)")
            3 -> npc(FaceAnim.CHILD_NEUTRAL, "Raaaawl!", "(Submit!)")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Err, not really."); stage++ }
                1 -> { npc(FaceAnim.CHILD_NEUTRAL, "Rooooowl?", "(How about now?)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "No, sorry."); stage++ }
                3 -> { npc(FaceAnim.CHILD_NEUTRAL, "Rooooowl?", "(How about now?)"); stage++ }
                4 -> { playerl(FaceAnim.FRIENDLY, "No, sorry. You might want to try again a little later."); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                5 -> { playerl(FaceAnim.FRIENDLY, "What if we build boats?"); stage++ }
                6 -> { npc(FaceAnim.CHILD_NEUTRAL, "Hsssssssss groooooowl?", "Hssssshsss grrooooooowl?", "(What are boats? The tasty wooden containers full of meat?)"); stage++ }
                7 -> { playerl(FaceAnim.FRIENDLY, "I suppose they could be described as such, yes."); stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                8 -> { playerl(FaceAnim.FRIENDLY, "My brain hurts when I listen to you talk..."); stage++ }
                9 -> { npc(FaceAnim.CHILD_NEUTRAL, "Raaaaawl groooowl grrrrawl!", "(That's the truth biting into your clouded mind!)"); stage++ }
                10 -> { playerl(FaceAnim.FRIENDLY, "Could you try using a little less truth please?"); stage = END_DIALOGUE }
            }
            3 -> when (stage) {
                11 -> { playerl(FaceAnim.FRIENDLY, "Submit to what?"); stage++ }
                12 -> { npc(FaceAnim.CHILD_NEUTRAL, "Hssssssssss rawwwwwl graaaawl!", "(To the inevitable defeat of all life on the Surface!)"); stage++ }
                13 -> { playerl(FaceAnim.FRIENDLY, "I think I'll wait a little longer before I just keep over and submit, thanks."); stage++ }
                14 -> { npc(FaceAnim.CHILD_NEUTRAL, "Hsssss, grooooowl, raaaaawl.", "(Well, it's your choice, but those that submit first will be eaten first.)"); stage++ }
                15 -> { playerl(FaceAnim.FRIENDLY, "I'll pass on that one, thanks."); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.SPIRIT_DAGANNOTH_6804, NPCs.SPIRIT_DAGANNOTH_6805)
}
