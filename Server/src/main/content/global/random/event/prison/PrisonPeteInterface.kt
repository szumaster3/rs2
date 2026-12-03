package content.global.random.event.prison

import core.api.sendModelOnInterface
import core.api.setAttribute
import core.game.interaction.InterfaceListener
import shared.consts.Components

/**
 * Represents the Prison Pete random event interface.
 */
class PrisonPeteInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        /*
         * Handles send random balloon NPC model.
         */

        onOpen(Components.MACRO_PRISON_PETE_273) { player, _ ->
            val model = PrisonPeteUtils.modelList.random()
            val npcId = PrisonPeteUtils.MODEL_TO_NPC[model] ?: -1
            // Interface 273:3 starts the spinner in its revision 578 on-load script (2113).
            sendModelOnInterface(player, Components.MACRO_PRISON_PETE_273, 3, model)
            setAttribute(player, PrisonPeteUtils.EXPECTED_NPC, npcId)
            return@onOpen true
        }
    }
}
