package content.global.skill.construction

import content.data.GameAttributes
import core.api.*
import core.cache.def.impl.ItemDefinition
import core.game.component.Component
import core.game.container.access.InterfaceContainer.generateItems
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext
import shared.consts.Components

/**
 * @author Bishop (original ConstructionInterface)
 */
class BuildInterface : InterfaceListener {

    override fun defineInterfaceListeners() {

        onNative(Components.POH_BUILD_FURNITURE_396, FURNITURE_GRID) { player, _, operation, _, slot, itemId ->
            if (operation != InterfaceOperation.OP1) return@onNative false
            handleBuildFurniture(player, slot, itemId)
            true
        }
        onClose(Components.POH_BUILD_FURNITURE_396) { player, _ ->
            removeAttribute(player, FURNITURE_CHOICES)
            true
        }

        onNative(Components.POH_ROOM_CREATION_MENU_402) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val index = button - 87
            if (index !in ROOMS.indices) return@onNative false
            val house = player.houseManager
            val door = player.getAttribute<Scenery>("con:hsobject") ?: return@onNative true
            if (!house.isBuildingMode || !house.isInHouse(player) || !door.isActive || !BuildingUtils.isDoorHotspot(door)) {
                return@onNative true
            }
            openDialogue(player, "con:room", ROOMS[index])
            true
        }
    }

    private fun handleBuildFurniture(player: Player, slot: Int, itemId: Int) {
        val choices = getAttribute<List<Decoration?>>(player, FURNITURE_CHOICES, emptyList())
        val decoration = choices.getOrNull(slot) ?: return
        if (decoration.interfaceItem != itemId) return
        val hotspot = player.getAttribute<Hotspot>(GameAttributes.CON_HOTSPOT) ?: return
        closeInterface(player)

        val debug = player.isStaff
        if (hotspot.hotspot == BuildHotspot.FLATPACK) {
            if (!debug && decoration.level > getAttribute(player, GameAttributes.CON_FLATPACK_TIER, 0)) {
                sendMessage(player, "You need a better workbench to make that flatpack.")
                return
            }
            if (debug || checkRequirements(player, decoration)) {
                BuildingUtils.createFlatpack(player, decoration, debug)
            }
            return
        }

        val scenery = player.getAttribute<Scenery>("con:hsobject") ?: return
        if (!scenery.isActive || !player.houseManager.isBuildingMode || !player.houseManager.isInHouse(player)) return
        if (player.houseManager.getHotspot(scenery) !== hotspot && Menagerie.builtHotspot(player, scenery) !== hotspot) return
        if (!debug && !checkRequirements(player, decoration)) return
        BuildingUtils.buildDecoration(player, hotspot, decoration, scenery)
    }

    private fun checkRequirements(player: Player, deco: Decoration): Boolean {
        if (getStatLevel(player, Skills.CONSTRUCTION) < deco.level) {
            sendMessage(player, "You need a Construction level of ${deco.level} to build that.")
            return false
        }

        if (!player.inventory.containsItems(*deco.items)) {
            sendMessage(player, "You don't have the right materials.")
            return false
        }

        for (tool in deco.tools) {
            if (tool == BuildingUtils.WATERING_CAN) {
                if (!hasWateringCan(player)) {
                    sendMessage(player, "You need a watering can to plant this.")
                    return false
                }
                continue
            }

            if (!inInventory(player, tool, 1)) {
                val name = ItemDefinition.forId(tool).name
                sendMessage(player, "You need a $name to build this.")
                return false
            }
        }

        return true
    }

    private fun hasWateringCan(player: Player): Boolean = (0..7).any {
        inInventory(player, BuildingUtils.WATERING_CAN - it, 1)
    }

    companion object {
        private const val FURNITURE_GRID = 11
        private const val FURNITURE_CHOICES = "con:furniture-choices"
        private val FURNITURE_SLOTS = intArrayOf(0, 2, 4, 6, 1, 3, 5)

        @JvmStatic
        fun openFurniture(player: Player, catalogue: BuildHotspot, levelLimit: Int) {
            val id = Components.POH_BUILD_FURNITURE_396
            val rows = FURNITURE_SLOTS.indices.map { row ->
                catalogue.decorations.getOrNull(row)?.takeUnless { it.isInvisibleNode }
            }
            val choices = MutableList<Decoration?>(FURNITURE_SLOTS.size) { null }
            val level = minOf(getStatLevel(player, Skills.CONSTRUCTION), levelLimit)
            val scenery = player.getAttribute<Scenery>("con:hsobject")
            val room = if (catalogue != BuildHotspot.FLATPACK && scenery != null) player.houseManager.getRoom(scenery.location) else null
            val hotspot = player.getAttribute<Hotspot>(GameAttributes.CON_HOTSPOT)
            for ((row, decoration) in rows.withIndex()) {
                // script2676 reads the row's varp on load and hides the red cross when it is set.
                val valid = decoration == null || room == null || hotspot == null || Menagerie.buildError(room, hotspot, decoration) == null
                val available = valid && (decoration == null || player.isStaff ||
                    (level >= decoration.level && player.inventory.containsItems(*decoration.items)))
                setVarp(player, 1485 + row, if (available) 1 else 0)
                choices[FURNITURE_SLOTS[row]] = decoration
            }
            if (player.interfaceManager.open(Component(id)) == null) return
            setAttribute(player, FURNITURE_CHOICES, choices)
            if (catalogue != BuildHotspot.FLATPACK) prefetchFurniture(player, catalogue, rows.filterNotNull())
            for ((row, decoration) in rows.withIndex()) {
                val nameChild = 14 + row * 5
                sendString(player, decoration?.let { getItemName(it.interfaceItem) }.orEmpty(), id, nameChild)
                val materials = decoration?.items?.map { "${it.name}: ${it.amount}" }.orEmpty()
                val lines = if (decoration != null && decoration.nailAmount > 0) {
                    materials + "Nails: ${decoration.nailAmount}"
                } else if (decoration == Decoration.SMALL_OBELISK && materials.size == 6) {
                    materials.take(2) + listOf("10 Gold / 10 Green charms", "10 Crimson / 10 Blue charms")
                } else materials
                for (line in 0..3) sendString(player, lines.getOrNull(line).orEmpty(), id, nameChild + 1 + line)
                sendString(player, decoration?.let { "Level ${it.level}" }.orEmpty(), id, 56 + row)
            }
            // Script 150 creates a 2×4 item grid aligned with the IF3 materials and level fields.
            val items = choices.map { it?.let { decoration -> Item(decoration.interfaceItem) } }
            generateItems(player, items, listOf("Build"), id, FURNITURE_GRID, 2, 4, 8)
        }

        /**
         * Lets the client load furniture models while the player is still choosing.
         */
        private fun prefetchFurniture(player: Player, catalogue: BuildHotspot, decorations: List<Decoration>) {
            val shape = player.getAttribute<Scenery>("con:hsobject")?.type ?: return
            for (decoration in decorations) {
                val objectId = decoration.getObjectId(player.houseManager, catalogue)
                if (objectId >= 0) PacketRepository.send(Encoders578.LOC_PREFETCH, PacketContext.LocPrefetch(player, objectId, shape))
            }
        }

        // IF3 402:87–108, including Menagerie at component 97.
        private val ROOMS = arrayOf(
            RoomProperties.PARLOUR, RoomProperties.GARDEN, RoomProperties.KITCHEN,
            RoomProperties.DINING_ROOM, RoomProperties.WORKSHOP, RoomProperties.BEDROOM,
            RoomProperties.SKILL_HALL, RoomProperties.GAMES_ROOM, RoomProperties.COMBAT_ROOM,
            RoomProperties.QUEST_HALL, RoomProperties.MENAGERIE, RoomProperties.STUDY_ROOM, RoomProperties.COSTUME_ROOM,
            RoomProperties.CHAPEL, RoomProperties.PORTAL_CHAMBER, RoomProperties.FORMAL_GARDEN,
            RoomProperties.THRONE_ROOM, RoomProperties.OUBILETTE, RoomProperties.DUNGEON_CORRIDOR,
            RoomProperties.DUNGEON_JUNCTION, RoomProperties.DUNGEON_STAIRS, RoomProperties.TREASURE_ROOM
        )
    }
}
