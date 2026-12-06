package content.global.skill.construction.decoration.bookcase

import core.api.*
import core.cache.def.impl.DataMap
import core.cache.def.impl.QuestDefinition
import core.cache.def.impl.Struct
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Scenery as Objects

/**
 * Handles the poh bookcase catalogue and book retrieval.
 * Source: https://runescape.salmoneus.net/skill-training/construction-level-by-level-part-i.html
 */
class BookcaseInterface : InteractionListener, InterfaceListener {
    companion object {
        private const val POH_BOOKCASE = 87
        private const val TITLE = 15
        private const val CLOSE = 16
        private const val BOOK_LIST = 17
        private const val BOOK_ENUM = 845
        private const val END_STRUCT = 345
        private const val ITEM_PARAM = 813
        private const val QUEST_STRUCT_PARAM = 923
        private const val QUEST_SLOT_PARAM = 847
        private const val FIRST_BOOK_VARC = 1040
        private const val VARC_COUNT = 3
        private const val BITS_PER_VARC = 32
        private const val MAX_BOOKS = VARC_COUNT * BITS_PER_VARC
        private const val ACTIVE_BOOKS = "con:bookcase:active"
        private const val DISCOVERED_BOOKS = "/save:con:bookcase:discovered:"
        private val defaultBooks = setOf(Items.CONSTRUCTION_GUIDE_8463, Items.GAME_BOOK_7681)

        private val BOOKCASES = intArrayOf(
            Objects.BOOKCASE_13597, Objects.BOOKCASE_13598, Objects.BOOKCASE_13599
        )

        private data class Book(val slot: Int, val itemId: Int, val questStruct: Int) {
            val questId: Int? by lazy {
                if (questStruct < 0) null
                else QuestDefinition.forSlot(Struct.get(questStruct).getParam(QUEST_SLOT_PARAM, -1))?.id
            }
        }

        private val books: List<Book> by lazy {
            val catalogue = DataMap.get(BOOK_ENUM)
            buildList {
                for (slot in 0 until MAX_BOOKS) {
                    val structId = catalogue.dataStore[slot] as? Int ?: continue
                    if (structId == END_STRUCT) break
                    val definition = Struct.get(structId)
                    val itemId = definition.getParam(ITEM_PARAM, -1)
                    if (itemId < 0) continue
                    add(Book(slot, itemId, definition.getParam(QUEST_STRUCT_PARAM, -1)))
                }
            }
        }

        /**
         * Returns the item ids in the bookcase catalogue.
         */
        fun catalogueItemIds(): List<Int> = books.map { it.itemId }.distinct()

        private val nonQuestBooksByItem by lazy {
            books.filter { it.questStruct < 0 && it.itemId !in defaultBooks }.associateBy { it.itemId }
        }

        /**
         * Records books obtained outside the bookcase so they remain available after being lost.
         */
        @JvmStatic
        fun recordDiscoveredBooks(player: Player, items: Array<out Item?>) {
            for (item in items) {
                if (item == null || item.amount <= 0) continue
                val book = nonQuestBooksByItem[item.id] ?: continue
                markDiscovered(player, book)
            }
        }

        private fun discoveryKey(book: Book) = DISCOVERED_BOOKS + (book.slot / BITS_PER_VARC)

        private fun discoveryBit(book: Book) = 1 shl (book.slot % BITS_PER_VARC)

        private fun markDiscovered(player: Player, book: Book) {
            val key = discoveryKey(book)
            val mask = getAttribute(player, key, 0)
            val bit = discoveryBit(book)
            if ((mask and bit) == 0) setAttribute(player, key, mask or bit)
        }
    }

    override fun defineListeners() {

        /*
         * Handles interaction with bookcase.
         */

        on(BOOKCASES, SCENERY, "search") { player, _ ->
            openInterface(player, POH_BOOKCASE)
            return@on true
        }
    }

    override fun defineInterfaceListeners() {
        onOpen(POH_BOOKCASE) { player, component ->
            val available = availableBooks(player)
            val masks = IntArray(VARC_COUNT)
            for (book in available) {
                val index = book.slot / BITS_PER_VARC
                masks[index] = masks[index] or (1 shl (book.slot % BITS_PER_VARC))
            }
            // The onload script reads these values before building the dynamic children.
            masks.forEachIndexed { index, mask -> setVarc(player, FIRST_BOOK_VARC + index, mask) }
            setAttribute(player, ACTIVE_BOOKS, available.mapTo(HashSet()) { it.slot })
            component.afterOpen = {
                sendString(player, "The Library of ${player.username}", POH_BOOKCASE, TITLE)
                val settings = IfaceSettingsBuilder()
                    .enableOptions(InterfaceOperation.OP1, InterfaceOperation.OP10).build()
                for (book in available) {
                    sendIfaceSettings(player, settings, BOOK_LIST, POH_BOOKCASE, book.slot, book.slot)
                }
            }
            true
        }

        onNative(POH_BOOKCASE) { player, _, operation, button, slot, _ ->
            if (button == CLOSE && operation == InterfaceOperation.OP1 && slot == -1) {
                closeInterface(player)
                return@onNative true
            }
            if (button != BOOK_LIST || operation !in intArrayOf(InterfaceOperation.OP1, InterfaceOperation.OP10)) {
                return@onNative false
            }
            val active = player.getAttribute<Set<Int>>(ACTIVE_BOOKS) ?: return@onNative false
            val book = books.firstOrNull { it.slot == slot && slot in active } ?: return@onNative false
            when (operation) {
                InterfaceOperation.OP1 -> takeBook(player, book)
                InterfaceOperation.OP10 -> sendMessage(player, Item(book.itemId).definition.examine)
            }
            true
        }

        onClose(POH_BOOKCASE) { player, _ ->
            removeAttribute(player, ACTIVE_BOOKS)
            return@onClose true
        }
    }

    private fun availableBooks(player: Player): List<Book> {
        return books.filter { book ->
            when {
                book.itemId in defaultBooks -> true
                book.questStruct >= 0 -> questUnlocked(player, book)
                else -> discovered(player, book)
            }
        }
    }

    private fun questUnlocked(player: Player, book: Book): Boolean {
        val questId = book.questId ?: return false
        return player.questRepository.getStage(questId) >= 100
    }

    private fun discovered(player: Player, book: Book): Boolean {
        if ((getAttribute(player, discoveryKey(book), 0) and discoveryBit(book)) != 0) return true
        if (!inInventory(player, book.itemId) && !inBank(player, book.itemId)) return false
        markDiscovered(player, book)
        return true
    }

    private fun takeBook(player: Player, book: Book) {
        // Recheck the server-side eligibility rather than trusting a client child or item ID.
        if (book !in availableBooks(player)) return
        if (inInventory(player, book.itemId)) {
            sendMessage(player, "You already have this book in your inventory.")
            return
        }
        if (freeSlots(player) <= 0 || !addItem(player, book.itemId, 1)) {
            sendMessage(player, "You don't have enough inventory space.")
            return
        }
        sendMessage(player, "You take the book from the bookcase.")
    }
}
