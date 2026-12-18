package content.region.misthalin.dig_site.dialogue

import core.api.getAttribute
import core.api.setAttribute
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents Elissa dialogue.
 * @author qmqz
 */
@Initializable
class ElissaDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.FRIENDLY, "Hello there.")
        stage = when {
            getAttribute(player, "the-golem:varmen-notes-read", false) -> 90
            getAttribute(player, "the-golem:talked-elissa", false) -> 70
            getAttribute(player, "the-golem:read-elissa-letter", false) -> 50
            else -> 0
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options("What do you do here?", "What is this place?").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.ASKING, "What do you do here?").also { stage = 10 }
                2 -> player(Chathead.ASKING, "What is this place?").also { stage = 20 }
            }
            10 -> npcl(Chathead.FRIENDLY, "I am helping with the dig. I am an expert on Third Age architecture.").also { stage = 99 }
            20 -> npcl(Chathead.ANNOYED, "In the Third Age, this was a great city, which would have put Varrock to shame!").also { stage++ }
            21 -> options("I don't know, Varrock is pretty impressive.", "What happened to the city?").also { stage++ }
            22 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "I don't know, Varrock is pretty impressive.").also { stage = 30 }
                2 -> player(Chathead.ASKING, "What happened to the city?").also { stage = 40 }
            }
            30 -> npcl(Chathead.ANNOYED, "Hmph. I don't think it will look this good when it's been buried in the ground for three thousand years!").also { stage = 99 }
            40 -> npc(Chathead.ANNOYED, "No one knows for sure.").also { stage++ }
            41 -> npcl(Chathead.ANNOYED, "But the The Third Age was a time of destruction, when the gods were violently at war. Many great civilizations were destroyed then.").also { stage = 99 }
            50 -> options("What do you do here?", "What is this place?", "I found a letter in the desert with your name on.").also { stage++ }
            51 -> when (buttonId) {
                1 -> player(Chathead.ASKING, "What do you do here?").also { stage = 10 }
                2 -> player(Chathead.ASKING, "What is this place?").also { stage = 20 }
                3 -> playerl(Chathead.FRIENDLY, "I found a letter in the desert with your name on.").also { stage = 60 }
            }
            60 -> npc(Chathead.AMAZED, "Ah, so you've found the ruins of Uzer.").also { stage++ }
            61 -> npcl(Chathead.AMAZED, "I wrote that letter to my late husband when he was exploring there.").also { stage++ }
            62 -> npcl(Chathead.AMAZED, "That was a great city as well, but the museum could only fund one excavation and this one was closer to home.").also { stage++ }
            63 -> npcl(Chathead.AMAZED, "If you're interested in his expedition, the notes he made are in the library in the Exam Centre.").also {
                setAttribute(player, "/save:the-golem:talked-elissa", true)
                stage = 99
            }
            70 -> options("What do you do here?", "What is this place?", "Where did you say the notes were?").also { stage++ }
            71 -> when (buttonId) {
                1 -> player(Chathead.ASKING, "What do you do here?").also { stage = 10 }
                2 -> player(Chathead.ASKING, "What is this place?").also { stage = 20 }
                3 -> playerl(Chathead.FRIENDLY, "Where did you say the notes were?").also { stage = 80 }
            }
            80 -> npc(Chathead.FRIENDLY, "They're on a bookcase in the Exam Centre.").also { stage = 99 }
            90 -> options("What do you do here?", "What is this place?", "Where is the statuette that Varmen took back from Uzer?").also { stage++ }
            91 -> when (buttonId) {
                1 -> player(Chathead.ASKING, "What do you do here?").also { stage = 10 }
                2 -> player(Chathead.ASKING, "What is this place?").also { stage = 20 }
                3 -> playerl(Chathead.FRIENDLY, "Where is the statuette that Varmen took back from Uzer?").also { stage = 100 }
            }
            100 -> npc(Chathead.ASKING, "The statuette? Oh, yes...").also { stage++ }
            101 -> npcl(Chathead.ANNOYED, "That statuette was the only thing we had to show from that expedition.").also { stage++ }
            102 -> npcl(Chathead.ASKING, "It was very worn, but you can still make out a lot of detail. The Uzerians were expert sculptors. It's a pity we only have that small example.").also { stage++ }
            103 -> npc(Chathead.ASKING, "Now it's on display in the Varrock museum.").also { stage = 99 }
            99 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GOLEM_ELISSA_1912)
}
