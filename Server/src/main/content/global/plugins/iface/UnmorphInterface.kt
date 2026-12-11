package content.global.plugins.iface

import core.api.playAudio
import core.api.resetAnimator
import core.api.restoreTabs
import core.game.interaction.InterfaceListener
import shared.consts.Components

class UnmorphInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onClose(Components.TZHAAR_UNMORPH_375) { player, _ ->
            player.appearance.transformNPC(-1)
            player.unlock()
            playAudio(player, 1521)
            resetAnimator(player)
            restoreTabs(player)
            return@onClose true
        }
    }
}
