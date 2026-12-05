package content.region.kandarin.piscatoris.plugin

import content.data.Quests

import content.region.kandarin.piscatoris.dialogue.KathyCorkatDialogue.Companion.sail
import core.api.*
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.*

class PiscatorisPlugin : InteractionListener {

    companion object {
        private const val NET_SCENERY = Scenery.NET_14973
        private const val EMPTY_NET_SCENERY = Scenery.NET_14972
        private const val KATHY_CORKAT = NPCs.KATHY_CORKAT_3831
        private const val HERMANS_DESK = Scenery.HERMANS_DESK_14971
    }

    override fun defineListeners() {

        /*
         * Handles talking to Karthy Corkat NPCs.
         */

        on(KATHY_CORKAT, IntType.NPC, "travel") { player, node ->
            sail(player, node.asNpc())
            return@on true
        }

        /*
         * Handles interaction with herman desk.
         */

        on(HERMANS_DESK, IntType.SCENERY, "search") { player, _ ->
            sendMessage(player, "You search Herman's desk...")
            val hasBook = hasAnItem(player, Items.HERMANS_BOOK_7951).container != null
            when {
                hasBook -> {
                    sendMessage(player, "...but find nothing.")
                }
                freeSlots(player) == 0 -> {
                    sendMessage(player, "You find 'Herman's book' but you don't have enough room to take it.")
                }
                else -> {
                    sendMessage(player, "You find Herman's book.")
                    addItemOrDrop(player, Items.HERMANS_BOOK_7951)
                }
            }
            return@on true
        }

        /*
         * Handles interaction with net desk.
         */

        on(NET_SCENERY, IntType.SCENERY, "Take-from") { player, node ->
            if (!hasRequirement(player, Quests.SWAN_SONG.questName)) return@on false

            if (!hasSpaceFor(player, Item(Items.SEAWEED_401, 1))) {
                sendMessage(player, "You do not have space in your inventory.")
                return@on true
            }
            queueScript(player,1,QueueStrength.NORMAL) { stage ->
                when (stage) {
                    0 -> {
                        animate(player, Animations.HUMAN_PICKUPFLOOR_827)
                        return@queueScript delayScript(player, 1)
                    }
                    1 -> {
                        if (addItem(player, Items.SEAWEED_401)) {
                            replaceScenery(node.asScenery(), EMPTY_NET_SCENERY, 5)
                        }
                        return@queueScript stopExecuting(player)
                    }
                    else -> return@queueScript stopExecuting(player)
                }
            }
            return@on true
        }


        on(Scenery.TRAPDOOR_28741, IntType.SCENERY, "open") { player, node ->
            if (!isQuestComplete(player, Quests.WOLF_WHISTLE.questName)) {
                sendMessage(player, "You need to complete Wolf Whistle quest to do this.")
                return@on true
            }
            playAudio(player,  Sounds.TRAP_DOOR_OPEN_89)
            replaceScenery(node.asScenery(), Scenery.TRAPDOOR_28742, 80)
            sendMessage(player, "The trapdoor opens...")
            return@on true
        }

        on(Scenery.TRAPDOOR_28742, IntType.SCENERY, "close") { player, node ->
            playAudio(player,  Sounds.TRAP_DOOR_CLOSE_88)
            replaceScenery(node.asScenery(), Scenery.TRAPDOOR_28741, 80)
            sendMessage(player, "You close the trapdoor.")
            return@on true
        }

        on(Scenery.TRAPDOOR_28742, IntType.SCENERY, "climb-down") { player, node ->
            if (!isQuestComplete(player, Quests.WOLF_WHISTLE.questName)) {
                sendMessage(player, "You need to complete Wolf Whistle quest to do this.")
                return@on true
            }
            replaceScenery(node.asScenery(), Scenery.TRAPDOOR_28741, 80)
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_PICKUPFLOOR_827),Location(2333, 10015, 0))
            return@on true
        }

    }

    override fun defineDestinationOverrides() {
        setDest(IntType.NPC, NPCs.SWAN_HERMAN_3822) { _, _ ->
            return@setDest Location.create(2354, 3681, 0)
        }
    }
}
