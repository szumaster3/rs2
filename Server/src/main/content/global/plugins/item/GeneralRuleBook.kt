package content.global.plugins.item

import content.global.plugins.iface.BookInterface
import core.game.node.entity.player.Player

/**
 * @author ovenbreado
 * @author 'Vexia
 */
class GeneralRuleBook {
    /*
     * This is not an item book, but opened when asking
     * a Town Crier for the Rules.
     */

    companion object {
        /**
         * Maps native index buttons to the spreads containing their rules.
         */
        private val indexPages = mapOf(
            104 to 1,
            106 to 1,
            108 to 2,
            110 to 2,
            112 to 3,
            114 to 3,
            116 to 4,
            118 to 4,
            120 to 4,
            122 to 5,
            124 to 5,
            126 to 5,
            128 to 6,
            134 to 7,
            136 to 7,
            138 to 7,
            140 to 7,
            142 to 8,
            144 to 8,
            146 to 8,
        )

        /**
         * Returns the index heading and link components in reading order.
         */
        internal fun indexComponents(): List<Int> = listOf(38) + indexPages.keys

        /**
         * Resolves the selected spread for a native rules index button.
         */
        internal fun indexPage(page: Int, button: Int): Int = when {
            page == 0 -> indexPages[button] ?: page
            button == 159 -> 0
            else -> page
        }

        /**
         * Opens the rules book with its interactive index.
         */
        fun openBook(player: Player) {
            BookInterface.openBook(player, "general_rule_book")
        }
    }
}
