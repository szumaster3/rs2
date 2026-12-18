package content.region.asgarnia.port_sarim.dialogue

import content.data.Quests

import core.api.isQuestComplete
import core.api.setTitle
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE

/**
 * @author 'Vexia
 */
class LongbowBenDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        if (player == null || npc == null) return

        when (stage) {
            0 -> npc(Chathead.HALF_GUILTY, "Arrr, matey!").also { stage++ }
            1 -> {
                setTitle(player!!, if(!isQuestComplete(player!!, Quests.PIRATES_TREASURE.questName)) 3 else 2)
                showTopics(
                    IfTopic(Chathead.NEUTRAL, "I'm looking for Redbeard Frank.", 2, !isQuestComplete(player!!, Quests.PIRATES_TREASURE.questName)),
                    Topic(Chathead.ASKING, "Why are you called Longbow Ben?", 5),
                    Topic(Chathead.ASKING, "Have you got any quests I could do?", 11)
                )
            }
            2 -> player(Chathead.FRIENDLY, "I'm looking for Redbeard Frank.").also { stage++ }
            3 -> npcl(Chathead.THINKING, "Redbeard Frank ye say? He be outside. Says he likes the feel of the wind on his cheeks.").also { stage++ }
            4 -> player(Chathead.HAPPY,"Thanks.").also { stage = END_DIALOGUE }
            5 -> npc(Chathead.HALF_GUILTY,"Arrr, that's a strange yarn.").also { stage++ }
            6 -> npc(Chathead.HALF_GUILTY, "I was to be marooned, ye see. A scurvy troublemaker had", "taken my ship, and he put me ashore on a little island.").also { stage++ }
            7 -> player(Chathead.HALF_GUILTY, "Gosh, how did you escape?").also { stage++ }
            8 -> npc(Chathead.HALF_GUILTY, "Arrr, ye see, he made one mistake! Before he sailed", "away, he gave me a bow and one arrow so that I wouldn't have", "to die slowly.").also { stage++ }
            9 -> npc(Chathead.NEUTRAL, "So I shot him and took my ship back.").also { stage++ }
            10 -> player(Chathead.HALF_GUILTY, "Right...").also { stage = 1 }
            11 -> {
                if (isQuestComplete(player!!, Quests.PIRATES_TREASURE.questName) && !isQuestComplete(player!!, Quests.GOBLIN_DIPLOMACY.questName)) {
                    npc(Chathead.NEUTRAL, "Nay, I've got nothing for ye to do.").also { stage = 13 }
                } else {
                    npcl(Chathead.HALF_GUILTY, "Nay, but the barkeep hears most of the news around here.").also { stage++ }
                }
            }
            12 -> {
                if (isQuestComplete(player!!, Quests.PIRATES_TREASURE.questName) && !isQuestComplete(player!!, Quests.GOBLIN_DIPLOMACY.questName)) {
                    npc(Chathead.NEUTRAL, "Perhaps ye should be asking him for a quest.").also { stage = 14 }
                } else {
                    npc(Chathead.HALF_GUILTY, "Or Redbeard Frank, he's often spoken of buried treasure.", "Perhaps ye should be asking them for quests.").also { stage = 14 }
                }
            }
            13 -> npc(Chathead.THINKING, "But I hear there's an old landlubber in Draynor Village who's always", "a-looking for a lively ${if (player!!.isMale) "lad" else "lass"} to do him a favour.").also { stage++ }
            14 -> player(Chathead.NOD_YES, "Thanks.").also { stage = END_DIALOGUE }
        }
    }
}
