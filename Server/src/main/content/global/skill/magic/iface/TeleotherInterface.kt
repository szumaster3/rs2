package content.global.skill.magic.iface

import core.api.getAttribute
import core.api.lock
import core.api.removeAttribute
import core.api.teleport
import core.api.visualize
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.world.map.Location
import core.game.node.entity.player.link.TeleportManager.TeleportType
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Graphics

class TeleotherInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.TELEPORT_OTHER_326) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.CONTINUE_INDEX || slot != -1 || buttonID !in 5..6) return@onNative true
            val destination = getAttribute<Location?>(player, "t-o_location", null)
            removeAttribute(player, "t-o_location")
            player.interfaceManager.close()
            if (buttonID == 5 && destination != null) {
                lock(player, 2)
                if (teleport(player, destination, TeleportType.TELE_OTHER)) {
                    visualize(player, Animations.HUMAN_TELEPORT_OTHER_IMPACT_1816, Graphics.TELEPORT_OTHER_IMPACT_342)
                }
            }
            return@onNative true
        }
    }
}
