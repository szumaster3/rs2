package content.region.fremennik.rellekka.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Rellekka Hunting Expert dialogue.
 * @author vddcore (original HuntingExpertRellekkaDialogue)
 */
@Initializable
class RellekkaHuntingExpertDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.HAPPY, "Good day, you seem to have a keen eye. " + "Maybe even some hunter's blood in that body of yours?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> showTopics(
                Topic(Chathead.ASKING, "Is there anything you can teach me?", 1),
                Topic(Chathead.NEUTRAL, "Nevermind.", 9)
            )
            1 -> npcl(Chathead.FRIENDLY, "I can teach you how to hunt.").also { stage++ }
            2 -> playerl(Chathead.THINKING, "What kind of creatures can I hunt?").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "Many creatures in many ways. You need to make some traps " + "and catch birds!").also { stage++ }
            4 -> playerl(Chathead.HALF_ASKING, "Birds?").also { stage++ }
            5 -> npcl(Chathead.ANNOYED, "Yes, birds! Like the ones here!").also { stage++ }
            6 -> npcl(Chathead.ANNOYED, "Look. Just... Get some hunting gear and go set up some traps.").also { stage++ }
            7 -> playerl(Chathead.HALF_ROLLING_EYES, "Is that it?").also { stage++ }
            8 -> npcl(Chathead.FURIOUS, "JUST GO DO IT!").also { stage = 9 }
            9 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.HUNTING_POLAR_INFORMATION_5112)
}
