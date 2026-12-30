package content.global.skill.thieving

import content.global.skill.construction.decoration.DungeonDoorPlugin
import content.region.kandarin.east_ardougne.diary.ArdougneAchievementDiary.Companion.EliteTasks
import core.api.*
import core.game.global.action.DoorActionHandler.getEndLocation
import core.game.global.action.DoorActionHandler.handleAutowalkDoor
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.map.Location
import core.tools.RandomFunction
import shared.consts.*
import shared.consts.Scenery as Objects

/**
 * Handles opening, picking and forcing locked doors.
 *
 * @author 'Vexia
 */
class DoorThievingPlugin : InteractionListener {
    private val houseDoors = DungeonDoorPlugin()

    override fun defineListeners() {
        on(Doors.DOOR_IDS, IntType.SCENERY, "open", "pick-lock") { player, node ->
            val option = getUsedOption(player)
            val scenery = node as Scenery
            if (houseDoors.handleDungeonDoor(player, scenery, option)) return@on true
            val door = Doors.forLocation(node.location)

            when (option) {
                "open" -> {
                    if (door == null) {
                        sendMessage(player, "The door is locked.")
                    } else {
                        door.open(player, scenery)
                    }
                    return@on true
                }
                "pick-lock" -> {
                    if (door == null) {
                        sendMessage(player, "This door cannot be unlocked.")
                    } else {
                        door.pickLock(player, scenery)
                    }
                    return@on true
                }
                else -> return@on false
            }
        }

        on(DungeonDoorPlugin.dungeonDoorIds, IntType.SCENERY, "force") { player, node ->
            houseDoors.handleDungeonDoor(player, node.asScenery(), "force")
        }
    }
}

/**
 * Represents door data.
 */
private enum class Doors(val locations: Array<Location>, val level: Int, val experience: Double, val isLockpick: Boolean = false, val flipped: Boolean = false) {
    PORT_SARIM_JAIL(arrayOf(Location(3014, 3182)), 1, 0.0),
    PORT_SARIM_JAIL_MUGGER(arrayOf(Location(3018, 3187)), 1, 0.0),
    ARDOUGNE_MARKET_NORTH_EAST(arrayOf(Location(2672, 3308)), 1, 3.8),
    ARDOUGNE_MARKET_EAST(arrayOf(Location(2672, 3301)), 14, 15.0),
    AROUDGNE_NORTH(arrayOf(Location(2610, 3316)), 15, 15.0),
    ARDOUGNE_CASTLE_NORTH(arrayOf(Location(2579, 3307, 1)), 61, 50.0),
    ARDOUGNE_CASTLE_SOUTH(arrayOf(Location(2579, 3286, 1)), 61, 50.0),
    WILDERNESS_MAGIC_AXE(arrayOf(Location(3190, 3957)), 32, 25.0, isLockpick = true),
    WILDERNESS_PIRATES_HIDEOUT_NORTH(arrayOf(Location(3041, 3959)), 39, 35.0, isLockpick = true, flipped = true),
    WILDERNESS_PIRATES_HIDEOUT_EAST(arrayOf(Location(3044, 3956)), 39, 35.0, isLockpick = true, flipped = true),
    WILDERNESS_PIRATES_HIDEOUT_WEST(arrayOf(Location(3038, 3956)), 39, 35.0, isLockpick = true, flipped = true),
    CHAOS_DRUID(arrayOf(Location(2565, 3356)), 46, 37.5),
    YANILLE_DUNGEON(arrayOf(Location(2601, 9482)), 82, 0.0, isLockpick = true);

    /**
     * Checks if the player is on the correct side of the door to interact with it.
     * @param player The player interacting with the door.
     * @param door The door being interacted with.
     * @return True if the player is inside the door, otherwise false.
     */
    private fun isInside(player: Player, door: Scenery): Boolean {
        var inside = false
        val dir = Direction.getLogicalDirection(player.location, door.location)
        val direction = door.direction
        if (direction == Direction.SOUTH && dir == Direction.WEST) {
            inside = true
        } else if (direction == Direction.EAST && dir == Direction.SOUTH) {
            inside = true
        } else if (direction == Direction.NORTH && dir == Direction.EAST) {
            inside = true
        }
        return inside
    }

    /**
     * Opens the door if the player is on the correct side of the door.
     * @param player The player opening the door.
     * @param door The door being opened.
     */
    fun open(player: Player, door: Scenery) {
        if (isInside(player, door) != flipped) {
            if (door.id == Objects.CELL_DOOR_40186) {
                crossCellDoor(player, door) { sendMessage(player, "You go through the door.") }
            } else {
                handleAutowalkDoor(player, door)
                sendMessage(player, "You go through the door.")
            }
        } else {
            sendMessage(player, "The door is locked.")
        }
    }

    /**
     * Attempts to pick the lock on the door. If successful, the door is opened.
     * @param player The player attempting to pick the lock.
     * @param door The door being unlocked.
     */
    fun pickLock(player: Player, door: Scenery) {
        val success = RandomFunction.random(12) >= 4
        if (isInside(player, door.asScenery()) != flipped) {
            sendMessage(player, "The door is already unlocked.")
            return
        }
        val thievingLevel = if (this == YANILLE_DUNGEON) player.skills.getLevel(Skills.THIEVING, true)
            else getStatLevel(player, Skills.THIEVING)
        if (thievingLevel < level) {
            sendMessage(player, "You attempt to pick the lock.")
            val hit = RandomFunction.random(10) < 5
            impact(player, RandomFunction.random(1, 3), ImpactHandler.HitsplatType.NORMAL)
            sendMessage(player, if (hit) "You have activated a trap on the lock." else "You fail to pick the lock.", 1)
            return
        }
        if (isLockpick && !inInventory(player, Items.LOCKPICK_1523)) {
            sendMessage(player, "You need a lockpick in order to pick this lock.")
            return
        }

        delayClock(player, Clocks.SKILLING, 2)
        if (this == YANILLE_DUNGEON) {
            finishDiaryTask(player, DiaryType.ARDOUGNE, 3, EliteTasks.PICKLOCK_YANILLE_DUNGEON)
        }
        if (door.id == shared.consts.Scenery.DOOR_34812 && door.location.isInRegion(10547)) {
            finishDiaryTask(player, DiaryType.ARDOUGNE, 0, 11)
        }

        if (success) {
            if (door.id == Objects.CELL_DOOR_40186) {
                if (!crossCellDoor(player, door) { escape(player) }) return
                rewardXP(player, Skills.THIEVING, experience)
            } else {
                rewardXP(player, Skills.THIEVING, experience)
                handleAutowalkDoor(player, door)
                escape(player)
            }
        }
        sendMessage(player, "You attempt to pick the lock.")
        sendMessage(player, "You " + (if (success) "manage" else "fail") + " to pick the lock.", 1)
    }

    /**
     * Opens the individual cell door using its native open definition.
     */
    private fun crossCellDoor(player: Player, door: Scenery, onArrival: () -> Unit): Boolean =
        handleAutowalkDoor(player, door, getEndLocation(player, door), null, Objects.CELL_DOOR_40185, -1, onArrival)

    /**
     * Escapes the player from certain conditions like being in Shantay Jail.
     * @param player The player escaping.
     */
    private fun escape(player: Player) {
        if (getAttribute(player, "shantay-jail", false)) {
            removeAttribute(player, "shantay-jail")
            sendNPCDialogueWithDelay(
                player, 2, NPCs.SHANTAY_836,
                "You should be in jail! But if you get into more trouble, you'll be back."
            )
        }
    }

    companion object {
        val DOOR_IDS = intArrayOf(
            Objects.DOOR_2550, Objects.DOOR_2551, Objects.DOOR_2554, Objects.DOOR_2555, Objects.DOOR_2556,
            Objects.DOOR_2557, Objects.DOOR_2558, Objects.DOOR_2559, Objects.DOOR_5501, Objects.DOOR_7246,
            Objects.DOOR_13314, Objects.DOOR_13317, Objects.DOOR_13320, Objects.DOOR_13323, Objects.DOOR_13326,
            Objects.DOOR_13344, Objects.DOOR_13345, Objects.DOOR_13346, Objects.DOOR_13347, Objects.DOOR_13348,
            Objects.DOOR_13349, Objects.DOOR_15759, Objects.DOOR_34005, Objects.DOOR_34805, Objects.DOOR_34806,
            Objects.DOOR_34812, Objects.CELL_DOOR_40186
        )

        private val doors = values()

        fun forLocation(loc: Location): Doors? =
            doors.firstOrNull { door -> door.locations.any { it == loc } }
    }
}
