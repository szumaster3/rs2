package content.global.plugins.iface

import content.data.GameAttributes
import content.global.plugins.npc.MusicianListener
import core.api.getAttribute
import core.api.openInterface
import core.api.sendMessage
import core.game.component.Component
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Components

class MainGameInterface : InterfaceListener {
    val TOPLEVEL = Components.TOPLEVEL_548
    val TOPLEVEL_FS = Components.TOPLEVEL_FULLSCREEN_746
    val RUN_BUTTON = Components.TOPSTAT_RUN_750
    val FILTER_BUTTONS = Components.FILTERBUTTONS_751
    val REPORT_ABUSE = Components.SNAPSHOT_MAIN_V2_594 // snapshot_main_v2 (verified cache name hash; report UI in group 594)

    override fun defineInterfaceListeners() {
        onNative(FILTER_BUTTONS, 25) { player, _, operation, _, slot, _ ->
            if (slot == -1 && operation in InterfaceOperation.OP2..InterfaceOperation.OP4) {
                player.settings.assistSetting = operation - InterfaceOperation.OP2
            }
            true
        }

        onNative(FILTER_BUTTONS, 28) { player, _, operation, _, slot, _ ->
            if (operation == InterfaceOperation.OP1 && slot == -1) openReport(player)
            true
        }

        onNative(RUN_BUTTON){player, _, operation, buttonID, _, _ ->
            if (buttonID == 1) when (operation) {
                InterfaceOperation.OP1 -> player.settings.toggleRun()
                InterfaceOperation.OP2 -> MusicianListener.rest(player)
            }
            return@onNative true
        }

        // The fixed and resizable IF3 roots expose World Map as OP1 on these static components.
        onNative(TOPLEVEL_FS, 174) { player, _, operation, _, slot, _ ->
            if (operation == InterfaceOperation.OP1 && slot == -1) openMapOrTutorialObjectives(player)
            true
        }
        onNative(TOPLEVEL, 130) { player, _, operation, _, slot, _ ->
            if (operation == InterfaceOperation.OP1 && slot == -1) openMapOrTutorialObjectives(player)
            true
        }
    }

    private fun openMapOrTutorialObjectives(player: Player) {
        if (getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false)) configureWorldMap(player)
        else openInterface(player, Components.TUTORIAL3_CAMERACONTROLS_897)
    }

    fun openReport(player: Player) {
        // snapshot_main_load is the revision 578 on-load script on component 32.
        player.interfaceManager.openModalPane(Component(REPORT_ABUSE))
    }

    private fun configureWorldMap(player: Player) {
        if (player.inCombat()) {
            sendMessage(player, "It wouldn't be very wise opening the world map during combat.")
            return
        }
        if (player.locks.isInteractionLocked() || player.locks.isMovementLocked()) {
            sendMessage(player, "You can't do this right now.")
            return
        }
        val posHash = player.location.z shl 28 or (player.location.x shl 14) or player.location.y
        player.packetDispatch.sendVarcUpdate(622.toShort(), posHash)
        player.packetDispatch.sendVarcUpdate(674, posHash)
        if (player.interfaceManager.openModalPane(Component(Components.WORLDMAP_755)) != null) {
            WorldMapInterface.enableKeyOptions(player)
        }
    }
}
