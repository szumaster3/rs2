package content.global.skill.thieving.door

import content.global.skill.construction.decoration.DungeonDoorPlugin
import core.api.getUsedOption
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.scenery.Scenery

/**
 * Handles opening, picking and forcing locked doors.
 *
 * @author 'Vexia
 */
class DoorListener : InteractionListener {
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
