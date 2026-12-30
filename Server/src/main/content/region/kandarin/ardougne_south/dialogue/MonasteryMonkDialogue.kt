package content.region.kandarin.ardougne_south.dialogue

import content.data.Quests

import content.region.kandarin.ardougne_south.quest.monks_friend.dialogue.MonasteryMonkDialogueFile
import core.api.getQuestStage
import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Monastery Monk dialogue.
 */
@Initializable
class MonasteryMonkDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (getQuestStage(player, Quests.MONKS_FRIEND.questName) < 1) {
            npcl(Chathead.NEUTRAL, "Peace brother.")
            stage = 0
            return true
        }
        openDialogue(player, MonasteryMonkDialogueFile())
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.MONK_ARDOUGNE_281)
}
