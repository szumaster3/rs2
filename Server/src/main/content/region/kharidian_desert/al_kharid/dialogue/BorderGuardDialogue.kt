package content.region.kharidian_desert.al_kharid.dialogue

import content.data.Quests
import content.region.kharidian_desert.al_kharid.plugin.AlkharidPlugin
import core.api.isQuestComplete
import core.game.dialogue.DialogueFile
import core.game.world.map.Location
import core.tools.END_DIALOGUE
import core.game.dialogue.Chathead
import shared.consts.NPCs

/**
 * Represents the Border Guard dialogue.
 * @author 'Vexia
 */
class BorderGuardDialogue(private var gateLocation: Location? = null) : DialogueFile() {

    private fun cross(payToll: Boolean) {
        val p = player ?: return
        end()
        AlkharidPlugin.crossTollGate(p, gateLocation, payToll)
    }

    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            0 -> {
                if (gateLocation == null) gateLocation = AlkharidPlugin.findTollGate(p)
                player("Can I come through this gate?")
                stage++
            }
            1 -> if (!isQuestComplete(p, Quests.PRINCE_ALI_RESCUE.questName)) {
                npcl(NPCs.BORDER_GUARD_7912, Chathead.FRIENDLY, "You must pay a toll of 10 gold coins to pass.").also { stage++ }
            } else {
                npcl(NPCs.BORDER_GUARD_7912, Chathead.FRIENDLY, "You may pass for free, you are a friend of Al-Kharid.").also { stage = 100 }
            }

            2 -> options("Okay, I'll pay.", "Who does my money go to?", "No thanks, I'll walk around.").also { stage++ }
            3 -> when (buttonID) {
                1 -> cross(true)

                2 -> player("Who does my money go to?").also { stage = 20 }
                3 -> player("No thanks, I'll walk around.").also { stage++ }
            }

            4 -> npcl(NPCs.BORDER_GUARD_7912, Chathead.FRIENDLY, "As you wish. Don't go too near the scorpions.").also { stage = END_DIALOGUE }
            20 -> npc(NPCs.BORDER_GUARD_7912, "The money goes to the city of Al-Kharid.", "Will you pay the toll?").also { stage++ }
            21 -> options("Okay, I'll pay.", "No thanks, I'll walk around.").also { stage++ }
            22 -> when (buttonID) {
                1 -> cross(true)

                2 -> player("No thanks, I'll walk around.").also { stage = 4 }
            }

            100 -> cross(false)
        }
    }
}
