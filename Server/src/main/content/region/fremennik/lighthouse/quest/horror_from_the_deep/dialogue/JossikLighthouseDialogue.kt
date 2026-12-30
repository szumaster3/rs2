package content.region.fremennik.lighthouse.quest.horror_from_the_deep.dialogue

import content.data.Quests

import content.region.fremennik.lighthouse.quest.horror_from_the_deep.cutscene.DagannothBossCutscene
import content.region.fremennik.lighthouse.quest.horror_from_the_deep.cutscene.DagannothCutscene
import content.region.fremennik.lighthouse.quest.horror_from_the_deep.npc.DagannothSession
import core.api.getQuestStage
import core.api.sendMessage
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Represents the Jossik dialogue under lighthouse.
 *
 * # Relations
 * - [Horror from the Deep][content.region.fremennik.lighthouse.quest.horror_from_the_deep.HorrorFromTheDeep]
 */
class JossikLighthouseDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.JOSSIK_1335)
        val adventurer = player ?: return
        val progress = getQuestStage(adventurer, Quests.HORROR_FROM_THE_DEEP.questName)
        if (DagannothSession.getSession(adventurer) != null || (progress != 55 && progress != 60 && progress != 100)) {
            end()
            sendMessage(adventurer, "You are too busy to talk to Jossik.")
            return
        }
        when (progress) {
            55 -> when (stage) {
                0 -> npc(Chathead.SCARED, "*cough*", "Please...please help me...", "I think my leg is broken and those creatures will be", "back any minute now!").also { stage++ }
                1 -> player(Chathead.STRUGGLE, "I guess you're Jossik then...", "What creatures are you talking about?").also { stage++ }
                2 -> npc(Chathead.SCARED, "I... I do not know.", "I have never seen their like before!").also { stage++ }
                3 -> npc(Chathead.SCARED, "I was searching for information about my uncle Silas,", "who vanished mysteriously from this lighthouse many", "months ago. I found the secret of that strange wall, and", "discovered that I could use it as a door, but when I").also { stage++ }
                4 -> npc(Chathead.SCARED, "came down here I was attacked by...").also { stage++ }
                5 -> npc(Chathead.SCARED, "Well, I do not know what they are, but they are very", "strong! They hurt me badly enough to trap me here,", "and I have been fearing for my life ever since!").also { stage++ }
                6 -> player(Chathead.FRIENDLY, "Don't worry, I'm here now.", "Larrissa was worried about you and asked for my help.").also { stage++ }
                7 -> player(Chathead.FRIENDLY, "I'll go back upstairs and let her know that I've found", "you and that you're still alive, and then we can work", "out some way of getting you out of here, okay?").also { stage++ }
                8 -> npc(Chathead.SCARED, "NO! No, you can't leave me now!", "Look! They're coming again! Do something!").also { stage++ }
                9 -> {
                    end()
                    DagannothCutscene(adventurer).start()
                }
            }


            60 -> when (stage) {
                0 -> player(Chathead.FRIENDLY, "Okay, now that the creature's dead we can get you out", "of here.").also { stage++ }
                1 -> npc(Chathead.SCARED, "No... you do not understand...").also { stage++ }
                2 -> npc(Chathead.SCARED, "That was not the creature that attacked me...").also { stage++ }
                3 -> npc(Chathead.SCARED, "That was one of its babies...").also { stage++ }
                4 -> {
                    end()
                    DagannothBossCutscene(adventurer).start()
                }
            }


            100 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Okay, it's dead! Let's get out of here!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Yes, quickly, the mother might be dead, but its children are not!").also { stage++ }
                2 -> npcl(Chathead.FRIENDLY, "Follow me upstairs, I might be able to help you with that casket you found.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Bring it to my library, it looks familiar somehow...").also { stage++ }
                4 -> {
                    end()
                }
            }
        }
    }
}
