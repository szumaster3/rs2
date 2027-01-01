package content.global.skill.agility.shortcuts

import content.data.Quests
import content.global.skill.agility.AgilityHandler
import content.region.misthalin.varrock.diary.VarrockAchievementDiary
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Scenery

/**
 * Handles the underwall tunnel shortcuts.
 */
class UnderwallTunnelShortcut : InteractionListener {

    companion object {
        private val GE_EAST = Location(3144, 3514, 0)
        private val GE_WEST = Location(3138, 3516, 0)
        private val OBJECTS = intArrayOf(Scenery.UNDERWALL_TUNNEL_9311, Scenery.UNDERWALL_TUNNEL_9312)

        private val YANILLE_SOUTH = Location(2575, 3107, 0)
        private val YANILLE_NORTH = Location(2575, 3112, 0)
        private val YANILLE = intArrayOf(Scenery.UNDERWALL_TUNNEL_9302, Scenery.UNDERWALL_TUNNEL_9301)
        private val FALADOR = intArrayOf(Scenery.UNDERWALL_TUNNEL_9309, Scenery.UNDERWALL_TUNNEL_9310)
        private val FALADOR_SOUTH = Location(2948, 3309, 0)
        private val FALADOR_NORTH = Location(2948, 3313, 0)
        private const val SWAN_OBJECT = Scenery.HOLE_14922

        private const val ENTER = Animations.AGILTY_SHORTCUT_ENTER_HOLE_2589
        private const val TRAVEL = Animations.AGILTY_SHORTCUT_TUNNEL_WALK_2590
        private const val EXIT = Animations.AGILTY_SHORTCUT_EXIT_HOLE_2591
        private const val ENTER_CYCLES = 60
        private const val TRAVEL_CYCLES = 120
    }

    override fun defineListeners() {
        on(YANILLE, IntType.SCENERY, "climb-under", "climb-into") { player, node ->
            if (getDynLevel(player, Skills.AGILITY) < 16) {
                sendMessage(player, "You need an Agility level of at least 16 to climb under this wall.")
                return@on true
            }
            val north = node.id == Scenery.UNDERWALL_TUNNEL_9301
            traverse(player, node.location, if (north) YANILLE_NORTH else YANILLE_SOUTH, if (north) Direction.NORTH else Direction.SOUTH)
            true
        }

        on(FALADOR, IntType.SCENERY, "climb-into") { player, node ->
            if (getDynLevel(player, Skills.AGILITY) < 26) {
                sendMessage(player, "You need an Agility level of at least 26 to climb under this wall.")
                return@on true
            }
            val north = node.id == Scenery.UNDERWALL_TUNNEL_9309
            traverse(player, node.location, if (north) FALADOR_NORTH else FALADOR_SOUTH, if (north) Direction.NORTH else Direction.SOUTH)
            true
        }

        on(SWAN_OBJECT, IntType.SCENERY, "enter") { player, node ->
            if (!hasRequirement(player, Quests.SWAN_SONG.questName)) {
                sendMessage(player, "You need to start the Swan Song quest to enter this tunnel.")
                return@on true
            }
            traverse(player, player.location, node.location, Direction.getLogicalDirection(player.location, node.location))
            true
        }

        on(OBJECTS, IntType.SCENERY, "climb-into") { player, node ->
            if (getDynLevel(player, Skills.AGILITY) < 21) {
                sendMessage(player, "You need an Agility level of at least 21 to climb under this wall.")
                return@on true
            }
            val eastbound = node.id == Scenery.UNDERWALL_TUNNEL_9311
            val destination = if (eastbound) GE_EAST else GE_WEST
            val direction = if (eastbound) Direction.EAST else Direction.WEST
            traverse(player, node.location, destination, direction) {
                finishDiaryTask(player, DiaryType.VARROCK, 1, VarrockAchievementDiary.Companion.MediumTasks.USE_GE_UNDER_WALL_SHORTCUT)
            }
            true
        }
    }

    /**
     * Moves to the entrance, then interpolates through the tunnel during the concealed pose.
     */
    private fun traverse(player: Player, entrance: Location, destination: Location, direction: Direction, onArrival: (() -> Unit)? = null) {
        queueScript(player, 0, QueueStrength.STRONG) {
            if (!finishedMoving(player)) return@queueScript keepRunning(player)
            val origin = player.location
            animate(player, ENTER, true)
            AgilityHandler.move(player, entrance, entrance, 0, ENTER, ENTER_CYCLES, direction, origin) {
                animate(player, TRAVEL, true)
                AgilityHandler.move(player, destination, destination, 0, TRAVEL, TRAVEL_CYCLES, direction, origin) {
                    val exit = Animation(EXIT)
                    animate(player, exit, true)
                    player.lock((exit.definition?.fullDurationTicks ?: exit.duration) + 1)
                    onArrival?.invoke()
                }
            }
            stopExecuting(player)
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, FALADOR, "climb-into") { _, node ->
            if (node.id == Scenery.UNDERWALL_TUNNEL_9309) FALADOR_SOUTH else FALADOR_NORTH
        }
        setDest(IntType.SCENERY, YANILLE, "climb-under", "climb-into") { _, node ->
            if (node.id == Scenery.UNDERWALL_TUNNEL_9302) YANILLE_NORTH else YANILLE_SOUTH
        }

        setDest(IntType.SCENERY, intArrayOf(SWAN_OBJECT), "enter") { _, node ->
            node.location.transform(Direction.NORTH, 1)
        }

        setDest(IntType.SCENERY, OBJECTS, "climb-into") { _, node ->
            if (node.id == Scenery.UNDERWALL_TUNNEL_9312) GE_EAST else GE_WEST
        }
    }
}
