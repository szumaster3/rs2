package content.global.skill.crafting.headdress

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items

class HeaddressCraftingListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles crafting the Feather headdress hats.
         */
        onUseWith(IntType.ITEM, Items.COIF_1169, *FeatherHeaddress.baseIds) { player, used, _ ->

            val item =
                FeatherHeaddress.forBase(used.id)
                    ?: return@onUseWith false

            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            if (!hasLevelDyn(player, Skills.CRAFTING, 79)) {
                sendMessage(player, "You need a Crafting level of at least 79 in order to do this.")
                return@onUseWith true
            }

            val available = amountInInventory(player, item.base) / 20

            if (available <= 0) {
                sendMessage(player, "You don't have enough ${getItemName(item.base).lowercase()} to craft this.")
                return@onUseWith true
            }

            if (available == 1) {
                if (removeItem(player, Item(item.base, 20))) {
                    addItem(player, item.product)
                    rewardXP(player, Skills.CRAFTING, 50.0)
                    sendMessage(player, "You add the feathers to the coif to make a feathered headdress.")
                    delayClock(player, Clocks.SKILLING, 1)
                }

                return@onUseWith true
            }

            sendSkillDialogue(player) {
                withItems(item.product)

                create { _, amount ->
                    var remaining = amount

                    queueScript(player, 0, QueueStrength.WEAK) {
                        if (remaining <= 0) {
                            return@queueScript stopExecuting(player)
                        }

                        if (!clockReady(player, Clocks.SKILLING)) {
                            return@queueScript stopExecuting(player)
                        }

                        if (amountInInventory(player, item.base) < 20) {
                            sendMessage(player, "You don't have enough materials to continue crafting.")
                            return@queueScript stopExecuting(player)
                        }

                        if (removeItem(player, Item(item.base, 20))) {
                            addItem(player, item.product)
                            rewardXP(player, Skills.CRAFTING, 50.0)
                            sendMessage(player, "You add the feathers to the coif to make a feathered headdress.")
                            remaining--
                        }

                        return@queueScript delayClock(player, Clocks.SKILLING, 1, true)
                    }
                }

                calculateMaxAmount {
                    amountInInventory(player, item.base) / 20
                }
            }

            return@onUseWith true
        }
    }
}
