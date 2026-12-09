package content.global.plugins.iface

import content.global.plugins.item.GeneralRuleBook
import core.api.*
import core.game.component.Component
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.system.config.BookConfigParser
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Sounds

/**
 * Renders the native book layouts and handles page and index navigation.
 * @author ovenbreado
 */
class BookInterface : InterfaceListener {

    enum class Type(val interfaceId: Int) {
        // Standard book with 15 text lines per page.
        LONG(Components.BOOK_26),
        // Book with 15 text lines per page and interactive index components.
        INDEXED(Components.BOOK_27),
        // Compact book with 11 text lines per page.
        SHORT(Components.BOOK_49),
    }

    companion object {
        const val CALLBACK_ATTRIBUTE = "bookInterfaceCallback"
        const val CURRENT_PAGE_ATTRIBUTE = "bookInterfaceCurrentPage"

        const val FANCY_BOOK_26 = Components.BOOK_26
        const val FANCY_BOOK_2_27 = Components.BOOK_27
        const val FANCY_BOOK_3_49 = Components.BOOK_49

        private const val PAGE_COUNT_ATTRIBUTE = "bookInterfacePageCount"
        private const val NAVIGATION_ATTRIBUTE = "bookInterfaceNavigation"
        private const val MODELS_ATTRIBUTE = "bookInterfaceModels"

        private class Navigation {
            var hasPagination = false
            var showPageNumbers = false
            var hasRightPage = false
            var customized = false
        }

        private class PageModel(val id: Int, val zoom: Int, val pitch: Int, val yaw: Int)

        private class BookModels {
            val slots = mutableMapOf<Int, MutableMap<Int, PageModel>>()
        }

        /**
         * Represents the native title, page numbers, text and navigation components of a book interface.
         */
        private class Layout(
            val title: Int,
            val leftPageNumber: Int,
            val rightPageNumber: Int,
            val bodyLines: List<Int>,
            val previous: Int,
            val next: Int,
            val close: Int,
            val modelEnableIds: List<Int>,
            val links: Set<Int> = emptySet(),
            private val modelDrawOverrides: Map<Int, Int> = emptyMap(),
        ) {
            val rightLines = bodyLines.drop(bodyLines.size / 2)

            fun modelDrawId(slot: Int): Int = modelDrawOverrides[slot] ?: modelEnableIds[slot] + 1
        }

        private val layouts = mapOf(
            FANCY_BOOK_26 to Layout(
                title = 101,
                leftPageNumber = 65,
                rightPageNumber = 66,
                bodyLines = listOf(97) + (68..96),
                previous = 61,
                next = 63,
                close = 67,
                modelEnableIds = (1..59 step 2).toList(),
            ),
            FANCY_BOOK_2_27 to Layout(
                title = 163,
                leftPageNumber = 5,
                rightPageNumber = 6,
                bodyLines = (38..67).toList(),
                previous = 1,
                next = 3,
                close = 7,
                modelEnableIds = (9..37 step 2).toList() + (69..97 step 2),
                links = setOf(159) + (100..158 step 2),
                modelDrawOverrides = mapOf(14 to 68),
            ),
            FANCY_BOOK_3_49 to Layout(
                title = 6,
                leftPageNumber = 77,
                rightPageNumber = 78,
                bodyLines = (55..76).toList(),
                previous = 51,
                next = 53,
                close = 5,
                modelEnableIds = (7..49 step 2).toList(),
            ),
        )

        /**
         * Returns the native text component for a zero-based line on a spread.
         */
        fun textLineId(type: Type, slot: Int): Int = layouts.getValue(type.interfaceId).bodyLines[slot]

        /**
         * Returns whether the component is a supported native book interface.
         */
        fun supports(interfaceId: Int): Boolean = interfaceId in layouts

        /**
         * Maps JSON text lines to the native components of each spread in reading order.
         * Empty strings retain blank line positions. The rules book uses its interactive
         * index components on the first spread instead of the standard body components.
         *
         * @param book The configuration filename key whose special layout is applied, if needed.
         * @param type The native layout selected in the book JSON file.
         * @param pages The ordered spreads of text loaded from the book JSON file.
         * @throws IllegalArgumentException If a spread exceeds its component capacity.
         */
        fun decodePages(book: String, type: Type, pages: List<List<String>>): Array<PageSet> {
            val layout = layouts.getValue(type.interfaceId)
            val leftSize = layout.bodyLines.size / 2
            return pages.mapIndexed { index, lines ->
                val children = if (index == 0 && book == "general_rule_book") {
                    GeneralRuleBook.indexComponents()
                } else {
                    layout.bodyLines
                }
                require(lines.size <= children.size) { "Too many lines in book $book, spread $index" }
                val mapped = lines.mapIndexed { line, text -> BookLine(text, children[line]) }
                val left = Page(*mapped.take(leftSize).toTypedArray())
                if (mapped.size > leftSize) {
                    PageSet(left, Page(*mapped.drop(leftSize).toTypedArray()))
                } else {
                    PageSet(left)
                }
            }.toTypedArray()
        }

        /**
         * Opens a configured book and renders its text on every page change.
         */
        fun openBook(
            player: Player,
            book: String,
            spreadIndex: Int? = null,
            onPage: ((Player, Int) -> Unit)? = null,
        ): Boolean {
            val data = BookConfigParser.get(book)
            val contents = if (spreadIndex == null) data.contents else arrayOf(data.contents[spreadIndex])
            return openConfiguredBook(player, book, data, contents, onPage)
        }

        /**
         * Opens a staged book using the page set selected by its custom listener.
         */
        fun openBook(player: Player, book: String, stage: String): Boolean {
            val data = BookConfigParser.get(book)
            return openConfiguredBook(player, book, data, data.stages.getValue(stage))
        }

        private fun openConfiguredBook(
            player: Player,
            book: String,
            data: BookConfigParser.Content,
            contents: Array<PageSet>,
            onPage: ((Player, Int) -> Unit)? = null,
        ): Boolean = openBook(player, data.type.interfaceId) { reader, page, button ->
            if (book == "general_rule_book") {
                setAttribute(reader, CURRENT_PAGE_ATTRIBUTE, GeneralRuleBook.indexPage(page, button))
            }
            pageSetup(reader, data.type.interfaceId, data.title, contents)
            val currentPage = getAttribute(reader, CURRENT_PAGE_ATTRIBUTE, 0)
            if (book == "general_rule_book" && currentPage != 0) {
                reader.packetDispatch.sendInterfaceConfig(data.type.interfaceId, 159, false)
                reader.packetDispatch.sendString("Index", data.type.interfaceId, 159)
            }
            onPage?.invoke(reader, currentPage)
            true
        }

        /**
         * Opens a book and registers the callback for its pages.
         */
        fun openBook(
            player: Player,
            bookComponent: Int,
            displayCallback: (player: Player, pageNum: Int, buttonId: Int) -> Boolean,
        ): Boolean {
            if (!supports(bookComponent)) return false
            if (player.interfaceManager.open(Component(bookComponent))?.id != bookComponent) return false
            setAttribute(player, CURRENT_PAGE_ATTRIBUTE, 0)
            setAttribute(player, CALLBACK_ATTRIBUTE, displayCallback)
            setAttribute(player, PAGE_COUNT_ATTRIBUTE, 1)
            setAttribute(player, NAVIGATION_ATTRIBUTE, Navigation())
            setAttribute(player, MODELS_ATTRIBUTE, BookModels())
            animate(player, Animations.HUMAN_READBOOK_1350)
            displayCallback(player, 0, 0)
            return true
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
            val navigation = getAttribute<Navigation?>(player, NAVIGATION_ATTRIBUTE, null) ?: Navigation().also {
                setAttribute(player, NAVIGATION_ATTRIBUTE, it)
            }
            if (!navigation.customized) {
                navigation.hasPagination = hasPagination
                navigation.showPageNumbers = showPageNumbers
            }

            val spread = contents[currentPage]
            val text = HashMap<Int, String>(layout.bodyLines.size + 3 + layout.links.size)
            for (page in spread.pages) {
                for (line in page.lines) text[line.child] = line.message
            }

            val dispatch = player.packetDispatch
            dispatch.sendString(title, bookComponent, layout.title)
            for (line in layout.bodyLines) dispatch.sendString(text[line] ?: "", bookComponent, line)
            navigation.hasRightPage = spread.pages.size > 1 || layout.rightLines.any { !text[it].isNullOrEmpty() }
            updateNavigation(player, bookComponent, layout, navigation)
            for (link in layout.links) {
                val label = text[link]
                dispatch.sendInterfaceConfig(bookComponent, link, label == null)
                if (label != null) dispatch.sendString(label, bookComponent, link)
            }
        }

        /**
         * Changes navigation and page number visibility for the currently open book.
         * Settings persist across page changes and reset when another book is opened.
         * Call after a successful [openBook], for example `settings(player, showPageNumbers = false)`.
         *
         * @param player The reader.
         * @param hasPagination Whether previous and next page buttons are enabled.
         * @param showPageNumbers Whether page numbers are visible.
         */
        fun settings(player: Player, hasPagination: Boolean = true, showPageNumbers: Boolean = hasPagination) {
            val interfaceId = player.interfaceManager.opened?.id ?: return
            val layout = layouts[interfaceId] ?: return
            val navigation = getAttribute<Navigation?>(player, NAVIGATION_ATTRIBUTE, null) ?: return
            navigation.hasPagination = hasPagination
            navigation.showPageNumbers = showPageNumbers
            navigation.customized = true
            updateNavigation(player, interfaceId, layout, navigation)
        }

        private fun updateNavigation(player: Player, interfaceId: Int, layout: Layout, navigation: Navigation) {
            val currentPage = getAttribute(player, CURRENT_PAGE_ATTRIBUTE, 0)
            val pageCount = getAttribute(player, PAGE_COUNT_ATTRIBUTE, 1)
            setPageNumbers(player, interfaceId, currentPage, navigation.hasRightPage, navigation.showPageNumbers)
            val dispatch = player.packetDispatch
            dispatch.sendInterfaceConfig(interfaceId, layout.previous, !navigation.hasPagination || currentPage == 0)
            dispatch.sendInterfaceConfig(interfaceId, layout.next, !navigation.hasPagination || isLastPage(currentPage, pageCount))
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
        fun clearBookLines(player: Player, componentId: Int) {
            val layout = layouts[componentId] ?: return
            val dispatch = player.packetDispatch
            dispatch.sendString("", componentId, layout.title)
            dispatch.sendString("", componentId, layout.leftPageNumber)
            dispatch.sendString("", componentId, layout.rightPageNumber)
            layout.bodyLines.forEach { dispatch.sendString("", componentId, it) }
        }

        /**
         * Hides the book's navigation widgets.
         */
        fun clearButtons(player: Player, componentId: Int) {
            val layout = layouts[componentId] ?: return
            val dispatch = player.packetDispatch
            dispatch.sendInterfaceConfig(componentId, layout.previous, true)
            dispatch.sendInterfaceConfig(componentId, layout.next, true)
            layout.links.forEach { dispatch.sendInterfaceConfig(componentId, it, true) }
        }

        /**
         * Sets the book title.
         */
        fun setTitle(player: Player, componentId: Int, title: String) {
            val layout = layouts[componentId] ?: return
            player.packetDispatch.sendString(title, componentId, layout.title)
        }

        /**
         * Registers a model for a spread of the currently open book.
         * Call once after opening the book; models are restored automatically on page changes.
         * A slot can contain different models on different spreads.
         *
         * @param player The reader.
         * @param modelId The model to display.
         * @param stage The zero-based spread index.
         * @param zoom The model zoom.
         * @param pitch The vertical model rotation.
         * @param yaw The horizontal model rotation.
         * @param slot The zero-based image position, from the left page to the right page.
         */
        fun setModelOnPage(
            player: Player,
            modelId: Int,
            stage: Int,
            zoom: Int,
            pitch: Int = 0,
            yaw: Int = 0,
            slot: Int = 0,
        ) {
            val componentId = player.interfaceManager.opened?.id ?: return
            val layout = layouts[componentId] ?: return
            if (slot !in layout.modelEnableIds.indices) return
            val models = getAttribute<BookModels?>(player, MODELS_ATTRIBUTE, null) ?: return
            val pages = models.slots.getOrPut(slot) { mutableMapOf() }
            pages[stage] = PageModel(modelId, zoom, pitch, yaw)
            val currentPage = getAttribute(player, CURRENT_PAGE_ATTRIBUTE, 0)
            drawModel(player, componentId, layout, slot, pages[currentPage])
        }

        private fun drawModel(player: Player, componentId: Int, layout: Layout, slot: Int, model: PageModel?) {
            val dispatch = player.packetDispatch
            dispatch.sendInterfaceConfig(componentId, layout.modelEnableIds[slot], model == null)
            if (model != null) {
                val drawLineId = layout.modelDrawId(slot)
                dispatch.sendModelOnInterface(model.id, componentId, drawLineId, 0)
                dispatch.sendAngleOnInterface(componentId, drawLineId, model.zoom, model.pitch, model.yaw)
            }
        }

        private fun refreshModels(player: Player, interfaceId: Int, layout: Layout, models: BookModels) {
            if (!player.interfaceManager.hasMainComponent(interfaceId)) return
            if (getAttribute<BookModels?>(player, MODELS_ATTRIBUTE, null) !== models) return
            val page = getAttribute(player, CURRENT_PAGE_ATTRIBUTE, 0)
            for ((slot, pages) in models.slots) {
                drawModel(player, interfaceId, layout, slot, pages[page])
            }
        }

        /**
         * Displays an NPC with animation on a page of the book.
         */
        fun setNpcOnPage(player: Player, pageSet: Int, npcId: Int, animationId: Int, zoom: Int = 700, slot: Int = 0) {
            val componentId = player.interfaceManager.opened?.id ?: return
            val layout = layouts[componentId] ?: return
            if (slot !in layout.modelEnableIds.indices) return
            val enableLineId = layout.modelEnableIds[slot]
            val drawLineId = layout.modelDrawId(slot)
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
            val navigation = getAttribute<Navigation?>(player, NAVIGATION_ATTRIBUTE, null) ?: return false
            val models = getAttribute<BookModels?>(player, MODELS_ATTRIBUTE, null) ?: BookModels()
            val increment = when (buttonId) {
                layout.previous -> -1
                layout.next -> 1
                in layout.links -> 0
                else -> return false
            }
            val nextPage = currentPage + increment
            if (increment != 0 && (!navigation.hasPagination || nextPage !in 0 until pageCount)) return false

            // Reattach the book before rendering the next page of a paused interface.
            if (player.interfaceManager.open(Component(interfaceId))?.id != interfaceId) return false
            setAttribute(player, CALLBACK_ATTRIBUTE, callback)
            setAttribute(player, CURRENT_PAGE_ATTRIBUTE, nextPage)
            setAttribute(player, PAGE_COUNT_ATTRIBUTE, pageCount)
            setAttribute(player, NAVIGATION_ATTRIBUTE, navigation)
            setAttribute(player, MODELS_ATTRIBUTE, models)

            playAudio(player, Sounds.TURN_BOOK_PAGE_2417)
            if (increment != 0) animate(player, if (increment > 0) 3140 else 3141)
            callback(player, nextPage, buttonId)
            refreshModels(player, interfaceId, layout, models)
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
                removeAttribute(player, NAVIGATION_ATTRIBUTE)
                removeAttribute(player, MODELS_ATTRIBUTE)
                return@onClose true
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
