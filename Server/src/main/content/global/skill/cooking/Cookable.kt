package content.global.skill.cooking

import content.global.skill.cooking.cookables.BakedPotato
import content.global.skill.cooking.cookables.Bread
import content.global.skill.cooking.cookables.Brewing
import content.global.skill.cooking.cookables.Cake
import content.global.skill.cooking.cookables.CookableDefinition
import content.global.skill.cooking.cookables.Fish
import content.global.skill.cooking.cookables.HotDrinks
import content.global.skill.cooking.cookables.Meat
import content.global.skill.cooking.cookables.Miscellaneous
import content.global.skill.cooking.cookables.Pies
import content.global.skill.cooking.cookables.Pizza
import content.global.skill.cooking.cookables.PotatoToppings
import content.global.skill.cooking.cookables.Snails
import content.global.skill.cooking.cookables.Stew
import core.game.node.item.Item
import shared.consts.Items

/**
 * Represents the cook data.
 */
enum class Cookable(
    val cooked: Int,
    val raw: Int,
    val burnt: Int,
    val level: Int,
    val experience: Double,
    val low: Int,
    val high: Int,
    val lowRange: Int,
    val highRange: Int,
    val stopBurning: Int? = null,
    val gauntletStopBurning: Int? = null,
    val rangeStopBurning: Int? = stopBurning,
    val lumbridgeStopBurning: Int? = rangeStopBurning
) {
    CHICKEN(Meat.CHICKEN),
    UGTHANKI(Meat.UGTHANKI),
    TURKEY_DRUMSTICK(Meat.TURKEY_DRUMSTICK),
    TURKEY(Meat.TURKEY),
    RABBIT(Meat.RABBIT),
    CRAB(Meat.CRAB),
    CHOMPY(Meat.CHOMPY),
    JUBBLY(Meat.JUBBLY),
    CRAYFISH(Fish.CRAYFISH),
    SHRIMP(Fish.SHRIMP),
    KARAMBWANJI(Fish.KARAMBWANJI),
    SARDINE(Fish.SARDINE),
    ANCHOVIES(Fish.ANCHOVIES),
    HERRING(Fish.HERRING),
    MACKEREL(Fish.MACKEREL),
    TROUT(Fish.TROUT),
    COD(Fish.COD),
    PIKE(Fish.PIKE),
    SALMON(Fish.SALMON),
    SLIMY_EEL(Fish.SLIMY_EEL),
    TUNA(Fish.TUNA),
    RAINBOW_FISH(Fish.RAINBOW_FISH),
    CAVE_EEL(Fish.CAVE_EEL),
    LOBSTER(Fish.LOBSTER),
    GIANT_CARP(Fish.GIANT_CARP),
    BASS(Fish.BASS),
    SWORDFISH(Fish.SWORDFISH),
    LAVA_EEL(Fish.LAVA_EEL),
    MONKFISH(Fish.MONKFISH),
    SHARK(Fish.SHARK),
    SEA_TURTLE(Fish.SEA_TURTLE),
    MANTA_RAY(Fish.MANTA_RAY),
    CAVEFISH(Fish.CAVEFISH),
    FISHCAKE(Cake.FISHCAKE),
    ROCKTAIL(Fish.ROCKTAIL),
    KARAMBWAN(Fish.KARAMBWAN),
    POISON_KARAMBWAN(Fish.POISON_KARAMBWAN),
    THIN_SNAIL(Snails.THIN_SNAIL),
    LEAN_SNAIL(Snails.LEAN_SNAIL),
    FAT_SNAIL(Snails.FAT_SNAIL),
    BREAD(Bread.BREAD),
    PITTA_BREAD(Bread.PITTA_BREAD),
    CAKE(Cake.CAKE),
    BEEF(Meat.BEEF),
    RAT_MEAT(Meat.RAT_MEAT),
    BEAR_MEAT(Meat.BEAR_MEAT),
    YAK_MEAT(Meat.YAK_MEAT),
    SKEWER_CHOMPY(Meat.SKEWER_CHOMPY),
    SKEWER_ROAST_RABBIT(Meat.SKEWER_ROAST_RABBIT),
    SKEWER_ROAST_BIRD(Meat.SKEWER_ROAST_BIRD),
    SKEWER_ROAST_BEAST(Meat.SKEWER_ROAST_BEAST),
    SPIDER_STICK(Meat.SPIDER_STICK),
    SPIDER_SHAFT(Meat.SPIDER_SHAFT),
    REDBERRY_PIE(Pies.REDBERRY_PIE),
    MEAT_PIE(Pies.MEAT_PIE),
    MUD_PIE(Pies.MUD_PIE),
    APPLE_PIE(Pies.APPLE_PIE),
    GARDEN_PIE(Pies.GARDEN_PIE),
    FISH_PIE(Pies.FISH_PIE),
    ADMIRAL_PIE(Pies.ADMIRAL_PIE),
    WILD_PIE(Pies.WILD_PIE),
    SUMMER_PIE(Pies.SUMMER_PIE),
    PIZZA_PLAIN(Pizza.PIZZA_PLAIN),
    BOWL_STEW(Stew.BOWL_STEW),
    BOWL_CURRY(Stew.BOWL_CURRY),
    BOWL_NETTLE(HotDrinks.BOWL_NETTLE),
    BOWL_OF_HOT_WATER(HotDrinks.BOWL_OF_HOT_WATER),
    BOWL_EGG(PotatoToppings.BOWL_EGG),
    BOWL_ONION(PotatoToppings.BOWL_ONION),
    BOWL_MUSHROOM(PotatoToppings.BOWL_MUSHROOM),
    BAKED_POTATO(BakedPotato.BAKED_POTATO),
    CUP_OF_HOT_WATER(HotDrinks.CUP_OF_HOT_WATER),
    SWEETCORN(PotatoToppings.SWEETCORN),
    BARLEY_MALT(Brewing.BARLEY_MALT),
    RAW_OOMLIE(Meat.RAW_OOMLIE),
    OOMLIE_WRAP(Meat.OOMLIE_WRAP),
    SEAWEED(Miscellaneous.SEAWEED),
    SINEW(Meat.SINEW),
    SWAMP_PASTE(Miscellaneous.SWAMP_PASTE),
    SWAMP_WEED(Miscellaneous.SWAMP_WEED);

    private constructor(definition: CookableDefinition) : this(
        definition.cooked,
        definition.raw,
        definition.burnt,
        definition.level,
        definition.experience,
        definition.low,
        definition.high,
        definition.lowRange,
        definition.highRange,
        definition.stopBurning,
        definition.gauntletStopBurning,
        definition.rangeStopBurning,
        definition.lumbridgeStopBurning
    )

    companion object {
        /**
         * Maps raw item IDs to [Cookable].
         */
        val cookingMap = HashMap<Int, Cookable>()

        /**
         * Maps cooked item IDs for intentional burns.
         */
        val intentionalBurnMap = HashMap<Int, Cookable?>()

        /**
         * Cooking gauntlet success parameters: [low, high].
         */
        val gauntletValues = HashMap<Int, IntArray>()

        /**
         * Lumbridge range success parameters: [low, high].
         */
        val lumbridgeRangeValues = HashMap<Int, IntArray>()


        init {
            for (item in values()) {
                if (item.raw > 0) cookingMap.putIfAbsent(item.raw, item)
            }

            intentionalBurnMap[Items.COOKED_MEAT_2142] = BEEF
            intentionalBurnMap[Items.COOKED_CHICKEN_2140] = CHICKEN

            gauntletValues[Items.RAW_LOBSTER_377] = intArrayOf(55, 368)
            gauntletValues[Items.RAW_SWORDFISH_371] = intArrayOf(30, 310)
            gauntletValues[Items.RAW_MONKFISH_7944] = intArrayOf(24, 290)
            gauntletValues[Items.RAW_SHARK_383] = intArrayOf(15, 270)
            gauntletValues[Items.RAW_CAVEFISH_15264] = intArrayOf(15, 270)

            lumbridgeRangeValues[Items.BREAD_DOUGH_2307] = intArrayOf(128, 512)
            lumbridgeRangeValues[Items.RAW_BEEF_2132] = intArrayOf(138, 532)
            lumbridgeRangeValues[Items.RAW_RAT_MEAT_2134] = intArrayOf(138, 532)
            lumbridgeRangeValues[Items.RAW_BEAR_MEAT_2136] = intArrayOf(138, 532)
            lumbridgeRangeValues[Items.RAW_YAK_MEAT_10816] = intArrayOf(138, 532)
            lumbridgeRangeValues[Items.RAW_CHICKEN_2138] = intArrayOf(138, 532)
            lumbridgeRangeValues[Items.RAW_SHRIMPS_317] = intArrayOf(138, 532)
            lumbridgeRangeValues[Items.RAW_ANCHOVIES_321] = intArrayOf(138, 532)
            lumbridgeRangeValues[Items.RAW_SARDINE_327] = intArrayOf(128, 512)
            lumbridgeRangeValues[Items.RAW_HERRING_345] = intArrayOf(118, 492)
            lumbridgeRangeValues[Items.RAW_MACKEREL_353] = intArrayOf(108, 472)
            lumbridgeRangeValues[Items.UNCOOKED_BERRY_PIE_2321] = intArrayOf(108, 462)
            lumbridgeRangeValues[Items.THIN_SNAIL_3363] = intArrayOf(103, 464)
            lumbridgeRangeValues[Items.RAW_TROUT_335] = intArrayOf(98, 452)
            lumbridgeRangeValues[Items.LEAN_SNAIL_3365] = intArrayOf(95, 448)
            lumbridgeRangeValues[Items.RAW_COD_341] = intArrayOf(93, 442)
            lumbridgeRangeValues[Items.RAW_PIKE_349] = intArrayOf(88, 432)
            lumbridgeRangeValues[Items.UNCOOKED_MEAT_PIE_2319] = intArrayOf(88, 432)
            lumbridgeRangeValues[Items.FAT_SNAIL_3367] = intArrayOf(83, 422)
            lumbridgeRangeValues[Items.UNCOOKED_STEW_2001] = intArrayOf(78, 412)
            lumbridgeRangeValues[Items.RAW_SALMON_331] = intArrayOf(78, 402)
            lumbridgeRangeValues[Items.RAW_GIANT_CARP_338] = intArrayOf(78, 402)
        }

        /**
         * Gets [Cookable] by raw item id.
         */
        @JvmStatic
        fun forId(id: Int): Cookable? = cookingMap[id]

        /**
         * Gets burnt version of the item by raw id.
         */
        fun getBurnt(id: Int): Item = Item(cookingMap[id]!!.burnt)

        /**
         * Checks if item id is intentionally burnable.
         */
        fun intentionalBurn(id: Int): Boolean = intentionalBurnMap[id] != null

        /**
         * Gets intentionally burnt item by cooked id.
         */
        fun getIntentionalBurn(id: Int): Item = Item(intentionalBurnMap[id]!!.burnt)
    }
}
