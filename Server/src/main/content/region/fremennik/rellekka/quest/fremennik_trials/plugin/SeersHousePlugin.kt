package content.region.fremennik.rellekka.quest.fremennik_trials.plugin

import content.data.GameAttributes
import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.global.action.ClimbActionHandler
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.*
import shared.consts.Scenery as Objects

/**
 * Handles interaction in Seers house for Fremennik trial quest.
 */
class SeersHousePlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles opening the west door.
         */

        on(WEST_DOOR, IntType.SCENERY, "open") { player, node ->
            val started = getAttribute(player, GameAttributes.QUEST_VIKING_PEER_START, false)
            val voted = getAttribute(player, GameAttributes.QUEST_VIKING_PEER_VOTE, false)
            val riddleProgress = getAttribute(player, GameAttributes.QUEST_VIKING_PEER_RIDDLE, 5)
            val riddleSolved = getAttribute(player, GameAttributes.QUEST_VIKING_PEER_RIDDLE_SOLVED, false)

            if (!started) {
                sendDialogue(player, "You should probably talk to the owner of this home.")
                return@on true
            }

            if (voted) {
                sendDialogue(player, "I don't need to go through that again.")
                return@on true
            }

            when {
                !riddleSolved && riddleProgress in 0..3 -> {
                    openDialogue(player, DoorRiddleDialogue(player))
                }
                riddleSolved -> {
                    val insideHouse = player.location == Location(2631, 3666, 0)
                    if (insideHouse || (player.inventory.isEmpty && player.equipment.isEmpty)) {
                        if (insideHouse) {
                            crossDoor(player, node.asScenery()) { clearPuzzleItems(player) }
                        } else {
                            DoorActionHandler.handleAutowalkDoor(player, node.asScenery())
                        }
                    } else {
                        findNPC(NPCs.VIKING_PEER_1288)?.let { openDialogue(player, it.id, it) }
                    }
                }
            }

            return@on true
        }

        /*
         * Handles opening the west door.
         */

        on(WEST_LADDER, IntType.SCENERY, "Climb-up") { player, _ ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location.create(2631, 3664, 2))
            return@on true
        }

        on(Objects.TRAPDOOR_4173, IntType.SCENERY, "climb-down") { player, node ->
            val destination = when (node.location) {
                WEST_TRAP_DOOR -> Location.create(2631, 3664, 0)
                EAST_TRAP_DOOR -> Location.create(2636, 3664, 0)
                else -> return@on false
            }
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), destination)
            return@on true
        }

        on(Objects.TRAPDOOR_4173, IntType.SCENERY, "close") { _, node ->
            replaceScenery(node.asScenery(), Objects.TRAPDOOR_4174, -1)
            return@on true
        }

        on(Objects.TRAPDOOR_4174, IntType.SCENERY, "open") { player, node ->
            replaceScenery(node.asScenery(), Objects.TRAPDOOR_4173, -1)
            sendMessage(player, "The trapdoor opens...")
            return@on true
        }

        /*
         * Handles climbing up the east ladder.
         */

        on(EAST_LADDER, IntType.SCENERY, "Climb-Up") { player, _ ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location.create(2636, 3664, 2))
            return@on true
        }

        /*
         * Handles searching the opened cupboard.
         */

        on(CUPBOARD_OPENED, IntType.SCENERY, "Search") { player, _ ->
            sendMessage(player, "You search the cupboard...")
            if (anyInInventory(player, *BUCKETS, FROZEN_BUCKET)) {
                sendMessage(player, "You find nothing of interest.")
            } else {
                if (!givePuzzleItem(player, EMPTY_BUCKET)) return@on true
                sendMessage(player, "You find a bucket with a number five painted on it.")
            }
            return@on true
        }

        /*
         * Handles opening the closed cupboard.
         */

        on(CUPBOARD_CLOSED, IntType.SCENERY, "Open") { player, node ->
            animate(player, Animations.HUMAN_OPENHIGHCUPBOARD_542)
            playAudio(player, Sounds.CUPBOARD_OPEN_58)
            replaceScenery(node.asScenery(), Objects.CUPBOARD_4178, -1)
            return@on true
        }

        /*
         * Handles shutting the opened cupboard.
         */

        on(CUPBOARD_OPENED, IntType.SCENERY, "Shut") { player, node ->
            animate(player, Animations.HUMAN_CLOSEHIGHCUPBOARD_541)
            playAudio(player, Sounds.CUPBOARD_CLOSE_57)
            replaceScenery(node.asScenery(), Objects.CUPBOARD_4177, -1)
            return@on true
        }

        /*
         * Handles opening the balance chest.
         */

        on(BALANCE_CHEST, IntType.SCENERY, "Open") { player, _ ->
            sendDialogue(player, "This chest is securely locked shut. There is some kind of balance attached to the lock, and a number four is painted just above it.")
            return@on true
        }

        /*
         * Handles searching the bookcase.
         */

        on(BOOKCASE, IntType.SCENERY, "Search") { player, _ ->
            sendMessage(player, "You search the bookcase...")
            if (inInventory(player, RED_HERRING, 1)) {
                sendMessage(player, "You find nothing of interest.")
            } else {
                if (!givePuzzleItem(player, RED_HERRING)) return@on true
                sendMessage(player, "Hidden behind some old books, you find a red herring.")
            }
            return@on true
        }

        /*
         * Handles searching the south boxes.
         */

        on(SOUTH_BOXES, IntType.SCENERY, "Search") { player, _ ->
            sendMessage(player, "You search the boxes...")

            when {
                !inInventory(player, BLUE_THREAD, 1) -> {
                    if (!givePuzzleItem(player, BLUE_THREAD)) return@on true
                    sendMessage(player, "You find some thread hidden inside.")
                }
                !inInventory(player, MAGNET, 1) && inInventory(player, BLUE_THREAD, 1) -> {
                    if (!givePuzzleItem(player, MAGNET)) return@on true
                    sendMessage(player, "You find a magnet hidden inside.")
                }
                else -> sendMessage(player, "You find nothing of interest.")
            }

            return@on true
        }

        /*
         * Handles opening the chest.
         */

        on(Objects.CHEST_4167, IntType.SCENERY, "Open") { player, node ->
            animate(player, Animations.HUMAN_OPENCHEST_536)
            playAudio(player, Sounds.CHEST_OPEN_52)
            replaceScenery(node.asScenery(), Objects.CHEST_4168, -1)
            return@on true
        }

        /*
         * Handles closing the chest.
         */

        on(Objects.CHEST_4168, IntType.SCENERY, "Close") { player, node ->
            animate(player, Animations.HUMAN_CLOSECHEST_535)
            playAudio(player, Sounds.CHEST_CLOSE_51)
            replaceScenery(node.asScenery(), Objects.CHEST_4167, -1)
            return@on true
        }

        /*
         * Handles searching the chest.
         */

        on(Objects.CHEST_4168, IntType.SCENERY, "Search") { player, _ ->
            sendMessage(player, "You search the chest...")
            if (anyInInventory(player, *JUGS, FROZEN_JUG)) {
                sendMessage(player, "You find nothing of interest.")
            } else {
                if (!givePuzzleItem(player, EMPTY_JUG)) return@on true
                sendMessage(player, "You find a jug with a number three painted on it")
            }
            return@on true
        }

        /*
         * Handles searching the east crates.
         */

        on(EAST_CRATES, IntType.SCENERY, "Search") { player, _ ->
            sendMessage(player, "You search the crates...")
            if (inInventory(player, PICK, 1)) {
                sendMessage(player, "You find nothing of interest.")
            } else {
                if (!givePuzzleItem(player, PICK)) return@on true
                sendMessage(player, "You find a small pick hidden inside.")
            }
            return@on true
        }

        /*
         * Handles searching the south crates.
         */

        on(SOUTH_CRATES, IntType.SCENERY, "Search") { player, _ ->
            sendMessage(player, "You search the crates...")
            if (inInventory(player, SHIP_TOY, 1)) {
                sendMessage(player, "You find nothing of interest.")
            } else {
                if (!givePuzzleItem(player, SHIP_TOY)) return@on true
                sendMessage(player, "You find a toy ship hidden inside")
            }
            return@on true
        }

        /*
         * Handles studying the bull's head.
         */

        on(BULLS_HEAD, IntType.SCENERY, "Study") { player, node ->
            if (!inInventory(player, WOODEN_DISK, 1)) {
                openDialogue(player, BullHeadDialogue(), node.asScenery())
            } else {
                sendMessage(player, "You find nothing of interest.")
            }
            return@on true
        }

        /*
         * Handles studying the bull's head.
         */

        on(UNICORN_HEAD, IntType.SCENERY, "Study") { player, node ->
            if (!inInventory(player, OLD_RED_DISK, 1)) {
                openDialogue(player, UnicornHeadDialogue(), node.asScenery())
            } else {
                sendMessage(player, "You find nothing of interest.")
            }
            return@on true
        }

        /*
         * Handles cooking the red herring on the cooking range.
         */

        onUseWith(IntType.SCENERY, RED_HERRING, COOKING_RANGE) { player, used, _ ->
            if(removeItem(player, used.id)) {
                playAudio(player, Sounds.FRY_2577)
                animate(player, Animations.HUMAN_POTTERYWHEEL_883)
                addItem(player, RED_GOOP)
                sendDialogue(player, "As you cook the herring on the stove, the colouring on it peels off separately as a red sticky goop...")
            }
            return@onUseWith true
        }

        /*
         * Handles coating the wooden disk with red goop.
         */

        onUseWith(IntType.ITEM, RED_GOOP, WOODEN_DISK) { player, used, with ->
            if (inInventory(player, used.id) && inInventory(player, with.id) &&
                removeItem(player, used.id) && removeItem(player, with.id)
            ) {
                addItem(player, RED_DISK)
                sendMessage(player, "You coat the wooden coin with the sticky red goop.")
            }
            return@onUseWith true
        }

        /*
         * Handles studying the mural.
         */

        on(MURAL, IntType.SCENERY, "Study") { player, _ ->
            sendMessage(player, "The mural feels like something is missing.")
            return@on true
        }

        on(Objects.ABSTRACT_MURAL_4180, IntType.SCENERY, "Study") { player, node ->
            sendMessage(player, node.asScenery().definition.examine)
            return@on true
        }

        /*
         * Handles filling buckets from the tap.
         */

        onUseWith(IntType.SCENERY, BUCKETS, TAP) { player, bucket, _ ->
            if (!inInventory(player, bucket.id)) return@onUseWith true
            when (bucket.id) {
                EMPTY_BUCKET,
                ONE_FIFTH_BUCKET,
                TWO_FIFTH_BUCKET,
                THREE_FIFTH_BUCKET,
                FOUR_FIFTH_BUCKET -> {
                    replaceSlot(player, player.inventory.getSlot(Item(bucket.id)), Item(FULL_BUCKET))
                    sendMessage(player, "You fill the bucket from the tap.")
                }
                FULL_BUCKET -> sendMessage(player, "The bucket is already full!")
                else -> sendMessage(player, "Nothing interesting happens.")
            }
            return@onUseWith true
        }

        /*
         * Handles filling jugs from the tap.
         */

        onUseWith(IntType.SCENERY, JUGS, TAP) { player, used, _ ->
            if (!inInventory(player, used.id)) return@onUseWith true
            when (used.id) {
                EMPTY_JUG, ONE_THIRD_JUG, TWO_THIRD_JUG -> {
                    replaceSlot(player, player.inventory.getSlot(Item(used.id)), Item(FULL_JUG))
                    sendMessage(player, "You fill the jug from the tap.")
                }
                FULL_JUG -> sendMessage(player, "The jug is already full!")
            }
            return@onUseWith true
        }

        /*
         * Handles emptying buckets into the drain.
         */

        onUseWith(IntType.SCENERY, BUCKETS, DRAIN) { player, used, _ ->
            if (!inInventory(player, used.id)) return@onUseWith true
            when (used.id) {
                EMPTY_BUCKET -> sendMessage(player, "The bucket is already empty!")
                ONE_FIFTH_BUCKET, TWO_FIFTH_BUCKET, THREE_FIFTH_BUCKET, FOUR_FIFTH_BUCKET, FULL_BUCKET -> {
                    replaceSlot(player, player.inventory.getSlot(Item(used.id)), Item(EMPTY_BUCKET))
                    sendMessage(player, "You empty the bucket down the drain.")
                }
            }
            return@onUseWith true
        }

        /*
         * Handles emptying jugs into the drain.
         */

        onUseWith(IntType.SCENERY, JUGS, DRAIN) { player, used, _ ->
            if (!inInventory(player, used.id)) return@onUseWith true
            when (used.id) {
                EMPTY_JUG -> sendMessage(player, "The jug is already empty!")
                ONE_THIRD_JUG, TWO_THIRD_JUG, FULL_JUG -> {
                    replaceSlot(player, player.inventory.getSlot(Item(used.id)), Item(EMPTY_JUG))
                    sendMessage(player, "You empty the jug down the drain.")
                }
            }
            return@onUseWith true
        }

        /*
         * Handles placing disks into the mural.
         */

        onUseWith(IntType.SCENERY, DISKS, MURAL) { player, disk, with ->
            val attr = when (disk.id) {
                RED_DISK, OLD_RED_DISK -> disk.id.toString()
                WOODEN_DISK -> {
                    sendMessage(player, "You put the wooden disk into the empty hole in the mural.")
                    sendMessage(player, "It is slightly too small, and falls back out.", 1)
                    // The disk falls straight back into the inventory.
                    return@onUseWith true
                }
                else -> return@onUseWith true
            }

            val otherAttr = if (disk.id == RED_DISK) OLD_RED_DISK.toString() else RED_DISK.toString()

            when {
                getAttribute(player, otherAttr, false) -> {
                    if (!removeItem(player, disk.id)) return@onUseWith true
                    removeAttributes(player, attr, otherAttr)
                    addItem(player, VASE_LID)
                    replaceScenery(with.asScenery(), Objects.ABSTRACT_MURAL_4180, 80)
                    sendMessage(player, "You put the red disk into the empty hole on the mural.")
                    sendMessage(player, "It is a perfect fit!")
                    sendMessage(player, "The center of the mural falls out!")
                }
                getAttribute(player, attr, false) -> {
                    sendMessage(player, "You already have a disk in that spot.")
                }
                else -> {
                    if (!removeItem(player, disk.id)) return@onUseWith true
                    sendMessage(player, "You put the red disk into the empty hole on the mural.")
                    sendMessage(player, "It's a perfect fit!")
                    setAttribute(player, attr, true)
                }
            }

            return@onUseWith true
        }

        /*
         * Handles placing buckets onto the balance chest.
         */

        onUseWith(IntType.SCENERY, BUCKETS, BALANCE_CHEST) { player, bucket, _ ->
            if (!inInventory(player, bucket.id)) return@onUseWith true
            animate(player, Animations.HUMAN_POTTERYWHEEL_883)
            sendMessage(player, "You place the bucket on the scale.")

            when (bucket.id) {
                EMPTY_BUCKET, ONE_FIFTH_BUCKET, TWO_FIFTH_BUCKET, THREE_FIFTH_BUCKET ->
                    sendMessage(player, "It is too light to balance it properly.")

                FOUR_FIFTH_BUCKET -> {
                    sendMessage(player, "It is a perfect counterweight and balances precisely.")
                    sendMessage(player, "You take a strange looking vase out of the chest.")
                    replaceSlot(player, player.inventory.getSlot(Item(bucket.id)), Item(VASE))
                }

                FULL_BUCKET ->
                    sendMessage(player, "It is too heavy to balance it properly.")
            }

            return@onUseWith true
        }

        /*
         * Handles placing jugs onto the balance chest.
         */

        onUseWith(IntType.SCENERY, JUGS, BALANCE_CHEST) { player, _, _ ->
            animate(player, Animations.HUMAN_POTTERYWHEEL_883)
            sendMessage(player, "You place the jug on the scale.")
            sendMessage(player, "It is too light to balance it properly.")
            return@onUseWith true
        }

        /*
         * Handles placing buckets on the frozen table.
         */

        onUseWith(IntType.SCENERY, BUCKETS, FROZEN_TABLE) { player, used, _ ->
            if (!inInventory(player, used.id)) return@onUseWith true
            when (used.id) {
                EMPTY_BUCKET -> sendMessage(player, "Your empty bucket gets very cold on the icy table.")
                FULL_BUCKET -> {
                    animate(player, Animations.HUMAN_POTTERYWHEEL_883)
                    replaceSlot(player, player.inventory.getSlot(Item(FULL_BUCKET)), Item(FROZEN_BUCKET))
                    sendMessage(player, "They icy table immediately freezes the water in your bucket.")
                }
            }
            return@onUseWith true
        }

        /*
         * Handles placing jugs on the frozen table.
         */

        onUseWith(IntType.SCENERY, JUGS, FROZEN_TABLE) { player, used, _ ->
            if (!inInventory(player, used.id)) return@onUseWith true
            when (used.id) {
                EMPTY_JUG -> sendMessage(player, "Your empty jug gets very cold on the icy table.")
                FULL_JUG -> {
                    animate(player, Animations.HUMAN_POTTERYWHEEL_883)
                    replaceSlot(player, player.inventory.getSlot(Item(FULL_JUG)), Item(FROZEN_JUG))
                    sendMessage(player, "The icy table immediately freezes the water in your jug.")
                }
            }
            return@onUseWith true
        }

        /*
         * Handles pouring buckets contents into a jugs.
         */

        onUseWith(IntType.ITEM, BUCKETS, *JUGS) { player, used, with ->
            when (used.id) {
                ONE_FIFTH_BUCKET -> when (with.id) {
                    EMPTY_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_FIFTH_BUCKET)), Item(EMPTY_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(EMPTY_JUG)), Item(ONE_THIRD_JUG))
                        sendMessage(player, "You empty the bucket into the jug.")
                    }
                    ONE_THIRD_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_FIFTH_BUCKET)), Item(EMPTY_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_THIRD_JUG)), Item(TWO_THIRD_JUG))
                        sendMessage(player, "You empty the bucket into the jug.")
                    }
                    TWO_THIRD_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_FIFTH_BUCKET)), Item(EMPTY_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_THIRD_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    FULL_JUG -> sendMessage(player, "The jug is already full!")
                }
                TWO_FIFTH_BUCKET -> when (with.id) {
                    EMPTY_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_FIFTH_BUCKET)), Item(EMPTY_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(EMPTY_JUG)), Item(TWO_THIRD_JUG))
                        sendMessage(player, "You empty the bucket into the jug")
                    }
                    ONE_THIRD_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_FIFTH_BUCKET)), Item(EMPTY_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_THIRD_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    TWO_THIRD_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_FIFTH_BUCKET)), Item(ONE_FIFTH_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_THIRD_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    FULL_JUG -> sendMessage(player, "The jug is already full!")
                }
                THREE_FIFTH_BUCKET -> when (with.id) {
                    EMPTY_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(THREE_FIFTH_BUCKET)), Item(EMPTY_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(EMPTY_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    ONE_THIRD_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(THREE_FIFTH_BUCKET)), Item(ONE_FIFTH_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_THIRD_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    TWO_THIRD_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(THREE_FIFTH_BUCKET)), Item(TWO_FIFTH_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_THIRD_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    FULL_JUG -> sendMessage(player, "The jug is already full!")
                }
                FOUR_FIFTH_BUCKET -> when (with.id) {
                    EMPTY_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FOUR_FIFTH_BUCKET)), Item(ONE_FIFTH_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(EMPTY_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    ONE_THIRD_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FOUR_FIFTH_BUCKET)), Item(TWO_FIFTH_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_THIRD_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    TWO_THIRD_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FOUR_FIFTH_BUCKET)), Item(THREE_FIFTH_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_THIRD_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    FULL_JUG -> sendMessage(player, "The jug is already full!")
                }
                FULL_BUCKET -> when (with.id) {
                    EMPTY_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FULL_BUCKET)), Item(TWO_FIFTH_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(EMPTY_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    ONE_THIRD_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FULL_BUCKET)), Item(THREE_FIFTH_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_THIRD_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    TWO_THIRD_JUG -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FULL_BUCKET)), Item(FOUR_FIFTH_BUCKET))
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_THIRD_JUG)), Item(FULL_JUG))
                        sendMessage(player, "You fill the jug to the brim.")
                    }
                    FULL_JUG -> sendMessage(player, "The jug is already full!")
                }
            }
            return@onUseWith true
        }

        /*
         * Handles pouring jug contents into a buckets.
         */

        onUseWith(IntType.ITEM, JUGS, *BUCKETS) { player, used, with ->
            when (used.id) {
                ONE_THIRD_JUG -> when (with.id) {
                    EMPTY_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_THIRD_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(EMPTY_BUCKET)), Item(ONE_FIFTH_BUCKET))
                        sendMessage(player, "You empty the jug into the bucket.")
                    }
                    ONE_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_THIRD_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_FIFTH_BUCKET)), Item(TWO_FIFTH_BUCKET))
                        sendMessage(player, "You empty the jug into the bucket.")
                    }
                    TWO_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_THIRD_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_FIFTH_BUCKET)), Item(THREE_FIFTH_BUCKET))
                        sendMessage(player, "You empty the jug into the bucket.")
                    }
                    THREE_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_THIRD_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(THREE_FIFTH_BUCKET)), Item(FOUR_FIFTH_BUCKET))
                        sendMessage(player, "You empty the jug into the bucket.")
                    }
                    FOUR_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_THIRD_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(FOUR_FIFTH_BUCKET)), Item(FULL_BUCKET))
                        sendMessage(player, "You fill the bucket to the brim.")
                    }
                    FULL_BUCKET -> sendMessage(player, "The bucket is already full!")
                }
                TWO_THIRD_JUG -> when (with.id) {
                    EMPTY_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_THIRD_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(EMPTY_BUCKET)), Item(TWO_FIFTH_BUCKET))
                        sendMessage(player, "You empty the jug into the bucket.")
                    }
                    ONE_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_THIRD_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_FIFTH_BUCKET)), Item(THREE_FIFTH_BUCKET))
                        sendMessage(player, "You empty the jug into the bucket.")
                    }
                    TWO_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_THIRD_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_FIFTH_BUCKET)), Item(FOUR_FIFTH_BUCKET))
                        sendMessage(player, "You empty the jug into the bucket.")
                    }
                    THREE_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_THIRD_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(THREE_FIFTH_BUCKET)), Item(FULL_BUCKET))
                        sendMessage(player, "You fill the bucket to the brim.")
                    }
                    FOUR_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_THIRD_JUG)), Item(ONE_THIRD_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(FOUR_FIFTH_BUCKET)), Item(FULL_BUCKET))
                        sendMessage(player, "You fill the bucket to the brim.")
                    }
                    FULL_BUCKET -> sendMessage(player, "The bucket is already full!")
                }
                FULL_JUG -> when (with.id) {
                    EMPTY_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FULL_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(EMPTY_BUCKET)), Item(THREE_FIFTH_BUCKET))
                        sendMessage(player, "You empty the jug into the bucket.")
                    }
                    ONE_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FULL_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(ONE_FIFTH_BUCKET)), Item(FOUR_FIFTH_BUCKET))
                        sendMessage(player, "You empty the jug into the bucket.")
                    }
                    TWO_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FULL_JUG)), Item(EMPTY_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(TWO_FIFTH_BUCKET)), Item(FULL_BUCKET))
                        sendMessage(player, "You fill the bucket to the brim.")
                    }
                    THREE_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FULL_JUG)), Item(ONE_THIRD_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(THREE_FIFTH_BUCKET)), Item(FULL_BUCKET))
                        sendMessage(player, "You fill the bucket to the brim.")
                    }
                    FOUR_FIFTH_BUCKET -> {
                        replaceSlot(player, player.inventory.getSlot(Item(FULL_JUG)), Item(TWO_THIRD_JUG))
                        replaceSlot(player, player.inventory.getSlot(Item(FOUR_FIFTH_BUCKET)), Item(FULL_BUCKET))
                        sendMessage(player, "You fill the bucket to the brim.")
                    }
                    FULL_BUCKET -> sendMessage(player, "The bucket is already full!")
                }
            }
            return@onUseWith true
        }

        /*
         * Handles shaking the vase.
         */

        on(VASE, IntType.ITEM, "Shake") { player, _ ->
            sendDialogue(player, "You shake the strangely shaped Vase. From the sound of it there is something metallic inside, but the neck of th vase is too narrow for it to come out.")
            return@on true
        }

        /*
         * Handles using a pick on the vase.
         */

        onUseWith(IntType.ITEM, PICK, VASE) { player, _, _ ->
            sendMessage(player, "The pick wouldn't be strong enough to break the vase open.")
            return@onUseWith true
        }

        /*
         * Handles using a pick on the vase.
         */

        onUseWith(IntType.ITEM, MAGNET, VASE) { player, _, _ ->
            sendMessage(player, "You use the magnet on the vase. The metallic object inside moves.")
            sendMessage(player, "The neck of the vase is too thin for thee object to come out of the vase.")
            return@onUseWith true
        }

        /*
         * Handles filling the vase with water from the tap.
         */

        onUseWith(IntType.SCENERY, VASE, TAP) { player, used, _ ->
            if (!inInventory(player, used.id)) return@onUseWith true
            replaceSlot(player, player.inventory.getSlot(Item(used.id)), Item(FULL_VASE))
            sendMessage(player, "You fill the strange looking vase with water.")
            return@onUseWith true
        }

        /*
         * Handles pouring a jug into the vase.
         */

        onUseWith(IntType.ITEM, FULL_JUG, VASE) { player, used, with ->
            replaceSlot(player, player.inventory.getSlot(Item(used.id)), Item(EMPTY_JUG))
            replaceSlot(player, player.inventory.getSlot(Item(with.id)), Item(FULL_VASE))
            sendMessage(player, "You fill the vase with water.")
            return@onUseWith true
        }

        /*
         * Handles shaking a full vase.
         */

        on(FULL_VASE, IntType.ITEM, "Shake") { player, _ ->
            sendDialogue(player, "You shake the strangely shaped vase. The water inside it sloshes a little. Some spills out of the neck of the vase.")
            return@on true
        }

        /*
         * Handles shaking a full vase.
         */

        onUseWith(IntType.ITEM, VASE, VASE_LID) { player, used, with ->
            if(removeItem(player, with.asItem())) {
                replaceSlot(player, player.inventory.getSlot(Item(used.id)), Item(SEALED_EMPTY_VASE))
                sendMessage(player, "You screw the lid on tightly.")
            }
            return@onUseWith true
        }

        /*
         * Handles sealing an empty vase with the lid.
         */

        onUseWith(IntType.ITEM, FULL_VASE, VASE_LID) { player, used, with ->
            if(removeItem(player, with.asItem())) {
                replaceSlot(player, player.inventory.getSlot(Item(used.id)), Item(SEALED_FULL_VASE))
                sendMessage(player, "You screw the lid on tightly.")
            }
            return@onUseWith true
        }

        /*
         * Handles removing the lid from an empty sealed vase.
         */

        on(SEALED_EMPTY_VASE, IntType.ITEM, "Remove-lid") { player, node ->
            if (!hasSpaceFor(player, VASE_LID)) {
                sendMessage(player, "You don't have enough inventory space.")
                return@on true
            }
            replaceSlot(player, player.inventory.getSlot(Item(node.id)), Item(VASE))
            addItem(player, VASE_LID)
            sendMessage(player, "You unscrew the lid from the vase.")
            return@on true
        }

        /*
         * Handles removing the lid from a full sealed vase.
         */

        on(SEALED_FULL_VASE, IntType.ITEM, "Remove-lid") { player, node ->
            if (!hasSpaceFor(player, VASE_LID)) {
                sendMessage(player, "You don't have enough inventory space.")
                return@on true
            }
            replaceSlot(player, player.inventory.getSlot(Item(node.id)), Item(FULL_VASE))
            addItem(player, VASE_LID)
            sendMessage(player, "You unscrew the lid from the vase.")
            return@on true
        }

        /*
         * Handles freezing the water inside a vase using the frozen table.
         */

        onUseWith(IntType.SCENERY, FULL_VASE, FROZEN_TABLE) { player, used, _ ->
            if(removeItem(player, used.asItem())) {
                addItem(player, FROZEN_VASE)
                sendMessage(player, "The icy table immediately freezes the water in your vase.")
            }
            return@onUseWith true
        }

        /*
         * Handles freezing a sealed full vase until it shatters, revealing an icy key.
         */

        onUseWith(IntType.SCENERY, SEALED_FULL_VASE, FROZEN_TABLE) { player, used, _ ->
            if(removeItem(player, used.asItem())) {
                addItem(player, FROZEN_KEY)
                sendMessage(player, "The water expands as it freezes, and shatters the vase.")
                sendMessage(player, "You are left with a key encased in ice.")
            }
            return@onUseWith true
        }

        /*
         * Handles melting a frozen bucket on the cooking range.
         */

        onUseWith(IntType.SCENERY, FROZEN_BUCKET, COOKING_RANGE) { player, used, _ ->
            if(removeItem(player, used.asItem())) {
                animate(player, Animations.HUMAN_POTTERYWHEEL_883)
                playAudio(player, Sounds.FRY_2577)
                addItem(player, EMPTY_BUCKET)
                sendMessage(player, "You place the frozen bucket on the range. The ice turns to steam.")
            }
            return@onUseWith true
        }

        /*
         * Handles melting a frozen jug on the cooking range.
         */

        onUseWith(IntType.SCENERY, FROZEN_JUG, COOKING_RANGE) { player, used, _ ->
            if(removeItem(player, used.asItem())) {
                animate(player, Animations.HUMAN_POTTERYWHEEL_883)
                playAudio(player, Sounds.FRY_2577)
                addItem(player, EMPTY_JUG)
                sendMessage(player, "You place the frozen jug on the range. The ice turns to steam.")
            }
            return@onUseWith true
        }

        /*
         * Handles melting a frozen vase on the cooking range.
         */

        onUseWith(IntType.SCENERY, FROZEN_VASE, COOKING_RANGE) { player, used, _ ->
            if(removeItem(player, used.asItem())) {
                animate(player, Animations.HUMAN_POTTERYWHEEL_883)
                playAudio(player, Sounds.FRY_2577)
                addItem(player, VASE)
                sendMessage(player, "You place the frozen vase on the range. The ice turns into steam.")
            }
            return@onUseWith true
        }

        /*
         * Handles melting the ice around a key.
         */

        onUseWith(IntType.SCENERY, FROZEN_KEY, COOKING_RANGE) { player, used, _ ->
            if(removeItem(player, used.asItem())) {
                animate(player, Animations.HUMAN_POTTERYWHEEL_883)
                playAudio(player, Sounds.FRY_2577)
                addItem(player, SEERS_KEY)
                sendMessage(player, "The heat of the range melts the ice around the key.")
            }
            return@onUseWith true
        }

        /*
         * Handles opening the east door after obtaining the Seer's Key.
         */

        on(EAST_DOOR, IntType.SCENERY, "Open") { player, node ->
            exitHouse(player, node.asScenery())
            return@on true
        }

        onUseWith(IntType.SCENERY, SEERS_KEY, EAST_DOOR) { player, _, with ->
            exitHouse(player, with.asScenery())
            return@onUseWith true
        }
    }

    private fun crossDoor(player: Player, door: Scenery, onArrival: () -> Unit) {
        val second = DoorActionHandler.getSecondDoor(door)
        DoorActionHandler.handleAutowalkDoor(
            player, door, DoorActionHandler.getEndLocation(player, door), second, door.id, second?.id ?: -1, onArrival
        )
    }

    private fun exitHouse(player: Player, door: Scenery) {
        if (!getAttribute(player, GameAttributes.QUEST_VIKING_PEER_START, false) ||
            getAttribute(player, GameAttributes.QUEST_VIKING_PEER_VOTE, false) ||
            !inInventory(player, SEERS_KEY)
        ) {
            sendMessage(player, "This door is locked tightly shut.")
            return
        }
        crossDoor(player, door) {
            if (getAttribute(player, GameAttributes.QUEST_VIKING_PEER_VOTE, false) ||
                !removeItem(player, SEERS_KEY)
            ) return@crossDoor
            clearPuzzleItems(player)
            sendMessage(player, "You unlock the door with your key.")
            sendNPCDialogueLines(player, NPCs.VIKING_PEER_1288, Chathead.EXTREMELY_SHOCKED, false, "Incredible! To have solved my puzzle so quickly! I have", "no choice but to vote in your favour!")
            addItem(player, Items.HERRING_347)
            setAttribute(player, GameAttributes.QUEST_VIKING_PEER_VOTE, true)
            setAttribute(player, GameAttributes.QUEST_VIKING_VOTES, FremennikTrials.voteCount(player))
        }
    }

    private fun clearPuzzleItems(player: Player) {
        for (id in PUZZLE_ITEMS) {
            if (inInventory(player, id)) removeAll(player, id)
        }
        removeAttributes(player, RED_DISK.toString(), OLD_RED_DISK.toString())
    }

    companion object {
        // Scenery location.
        private val WEST_TRAP_DOOR = Location.create(2631, 3663, 2)
        private val EAST_TRAP_DOOR = Location.create(2636, 3663, 2)

        // Scenery.
        private const val WEST_DOOR = Objects.DOOR_4165
        private const val EAST_DOOR = Objects.DOOR_4166
        private const val WEST_LADDER = Objects.LADDER_4163
        private const val EAST_LADDER = Objects.LADDER_4164
        private const val TAP = Objects.TAP_4176
        private const val COOKING_RANGE = Objects.COOKING_RANGE_4172
        private const val DRAIN = Objects.DRAIN_4175
        private const val CUPBOARD_CLOSED = Objects.CUPBOARD_4177
        private const val CUPBOARD_OPENED = Objects.CUPBOARD_4178
        private const val BALANCE_CHEST = Objects.CHEST_4170
        private const val UNICORN_HEAD = Objects.UNICORNS_HEAD_4181
        private const val SOUTH_BOXES = Objects.BOXES_4183
        private const val SOUTH_CRATES = Objects.CRATE_4186
        private const val EAST_CRATES = Objects.CRATE_4185
        private const val FROZEN_TABLE = Objects.FROZEN_TABLE_4169
        private const val BOOKCASE = Objects.BOOKCASE_4171
        private const val BULLS_HEAD = Objects.BULLS_HEAD_4182
        private const val MURAL = Objects.ABSTRACT_MURAL_4179

        // Items.
        private const val OLD_RED_DISK = Items.OLD_RED_DISK_9947
        private const val WOODEN_DISK = Items.WOODEN_DISK_3744
        private const val RED_HERRING = Items.RED_HERRING_3742
        private const val BLUE_THREAD = Items.THREAD_3719
        private const val PICK = Items.PICK_3720
        private const val SHIP_TOY = Items.SHIP_TOY_3721
        private const val MAGNET = Items.MAGNET_3718
        private const val RED_GOOP = Items.STICKY_RED_GOOP_3746
        private const val RED_DISK = Items.RED_DISK_3743
        private const val VASE_LID = Items.VASE_LID_3737
        private const val VASE = Items.VASE_3734
        private const val FULL_VASE = Items.VASE_OF_WATER_3735
        private const val FROZEN_VASE = Items.FROZEN_VASE_3736
        private const val SEALED_EMPTY_VASE = Items.SEALED_VASE_3738
        private const val SEALED_FULL_VASE = Items.SEALED_VASE_3739
        private const val FROZEN_KEY = Items.FROZEN_KEY_3741
        private const val SEERS_KEY = Items.SEERS_KEY_3745
        private const val EMPTY_BUCKET = Items.EMPTY_BUCKET_3727
        private const val ONE_FIFTH_BUCKET = Items.OBJ_1_5THS_FULL_BUCKET_3726
        private const val TWO_FIFTH_BUCKET = Items.OBJ_2_5THS_FULL_BUCKET_3725
        private const val THREE_FIFTH_BUCKET = Items.OBJ_3_5THS_FULL_BUCKET_3724
        private const val FOUR_FIFTH_BUCKET = Items.OBJ_4_5THS_FULL_BUCKET_3723
        private const val FULL_BUCKET = Items.FULL_BUCKET_3722
        private const val FROZEN_BUCKET = Items.FROZEN_BUCKET_3728
        private const val EMPTY_JUG = Items.EMPTY_JUG_3732
        private const val ONE_THIRD_JUG = Items.OBJ_1_3RDS_FULL_JUG_3731
        private const val TWO_THIRD_JUG = Items.OBJ_2_3RDS_FULL_JUG_3730
        private const val FULL_JUG = Items.FULL_JUG_3729
        private const val FROZEN_JUG = Items.FROZEN_JUG_3733

        // Arrays.
        private val JUGS = intArrayOf(Items.EMPTY_JUG_3732, Items.OBJ_1_3RDS_FULL_JUG_3731, Items.OBJ_2_3RDS_FULL_JUG_3730, Items.FULL_JUG_3729)
        private val BUCKETS = intArrayOf(Items.EMPTY_BUCKET_3727, Items.OBJ_1_5THS_FULL_BUCKET_3726, Items.OBJ_2_5THS_FULL_BUCKET_3725, Items.OBJ_3_5THS_FULL_BUCKET_3724, Items.OBJ_4_5THS_FULL_BUCKET_3723, Items.FULL_BUCKET_3722)
        private val DISKS = intArrayOf(Items.OLD_RED_DISK_9947, Items.RED_DISK_3743, WOODEN_DISK)
        private val PUZZLE_ITEMS = intArrayOf(
            *BUCKETS, *JUGS, *DISKS, FROZEN_BUCKET, FROZEN_JUG, RED_HERRING, BLUE_THREAD, PICK, SHIP_TOY,
            MAGNET, RED_GOOP, VASE_LID, VASE, FULL_VASE, FROZEN_VASE, SEALED_EMPTY_VASE, SEALED_FULL_VASE,
            FROZEN_KEY, SEERS_KEY
        )

        private fun givePuzzleItem(player: Player, id: Int): Boolean {
            if (addItem(player, id)) return true
            sendMessage(player, "You don't have enough inventory space.")
            return false
        }

    }

    private class BullHeadDialogue : DialogueFile() {
        override fun handle(componentID: Int, buttonID: Int) {
            when (stage) {
                0 -> sendDialogueLines(player!!, "You notice there is something unusual about the right eye of this", "bulls' head...").also { stage++ }
                1 -> sendDialogueLines(player!!, "It is not an eye at all, but some kind of disk made of wood. You", "take it from the head.").also { stage++ }
                2 -> {
                    end()
                    givePuzzleItem(player!!, WOODEN_DISK)
                }
            }
        }
    }

    private class UnicornHeadDialogue : DialogueFile() {
        override fun handle(componentID: Int, buttonID: Int) {
            when (stage) {
                0 -> sendDialogueLines(player!!, "You notice there is something unusual about the left eye of this", "unicorn head...").also { stage++ }
                1 -> sendDialogueLines(player!!, "It is not an eye at all, but some kind of red coloured disk. You take it", "from the head.").also { stage++ }
                2 -> {
                    end()
                    givePuzzleItem(player!!, OLD_RED_DISK)
                }
            }
        }
    }

    private class DoorRiddleDialogue(player: Player) : DialogueFile() {

        private data class Riddle(val lines: List<String>)

        private val riddles = listOf(
            Riddle(listOf(
                "My first is in the well, but not at sea.",
                "My second in 'I', but not in 'me'.",
                "My third is in flies, but insects not found.",
                "My last is in earth, but not in the ground.",
                "My whole when stolen from you, caused you death.",
                "What am I?"
            )),
            Riddle(listOf(
                "My first is in mage, but not in wizard.",
                "My second in goblin, and also in lizard.",
                "My third is in night, but not in the day.",
                "My last is in fields, but not in the hay.",
                "My whole is the most powerful tool you will ever possess.",
                "What am I?"
            )),
            Riddle(listOf(
                "My first is in water, and also in tea.",
                "My second in fish, but not in the sea.",
                "My third in mountains, but not underground.",
                "My last is in strike, but not in pound.",
                "My whole crushes mountains, drains rivers, and destroys civilisations.",
                "All that live fear my passing.",
                "What am I?"
            )),
            Riddle(listOf(
                "My first is in wizard, but not in a mage.",
                "My second in jail, but not in a cage.",
                "My third is in anger, but not in a rage.",
                "My last in a drawing, but not on a page.",
                "My whole helps to make bread, let birds fly and boats sail.",
                "What am I?"
            ))
        )

        private val playerRef = player

        private val riddle: Riddle
            get() = riddles[getAttribute(playerRef, GameAttributes.QUEST_VIKING_PEER_RIDDLE, 0).coerceIn(0, riddles.lastIndex)]

        private var initStage = true

        override fun handle(componentID: Int, buttonID: Int) {
            if (initStage) {
                stage = 1
                initStage = false
            }

            when (stage) {
                1 -> {
                    sendDialogue(playerRef, "There is a combination lock on this door. Above the lock you can see that there is a metal plaque with a riddle on it.")
                    stage = 5
                }
                5 -> {
                    options("Read the riddle", "Solve the riddle", "Forget it")
                    stage = 10
                }
                10 -> when (buttonID) {
                    1 -> {
                        showRiddle()
                        stage = 20
                    }
                    2 -> {
                        end()
                        openInterface(playerRef, Components.SEER_COMBOLOCK_298)
                    }
                    3 -> end()
                }
                20 -> {
                    val endLines = riddle.lines.drop(4)
                    dialogue(*endLines.toTypedArray())
                    stage = 1000
                }
                1000 -> {
                    end()
                    openInterface(playerRef, Components.SEER_COMBOLOCK_298)
                }
            }
        }

        private fun showRiddle() {
            dialogue(*riddle.lines.take(4).toTypedArray())
        }
    }
}