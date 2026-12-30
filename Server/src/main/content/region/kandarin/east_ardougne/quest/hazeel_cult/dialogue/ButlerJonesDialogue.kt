package content.region.kandarin.east_ardougne.quest.hazeel_cult.dialogue

import content.data.Quests

import core.api.getAttribute
import core.api.getQuestStage
import core.api.sendMessage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class ButlerJonesDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        val questStage = getQuestStage(player!!, Quests.HAZEEL_CULT.questName)

        when {
            (questStage in 0..2) -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello there.").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Hello. How are you today?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Good thank you, and yourself?").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Very well, thank you.").also { stage = END_DIALOGUE }
            }

            (questStage == 3) -> when (stage) {
                0 -> {
                    if (getAttribute(player, "hazeelcult:mahjarrat", false) && !getAttribute(
                            player, "hazeelcult:carnillean", false
                        )
                    ) {
                        playerl(Chathead.FRIENDLY, "Hello there.").also { stage++ }
                    } else {
                        sendMessage(player, "They aren't interested in talking to you.").also { stage = END_DIALOGUE }
                    }
                }
                1 -> npcl(Chathead.NEUTRAL, "Hello, adventurer. Such a terrible shame about Scruffy. I wonder if the family will ever fully recover.").also { stage++ }
                2 -> npcl(Chathead.FRIENDLY, "Anyway, I hear your quest is going well.").also { stage++ }
                3 -> playerl(Chathead.FRIENDLY, "Really?").also { stage++ }
                4 -> npcl(Chathead.ANNOYED, "Oh yes. Do keep up the good work.").also { stage = END_DIALOGUE }
            }

            (questStage == 100) -> when (stage) {
                0 -> {
                    if (getAttribute(player, "hazeelcult:mahjarrat", false) && !getAttribute(player, "hazeelcult:carnillean", false)) {
                        playerl(Chathead.FRIENDLY, "Hello stranger.").also { stage = 1 }
                    } else {
                        playerl(Chathead.FRIENDLY, "Hello there.").also { stage = 6 }
                    }
                }
                1 -> npcl(Chathead.NEUTRAL, "It's an honour to be in your presence again, adventurer. I hope things are well?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Not bad, thanks. Yourself?").also { stage++ }
                3 -> npcl(Chathead.ANNOYED, "Unfortunately, I am still forced to deal with this insufferable family. Many generations have passed, but they are still the enemy. As such, they must be kept a close eye on.").also { stage++ }
                4 -> npcl(Chathead.ANNOYED, "Still, I have no doubt that the time will soon come for me to leave this place. Our lord will certainly have need of me elsewhere once his current work is complete.").also { stage++ }
                5 -> playerl(Chathead.FRIENDLY, "I see. Well good luck with it all.").also { stage = END_DIALOGUE }
                6 -> npcl(Chathead.ANNOYED, "Why hello there.").also { stage++ }
                7 -> playerl(Chathead.FRIENDLY, "I take it you're the new butler...?").also { stage++ }
                8 -> npcl(Chathead.ANNOYED, "That's right. I hear that they had some problems with the last one.").also { stage++ }
                9 -> playerl(Chathead.FRIENDLY, "Yes, you could say that...").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.BUTLER_JONES_HAZEEL_CULTIST_890)
}
