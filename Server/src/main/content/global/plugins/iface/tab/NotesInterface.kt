package content.global.plugins.iface.tab

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation.*
import core.game.node.entity.player.Player
import core.game.system.communication.ProfanityFilter
import shared.consts.Vars

/**
 * Represents the Notes interface Tab
 * Sources: https://runescape.wiki/w/Notes?oldid=2048724
 */
class NotesInterface : InterfaceListener, PersistPlayer {
    override fun defineInterfaceListeners() {
        onNative(ID) { player, _, operation, button, slot, _ ->
            if (player.details.isMuted) {
                sync(player)
                return@onNative true
            }
            val notes = notes(player)
            val selected = getVarp(player, SELECTED)
            if (button == LIST && slot in notes.indices) {
                when (operation) {
                    OP1 -> setVarp(player, SELECTED, if (selected == slot) -1 else slot)
                    OP2 -> prompt(player, notes, slot)
                    OP3 -> {
                        setVarp(player, SELECTED, slot)
                        setComponentVisibility(player, ID, COLOUR_PANEL, false)
                    }
                    OP4 -> delete(player, notes, slot)
                    else -> return@onNative false
                }
                return@onNative true
            }
            if (slot != -1) return@onNative false
            when (button) {
                3 -> if (operation == OP1) prompt(player, notes, null) else return@onNative false
                8, 11 -> when (operation) {
                    OP1 -> if (selected in notes.indices) delete(player, notes, selected)
                    OP2 -> if (notes.isNotEmpty()) replace(player, emptyList(), -1)
                    else -> return@onNative false
                }
                in COLOURS.keys -> {
                    if (operation != OP1 || selected !in notes.indices) return@onNative false
                    val updated = notes.toMutableList()
                    updated[selected] = notes[selected].copy(colour = COLOURS.getValue(button))
                    replace(player, updated, selected)
                }
                else -> return@onNative false
            }
            true
        }
    }

    private fun prompt(player: Player, before: List<Note>, index: Int?) {
        if (index == null && before.size >= CAPACITY) {
            sendMessage(player, "You cannot add any more notes.")
            return
        }
        sendEditableInputDialogue(player, "Add note:", index?.let { before[it].text }.orEmpty()) { input ->
            val text = (input as? String)?.takeIf { it.isNotBlank() && it.length <= MAX_LENGTH }
                ?: return@sendEditableInputDialogue
            if (player.details.isMuted) {
                sync(player)
                return@sendEditableInputDialogue
            }
            if (player.interfaceManager.getComponent(ID) == null || notes(player) != before) return@sendEditableInputDialogue
            if (player.session?.chatPasswordGuard?.matches(text) == true) {
                sendMessage(player, "Please do not enter your password here!")
                return@sendEditableInputDialogue
            }
            // notes_build applies script2446 to the displayed text, not the stored note.
            val value = ProfanityFilter.filter(text)
            if (index == null) {
                replace(player, before + Note(value, 0), before.size)
            } else {
                val updated = before.toMutableList()
                updated[index] = before[index].copy(text = value)
                replace(player, updated, index)
            }
        }
    }

    override fun parsePlayer(player: Player, data: JsonObject) {
        val saved = data.getAsJsonArray(ATTRIBUTE) ?: return
        val notes = saved.mapNotNull { entry ->
            if (!entry.isJsonObject) return@mapNotNull null
            val record = entry.asJsonObject
            val text = record.get("text")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString
                ?: return@mapNotNull null
            if (text.isBlank()) return@mapNotNull null
            val colour = runCatching { record.get("colour")?.asInt }.getOrNull()?.coerceIn(0, 3) ?: 0
            Note(ProfanityFilter.filter(text.take(MAX_LENGTH)), colour)
        }.take(CAPACITY)
        player.setAttribute(ATTRIBUTE, notes)
    }

    override fun savePlayer(player: Player, save: JsonObject) {
        val notes = notes(player)
        if (notes.isEmpty()) return
        val saved = JsonArray()
        for (note in notes) {
            saved.add(JsonObject().apply {
                addProperty("text", note.text)
                addProperty("colour", note.colour)
            })
        }
        save.add(ATTRIBUTE, saved)
    }

    private data class Note(val text: String, val colour: Int)

    companion object {
        const val ID = 34
        private const val LIST = 9
        private const val DELETE_TARGET = 11
        private const val EMPTY_LIST_TARGET = 12
        private const val COLOUR_PANEL = 16
        private const val CAPACITY = 30
        private const val MAX_LENGTH = 50
        private const val ATTRIBUTE = "player-notes"
        private const val SELECTED = 1439
        private val COLOURS = mapOf(35 to 0, 37 to 1, 39 to 2, 41 to 3)
        // notes_build installs drag hooks on children whose parent is the notes list.
        private val ROW_OPTIONS = IfaceSettingsBuilder().enableOptions(0..3).setInterfaceEventsDepth(1).build()

        private fun notes(player: Player): List<Note> = getAttribute(player, ATTRIBUTE, emptyList<Note>())

        fun acceptsDrop(source: Int, target: Int): Boolean =
            source == ((ID shl 16) or LIST) && target ushr 16 == ID &&
                (target and 65535) in DELETE_TARGET..EMPTY_LIST_TARGET

        fun handleDrop(player: Player, index: Int, target: Int) {
            if (player.details.isMuted) {
                sync(player)
                return
            }
            val notes = notes(player)
            if ((target and 65535) == DELETE_TARGET && index in notes.indices) {
                delete(player, notes, index)
                return
            }
            // notes_drag_end shows a temporary overlay for any drop target.
            player.packetDispatch.sendRunScript(2443, "") // notes_update
        }

        private fun delete(player: Player, notes: List<Note>, index: Int) {
            if (index !in notes.indices) return
            val updated = notes.toMutableList()
            updated.removeAt(index)
            replace(player, updated, -1)
        }

        private fun replace(player: Player, notes: List<Note>, selected: Int) {
            player.setAttribute(ATTRIBUTE, notes)
            sync(player, selected)
        }

        fun sync(player: Player, selected: Int = -1) {
            val restricted = player.details.isMuted
            val notes = if (restricted) emptyList() else notes(player)
            // notes_init/notes_update and notes_get_note/notes_get_colour use these indexed values.
            setVarp(player, Vars.VARP_NOTES_INITIALIZED_1437, 1)
            setVarp(player, SELECTED, if (restricted) -1 else selected)
            for (index in 0 until CAPACITY) {
                val note = notes.getOrNull(index)
                player.packetDispatch.sendVarcString(149 + index, note?.text.orEmpty())
                val colour = note?.colour ?: 0
                if (getVarbit(player, 6316 + index) != colour) setVarbit(player, 6316 + index, colour)
            }
            setComponentVisibility(player, ID, 3, restricted || notes.size >= CAPACITY)
            setComponentVisibility(player, ID, COLOUR_PANEL, true)
            sendIfaceSettings(player, if (restricted) 0 else ROW_OPTIONS, LIST, ID, 0, CAPACITY - 1)
            player.packetDispatch.sendRunScript(2443, "") // notes_update
            if (restricted) {
                // https://web.archive.org/web/20090710040247/http://www.runescape.com/kbase/viewarticle.ws?article_id=945
                sendString(player, "The notes system is not available for users restricted to quick-chat.", ID, 13)
                setComponentVisibility(player, ID, 13, false)
            }
        }
    }
}
