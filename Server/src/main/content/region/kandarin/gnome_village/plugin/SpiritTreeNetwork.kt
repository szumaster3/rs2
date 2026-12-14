package content.region.kandarin.gnome_village.plugin

import content.data.Quests
import content.global.skill.farming.patch.FarmingPatch
import core.api.hasRequirement
import core.api.isQuestComplete
import core.api.getVarbit
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.map.RegionManager
import shared.consts.Scenery as SceneryIds

/**
 * Spirit tree destinations and travel requirements.
 */
internal enum class SpiritTreeDestination(val label: String, val anchor: Location, val patch: FarmingPatch? = null) {
    KHAZARD("Battlefield of Khazard", Location(2556, 3259, 0)),
    GRAND_EXCHANGE("Grand Exchange", Location(3184, 3508, 0)),
    MOBILISING_ARMIES("Mobilising Armies", Location(2413, 2848, 0)),
    VILLAGE("Tree Gnome Village", Location(2542, 3170, 0)),
    STRONGHOLD("Tree Gnome Stronghold", Location(2461, 3444, 0)),
    POISON_WASTE("Canyons east of Poison Waste", Location(2339, 3111, 0)),
    ETCETERIA("Etceteria", Location(2613, 3856, 0), FarmingPatch.ETCETERIA_SPIRIT_TREE),
    BRIMHAVEN("Brimhaven", Location(2800, 3203, 0), FarmingPatch.KARAMJA_SPIRIT_TREE),
    PORT_SARIM("Port Sarim", Location(3060, 3256, 0), FarmingPatch.PORT_SARIM_SPIRIT_TREE);
}

/**
 * Resolves the available routes using the player's quest and farming state.
 */
internal object SpiritTreeNetwork {
    private const val SPIRIT_TREE_1295 = 1295
    private const val INCOMITATUS_DORMANT_26720 = 26720
    private const val INCOMITATUS_ACTIVE_26721 = 26721
    private const val INCOMITATUS_WRAPPER_26723 = 26723
    private const val PORT_SARIM_PATCH_8338 = 8338
    private const val ETCETERIA_PATCH_8382 = 8382
    private const val BRIMHAVEN_PATCH_8383 = 8383
    private const val MATURE_TREE_STATE = 20
    private const val SEARCH_RADIUS = 16

    private val resolvedArrivals = mutableMapOf<SpiritTreeDestination, Location>()

    private val wildTreeIds = intArrayOf(
        SceneryIds.SPIRIT_TREE_1317, SceneryIds.SPIRIT_TREE_1293,
        SceneryIds.SPIRIT_TREE_1294, SPIRIT_TREE_1295
    )
    private val incomitatusIds = intArrayOf(INCOMITATUS_DORMANT_26720, INCOMITATUS_ACTIVE_26721, INCOMITATUS_WRAPPER_26723)
    val interactionIds = wildTreeIds + incomitatusIds + intArrayOf(
        SceneryIds.SPIRIT_TREE_8355, PORT_SARIM_PATCH_8338, ETCETERIA_PATCH_8382, BRIMHAVEN_PATCH_8383
    )

    fun source(tree: Scenery): SpiritTreeDestination? {
        val wrapperId = tree.wrapper.id
        if (tree.id in incomitatusIds || wrapperId in incomitatusIds) return SpiritTreeDestination.POISON_WASTE
        val patch = FarmingPatch.forObject(tree)
        if (patch != null) return SpiritTreeDestination.values().firstOrNull { it.patch == patch }
        if (tree.id !in wildTreeIds && wrapperId !in wildTreeIds) return null
        return SpiritTreeDestination.values().filter {
            it.patch == null && it != SpiritTreeDestination.POISON_WASTE && tree.location.withinDistance(it.anchor, SEARCH_RADIUS)
        }.minByOrNull { tree.location.getDistance(it.anchor) }
    }

    private fun villageComplete(player: Player) = isQuestComplete(player, Quests.TREE_GNOME_VILLAGE.questName)
    private fun grandTreeComplete(player: Player) = isQuestComplete(player, Quests.THE_GRAND_TREE.questName)
    private fun directTravelUnlocked(player: Player) = hasRequirement(player, Quests.THE_PATH_OF_GLOUPHRIE.questName, false)

    private fun mature(player: Player, destination: SpiritTreeDestination): Boolean {
        val patch = destination.patch ?: return false
        // The three patch controllers morph to 8355 only at state 20 (health checked).
        return getVarbit(player, patch.varbit) == MATURE_TREE_STATE
    }

    fun canDepart(player: Player, source: SpiritTreeDestination): Boolean = when (source) {
        SpiritTreeDestination.STRONGHOLD -> grandTreeComplete(player)
        SpiritTreeDestination.POISON_WASTE -> villageComplete(player) && directTravelUnlocked(player)
        else -> villageComplete(player) && (source.patch == null || mature(player, source))
    }

    fun destinations(player: Player, source: SpiritTreeDestination): List<SpiritTreeDestination> {
        if (!canDepart(player, source)) return emptyList()
        val direct = directTravelUnlocked(player)
        // Before The Path of Glouphrie, ordinary trees route through the village hub.
        if (!direct && source != SpiritTreeDestination.VILLAGE && source != SpiritTreeDestination.STRONGHOLD) {
            return listOf(SpiritTreeDestination.VILLAGE)
        }
        return SpiritTreeDestination.values().filter {
            it != source && when {
                it.patch != null -> mature(player, it)
                it == SpiritTreeDestination.POISON_WASTE -> direct
                else -> true
            }
        }
    }

    /**
     * Retains existing arrival points. For the two new destinations, locate the actual
     * scenery near the search anchor and choose an unclipped adjacent tile.
     */
    fun arrival(destination: SpiritTreeDestination): Location? {
        if (destination != SpiritTreeDestination.MOBILISING_ARMIES && destination != SpiritTreeDestination.POISON_WASTE) {
            return destination.anchor
        }
        resolvedArrivals[destination]?.let {
            if (!RegionManager.isClipped(it)) return it
            resolvedArrivals.remove(destination)
        }
        val ids = if (destination == SpiritTreeDestination.POISON_WASTE) incomitatusIds else wildTreeIds
        val tree = RegionManager.getLocalScenery(destination.anchor, SEARCH_RADIUS)
            .filter { it.isActive && (it.id in ids || it.wrapper.id in ids) }
            .distinctBy { it.location }
            .singleOrNull() ?: return null
        val root = tree.wrapper
        val base = root.location
        val tiles = mutableListOf<Location>()
        for (x in 0 until root.sizeX) {
            tiles.add(base.transform(x, -1, 0))
            tiles.add(base.transform(x, root.sizeY, 0))
        }
        for (y in 0 until root.sizeY) {
            tiles.add(base.transform(-1, y, 0))
            tiles.add(base.transform(root.sizeX, y, 0))
        }
        return tiles.filterNot { RegionManager.isClipped(it) }
            .minByOrNull { it.getDistance(destination.anchor) }
            ?.also { resolvedArrivals[destination] = it }
    }
}
