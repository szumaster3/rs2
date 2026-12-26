package core.game.global.action

import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.scenery.Constructed
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.system.config.DoorConfigLoader.Companion.forId
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.Region
import core.game.world.map.RegionChunk
import core.game.world.map.RegionManager.getObject
import core.game.world.map.RegionManager.getRegionPlane
import core.game.world.map.path.Pathfinder
import shared.consts.Sounds
import java.awt.Point

/**
 * Handles door-related actions.
 */
object DoorActionHandler {
    private const val IN_USE_CHARGE = 88

    /**
     * Handles interaction with a door managing open & close states.
     *
     * @param player The player interacting with the door.
     * @param scenery The door object being interacted with.
     */
    @JvmStatic
    fun handleDoor(player: Player, scenery: Scenery) {
        val second = if ((scenery.id == 1530 || scenery.id == 1531)) null else getSecondDoor(scenery)
        val closing = scenery.definition.hasAction("close")
        val original = getPreviousDoor(scenery)
        if (original != null) {
            val d = forId(scenery.id) ?: forId(original.id)
            if (!closing && d != null && d.questRequirement.isNotEmpty() && !hasRequirement(player, d.questRequirement)) {
                return
            }
            val sound = when {
                d?.isMetal == true -> if (closing) Sounds.IRON_DOOR_CLOSE_70 else Sounds.IRON_DOOR_OPEN_71
                d?.isFence == true -> if (closing) Sounds.GATE_CLOSE_66 else Sounds.GATE_OPEN_67
                else -> if (closing) Sounds.NICEDOOR_CLOSE_80 else Sounds.NICEDOOR_OPEN_81
            }
            playAudio(player, sound)
            val secondOriginal = second?.let { getPreviousDoor(it) }
            SceneryBuilder.replace(scenery, original)
            if (second != null && secondOriginal != null) {
                SceneryBuilder.replace(second, secondOriginal)
            }
            return
        }
        if (closing) {
            if (second != null) {
                sendMessage(player, "The doors appear to be stuck.")
                playAudio(player, Sounds.DOOR_CREAK_61)
                return
            }
            val d = forId(scenery.id)
            if (d == null) {
                sendMessage(player, "The door appears to be stuck.")
                playAudio(player, Sounds.DOOR_CREAK_61)
                return
            }
            val sound = when {
                d.isMetal -> Sounds.IRON_DOOR_CLOSE_70
                d.isFence -> Sounds.GATE_CLOSE_66
                else -> Sounds.NICEDOOR_CLOSE_80
            }
            playAudio(player, sound)
            val step = if (scenery.type == 9) -1 else 1
            val firstDir = (scenery.rotation - step + 4) % 4
            val p = getRotationPoint(firstDir)!!
            val firstLoc = scenery.location.transform(-p.x * step, -p.y * step, 0)
            SceneryBuilder.replace(scenery, scenery.transform(d.replaceId, firstDir, firstLoc))
            return
        }
        val d = forId(scenery.id)
        if (d != null && d.questRequirement != "") {
            if (!hasRequirement(player, d.questRequirement)) return
        }
        if (d == null || d.isAutoWalk) {
            handleAutowalkDoor(player, scenery)
            return
        }
        if (d.isMetal) {
            playAudio(player, Sounds.IRON_DOOR_OPEN_71)
        } else if (d.isFence) {
            playAudio(player, Sounds.GATE_OPEN_67)
        } else {
            playAudio(player, Sounds.NICEDOOR_OPEN_81)
        }
        if (second != null) {
            val s = forId(second.id)
            open(scenery, second, d.replaceId, s?.replaceId ?: second.id, true, 500, d.isFence)
            return
        }
        open(scenery, null, d.replaceId, -1, true, 500, d.isFence)
    }

    /**
     * Finds the opposite door state without treating a construction hotspot as a door.
     */
    private fun getPreviousDoor(scenery: Scenery): Scenery? {
        val previous = (scenery as? Constructed)?.replaced ?: return null
        val closing = scenery.definition.hasAction("close")
        if (!closing && !scenery.definition.hasAction("open")) return null
        if (!previous.definition.hasAction(if (closing) "open" else "close")) return null
        return previous.takeIf {
            previous.id == scenery.id || forId(previous.id)?.replaceId == scenery.id ||
                forId(scenery.id)?.replaceId == previous.id
        }
    }

    /**
     * Handles autowalk through a door for any entity.
     *
     * @param entity The entity walking through the door.
     * @param scenery The door object.
     * @param location The target location.
     * @return True if the pulse started, false if door is in use.
     */
    @JvmStatic
    @JvmOverloads
    fun handleAutowalkDoor(entity: Entity, scenery: Scenery, location: Location = getEndLocation(entity, scenery)): Boolean {
        if (scenery.charge == IN_USE_CHARGE) return false
        val second = if (scenery.id == 3) null else getSecondDoor(scenery)
        val door = forId(scenery.id)
        val pairedDoor = second?.let { forId(it.id) }
        if (door?.isFence == true && pairedDoor?.isFence == true) {
            return handleAutowalkDoor(entity, scenery, location, second, door.replaceId, pairedDoor.replaceId)
        }
        return handleAutowalkDoor(entity, scenery, location, second, scenery.id, second?.id ?: -1)
    }

    /**
     * Handles a paired door with explicit open scenery definitions.
     */
    @JvmStatic
    @JvmOverloads
    fun handleAutowalkDoor(entity: Entity, scenery: Scenery, location: Location, second: Scenery?, replaceId: Int, secondReplaceId: Int, onArrival: (() -> Unit)? = null): Boolean {
        if (scenery.charge == IN_USE_CHARGE || second?.charge == IN_USE_CHARGE) {
            return false
        }
        entity.lock(4)
        val loc = entity.location
        if (entity is Player) {
            val d = forId(scenery.id)
            if (d != null && d.isMetal) {
                playAudio(entity.asPlayer(), Sounds.IRON_DOOR_OPEN_71)
                playAudio(entity.asPlayer(), Sounds.IRON_DOOR_CLOSE_70, 60)
            } else if (d != null && d.isFence) {
                playAudio(entity.asPlayer(), Sounds.GATE_OPEN_67)
                playAudio(entity.asPlayer(), Sounds.GATE_CLOSE_66, 60)
            } else {
                playAudio(entity.asPlayer(), Sounds.NICEDOOR_OPEN_81)
                playAudio(entity.asPlayer(), 60, 60)
            }
            entity.asPlayer().logoutListeners["autowalk"] = { player: Player ->
                player.location = loc
            }
        }
        // A committed crossing with an arrival action must survive ordinary interaction queue cleanup.
        queueScript(entity, 1, if (onArrival == null) QueueStrength.WEAK else QueueStrength.SOFT) { tick ->
            when (tick) {
                0 -> {
                    if (onArrival != null && (entity.location != loc || entity.isTeleporting ||
                        scenery.charge == IN_USE_CHARGE || second?.charge == IN_USE_CHARGE)) {
                        if (entity is Player) entity.logoutListeners.remove("autowalk")
                        return@queueScript stopExecuting(entity)
                    }
                    val fence = forId(scenery.id)?.isFence == true &&
                        second?.let { forId(it.id)?.isFence } == true
                    open(scenery, second, replaceId, secondReplaceId, false, 2, fence)
                    entity.walkingQueue.reset()
                    entity.walkingQueue.addPath(location.x, location.y)
                    scenery.charge = IN_USE_CHARGE
                    second?.charge = IN_USE_CHARGE
                    return@queueScript keepRunning(entity)
                }
                1, 2, 3 -> {
                    if (onArrival != null && entity.location != location && !entity.isTeleporting &&
                        entity.walkingQueue.hasPath() && tick < 3) {
                        return@queueScript keepRunning(entity)
                    }
                    if (entity is Player) {
                        entity.asPlayer().logoutListeners.remove("autowalk")
                    }
                    scenery.charge = 1000
                    second?.charge = 1000
                    if (entity.location == location && !entity.isTeleporting) onArrival?.invoke()
                    return@queueScript stopExecuting(entity)
                }
                else -> true
            }
        }
        return true
    }

    /**
     * Gets the end location on the other side of a door.
     *
     * @param entity The entity moving through the door.
     * @param scenery The door object.
     * @return The destination.
     */
    @JvmStatic
    fun getEndLocation(entity: Entity, scenery: Scenery): Location = getEndLocation(entity, scenery, false)

    /**
     * Gets the end location on the other side of a door.
     *
     * @param entity The entity moving through the door.
     * @param scenery The door object.
     * @param isAutoWalk *Optional* flag indicating if autowalk is used.
     * @return The destination.
     */
    @JvmStatic
    fun getEndLocation(entity: Entity, scenery: Scenery, isAutoWalk: Boolean?): Location {
        var l = scenery.location
        when (scenery.rotation) {
            0 -> if (entity.location.x >= l.x) {
                l = l.transform(-1, 0, 0)
            }

            1 -> if (entity.location.y <= l.y) {
                l = l.transform(0, 1, 0)
            }

            2 -> if (entity.location.x <= l.x) {
                l = l.transform(1, 0, 0)
            }

            else -> if (entity.location.y >= l.y) {
                l = l.transform(0, -1, 0)
            }
        }
        return l
    }

    /**
     * Gets the destination location.
     *
     * @param entity The entity moving through the door.
     * @param door The door object.
     * @return The final destination location.
     */
    @JvmStatic
    fun getDestination(entity: Entity, door: Scenery): Location {
        var l = door.location
        var rotation = door.rotation
        if (door is Constructed && door.getDefinition().hasAction("close")) {
            val o = door.replaced
            if (o != null) {
                l = o.location
                rotation = o.rotation
            }
        }
        if (door.type == 9) {
            when (rotation) {
                0, 2 -> {
                    if (entity.location.y < l.y || entity.location.x < l.x) {
                        return l.transform(0, -1, 0)
                    }
                    return l.transform(0, 1, 0)
                }

                1, 3 -> {
                    if (entity.location.x > l.x || entity.location.y > l.y) {
                        return l.transform(1, 0, 0)
                    }
                    return l.transform(-1, 0, 0)
                }
            }
        }
        when (rotation) {
            0 -> if (entity.location.x < l.x) {
                if (Pathfinder.find(entity, l.transform(-1, 0, 0)).isMoveNear) {
                    return l.transform(0, 0, 0)
                }
                return l.transform(-1, 0, 0)
            }

            1 -> if (entity.location.y > l.y) {
                if (Pathfinder.find(entity, l.transform(0, 1, 0)).isMoveNear) {
                    return l.transform(0, 0, 0)
                }
                return l.transform(0, 1, 0)
            }

            2 -> if (entity.location.x > l.x) {
                if (Pathfinder.find(entity, l.transform(1, 0, 0)).isMoveNear) {
                    return l.transform(0, 0, 0)
                }
                return l.transform(1, 0, 0)
            }

            3 -> if (entity.location.y < l.y) {
                if (Pathfinder.find(entity, l.transform(0, -1, 0)).isMoveNear) {
                    return l.transform(0, 0, 0)
                }
                return l.transform(0, -1, 0)
            }
        }
        return l
    }

    /**
     * Handles open interaction.
     *
     * @param scenery The primary door object to open.
     * @param second The second door object, if any.
     * @param replaceId The id of the replacement object for the primary door.
     * @param secondReplaceId The id of the replacement object for the second door.
     * @param clip Whether to apply clipping on the door.
     * @param restoreTicks Ticks after which the door should restore to its original state.
     * @param fence True if the door is a fence gate, which uses a different open method.
     */
    @JvmStatic
    fun open(scenery: Scenery, second: Scenery?, replaceId: Int, secondReplaceId: Int, clip: Boolean, restoreTicks: Int, fence: Boolean) {
        var `object` = scenery
        var second = second
        var replaceId = replaceId
        `object` = `object`.wrapper
        val mod = if (`object`.type == 9) -1 else 1
        var firstDir = (`object`.rotation + ((mod + 4) % 4)) % 4
        val p = getRotationPoint(`object`.rotation)
        var firstLoc = `object`.location.transform(p!!.x * mod, p.y * mod, 0)
        if (second == null) {
            if (replaceId == 4577) {
                replaceId = 4578
                firstDir = 3
                firstLoc = firstLoc.transform(0, 1, 0)
            }
            SceneryBuilder.replace(`object`, `object`.transform(replaceId, firstDir, firstLoc), restoreTicks, clip)
            return
        }
        second = second.wrapper
        if (fence) {
            openFence(`object`, second, replaceId, secondReplaceId, clip, restoreTicks)
            return
        }
        val offset =
            Direction.getDirection(second.location.x - `object`.location.x, second.location.y - `object`.location.y)
        var secondDir = (second.rotation + mod) % 4
        if (firstDir == 1 && offset == Direction.NORTH) {
            firstDir = 3
        } else if (firstDir == 2 && offset == Direction.EAST) {
            firstDir = 0
        } else if (firstDir == 3 && offset == Direction.SOUTH) {
            firstDir = 1
        } else if (firstDir == 0 && offset == Direction.WEST) {
            firstDir = 2
        }
        if (firstDir == secondDir) {
            secondDir = (secondDir + 2) % 4
        }
        val secondLoc = second.location.transform(p.x, p.y, 0)
        SceneryBuilder.replace(`object`, `object`.transform(replaceId, firstDir, firstLoc), restoreTicks, clip)
        SceneryBuilder.replace(second, second.transform(secondReplaceId, secondDir, secondLoc), restoreTicks, clip)
    }

    /**
     * Handles open fence & gate interactions.
     *
     * @param scenery The primary fence door.
     * @param second The second fence door.
     * @param replaceId replacement id for the primary door.
     * @param secondReplaceId replacement id for the second door.
     * @param clip Whether clipping should be applied.
     * @param restoreTicks Ticks before restoring original state.
     */
    @JvmStatic
    private fun openFence(scenery: Scenery, second: Scenery, replaceId: Int, secondReplaceId: Int, clip: Boolean, restoreTicks: Int) {
        val offset =
            Direction.getDirection(second.location.x - scenery.location.x, second.location.y - scenery.location.y)
        val reverseOrder = offset == Direction.WEST || offset == Direction.SOUTH
        val firstGate = if (reverseOrder) second else scenery
        val secondGate = if (reverseOrder) scenery else second
        val firstOpenId = if (reverseOrder) secondReplaceId else replaceId
        val secondOpenId = if (reverseOrder) replaceId else secondReplaceId
        val p = getRotationPoint(firstGate.rotation)!!
        val firstLoc = firstGate.location.transform(p.x, p.y, 0)
        val secondLoc = firstLoc.transform(p.x, p.y, 0)
        val turn = if (firstGate.rotation >= 2) 1 else 3
        val firstDir = (firstGate.rotation + turn) % 4
        val secondDir = (secondGate.rotation + turn) % 4
        SceneryBuilder.replace(firstGate, firstGate.transform(firstOpenId, firstDir, firstLoc), restoreTicks, clip)
        SceneryBuilder.replace(secondGate, secondGate.transform(secondOpenId, secondDir, secondLoc), restoreTicks, clip)
    }

    /**
     * Handles autowalking through a fence gate.
     *
     * @param entity The entity walking through the fence gate.
     * @param scenery The primary fence door object.
     * @param replaceId Replacement id for the primary fence door.
     * @param secondReplaceId Replacement id for the second fence door.
     * @return True if autowalk was initiated, false otherwise.
     */
    @JvmStatic
    fun autowalkFence(entity: Entity, scenery: Scenery, replaceId: Int, secondReplaceId: Int): Boolean {
        val second = getSecondDoor(scenery)
        if (scenery.charge == IN_USE_CHARGE || second == null) {
            return false
        }
        entity.lock(4)
        val loc = entity.location
        if (entity is Player) {
            entity.asPlayer().logoutListeners["autowalk"] = { player: Player ->
                player.location = loc
            }
        }
        scenery.charge = IN_USE_CHARGE
        second.charge = IN_USE_CHARGE
        queueScript(entity, 1, QueueStrength.NORMAL) { stage ->
            when (stage) {
                0 -> {
                    openFence(scenery, second, replaceId, secondReplaceId, false, 2)
                    val l = getEndLocation(entity, scenery)
                    entity.walkingQueue.reset()
                    entity.walkingQueue.addPath(l.x, l.y)
                    return@queueScript delayScript(entity, 1)
                }
                1 -> {
                    if (entity is Player) {
                        entity.logoutListeners.remove("autowalk")
                    }
                    scenery.charge = 1000
                    if (second != null) {
                        second.charge = 1000
                    }
                    return@queueScript stopExecuting(entity)
                }
                else -> return@queueScript stopExecuting(entity)
            }
        }
        return true
    }

    /**
     * Gets the point offset based on door rotation.
     *
     * @param rotation The door rotation.
     * @return The point offset for the given rotation.
     */
    @JvmStatic
    fun getRotationPoint(rotation: Int): Point? {
        when (rotation) {
            0 -> return Point(-1, 0)
            1 -> return Point(0, 1)
            2 -> return Point(1, 0)
            3 -> return Point(0, -1)
        }
        return null
    }

    /**
     * Gets the second door.
     *
     * @param scenery The primary door object.
     * @return The matching door.
     */
    @JvmStatic
    fun getSecondDoor(scenery: Scenery): Scenery? {
        val location = scenery.location
        val directions = arrayOf(
            location.transform(-1, 0, 0),
            location.transform(1, 0, 0),
            location.transform(0, -1, 0),
            location.transform(0, 1, 0),
        )

        val fence = forId(scenery.id)?.isFence == true
        val layer = RegionChunk.sceneryLayer(scenery.type)
        val closing = scenery.definition.hasAction("close")
        for (position in directions) {
            if (!fence) {
                val second = getObject(position)
                if (second?.name == scenery.name) return second
                continue
            }
            val plane = getRegionPlane(position)
            Region.load(plane.region)
            val x = position.localX
            val y = position.localY
            val chunk = plane.getRegionChunk(x / RegionChunk.SIZE, y / RegionChunk.SIZE)
            val second = chunk.getObjects(x % RegionChunk.SIZE, y % RegionChunk.SIZE).firstOrNull {
                it != null && it.isRenderable && it.name == scenery.name &&
                    RegionChunk.sceneryLayer(it.type) == layer && it.definition.hasAction("close") == closing
            }
            if (second != null) return second
        }
        return null
    }

    /**
     * Gets door rotations.
     *
     * @param scenery The primary door.
     * @param second The second door, or null if none.
     * @param rp Reference point for rotation calculation.
     * @return Array of two rotations for the doors.
     */
    @JvmStatic
    fun getRotation(scenery: Scenery, second: Scenery?, rp: Point): IntArray {
        if (second == null) {
            return intArrayOf((scenery.rotation + 1) % 4)
        }
        var rotations = intArrayOf(3, 1)
        val fl = scenery.location
        val sl = second.location
        if (fl.x > sl.x) {
            rotations = intArrayOf(2, 0)
        }
        if (fl.x < sl.x) {
            rotations = intArrayOf(0, 2)
        }
        if (fl.y > sl.y) {
            rotations = intArrayOf(1, 3)
        }
        if (rp.y > 0 || rp.x > 0) {
            rotations = intArrayOf(rotations[1], rotations[0])
        }
        return rotations
    }
}
