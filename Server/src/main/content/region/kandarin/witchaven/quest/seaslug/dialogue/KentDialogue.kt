package content.region.kandarin.witchaven.quest.seaslug.dialogue

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs
import shared.consts.Sounds

/**
 * Represents the Kent dialogue.
 *
 * # Relations
 * - [Sea Slug quest][content.region.kandarin.witchaven.quest.seaslug.SeaSlugQuest]
 */
@Initializable
class KentDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        when {
            // Post-Quest Dialogue.
            isQuestComplete(player, Quests.SEA_SLUG.questName) -> npc("Hello there, ${player.username}!").also { stage = 200 }
            // Kent Be Found.
            getQuestStage(player, Quests.SEA_SLUG.questName) == 10 -> npc("Oh thank Saradomin! I thought I'd be left out here", "forever.").also { stage = 0 }
            else -> player("Hello.").also { stage = 100 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(FaceAnim.HALF_GUILTY, "Your wife sent me out to find you and your boy.", "Kennith's fine by the way, he's on the platform.").also { stage++ }
            1 -> npc(FaceAnim.HALF_GUILTY, "I knew the row boat wasn't sea worthy. I couldn't risk", "bringing him along but you must get him off that", "platform.").also { stage++ }
            2 -> player(FaceAnim.HALF_ASKING, "What's going on here?").also { stage++ }
            3 -> npc(FaceAnim.NEUTRAL, "Five days ago we pulled in a huge catch. As well as fish", "we caught small slug like creatures, hundreds of them.").also { stage++ }
            4 -> npc(FaceAnim.NEUTRAL, "That's when the fishermen began to act strange.").also { stage++ }
            5 -> npc(FaceAnim.NEUTRAL, "It was the sea slugs, they attack themselves to your", "body and somehow take over the mind of the carrier.").also { stage++ }
            6 -> npc(FaceAnim.NEUTRAL, "I told Kennith to hide until I returned but I was", "washed up here.").also { stage++ }
            7 -> npc(FaceAnim.NEUTRAL, "Please go back and get my boy, you can send help for", "me later.").also { stage++ }
            8 -> npc(FaceAnim.SCARED, "${player.username} wait!").also {
                setQuestStage(player!!, Quests.SEA_SLUG.questName, 15)
                setAttribute(player, GameAttributes.QUEST_SEA_SLUG_TALK_WITH_KENT, true)
                stage++
            }

            9 -> {
                end()
                lock(player, 4)
                lockMovement(npc, 10)
                queueScript(player, 1, QueueStrength.SOFT) { stage : Int ->
                    when(stage) {
                        0 -> {
                            sendMessage(player, "*slooop*")
                            playAudio(player, Sounds.SLUG_SCOOP_SLUG_3025)
                            findLocalNPC(player, NPCs.KENT_701)?.let { visualize(it, 4807, 790) }
                            sendMessage(player, "He pulls a sea slug from under your top.")
                            return@queueScript delayScript(player, 3)
                        }
                        1 -> {
                            openDialogue(player, KentDialogueFile())
                            return@queueScript stopExecuting(player)
                        }
                        else -> return@queueScript stopExecuting(player)
                    }
                }
            }

            100 -> npc(FaceAnim.HALF_GUILTY, "Oh my, I must get back to shore.").also { stage = END_DIALOGUE }
            200 -> player("Hello again Kent.").also { stage++ }
            201 -> npcl(FaceAnim.FRIENDLY, "I never did get the chance to thank you properly for saving Kennith and myself.").also { stage++ }
            202 -> playerl(FaceAnim.FRIENDLY, "Oh, don't be silly, it was nothing really.").also { stage++ }
            203 -> npcl(FaceAnim.FRIENDLY, "Play it down if you will. It was a truly brave thing you did.").also { stage++ }
            204 -> playerl(FaceAnim.FRIENDLY, "I only did what anyone would have done in my position. I have to go now, take care.").also { stage++ }
            205 -> npc(FaceAnim.FRIENDLY, "You too, ${player.username}. Goodbye.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.KENT_701)

    internal class KentDialogueFile : DialogueFile() {
        override fun handle(
            componentID: Int,
            buttonID: Int,
        ) {
            npc = NPC(NPCs.KENT_701)
            when (stage) {
                0 -> npc(FaceAnim.CALM_TALK, "A few more minutes and that thing would have full", "control of your body.").also { stage++ }
                1 -> player(FaceAnim.SCARED,"Yuck! Thanks Kent.").also { stage = END_DIALOGUE }
            }
        }
    }
}
