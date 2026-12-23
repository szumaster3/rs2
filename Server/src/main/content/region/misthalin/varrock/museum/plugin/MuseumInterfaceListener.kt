package content.region.misthalin.varrock.museum.plugin

import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Components
import shared.consts.Vars

class MuseumInterfaceListener : InterfaceListener {

    override fun defineInterfaceListeners() {

        // Each 578 floor has its own IF3, with both a staircase and a level-navigation button.
        mapStairs(MuseumMapFloor.NATURAL_HISTORY, MuseumMapFloor.DIG_SITE, 38, 39)
        mapStairs(MuseumMapFloor.DIG_SITE, MuseumMapFloor.NATURAL_HISTORY, 35, 39)
        mapStairs(MuseumMapFloor.DIG_SITE, MuseumMapFloor.TIMELINE_FIRST, 36, 38)
        mapStairs(MuseumMapFloor.TIMELINE_FIRST, MuseumMapFloor.DIG_SITE, 40, 43)
        mapStairs(MuseumMapFloor.TIMELINE_FIRST, MuseumMapFloor.TIMELINE_SECOND, 41, 42)
        mapStairs(MuseumMapFloor.TIMELINE_SECOND, MuseumMapFloor.TIMELINE_FIRST, 28, 29)
        /*
         * Handles the response to the Natural History exam questions.
         */

        onNative(NATURAL_HISTORY_EXAM_533) { player, _, operation, buttonID, slot, _ ->
            if (operation == InterfaceOperation.OP1 && slot == -1 && buttonID in 29..31) {
                closeInterface(player)
                sendMessage(player, "The Natural History quiz is not available yet.")
                return@onNative true
            }
            return@onNative false
        }

        /*
         * Handles actions related to the lectern interface in the museum.
         */

        onOpen(Components.ZEMO_VARROK_CENSUS_794) { player, component ->
            component.afterOpen = { resetVarbit(player) }
            return@onOpen true
        }

        onNative(Components.ZEMO_VARROK_CENSUS_794) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val currentPage = getVarbit(player, Vars.VARBIT_VARROCK_MUSEUM_CENSUS_5390)
            val nextPage = when (buttonID) {
                2 -> currentPage + 1
                3 -> currentPage - 1
                else -> return@onNative false
            }
            if (nextPage in 0..3) {
                setVarbit(player, Vars.VARBIT_VARROCK_MUSEUM_CENSUS_5390, nextPage)
            }
            return@onNative true
        }

        onClose(Components.ZEMO_VARROK_CENSUS_794) { player, _ ->
            resetVarbit(player)
            return@onClose true
        }
    }

    private fun resetVarbit(player: Player) {
        setVarbit(player, Vars.VARBIT_VARROCK_MUSEUM_CENSUS_5390, 0)
    }

    private fun mapStairs(from: MuseumMapFloor, to: MuseumMapFloor, vararg buttons: Int) {
        buttons.forEach { button ->
            onNative(from.interfaceId, button) { player, _, operation, _, slot, _ ->
                if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
                openInterface(player, to.interfaceId)
                true
            }
        }
    }

    companion object {
        const val NATURAL_HISTORY_EXAM_533 = 533
    }
}

internal enum class MuseumMapFloor(val interfaceId: Int) {
    NATURAL_HISTORY(81),
    DIG_SITE(83),
    TIMELINE_FIRST(80),
    TIMELINE_SECOND(82),
}
