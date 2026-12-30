package content.region.asgarnia.burthorpe.dialogue

import content.data.Quests

import content.region.asgarnia.burthorpe.quest.death_plateau.dialogue.DenulthDialogueFile
import content.region.asgarnia.burthorpe.quest.troll_stronghold.dialogue.DenulthTrollDialogue
import core.api.isQuestComplete
import core.api.isQuestInProgress
import core.api.openDialogue
import core.api.setQuestStage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Denulth dialogue.
 * @author ovenbread
 */
@Initializable
class DenulthDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {

        /*
         * When Troll Stronghold is complete.
         */

        if (isQuestComplete(player!!, Quests.TROLL_STRONGHOLD.questName)) {
            when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hello!").also { stage++ }
                1 -> npcl(Chathead.HAPPY, "Welcome back friend!").also { stage++ }
                2 -> showTopics(
                    Topic("How goes your fight with the trolls?", 10),
                    Topic("I thought the White Knights controlled Asgarnia?", 20),
                    Topic(Chathead.HAPPY, "See you about Denulth!", 30),
                )

                10 -> npcl(Chathead.FRIENDLY, "We are busy preparing for an attack by night. Godric knows of a secret entrance to the stronghold. Once we destroy the stronghold Burthorpe will be safe! Friend, we are indebted to you!").also { stage++ }
                11 -> playerl(Chathead.FRIENDLY, "Good luck!").also { stage = END_DIALOGUE }
                20 -> npcl(Chathead.ANGRY, "You are right citizen. The White Knights have taken advantage of the old and weak king, they control most of Asgarnia, including Falador. However they do not control Burthorpe!").also { stage++ }
                21 -> npcl(Chathead.EVIL_LAUGH, "We are the prince's elite troops! We keep Burthorpe secure!").also { stage++ }
                22 -> npcl(Chathead.ANGRY, "The White Knights have overlooked us until now! They are pouring money into their war against the Black Knights, They are looking for an excuse to stop our funding and I'm afraid they may have found it!").also { stage++ }
                23 -> npcl(Chathead.HALF_WORRIED, "If we can not destroy the troll camp on Death Plateau then the Imperial Guard will be disbanded and Burthorpe will come under control of the White Knights. We cannot let this happen!").also { stage++ }
                24 -> npcl(Chathead.ASKING, "Is there anything else you'd like to know?").also { stage = 2 }
                30 -> npcl(Chathead.FRIENDLY, "Saradomin be with you, friend!").also { stage = END_DIALOGUE }
            }
            return true
        }

        /*
         * Troll Stronghold in progress.
         */

        if (isQuestInProgress(player!!, Quests.TROLL_STRONGHOLD.questName, 1, 99)) {
            openDialogue(player!!, DenulthTrollDialogue(), npc)
            return true
        }

        /*
         * When Death Plateau is completed, start Troll Stronghold.
         */

        if (isQuestComplete(player!!, Quests.DEATH_PLATEAU.questName)) {
            when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hello!").also { stage++ }
                1 -> npcl(Chathead.HAPPY, "Welcome back friend!").also { stage++ }
                2 -> showTopics(
                    Topic("How goes your fight with the trolls?", 10),
                    Topic("I thought the White Knights controlled Asgarnia?", 20),
                    Topic(Chathead.HAPPY, "See you about Denulth!", 30),
                )
                10 -> npcl(Chathead.HALF_WORRIED, "I'm afraid I have bad news. We made our attack as planned, but we met unexpected resistance.").also { stage++ }
                11 -> playerl(Chathead.HALF_ASKING, "What happened?").also { stage++ }
                12 -> npcl(Chathead.WORRIED, "We were ambushed by trolls coming from the north. They captured Dunstan's son, Godric, who we enlisted at your request; we tried to follow but we were repelled at the foot of their stronghold.").also { stage++ }
                13 -> showTopics(
                    Topic(Chathead.SAD, "I'm sorry to hear that.", END_DIALOGUE),
                    Topic("Is there anything I can do to help?", 14)
                )
                14 -> npcl(Chathead.HALF_WORRIED, "The way to the stronghold is treacherous, friend. Even if you manage to climb your way up, there will be many trolls defending the stronghold.").also { stage++ }
                15 -> showTopics(
                    Topic("I'll get Godric back!", 16),
                    Topic("I'm sorry, there's nothing I can do.'", END_DIALOGUE),
                )
                16 -> npcl(Chathead.HAPPY, "God speed friend! I would send some of my men with you, but none of them are brave enough to follow.").also {
                    setQuestStage(player!!, Quests.TROLL_STRONGHOLD.questName, 1)
                    stage = END_DIALOGUE
                }
                20 -> npcl(Chathead.ANGRY, "You are right citizen. The White Knights have taken advantage of the old and weak king, they control most of Asgarnia, including Falador. However they do not control Burthorpe!").also { stage++ }
                21 -> npcl(Chathead.EVIL_LAUGH, "We are the prince's elite troops! We keep Burthorpe secure!").also { stage++ }
                22 -> npcl(Chathead.ANGRY, "The White Knights have overlooked us until now! They are pouring money into their war against the Black Knights, They are looking for an excuse to stop our funding and I'm afraid they may have found it!").also { stage++ }
                23 -> npcl(Chathead.HALF_WORRIED, "If we can not destroy the troll camp on Death Plateau then the Imperial Guard will be disbanded and Burthorpe will come under control of the White Knights. We cannot let this happen!").also { stage++ }
                24 -> npcl(Chathead.ASKING, "Is there anything else you'd like to know?").also { stage = 2 }
                30 -> npcl(Chathead.FRIENDLY, "Saradomin be with you, friend!").also { stage = END_DIALOGUE }
            }
            return true
        }
        openDialogue(player!!, DenulthDialogueFile(), npc)
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.DENULTH_1060)
}
