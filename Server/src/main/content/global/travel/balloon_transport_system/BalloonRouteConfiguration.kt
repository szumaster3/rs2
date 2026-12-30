package content.global.travel.balloon_transport_system

import core.game.node.entity.player.Player

/**
 * Represents a balloon position on interface grid.
 *
 * @property top top model child id
 * @property bottom bottom model child id
 */
data class BalloonPosition(val top: Int, val bottom: Int)

/**
 * Represents a single stage in a balloon route.
 *
 * @property sequence button/action sequence for this stage
 * @property overlay models for drawing overlay
 * @property position base balloon model position for this stage
 */
data class RouteStage(val sequence: List<Int>, val overlay: (Player, Int) -> Unit, val position: BalloonPosition)

/**
 * Container for all stages in a balloon route.
 *
 * @property stages list of route stages
 */
data class RouteData(val stages: List<RouteStage>)

/**
 * Registry holding all balloon routes data.
 */
object BalloonRouteConfiguration {
    private fun stage(
        sequence: List<Int>,
        overlay: (Player, Int) -> Unit,
        top: Int,
        bottom: Int
    ) = RouteStage(sequence, overlay, BalloonPosition(top, bottom))

    private val routesByDestination = mapOf(
        BalloonTravelDefinition.TAVERLEY to RouteData(
            listOf(
                stage(
                    listOf(4,9,5,5,5,5,5,5,5,5,5,10,5,5,6,5,5,5,5,5),
                    BalloonRouteDefinition::taverley_0, 118, 99
                ),
                stage(
                    listOf(9,5,9,5,5,5,5,5,5,5,5,5,5,9,5,5,5,5,5),
                    BalloonRouteDefinition::taverley_1, 119, 98
                ),
                stage(
                    listOf(5,5,5,5,5,5,5,10,6,5,5,5,9,5,5,5,5,6),
                    BalloonRouteDefinition::taverley_2, 179, 159
                )
            )
        ),
        BalloonTravelDefinition.CRAFT_GUILD to RouteData(
            listOf(
                stage(
                    listOf(5,5,5,9,9,5,5,10,5,5,5,5,9,10,5,5,6,5,9,5),
                    BalloonRouteDefinition::crafting_guild_0, 178,158
                ),
                stage(
                    listOf(5,6,5,9,5,5,5,5,6,5,5,5,9,5,5,5,5,5,5),
                    BalloonRouteDefinition::crafting_guild_1, 159,139
                ),
                stage(
                    listOf(5,5,4,5,5,5,5,5,5,10,5,5,5,6,5,5,5,6),
                    BalloonRouteDefinition::crafting_guild_2, 159,139
                )
            )
        ),
        BalloonTravelDefinition.VARROCK to RouteData(
            listOf(
                stage(
                    listOf(9,9,9,9,5,5,6,6,6,5,5,6,9,5,5,6,9,9,5,5),
                    BalloonRouteDefinition::varrock_0, 138,118
                ),
                stage(
                    listOf(5,5,5,5,5,5,9,9,6,6,6,6,5,5,4,5,5,5,5),
                    BalloonRouteDefinition::varrock_1, 179, 159
                ),
                stage(
                    listOf(5,5,5,4,5,6,6,4,5,6,6,4,5,10,5,10,5,6),
                    BalloonRouteDefinition::varrock_2, 179, 159
                )
            )
        ),
        BalloonTravelDefinition.CASTLE_WARS to RouteData(
            listOf(
                stage(
                    listOf(4,4,9,5,5,5,5,5,10,9,5,5,10,5,5,9,9,5,5,5),
                    BalloonRouteDefinition::castle_wars_0, 118, 99
                ),
                stage(
                    listOf(9,5,5,10,6,5,5,5,5,5,5,5,4,5,6,5,5,6,5),
                    BalloonRouteDefinition::castle_wars_1, 199, 179
                ),
                stage(
                    listOf(9,5,5,6,5,5,5,9,10,5,5,5,5,4,10,5,5,6),
                    BalloonRouteDefinition::castle_wars_2, 159, 139
                )
            )
        ),
        BalloonTravelDefinition.GRAND_TREE to RouteData(
            listOf(
                stage(
                    listOf(5,5,5,5,5,5,5,6,5,5,5,5,5,5,5,5,5,5,5,5),
                    BalloonRouteDefinition::grand_tree_0, 178,158
                ),
                stage(
                    listOf(9,6,9,6,9,5,5,9,6,5,4,5,5,10,5,6,5,5,5),
                    BalloonRouteDefinition::grand_tree_1, 159,139
                ),
                stage(
                    listOf(9,9,9,5,5,6,9,5,5,5,5,5,10,5,10,6,5,5,6),
                    BalloonRouteDefinition::grand_tree_2, 159,139
                )
            )
        )
    )

    val ROUTES: Map<Int, RouteData> = routesByDestination.mapKeys { (destination, _) -> destination.ordinal + 1 }

    internal fun destinationForRoute(routeId: Int): BalloonTravelDefinition =
        routesByDestination.keys.firstOrNull { it.ordinal + 1 == routeId } ?: BalloonTravelDefinition.TAVERLEY
}
