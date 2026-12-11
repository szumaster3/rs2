package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Cake and fishcake recipes.
 */
internal object Cake {
    val FISHCAKE = CookableDefinition(Items.COOKED_FISHCAKE_7530, Items.RAW_FISHCAKE_7529, Items.BURNT_FISHCAKE_7531, 31, 100.0, 58, 372, 58, 372, stopBurning = 62)
    val CAKE = CookableDefinition(Items.CAKE_1891, Items.UNCOOKED_CAKE_1889, Items.BURNT_CAKE_1903, 40, 180.0, 0, 0, 38, 332, stopBurning = 74)
    val CHOCOLATE_CAKE = RecipeDefinition(Items.CHOCOLATE_BAR_1973, Items.CAKE_1891, Items.CHOCOLATE_CAKE_1897, 50, message = "You add chocolate to the cake.", xpReward = 30.0)
    val CHOCOLATE_CAKE_ALT = RecipeDefinition(Items.CHOCOLATE_DUST_1975, Items.CAKE_1891, Items.CHOCOLATE_CAKE_1897, 50, message = "You add chocolate to the cake.", xpReward = 30.0)
}
