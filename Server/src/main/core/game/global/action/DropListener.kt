package core.game.global.action

import content.global.skill.summoning.pets.Pets
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.combat.graves.GraveController
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.LogType
import core.game.node.entity.player.info.PlayerMonitor
import core.game.node.entity.player.info.login.PlayerParser
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.system.config.ItemConfigParser
import shared.consts.Items
import shared.consts.Sounds

/**
 * Represents the item drop, destroy, or dissolve handler.
 *
 * @author Ceikry, ovenbreado, Player name
 * @author Ceikry, ovenbreado
 */
class DropListener : InteractionListener {

    override fun defineListeners() {
        on(IntType.ITEM, "drop", "destroy", "dissolve", handler = ::handleDropAction)
    }

    companion object {
        private val DROP_COINS_SOUND = Sounds.EYEGLO_COIN_10
        private val DROP_ITEM_SOUND = Sounds.PUT_DOWN_2739
        private val DESTROY_ITEM_SOUND = Sounds.DESTROY_OBJECT_2381

        /**
         * Drops the item from the inventory.
         *
         * @param player The player interacting.
         * @param item The item to drop.
         * @return `true` if succeeded; `false` otherwise.
         */
        @JvmStatic
        fun drop(player: Player, item: Item): Boolean {
            return handleDropAction(player, item)
        }

        /**
         * Handles the logic for dropping, destroying, or dissolving an item.
         *
         * @param player The player interacting with the item.
         * @param node The item node to interact with.
         * @return `true` if succeeded or was handled; `false` otherwise.
         */
        private fun handleDropAction(player: Player, node: Node): Boolean {
            val option = getUsedOption(player)
            val item = node as? Item ?: return false

            if (option == "drop") {
                // Attempt to summon pet if item is a pet.
                if (Pets.forId(item.id) != null) {
                    player.familiarManager.summon(item, true, true)
                    return true
                }
                // Prevent dropping on graves.
                if (GraveController.hasGraveAt(player.location)) {
                    sendMessage(player, "You cannot drop items on top of graves!")
                    return false
                }
                // Prevent dropping if player is locked.
                if (player.locks.equipmentLock != null) {
                    return false
                }

                closeAllInterfaces(player)
                queueScript(player, strength = QueueStrength.SOFT) {
                    val current = player.inventory.get(item.slot)
                    if (current == null || current !== item) {
                        return@queueScript stopExecuting(player)
                    }

                    if (player.inventory.replace(null, item.slot) !== item) {
                        PlayerMonitor.log(player, LogType.DUPE_ALERT, "${player.name} tried to drop ${item.amount}x ${item.id}.")
                        return@queueScript stopExecuting(player)
                    }

                    val droppedItem = when (item.id) {
                        Items.DRAGONFIRE_SHIELD_11283 -> Item(Items.DRAGONFIRE_SHIELD_11284)
                        Items.MINING_HELMET_5013 -> {
                            sendMessage(player, "The helmet goes out as you drop it.")
                            Item(Items.MINING_HELMET_5014)
                        }
                        else -> item.dropItem
                    }
                    if (droppedItem.id == Items.COINS_995) {
                        playAudio(player, DROP_COINS_SOUND)
                    } else {
                        playAudio(player, DROP_ITEM_SOUND)
                    }

                    GroundItemManager.create(droppedItem, player.location, player)
                    setAttribute(player, "droppedItem:${droppedItem.id}", getWorldTicks() + 2)
                    PlayerParser.save(player)
                    return@queueScript stopExecuting(player)
                }
            } else if (
                option == "destroy" || option == "dissolve" ||
                item.definition.handlers.getOrDefault(ItemConfigParser.DESTROY, false) as Boolean
            ) {
                player.dialogueInterpreter.sendDestroyItem(item.id, null)
                addDialogueAction(player) { player, button ->
                    if (button == 3) {
                        if (removeItem(player, item)) {
                            playAudio(player, DESTROY_ITEM_SOUND)
                        }
                    }
                }
            }

            return true
        }
    }
}