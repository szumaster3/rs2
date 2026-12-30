package content.region.kandarin.east_ardougne.quest.sheep_herder.plugin

import core.api.inInventory
import core.api.inventoryTransaction
import content.data.Quests
import content.region.kandarin.east_ardougne.quest.sheep_herder.SheepHerder
import content.region.kandarin.east_ardougne.quest.sheep_herder.npc.HerderSheepNPC
import core.api.animate
import core.api.getAttribute
import core.api.getQuestStage
import core.api.inEquipment
import core.api.lock
import core.api.produceGroundItem
import core.api.sendDialogue
import core.api.sendDialogueLines
import core.api.sendMessage
import core.api.sendNPCDialogueLines
import core.api.setAttribute
import core.api.stopWalk
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

class SheepHerderPlugin : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(Scenery.GATE_166, Scenery.GATE_167), IntType.SCENERY, "open") { player, node ->
            if (!inEquipment(player, Items.PLAGUE_JACKET_284) || !inEquipment(player, Items.PLAGUE_TROUSERS_285)) {
                sendNPCDialogueLines(player, NPCs.FARMER_BRUMTY_291, Chathead.SUSPICIOUS, false, "You can't enter without your protective gear!", "Can't have you spreading the plague!")
                return@on true
            }
            DoorActionHandler.handleDoor(player, node.asScenery())
            return@on true
        }

        on(SheepHerder.boneMap.keys.toIntArray(), IntType.NPC, "prod") { player, node ->
            val sheep = node as? HerderSheepNPC ?: return@on true
            if (!sheep.isActive || sheep.getAttribute("sheep-herder:poisoning", false)) return@on true
            if (!inEquipment(player, SheepHerder.CATTLE_PROD.id)) {
                sendMessage(player, "You can't prod a sheep with your bare hands.")
                return@on true
            }
            val diffX = sheep.location.x - player.location.x
            val diffY = sheep.location.y - player.location.y
            val steps = RandomFunction.random(3, 5)
            player.animator.reset()
            animate(player, Animations.DHAT_WILDERNESS_PLAYER_EMOTE_MEDIUM_412)
            sheep.sendChat("BAAAAA!")
            sheep.moveTo(sheep.location.transform(diffX * steps, diffY * steps, 0))
            sheep.setAttribute("recently-prodded", true)
            sheep.ticksTilReturn = GameWorld.ticks + 20
            return@on true
        }

        onUseWith(IntType.NPC, SheepHerder.POISON.id, *SheepHerder.boneMap.keys.toIntArray()) { player, used, target ->
            val sheep = target as? HerderSheepNPC ?: return@onUseWith true
            if (getQuestStage(player, Quests.SHEEP_HERDER.questName) != 10 || !inInventory(player, used.asItem())) return@onUseWith true
            if (sheep.location.z != 0 || sheep.location.x !in 2595..2609 || sheep.location.y !in 3351..3364) return@onUseWith true
            if (!sheep.isActive || sheep.getAttribute("sheep-herder:poisoning", false)) return@onUseWith true
            val remains = SheepHerder.boneMap[sheep.id] ?: return@onUseWith true
            val dropLocation = sheep.location
            sheep.setAttribute("sheep-herder:poisoning", true)
            sheep.removeAttribute("recently-prodded")
            stopWalk(sheep)
            lock(sheep, 5)
            lock(player, 4)
            sendDialogueLines(player, "You feed some poisoned sheep food to the sheep.", "It happily eats it.")
            GameWorld.Pulser.submit(object : Pulse(1, sheep) {
                private var stage = 0

                override fun pulse(): Boolean {
                    when (stage++) {
                        0 -> animate(sheep, Animations.SHEEP_UPDATE_DEATH_5336)
                        1 -> if (player.isActive) sendDialogue(player, "You watch as the sheep collapses dead onto the floor.")
                        2 -> {
                            stopWalk(sheep)
                            sheep.properties.teleportLocation = sheep.spawnLocation
                            if (player.isActive && getQuestStage(player, Quests.SHEEP_HERDER.questName) == 10) {
                                produceGroundItem(player, remains.id, 1, dropLocation)
                            }
                        }
                        3 -> return true
                    }
                    return false
                }

                override fun stop() {
                    super.stop()
                    sheep.removeAttribute("sheep-herder:poisoning")
                }
            })
            return@onUseWith true
        }

        val remains = mapOf(
            Items.SHEEP_BONES_1_280 to "red",
            Items.SHEEP_BONES_2_281 to "green",
            Items.SHEEP_BONES_3_282 to "blue",
            Items.SHEEP_BONES_4_283 to "yellow",
        )
        onUseWith(IntType.SCENERY, remains.keys.toIntArray(), Scenery.INCINERATOR_165) { player, used, _ ->
            if (getQuestStage(player, Quests.SHEEP_HERDER.questName) != 10) return@onUseWith true
            val colour = remains[used.id] ?: return@onUseWith true
            if (!inventoryTransaction(player) { removeFromSlot(used.asItem()) }) return@onUseWith true
            lock(player, 2)
            player.animator.reset()
            animate(player, Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243)
            setAttribute(player, "/save:sheep_herder:${colour}_dead", true)
            if (remains.values.all { getAttribute(player, "sheep_herder:${it}_dead", false) }) {
                setAttribute(player, "/save:sheep_herder:all_dead", true)
            }
            sendDialogueLines(player, "You put the sheep remains in the furnace", "the remains burn to dust.")
            return@onUseWith true
        }
    }
}
