package content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.plugin

import content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.DesertTreasure
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

class DiamondOfIcePlugin : InteractionListener {
    override fun defineListeners() {
        onUseWith(
            IntType.NPC,
            Items.CHOCOLATE_CAKE_1897,
            NPCs.TROLL_CHILD_1932
        ) { player, used, with ->
            if (getQuestStage(player, DesertTreasure.questName) != 9 ||
                DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) != 0
            ) return@onUseWith true
            if (inventoryTransaction(player) { removeFromSlot(used.asItem()) }) {
                if (DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) == 0) {
                    DesertTreasure.setSubStage(player, DesertTreasure.attributeIceStage, 1)
                }
                openDialogue(player, object : DialogueFile() {
                    override fun handle(componentID: Int, buttonID: Int) {
                        when (stage) {
                            0 -> player(
                                "Hey there little troll...",
                                "Take this and dry those tears..."
                            ).also { stage++ }

                            1 -> npc(Chathead.OLD_NEARLY_CRYING, "(sniff)").also {
                                stage = END_DIALOGUE
                            }
                        }
                    }
                }, with as NPC)
            }
            return@onUseWith true
        }

        on(intArrayOf(Scenery.ICE_GATE_5043, Scenery.ICE_GATE_5044), IntType.SCENERY, "go-through") { player, _ ->

            if ((getQuestStage(player, DesertTreasure.questName) == 9 &&
                        DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) > 1) ||
                getQuestStage(player, DesertTreasure.questName) >= 10
            ) {
                sendMessage(player, "You squeeze through the large icy bars of the gate.")
                // Anim 3272 to squeeze through?
                if (player.location.x > 2838) {
                    teleport(player, Location(2837, 3739, 0))
                } else {
                    teleport(player, Location(2839, 3739, 0))
                }
            } else {
                // j_SdwOX1JWg
                sendDialogueLines(
                    player,
                    "The bars are frozen tightly shut and a sturdy layer of ice prevents",
                    "you from slipping through."
                )
            }
            return@on true
        }

        on(Scenery.CAVE_ENTRANCE_6441, IntType.SCENERY, "enter") { player, _ ->
            val origin = player.location
            lock(player, 3)
            animate(player, 2796) // Crawling
            queueScript(player, 3, QueueStrength.SOFT) {
                if (player.location == origin && !player.isTeleporting) teleport(player, Location(2874, 3720, 0))
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        on(Scenery.CAVE_ENTRANCE_6446, IntType.SCENERY, "enter") { player, _ ->
            sendMessage(player, "The entrance to the cave is covered in too much ice to get through.")
            return@on true
        }

        on(Scenery.CAVE_EXIT_6447, IntType.SCENERY, "enter") { player, _ ->
            val origin = player.location
            lock(player, 3)
            animate(player, 2796) // Crawling
            queueScript(player, 3, QueueStrength.SOFT) {
                if (player.location == origin && !player.isTeleporting) teleport(player, Location(2867, 3719, 0))
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        on(Scenery.ICE_LEDGE_6455, IntType.SCENERY, "use") { player, _ ->

            if ((getQuestStage(player, DesertTreasure.questName) == 9 &&
                        DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) >= 3) ||
                getQuestStage(player, DesertTreasure.questName) >= 10
            ) {
                if (inEquipment(player, Items.SPIKED_BOOTS_3107)) {
                    teleport(player, Location(2838, 3803, 1))
                } else {
                    sendPlayerDialogue(
                        player,
                        "I don't think I'll make much headway along that icy slope without some spiked boots..."
                    )
                }
            } else {
                sendMessage(player, "You have not defeated Kamil yet.")
            }
            return@on true
        }

        on(intArrayOf(Scenery.ICE_GATE_6461, Scenery.ICE_GATE_6462), SCENERY, "go-through") { player, _ ->

            teleport(player, Location(2852, 3810, 2))
            return@on true
        }

        // This is 1943 as base
        on(NPCs.FD_TROLLBLOCK1_1944, IntType.NPC, "talk-to") { player, _ ->
            sendDialogueLines(
                player,
                "There is a thick layer of ice covering this troll.",
                "You will have to find some way of shattering it."
            )
            return@on true
        }
        on(NPCs.FD_TROLLBLOCK1_1944, IntType.NPC, "smash-ice") { player, node ->
            player.attack(node)
            return@on true
        }

        // This is 1945 as base
        on(NPCs.FD_TROLLBLOCK2_1946, IntType.NPC, "talk-to") { player, _ ->
            sendDialogueLines(
                player,
                "There is a thick layer of ice covering this troll.",
                "You will have to find some way of shattering it."
            )
            return@on true
        }
        on(NPCs.FD_TROLLBLOCK2_1946, IntType.NPC, "smash-ice") { player, node ->
            player.attack(node)
            return@on true
        }
    }
}

/**
 * This is while you are walking up the ice path.
 */
class ComicalTrippingIceArea : MapArea {
    override fun defineAreaBorders(): Array<ZoneBorders> {
        return arrayOf(
            ZoneBorders(2815, 3775, 2880, 3839, 1),
            ZoneBorders(2815, 3775, 2880, 3839, 2)
        )
    }

    override fun entityStep(entity: Entity, location: Location, lastLocation: Location) {
        if (entity is Player && !entity.locks.isMovementLocked() && !entity.isTeleporting) {
            if ((1..10).random() == 1) {
                lock(entity, 2)
                stopWalk(entity)
                animate(entity, 767)
            }
        }
    }
}

class IceAreaAttack : MapArea {
    override fun defineAreaBorders(): Array<ZoneBorders> {
        return arrayOf(ZoneBorders(2850, 3750, 2880, 3770))
    }

    override fun areaEnter(entity: Entity) {
        if (entity is Player &&
            getQuestStage(entity, DesertTreasure.questName) == 9 &&
            DesertTreasure.getSubStage(entity, DesertTreasure.attributeIceStage) == 2 &&
            getAttribute<NPC?>(entity, DesertTreasure.attributeKamilInstance, null) == null
        ) {
            sendMessage(entity, "You can feel an evil presence nearby...")
            val npc = NPC.create(NPCs.KAMIL_1913, Location(2857, 3754, 0))
            setAttribute(entity, DesertTreasure.attributeKamilInstance, npc)
            setAttribute(npc, "target", entity)
            npc.isRespawn = false
            npc.init()
            npc.attack(entity)
        }
    }
}