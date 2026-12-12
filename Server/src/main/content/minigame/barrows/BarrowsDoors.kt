package content.minigame.barrows

import core.api.sendMessage
import core.game.global.action.DoorActionHandler
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.RegionManager.getObject
import core.tools.RandomFunction
import shared.consts.Scenery as Objects

/**
 * Handles player-specific door interactions in the Barrows catacombs.
 * @author Emperor
 */
internal object BarrowsDoors {
    val OPENABLE_DOORS = intArrayOf(Objects.DOOR_6714, Objects.DOOR_6733)
    private const val FAILED_DOORWAY = "barrow:failed-doorway"

    /**
     * A wrong answer may lock the doorway and randomize the layout with a
     * 1 in [FAIL_LOCK_CHANCE] chance. This behaviour remains unconfirmed.
     */
    private const val FAIL_LOCK_CHANCE = 3

    fun open(player: Player, scenery: Scenery) {
        val door = scenery.wrapper
        val doorway = CryptDoorway.forId(door.id) ?: return
        if (isLocked(player, doorway) || !canReach(player, door)) return
        if (doorway.central && !isSolved(player, doorway)) {
            if (findPairedDoor(door, doorway) != null) BarrowsPuzzleInterface.open(player, door)
            return
        }
        crossDoor(player, door, doorway)
    }

    fun solve(player: Player, door: Scenery): Boolean {
        val doorway = CryptDoorway.forId(door.id) ?: return false
        if (!doorway.central || isLocked(player, doorway) || !canReach(player, door)) return false
        if (findPairedDoor(door, doorway) == null) return false
        player.setAttribute("barrow:solved-doorway", doorway.varbitId)
        return crossDoor(player, door, doorway)
    }

    fun fail(player: Player, door: Scenery) {
        resetPuzzle(player)
        if (!RandomFunction.roll(FAIL_LOCK_CHANCE)) return
        val doorway = CryptDoorway.forId(door.id) ?: return
        BarrowsLayout.lockDoorway(player, doorway)
        if (!doorway.isLocked(player)) player.setAttribute(FAILED_DOORWAY, doorway.varbitId)
        sendMessage(player, "You hear the doors' locking mechanism grind shut.")
    }

    fun resetPuzzle(player: Player) {
        player.removeAttribute("barrow:solved-doorway")
        player.removeAttribute(FAILED_DOORWAY)
    }

    private fun isLocked(player: Player, doorway: CryptDoorway): Boolean =
        doorway.isLocked(player) || player.getAttribute(FAILED_DOORWAY, -1) == doorway.varbitId


    fun canReach(player: Player, door: Scenery): Boolean =
        BarrowsSession.isInside(player.location) && player.location.z == 0 && player.location.withinDistance(door.location, 2)

    private fun isSolved(player: Player, doorway: CryptDoorway): Boolean =
        player.getAttribute("barrow:solved-doorway", -1) == doorway.varbitId

    private fun findPairedDoor(door: Scenery, doorway: CryptDoorway): Scenery? {
        val secondId = doorway.getOppositeDoorId(door.id)
        val loc = door.location
        return sequenceOf(loc.transform(-1, 0, 0), loc.transform(1, 0, 0),
            loc.transform(0, -1, 0), loc.transform(0, 1, 0))
            .mapNotNull { getObject(it.z, it.x, it.y, secondId)?.wrapper }
            .firstOrNull { it.id == secondId }
    }

    private fun crossDoor(player: Player, door: Scenery, doorway: CryptDoorway): Boolean {
        if (isLocked(player, doorway) || !canReach(player, door)) return false
        val second = findPairedDoor(door, doorway) ?: return false
        val firstLeaf = door.getChild(player)
        val secondLeaf = second.getChild(player)
        if (firstLeaf.id !in OPENABLE_DOORS || secondLeaf.id !in OPENABLE_DOORS) return false
        val crossed = DoorActionHandler.handleAutowalkDoor(
            player, firstLeaf, DoorActionHandler.getEndLocation(player, firstLeaf),
            secondLeaf, firstLeaf.id, secondLeaf.id,
        ) { BarrowsEncounters.alert(player) }
        // Fallback in case the callback is not invoked; alert() has a cooldown, so only one creature reacts.
        if (crossed) BarrowsEncounters.alert(player)
        return crossed
    }
}
