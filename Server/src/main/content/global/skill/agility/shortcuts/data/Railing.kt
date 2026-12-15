package content.global.skill.agility.shortcuts.data

import core.game.world.map.Direction
import core.game.world.map.Location
import shared.consts.Scenery

internal enum class Railing(val id: Int, val level: Int?, val direction: (Location) -> Direction) {
    DRAYNOR(Scenery.BROKEN_RAILING_37703, 28, { if (it.x < 3086) Direction.EAST else Direction.WEST }),
    MCGRUBOR(Scenery.LOOSE_RAILING_51, null, { if (it.x < 2662) Direction.EAST else Direction.WEST }),
    GNOME_VILLAGE(Scenery.LOOSE_RAILING_2186, 0, { if (it.y < 3161) Direction.NORTH else Direction.SOUTH }),
}
