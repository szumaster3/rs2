package content.global.skill.construction

import core.api.sendMessage
import core.api.setVarbit
import core.api.setVarc
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.link.warning.WarningManager
import core.game.node.entity.player.link.warning.WarningType
import shared.consts.Components
import shared.consts.Vars

/**
 * Handles the house options interface.
 */
class HouseOptionInterface : InterfaceListener {

    companion object {
        const val TELEPORT_OUTSIDE_VARBIT = 6450
        private const val BUILD_MODE_ON = 15
        private const val BUILD_MODE_OFF = 1
        private const val TELEPORT_OUTSIDE = 25
        private const val TELEPORT_INSIDE = 26
        private const val EXPEL_GUESTS = 27
        private const val LEAVE_HOUSE = 29
    }

    override fun defineInterfaceListeners() {
        onOpen(Components.POH_HOUSE_OPTIONS_398) { player, _ ->
            // Component.open calls the hook before IF_OPENSUB. script2681 reads varc 944 on load.
            setVarc(player, Vars.VARC_POH_ROOM_COUNT_944, player.houseManager.roomAmount)
            true
        }
        onNative(Components.POH_HOUSE_OPTIONS_398) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            when (buttonID) {
                BUILD_MODE_ON -> {
                    WarningManager.trigger(player, WarningType.PLAYER_OWNED_HOUSES) {
                        player.houseManager.toggleBuildingMode(player, true)
                    }
                }
                BUILD_MODE_OFF -> player.houseManager.toggleBuildingMode(player, false)
                TELEPORT_OUTSIDE -> setVarbit(player, TELEPORT_OUTSIDE_VARBIT, 1, save = true)
                TELEPORT_INSIDE -> setVarbit(player, TELEPORT_OUTSIDE_VARBIT, 0, save = true)
                EXPEL_GUESTS -> if (player.houseManager.isInHouse(player)) player.houseManager.expelGuests(player)

                LEAVE_HOUSE -> {
                    if (!player.houseManager.isInHouse(player)) {
                        sendMessage(player, "You can't do this outside of your house.")
                    } else {
                        HouseManager.leave(player)
                    }
                }

                else -> return@onNative false
            }
            true
        }
    }
}
