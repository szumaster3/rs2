package content.global.plugins.item.books_and_scrolls.impl.manual

import content.global.plugins.item.books_and_scrolls.BookInterface
import content.global.plugins.item.books_and_scrolls.BookLine
import content.global.plugins.item.books_and_scrolls.Page
import content.global.plugins.item.books_and_scrolls.PageSet
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import shared.consts.Items

class LiftManual : InteractionListener {

    /*
     * A Lift manual, or AMCE Lift-In-A-Box User Manual, is obtained during the Royal Trouble quest.
     * Sources: https://youtu.be/uJf62k64c_E?si=GYpaNH0cJxt9Cpy1&t=561
     */

    companion object {
        private const val LIFT_MANUAL = Items.LIFT_MANUAL_7972
        private val CONTENTS = arrayOf(
            PageSet(
                Page(
                    BookLine("Troubleshooting your", 55),
                    BookLine("AMCE Lift-In-A-Box", 56),
                    BookLine("${core.tools.DARK_RED}'My lift doesn't work!'</col>", 58),
                    BookLine("1. Have you added the", 60),
                    BookLine("pulleys? Make sure you", 61),
                    BookLine("have a long top beam with", 62),
                    BookLine("a pulley, and pulleys on", 63),
                    BookLine("the two crossbeams. We", 64),
                    BookLine("recommend AMCE", 65),
                ),
                Page(
                    BookLine("Pulley-Beams-In-A-Box.", 66),
                    BookLine("2. Have you attached a", 68),
                    BookLine("rope? Wind one of your", 69),
                    BookLine("AMCE Ropes-In-A-Box", 70),
                    BookLine("through the pulleys.", 71),
                    BookLine("3. Is the platform", 73),
                    BookLine("broken? Repair it with", 74),
                    BookLine("one of your AMCE", 75),
                    BookLine("Beams-In-A-Box.", 76),
                ),
            ),
            PageSet(
                Page(
                    BookLine("4. Have you added the", 55),
                    BookLine("engine? The AMCE Lift-", 56),
                    BookLine("In-A-Box does not", 57),
                    BookLine("include an engine.", 58),
                    BookLine("5. Have you added coal", 60),
                    BookLine("to the engine? All", 61),
                    BookLine("compatible coal engines", 62),
                    BookLine("have a maximum load of", 63),
                    BookLine("five chunks of coal.", 64),
                ),
                Page(
                    BookLine("(AMCE Lift-In-A-Box,", 67),
                    BookLine("Pulley-Beams-In-A-Box,", 68),
                    BookLine("Beams-In-A-Box and", 69),
                    BookLine("Ropes-In-A-Box are all", 70),
                    BookLine("registered trademarks of", 71),
                    BookLine("Ali Morrisane Commercial", 72),
                    BookLine("Enterprises (AMCE) Ltd.)", 73),
                ),
            ),
        )
    }

    @Suppress("UNUSED_PARAMETER")
    private fun display(player: Player, pageNum: Int, buttonID: Int): Boolean {
        BookInterface.pageSetup(
            player,
            BookInterface.FANCY_BOOK_3_49,
            "",
            CONTENTS,
            showPageNumbers = false,
        )
        return true
    }

    override fun defineListeners() {
        on(LIFT_MANUAL, IntType.ITEM, "read") { player, _ ->
            BookInterface.openBook(player, BookInterface.FANCY_BOOK_3_49, ::display)
            return@on true
        }
    }
}
