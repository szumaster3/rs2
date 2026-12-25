package content.global.skill.construction.decoration

import content.global.skill.construction.HouseManager
import core.api.getDynLevel
import core.api.rewardXP
import core.api.sendMessage
import core.game.global.action.DoorActionHandler
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.RegionManager
import core.tools.RandomFunction

/**
 * Handles the locked dungeon doors of player-owned houses.
 *
 * @author Emperor (original ConstructionDoorPlugin)
 */
class DungeonDoorPlugin {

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

        DoorActionHandler.handleDoor(player, door)

        if (!door.isActive) {
            rewardXP(player, skill, lock.experience)
            sendMessage(
                player,
                if (pickLock) "You pick the lock."
                else "You force the door open."
            )
        }

        return true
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
        val dungeonDoorIds = DungeonLock.values()
            .flatMap { listOf(it.leftId, it.rightId) }
            .toIntArray()
    }
}