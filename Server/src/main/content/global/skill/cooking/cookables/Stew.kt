package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Stew and curry recipes.
 */
internal object Stew {
    val BOWL_STEW = CookableDefinition(Items.STEW_2003, Items.UNCOOKED_STEW_2001, Items.BURNT_STEW_2005, 25, 117.0, 68, 392, 68, 392, stopBurning = 58, lumbridgeStopBurning = 54)
    val BOWL_CURRY = CookableDefinition(Items.CURRY_2011, Items.UNCOOKED_CURRY_2009, Items.BURNT_CURRY_2013, 60, 280.0, 38, 332, 38, 332, stopBurning = 74)
    val INCOMPLETE_STEW_POTATO = RecipeDefinition(Items.POTATO_1942, Items.BOWL_OF_WATER_1921, Items.INCOMPLETE_STEW_1999, 25, message = "You cut up the potato and put it into the bowl.")
    val INCOMPLETE_STEW_MEAT = RecipeDefinition(Items.COOKED_MEAT_2142, Items.BOWL_OF_WATER_1921, Items.INCOMPLETE_STEW_1997, 25, message = "You cut up the meat and put it into the bowl.")
    val INCOMPLETE_STEW_MEAT_ALT = RecipeDefinition(Items.COOKED_CHICKEN_2140, Items.BOWL_OF_WATER_1921, Items.INCOMPLETE_STEW_1997, 25, message = "You cut up the meat and put it into the bowl.")
    val UNCOOKED_STEW_POTATO = RecipeDefinition(Items.POTATO_1942, Items.INCOMPLETE_STEW_1997, Items.UNCOOKED_STEW_2001, 25, message = "You cut up the potato and put it into the stew.")
    val UNCOOKED_STEW_MEAT = RecipeDefinition(Items.COOKED_MEAT_2142, Items.INCOMPLETE_STEW_1999, Items.UNCOOKED_STEW_2001, 25, message = "You cut up the meat and put it into the stew.")
    val UNCOOKED_STEW_MEAT_ALT = RecipeDefinition(Items.COOKED_CHICKEN_2140, Items.INCOMPLETE_STEW_1999, Items.UNCOOKED_STEW_2001, 25, message = "You cut up the meat and put it into the stew.")
    val UNCOOKED_STEW_SPICE = RecipeDefinition(Items.UNCOOKED_STEW_2001, Items.SPICE_2007, Items.UNCOOKED_CURRY_2009,60, message = "You mix the spice with the stew.")
}
