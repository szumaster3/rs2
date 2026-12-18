package content.region.misthalin.varrock.museum.dialogue

import core.api.sendNPCDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * @author 'Vexia (original TeacherandPupilMuseumDialogue)
 */
@Initializable
class TeacherDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (npc.location.z == 0) {
            sendNPCDialogue(
                player,
                NPCs.VM_FEMALE_SCHOOL_TEACHER_DUMMY_5950,
                "Stop pulling, we've plenty of time to see everything.",
                Chathead.ANGRY,
            )
            stage = 0
        } else {
            sendNPCDialogue(
                player,
                NPCs.SCHOOLGIRL_5951,
                "That man over there talks funny, miss.",
                Chathead.HALF_GUILTY,
            )
            stage = 1
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                sendNPCDialogue(
                    player,
                    NPCs.SCHOOLGIRL_5951,
                    "Aww, but miss, it's sooo exciting.",
                    Chathead.CHILD_FRIENDLY,
                )
                stage = END_DIALOGUE
            }

            1 -> {
                sendNPCDialogue(
                    player,
                    NPCs.VM_FEMALE_SCHOOL_TEACHER_DUMMY_5950,
                    "That's because he's an art critic, dear. They have some very funny ideas.",
                    Chathead.HALF_GUILTY,
                )
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = TeacherDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.VM_TEACHER_GIRL_MULTI_5947)
}
