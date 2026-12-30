package content.region.islands.tutorial_island.dialogue

import content.data.GameAttributes
import content.region.islands.tutorial_island.plugin.TutorialStage
import core.api.getAttribute
import core.api.setAttribute
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Banker dialogue in Tutorial island.
 */
class BankerGuideDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.NOOBBANKER_953)
        when (stage) {
            START_DIALOGUE -> npc(Chathead.HALF_ASKING,"Good day, would you like to access your bank account?").also { stage++ }
            1 -> options("Yes.", "No, thanks.").also { stage++ }
            2 -> when (buttonID) {
                1 -> {
                    end()
                    val player = player ?: return
                    if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) == 56) {
                        setAttribute(player, GameAttributes.TUTORIAL_STAGE, 57)
                        TutorialStage.load(player, 57)
                    }
                    player.bank.open()
                }
                2 -> end()
            }
        }
    }
}
