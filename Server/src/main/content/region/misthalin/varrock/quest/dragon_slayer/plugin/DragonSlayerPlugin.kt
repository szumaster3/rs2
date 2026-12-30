package content.region.misthalin.varrock.quest.dragon_slayer.plugin

import content.data.Quests
import content.region.misthalin.varrock.quest.dragon_slayer.DragonSlayer
import content.region.misthalin.varrock.quest.dragon_slayer.dialogue.DSChestDialogue
import core.api.*
import core.game.global.action.ClimbActionHandler
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Animation
import shared.consts.*

/**
 * Represents the plugin used to handle node interactions related to dragon slayer.
 *
 * @author Vexia
 */
class DragonSlayerPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles the interaction destination for the magic door.
         */

        setDest(IntType.SCENERY, intArrayOf(Scenery.MAGIC_DOOR_25115), "open") { player, _ ->
            Location.create(if (player.location.x <= 3049) 3049 else 3051, 9840, 0)
        }

        /*
         * Handles the interaction destination for the Dwarven Mine chest.
         */

        setDest(IntType.SCENERY, intArrayOf(Scenery.CHEST_2587), "open") { _, _ ->
            Location.create(3056, 9841, 0)
        }

        /*
         * Handles opening the sealed magic door.
         */

        on(Scenery.MAGIC_DOOR_25115, IntType.SCENERY, "open") { player, _ ->
            DragonSlayer.handleMagicDoor(player, true)
        }

        /*
         * Handles opening the Dwarven Mine chest and obtaining the map piece.
         */

        on(Scenery.CHEST_2587, IntType.SCENERY, "open") { player, _ ->
            if (!player.inventory.containsItem(DragonSlayer.MAGIC_PIECE) && !player.bank.containsItem(DragonSlayer.MAGIC_PIECE)) {
                openDialogue(player, DSChestDialogue())
            } else {
                sendMessage(player, "You already have the map piece.")
            }
            return@on true
        }

        /*
         * Handles dialogue interaction with Wormbrain.
         */

        on(NPCs.WORMBRAIN_745, IntType.NPC, "talk-to") { player, node ->
            player.dialogueInterpreter.open(NPCs.WORMBRAIN_745, node.asNpc())
            return@on true
        }

        /*
         * Handles combat interaction with Wormbrain.
         */

        on(NPCs.WORMBRAIN_745, IntType.NPC, "attack") { player, node ->
            player.properties.combatPulse.attack(node)
            return@on true
        }

        /*
         * Handles discovering and accessing the secret passage between Karamja and Crandor.
         */

        on(2606, IntType.SCENERY, "open") { player, node ->
            val memorized = getAttribute(player, DragonSlayer.SECRET_DOOR, false)
            if (player.location.y < 9600 && !memorized && getQuestStage(player, Quests.DRAGON_SLAYER.questName) != 100) {
                sendMessage(player, "The door is securely locked.")
                return@on true
            }
            if (!memorized) {
                sendMessage(player, "You found a secret door.")
                sendMessage(player, "You remember where the secret door is for future reference.")
            }
            finishDiaryTask(player, DiaryType.KARAMJA, 1, 1)
            player.setAttribute(DragonSlayer.SECRET_DOOR, true)
            DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            return@on true
        }

        /*
         * Handles climbing the ladder from Melzar Maze basement to the ground floor.
         */

        on(Scenery.LADDER_1755, IntType.SCENERY, "climb-up") { player, node ->
            if (player.location.withinDistance(Location.create(2939, 9656, 0))) {
                ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location.create(2939, 3256, 0))
            } else ClimbActionHandler.climbLadder(player, node.asScenery(), "climb-up")
            return@on true
        }

        /*
         * Handles descending into Melzar Maze basement through the trapdoor.
         */

        on(Scenery.LADDER_2605, IntType.SCENERY, "climb-down") { player, _ ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_PICKUPFLOOR_827), Location.create(2933, 9640, 0))
            return@on true
        }

        /*
         * Handles climbing down the ladder from the first floor of Melzar Maze.
         */

        on(Scenery.LADDER_25045, IntType.SCENERY, "climb-down") { player, node ->
            if (player.location.getDistance(Location(2925, 3259, 1)) < 3) {
                ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location.create(2924, 3258, 0))
            } else ClimbActionHandler.climbLadder(player, node.asScenery(), "climb-down")
            return@on true
        }

        /*
         * Handles climbing the ladder to the second floor of Melzar Maze.
         */

        on(Scenery.LADDER_1747, IntType.SCENERY, "climb-up") { player, node ->
            if (player.location.getDistance(Location(2940, 3256, 1)) < 3) {
                ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location(2940, 3256, 2))
            } else ClimbActionHandler.climbLadder(player, node.asScenery(), "climb-up")
            return@on true
        }

        /*
         * Handles descending between the floors of Melzar Maze.
         */

        on(Scenery.LADDER_1746, IntType.SCENERY, "climb-down") { player, node ->
            when {
                player.location.getDistance(Location(2923, 3241, 1)) < 3 -> ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location.create(2923, 3241, 0))
                player.location.getDistance(Location(2932, 3245, 2)) < 3 -> ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location.create(2932, 3245, 1))
                else -> ClimbActionHandler.climbLadder(player, node.asScenery(), "climb-down")
            }
            return@on true
        }

        /*
         * Handles climbing the standard ladder within Melzar Maze.
         */

        on(Scenery.LADDER_25038, IntType.SCENERY, "climb-up") { player, node ->
            ClimbActionHandler.climbLadder(player, node.asScenery(), "climb-up")
            return@on true
        }

        /*
         * Handles interaction with the broken ladder in Melzar Maze.
         */

        on(Scenery.LADDER_1752, IntType.SCENERY, "climb-up") { player, _ ->
            sendMessage(player, "The ladder is broken, I can't climb it.")
            return@on true
        }

        /*
         * Handles interaction with the trapdoor that can only be opened from below.
         */

        on(Scenery.TRAPDOOR_25214, IntType.SCENERY, "open") { player, _ ->
            sendMessage(player, "The trapdoor can only be opened from below.")
            return@on true
        }

        /*
         * Defines locations from which maze doors can be opened without a key.
         */

        val freeLocations = setOf(
            Location(2931, 9640, 0),
            Location(2927, 9649, 0),
            Location(2924, 9654, 0),
            Location(2938, 3252, 0)
        )

        /*
         * Handles opening the locked maze door using the required key or a free passage.
         */

        on(Scenery.ORANGE_DOOR_2597, IntType.SCENERY, "open") { player, node ->
            if (player.location in freeLocations) {
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            } else if (removeItem(player, Items.KEY_1544)) {
                sendMessage(player, "The key disintegrates as it unlocks the door.")
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            } else sendMessage(player, "This door is securely locked.")
            return@on true
        }

        /*
         * Handles opening the exit doors from permitted locations within Melzar Maze.
         */

        on(intArrayOf(Scenery.EXIT_DOOR_32968, Scenery.EXIT_DOOR_2602), IntType.SCENERY, "open") { player, node ->
            if (player.location in freeLocations) DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
            else sendMessage(player, "The door is locked.")
            return@on true
        }

        /*
         * Handles interaction with the locked cell door.
         */

        on(Scenery.CELL_DOOR_40184, IntType.SCENERY, "open") { player, _ ->
            sendMessage(player, "It's locked tight.")
            return@on true
        }

        /*
         * Handles interaction with Wormbrain.
         * Adjusts the player's location based on their proximity to the NPC.
         */

        setDest(IntType.NPC, intArrayOf(NPCs.WORMBRAIN_745), "talk-to") { _, _ ->
            Location.create(3012, 3188, 0)
        }

        /*
         * Handles diary task.
         */

        on(Scenery.CLIMBING_ROPE_25213, IntType.SCENERY, "climb") { player, _ ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location(2834, 3258, 0))
            finishDiaryTask(player, DiaryType.KARAMJA, 1, 2)
            return@on true
        }

        /*
         * Handles entrance from crandor to elvarg dungeon.
         */

        on(Scenery.HOLE_25154, IntType.SCENERY, "enter") { player, _ ->
            ClimbActionHandler.climb(player, null, Location(2833, 9658, 0))
            return@on true
        }

        /*
         * Handles the quest NPC interaction (Dragon slayer).
         */

        on(NPCs.ELVARG_742, IntType.NPC, "attack") { player, node ->
            when {
                getQuestStage(player, Quests.DRAGON_SLAYER.questName) == 40 && inInventory(player, DragonSlayer.ELVARG_HEAD.id) -> {
                    sendMessage(player, "You have already slain the dragon. Now you just need to return to Oziach for your reward!")
                }
                getQuestStage(player, Quests.DRAGON_SLAYER.questName) > 40 -> {
                    sendMessage(player, "You have already slain Elvarg the dragon.")
                }
                else -> {
                    player.attack(node)
                    face(player, node, 3)
                }
            }
            return@on true
        }

        /*
         * Handles climbing over a wall to elvarg NPC.
         */

        on(Scenery.WALL_25161, IntType.SCENERY, "climb-over") { player, _ ->
            val start = player.location
            val entering = start.x == 2845
            if (!entering && start.x != 2847) return@on true

            if (entering) {
                val stage = getQuestStage(player, Quests.DRAGON_SLAYER.questName)
                when {
                    stage > 40 -> {
                        sendMessage(player, "You have already slain Elvarg the dragon.")
                        return@on true
                    }
                    stage == 40 && inInventory(player, DragonSlayer.ELVARG_HEAD.id) -> {
                        sendMessage(player, "You have already slain the dragon. Now you just need to return to Oziach for your reward!")
                        return@on true
                    }
                    stage != 40 -> {
                        sendMessage(player, "You have no reason to enter the dragon's lair yet.")
                        return@on true
                    }
                }
            }

            val destination = start.transform(if (entering) 2 else -2, 0, 0)
            forceMove(player, start, destination, 30, 90, null, Animations.MDAUGHTER_CLIMB_OVER_ROCKS_10573) {
                if (entering) {
                    RegionManager.getLocalNpcs(player).firstOrNull { it.id == NPCs.ELVARG_742 }
                        ?.properties?.combatPulse?.attack(player)
                }
            }
            return@on true
        }

        /*
         * Handles creating a crandor map from pieces.
         */

        val assembleMap: (Player, core.game.node.Node, core.game.node.Node) -> Boolean = map@{ player, _, _ ->
            if (!allInInventory(player, *mapPieces)) {
                sendMessage(player, "You don't have all the map pieces yet.")
                return@map true
            }
            if (!player.inventory.remove(*mapPieces.map { Item(it) }.toTypedArray())) return@map true

            sendItemDialogue(
                player,
                Items.CRANDOR_MAP_1538,
                "You put the three pieces together and assemble a map that shows the route through the reefs to Crandor."
            )
            addItem(player, Items.CRANDOR_MAP_1538, 1)
            return@map true
        }

        onUseWith(IntType.ITEM, Items.MAP_PART_1535, Items.MAP_PART_1536, Items.MAP_PART_1537, handler = assembleMap)
        onUseWith(IntType.ITEM, Items.MAP_PART_1536, Items.MAP_PART_1537, handler = assembleMap)

        /*
         * Handles interaction for each map pieces.
         */

        on(mapPieces, IntType.ITEM, "study") { player, node ->
            val dialogue = when (node.id) {
                Items.MAP_PART_1535 -> "This is a piece of map that you found in Melzar's Maze. You will need to join it to the other two map pieces before you can see the route to Crandor."
                Items.MAP_PART_1536 -> "This is a piece of map that you got from Wormbrain, the goblin thief. You will need to join it to the other two map pieces before you can see the route to Crandor."
                Items.MAP_PART_1537 -> "This is a piece of map that you found in a secret chest in the Dwarven Mine. You will need to join it to the other two map pieces before you can see the route to Crandor."
                else -> return@on false
            }
            sendItemDialogue(player, node.id, dialogue)
            return@on true
        }

        /*
         * Handles opening crandor map.
         */

        on(Items.CRANDOR_MAP_1538, IntType.ITEM, "study") { player, _ ->
            openInterface(player, Components.DRAGON_SLAYER_QIP_MAP_547)
            return@on true
        }

        /*
         * Handles repair the lady lumbridge gaping hole.
         */

        val repairShip: (Player) -> Boolean = repair@{ player ->
            if (!getAttribute(player, DragonSlayer.SHIP_BOUGHT, false)) {
                sendMessage(player, "You need to buy the ship first.")
                return@repair true
            }

            if (getVarbit(player, Vars.VARBIT_QUEST_DRAGON_SLAYER_SHIP_REPAIRED_1837) == 1 ||
                getAttribute(player, DragonSlayer.SHIP_PLANKS, 0) >= 3) {
                setVarbit(player, Vars.VARBIT_QUEST_DRAGON_SLAYER_SHIP_REPAIRED_1837, 1, true)
                sendMessage(player, "The ship has already been repaired.")
                return@repair true
            }
            val memorized = getAttribute(player, DragonSlayer.SECRET_DOOR, false)
            if (memorized) {
                sendDialogueLines(player,
                    "You don't need to mess about with broken ships now that you have",
                    "found the secret passage from Karamja."
                )
                return@repair true
            }

            when {
                !player.inventory.containsItem(DragonSlayer.NAILS) -> sendDialogue(
                    player,
                    "You need 30 steel nails to attach the plank with."
                )

                !player.inventory.containsItem(DragonSlayer.PLANK) -> sendDialogue(
                    player,
                    "You'll need to use wooden planks on this hole to patch it up."
                )

                !player.inventory.containsItem(DragonSlayer.HAMMER) -> sendDialogue(
                    player,
                    "You need a hammer to force the nails in with."
                )

                else -> {
                    if (!player.inventory.remove(DragonSlayer.NAILS, DragonSlayer.PLANK)) return@repair true
                    player.animate(Animation(Animations.HUMAN_POH_BUILD_3676))
                    val planks = getAttribute(player, DragonSlayer.SHIP_PLANKS, 0) + 1
                    player.setAttribute(DragonSlayer.SHIP_PLANKS, planks)

                    if (planks < 3) {
                        player.dialogueInterpreter.sendDialogue(
                            "You nail a plank over the hole, but you still need more planks to",
                            "close the hole completely."
                        )
                    } else {
                        setVarbit(player, Vars.VARBIT_QUEST_DRAGON_SLAYER_SHIP_REPAIRED_1837, 1, true)
                        player.dialogueInterpreter.sendDialogue(
                            "You nail a final plank over the hole. You have successfully patched",
                            "the hole in the ship."
                        )
                    }
                }
            }
            return@repair true
        }

        on(intArrayOf(2589, 25036), IntType.SCENERY, "repair", "fix") { player, _ -> repairShip(player) }
        onUseWith(IntType.SCENERY, DragonSlayer.PLANK.id, 2589, 25036) { player, _, _ -> repairShip(player) }

        /*
         * Handles opening the sealed entrance door.
         */

        onUseWith(IntType.SCENERY, DragonSlayer.magicDoorRequiredItemIds, Scenery.MAGIC_DOOR_25115) { player, used, _ ->
            if (getQuestStage(player, Quests.DRAGON_SLAYER.questName) < 20) {
                return@onUseWith true
            }
            if (getAttribute(player, DragonSlayer.doorItemKey(used.id), false)) {
                sendMessage(player, "You have already placed that item in the door.")
                return@onUseWith true
            }
            if (!removeItem(player, used.id)) {
                return@onUseWith true
            }
            sendMessage(player, "You put ${used.name.lowercase()} into the opening in the door.")
            player.setAttribute(DragonSlayer.doorItemKey(used.id), true)
            DragonSlayer.handleMagicDoor(player, false)
            return@onUseWith true
        }

        keyDoors.forEach { (doorId, keyItemId) ->
            on(doorId, IntType.SCENERY, "open") { player, node ->
                if (!removeItem(player, keyItemId)) {
                    sendMessage(player, "This door is securely locked.")
                } else {
                    sendMessage(player, "The key disintegrates as it unlocks the door.")
                    DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
                }
                return@on true
            }
        }

        on(Scenery.DOOR_2595, IntType.SCENERY, "open") { player, node ->
            val isFreePass = player.location == Location.create(2940, 3248, 0)

            if (isFreePass) {
                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
                return@on true
            }

            if (player.inventory.containsItem(DragonSlayer.MAZE_KEY)) {

                sendMessage(player, "You use the key and the door opens.")

                if (!player.musicPlayer.hasUnlocked(Music.MELZARS_MAZE_365)) {
                    player.musicPlayer.unlock(Music.MELZARS_MAZE_365)
                }

                DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
                return@on true
            }

            sendMessage(player, "This door is securely locked.")
            return@on true
        }

        /*
         * Handles search & close interaction with end melzar basement chest.
         */

        on(Scenery.CHEST_2603, IntType.SCENERY, "open") { player, node ->
            player.packetDispatch.sendMessage("You open the chest.")
            replaceScenery(node.asScenery(), Scenery.CHEST_2604, -1)
            playAudio(player, Sounds.CHEST_OPEN_52)
            return@on true
        }

        on(Scenery.CHEST_2604, IntType.SCENERY, "search") { player, _ ->
            if (getQuestStage(player, Quests.DRAGON_SLAYER.questName) == 20 &&
                !inInventory(player, DragonSlayer.MAZE_PIECE.id) &&
                !inBank(player, DragonSlayer.MAZE_PIECE.id) &&
                !inInventory(player, Items.CRANDOR_MAP_1538) &&
                !inBank(player, Items.CRANDOR_MAP_1538)) {
                if (!player.inventory.add(DragonSlayer.MAZE_PIECE))
                    GroundItemManager.create(DragonSlayer.MAZE_PIECE, player)
                player.dialogueInterpreter.sendItemMessage(
                    DragonSlayer.MAZE_PIECE.id, "You find a map piece in the chest."
                )
            } else {
                sendMessage(player, "You find nothing in the chest.")
            }
            return@on true
        }

        on(Scenery.CHEST_2604, IntType.SCENERY, "close") { player, node ->
            sendMessage(player, "You shut the chest.")
            replaceScenery(node.asScenery(), Scenery.CHEST_2603, -1)
            playAudio(player, Sounds.CHEST_CLOSE_51)
            return@on true
        }
    }

    companion object {
        val mapPieces = intArrayOf(Items.MAP_PART_1537, Items.MAP_PART_1536, Items.MAP_PART_1535)
        val keyDoors = mapOf(
            Scenery.GREEN_DOOR_2601     to Items.KEY_1548,
            Scenery.MAGENTA_DOOR_2600   to Items.KEY_1547,
            Scenery.BLUE_DOOR_2599      to Items.KEY_1546,
            Scenery.YELLOW_DOOR_2598    to Items.KEY_1545,
            // Orange has its own listener.
            Scenery.RED_DOOR_2596       to Items.KEY_1543,
        )
    }
}
