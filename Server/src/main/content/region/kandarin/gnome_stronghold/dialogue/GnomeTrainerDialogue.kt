package content.region.kandarin.gnome_stronghold.dialogue

import content.global.skill.agility.courses.AgileReward
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.NPCs

/**
 * Represents the Gnome Trainer dialogue.
 * @author 'Vexia (original GnomeTrainerPlugin)
 */
@Initializable
class GnomeTrainerDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        options("Talk about training.", "Can I talk about rewards?")
        stage = 20
        return true
    }

    private fun training() {
        val rand = RandomFunction.random(0, 3)
        when (rand) {
            0 -> player(Chathead.HALF_GUILTY, "Hello there.").also { stage = 0 }
            1 -> player(Chathead.HALF_GUILTY, "Hello, what is this place?").also { stage = 3 }
            2 -> player(Chathead.HALF_GUILTY, "Hello how are you?").also { stage = 7 }
            3 -> player(Chathead.HALF_GUILTY, "This is fun!").also { stage = 10 }
        }
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            20 -> if (buttonId == 1) training() else npcl(Chathead.OLD_NORMAL, AgileReward.LEGS.claim(player)).also { stage = END_DIALOGUE }
            0 -> npc(Chathead.OLD_NORMAL, "This isn't a grannies' tea party, let's see some sweat", "human. Go! Go! Go!").also { stage = END_DIALOGUE }
            3 -> npc(Chathead.OLD_NORMAL, "This, my friend, is where we train. Here we improve", "out agility. It's an essential skill.").also { stage++ }
            4 -> player(Chathead.HALF_GUILTY, "It looks easy enough.").also { stage++ }
            5 -> npc(Chathead.OLD_NORMAL, "If you complete the course in order from the slippery", "log to the end, your agility will increase much faster", "than by repeating just one obstacle.").also { stage = END_DIALOGUE }
            7 -> npc(Chathead.OLD_NORMAL, "I'm amazed by how much humans chat. The sign over", "there says training area, not pointless conversation area.").also { stage = END_DIALOGUE }
            10 -> npc(Chathead.OLD_NORMAL, "This is training soldier. If you want fun go make some", "cocktails.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = GnomeTrainerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.GNOMETRAINER_162)
}
