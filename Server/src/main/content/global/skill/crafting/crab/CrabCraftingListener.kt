package content.global.skill.crafting.crab

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import shared.consts.Items

class CrabCraftingListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles crafting the crab equipment.
         */
        onUseWith(IntType.ITEM, Items.CHISEL_1755, *CRAB_ITEM_IDS.keys.toIntArray()) { player, _, used ->
            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            val (productId, xp) =
                CRAB_ITEM_IDS[used.id]
                    ?: return@onUseWith true

            val productName = getItemName(productId).lowercase()

            if (!hasLevelDyn(player, Skills.CRAFTING, 15)) {
                sendDialogue(player, "You need a Crafting level of at least 15 in order to do this.")
                return@onUseWith true
            }

            val available = amountInInventory(player, used.id)

            if (available <= 0) {
                sendMessage(player, "You do not have enough ${getItemName(used.id).lowercase()} to craft this.")
                return@onUseWith true
            }

            if (available == 1) {
                if (removeItem(player, used.id)) {
                    addItem(player, productId)
                    rewardXP(player, Skills.CRAFTING, xp)
                    sendMessage(player, "You craft a $productName.")
                    delayClock(player, Clocks.SKILLING, 1)
                }

                return@onUseWith true
            }

            sendSkillDialogue(player) {
                withItems(productId)

                create { _, amount ->
                    var remaining = amount

                    queueScript(player, 0, QueueStrength.WEAK) {
                        if (remaining <= 0) {
                            return@queueScript stopExecuting(player)
                        }

                        if (!clockReady(player, Clocks.SKILLING)) {
                            return@queueScript stopExecuting(player)
                        }

                        if (!inInventory(player, used.id)) {
                            sendMessage(player, "You have run out of ${getItemName(used.id).lowercase()}.")
                            return@queueScript stopExecuting(player)
                        }

                        if (removeItem(player, used.id)) {
                            addItem(player, productId)
                            rewardXP(player, Skills.CRAFTING, xp)

                            sendMessage(player, "You craft a $productName.")
                            remaining--
                        }


                        return@queueScript delayClock(player, Clocks.SKILLING, 1, true)
                    }
                }

                calculateMaxAmount {
                    amountInInventory(player, used.id)
                }
            }

            return@onUseWith true
        }
    }

    private val CRAB_ITEM_IDS = mapOf(
        Items.FRESH_CRAB_CLAW_7536 to Pair(Items.CRAB_CLAW_7537, 32.5),
        Items.FRESH_CRAB_SHELL_7538 to Pair(Items.CRAB_HELMET_7539, 32.5)
    )
}
