package content.global.skill.agility.shortcuts.data

import shared.consts.Scenery

internal enum class Pipe(
    val id: Int,
    val level: Int,
    val experience: Double,
    val steps: Int
) {
    YANILLE_DUNGEON(Scenery.OBSTACLE_PIPE_2290, 49, 7.5, 6),
    BRIMHAVEN_DRAGONS(Scenery.PIPE_5099, 22, 8.5, 7),
    BRIMHAVEN_GIANTS(Scenery.PIPE_5100, 34, 10.0, 7),
    TAVERLEY_DUNGEON(Scenery.OBSTACLE_PIPE_9293, 70, 10.0, 6),
    BARBARIAN_OUTPOST(Scenery.OBSTACLE_PIPE_20210, 35, 10.0, 3),
    EDGEVILLE_DUNGEON(Scenery.PIPE_29370, 51, 10.0, 6)
}
