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
 * Handles attaching coloured feathers to coifs to make feather headdresses.
 */
class HeaddressCraftingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in HeaddressRecipe.values()) {
            onUseWith(IntType.ITEM, Items.COIF_1169, recipe.materialId) { player, _, _ ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                if (!hasLevelDyn(player, Skills.CRAFTING, 79)) {
                    sendMessage(player, "You need a Crafting level of at least 79 in order to do this.")
                    return@onUseWith true
                }

                when (recipe.available(player)) {
                    0 -> sendMessage(player, "You don't have enough ${getItemName(recipe.materialId).lowercase()} to craft this.")
                    1 -> if (recipe.craft(player)) delayClock(player, Clocks.SKILLING, 1)
                    else -> sendSkillDialogue(player) {
                        withItems(recipe.productId)
                        create { _, amount ->
                            if (amount > 0) HeaddressTask(player, recipe, amount).start()
                        }
                        calculateMaxAmount { recipe.available(player) }
                    }
                }
                return@onUseWith true
            }
        }
    }
}

private const val FEATHERS_PER_COIF = 20

private enum class HeaddressRecipe(val materialId: Int, val productId: Int) {
    BLUE(Items.BLUE_FEATHER_10089, Items.FEATHER_HEADDRESS_12210),
    ORANGE(Items.ORANGE_FEATHER_10091, Items.FEATHER_HEADDRESS_12222),
    RED(Items.RED_FEATHER_10088, Items.FEATHER_HEADDRESS_12216),
    STRIPY(Items.STRIPY_FEATHER_10087, Items.FEATHER_HEADDRESS_12219),
    YELLOW(Items.YELLOW_FEATHER_10090, Items.FEATHER_HEADDRESS_12213);

    fun available(player: Player): Int = minOf(
        amountInInventory(player, Items.COIF_1169),
        amountInInventory(player, materialId) / FEATHERS_PER_COIF,
    )

    fun craft(player: Player): Boolean {
        val changes = InventoryChanges(player)
        if (!changes.removeItem(Item(Items.COIF_1169))) return false
        if (!changes.removeItem(Item(materialId, FEATHERS_PER_COIF))) return false
        if (!changes.addItem(Item(productId)) || !changes.commit()) return false

        rewardXP(player, Skills.CRAFTING, 50.0)
        sendMessage(player, "You add the feathers to the coif to make a feathered headdress.")
        return true
    }
}

private class HeaddressTask(
    player: Player,
    private val recipe: HeaddressRecipe,
    private var remaining: Int,
) : SkillingTask<Item>(
    player, cycleTicks = 1,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false
) {
    override fun canContinue(): Boolean {
        if (recipe.available(player) > 0) return true
        sendMessage(player, "You don't have enough materials to continue crafting.")
        return false
    }

    override fun process(): Boolean {
        if (!recipe.craft(player)) return true
        return --remaining == 0
    }
}
