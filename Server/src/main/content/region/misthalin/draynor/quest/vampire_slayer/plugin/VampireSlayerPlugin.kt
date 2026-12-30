package content.region.misthalin.draynor.quest.vampire_slayer.plugin

import content.data.Quests
import content.region.misthalin.draynor.quest.vampire_slayer.npc.CountDraynorNPC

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

    override fun defineDestinationOverrides() {
        setDest(IntType.NPC, intArrayOf(NPCs.BLUEMOON_BARTENDER_733), "talk-to") { _, _ ->
            return@setDest Location.create(3226, 3396, 0)
        }
    }
    override fun defineListeners() {
        on(Scenery.FOOD_LARDER_46242, IntType.SCENERY, "search") { player, _ ->
            when {
                freeSlots(player) == 0 -> {
                    sendMessage(player, "Not enough inventory space.")
                }
                !inInventory(player, Items.GARLIC_1550) -> {
                    sendMessage(player, "You find a bulb of garlic.")
                    addItem(player, Items.GARLIC_1550, 1)
                }
                else -> {
                    sendMessage(player, "You search the food larder but find nothing.")
                }
            }
            return@on true
        }

        on(Scenery.COFFIN_158, IntType.SCENERY, "open") { player, node ->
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
                runTask(player, 3) {
                    val o = player.getAttribute<NPC>("count", null)
                    if (o == null || !o.isActive) {
                        val vampire =
                            core.game.node.entity.npc.NPC
                                .create(CountDraynorNPC.SPAWN_ID, Location(3081, 9784, 0))
                        vampire.isRespawn = false
                        vampire.setAttribute("player", player)
                        vampire.setAttribute("vs-emerging", true)
                        vampire.init()
                        setAttribute(player, "vs-exit", true)
                        runTask(player, 5) {
                            teleport(vampire, Location(3081, 9784, 0))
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

        on(Scenery.STAIRS_47643, IntType.SCENERY, "walk-down") { player, _ ->
            player.properties.teleportLocation = Location.create(3080, 9776, 0)
            sendMessage(player, "You walk down the stairs...")
            return@on true
        }

        on(Scenery.STAIRS_164, IntType.SCENERY, "climb-up") { player, _ ->
            if (getAttribute(player, "vs-exit", false)) {
                sendMessage(player, "You can't do that right now.")
                return@on true
            }
            player.properties.teleportLocation = Location.create(3115, 3355, 0)
            return@on true
        }
    }
}
