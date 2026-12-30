package content.region.kandarin.outpost.quest.making_history.book

import content.global.plugin.iface.BookInterface
import core.game.node.entity.player.Player

class OutpostHistory {
    companion object {
        fun openBook(player: Player) {
            BookInterface.openBook(player, "outpost_history")
        }
    }
}
