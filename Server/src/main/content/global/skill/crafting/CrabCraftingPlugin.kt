package content.global.skill.crafting

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items

/**
 * Handles chiselling fresh crab claws and shells into equipment.
 */
class CrabCraftingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in CrabRecipe.values()) {
            onUseWith(IntType.ITEM, Items.CHISEL_1755, recipe.materialId) { player, _, _ ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                if (!hasLevelDyn(player, Skills.CRAFTING, 15)) {
                    sendDialogue(player, "You need a Crafting level of at least 15 in order to do this.")
                    return@onUseWith true
                }

                when (recipe.available(player)) {
                    0 -> sendMessage(player, "You do not have enough ${getItemName(recipe.materialId).lowercase()} to craft this.")
                    1 -> if (recipe.craft(player)) delayClock(player, Clocks.SKILLING, 1)
                    else -> sendSkillDialogue(player) {
                        withItems(recipe.productId)
                        create { _, amount ->
                            if (amount > 0) CrabTask(player, recipe, amount).start()
                        }
                        calculateMaxAmount { recipe.available(player) }
                    }
                }
                return@onUseWith true
            }
        }
    }
}

private enum class CrabRecipe(val materialId: Int, val productId: Int) {
    CLAW(Items.FRESH_CRAB_CLAW_7536, Items.CRAB_CLAW_7537),
    HELMET(Items.FRESH_CRAB_SHELL_7538, Items.CRAB_HELMET_7539);

    fun available(player: Player): Int = amountInInventory(player, materialId)

    fun craft(player: Player): Boolean {
        val success = inventoryTransaction(player) {
            removeItem(materialId)
            addItem(productId)
        }
        if (!success) return false

        rewardXP(player, Skills.CRAFTING, 32.5)
        sendMessage(player, "You craft a ${getItemName(productId).lowercase()}.")
        return true
    }
}

private class CrabTask(
    player: Player,
    private val recipe: CrabRecipe,
    private var remaining: Int,
) : SkillingTask<Item>(
    player, cycleTicks = 1,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false
) {
    private val initialAmount = remaining

    override fun canContinue(): Boolean {
        if (!inInventory(player, Items.CHISEL_1755)) return false
        if (recipe.available(player) > 0) return true
        val name = getItemName(recipe.materialId).lowercase()
        sendMessage(player, if (remaining == initialAmount) "You do not have enough $name to craft this." else "You have run out of $name.")
        return false
    }

    override fun process(): Boolean {
        if (!recipe.craft(player)) return true
        return --remaining == 0
    }
}
