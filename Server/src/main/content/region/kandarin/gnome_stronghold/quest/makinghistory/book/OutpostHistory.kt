package content.region.kandarin.gnome_stronghold.quest.makinghistory.book

import content.global.plugins.iface.BookInterface
import core.game.node.entity.player.Player

class OutpostHistory {
    companion object {
        fun openBook(player: Player) {
            BookInterface.openBook(player, "outpost_history")
        }
    }
}
