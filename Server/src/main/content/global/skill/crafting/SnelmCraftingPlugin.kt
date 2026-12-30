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
 * Handles chiselling blamish snail shells into matching snelms.
 * @author Vexia
 */
class SnelmCraftingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in SnelmRecipe.values()) {
            onUseWith(IntType.ITEM, Items.CHISEL_1755, recipe.shellId) { player, _, _ ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                if (!hasLevelDyn(player, Skills.CRAFTING, 15)) {
                    sendMessage(player, "You need a Crafting level of at least 15 to do this.")
                    return@onUseWith true
                }

                when (amountInInventory(player, recipe.shellId)) {
                    0 -> sendMessage(player, "You do not have enough ${getItemName(recipe.shellId).lowercase()} to make this.")
                    1 -> if (recipe.craft(player)) delayClock(player, Clocks.SKILLING, 1)
                    else -> sendSkillDialogue(player) {
                        withItems(recipe.productId)
                        create { _, amount ->
                            if (amount > 0) SnelmTask(player, recipe, amount).start()
                        }
                        calculateMaxAmount { amountInInventory(player, recipe.shellId) }
                    }
                }
                return@onUseWith true
            }
        }
    }
}

private enum class SnelmRecipe(val shellId: Int, val productId: Int) {
    MYRE_ROUNDED(Items.BLAMISH_MYRE_SHELL_3345, Items.MYRE_SNELM_3327),
    MYRE_POINTED(Items.BLAMISH_MYRE_SHELL_3355, Items.MYRE_SNELM_3337),
    BLOOD_ROUNDED(Items.BLAMISH_RED_SHELL_3347, Items.BLOODNTAR_SNELM_3329),
    BLOOD_POINTED(Items.BLAMISH_RED_SHELL_3357, Items.BLOODNTAR_SNELM_3339),
    OCHRE_ROUNDED(Items.BLAMISH_OCHRE_SHELL_3349, Items.OCHRE_SNELM_3331),
    OCHRE_POINTED(Items.BLAMISH_OCHRE_SHELL_3359, Items.OCHRE_SNELM_3341),
    BRUISE_ROUNDED(Items.BLAMISH_BLUE_SHELL_3351, Items.BRUISE_BLUE_SNELM_3333),
    BRUISE_POINTED(Items.BLAMISH_BLUE_SHELL_3361, Items.BRUISE_BLUE_SNELM_3343),
    BROKEN_ROUNDED(Items.BLAMISH_BARK_SHELL_3353, Items.BROKEN_BARK_SNELM_3335);

    fun craft(player: Player): Boolean {
        val success = inventoryTransaction(player) {
            removeItem(shellId)
            addItem(productId)
        }
        if (!success) return false

        rewardXP(player, Skills.CRAFTING, 32.5)
        sendMessage(player, "You craft the shell into a helmet.")
        return true
    }
}

private class SnelmTask(
    player: Player,
    private val recipe: SnelmRecipe,
    private var remaining: Int,
) : SkillingTask<Item>(
    player, cycleTicks = 1,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false
) {
    private val initialAmount = remaining

    override fun canContinue(): Boolean {
        if (!inInventory(player, Items.CHISEL_1755)) return false
        if (inInventory(player, recipe.shellId)) return true
        val name = getItemName(recipe.shellId).lowercase()
        sendMessage(player, if (remaining == initialAmount) "You do not have enough $name to make this." else "You have run out of $name.")
        return false
    }

    override fun process(): Boolean {
        if (!recipe.craft(player)) return true
        return --remaining == 0
    }
}
