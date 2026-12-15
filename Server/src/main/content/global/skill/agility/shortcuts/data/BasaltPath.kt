package content.global.skill.agility.shortcuts.data

import core.game.world.map.Location
import shared.consts.Scenery

internal enum class BasaltPath(val id: Int, val option: String, val from: Location, val to: Location) {
    BEACH_4550(Scenery.BEACH_4550, "jump-to", Location(2522, 3595, 0), Location(2522, 3597, 0)),
    BASALT_ROCK_4551(Scenery.BASALT_ROCK_4551, "jump-across", Location(2522, 3597, 0), Location(2522, 3595, 0)),
    BASALT_ROCK_4552(Scenery.BASALT_ROCK_4552, "jump-across", Location(2522, 3600, 0), Location(2522, 3602, 0)),
    BASALT_ROCK_4553(Scenery.BASALT_ROCK_4553, "jump-across", Location(2522, 3602, 0), Location(2522, 3600, 0)),
    BASALT_ROCK_4554(Scenery.BASALT_ROCK_4554, "jump-across", Location(2518, 3611, 0), Location(2516, 3611, 0)),
    BASALT_ROCK_4555(Scenery.BASALT_ROCK_4555, "jump-across", Location(2516, 3611, 0), Location(2518, 3611, 0)),
    BASALT_ROCK_4556(Scenery.BASALT_ROCK_4556, "jump-across", Location(2514, 3613, 0), Location(2514, 3615, 0)),
    BASALT_ROCK_4557(Scenery.BASALT_ROCK_4557, "jump-across", Location(2514, 3615, 0), Location(2514, 3613, 0)),
    BASALT_ROCK_4558(Scenery.BASALT_ROCK_4558, "jump-across", Location(2514, 3617, 0), Location(2514, 3619, 0)),
    ROCKY_SHORE_4559(Scenery.ROCKY_SHORE_4559, "jump-to", Location(2514, 3619, 0), Location(2514, 3617, 0)),
}
