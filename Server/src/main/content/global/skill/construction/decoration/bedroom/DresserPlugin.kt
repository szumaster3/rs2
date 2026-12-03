package content.global.skill.construction.decoration.bedroom

import content.global.plugins.iface.AppearanceInterface
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Animations
import shared.consts.Scenery

class DresserPlugin : InteractionListener {
    override fun defineListeners() {
        on(DRESSER_FURNITURE_IDS, IntType.SCENERY, "preen") { player, node ->
            animate(player, Animations.POH_POSE_AT_DRESSER_3670)

            val interfaceId = AppearanceInterface.HAIRDRESSER_INTERFACE_ID
            openInterface(player, interfaceId)
            sendString(player, node.name, interfaceId, 20)
            playAudio(player, 939)
            return@on true
        }
    }

    companion object {
        private val DRESSER_FURNITURE_IDS = intArrayOf(
            Scenery.SHAVING_STAND_13162,
            Scenery.SHAVING_STAND_13163,
            Scenery.DRESSER_13164,
            Scenery.DRESSER_13165,
            Scenery.DRESSER_13166,
            Scenery.DRESSER_13167,
            Scenery.DRESSER_13168
        )
    }
}
