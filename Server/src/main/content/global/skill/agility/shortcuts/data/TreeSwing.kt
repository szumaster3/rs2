package content.global.skill.agility.shortcuts.data

import core.game.world.map.Location
import shared.consts.Scenery

internal enum class TreeSwing(val id: Int, val start: Location, val end: Location, val experience: Double, val reach: Int = 2) {
    FIXED(Scenery.ROPESWING_2324, Location(2511, 3092, 0), Location(2511, 3096, 0), 0.0),
    TIED(Scenery.ROPESWING_2325, Location(2501, 3087, 0), Location(2505, 3087, 0), 12.5),
    MOSS_WEST(Scenery.ROPESWING_2322, Location(2709, 3209, 0), Location(2704, 3209, 0), 30.0, 4),
    MOSS_EAST(Scenery.ROPESWING_2323, Location(2705, 3205, 0), Location(2709, 3205, 0), 30.0, 4),
}
