package content.minigame.barbarian_assault.dialogue

import content.global.ame.event.drill_demon.DrillDemonUtils
import core.api.playAudio
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs
import shared.consts.Sounds

/**
 * Represents the Private Pierreb dialogue.
 */
@Initializable
class PrivatePierrebDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.FRIENDLY, "Hello. So you're just a private?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.FRIENDLY, "Show some respect! It's more than you'll achieve.").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "I beg to differ. I'm in perfect shape!").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "Prove it!").also { stage++ }
            3 -> playerl(Chathead.HALF_GUILTY, "How?").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "Give me five star jumps!").also { stage++ }
            6 -> {
                DrillDemonUtils.animationForTask(DrillDemonUtils.DD_SIGN_JUMP)
                playAudio(player, Sounds.STAR_JUMP_2492, 0, 5)
                stage++
            }
            7 -> npcl(Chathead.FRIENDLY, "Five sit-ups!").also { stage++ }
            8 -> {
                DrillDemonUtils.animationForTask(DrillDemonUtils.DD_SIGN_PUSHUP)
                playAudio(player, Sounds.PRESSUPS_2481, 25, 5)
                stage++
            }
            9 -> npcl(Chathead.FRIENDLY, "Run on the spot!").also { stage++ }
            10 -> {
                DrillDemonUtils.animationForTask(DrillDemonUtils.DD_SIGN_RUN)
                playAudio(player, Sounds.RUNONSPOT_2484, 0, 5)
                stage++
            }

            11 -> npcl(Chathead.NEUTRAL, "Okay. Maybe you have what it takes. Best you speak with the captain.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.PRIVATE_PIERREB_5033)
}
