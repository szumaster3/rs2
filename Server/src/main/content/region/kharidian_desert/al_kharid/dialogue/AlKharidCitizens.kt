package content.region.kharidian_desert.al_kharid.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the citizens (Al-Kharid) dialogue.
 */
@Initializable
class AlKharidCitizens(player: Player? = null) : Dialogue(player) {

    private var randomDialogue: Int? = null

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        val dialogue = randomDialogue ?: ((1..15).random().also { randomDialogue = it })
        when (dialogue) {
            1  -> npcl(Chathead.FRIENDLY, "Well. This beats doing the shopping!").also { stage = END_DIALOGUE }
            2  -> npcl(Chathead.FRIENDLY, "I wouldn't want to be the poor guy that has to clean up after the duels.").also { stage = 2 }
            3  -> npcl(Chathead.FRIENDLY, "Hi!").also { stage = END_DIALOGUE }
            4  -> npcl(Chathead.FRIENDLY, "What did the skeleton say before it ate?").also { stage = 4 }
            5  -> npcl(Chathead.FRIENDLY, "Ooh. This is exciting!").also { stage = 24 }
            6  -> npcl(Chathead.ASKING, "How can you make a very lively handkerchief?").also { stage = 6 }
            7  -> npcl(Chathead.ASKING, "Why did the skeleton burp?").also { stage = 8 }
            8  -> npcl(Chathead.HAPPY, "My son just won his first duel!").also { stage = 10 }
            9  -> npcl(Chathead.FRIENDLY, "Can't you see I'm watching the duels?").also { stage = END_DIALOGUE }
            10 -> npcl(Chathead.FRIENDLY, "Knock knock!").also { stage = 15 }
            11 -> npcl(Chathead.FRIENDLY, "Waaaaassssssuuuuupp?!").also { stage = END_DIALOGUE }
            12 -> npcl(Chathead.FRIENDLY, "Hi! I'm here to watch the duels!").also { stage = END_DIALOGUE }
            13 -> npcl(Chathead.FRIENDLY, "My favourite fighter is Mubariz!").also { stage = 19 }
            14 -> npcl(Chathead.NEUTRAL, "Hmph.").also { stage = END_DIALOGUE }
            15 -> npcl(Chathead.HALF_ASKING, "Did you know they think this place dates back to the second age?!").also { stage = 22 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            2  -> playerl(Chathead.FRIENDLY, "Me neither.").also { stage = END_DIALOGUE }
            4  -> playerl(Chathead.ASKING, "I don't know?").also { stage++ }
            5  -> npcl(Chathead.FRIENDLY, "Bone-appetit.").also { stage = END_DIALOGUE }
            6  -> playerl(Chathead.ASKING, "I don't know?").also { stage++ }
            7  -> npcl(Chathead.FRIENDLY, "Put a little boogey in it.").also { stage = END_DIALOGUE }
            8  -> playerl(Chathead.ASKING, "I don't know?").also { stage++ }
            9  -> npcl(Chathead.FRIENDLY, "'Cause it didn't have the guts to fart!").also { stage = END_DIALOGUE }
            10 -> playerl(Chathead.HAPPY, "Congratulations!").also { stage++ }
            11 -> npcl(Chathead.AMAZED, "He ripped his opponent in half!").also { stage++ }
            12 -> playerl(Chathead.FRIENDLY, "That's gotta hurt!").also { stage++ }
            13 -> npcl(Chathead.FRIENDLY, "He's only 10 as well!").also { stage++ }
            14 -> playerl(Chathead.FRIENDLY, "You gotta start 'em young!").also { stage = END_DIALOGUE }
            15 -> playerl(Chathead.FRIENDLY, "Who's there?").also { stage++ }
            16 -> npcl(Chathead.NEUTRAL, "Boo.").also { stage++ }
            17 -> playerl(Chathead.FRIENDLY, "Boo who?").also { stage++ }
            18 -> npcl(Chathead.LAUGH, "Don't cry, it's just me!").also { stage = END_DIALOGUE }
            19 -> playerl(Chathead.HALF_ASKING, "The guy at the information kiosk?").also { stage++ }
            20 -> npcl(Chathead.FRIENDLY, "Yeah! He rocks!").also { stage++ }
            21 -> playerl(Chathead.FRIENDLY, "Takes all sorts, I guess.").also { stage = END_DIALOGUE }
            22 -> playerl(Chathead.ASKING, "Really?").also { stage++ }
            23 -> npcl(Chathead.FRIENDLY, "Yeah. The guy at the information kiosk was telling me.").also { stage = END_DIALOGUE }
            24 -> playerl(Chathead.FRIENDLY, "Yup.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = AlKharidCitizens(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.IMA_964, NPCs.SABEIL_965, NPCs.JADID_966, NPCs.DALAL_967, NPCs.AFRAH_968, NPCs.JEED_969)
}
