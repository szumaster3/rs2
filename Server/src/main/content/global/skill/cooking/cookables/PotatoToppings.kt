package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Potato topping and ingredient preparation recipes.
 */
internal object PotatoToppings {
    val BOWL_EGG = CookableDefinition(Items.SCRAMBLED_EGG_7078, Items.UNCOOKED_EGG_7076, Items.BURNT_EGG_7090, 13, 50.0, 0, 0, 90, 438, stopBurning = 48)
    val BOWL_ONION = CookableDefinition(Items.FRIED_ONIONS_7084, Items.CHOPPED_ONION_1871, Items.BURNT_ONION_7092, 42, 60.0, 36, 322, 36, 322, stopBurning = 77)
    val BOWL_MUSHROOM = CookableDefinition(Items.FRIED_MUSHROOMS_7082, Items.SLICED_MUSHROOMS_7080, Items.BURNT_MUSHROOM_7094, 46, 60.0, 16, 282, 16, 282, stopBurning = 90)
    val SWEETCORN = CookableDefinition(Items.COOKED_SWEETCORN_5988, Items.SWEETCORN_5986, Items.BURNT_SWEETCORN_5990, 28, 104.0, 78, 412, 78, 412, stopBurning = 54)
    val CHOPPED_TUNA = RecipeDefinition(Items.TUNA_361, Items.BOWL_1923, Items.CHOPPED_TUNA_7086, requiresKnife = true,  message = "You chop the tuna into the bowl.")
    val CHOPPED_ONION = RecipeDefinition(Items.ONION_1957, Items.BOWL_1923, Items.CHOPPED_ONION_1871, requiresKnife = true,  message = "You cut the onion into the bowl.")
    val CHOPPED_GARLIC = RecipeDefinition(Items.GARLIC_1550, Items.BOWL_1923, Items.CHOPPED_GARLIC_7074, requiresKnife = true,  message = "You chop the garlic into the bowl.")
    val CHOPPED_TOMATO = RecipeDefinition(Items.TOMATO_1982, Items.BOWL_1923, Items.CHOPPED_TOMATO_1869, requiresKnife = true,  message = "You chop the tomato into the bowl.")
    val SLICED_MUSHROOMS = RecipeDefinition(Items.MUSHROOM_6004, Items.BOWL_1923, Items.SLICED_MUSHROOMS_7080, requiresKnife = true,  message = "You slice the mushrooms into the bowl.")
    val MINCED_MEAT = RecipeDefinition(Items.COOKED_MEAT_2142, Items.BOWL_1923, Items.MINCED_MEAT_7070, requiresKnife = true,  message = "You chop the meat into the bowl.")
    val SPICY_SAUCE = RecipeDefinition(Items.CHOPPED_GARLIC_7074, Items.GNOME_SPICE_2169, Items.SPICY_SAUCE_7072, 9, message = "You mix the ingredients to make spicy sauce.", xpReward = 25.0)
    val CHOPPED_SWEETCORN = RecipeDefinition(Items.COOKED_SWEETCORN_5988, Items.BOWL_1923, Items.SWEETCORN_7088, requiresKnife = true, requiredLevel = 67,  message = "You cut the sweetcorn into the bowl.")
    val UNCOOKED_EGG = RecipeDefinition(Items.EGG_1944, Items.BOWL_1923, Items.UNCOOKED_EGG_7076, message = "You carefully break the egg into the bowl.")
    val CHILLI_CON_CARNE = RecipeDefinition(Items.SPICY_SAUCE_7072, Items.MINCED_MEAT_7070, Items.CHILLI_CON_CARNE_7062, 11, message = "You mix the ingredients to make the topping.", returnsContainer = Items.BOWL_1923)
    val CHILLI_CON_CARNE_ALT = RecipeDefinition(Items.SPICY_SAUCE_7072, Items.COOKED_MEAT_2142, Items.CHILLI_CON_CARNE_7062, 11, requiresKnife = true, message = "You put the cut up meat into the bowl.")
    val TUNA_AND_CORN = RecipeDefinition(Items.SWEETCORN_7088, Items.TUNA_361, Items.TUNA_AND_CORN_7068, 67, requiresKnife = true, message = "You mix the tuna with the sweetcorn.")
    val TUNA_AND_CORN_ALT = RecipeDefinition(Items.CHOPPED_TUNA_7086, Items.COOKED_SWEETCORN_5988, Items.TUNA_AND_CORN_7068, requiredLevel = 67, message = "You mix the ingredients to make the topping.")
    val EGG_AND_TOMATO = RecipeDefinition(Items.SCRAMBLED_EGG_7078, Items.TOMATO_1982, Items.EGG_AND_TOMATO_7064, 23, message = "You mix the scrambled egg with the tomato.")
    val EGG_AND_TOMATO_ALT = RecipeDefinition(Items.SCRAMBLED_EGG_7078, Items.CHOPPED_TOMATO_1869, Items.EGG_AND_TOMATO_7064, requiredLevel = 23,  message = "You mix the scrambled egg with the chopped tomatoes.", returnsContainer = Items.BOWL_1923)
    val MUSHROOM_AND_ONION = RecipeDefinition(Items.FRIED_MUSHROOMS_7082, Items.FRIED_ONIONS_7084, Items.MUSHROOM_ONION_7066, 57, message = "You mix the fried onions and mushrooms.", returnsContainer = Items.BOWL_1923)
}
