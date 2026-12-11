package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Hot drink preparation recipes.
 */
internal object HotDrinks {
    /**
     * Bowl nettle.
     */
    val BOWL_NETTLE = CookableDefinition(Items.NETTLE_TEA_4239, Items.NETTLE_WATER_4237, Items.BOWL_1923, 20, 52.0, 78, 412, 78, 412, stopBurning = 54)

    /**
     * Bowl of hot water.
     */
    val BOWL_OF_HOT_WATER = CookableDefinition(Items.BOWL_OF_HOT_WATER_4456, Items.BOWL_OF_WATER_1921, Items.BOWL_1923, 0, 0.0, 128, 512, 128, 512)

    /**
     * Cup of hot water.
     */
    val CUP_OF_HOT_WATER = CookableDefinition(Items.CUP_OF_HOT_WATER_4460, Items.CUP_OF_WATER_4458, Items.EMPTY_CUP_1980, 0, 0.0, 128, 512, 128, 512)
    val NETTLE_WATER = RecipeDefinition(Items.NETTLES_4241, Items.BOWL_OF_WATER_1921, Items.NETTLE_WATER_4237, message = "You place the nettles into the bowl of water.")
    val NETTLE_TEA_MILKY = RecipeDefinition(Items.NETTLE_TEA_4239, Items.BUCKET_OF_MILK_1927, Items.NETTLE_TEA_4240, returnsContainer = Items.BUCKET_1925, message = "You add the milk to the nettle tea.")
    val NETTLE_TEA_MILKY_ALT = RecipeDefinition(Items.CUP_OF_TEA_4245, Items.BUCKET_OF_MILK_1927, Items.CUP_OF_TEA_4246, returnsContainer = Items.BUCKET_1925, message = "You add the milk to the tea.")
    val NETTLE_TEA_MILKY_CUP = RecipeDefinition(Items.CUP_OF_TEA_4242, Items.BUCKET_OF_MILK_1927, Items.CUP_OF_TEA_4243, returnsContainer = Items.BUCKET_1925, message = "You add the milk to the tea.")
    val NETTLE_TEA_CUP = RecipeDefinition(Items.NETTLE_TEA_4239, Items.EMPTY_CUP_1980, Items.CUP_OF_TEA_4242, returnsContainer = Items.BOWL_1923, message = "You fill the cup with nettle tea.")
    val NETTLE_TEA_CUP_ALT = RecipeDefinition(Items.NETTLE_TEA_4240, Items.EMPTY_CUP_1980, Items.CUP_OF_TEA_4243, returnsContainer = Items.BOWL_1923, message = "You fill the cup with the tea.")
    val NETTLE_TEA_PORCELAIN_CUP = RecipeDefinition(Items.NETTLE_TEA_4239,  Items.PORCELAIN_CUP_4244, Items.CUP_OF_TEA_4245, returnsContainer = Items.BOWL_1923, message = "You pour the nettle tea into the porcelain cup.")
    val NETTLE_TEA_MILKY_PORCELAIN_CUP = RecipeDefinition(Items.NETTLE_TEA_4240, Items.PORCELAIN_CUP_4244, Items.CUP_OF_TEA_4246, returnsContainer = Items.BOWL_1923, message = "You pour the tea into the porcelain cup.")
}
