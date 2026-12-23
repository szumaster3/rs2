package content.global.skill.slayer.dungeon.waterbirth_dungeon

import content.data.Quests
import content.global.skill.slayer.dungeon.waterbirth_dungeon.WaterbirthDungeonListener.Companion.DOORS

import core.api.*
import core.game.global.action.ClimbActionHandler
import core.game.interaction.InteractionListener
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.warning.WarningManager
import core.game.node.entity.player.link.warning.WarningType
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction
import shared.consts.Items
import shared.consts.Scenery

class WaterbirthDungeonListener : InteractionListener, MapArea {

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(
        ZoneBorders(2423, 10090, 2585, 10195),
        ZoneBorders(1792, 4352, 1855, 4415),
        ZoneBorders(1856, 4352, 1919, 4415),
        ZoneBorders(1920, 4352, 1983, 4415),
        ZoneBorders(2880, 4416, 2943, 4479),
    )

    override fun getRestrictions() = arrayOf(ZoneRestriction.RANDOM_EVENTS)

    override fun defineDestinationOverrides() {
        setDest(SCENERY, DOORS, "open") { entity, door ->
            val location = entity.location
            if (location.x > door.location.x) {
                door.location.transform(1, 0, 0)
            } else {
                pads(door).minByOrNull { location.getDistance(it) } ?: location
            }
        }

        setDest(NPC, WaterbirthDungeon.DoorSupportNPC.IDS, "destroy") { entity, _ ->
            entity.location
        }
    }

    override fun defineListeners() {

        /*
         * Handles interaction with door support doors.
         */

        on(DOORS, SCENERY, "open") { player, node ->
            if (!canOpenDoor(player, node)) {
                sendMessage(player, "You cannot see a way to open this door...")
            } else if (node.isActive) {
                playGlobalAudio(player.location, 1065)
                replaceScenery(node.asScenery(), Scenery.DOOR_8962, 30)
            }
            return@on true
        }

        /*
         * Handles interaction with door support doors.
         */

        on(WaterbirthDungeon.DoorSupportNPC.IDS, NPC, "destroy") { player, node ->
            val door = node as? WaterbirthDungeon.DoorSupportNPC ?: return@on true
            if (!canAttackFromSide(player, door) || player.location.getDistance(door.location) <= 3) {
                sendMessage(player, "This door does not seem to be openable from this side...")
            } else if (!door.isDestroyed) {
                player.attack(door)
            }
            return@on true
        }

        /*
         * Handles enter to waterbirth dungeon.
         */

        on(intArrayOf(Scenery.CAVE_ENTRANCE_8929, Scenery.CAVE_ENTRANCE_8930), SCENERY, "enter") { player, scenery ->
            val destination = when (scenery.id) {
                Scenery.CAVE_ENTRANCE_8929 -> Location(2442, 10147, 0)
                Scenery.CAVE_ENTRANCE_8930 -> Location(2545, 10143, 0)
                else -> return@on true
            }
            teleport(player, destination)
            return@on true
        }

        /*
         * Handles ladder exiting from waterbirth dungeon.
         */

        on(Scenery.STEPS_8966, SCENERY, "climb") { player, _ ->
            teleport(player, Location(2523, 3740, 0))
            return@on true
        }

        /*
         * Handles multi-option ladder.
         */

        on(Scenery.IRON_LADDER_10177, SCENERY, "climb") { player, _ ->
            setTitle(player, 2)
            sendOptions(player, "Climb up or down the ladder?", "Climb up.", "Climb down.")
            addDialogueAction(player) { p, button ->
                when (button) {
                    2 -> ClimbActionHandler.climb(
                        p,
                        ClimbActionHandler.CLIMB_UP,
                        Location(2544, 3741, 0)
                    )
                    3 -> ClimbActionHandler.climb(
                        p,
                        ClimbActionHandler.CLIMB_DOWN,
                        Location(1799, 4406, 3)
                    )
                    else -> closeDialogue(p)
                }
            }
            return@on true
        }

        on(Scenery.IRON_LADDER_10177, SCENERY, "climb-up") { player, _ ->
            ClimbActionHandler.climb(
                player,
                ClimbActionHandler.CLIMB_UP,
                Location(2544, 3741, 0)
            )
            return@on true
        }

        on(Scenery.IRON_LADDER_10177, SCENERY, "climb-down") { player, _ ->
            ClimbActionHandler.climb(
                player,
                ClimbActionHandler.CLIMB_DOWN,
                Location(1799, 4406, 3)
            )
            return@on true
        }

        /*
         * Handles the dungeon internal ladders.
         */

        on(Scenery.LADDER_10193, SCENERY, "climb-up") { player, _ ->
            ClimbActionHandler.climb(
                player,
                ClimbActionHandler.CLIMB_UP,
                Location(2545, 10143, 0)
            )
            return@on true
        }

        /*
         * Handles horror from the Deep quest ladder.
         */

        on(Scenery.LADDER_10217, SCENERY, "climb-up") { player, _ ->
            if (isQuestComplete(player, Quests.HORROR_FROM_THE_DEEP.questName)) {
                ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, Location(1957, 4373, 1))
            } else {
                sendMessage(player, "You need to have completed Horror from the Deep in order to do this.")
            }
            return@on true
        }

        /*
         * Handles dagannoth kings warning ladder.
         */

        on(Scenery.LADDER_10230, SCENERY, "climb-down") { player, _ ->
            WarningManager.trigger(player, WarningType.DAGANNOTH_KINGS_LADDER) {
                ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_DOWN, Location(2899, 4449, 0))
            }
            return@on true
        }

        /*
         * Handles exit from dagannoth kings lair.
         */

        on(Scenery.LADDER_10229, SCENERY, "climb-up") { player, _ ->
            ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, Location(1912, 4367, 0))
            return@on true
        }
    }

    private fun pads(door: Node): List<Location> = listOf(
        door.location.transform(-1, 0, 0),
        door.location.transform(-1, 2, 0)
    )

    private fun canOpenDoor(player: Player, door: Node): Boolean {
        if (player.location.x > door.location.x) return true
        return pads(door).all { isPressurePadActive(player, it) }
    }

    private fun isPressurePadActive(player: Player, location: Location): Boolean =
        RegionManager.getRegionPlane(location).players.any { it.isActive && it.location == location } ||
                RegionManager.getRegionPlane(location).getItem(Items.PET_ROCK_3695, location, player) != null

    private fun canAttackFromSide(player: Player, node: Node): Boolean = when (node.location) {
        WaterbirthDungeon.DoorSupportLocation.NORTH -> player.location.y <= node.location.y
        WaterbirthDungeon.DoorSupportLocation.WEST -> player.location.x >= node.location.x
        WaterbirthDungeon.DoorSupportLocation.SOUTH -> player.location.y >= node.location.y
        else -> false
    }

    companion object {
        private val DOORS = intArrayOf(Scenery.DOOR_8958, Scenery.DOOR_8959, Scenery.DOOR_8960)
    }
}
