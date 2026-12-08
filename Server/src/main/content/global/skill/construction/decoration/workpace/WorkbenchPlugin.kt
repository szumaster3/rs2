package content.global.skill.construction.decoration.workpace

import content.data.GameAttributes
import content.global.skill.construction.BuildHotspot
import content.global.skill.construction.BuildInterface
import content.global.skill.construction.BuildingUtils.buildDecoration
import content.global.skill.construction.Decoration
import content.global.skill.construction.Hotspot
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import shared.consts.Components
import shared.consts.Items
import shared.consts.Scenery as Objects

/**
 * Handles the workbench interface and interactions in a poh.
 * @author Roderik (original FlatpackListener)
 * @author Bishop (original FlatpackListener)
 * @author Bishop (original WorkbenchListeners)
 */
class WorkbenchPlugin : InterfaceListener, InteractionListener {
    companion object {
        private val FLATPACK_CATEGORIES = arrayOf(
            BuildHotspot.CHAIRS_1, BuildHotspot.BOOKCASE, BuildHotspot.BARRELS, BuildHotspot.KITCHEN_TABLE,
            BuildHotspot.DINING_TABLE, BuildHotspot.DINING_BENCH_1, BuildHotspot.BED, BuildHotspot.DRESSER,
            BuildHotspot.DRAWERS, BuildHotspot.CLOCK, BuildHotspot.CAPE_RACK, BuildHotspot.MAGIC_WARDROBE,
            BuildHotspot.ARMOUR_CASE, BuildHotspot.TREASURE_CHEST, BuildHotspot.COSTUME_BOX, BuildHotspot.TOY_BOX
        )
        private val FLATPACK_ITEM_IDS = Decoration.values().map { it.interfaceItem }.toIntArray()
        private val BUILD_HOTSPOT_OBJECT = BuildHotspot.values().map { it.objectId }.toIntArray()
        private val WORKBENCH_OBJECT_IDS = intArrayOf(
            Objects.WORKBENCH_13704,
            Objects.WORKBENCH_13705,
            Objects.WORKBENCH_13706,
            Objects.WORKBENCH_13707,
            Objects.WORKBENCH_13708
        )
    }

    override fun defineListeners() {
        on(WORKBENCH_OBJECT_IDS, IntType.SCENERY, "work-at") { player, obj ->
            player.interfaceManager.close()
            openInterface(player, Components.POH_FURNITURE_CREATION_MENU_397)
            when (obj.id) {
                Objects.WORKBENCH_13704 -> setAttribute(player, GameAttributes.CON_FLATPACK_TIER, 20)
                Objects.WORKBENCH_13705 -> setAttribute(player, GameAttributes.CON_FLATPACK_TIER, 40)
                Objects.WORKBENCH_13706 -> setAttribute(player, GameAttributes.CON_FLATPACK_TIER, 60)
                Objects.WORKBENCH_13707 -> setAttribute(player, GameAttributes.CON_FLATPACK_TIER, 80)
                Objects.WORKBENCH_13708 -> setAttribute(player, GameAttributes.CON_FLATPACK_TIER, 99)
            }

            return@on true
        }

        for (hotspot in BUILD_HOTSPOT_OBJECT) {
            onUseWith(IntType.SCENERY, FLATPACK_ITEM_IDS, hotspot) { player, used, with ->
                return@onUseWith buildFlatpack(player, used.asItem(), with.asScenery())
            }
        }
    }

    override fun defineInterfaceListeners() {
        onNative(Components.POH_FURNITURE_CREATION_MENU_397) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            // IF3 397:45–60 lists these categories in display order.
            val catalogue = FLATPACK_CATEGORIES.getOrNull(button - 45) ?: return@onNative false
            val tier = getAttribute(player, GameAttributes.CON_FLATPACK_TIER, 0)
            if (tier <= 0) return@onNative false
            setAttribute(player, GameAttributes.CON_HOTSPOT, Hotspot(BuildHotspot.FLATPACK, 0, 0))
            BuildInterface.openFurniture(player, catalogue, tier)
            true
        }
    }

    /**
     * Builds a flatpack item.
     *
     * @param player The player building the item.
     * @param used The flatpack item used.
     * @param with The scenery where the item is built.
     * @return True if building was successful, false otherwise.
     */
    private fun buildFlatpack(player: Player, used: Item, with: Scenery): Boolean {
        val hotspotUsed = player.houseManager.getHotspot(with)
        val decorationUsed = Decoration.forObjectId(used.id)

        if (!hotspotUsed.hotspot.decorations.contains(decorationUsed)) {
            sendMessage(player, "You can't build that here.")
            return false
        }
        if (!player.inventory.containsItems(Item(Items.HAMMER_2347), Item(Items.SAW_8794))) {
            sendMessage(player, "You need a hammer and a saw to build this.")
            return false
        }
        buildDecoration(player, hotspotUsed, decorationUsed, with.asScenery(), true)
        return true
    }
}
