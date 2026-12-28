package content.global.skill.agility.shortcuts.listeners.passages

import content.data.Quests
import content.global.skill.agility.shortcuts.finishShortcut
import content.global.skill.agility.shortcuts.forceMoveHidden
import content.global.skill.agility.shortcuts.hasShortcutLevel
import content.region.misthalin.varrock.diary.VarrockAchievementDiary
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Scenery

/**
 * Handles concealed tunnel crossings.
 * @author ceik (original WallShortcut)
 */
class UnderwallTunnelListener : InteractionListener {
    private companion object {
        val DESERT_START = Location.create(3320, 2796, 0)
        val DESERT_END = Location.create(3324, 2796, 0)
        private val GE_EAST = Location(3144, 3514, 0)
        private val GE_WEST = Location(3138, 3516, 0)
        private val OBJECTS = intArrayOf(Scenery.UNDERWALL_TUNNEL_9311, Scenery.UNDERWALL_TUNNEL_9312)

        private val LOW_WEST = Location(2575, 3110, 0)
        private val LOW_EAST = Location(2577, 3110, 0)
        private val LOW_OBJECTS = intArrayOf(Scenery.UNDERWALL_TUNNEL_9302, Scenery.UNDERWALL_TUNNEL_9301)
        private const val SWAN_OBJECT = Scenery.HOLE_14922
        private val SWAN_SOUTH = Location(2344, 3650, 0)
        private val SWAN_NORTH = Location(2344, 3655, 0)

        private fun swanApproach(hole: Location) =
            if (hole.y == SWAN_SOUTH.y + 1) SWAN_SOUTH else SWAN_NORTH

        private const val ENTER = Animations.AGILTY_SHORTCUT_ENTER_HOLE_2589
        private const val TRAVEL = Animations.AGILTY_SHORTCUT_TUNNEL_WALK_2590
        private const val EXIT = Animations.AGILTY_SHORTCUT_EXIT_HOLE_2591
        private const val ENTER_CYCLES = 60
        private const val TRAVEL_CYCLES = 120
    }

    override fun defineListeners() {
        on(Scenery.HOLE_6620, IntType.SCENERY, "climb-through") { player, node ->
            if (!hasShortcutLevel(player, 21)) return@on true
            traverse(player, node.location, DESERT_END, Direction.getLogicalDirection(DESERT_START, DESERT_END))
            return@on true
        }

        on(LOW_OBJECTS, IntType.SCENERY, "climb-under", "climb-into") { player, node ->
            if (!hasShortcutLevel(player, 16, "climb under this wall")) return@on true
            val eastbound = node.id == Scenery.UNDERWALL_TUNNEL_9301
            val destination = if (eastbound) LOW_EAST else LOW_WEST
            val direction = if (eastbound) Direction.EAST else Direction.WEST
            traverse(player, node.location, destination, direction)
            return@on true
        }

        on(SWAN_OBJECT, IntType.SCENERY, "enter") { player, node ->
            if (!hasRequirement(player, Quests.SWAN_SONG.questName)) {
                sendMessage(player, "You need to start the Swan Song quest to enter this tunnel.")
                return@on true
            }
            val northbound = swanApproach(node.location) == SWAN_SOUTH
            val destination = if (northbound) SWAN_NORTH else SWAN_SOUTH
            traverse(player, node.location, destination, if (northbound) Direction.NORTH else Direction.SOUTH)
            return@on true
        }

        on(OBJECTS, IntType.SCENERY, "climb-into") { player, node ->
            if (!hasShortcutLevel(player, 21, "climb under this wall")) return@on true
            val eastbound = node.id == Scenery.UNDERWALL_TUNNEL_9311
            val destination = if (eastbound) GE_EAST else GE_WEST
            val direction = if (eastbound) Direction.EAST else Direction.WEST
            traverse(player, node.location, destination, direction) {
                finishDiaryTask(player, DiaryType.VARROCK, 1, VarrockAchievementDiary.Companion.MediumTasks.USE_GE_UNDER_WALL_SHORTCUT)
            }
            return@on true
        }
    }

    /**
     * Moves to the entrance, then interpolates through the tunnel during the concealed pose.
     */
    private fun traverse(player: Player, entrance: Location, destination: Location, direction: Direction, onArrival: (() -> Unit)? = null) {
        queueScript(player, 0, QueueStrength.STRONG) {
            if (!finishedMoving(player)) return@queueScript keepRunning(player)
            forceMoveHidden(player, entrance, Animation(ENTER), ENTER_CYCLES, direction) {
                forceMoveHidden(player, destination, Animation(TRAVEL), TRAVEL_CYCLES, direction) {
                    finishShortcut(player, Animation(EXIT))
                    onArrival?.invoke()
                }
            }
            stopExecuting(player)
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, intArrayOf(SWAN_OBJECT), "enter") { _, node ->
            swanApproach(node.location)
        }

        setDest(IntType.SCENERY, LOW_OBJECTS, "climb-under", "climb-into") { _, node ->
            if (node.id == Scenery.UNDERWALL_TUNNEL_9302) LOW_EAST else LOW_WEST
        }

        setDest(IntType.SCENERY, OBJECTS, "climb-into") { _, node ->
            if (node.id == Scenery.UNDERWALL_TUNNEL_9312) GE_EAST else GE_WEST
        }
    }
}
