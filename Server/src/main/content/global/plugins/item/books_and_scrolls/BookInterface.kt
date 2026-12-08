package content.global.plugins.item.books_and_scrolls

import core.api.*
import core.game.component.Component
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Sounds

/**
 * Renders the native book layouts and handles page and index navigation.
 * @author ovenbreado
 */
class BookInterface : InterfaceListener {
    companion object {
        const val CALLBACK_ATTRIBUTE = "bookInterfaceCallback"
        const val CURRENT_PAGE_ATTRIBUTE = "bookInterfaceCurrentPage"

        const val FANCY_BOOK_26 = Components.BOOK_26
        const val FANCY_BOOK_2_27 = Components.BOOK_27
        const val FANCY_BOOK_3_49 = Components.BOOK_49

        val FANCY_BOOK_26_LINE_IDS = arrayOf(
            101, 65, 66, 97, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81,
            82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96
        )
        val FANCY_BOOK_2_27_LINE_IDS = arrayOf(
            163, 5, 6, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52,
            53, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67
        )

        val FANCY_BOOK_26_IMAGE_ENABLE_DRAW_IDS = arrayOf(
            // Left.  [Index 0-14]
            1,3,5,7,9,11,13,15,17,19,21,23,25,27,29,
            // Right. [Index 15-29]
            31,33,35,37,39,41,43,45,47,49,51,53,55,57,59
        )

        val FANCY_BOOK_26_IMAGE_DRAW_IDS = arrayOf(
            // Left.  [Index 0-14]
            2,4,6,8,10,12,14,16,18,20,22,24,26,28,30,
            // Right. [Index 15-29]
            32,34,36,38,40,42,44,46,48,50,52,54,56,58,60
        )

        val FANCY_BOOK_3_49_LINE_IDS = arrayOf(6, 77, 78, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76)
        val FANCY_BOOK_26_BUTTON_IDS = arrayOf(61, 63)
        val FANCY_BOOK_2_27_BUTTON_IDS = arrayOf(1, 3, 159, 100, 102, 104, 106, 108, 110, 112, 114, 116, 118, 120, 122, 124, 126, 128, 130, 132, 134, 136, 138, 140, 142, 144, 146, 148, 150, 152, 154, 156, 158)
        val FANCY_BOOK_3_49_BUTTON_IDS = arrayOf(51, 53)

        val FANCY_BOOK_3_49_IMAGE_ENABLE_DRAW_IDS = arrayOf(
            // Left.  [Index 0-10]
            7,9,11,13,15,17,19,21,23,25,27,
            // Right. [Index 11-20]
            29,31,33,35,37,39,41,43,45,47,49
        )

        val FANCY_BOOK_3_49_IMAGE_DRAW_IDS = arrayOf(
            // Left.
            8,10,12,14,16,18,20,22,24,26,28,
            // Right.
            30,32,34,36,38,40,42,44,46,48,50
        )

        val FANCY_BOOK_2_27_IMAGE_ENABLE_DRAW_IDS = arrayOf(9, 11, 13, 15, 17, 19, 21, 23, 25, 27, 29, 31, 33, 35, 37, 69, 71, 73, 75, 77, 79, 81, 83, 85, 87, 89, 91, 93, 95, 97)
        val FANCY_BOOK_2_27_IMAGE_DRAW_IDS = arrayOf(10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 36, 68, 70, 72, 74, 76, 78, 80, 82, 84, 86, 88, 90, 92, 94, 96, 98)

        private const val PAGE_COUNT_ATTRIBUTE = "bookInterfacePageCount"
        private const val PAGINATION_ATTRIBUTE = "bookInterfacePagination"

        private class Layout(val lines: Array<Int>, buttons: Array<Int>, val close: Int) {
            val title = lines[0]
            val leftPageNumber = lines[1]
            val rightPageNumber = lines[2]
            val bodyLines = lines.drop(3)
            val rightLines = bodyLines.drop(bodyLines.size / 2)
            val links = buttons.drop(2).toSet()
            val previous = buttons[0]
            val next = buttons[1]
        }

        private val layouts = mapOf(
            FANCY_BOOK_26 to Layout(FANCY_BOOK_26_LINE_IDS, FANCY_BOOK_26_BUTTON_IDS, 67),
            FANCY_BOOK_2_27 to Layout(FANCY_BOOK_2_27_LINE_IDS, FANCY_BOOK_2_27_BUTTON_IDS, 7),
            FANCY_BOOK_3_49 to Layout(FANCY_BOOK_3_49_LINE_IDS, FANCY_BOOK_3_49_BUTTON_IDS, 5),
        )

        fun supports(interfaceId: Int): Boolean = interfaceId in layouts

        /**
         * Opens a book and registers the callback for its pages.
         */
        fun openBook(
            player: Player,
            bookComponent: Int,
            displayCallback: (player: Player, pageNum: Int, buttonId: Int) -> Boolean,
        ) {
            if (!supports(bookComponent)) return
            if (player.interfaceManager.open(Component(bookComponent))?.id != bookComponent) return
            setAttribute(player, CURRENT_PAGE_ATTRIBUTE, 0)
            setAttribute(player, CALLBACK_ATTRIBUTE, displayCallback)
            setAttribute(player, PAGE_COUNT_ATTRIBUTE, 1)
            setAttribute(player, PAGINATION_ATTRIBUTE, false)
            animate(player, Animations.HUMAN_READBOOK_1350)
            displayCallback(player, 0, 0)
        }

        /**
         * Renders a page without reopening the book or writing a widget twice.
         */
        fun pageSetup(
            player: Player,
            bookComponent: Int,
            title: String,
            contents: Array<PageSet>,
            hasPagination: Boolean = true,
            showPageNumbers: Boolean = hasPagination,
        ) {
            val layout = layouts[bookComponent] ?: return
            if (!player.interfaceManager.hasMainComponent(bookComponent) || contents.isEmpty()) return
            val currentPage = getAttribute(player, CURRENT_PAGE_ATTRIBUTE, 0).coerceIn(contents.indices)
            setAttribute(player, CURRENT_PAGE_ATTRIBUTE, currentPage)
            setAttribute(player, PAGE_COUNT_ATTRIBUTE, contents.size)
            setAttribute(player, PAGINATION_ATTRIBUTE, hasPagination)

            val spread = contents[currentPage]
            val text = HashMap<Int, String>(layout.lines.size + layout.links.size)
            for (page in spread.pages) {
                for (line in page.lines) text[line.child] = line.message
            }

            val dispatch = player.packetDispatch
            dispatch.sendString(title, bookComponent, layout.title)
            for (line in layout.bodyLines) dispatch.sendString(text[line] ?: "", bookComponent, line)
            val hasRightPage = spread.pages.size > 1 || layout.rightLines.any { !text[it].isNullOrEmpty() }
            setPageNumbers(player, bookComponent, currentPage, hasRightPage, showPageNumbers)
            dispatch.sendInterfaceConfig(bookComponent, layout.previous, !hasPagination || currentPage == 0)
            dispatch.sendInterfaceConfig(bookComponent, layout.next, !hasPagination || isLastPage(currentPage, contents.size))
            for (link in layout.links) {
                val label = text[link]
                dispatch.sendInterfaceConfig(bookComponent, link, label == null)
                if (label != null) dispatch.sendString(label, bookComponent, link)
            }
        }

        /**
         * Updates the native page numbers independently of page navigation.
         */
        fun setPageNumbers(player: Player, bookComponent: Int, currentPage: Int, hasRightPage: Boolean, visible: Boolean = true) {
            val layout = layouts[bookComponent] ?: return
            if (!player.interfaceManager.hasMainComponent(bookComponent)) return
            val dispatch = player.packetDispatch
            val showRight = visible && hasRightPage
            dispatch.sendString(if (visible) (currentPage * 2 + 1).toString() else "", bookComponent, layout.leftPageNumber)
            dispatch.sendString(if (showRight) (currentPage * 2 + 2).toString() else "", bookComponent, layout.rightPageNumber)
            dispatch.sendInterfaceConfig(bookComponent, layout.leftPageNumber, !visible)
            dispatch.sendInterfaceConfig(bookComponent, layout.rightPageNumber, !showRight)
        }

        /**
         * Clears the book's text widgets.
         */
        fun clearBookLines(player: Player, componentId: Int, bookLineIds: Array<Int>) {
            bookLineIds.forEach { player.packetDispatch.sendString("", componentId, it) }
        }

        /**
         * Hides the book's navigation widgets.
         */
        fun clearButtons(player: Player, componentId: Int, bookButtonIds: Array<Int>) {
            bookButtonIds.forEach { player.packetDispatch.sendInterfaceConfig(componentId, it, true) }
        }

        /**
         * Sets the book title.
         */
        fun setTitle(player: Player, componentId: Int, bookLineIds: Array<Int>, title: String) {
            player.packetDispatch.sendString(title, componentId, bookLineIds[0])
        }

        /**
         * Displays a model on a book page if visible.
         */
        fun setModelOnPage(player: Player, pageSet: Int, modelId: Int, componentId: Int, enableLineId: Int, drawLineId: Int, zoom: Int, pitch: Int, yaw: Int) {
            if (pageSet == getAttribute(player, CURRENT_PAGE_ATTRIBUTE, 0)) {
                player.packetDispatch.sendInterfaceConfig(componentId, enableLineId, false)
                player.packetDispatch.sendModelOnInterface(modelId, componentId, drawLineId, 0)
                player.packetDispatch.sendAngleOnInterface(componentId, drawLineId, zoom, pitch, yaw)
            } else {
                player.packetDispatch.sendInterfaceConfig(componentId, enableLineId, true)
            }
        }

        /**
         * Displays an NPC with animation on a page of the book.
         */
        fun setNpcOnPage(player: Player, pageSet: Int, npcId: Int, componentId: Int, enableLineId: Int, drawLineId: Int, animationId: Int, zoom: Int = 700) {
            val currentPage = getAttribute(player, CURRENT_PAGE_ATTRIBUTE, 0)
            if (pageSet == currentPage) {
                sendInterfaceConfig(player, componentId, enableLineId, false)
                sendNpcOnInterface(player, npcId, componentId, drawLineId)
                sendAnimationOnInterface(player, animationId, componentId, drawLineId)
                sendAngleOnInterface(player, componentId, drawLineId, zoom, 0, 0)
            } else {
                sendInterfaceConfig(player, componentId, enableLineId, true)
            }
        }

        /**
         * Checks if given page is the last one.
         */
        fun isLastPage(pageNum: Int, totalPages: Int): Boolean = pageNum == totalPages - 1

        /**
         * Handles a static pause button and refreshes the paused book interface.
         */
        private fun changePageAndCallback(player: Player, interfaceId: Int, layout: Layout, buttonId: Int): Boolean {
            val callback = getAttribute<((Player, Int, Int) -> Boolean)?>(player, CALLBACK_ATTRIBUTE, null) ?: return false
            val currentPage = getAttribute(player, CURRENT_PAGE_ATTRIBUTE, 0)
            val pageCount = getAttribute(player, PAGE_COUNT_ATTRIBUTE, 1)
            val pagination = getAttribute(player, PAGINATION_ATTRIBUTE, false)
            val increment = when (buttonId) {
                layout.previous -> -1
                layout.next -> 1
                in layout.links -> 0
                else -> return false
            }
            val nextPage = currentPage + increment
            if (increment != 0 && (!pagination || nextPage !in 0 until pageCount)) return false

            // Reattach the book before rendering the next page of a paused interface.
            if (player.interfaceManager.open(Component(interfaceId))?.id != interfaceId) return false
            setAttribute(player, CALLBACK_ATTRIBUTE, callback)
            setAttribute(player, CURRENT_PAGE_ATTRIBUTE, nextPage)
            setAttribute(player, PAGE_COUNT_ATTRIBUTE, pageCount)
            setAttribute(player, PAGINATION_ATTRIBUTE, pagination)

            playAudio(player, Sounds.TURN_BOOK_PAGE_2417)
            if (increment != 0) animate(player, if (increment > 0) 3140 else 3141)
            callback(player, nextPage, buttonId)
            return true
        }
    }

    override fun defineInterfaceListeners() {
        for ((interfaceId, layout) in layouts) {
            onNative(interfaceId) { player, _, operation, button, slot, _ ->
                if (slot != -1 || !player.interfaceManager.hasMainComponent(interfaceId)) return@onNative false
                when {
                    operation == InterfaceOperation.CONTINUE_INDEX -> changePageAndCallback(player, interfaceId, layout, button)
                    operation == InterfaceOperation.OP1 && button == layout.close -> player.interfaceManager.close()
                    else -> false
                }
            }
            onClose(interfaceId) { player, _ ->
                removeAttribute(player, CALLBACK_ATTRIBUTE)
                removeAttribute(player, CURRENT_PAGE_ATTRIBUTE)
                removeAttribute(player, PAGE_COUNT_ATTRIBUTE)
                removeAttribute(player, PAGINATION_ATTRIBUTE)
                true
            }
        }
    }
}

class PageSet(vararg pages: Page) {
    val pages: Array<out Page> = pages
}

class Page(vararg lines: BookLine) {
    val lines: Array<out BookLine> = lines
}

class BookLine(val message: String, val child: Int)
