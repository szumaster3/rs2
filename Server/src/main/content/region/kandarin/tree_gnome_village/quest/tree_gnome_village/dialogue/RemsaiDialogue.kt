package content.region.kandarin.tree_gnome_village.quest.tree_gnome_village.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.inInventory
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class RemsaiDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (inInventory(player!!, Items.ORBS_OF_PROTECTION_588) || getQuestStage(player, Quests.TREE_GNOME_VILLAGE.questName) > 40) {
            playerl(Chathead.FRIENDLY, "I've returned.")
        } else if (getQuestStage(player, Quests.TREE_GNOME_VILLAGE.questName) == 40) {
            playerl(Chathead.ASKING, "Are you ok?")
        } else {
            playerl(Chathead.FRIENDLY, "Hello Remsai.")
        }
        return true
    }

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        val questStage = getQuestStage(player!!, Quests.TREE_GNOME_VILLAGE.questName)
        when {
            inInventory(player!!, Items.ORBS_OF_PROTECTION_588) -> {
                when (stage) {
                    0 -> npcl(Chathead.OLD_DEFAULT, "You're back, well done brave adventurer. Now the orbs are safe we can perform the ritual for the spirit tree. We can live in peace once again.").also { stage = END_DIALOGUE }
                }
            }

            inInventory(player!!, Items.ORB_OF_PROTECTION_587) -> {
                when (stage) {
                    0 -> npcl(Chathead.OLD_DEFAULT, "Hello, did you find the orb?").also { stage++ }
                    1 -> playerl(Chathead.FRIENDLY, "I have it here.").also { stage++ }
                    2 -> npcl(Chathead.OLD_DEFAULT, "You're our saviour.").also { stage = END_DIALOGUE }
                }
            }

            questStage < 40 -> {
                when (stage) {
                    0 -> npcl(Chathead.OLD_DEFAULT, "Hello, did you find the orb?").also { stage++ }
                    1 -> playerl(Chathead.FRIENDLY, "No, I'm afraid not.").also { stage++ }
                    2 -> npcl(Chathead.OLD_DEFAULT, "Please, we must have the orb if we are to survive.").also { stage = END_DIALOGUE }
                }
            }

            questStage == 40 -> {
                when (stage) {
                    0 -> npcl(Chathead.OLD_DEFAULT, "Khazard's men came. Without the orb we were defenceless.").also { stage++ }
                    1 -> npcl(Chathead.OLD_DEFAULT, "They killed many and then took our last hope, the other orbs.").also { stage++ }
                    2 -> npcl(Chathead.OLD_DEFAULT, "Now surely we're all doomed. Without them the spirit tree is useless.").also { stage = END_DIALOGUE }
                }
            }

            else -> when (stage) {
                0 -> npcl(Chathead.OLD_DEFAULT, "You're back, well done brave adventurer.").also { stage++ }
                1 -> npcl(Chathead.OLD_DEFAULT, "Now the orbs are safe we can perform the ritual for the spirit tree. We can live in peace once again.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.REMSAI_472)
}
