package content.global.skill.cooking.cookables

import core.game.node.item.Item
import shared.consts.Items

/**
 * Defines gnome cooking ingredients, preparation stages and rewards.
 * @author Ceikry (original gnome cooking plugins and interfaces)
 */
internal class GnomeCooking {
    object XP {
        const val BATTA = 40.0
        const val BATTA_TOAD = 72.0
        const val BOWL = 30.0
        const val CRUNCHY = 0.0
        const val CRUNCHY_SPECIAL = 30.0
        const val GARNISH_CRUNCHY = 40.0
    }

    val battaCookMap = mapOf(
        Items.RAW_BATTA_2250       to Items.HALF_BAKED_BATTA_2249,
        Items.HALF_MADE_BATTA_9478 to Items.UNFINISHED_BATTA_9479,
        Items.HALF_MADE_BATTA_9480 to Items.UNFINISHED_BATTA_9481,
        Items.HALF_MADE_BATTA_9483 to Items.UNFINISHED_BATTA_9484,
        Items.HALF_MADE_BATTA_9485 to Items.UNFINISHED_BATTA_9486,
        Items.HALF_MADE_BATTA_9482 to Items.TOAD_BATTA_2255
    )

    val bowlCookMap = mapOf(
        Items.RAW_GNOMEBOWL_2178  to Items.HALF_BAKED_BOWL_2177,
        Items.HALF_MADE_BOWL_9558 to Items.UNFINISHED_BOWL_9560,
        Items.HALF_MADE_BOWL_9559 to Items.TANGLED_TOADS_LEGS_2187,
        Items.HALF_MADE_BOWL_9561 to Items.UNFINISHED_BOWL_9562,
        Items.HALF_MADE_BOWL_9563 to Items.UNFINISHED_BOWL_9564
    )

    val crunchyCookMap = mapOf(
        Items.HALF_MADE_CRUNCHY_9577 to Items.UNFINISHED_CRUNCHY_9578,
        Items.HALF_MADE_CRUNCHY_9579 to Items.UNFINISHED_CRUNCHY_9580,
        Items.HALF_MADE_CRUNCHY_9581 to Items.UNFINISHED_CRUNCHY_9582,
        Items.HALF_MADE_CRUNCHY_9583 to Items.UNFINISHED_CRUNCHY_9584,
        Items.RAW_CRUNCHIES_2202     to Items.HALF_BAKED_CRUNCHY_2201
    )

    val equaBattasMap = mapOf(
        Items.UNFINISHED_BATTA_9486 to Items.WORM_BATTA_2253,
        Items.UNFINISHED_BATTA_9484 to Items.VEGETABLE_BATTA_2281,
        Items.UNFINISHED_BATTA_9479 to Items.CHEESE_PLUS_TOM_BATTA_2259
    )

    val crunchyRecipeMap = mapOf(
        Pair(Items.CHOCOLATE_DUST_1975, Items.UNFINISHED_CRUNCHY_9578) to Items.CHOCCHIP_CRUNCHIES_2209,
        Pair(Items.GNOME_SPICE_2169,    Items.UNFINISHED_CRUNCHY_9584) to Items.WORM_CRUNCHIES_2205,
        Pair(Items.GNOME_SPICE_2169,    Items.UNFINISHED_CRUNCHY_9580) to Items.SPICY_CRUNCHIES_2213,
        Pair(Items.EQUA_LEAVES_2128,    Items.UNFINISHED_CRUNCHY_9582) to Items.TOAD_CRUNCHIES_2217
    )

    val bowlRecipeMap = mapOf(
        Pair(Items.EQUA_LEAVES_2128, Items.UNFINISHED_BOWL_9562) to Items.VEG_BALL_2195,
        Pair(Items.EQUA_LEAVES_2128, Items.UNFINISHED_BOWL_9564) to Items.WORM_HOLE_2191
    )

    val cocktailMap = mapOf(
        Items.MIXED_SATURDAY_9572 to Items.MIXED_SATURDAY_9573,
        Items.MIXED_DRAGON_9576   to Items.DRUNK_DRAGON_2092
    )

    val doughFillRecipeMap = mapOf(
        Items.BATTA_TIN_2164        to Items.RAW_BATTA_2250,
        Items.GNOMEBOWL_MOULD_2166  to Items.RAW_GNOMEBOWL_2178,
        Items.CRUNCHY_TRAY_2165     to Items.RAW_CRUNCHIES_2202
    )

    val chocolateBombBases = listOf(Items.POT_OF_CREAM_2130, Items.CHOCOLATE_DUST_1975)
    val chocolateBombRecipe = Items.UNFINISHED_BOWL_9560 to Items.CHOCOLATE_BOMB_2185

    data class MixerData(val productId: Int, val requiredItems: IntArray)

    val mixerMap = hashMapOf(
        Items.MIXED_BLIZZARD_9566  to MixerData(Items.WIZARD_BLIZZARD_9508, intArrayOf(Items.PINEAPPLE_CHUNKS_2116, Items.LIME_SLICES_2124)),
        Items.MIXED_SGG_9567       to MixerData(Items.SHORT_GREEN_GUY_9510, intArrayOf(Items.LIME_SLICES_2124, Items.EQUA_LEAVES_2128)),
        Items.MIXED_BLAST_9568     to MixerData(Items.FRUIT_BLAST_9514, intArrayOf(Items.LEMON_SLICES_2106)),
        Items.MIXED_PUNCH_9569     to MixerData(Items.PINEAPPLE_PUNCH_9512, intArrayOf(Items.LIME_CHUNKS_2122, Items.PINEAPPLE_CHUNKS_2116, Items.ORANGE_SLICES_2112)),
        Items.MIXED_BLURBERRY_SPECIAL_9570 to MixerData(Items.BLURBERRY_SPECIAL_9520, intArrayOf(Items.LEMON_CHUNKS_2104, Items.ORANGE_CHUNKS_2110, Items.EQUA_LEAVES_2128, Items.LIME_SLICES_2124)),
        Items.MIXED_SATURDAY_9571  to MixerData(Items.MIXED_SATURDAY_9572, intArrayOf()),
        Items.MIXED_DRAGON_9574    to MixerData(Items.MIXED_DRAGON_9575, intArrayOf())
    )

    val finishCocktails = mapOf(
        Items.MIXED_SATURDAY_9573 to (Items.CHOC_SATURDAY_2074 to arrayOf(Items.CHOCOLATE_DUST_1975, Items.POT_OF_CREAM_2130)), // unfinished choc sat -> finished
        Items.MIXED_DRAGON_9575   to (Items.MIXED_DRAGON_9576 to arrayOf(Items.PINEAPPLE_CHUNKS_2116, Items.POT_OF_CREAM_2130))   // unfinished drunk drag -> finished
    )

    data class ProductData(val productId: Int, val previewId: Int, val levelReq: Int, val experience: Double = 0.0, val requiredItems: Array<Item>, val needsSpice: Boolean = false, val isBowl: Boolean = false, val isBatta: Boolean = false, val isCocktail: Boolean = false, val isCrunchy: Boolean = false)


    companion object {
        val bowlMap = mapOf(
            3  to ProductData(Items.HALF_MADE_BOWL_9563, 9547, 30, 0.0, arrayOf(Item(Items.KING_WORM_2162, 4), Item(Items.ONION_1957, 2)), needsSpice = true, isBowl = true),
            12 to ProductData(Items.HALF_MADE_BOWL_9561, 9549, 35, 0.0, arrayOf(Item(Items.POTATO_1942, 2), Item(Items.ONION_1957, 2)), needsSpice = true, isBowl = true),
            21 to ProductData(Items.HALF_MADE_BOWL_9559, 9551, 40, 0.0, arrayOf(Item(Items.TOADS_LEGS_2152, 4), Item(Items.CHEESE_1985, 2), Item(Items.DWELLBERRIES_2126), Item(Items.EQUA_LEAVES_2128, 2)), needsSpice = true, isBowl = true),
            34 to ProductData(Items.HALF_MADE_BOWL_9558, 9553, 42, 0.0, arrayOf(Item(Items.CHOCOLATE_BAR_1973, 4), Item(Items.EQUA_LEAVES_2128)), isBowl = true)
        )

        val battaMap = mapOf(
            3  to ProductData(Items.HALF_MADE_BATTA_9480, 9527, 25, 40.0, arrayOf(Item(Items.PINEAPPLE_CHUNKS_2116), Item(Items.ORANGE_CHUNKS_2110), Item(Items.LIME_CHUNKS_2122), Item(Items.EQUA_LEAVES_2128, 4)), needsSpice = false, isBatta = true),
            14 to ProductData(Items.HALF_MADE_BATTA_9482, 9529, 26, 40.0, arrayOf(Item(Items.EQUA_LEAVES_2128), Item(Items.TOADS_LEGS_2152), Item(Items.CHEESE_1985)), needsSpice = true, isBatta = true),
            25 to ProductData(Items.HALF_MADE_BATTA_9485, 9531, 27, 40.0, arrayOf(Item(Items.KING_WORM_2162), Item(Items.CHEESE_1985)), needsSpice = true, isBatta = true),
            34 to ProductData(Items.HALF_MADE_BATTA_9483, 9533, 28, 40.0, arrayOf(Item(Items.TOMATO_1982, 2), Item(Items.ONION_1957), Item(Items.CABBAGE_1965), Item(Items.DWELLBERRIES_2126), Item(Items.CHEESE_1985)), isBatta = true),
            47 to ProductData(Items.HALF_MADE_BATTA_9478, 9535, 29, 40.0, arrayOf(Item(Items.TOMATO_1982), Item(Items.CHEESE_1985)), isBatta = true)
        )

        val cocktailMap = mapOf(
            3  to ProductData(Items.MIXED_BLIZZARD_9566, 9508, 18, 110.0, arrayOf(Item(Items.VODKA_2015, 2), Item(Items.GIN_2019), Item(Items.ORANGE_2108), Item(Items.LIME_2120), Item(Items.LEMON_2102)), isCocktail = true),
            16 to ProductData(Items.MIXED_SGG_9567, 9510, 20, 120.0, arrayOf(Item(Items.VODKA_2015), Item(Items.LIME_2120, 3)), isCocktail = true),
            23 to ProductData(Items.MIXED_BLAST_9568, 9514, 6, 50.0, arrayOf(Item(Items.PINEAPPLE_2114), Item(Items.LEMON_2102), Item(Items.ORANGE_2108)), isCocktail = true),
            32 to ProductData(Items.MIXED_PUNCH_9569, 9512, 8, 70.0, arrayOf(Item(Items.PINEAPPLE_2114, 2), Item(Items.ORANGE_2108), Item(Items.LEMON_2102)), isCocktail = true),
            41 to ProductData(Items.MIXED_DRAGON_9574, 9516, 32, 160.0, arrayOf(Item(Items.VODKA_2015), Item(Items.GIN_2019), Item(Items.DWELLBERRIES_2126)), isCocktail = true),
            50 to ProductData(Items.MIXED_SATURDAY_9571, 9518, 33, 170.0, arrayOf(Item(Items.WHISKY_2017), Item(Items.EQUA_LEAVES_2128), Item(Items.BUCKET_OF_MILK_1927), Item(Items.CHOCOLATE_BAR_1973)), isCocktail = true),
            61 to ProductData(Items.MIXED_BLURBERRY_SPECIAL_9570, 9520, 37, 180.0, arrayOf(Item(Items.VODKA_2015), Item(Items.BRANDY_2021), Item(Items.GIN_2019), Item(Items.ORANGE_2108), Item(Items.LEMON_2102, 2)), isCocktail = true)
        )

        val crunchyMap = mapOf(
            3  to ProductData(Items.HALF_MADE_CRUNCHY_9581, 9538, 10, 30.0, arrayOf(Item(Items.TOADS_LEGS_2152, 2)), needsSpice = true, isCrunchy = true),
            10 to ProductData(Items.HALF_MADE_CRUNCHY_9579, 9540, 12, 30.0, arrayOf(Item(Items.EQUA_LEAVES_2128, 2)), needsSpice = true, isCrunchy = true),
            17 to ProductData(Items.HALF_MADE_CRUNCHY_9583, 9542, 14, 30.0, arrayOf(Item(Items.EQUA_LEAVES_2128), Item(Items.KING_WORM_2162, 2)), needsSpice = true, isCrunchy = true),
            26 to ProductData(Items.HALF_MADE_CRUNCHY_9577, 9544, 16, 30.0, arrayOf(Item(Items.CHOCOLATE_BAR_1973, 2)), needsSpice = true, isCrunchy = true)
        )
    }
}
