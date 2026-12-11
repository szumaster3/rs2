package content.minigame.gnomecooking.plugin

import content.global.skill.cooking.cookables.GnomeCooking
import content.global.skill.cooking.cookables.GnomeCooking.ProductData
import core.api.*
import core.game.component.Component
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items

/**
 * Represents gnome cooking interfaces.
 * @author Ceikry (original GnomeBattaInterface)
 * @author Ceikry (original GnomeCocktailInterface)
 * @author Ceikry (original GnomeCrunchyInterface)
 */
class GnomeCookingInterface : InterfaceListener {

    companion object {
        /**
         * Displays the recipe previews. Ingredient availability is handled by the client scripts.
         */
        private fun updatePreviews(player: Player, component: Component, products: Map<Int, ProductData>) {
            products.forEach { (buttonID, product) ->
                sendItemOnInterface(player, component.id, buttonID, product.previewId)
            }
        }
    }

    override fun defineInterfaceListeners() {
        registerRecipes(Components.GNOME_RESTAURANT_BATTAS_434, GnomeCooking.battaMap)
        registerRecipes(Components.GNOME_RESTAURANT_BOWL_435, GnomeCooking.bowlMap)
        registerRecipes(Components.GNOME_RESTAURANT_COCKTAIL_436, GnomeCooking.cocktailMap)
        registerRecipes(Components.GNOME_RESTAURANT_CRUNCHY_437, GnomeCooking.crunchyMap)
    }

    /**
     * Registers the Make options and initializes recipe previews when the interface opens.
     */
    private fun registerRecipes(interfaceId: Int, products: Map<Int, ProductData>) {
        onOpen(interfaceId) { player, component ->
            component.afterOpen = { updatePreviews(player, component, products) }
            return@onOpen true
        }

        onNative(interfaceId) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val product = products[buttonID] ?: return@onNative false
            attemptMake(player, product)
            return@onNative true
        }
    }

    private fun attemptMake(player: Player, data: ProductData) {
        if (getDynLevel(player, Skills.COOKING) < data.levelReq) {
            sendDialogue(player, "You don't have the required cooking level.")
            return
        }

        if (data.needsSpice && !inInventory(player, Items.GNOME_SPICE_2169)) {
            sendDialogue(player, "You need gnome spices for this.")
            return
        }

        if (!data.requiredItems.all { inInventory(player, it.id, it.amount) }) {
            sendDialogue(player, "You don't have all the ingredients for this.")
            return
        }

        val base = when {
            data.isBowl     -> Items.HALF_BAKED_BOWL_2177
            data.isBatta    -> Items.HALF_BAKED_BATTA_2249
            data.isCocktail -> Items.COCKTAIL_SHAKER_2025
            data.isCrunchy  -> Items.HALF_BAKED_CRUNCHY_2201
            else -> return
        }
        if (!removeItem(player, base)) {
            sendDialogue(player, "You don't have the required item to prepare this recipe.")
            return
        }

        data.requiredItems.forEach { removeItem(player, it) }
        if (data.needsSpice) removeItem(player, Items.GNOME_SPICE_2169)

        if (data.productId == Items.MIXED_SATURDAY_9571)
            addItem(player, Items.BUCKET_1925)

        addItem(player, data.productId)
        rewardXP(player, Skills.COOKING, data.experience)
        closeInterface(player)
    }
}
