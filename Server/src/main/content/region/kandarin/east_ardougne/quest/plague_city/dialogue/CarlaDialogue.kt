package content.region.kandarin.east_ardougne.quest.plague_city.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Carla dialogue.
 *
 * # Relations
 * - [Plague City][content.region.kandarin.west_ardougne.west.quest.elena.PlagueCity]
 */
@Initializable
class CarlaDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        playerl(Chathead.FRIENDLY, "Hello there.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.SAD, "Oh, hello.").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "You seem upset... What's wrong?").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "That's awful, I'm sorry.").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "It would be easier to cope with if I could have spent his last few days with him.").also { stage = 4 }
            4 -> playerl(Chathead.FRIENDLY, "Why didn't you?").also { stage++ }
            5 -> npcl(Chathead.SAD, "Those mourners came and whisked him away. He didn't even seem that ill, I thought it was a common cold. But the mourners said he was infected and had to be taken away. Two days later the mourners returned and told me he had died.").also { stage++ }
            6 -> playerl(Chathead.FRIENDLY, "Again, I'm sorry. Life can be harsh.").also { stage++ }
            7 -> options("Where did the plague come from?", "Have there been many victims of the plague?", "I hope things get easier for you.").also { stage++ }
            8 -> when (buttonId) {
                1 -> playerl(Chathead.ASKING, "Where did the plague come from?").also { stage = 9 }
                2 -> playerl(Chathead.ASKING, "Have there been many victims of the plague?").also { stage = 10 }
                3 -> playerl(Chathead.ASKING, "I hope things get easier for you.").also { stage = 13 }
            }
            9 -> npcl(Chathead.SAD, "It's down to King Tyras. He and his men brought the plague here from the darklands, and then left us to suffer. One day he'll pay for what he's done!").also { stage = 7 }
            10 -> npcl(Chathead.SAD, "You could say that... I've heard reports that half of West Ardougne is infected! Many have lost friends and family...").also { stage++ }
            11 -> playerl(Chathead.FRIENDLY, "It sounds an awful way to live.").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "People are very depressed and scared. I've never met anyone fully infected though. I suppose we should be grateful to the mourners for that.").also { stage = END_DIALOGUE }
            13 -> npcl(Chathead.SAD, "Me too...").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.CARLA_712)
}
