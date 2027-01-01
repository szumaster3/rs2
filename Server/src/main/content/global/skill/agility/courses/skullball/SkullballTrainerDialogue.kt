package content.global.skill.agility.courses.skullball

import content.global.skill.agility.courses.skullball.SkullballCourse.Companion.BALL
import core.api.*
import core.game.dialogue.Chathead
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class SkullballTrainerDialogue(player: Player? = null) : Dialogue(player) {
    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (!anyInEquipment(player, Items.RING_OF_CHAROS_4202, Items.RING_OF_CHAROS_A_6465)) {
            npc(Chathead.WEREWOLF_ANGRY, "Grrr - you don't belong in here, human!")
            stage = END_DIALOGUE
        } else if (getAttribute<NPC?>(player, BALL, null) == null) {
            player(Chathead.HALF_ASKING, "What is this place?")
            stage = 0
        } else {
            player(Chathead.HALF_ASKING, "How many goals have I got left?")
            stage = 2
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.WEREWOLF_NORMAL, "This is the Skullball Course").also { stage++ }
            1 -> npcl(Chathead.WEREWOLF_NORMAL, "Go talk to the boss at the beginning of the course if you'd like a go.").also { stage = END_DIALOGUE }
            2 -> {
                val remaining = 10 - (SkullballCourse.active(player)?.nextObstacle ?: 0)
                val message = if (remaining > 0) "You have $remaining goals left to complete." else "You have the final goal left to complete."
                npc(Chathead.WEREWOLF_NORMAL, message)
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SkullballTrainerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.WEREWOLF_TRAINER_1_1662)
}
