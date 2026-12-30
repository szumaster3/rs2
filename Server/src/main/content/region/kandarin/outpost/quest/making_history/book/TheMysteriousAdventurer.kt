package content.region.kandarin.outpost.quest.making_history.book

import content.global.plugin.iface.BookInterface
import core.game.node.entity.player.Player

class TheMysteriousAdventurer {
    companion object {
        fun openBook(player: Player) {
            BookInterface.openBook(player, "the_mysterious_adventurer")
        }
    }
}
