package content.region.misthalin.dig_site.quest.the_dig_site.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.removeItem
import core.api.setQuestStage
import core.game.dialogue.*
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class WorkmanDialogue(player: Player? = null) : Dialogue(player) {
    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        npc!!
        when (stage) {
            START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hello!").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Why hello there! What can I do you for?").also { stage++ }
            2 -> showTopics(
                Topic(Chathead.FRIENDLY, "What do you do here?", 3),
                Topic(Chathead.FRIENDLY, "I'm not sure.", 6),
                Topic(Chathead.FRIENDLY, "Can I dig around here?", 7),
            )
            3 -> npcl(Chathead.FRIENDLY, "Well, my job involved digging for finds, cleaning them and transporting them for identification.").also { stage++ }
            4 -> playerl(Chathead.FRIENDLY, "Sounds interesting.").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "I find it very interesting and very rewarding. So glad to see you're taking an interest in the digsite. Hope to see you out here digging sometime!").also { stage = END_DIALOGUE }
            6 -> npcl(Chathead.FRIENDLY, "Well, let me know when you are and I'll do my very best to help you!").also { stage = END_DIALOGUE }
            7 -> npcl(Chathead.FRIENDLY, "You can only use a site you have the appropriate exam level for.").also { stage++ }
            8 -> playerl(Chathead.FRIENDLY, "Appropriate exam level?").also { stage++ }
            9 -> npcl(Chathead.FRIENDLY, "Oh yes, you need to have been trained in the various techniques before you can be allowed to dig for artefacts.").also { stage++ }
            10 -> playerl(Chathead.FRIENDLY, "Ah yes, I understand.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = WorkmanDialogue(player)

    override fun getIds(): IntArray =
        intArrayOf(NPCs.DIGWORKMAN1_613, NPCs.QIP_DIGSITE_DIGWORKMAN_03_4564, NPCs.QIP_DIGSITE_DIGWORKMAN_04_4565)
}

class DigsiteWorkmanDialogueFile : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> {
                playerl(Chathead.FRIENDLY, "Here, have a look at this...")
                stage = 1
            }

            1 -> {
                npc(
                    Chathead.FRIENDLY,
                    "I give permission... blah de blah... err. Okay, that's all in",
                    "order, you may use the mineshaft now. I'll hang onto",
                    "this scroll, shall I?"
                )
                stage = 2
            }

            2 -> {
                if (getQuestStage(player!!, Quests.THE_DIG_SITE.questName) == 7 && removeItem(player!!, Items.INVITATION_LETTER_696)) {
                    setQuestStage(player!!, Quests.THE_DIG_SITE.questName, 8)
                }
                end()
            }
        }
    }
}
