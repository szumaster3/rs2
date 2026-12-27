package content.global.skill.crafting

import core.api.*
import core.cache.def.impl.DataMap
import core.game.component.Component
import core.game.dialogue.InputType
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items

/**
 * Handles the tanner interface and exchanges hides and coins for leather.
 */
class TanningCraftingPlugin : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.TANNER_324) { player, component, operation, button, slot, _ ->
            if (slot != -1) return@onNative false
            val recipe = TanningRecipe.forButton(button) ?: return@onNative false

            if (operation == InterfaceOperation.OP4) {
                val session = player.session
                sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                    val amount = value as? Int ?: return@sendInputDialogue
                    if (amount <= 0 || player.session !== session || component.isHidden ||
                        player.interfaceManager.getComponent(Components.TANNER_324) !== component) return@sendInputDialogue
                    tan(player, amount, recipe)
                }
                return@onNative true
            }

            val amount = when (operation) {
                InterfaceOperation.OP1 -> 1
                InterfaceOperation.OP2 -> 5
                InterfaceOperation.OP3 -> 10
                InterfaceOperation.OP5 -> amountInInventory(player, recipe.hideId)
                else -> return@onNative false
            }
            if (amount > 0) tan(player, amount, recipe)
            true
        }
    }

    companion object {
        internal fun openTanningInterface(player: Player) {
            player.interfaceManager.open(Component(Components.TANNER_324))
        }

        internal fun hasTannableHide(player: Player): Boolean =
            TanningRecipe.recipes.any { inInventory(player, it.hideId) }
    }
}

private class TanningRecipe(
    val hideId: Int,
    val productId: Int,
    val buttonId: Int,
    val costPerItem: Int,
) {
    companion object {
        private const val PRODUCT_ENUM = 2018
        private const val HIDE_ENUM = 2019
        private const val COST_ENUM = 2021

        val recipes: List<TanningRecipe> by lazy {
            val hides = DataMap.get(HIDE_ENUM)
            val products = DataMap.get(PRODUCT_ENUM)
            val costs = DataMap.get(COST_ENUM)
            (1..8).map { button ->
                val hideId = hides.getInt(button)
                val productId = products.getInt(button)
                val cost = when (button) {
                    3 -> 20
                    4 -> 15
                    else -> costs.getInt(button)
                }
                check(hideId > 0 && productId > 0 && cost > 0) { "Missing tanning definition for button $button" }
                TanningRecipe(hideId, productId, button, cost)
            }
        }

        fun forButton(button: Int): TanningRecipe? = if (button in 1..8) recipes[button - 1] else null
    }
}

private fun tan(player: Player, amount: Int, recipe: TanningRecipe) {
    val count = minOf(amount, amountInInventory(player, recipe.hideId))
    val hideName = getItemName(recipe.hideId).lowercase()
    if (count <= 0) {
        sendMessage(player, "You don't have any ${hideName} to tan.")
        return
    }

    if (count > amountInInventory(player, Items.COINS_995) / recipe.costPerItem) {
        sendMessage(player, "You don't have enough coins to tan that many.")
        return
    }

    val changes = InventoryChanges(player)
    if (!changes.removeItem(Item(Items.COINS_995, recipe.costPerItem * count)) ||
        !changes.removeItem(Item(recipe.hideId, count)) ||
        !changes.addItem(Item(recipe.productId, count)) || !changes.commit()
    ) {
        sendMessage(player, "You don't have enough coins to tan that many.")
        return
    }

    closeInterface(player)
    val hides = if (count > 1) "$count ${hideName}s" else hideName
    sendMessage(player, "The tanner tans $hides for you.")
    if (recipe.buttonId == 1) finishDiaryTask(player, DiaryType.LUMBRIDGE, 1, 2)
}
