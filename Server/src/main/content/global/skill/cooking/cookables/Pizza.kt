package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Pizza preparation and baking recipes.
 */
internal object Pizza {
    val PIZZA_PLAIN = CookableDefinition(Items.PLAIN_PIZZA_2289, Items.UNCOOKED_PIZZA_2287, Items.BURNT_PIZZA_2305, 35, 143.0, 0, 0, 48, 352, stopBurning = 68)
    val INCOMPLETE_PIZZA = RecipeDefinition(Items.PIZZA_BASE_2283, Items.TOMATO_1982, Items.INCOMPLETE_PIZZA_2285, 35, message = "You add the tomato to the pizza.")
    val UNCOOKED_PIZZA = RecipeDefinition(Items.CHEESE_1985, Items.INCOMPLETE_PIZZA_2285, Items.UNCOOKED_PIZZA_2287, 35, message = "You add the cheese to the pizza.")
    val MEAT_PIZZA = RecipeDefinition(Items.COOKED_MEAT_2142, Items.PLAIN_PIZZA_2289, Items.MEAT_PIZZA_2293, 45, message = "You add the meat to the pizza.", xpReward = 26.0)
    val MEAT_PIZZA_ALT = RecipeDefinition(Items.COOKED_CHICKEN_2140, Items.PLAIN_PIZZA_2289, Items.MEAT_PIZZA_2293, 45, message = "You add the meat to the pizza.", xpReward = 26.0)
    val ANCHOVY_PIZZA = RecipeDefinition(Items.ANCHOVIES_319, Items.PLAIN_PIZZA_2289, Items.ANCHOVY_PIZZA_2297, 55, message = "You add the anchovies to the pizza.", xpReward = 39.0)
    val PINEAPPLE_PIZZA = RecipeDefinition(Items.PINEAPPLE_CHUNKS_2116, Items.PLAIN_PIZZA_2289, Items.PINEAPPLE_PIZZA_2301, 65, message = "You add the pineapple to the pizza.", xpReward = 52.0)
    val PINEAPPLE_PIZZA_ALT = RecipeDefinition(Items.PINEAPPLE_RING_2118, Items.PLAIN_PIZZA_2289, Items.PINEAPPLE_PIZZA_2301, 65, message = "You add the pineapple to the pizza.", xpReward = 52.0)
}
