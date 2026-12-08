package content.region.misthalin.draynor.quest.vampire.plugin

import content.data.Quests
import content.region.misthalin.draynor.quest.vampire.npc.CountDraynorNPC

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.world.map.Location
import shared.consts.*

/**
 * @author 'Vexia
 */
class VampireSlayerPlugin: InteractionListener {
    override fun defineListeners() {
        on(Scenery.CUPBOARD_33502, IntType.SCENERY, "open") { player, node ->
            animate(player, Animations.HUMAN_OPENHIGHCUPBOARD_542)
            playAudio(player, Sounds.CUPBOARD_OPEN_58)
            sendMessage(player, "You open the cupboard.")
            replaceScenery(node.asScenery(),  Scenery.CUPBOARD_33503, -1)
            return@on true
        }

        on(Scenery.CUPBOARD_33503, IntType.SCENERY, "search") { player, _ ->
            when {
                freeSlots(player) == 0 -> {
                    sendMessage(player, "Not enough inventory space.")
                }
                !inInventory(player, Items.GARLIC_1550) -> {
                    sendMessage(player, "The cupboard contains garlic. You take a clove.")
                    addItem(player, Items.GARLIC_1550, 1)
                }
                else -> {
                    sendMessage(player, "You search the cupboard but find nothing.")
                }
            }
            return@on true
        }

        on(Scenery.COFFIN_2614, IntType.SCENERY, "open") { player, node ->
            if (isQuestComplete(player, Quests.VAMPIRE_SLAYER.questName)) {
                sendPlayerDialogue(player, "I should tell Morgan that I've killed the vampire!")
                return@on true
            }
            if (getQuestStage(player, Quests.VAMPIRE_SLAYER.questName) != 30) {
                sendMessage(player, "The coffin is sealed shut.")
                return@on true
            }
            animate(player, Animations.HUMAN_PICKUPTABLE_832)
            playAudio(player, Sounds.OPEN_HEAVY_54)
            if (getQuestStage(player, Quests.VAMPIRE_SLAYER.questName) == 30) {
                replaceScenery(node.asScenery(), Scenery.COFFIN_11208, 6)
                runTask(player, 3) {
                    val o = player.getAttribute<NPC>("count", null)
                    if (o == null || !o.isActive) {
                        val vampire =
                            core.game.node.entity.npc.NPC
                                .create(CountDraynorNPC.SPAWN_ID, Location.create(3078, 9775))
                        vampire.isRespawn = false
                        vampire.setAttribute("player", player)
                        vampire.setAttribute("vs-emerging", true)
                        vampire.init()
                        setAttribute(player, "vs-exit", true)
                        runTask(player, 5) {
                            teleport(vampire, Location(3078, 9774, 0))
                            vampire.animator.reset()
                            vampire.removeAttribute("vs-emerging")
                            vampire.properties.combatPulse.attack(player)
                            removeAttribute(player, "vs-exit")
                        }
                        setAttribute(player, "count", vampire)
                        if (inInventory(player, Items.STAKE_1549)) {
                            sendMessage(player, "The vampire seems to weaken.")
                        }
                    }
                }
            }
            return@on true
        }

        on(Scenery.STAIRS_32835, IntType.SCENERY, "walk-down") { player, _ ->
            player.properties.teleportLocation = Location.create(3077, 9770, 0)
            sendMessage(player, "You walk down the stairs...")
            return@on true
        }

        on(Scenery.STAIRS_32836, IntType.SCENERY, "walk-up") { player, _ ->
            if (getAttribute(player, "vs-exit", false)) {
                sendMessage(player, "You can't do that right now.")
                return@on true
            }
            player.properties.teleportLocation = Location.create(3115, 3356, 0)
            return@on true
        }
    }
}
