package content.global.ame.event.prison_pete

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

        onOpen(Components.PRISONPETE_273) { player, component ->
            component.afterOpen = {
                val model = PrisonPeteUtils.modelList.random()
                val npcId = PrisonPeteUtils.MODEL_TO_NPC.getValue(model)
                sendModelOnInterface(player, Components.PRISONPETE_273, 3, model)
                setAttribute(player, PrisonPeteUtils.EXPECTED_NPC, npcId)
            }
            return@onOpen true
        }
    }
}
