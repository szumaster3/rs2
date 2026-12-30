package content.region.fremennik.rellekka.quest.fremennik_trials.dialogue

import content.data.Quests
import content.data.GameAttributes
import content.region.fremennik.miscellania.dialogue.MiscellaniaSailorDialogue
import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.addItemOrDrop
import core.api.getAttribute
import core.api.inInventory
import core.api.isQuestComplete
import core.api.removeItem
import core.api.setAttribute
import core.api.openDialogue
import core.game.node.entity.npc.NPC
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Fremennik Sailor dialogue.
 *
 * # Relations
 * - [FremennikTrials]
 */
@Initializable
class FremennikSailorDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        when {
            isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName) -> {
                openDialogue(player, MiscellaniaSailorDialogue(), npc)
            }

            !player.questRepository.hasStarted(Quests.THE_FREMENNIK_TRIALS.questName) -> {
                npcl(Chathead.ANNOYED, "Don't talk to me outerlander. I need to fix this longboat. Go talk to the chieftain.").also { stage = END_DIALOGUE }
            }

            inInventory(player, Items.FREMENNIK_BALLAD_3699, 1) -> {
                playerl(Chathead.HAPPY, "You'll be glad to know I have had a love song written just for you by Olaf. So can I have that flower of yours now?")
                stage = 15
            }

            inInventory(player, Items.EXOTIC_FLOWER_3698, 1) -> {
                playerl(Chathead.ASKING, "So tell me... who is this woman that you are trying to impress anyway?")
                stage = 20
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_RETURN, false) -> {
                playerl(Chathead.ASKING, "I've got an item to trade.")
                stage = 25
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) >= 2 -> {
                playerl(Chathead.ASKING, "I don't suppose you have any idea where I could find a love ballad, do you?")
                stage = 10
            }

            getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_START, false) &&
                getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 1 -> {
                playerl(Chathead.ASKING, "I don't suppose you have any idea where I could find a unique flower from across the sea, do you?")
                stage = 1
            }

            else -> {
                openDialogue(player, NPCs.MISC_SAILOR_1385, npc)
            }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            1 -> npcl(Chathead.HAPPY, "Ah! Even the outerlanders have heard of my mysterious flower! I found it in a country far far away from here!").also { stage++ }
            2 -> playerl(Chathead.ASKING, "Can I buy it from you?").also { stage++ }
            3 -> npcl(Chathead.NEUTRAL, "I'm afraid not, outerlander. There is a woman in this village whose heart I seek to capture, and I think giving her this strange flower might be my best bet with her.").also { stage++ }
            4 -> playerl(Chathead.THINKING, "Maybe you could let me have the flower and do something else to impress her?").also { stage++ }
            5 -> npcl(Chathead.HAPPY, "Hmm... that is not a totally stupid idea outerlander. I know she is a lover of music, and a romantic ballad might be just the thing with which to woo her.").also { stage++ }
            6 -> npcl(Chathead.THINKING, "Unfortunately I don't have a musical bone in my entire body, so someone else will have to write it for me.").also { stage++ }
            7 -> playerl(Chathead.ASKING, "So if I can find someone to write you a romantic ballad, you will give me your flower?").also { stage++ }
            8 -> npcl(Chathead.HAPPY, "That sounds like a fair deal to me, outerlander.").also {
                if (getAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 0) == 1) {
                    setAttribute(player, GameAttributes.QUEST_VIKING_SIGMUND_PROGRESS, 2)
                }
                stage = END_DIALOGUE
            }
            10 -> npcl(Chathead.NEUTRAL, "Well, the only musician I know of in these parts would be that terrible bard Olaf... Ask him.").also { stage = END_DIALOGUE }
            15 -> {
                if (!removeItem(player, Items.FREMENNIK_BALLAD_3699)) {
                    end()
                    return true
                }
                npcl(Chathead.HAPPY, "Oh. It's by Olaf? Hmm. Well, a deal's a deal. I just hope it's better than the usual rubbish he comes up with, or my chances are worse than ever.")
                addItemOrDrop(player, Items.EXOTIC_FLOWER_3698, 1)
                stage = END_DIALOGUE
            }
            20 -> npcl(Chathead.HAPPY, "It's Thora, the longhall barkeep. Please don't tell her though. She's not like the rest of the Fremennik girls, she has a secret desire to see the world.").also { stage++ }
            21 -> npcl(Chathead.HAPPY, "Being a sailor, I can really relate to that.").also { stage = END_DIALOGUE }
            25 -> npcl(Chathead.HAPPY, "Remember, it's not for me unless it's a love ballad.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.VIKING_SAILOR_1304)
}
