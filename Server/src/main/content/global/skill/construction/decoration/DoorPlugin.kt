package content.global.skill.construction.decoration

import content.global.skill.construction.BuildHotspot
import content.global.skill.construction.HouseManager
import content.global.skill.construction.HousingStyle
import core.api.getDynLevel
import core.api.rewardXP
import core.api.sendMessage
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Constructed
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.tools.RandomFunction

/**
 * Handles the doors of player-owned houses.
 *
 * @author Emperor (original ConstructionDoorPlugin)
 */
class DoorPlugin : InteractionListener {

    override fun defineListeners() {
        on(CLOSED_DOOR_IDS, IntType.SCENERY, "open") { _, node ->
            openDoor(node.asScenery())
            return@on true
        }

        on(OPEN_DOOR_IDS, IntType.SCENERY, "close") { _, node ->
            closeDoor(node.asScenery())
            return@on true
        }
    }

    fun handleDungeonDoor(player: Player, door: Scenery, option: String): Boolean {
        val lock = DungeonLock.forId(door.id) ?: return false
        val house = player.getAttribute<HouseManager>("poh_entry", player.houseManager)
        val dungeon = house.dungeonRegion ?: return false
        val regionId = dungeon.id

        if (player.location.regionId != regionId ||
            door.location.regionId != regionId ||
            RegionManager.forId(regionId) !== dungeon
        ) return false

        if (option == "open") {
            sendMessage(player, "The door is locked.")
            return true
        }

        val skill = when (option) {
            "pick-lock" -> Skills.THIEVING
            "force" -> Skills.STRENGTH
            else -> return false
        }

        if (!door.isActive) return true

        val pickLock = skill == Skills.THIEVING
        val level = getDynLevel(player, skill)

        if (RandomFunction.random(100) >= lock.getChance(level)) {
            sendMessage(
                player,
                if (pickLock) "You fail to pick the lock."
                else "You fail to force the door open."
            )
            return true
        }

        if (openDoor(door)) {
            rewardXP(player, skill, lock.experience)
            sendMessage(
                player,
                if (pickLock) "You pick the lock."
                else "You force the door open."
            )
        }

        return true
    }

    private fun openDoor(door: Scenery): Boolean {
        val openId = OPEN_DOORS[door.id] ?: return false
        val partner = findPartner(door)

        if (!swing(door, openId, partner)) return false

        if (partner != null) {
            swing(partner, OPEN_DOORS.getValue(partner.id), door)
        }

        return true
    }

    private fun swing(door: Scenery, openId: Int, partner: Scenery?): Boolean {
        val location = door.location
        val rotation = door.rotation
        val outward = offset(location, rotation)

        val partnerAlong = partner != null &&
                partner.location == offset(location, rotation + 1)

        val newRotation = (rotation + if (partnerAlong) 3 else 1) and 3

        return SceneryBuilder.replace(
            door,
            door.transform(openId, newRotation, outward)
        )
    }

    private fun closeDoor(door: Scenery) {
        val closed = (door as? Constructed)?.replaced ?: return
        if (OPEN_DOORS[closed.id] != door.id) return

        val partner = findOpenPartner(closed)

        if (!SceneryBuilder.replace(door, closed)) return

        if (partner != null) {
            SceneryBuilder.replace(partner, partner.replaced)
        }
    }

    private fun findPartner(door: Scenery): Scenery? {
        val partnerId = DOOR_PAIRS[door.id] ?: return null
        val location = door.location
        val rotation = door.rotation

        for (side in SIDES) {
            val loc = offset(location, rotation + side)
            val other = getDoor(loc, partnerId) ?: continue

            if (other.rotation == rotation) return other
        }

        return null
    }

    private fun findOpenPartner(closed: Scenery): Constructed? {
        val partnerId = DOOR_PAIRS[closed.id] ?: return null
        val openId = OPEN_DOORS.getValue(partnerId)
        val location = closed.location
        val rotation = closed.rotation

        for (side in SIDES) {
            val origin = offset(location, rotation + side)
            val loc = offset(origin, rotation)

            val other = getDoor(loc, openId) as? Constructed ?: continue
            val replaced = other.replaced ?: continue

            if (replaced.id == partnerId &&
                replaced.rotation == rotation &&
                replaced.location == origin
            ) return other
        }

        return null
    }

    private fun getDoor(location: Location, id: Int): Scenery? =
        RegionManager.getObject(location.z, location.x, location.y, id)

    private fun offset(from: Location, direction: Int): Location {
        val step = DoorActionHandler.getRotationPoint(direction and 3)!!
        return from.transform(step.x, step.y, 0)
    }

    private enum class DungeonLock(
        val leftId: Int,
        val rightId: Int,
        val experience: Double,
        val startChance: Int
    ) {
        OAK(13344, 13345, 10.0, 50),
        STEEL(13346, 13347, 15.0, 35),
        MARBLE(13348, 13349, 20.0, 20);

        fun getChance(level: Int): Int =
            startChance + (100 - startChance) *
                    (level.coerceIn(1, 99) - 1) / 98

        companion object {
            private val byId = buildMap {
                for (lock in values()) {
                    put(lock.leftId, lock)
                    put(lock.rightId, lock)
                }
            }

            fun forId(id: Int): DungeonLock? = byId[id]
        }
    }

    companion object {
        private val SIDES = intArrayOf(1, 3)

        val dungeonDoorIds = DungeonLock.values()
            .flatMap { listOf(it.leftId, it.rightId) }
            .toIntArray()

        private val OPEN_DOORS = mapOf(
            13100 to 13102,
            13101 to 13103,
            13006 to 13008,
            13007 to 13009,
            13015 to 13017,
            13016 to 13018,
            13094 to 13095,
            13096 to 13097,
            13109 to 13110,
            13107 to 13108,
            13118 to 13120,
            13119 to 13121,
            13344 to 13350,
            13345 to 13351,
            13346 to 13352,
            13347 to 13353,
            13348 to 13354,
            13349 to 13355
        )

        private val CLOSED_DOOR_IDS = OPEN_DOORS.keys
            .filterNot { it in dungeonDoorIds }
            .toIntArray()

        private val OPEN_DOOR_IDS = OPEN_DOORS.values.toIntArray()

        private val DOOR_PAIRS = buildMap {
            for (style in HousingStyle.values()) {
                put(style.doorId, style.secondDoorId)
                put(style.secondDoorId, style.doorId)
            }

            val left = BuildHotspot.DUNGEON_DOOR_LEFT.decorations
            val right = BuildHotspot.DUNGEON_DOOR_RIGHT.decorations

            for (index in left.indices) {
                val leftId = left[index].objectId
                val rightId = right[index].objectId

                put(leftId, rightId)
                put(rightId, leftId)
            }
        }
    }
}