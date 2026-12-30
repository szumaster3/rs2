package content.region.realms.zanaris.quest.lost_city.plugin

import content.data.Quests

import content.data.skill.SkillingTool
import content.global.skill.gather.woodcutting.WoodcuttingTask
import content.region.realms.zanaris.quest.lost_city.npc.TreeSpiritNPC
import core.api.*
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager.TeleportType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author lila (original LostCityListeners)
 * @author Player Name (original LostCityListeners)
 * @author lila (original ShamusTreeListener)
 * @author Vexia (original ShamusTreeListener)
 */
class LostCityPlugin : InteractionListener {
    init {
        SHAMUS.init()
        SHAMUS.isWalks = true
        SHAMUS.isInvisible = true
    }

    companion object {
        val SHAMUS = NPC(NPCs.SHAMUS_654, Location(3138, 3211, 0))

        fun disappearShamus() {
            SHAMUS.isInvisible = true
        }
    }

    private fun handleShamusTree(player: Player): Boolean {
        if (SkillingTool.getAxe(player) == null) {
            sendMessage(player, "You do not have an axe which you have the level to use.")
            return true
        }
        showShamus(player)
        return true
    }

    private fun showShamus(player: Player) {
        if (SHAMUS.isInvisible) {
            SHAMUS.isInvisible = false
            SHAMUS.properties.teleportLocation = SHAMUS.properties.spawnLocation
        }
        sendNPCDialogue(
            player,
            NPCs.SHAMUS_654,
            "Hey! Yer big elephant! Don't go choppin' down me house, now!",
            Chathead.OLD_EVIL1,
        )
        GameWorld.Pulser.submit(
            object : Pulse(100) {
                override fun pulse(): Boolean {
                    if (SHAMUS.dialoguePlayer == null) {
                        SHAMUS.isInvisible = true
                        return true
                    }
                    return false
                }
            },
        )
    }

    override fun defineListeners() {
        on(shared.consts.Scenery.TREE_2409, IntType.SCENERY, "chop") { player, _ ->
            if (SkillingTool.getAxe(player) == null) {
                sendMessage(player, "You do not have an axe which you have the level to use.")
                return@on true
            }
            showShamus(player)
            return@on true
        }

        on(shared.consts.Scenery.DOOR_2406, IntType.SCENERY, "open") { player, node ->
            val quest = Quests.LOST_CITY.questName
            val isOutsideShed = player.location.x < node.location.x
            if (!DoorActionHandler.handleAutowalkDoor(player, node as Scenery)) return@on true
            val hasRequirements =
                (
                    inEquipment(player, Items.DRAMEN_STAFF_772) ||
                        inEquipment(
                            player,
                            Items.LUNAR_STAFF_9084,
                        )
                ) &&
                    (getQuestStage(player, quest) > 20) &&
                    isOutsideShed
            if (hasRequirements) {
                queueScript(player,2,QueueStrength.SOFT) { stage ->
                    when (stage) {
                        0 -> {
                            if (!anyInEquipment(player, Items.DRAMEN_STAFF_772, Items.LUNAR_STAFF_9084) ||
                                player.location.getDistance(node.location) > 2 || getQuestStage(player, quest) <= 20
                            ) return@queueScript stopExecuting(player)
                            sendMessage(player, "The world starts to shimmer...", 1)
                            if (!teleport(player, Location(2452, 4473, 0), TeleportType.FAIRY_RING)) return@queueScript stopExecuting(player)
                            return@queueScript delayScript(player, 2)
                        }
                        1 -> {
                            if (isQuestComplete(player, quest)) return@queueScript stopExecuting(player)
                            return@queueScript delayScript(player, 4)
                        }

                        2 -> {
                            if (!isQuestComplete(player, quest) && player.location.withinDistance(Location(2452, 4473, 0))) {
                                finishQuest(player, quest)
                            }
                            return@queueScript stopExecuting(player)
                        }
                        else -> return@queueScript stopExecuting(player)
                    }
                }
            }
            return@on true
        }

        on(shared.consts.Scenery.DRAMEN_TREE_1292, IntType.SCENERY, "chop down") { player, node ->
            val questStage = getQuestStage(player, Quests.LOST_CITY.questName)
            if (SkillingTool.getAxe(player) == null) {
                sendMessage(player, "You do not have an axe which you have the level to use.")
                return@on true
            }
            if (questStage < 20) {
                return@on true
            }
            if (questStage == 20) {
                if (player.getAttribute("treeSpawned", false)) {
                    return@on true
                }
                val spirit = TreeSpiritNPC(
                    NPCs.TREE_SPIRIT_655,
                    Location(2862, 9734, 0)
                )
                spirit.target = player
                spirit.init()
                spirit.attack(player)
                setAttribute(player, "treeSpawned", true)
                spirit.sendChat("You must defeat me before touching the tree!")
                return@on true
            }

            WoodcuttingTask(player, node as Scenery).start()
            return@on true
        }

        onUseWith(IntType.ITEM, Items.KNIFE_946, Items.DRAMEN_BRANCH_771) { player, _, _ ->
            if (getDynLevel(player, Skills.CRAFTING) < 31) {
                sendDialogue(player, "You need a Crafting level of 31 to do this.")
                return@onUseWith false
            }

            if (removeItem(player, Item(Items.DRAMEN_BRANCH_771, 1), Container.INVENTORY)) {
                sendMessage(player, "You carve the branch into a staff.")
                addItemOrDrop(player, Items.DRAMEN_STAFF_772)
            }
            return@onUseWith true
        }
    }
}
