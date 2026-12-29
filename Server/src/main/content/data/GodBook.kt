package content.data

import core.api.inInventory
import core.api.inventoryTransaction
import core.api.asItem
import core.api.hasAnItem
import core.api.isQuestComplete
import core.api.replaceSlot
import core.api.sendMessage
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items

/**
 * Represents the god books.
 * @author Vexia
 */
enum class GodBook(val bookId: Int, val damagedBookId: Int, val blessItemIds: IntArray, val pageIds: IntArray) {
    HOLY_BOOK(Items.HOLY_BOOK_3840, Items.DAMAGED_BOOK_3839, intArrayOf(Items.HOLY_SYMBOL_1718), intArrayOf(Items.SARADOMIN_PAGE_1_3827, Items.SARADOMIN_PAGE_2_3828, Items.SARADOMIN_PAGE_3_3829, Items.SARADOMIN_PAGE_4_3830)),
    BOOK_OF_BALANCE(Items.BOOK_OF_BALANCE_3844, Items.DAMAGED_BOOK_3843, intArrayOf(Items.HOLY_SYMBOL_1718, Items.UNHOLY_SYMBOL_1724), intArrayOf(Items.GUTHIX_PAGE_1_3835, Items.GUTHIX_PAGE_2_3836, Items.GUTHIX_PAGE_3_3837, Items.GUTHIX_PAGE_4_3838)),
    UNHOLY_BOOK(Items.UNHOLY_BOOK_3842, Items.DAMAGED_BOOK_3841, intArrayOf(Items.UNHOLY_SYMBOL_1724), intArrayOf(Items.ZAMORAK_PAGE_1_3831, Items.ZAMORAK_PAGE_2_3832, Items.ZAMORAK_PAGE_3_3833, Items.ZAMORAK_PAGE_4_3834));

    /**
     * Inserts a page into this [GodBook].
     *
     * @param player The player who is inserting the page.
     * @param book The damaged book.
     * @param page The selected page.
     */
    fun insertPage(player: Player, book: Item, page: Item) {
        val bookId = book.id
        val pageId = page.id
        if (!isQuestComplete(player, Quests.HORROR_FROM_THE_DEEP.questName)) {
            sendMessage(player, "You need to complete The Horror from the Deep quest to do this.")
            return
        }

        if (bookId != damagedBookId) return
        if (!inInventory(player, book)) return

        val data = player.savedData.globalData
        if (data.godBook != ordinal && (data.godBook != -1 || data.godPages.any { it })) {
            sendMessage(player, "You need to finish your current book first.")
            return
        }

        val pageIndex = getPageIndex(pageId)
        if (pageIndex !in 1..pageIds.size) {
            sendMessage(player, "This page cannot be used with this book.")
            return
        }

        if (hasPage(player, bookId, pageIndex)) {
            sendMessage(player, "The book already has that page.")
            return
        }

        if (inventoryTransaction(player) { removeFromSlot(page) }) {
            data.godBook = ordinal
            setPageHash(player, bookId, pageIndex)
            sendMessage(player, "You add the page to the book...")

            if (isComplete(player, bookId)) {
                replaceSlot(player, book.slot, this@GodBook.bookId.asItem())
                data.setGodBook(this)
                data.godPages.fill(false)
                data.godBook = -1
                sendMessage(player, "The book is now complete!")

                val message = when (this) {
                    UNHOLY_BOOK -> "unholy symbols"
                    HOLY_BOOK -> "holy symbols"
                    else -> "unblessed holy symbols"
                }
                sendMessage(player, "You can now use it to bless $message!")
            }
        }
    }

    /**
     * Checks if a given page id belongs to this book.
     * @param pageId The id of the page to check.
     * @return True if the page belongs to this book, false otherwise.
     */
    fun isPage(pageId: Int): Boolean = pageIds.contains(pageId)

    /**
     * Checks if the book is complete (all pages inserted) for the player.
     * @param player The player to check.
     * @param bookId The id of the book.
     * @return True if all pages are inserted, false otherwise.
     */
    fun isComplete(player: Player, bookId: Int): Boolean = (1..4).all { hasPage(player, bookId, it) }

    /**
     * Marks a specific page as inserted in the book for the player.
     * @param player The player updating the book.
     * @param bookId The id of the book.
     * @param pageIndex The index of the page to mark as inserted (1-4).
     */
    private fun setPageHash(player: Player, bookId: Int, pageIndex: Int) {
        if (bookId == damagedBookId && player.savedData.globalData.godBook == ordinal) {
            player.savedData.globalData.godPages[pageIndex - 1] = true
        }
    }

    /**
     * Checks if a page is already in the player book.
     * @param player The player to check.
     * @param bookId The id of the book.
     * @param pageIndex The page index to check (1-4).
     * @return True if the page is present, false otherwise.
     */
    fun hasPage(player: Player, bookId: Int, pageIndex: Int): Boolean =
        bookId == damagedBookId && player.savedData.globalData.godBook == ordinal &&
            player.savedData.globalData.godPages.getOrNull(pageIndex - 1) == true

    /**
     * Gets the 1-based index of a page in this book.
     * @param pageId The id of the page.
     * @return The index of the page (1-4), or 0 if not found.
     */
    private fun getPageIndex(pageId: Int): Int = pageIds.indexOf(pageId) + 1

    companion object {
        private val books = values()
        private val damagedBookIds = books.map { it.damagedBookId }.toIntArray()

        /**
         * Checks whether the player owns an incomplete god book.
         */
        fun hasDamagedBook(player: Player): Boolean = hasAnItem(player, *damagedBookIds).container != null

        /**
         * Gets the book for a saved ordinal.
         */
        fun forOrdinal(ordinal: Int): GodBook? = books.getOrNull(ordinal)

        /**
         * Finds the [GodBook] for the item id.
         * @param itemId The item id to check.
         * @param damaged True to search for a damaged book, false for the completed book.
         * @return The matching [GodBook] or null if none found.
         */
        fun forItem(itemId: Int, damaged: Boolean): GodBook? =
            books.find { if (damaged) it.damagedBookId == itemId else it.bookId == itemId }
    }
}