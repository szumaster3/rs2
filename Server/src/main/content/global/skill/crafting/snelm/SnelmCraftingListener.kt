package content.global.skill.crafting.snelm

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import shared.consts.Items

/**
 * @author Vexia (original SnelmCraftPlugin)
 * @author Vexia (original SnelmCraftPlugin.SnelmCraftPulse)
 */
class SnelmCraftingListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles crafting the snelm helmets.
         */
        onUseWith(IntType.ITEM, Items.CHISEL_1755, *SnelmItem.SHELLS) { player, _, used ->
            val snelm = SnelmItem.fromShellId(used.id) ?: return@onUseWith true
            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            if (!hasLevelDyn(player, Skills.CRAFTING, 15)) {
                sendMessage(player, "You need a Crafting level of at least 15 to do this.")
                return@onUseWith true
            }

            val available = amountInInventory(player, snelm.shell)

            if (available <= 0) {
                sendMessage(player, "You do not have enough ${getItemName(snelm.shell).lowercase()} to make this.")
                return@onUseWith true
            }

            if (available == 1) {
                if (removeItem(player, snelm.shell)) {
                    addItem(player, snelm.product)
                    rewardXP(player, Skills.CRAFTING, 32.5)
                    sendMessage(player, "You craft the shell into a helmet.")
                    delayClock(player, Clocks.SKILLING, 1)
                }

                return@onUseWith true
            }

            sendSkillDialogue(player) {
                withItems(snelm.product)

                create { _, amount ->
                    var remaining = amount

                    queueScript(player, 0, QueueStrength.WEAK) {
                        if (remaining <= 0) {
                            return@queueScript stopExecuting(player)
                        }

                        if (!clockReady(player, Clocks.SKILLING)) {
                            return@queueScript stopExecuting(player)
                        }

                        if (!inInventory(player, snelm.shell)) {
                            sendMessage(player, "You have run out of ${getItemName(snelm.shell).lowercase()}.")
                            return@queueScript stopExecuting(player)
                        }

                        if (removeItem(player, snelm.shell)) {
                            addItem(player, snelm.product)
                            rewardXP(player, Skills.CRAFTING, 32.5)

                            sendMessage(player, "You craft the shell into a helmet.")

                            remaining--
                        }

                        return@queueScript delayClock(player, Clocks.SKILLING, 1, true)
                    }
                }

                calculateMaxAmount {
                    amountInInventory(player, snelm.shell)
                }
            }

            return@onUseWith true
        }
    }
}
