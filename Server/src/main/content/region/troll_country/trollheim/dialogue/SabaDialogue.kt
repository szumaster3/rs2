package content.region.troll_country.trollheim.dialogue

import content.data.Quests

import content.region.asgarnia.burthorpe.quest.death_plateau.dialogue.SabaDialogueFile
import core.api.getQuestStage
import core.api.isQuestComplete
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Saba dialogue.
 * @author 'Vexia
 */
@Initializable
class SabaDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (!isQuestComplete(player, Quests.DEATH_PLATEAU.questName)) {
            end()
            openDialogue(player!!, SabaDialogueFile(), npc)
        } else if (isQuestComplete(player, Quests.DEATH_PLATEAU.questName)) {
            playerl(Chathead.HALF_GUILTY, "Hello.").also { stage = 1 }
        } else {
            playerl(Chathead.HALF_GUILTY, "Hi!")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.ANNOYED, "Why won't people leave me alone?!").also { stage = END_DIALOGUE }
            1 -> npcl(Chathead.HALF_ASKING, "Have you got rid of those pesky trolls yet?").also { stage++ }
            2 -> if (getQuestStage(player, Quests.TROLL_STRONGHOLD.questName) >= 1) {
                playerl(Chathead.HALF_GUILTY, "I'm afraid there's been some trouble...").also { stage = 5 }
            } else {
                playerl(Chathead.HALF_GUILTY, "They will be gone soon! The Imperial Guard will use a secret way that starts from the back of the Sherpa's hut to destroy the troll camp!").also { stage++ }
            }
            3 -> npcl(Chathead.ANNOYED, "I shall have peace again at last!").also { stage++ }
            4 -> npcl(Chathead.ANNOYED, "If those pesky humans don't start trampling all over Death Plateau again that is!").also { stage = END_DIALOGUE }
            5 -> npcl(Chathead.ANNOYED, "You told me you'd get rid of the trolls!").also { stage++ }
            6 -> playerl(Chathead.HALF_GUILTY, "I'm sure the Imperial Guard will deal with them in due course.").also { stage++ }
            7 -> npcl(Chathead.ANNOYED, "Hmph! They'd better!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.SABA_1070)
}
