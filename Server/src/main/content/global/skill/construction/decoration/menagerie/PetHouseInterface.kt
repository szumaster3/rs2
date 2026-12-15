package content.global.skill.construction.decoration.menagerie

import content.global.skill.construction.BuildHotspot
import content.global.skill.construction.Menagerie
import core.api.*
import core.game.component.Component
import core.game.container.access.InterfaceContainer
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import shared.consts.Components

/**
 * Handles storing and retrieving pets through the pet house interface.
 */
class PetHouseInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(INTERFACE, PETS) { player, component, operation, _, slot, itemId ->
            val view = view(player) ?: return@onNative false
            if (view.component !== component || !view.isValid(player)) {
                closeInterface(player)
                return@onNative true
            }
            val item = view.items.getOrNull(slot)?.takeIf { it.id == itemId } ?: return@onNative false
            // Never withdraw from a stale slot if another interaction changed the stored list.
            if (view.items.map { it.idHash } != MenageriePets.storedItems(player).map { it.idHash }) {
                view.render(player)
                return@onNative true
            }
            when (operation) {
                InterfaceOperation.OP1 -> {
                    MenageriePets.withdraw(player, view.scenery, slot, item.idHash)
                    view.render(player)
                }
                InterfaceOperation.OP10 -> sendMessage(player, item.definition.examine)
                else -> return@onNative false
            }
            true
        }
        onNative(SIDE_INTERFACE, INVENTORY) { player, component, operation, _, slot, itemId ->
            val view = view(player) ?: return@onNative false
            if (view.side !== component || !view.isValid(player)) {
                if (player.interfaceManager.opened === view.component) closeInterface(player)
                return@onNative true
            }
            val item = player.inventory.get(slot)?.takeIf { it.id == itemId } ?: return@onNative false
            when (operation) {
                InterfaceOperation.OP1 -> {
                    MenageriePets.deposit(player, item, view.scenery)
                    view.render(player)
                }
                InterfaceOperation.OP10 -> sendMessage(player, item.definition.examine)
                else -> return@onNative false
            }
            true
        }
        onNative(INTERFACE, CLOSE) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            closeInterface(player)
            true
        }
        onClose(INTERFACE) { player, component ->
            val view = view(player)
            if (view != null && view.component === component) {
                removeAttribute(player, STATE)
                if (view.side != null && player.interfaceManager.singleTab === view.side) {
                    closeSingleTab(player)
                }
            }
            true
        }
    }

    private class View(val scenery: Scenery, val component: Component) {
        var side: Component? = null
        var items: List<Item> = emptyList()
            private set
        private var containerKey: Int? = null

        fun isValid(player: Player): Boolean =
            player.interfaceManager.opened === component &&
                player.interfaceManager.singleTab === side &&
                player.location.withinDistance(scenery.location, 3) &&
                Menagerie.builtHotspot(player, scenery)?.hotspot == BuildHotspot.PET_HOUSE

        fun render(player: Player) {
            items = MenageriePets.storedItems(player)
            val capacity = MenageriePets.capacity(player, scenery)
            // Keep any previously stored pets accessible if the saved furniture is inconsistent.
            val size = when (maxOf(capacity, items.size)) {
                in 0..5 -> 5
                in 6..10 -> 10
                in 11..15 -> 15
                else -> 30
            }
            val slots = List(size) { items.getOrNull(it) }
            val columns = if (size == 30) 6 else 5
            val rows = size / columns
            val key = containerKey
            containerKey = if (key == null) {
                InterfaceContainer.generateItems(player, slots, listOf("Take"), INTERFACE, PETS, columns, rows)
            } else {
                InterfaceContainer.generateItems(player, slots, listOf("Take"), INTERFACE, PETS, columns, rows, key)
            }
        }
    }

    companion object {
        private const val INTERFACE = Components.POH_PET_HOUSE_MAIN_879
        private const val CLOSE = 11
        private const val PETS = 13
        private const val SIDE_INTERFACE = Components.POH_PET_HOUSE_SIDE_878
        private const val INVENTORY = 0
        private const val INVENTORY_CONTAINER = 93
        private const val INVENTORY_SCRIPT = 150
        private const val STATE = "con:menagerie:interface"

        private fun view(player: Player): View? = getAttribute<View?>(player, STATE, null)

        fun open(player: Player, scenery: Scenery) {
            if (!player.location.withinDistance(scenery.location, 3) ||
                Menagerie.builtHotspot(player, scenery)?.hotspot != BuildHotspot.PET_HOUSE) return
            val component = player.interfaceManager.openComponent(INTERFACE) ?: return
            if (component.id != INTERFACE) return
            val session = View(scenery, component)
            setAttribute(player, STATE, session)
            session.side = player.interfaceManager.openSingleTab(Component(SIDE_INTERFACE))
            // The side interface subscribes to the player's real inventory container.
            runcs2(player, INVENTORY_SCRIPT, (SIDE_INTERFACE shl 16) or INVENTORY,
                INVENTORY_CONTAINER, 4, 7, 0, -1, "Store", "", "", "", "", "", "", "", "")
            val settings = IfaceSettingsBuilder().enableOptions(InterfaceOperation.OP1, InterfaceOperation.OP10).build()
            player.packetDispatch.sendIfaceSettings(settings, INVENTORY, SIDE_INTERFACE, 0, player.inventory.capacity() - 1)
            session.render(player)
        }
    }
}
