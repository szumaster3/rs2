package content.region.misthalin.silvarea.quest.priest_in_peril.plugin

import content.data.Quests

import content.data.GameAttributes
import content.region.misthalin.silvarea.quest.priest_in_peril.dialogue.MysteriousVoiceDialogue
import core.api.*
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.link.TeleportManager
import core.game.node.item.Item
import core.game.node.scenery.Constructed
import core.game.node.scenery.SceneryBuilder
import core.game.world.map.Location
import shared.consts.*

/**
 * @author 'Vexia (original PriestInPerilOptionPlugin)
 * @author Byte (original PriestInPerilUseListener)
 */
class PriestInPerilPlugin: InteractionListener {

    companion object {
        const val MONUMENT_INTERFACE = Components.PRIESTPERIL_GRAVEMONUMENT_272
        val mausoleumMonumentIds = intArrayOf(
            Scenery.MONUMENT_3496,
            Scenery.MONUMENT_3498,
            Scenery.MONUMENT_3495,
            Scenery.MONUMENT_3497,
            Scenery.MONUMENT_3494,
            Scenery.MONUMENT_3493,
            Scenery.MONUMENT_3499,
        )
    }

    override fun defineListeners() {
        on(Scenery.GATE_3444, IntType.SCENERY, "open") { player, node ->
            if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) <= 13) {
                player.dialogueInterpreter.sendDialogues(
                    player,
                    Chathead.THINKING,
                    "Hmmm... from the looks of things, it seems as though",
                    "somebody has been trying to force this door open. It's",
                    "still securely locked however."
                )
                return@on true
            }
            DoorActionHandler.handleDoor(player, node.asScenery())
            return@on true
        }

        /*
         * Handles Paterdomus Temple doors interactions.
         */

        listOf(Scenery.LARGE_DOOR_30707, Scenery.LARGE_DOOR_30708).forEach { id ->
            on(id, IntType.SCENERY, "open", "knock-at") { player, node ->
                val option = getUsedOption(player)
                val questStage = getQuestStage(player, Quests.PRIEST_IN_PERIL.questName)

                if (option == "knock-at") {

                    if (player.location.x == 3407) {
                        sendMessage(player, "You'd feel pretty strange knocking on the door from inside the building.")
                        return@on true
                    }

                    if (questStage in 10..13) {
                        openDialogue(player, MysteriousVoiceDialogue(node.asScenery()))
                    } else {
                        sendMessages(player, "You knock at the door...", "...but nothing interesting happens.")
                    }

                    return@on true
                }

                if (option == "open") {
                    if (questStage < 13 && player.location.x != 3407) {
                        sendMessage(player, "This door is securely locked from inside.")
                    } else {
                        DoorActionHandler.handleDoor(player, node.asScenery())
                    }
                }

                return@on true
            }
        }

        val monumentData = mapOf(
            Scenery.MONUMENT_3496 to (Items.GOLDEN_HAMMER_2949 to Items.HAMMER_2347),
            Scenery.MONUMENT_3498 to (Items.GOLDEN_NEEDLE_2951 to Items.NEEDLE_1733),
            Scenery.MONUMENT_3495 to (Items.GOLDEN_POT_2948 to Items.EMPTY_POT_1931),
            Scenery.MONUMENT_3497 to (Items.GOLDEN_FEATHER_2950 to Items.FEATHER_314),
            Scenery.MONUMENT_3494 to (Items.GOLDEN_CANDLE_2947 to Items.CANDLE_36),
            Scenery.MONUMENT_3499 to (Items.IRON_KEY_2945 to Items.GOLDEN_KEY_2944),
            Scenery.MONUMENT_3493 to (Items.GOLDEN_TINDERBOX_2946 to Items.TINDERBOX_590)
        )

        /*
         * Handles sending items on the interface upon interaction.
         */

        on(mausoleumMonumentIds, IntType.SCENERY, "study", "take-from") { player, node ->
            val option = getUsedOption(player)
            val data = monumentData[node.id] ?: return@on false
            val (goldItem, default) = data
            val hasReplaced = "${GameAttributes.QUEST_PRIEST_IN_PERIL}:$goldItem"

            if (option == "take-from") {
                impact(player, 2, ImpactHandler.HitsplatType.NORMAL)
                sendMessage(player, "A holy power prevents you stealing from the monument!")
                return@on true
            }

            openInterface(player, MONUMENT_INTERFACE)
            val item = if (!getAttribute(player, hasReplaced, false)) goldItem else default

            sendItemZoomOnInterface(
                player = player,
                iface = MONUMENT_INTERFACE,
                child = 4,
                item = item,
                zoom = if (node.id == 3493) 320 else 512
            )

            sendAngleOnInterface(
                player = player,
                iface = MONUMENT_INTERFACE,
                child = 4,
                zoom = if (node.id == 3493) 320 else 512,
                pitch = if (node.id in 3495..3498) 128 else 256,
                yaw = 0
            )
            return@on true
        }

        /*
         * Handle item swapping.
         */
        monumentData.forEach { (sceneryId, items) ->
            val (goldItem, default) = items
            val hasReplaced = "${GameAttributes.QUEST_PRIEST_IN_PERIL}:$goldItem"

            onUseWith(IntType.SCENERY, default, sceneryId) { player, used, _ ->
                val recoverKey = goldItem == Items.IRON_KEY_2945 &&
                    getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) in 13..14 &&
                    hasAnItem(player, Items.IRON_KEY_2945).container == null
                if ((!getAttribute(player, hasReplaced, false) || recoverKey) && inventoryTransaction(player) { removeFromSlot(used.asItem()) }) {
                    setAttribute(player, hasReplaced, true)
                    addItemOrDrop(player, goldItem, 1)
                    if (used.id == Items.GOLDEN_KEY_2944)
                        sendMessage(player, "You swap the Golden key for the Iron key.")
                }
                return@onUseWith true
            }
        }

        /*
         * Handles entrance to dungeon.
         */

        on(intArrayOf(Scenery.TRAPDOOR_30571, Scenery.TRAPDOOR_30573), IntType.SCENERY, "open") { player, node ->
            replaceScenery(node.asScenery(), Scenery.TRAPDOOR_30572, 80)
            sendMessage(player, "The trapdoor opens...")
            return@on true
        }

        /*
         * Handles entrance to dungeon.
         */

        on(intArrayOf(Scenery.TRAPDOOR_30572, 30574), IntType.SCENERY, "climb-down", "close") { player, node ->
            if (node.id == 30574 && node.location != Location(3405, 3507, 0) && node.location != Location(3422, 3484, 0)) {
                return@on false
            }
            val isLowerFloor = node.location.y < 3506

            when (getUsedOption(player)) {
                "climb-down" -> {
                    lock(player, 3)
                    animate(player, Animations.HUMAN_PICKUPFLOOR_827)
                    sendMessage(player, "You climb down through the trapdoor...")

                    val targetLocation = if (isLowerFloor) {
                        Location.create(3440, 9887, 0)
                    } else {
                        Location.create(3405, 9906, 0)
                    }
                    teleport(player, targetLocation, TeleportManager.TeleportType.INSTANT, 1)
                }

                "close" -> {
                    if (node.id != Scenery.TRAPDOOR_30572) return@on true
                    val openTrapdoor = node.asScenery()
                    val original = (openTrapdoor as? Constructed)?.replaced
                    if (original != null) SceneryBuilder.replace(openTrapdoor, original)
                    else replaceScenery(openTrapdoor, Scenery.TRAPDOOR_30573, -1)
                }
            }
            return@on true
        }


        /*
         * Handles exit from the dungeon.
         */

        on(Scenery.LADDER_30575, IntType.SCENERY, "climb-up") { player, node ->
            animate(player, Animations.HUMAN_REACHFORLADDER_828)
            val destination = if (node.location.x > 3423) Location(3423, 3484, 0) else Location(3405, 3506, 0)
            teleport(player, destination, TeleportManager.TeleportType.INSTANT, 1)
            return@on true
        }

        /*
         * Handles searching the well.
         */

        on(Scenery.WELL_3485, IntType.SCENERY, "search") { player, _ ->
            sendDialogueLines(
                player,
                "You look down the well and see the filthy polluted water of the river",
                "Salve moving slowly along."
            )
            return@on true
        }

        /*
         * Handles using bucket on the well.
         */

        onUseWith(IntType.SCENERY, Items.BUCKET_1925, Scenery.WELL_3485) { player, used, _ ->
            val bucket = used.asItem()
            if (!inInventory(player, bucket)) return@onUseWith true
            replaceSlot(player, bucket.slot, Item(Items.BUCKET_OF_WATER_2953))
            sendMessage(player, "You fill the bucket from the well.")
            return@onUseWith true
        }

        /*
         * Handles using the golden key on the cell door:
         */

        onUseWith(IntType.SCENERY, Items.GOLDEN_KEY_2944, Scenery.CELL_DOOR_3463) { player, _, _ ->
            sendMessage(player, "The key is a similar size to the lock, but does not fit.")
            return@onUseWith true
        }

        /*
         * Handles using key on cell doors.
         */

        onUseWith(IntType.SCENERY, Items.IRON_KEY_2945, Scenery.CELL_DOOR_3463) { player, used, _ ->
            if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) != 14) {
                sendMessage(player, "You do not need to use the key here right now.")
                return@onUseWith true
            }
            if (!inventoryTransaction(player) { removeFromSlot(used.asItem()) }) return@onUseWith true
            setQuestStage(player, Quests.PRIEST_IN_PERIL.questName, 15)
            sendNPCDialogue(player, NPCs.MYQ4_CUTSCENE_DREZEL_7690, "Oh! Thank you! You have found the key!", Chathead.HALF_GUILTY)
            sendMessage(player, "You unlock the cell door.")
            return@onUseWith true
        }

        /*
         * Handles using the saradomin water on coffin to save Drezel from vampire.
         */

        onUseWith(IntType.SCENERY, Items.BUCKET_OF_WATER_2954, Scenery.MORYTANIA_COFFIN_30728) { player, used, _ ->
            if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) != 15) {
                sendMessage(player, "You do not need to use the blessed water here right now.")
                return@onUseWith true
            }
            val bucket = used.asItem()
            if (!inInventory(player, bucket)) return@onUseWith true
            replaceSlot(player, bucket.slot, Item(Items.BUCKET_1925))
            animate(player, Animations.THROW_BUCKETOFWATER_1077)
            playAudio(player, Sounds.HOLY_WATER_POUR_1733)
            setQuestStage(player, Quests.PRIEST_IN_PERIL.questName, 16)
            sendMessage(player, "You pour the blessed water over the coffin...")
            return@onUseWith true
        }

        /*
         * Handles some doors.
         */

        on(Scenery.GATE_3445, IntType.SCENERY, "open") { player, node ->
            if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) < 17) {
                sendMessage(player, "The door is locked shut.")
            } else {
                DoorActionHandler.handleDoor(player, node.asScenery())
            }
            return@on true
        }

        /*
         * Handles entrance to Canifis.
         */

        on(Scenery.HOLY_BARRIER_3443, IntType.SCENERY, "pass-through") { player, _ ->
            if (!isQuestComplete(player, Quests.PRIEST_IN_PERIL.questName)) {
                sendMessage(player, "A magic force prevents you from passing through.")
            } else {
                teleport(player, Location.create(3423, 3484, 0))
                sendMessage(player, "You pass through the holy barrier.")
            }
            return@on true
        }

        /*
         * Handles opening the cell doors.
         */

        on(Scenery.CELL_DOOR_3463, IntType.SCENERY, "open") { player, node ->
            if (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName) < 15) {
                sendMessage(player, "The door is securely locked shut.")
            } else {
                DoorActionHandler.handleDoor(player, node.asScenery())
            }
            return@on true
        }

        /*
         * Handles talk with Drezel before escape the prison.
         */

        on(Scenery.CELL_DOOR_3463, IntType.SCENERY, "talk-through") { player, _ ->
            player.dialogueInterpreter.open(NPCs.MYQ4_CUTSCENE_DREZEL_7690, NPC(NPCs.MYQ4_CUTSCENE_DREZEL_7690, player.location))
            return@on true
        }

        /*
         * Handles opening the coffin.
         */

        on(Scenery.MORYTANIA_COFFIN_30728, IntType.SCENERY, "open") { player, _ ->
            player.dialogueInterpreter.sendDialogues(
                player,
                null,
                "It sounds like there's something alive inside it. I don't",
                "think it would be a very good idea to open it..."
            )
            return@on true
        }

        /*
         * handles Temple guardian NPC.
         */

        on(NPCs.TEMPLE_GUARDIAN_7711, IntType.NPC, "attack") { player, node ->
            when (getQuestStage(player, Quests.PRIEST_IN_PERIL.questName)) {
                11 -> player.attack(node.asNpc())
                12 -> sendMessage(player, "You've already killed that dog!")
                in 13..100 -> sendMessage(player, "I'd better not make the King mad at me again!")
                else -> sendMessage(player, "You have no reason to attack a helpless dog!")
            }
            return@on true
        }
    }
}
