package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Baked potato and topping combination recipes.
 */
internal object BakedPotato {
    val BAKED_POTATO = CookableDefinition(Items.BAKED_POTATO_6701, Items.POTATO_1942, Items.BURNT_POTATO_6699, 7, 15.0, 0, 0, 108, 472, stopBurning = 41)
    val POTATO_WITH_BUTTER = RecipeDefinition(Items.BAKED_POTATO_6701, Items.PAT_OF_BUTTER_6697, Items.POTATO_WITH_BUTTER_6703, 39, message = "You add the butter to the potato.", xpReward = 40.5)
    val POTATO_WITH_CHEESE = RecipeDefinition(Items.CHEESE_1985, Items.POTATO_WITH_BUTTER_6703, Items.POTATO_WITH_CHEESE_6705, 47, message = "You add the topping to the potato.", xpReward = 40.0)
    val CHILLI_POTATO = RecipeDefinition(Items.CHILLI_CON_CARNE_7062, Items.POTATO_WITH_BUTTER_6703, Items.CHILLI_POTATO_7054, 41, message = "You add the topping to the potato.", xpReward = 15.0, returnsContainer = Items.BOWL_1923)
    val EGG_POTATO = RecipeDefinition(Items.EGG_AND_TOMATO_7064, Items.POTATO_WITH_BUTTER_6703, Items.EGG_POTATO_7056, 51, message = "You add the topping to the potato.", xpReward = 45.0, returnsContainer = Items.BOWL_1923)
    val MUSHROOM_POTATO = RecipeDefinition(Items.MUSHROOM_ONION_7066, Items.POTATO_WITH_BUTTER_6703, Items.MUSHROOM_POTATO_7058, 64, message = "You add the topping to the potato.", xpReward = 55.0, returnsContainer = Items.BOWL_1923)
    val TUNA_POTATO = RecipeDefinition(Items.TUNA_AND_CORN_7068, Items.POTATO_WITH_BUTTER_6703, Items.TUNA_POTATO_7060, 68, message = "You add the topping to the potato.", xpReward = 10.0, returnsContainer = Items.BOWL_1923)
}
