package content.global.activity.evil_tree

import content.data.Quests
import core.api.hasRequirement
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager

internal enum class TreeHint(val text: String) {
    LUMBRIDGE("due west of a town called Lumbridge"),
    VARROCK("outside the city you call Varrock"),
    DRAYNOR("close to a place called Draynor"),
    SEERS("close to the town you call Seers"),
    NORTH("north as the crow flies from Seers' Village"),
    ARDOUGNE("north as the crow flies from the market of Ardougne"),
    LEGENDS("close to the home of Legends"),
    YANILLE("close to the town you call Yanille"),
    KARAMJA("on the island known as Karamja"),
    DUNGEON("close to a dungeon entrance and within a tropical jungle"),
    COAST("on the southern coast of a tropical island"),
    GNOMES("to the south of a gnome settlement"),
    ELVES("in the lands inhabited by elves"),
    ALTAR("close to a runecrafting altar"),
    MINE("close to a mine on the outskirts of a city"),
    WILLOWS("close to a large collection of willow trees"),
    YEWS("by a collection of yew trees"),
    OGRES("with rare trees and ogres nearby")
}

internal enum class EvilTreeSite(val x: Int, val y: Int, vararg val hints: TreeHint) {
    LUMBRIDGE_WALL(3151, 3223, TreeHint.LUMBRIDGE, TreeHint.YEWS),
    DRAYNOR_WILLOWS(3092, 3232, TreeHint.LUMBRIDGE, TreeHint.DRAYNOR, TreeHint.WILLOWS),
    PALACE(3221, 3514, TreeHint.VARROCK),
    EAST_VARROCK(3335, 3475, TreeHint.VARROCK),
    DRAYNOR_MANOR(3093, 3304, TreeHint.DRAYNOR),
    FLAX_FIELD(2757, 3429, TreeHint.SEERS, TreeHint.YEWS),
    MCGRUBORS_WOOD(2668, 3490, TreeHint.SEERS, TreeHint.ARDOUGNE),
    SEERS_BANK(2708, 3509, TreeHint.SEERS, TreeHint.NORTH, TreeHint.WILLOWS),
    RELLEKKA(2695, 3635, TreeHint.NORTH),
    RANGING_GUILD(2653, 3412, TreeHint.ARDOUGNE),
    NORTH_LEGENDS(2720, 3413, TreeHint.LEGENDS),
    SOUTH_LEGENDS(2724, 3333, TreeHint.LEGENDS, TreeHint.MINE, TreeHint.WILLOWS),
    NORTH_YANILLE(2606, 3121, TreeHint.YANILLE),
    WEST_YANILLE(2523, 3107, TreeHint.YANILLE, TreeHint.GNOMES),
    NATURE_ALTAR(2833, 3020, TreeHint.KARAMJA, TreeHint.ALTAR),
    KHARAZI(2909, 2895, TreeHint.KARAMJA, TreeHint.COAST),
    BRIMHAVEN(2737, 3159, TreeHint.DUNGEON),
    APE_ATOLL(2756, 2699, TreeHint.DUNGEON, TreeHint.COAST),
    OUTPOST(2450, 3348, TreeHint.GNOMES),
    LLETYA(2295, 3129, TreeHint.ELVES),
    TYRAS(2207, 3172, TreeHint.ELVES),
    BODY_ALTAR(3053, 3459, TreeHint.ALTAR),
    FALADOR(2925, 3375, TreeHint.MINE),
    STRONGHOLD(2398, 3431, TreeHint.WILLOWS),
    CASTLE_WARS(2371, 3055, TreeHint.OGRES),
    OOGLOG(2460, 2850, TreeHint.OGRES);

    val displayName: String
        get() = name.lowercase(java.util.Locale.ROOT).split('_').joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

    fun accessible(player: Player): Boolean {
        val quest = when (this) {
            KHARAZI -> Quests.LEGENDS_QUEST
            APE_ATOLL -> Quests.MONKEY_MADNESS
            LLETYA, TYRAS -> Quests.REGICIDE
            else -> return true
        }
        return hasRequirement(player, quest.questName)
    }

    fun clearing(): Location? {
        val searchRadius = if (this == MCGRUBORS_WOOD) 32 else 12
        for (radius in 0..searchRadius) {
            for (dx in -radius..radius) for (dy in -radius..radius) {
                if (maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy)) != radius) continue
                val centre = Location(x + dx, y + dy, 0)
                if (clear(centre)) return centre
            }
        }
        return null
    }

    companion object {
        fun free(tile: Location) = !RegionManager.isClipped(tile) && RegionManager.getObject(tile) == null

        // Keep both positions adjacent to the clearing, even when trees block its centre line.
        private val edgeOffsets = intArrayOf(0, -1, 1, -2, 2)

        private fun edgeTile(centre: Location, side: Int): Location? {
            for (offset in edgeOffsets) {
                val tile = centre.transform(offset, side, 0)
                if (free(tile)) return tile
            }
            for (offset in edgeOffsets) {
                val tile = centre.transform(side, offset, 0)
                if (free(tile)) return tile
            }
            return null
        }

        fun guideTile(centre: Location) = edgeTile(centre, -3)
        fun arrivalTile(centre: Location) = edgeTile(centre, 3)

        fun clear(centre: Location): Boolean {
            for (dx in -2..2) for (dy in -2..2) {
                if (!free(centre.transform(dx, dy, 0))) return false
            }
            return guideTile(centre) != null && arrivalTile(centre) != null &&
                RegionManager.getLocalPlayers(centre, 2).isEmpty() && RegionManager.getLocalNpcs(centre, 2).isEmpty()
        }
    }
}
