package core.game.system.config

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonArray
import content.global.plugins.iface.BookInterface
import content.global.plugins.iface.PageSet
import core.ServerConstants
import core.api.log
import core.game.world.GameWorld
import core.tools.Log
import java.io.File
import java.util.Locale

/**
 * Loads book titles and page text before interaction listeners are registered.
 */
class BookConfigParser {
    /**
     * Holds the item ID, title, native layout and decoded page components of a book.
     *
     * @property itemId The configured numeric item ID, or null for a non-item book.
     * @property title The displayed book title.
     * @property type The native book layout.
     * @property contents The decoded page spreads (the default stage for staged books).
     * @property stages The optional named page sets selected by custom listeners.
     */
    data class Content(
        val itemId: Int?,
        val title: String,
        val type: BookInterface.Type,
        val contents: Array<PageSet>,
        val stages: Map<String, Array<PageSet>> = emptyMap(),
    )

    companion object {
        @Volatile
        private var definitions: Map<String, Content> = emptyMap()

        /**
         * Returns the loaded title and spreads for the specified book.
         *
         * @throws NoSuchElementException If the book has not been loaded.
         */
        fun get(book: String): Content = definitions.getValue(book)

        /**
         * Returns the loaded books keyed by configuration filename without its extension.
         */
        fun all(): Map<String, Content> = definitions
    }

    /**
     * Loads individual JSON files from the books configuration directory, resolves item IDs
     * and native layouts, validates the definitions and decodes each spread.
     * The definitions are published only after the entire configuration has been validated.
     */
    fun load() {
        val loaded = LinkedHashMap<String, Content>()
        val serverName = GameWorld.settings?.name.toString()
        fun text(value: String): String = value.replace("{{server_name}}", serverName)

        val directory = File(ServerConstants.CONFIG_PATH, "books")
        val files = requireNotNull(directory.listFiles()) { "Cannot read book configuration directory: $directory" }
            .filter { it.isFile && it.extension == "json" }
            .sortedBy { it.name }
        val gson = Gson()
        for (file in files) {
            file.reader(Charsets.UTF_8).use { reader ->
                val entry = requireNotNull(gson.fromJson(reader, JsonObject::class.java)) { "Empty book file: $file" }
                val book = file.nameWithoutExtension
                val itemId = entry.get("id")?.takeUnless { it.isJsonNull }?.let { id ->
                    require(id.isJsonPrimitive && id.asJsonPrimitive.isNumber) { "Invalid item ID in $book" }
                    id.asString.toInt().also { require(it >= 0) { "Invalid item ID in $book" } }
                }
                val type = BookInterface.Type.valueOf(entry.get("type").asString.uppercase(Locale.ROOT))
                val title = text(entry.get("title").asString)
                val pages = requireNotNull(entry.get("pages")) { "Missing pages in $book" }
                require(pages.isJsonArray || pages.isJsonObject) { "Invalid pages in $book" }
                val stages = if (pages.isJsonObject) {
                    pages.asJsonObject.entrySet().associate { (stage, spreads) ->
                        require(stage.isNotBlank()) { "Empty stage name in $book" }
                        stage to decodePages(book, type, spreads.asJsonArray, ::text)
                    }.also { require("default" in it) { "Staged book $book requires a default stage" } }
                } else {
                    emptyMap()
                }
                val contents = if (pages.isJsonArray) {
                    decodePages(book, type, pages.asJsonArray, ::text)
                } else {
                    stages.getValue("default")
                }
                val content = Content(itemId, title, type, contents, stages)
                require(loaded.put(book, content) == null) { "Duplicate book $book" }
            }
        }
        require(loaded.isNotEmpty()) { "No book definitions in $directory" }
        definitions = loaded
        log(this::class.java, Log.INFO, "Parsed ${loaded.size} books.")
    }

    /**
     * Decodes the ordered spreads of a book or one of its training stages.
     *
     * @param book The configuration filename without its extension.
     * @param type The native book layout.
     * @param spreads The JSON array of text spreads.
     * @param text Resolves runtime text substitutions.
     * @return The decoded page sets.
     */
    private fun decodePages(book: String, type: BookInterface.Type, spreads: JsonArray, text: (String) -> String): Array<PageSet> {
        val pages = spreads.map { spread ->
            spread.asJsonArray.map { line ->
                require(line.isJsonPrimitive && line.asJsonPrimitive.isString) { "Invalid line in book $book" }
                text(line.asString)
            }
        }
        require(pages.isNotEmpty()) { "Empty book $book" }
        return BookInterface.decodePages(book, type, pages)
    }
}
