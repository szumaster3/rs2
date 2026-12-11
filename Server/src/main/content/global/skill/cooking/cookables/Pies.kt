package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Pie preparation and baking recipes.
 */
internal object Pies {
    val REDBERRY_PIE = CookableDefinition(Items.REDBERRY_PIE_2325, Items.UNCOOKED_BERRY_PIE_2321, Items.BURNT_PIE_2329, 10, 78.0, 0, 0, 98, 452, stopBurning = 45, lumbridgeStopBurning = 42)
    val MEAT_PIE = CookableDefinition(Items.MEAT_PIE_2327, Items.UNCOOKED_MEAT_PIE_2319, Items.BURNT_PIE_2329, 20, 110.0, 0, 0, 78, 412, stopBurning = 54, lumbridgeStopBurning = 49)
    val MUD_PIE = CookableDefinition(Items.MUD_PIE_7170, Items.RAW_MUD_PIE_7168, Items.BURNT_PIE_2329, 29, 128.0, 0, 0, 58, 372, stopBurning = 63)
    val APPLE_PIE = CookableDefinition(Items.APPLE_PIE_2323, Items.UNCOOKED_APPLE_PIE_2317, Items.BURNT_PIE_2329, 30, 130.0, 0, 0, 58, 372, stopBurning = 63)
    val GARDEN_PIE = CookableDefinition(Items.GARDEN_PIE_7178, Items.RAW_GARDEN_PIE_7176, Items.BURNT_PIE_2329, 34, 128.0, 0, 0, 48, 352, stopBurning = 68)
    val FISH_PIE = CookableDefinition(Items.FISH_PIE_7188, Items.RAW_FISH_PIE_7186, Items.BURNT_PIE_2329, 47, 164.0, 0, 0, 38, 332, stopBurning = 74)
    val ADMIRAL_PIE = CookableDefinition(Items.ADMIRAL_PIE_7198, Items.RAW_ADMIRAL_PIE_7196, Items.BURNT_PIE_2329, 70, 210.0, 0, 0, 15, 270, stopBurning = 94)
    val WILD_PIE = CookableDefinition(Items.WILD_PIE_7208, Items.RAW_WILD_PIE_7206, Items.BURNT_PIE_2329, 85, 240.0, 0, 0, 1, 222)
    val SUMMER_PIE = CookableDefinition(Items.SUMMER_PIE_7218, Items.RAW_SUMMER_PIE_7216, Items.BURNT_PIE_2329, 95, 260.0, 0, 0, 1, 212)
    val PIE_SHELL_FIRST_PART = RecipeDefinition(Items.PASTRY_DOUGH_1953, Items.PIE_DISH_2313, Items.PIE_SHELL_2315, message = "You put the pastry dough into the pie dish to make a pie shell.")
    val UNCOOKED_BERRY_PIE_FIRST_PART = RecipeDefinition(Items.REDBERRIES_1951, Items.PIE_SHELL_2315, Items.UNCOOKED_BERRY_PIE_2321, 10, message = "You fill the pie with redberries.")
    val UNCOOKED_MEAT_PIE_FIRST_PART = RecipeDefinition(Items.COOKED_MEAT_2142, Items.PIE_SHELL_2315, Items.UNCOOKED_MEAT_PIE_2319, 20, message = "You fill the pie with cooked meat.")
    val UNCOOKED_MEAT_PIE_ALT_FIRST_PART = RecipeDefinition(Items.COOKED_CHICKEN_2140, Items.PIE_SHELL_2315, Items.UNCOOKED_MEAT_PIE_2319, 20, message = "You fill the pie with cooked meat.")
    val MUD_PIE_FIRST_PART = RecipeDefinition(Items.COMPOST_6032, Items.PIE_SHELL_2315, Items.PART_MUD_PIE_7164, 29, message = "You fill the pie with compost.", returnsContainer = Items.BUCKET_1925)
    val UNCOOKED_APPLE_PIE = RecipeDefinition(Items.COOKING_APPLE_1955, Items.PIE_SHELL_2315, Items.UNCOOKED_APPLE_PIE_2317, 30, message = "You fill the pie with apple slices.")
    val GARDEN_PIE_FIRST_PART = RecipeDefinition(Items.TOMATO_1982, Items.PIE_SHELL_2315, Items.PART_GARDEN_PIE_7172, 34, message = "You fill the pie with tomato.")
    val FISH_PIE_FIRST_PART = RecipeDefinition(Items.TROUT_333, Items.PIE_SHELL_2315, Items.PART_FISH_PIE_7182, 47, message = "You fill the pie with trout.")
    val ADMIRAL_PIE_FIRST_PART = RecipeDefinition(Items.SALMON_329, Items.PIE_SHELL_2315, Items.PART_ADMIRAL_PIE_7192, 70, message = "You fill the pie with salmon.")
    val WILD_PIE_FIRST_PART = RecipeDefinition(Items.RAW_BEAR_MEAT_2136, Items.PIE_SHELL_2315, Items.PART_WILD_PIE_7202, 85, message = "You fill the pie with bear meat.")
    val SUMMER_PIE_FIRST_PART = RecipeDefinition(Items.STRAWBERRY_5504, Items.PIE_SHELL_2315, Items.PART_SUMMER_PIE_7212, 95, message = "You fill the pie with strawberry.")
    val PART_MUD_PIE_SECOND_PART = RecipeDefinition(Items.BUCKET_OF_WATER_1929, Items.PART_MUD_PIE_7164, Items.PART_MUD_PIE_7166, 29, message = "You add water to the mud pie.", returnsContainer = Items.BUCKET_1925)
    val PART_GARDEN_PIE_SECOND_PART = RecipeDefinition(Items.ONION_1957, Items.PART_GARDEN_PIE_7172, Items.PART_GARDEN_PIE_7174, 34, message = "You add onion to the garden pie.")
    val PART_FISH_PIE_SECOND_PART = RecipeDefinition(Items.COD_339, Items.PART_FISH_PIE_7182, Items.PART_FISH_PIE_7184, 47, message = "You add cod to the fish pie.")
    val PART_ADMIRAL_PIE_SECOND_PART = RecipeDefinition(Items.TUNA_361, Items.PART_ADMIRAL_PIE_7192, Items.PART_ADMIRAL_PIE_7194, 70, message = "You add tuna to the admiral pie.")
    val PART_WILD_PIE_SECOND_PART = RecipeDefinition(Items.RAW_CHOMPY_2876, Items.PART_WILD_PIE_7202, Items.PART_WILD_PIE_7204, 85, message = "You add chompy to the wild pie.")
    val PART_SUMMER_PIE_SECOND_PART = RecipeDefinition(Items.WATERMELON_5982, Items.PART_SUMMER_PIE_7212, Items.PART_SUMMER_PIE_7214, 95, message = "You fill the pie with watermelon slices.")
    val RAW_MUD_PIE_SECOND_PART = RecipeDefinition(Items.CLAY_434, Items.PART_MUD_PIE_7166, Items.RAW_MUD_PIE_7168, 29, message = "You prepare a raw mud pie.")
    val RAW_GARDEN_PIE_SECOND_PART = RecipeDefinition(Items.CABBAGE_1965, Items.PART_GARDEN_PIE_7174, Items.RAW_GARDEN_PIE_7176, 34, message = "You prepare a raw garden pie.")
    val RAW_GARDEN_PIE_ALT_SECOND_PART = RecipeDefinition(Items.CABBAGE_1967, Items.PART_GARDEN_PIE_7174, Items.RAW_GARDEN_PIE_7176, 34, message = "You prepare a raw garden pie.")
    val RAW_WILD_PIE_SECOND_PART = RecipeDefinition(Items.RAW_RABBIT_3226, Items.PART_WILD_PIE_7204, Items.RAW_WILD_PIE_7206, 85, message = "You prepare a raw wild pie.")
    val RAW_SUMMER_PIE_SECOND_PART = RecipeDefinition(Items.COOKING_APPLE_1955, Items.PART_SUMMER_PIE_7214, Items.RAW_SUMMER_PIE_7216, 95, message = "You prepare a raw summer pie.")
    val RAW_ADMIRAL_PIE_SECOND_PART = RecipeDefinition(Items.POTATO_1942, Items.PART_ADMIRAL_PIE_7194, Items.RAW_ADMIRAL_PIE_7196, 70, message = "You prepare an admiral pie.")
    val RAW_FISH_PIE_SECOND_PART = RecipeDefinition(Items.POTATO_1942, Items.PART_FISH_PIE_7184, Items.RAW_FISH_PIE_7186, 47, message = "You prepare a fish pie.")
}
