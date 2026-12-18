package content.global.random.event.frog_princess

import content.data.GameAttributes
import core.api.getAttribute
import core.api.queueScript
import core.api.stopExecuting
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the dialogue plugin used for the Prince/Princess NPC.
 * @author szu
 */
@Initializable
class FrogPrincessDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        val event = getAttribute(player, GameAttributes.KTF_KISS_FAIL, 0)
        if (event == 0) {
            when (stage) {
                0 -> npc(Chathead.OLD_SAD, "${player!!.username}, you must help me! I have been turned", "into a frog by a well-meaning wizard who suffers from", "an unfortunate obsession with frogs.").also { stage++ }
                1 -> npcl(Chathead.OLD_NORMAL, "The only thing that will restore my true form is a kiss.").also { stage++ }
                2 -> player(Chathead.LAUGH, "Excuses, excuses!", "Okay, if that's what you want...").also { stage ++ }
                3 -> {
                    end()
                    npc.locks.lockMovement(20)
                    FrogUtils.kissTheFrog(player, npc)
                    stage = END_DIALOGUE
                }
            }
        } else {
            when (stage) {
                0 -> npcl(Chathead.OLD_SAD, "Hmph. Have you come to apologize for ignoring me?").also { stage++ }
                1 -> playerl(Chathead.OLD_NORMAL, "I'm very sorry. Please change me back!").also { stage++ }
                2 -> npcl(Chathead.OLD_NORMAL, "All right. But in future be more polite.").also { stage++ }
                3 -> {
                    end()
                    queueScript(player, 1, QueueStrength.SOFT) { _ ->
                        FrogUtils.cleanup(player!!)
                        playerl(Chathead.ANGRY_WITH_SMILE, "No, I haven't.")
                        return@queueScript stopExecuting(player)
                    }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.FROG_403, FrogUtils.ROYAL_FROG_NPC)
}
