package content.global.plugins.iface

import core.api.getAttribute
import core.api.playAudio
import core.api.removeAttribute
import core.api.resetAnimator
import core.api.restoreTabs
import core.game.interaction.InterfaceListener
import shared.consts.Components

class UnmorphInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onClose(Components.TZHAAR_UNMORPH_375) { player, _ ->
            player.appearance.transformNPC(-1)
            player.unlock()
            if (getAttribute(player, "morph:teleport-lock", false)) {
                player.locks.unlockTeleport()
                removeAttribute(player, "morph:teleport-lock")
            }
            playAudio(player, 1521)
            resetAnimator(player)
            restoreTabs(player)
            return@onClose true
        }
    }
}
