package content.minigame.barbarian_assault.dialogue

import core.api.openInterface
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.Components
import shared.consts.NPCs

/**
 * Represents the Captain Cain dialogue.
 */
@Initializable
class CaptainCainDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.FRIENDLY, "Hello. What's this place?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.FRIENDLY, "Why you wretched Son-of-a-Big-Nosed-Warty-Smelly-Goblin! How dare you speak to a commanding officer like that?").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "I...err... What?").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "Stand straight! Chest out, shoulders back!").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "Okay, okay.").also { stage++ }
            4 -> npcl(Chathead.FRIENDLY, "You'll address me as captain!").also { stage++ }
            5 -> playerl(Chathead.FRIENDLY, "Yea...yes, captain!").also { stage++ }
            6 -> npcl(Chathead.FRIENDLY, "Better. Now what is a low-life, pathetic excuse for a human being doing sniffing around my arena?").also { stage++ }
            7 -> playerl(Chathead.FRIENDLY, "Exploring, captain. Looked like a chance for combat, sir!").also { stage++ }
            8 -> npcl(Chathead.FRIENDLY, "And you think you have what is necessary to take on the Penance? No chance.").also { stage++ }
            9 -> playerl(Chathead.FRIENDLY, "With respect, captain, I don't understand what this place is.").also { stage++ }
            10 -> npcl(Chathead.FRIENDLY, "You really are useless, aren't you? Very well, make the most of this because I don't suffer idiots easily! This is the Barbarian Assault arena. You want to sign up with us?").also { stage++ }
            11 -> options("Sir, yes sir!", "Nah, sounds boring.").also { stage++ }
            12 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Sir, yes sir!").also { stage++ }
                2 -> end()
            }
            13 -> npcl(Chathead.FRIENDLY, "Then listen closely.").also { stage++ }
            14 -> {
                end()
                openInterface(player!!, Components.BARBASSAULT_TUTORIAL_496)
            }

        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.BARBASSAULT_BARBARIAN_CAPTAIN_5030)
}
