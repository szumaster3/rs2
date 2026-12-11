package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Fish and seafood cooking recipes.
 */
internal object Fish {
    val CRAYFISH = CookableDefinition(Items.CRAYFISH_13433, Items.RAW_CRAYFISH_13435, Items.BURNT_CRAYFISH_13437, 1, 30.0, 128, 512, 128, 512, stopBurning = 34)
    val SHRIMP = CookableDefinition(Items.SHRIMPS_315, Items.RAW_SHRIMPS_317, Items.BURNT_SHRIMP_7954, 1, 30.0, 128, 512, 128, 512, stopBurning = 34, lumbridgeStopBurning = 31)
    val KARAMBWANJI = CookableDefinition(Items.KARAMBWANJI_3151, Items.RAW_KARAMBWANJI_3150, Items.ASHES_592, 1, 10.0, 200, 400, 200, 400)
    val SARDINE = CookableDefinition(Items.SARDINE_325, Items.RAW_SARDINE_327, Items.BURNT_FISH_369, 1, 40.0, 118, 492, 118, 492, stopBurning = 38, lumbridgeStopBurning = 34)
    val ANCHOVIES = CookableDefinition(Items.ANCHOVIES_319, Items.RAW_ANCHOVIES_321, Items.BURNT_FISH_323, 1, 30.0, 128, 512, 128, 512, stopBurning = 34, lumbridgeStopBurning = 31)
    val HERRING = CookableDefinition(Items.HERRING_347, Items.RAW_HERRING_345, Items.BURNT_FISH_357, 5, 50.0, 108, 472, 108, 472, stopBurning = 41, lumbridgeStopBurning = 38)
    val MACKEREL = CookableDefinition(Items.MACKEREL_355, Items.RAW_MACKEREL_353, Items.BURNT_FISH_357, 10, 60.0, 98, 452, 98, 452, stopBurning = 45, lumbridgeStopBurning = 41)
    val TROUT = CookableDefinition(Items.TROUT_333, Items.RAW_TROUT_335, Items.BURNT_FISH_343, 15, 70.0, 88, 432, 88, 432, stopBurning = 49, lumbridgeStopBurning = 45)
    val COD = CookableDefinition(Items.COD_339, Items.RAW_COD_341, Items.BURNT_FISH_343, 18, 75.0, 83, 422, 88, 432, stopBurning = 51, rangeStopBurning = 49, lumbridgeStopBurning = 47)
    val PIKE = CookableDefinition(Items.PIKE_351, Items.RAW_PIKE_349, Items.BURNT_FISH_343, 20, 80.0, 78, 412, 78, 412, stopBurning = 54, lumbridgeStopBurning = 49)
    val SALMON = CookableDefinition(Items.SALMON_329, Items.RAW_SALMON_331, Items.BURNT_FISH_343, 25, 90.0, 68, 392, 68, 392, stopBurning = 58, lumbridgeStopBurning = 55)
    val SLIMY_EEL = CookableDefinition(Items.COOKED_SLIMY_EEL_3381, Items.SLIMY_EEL_3379, Items.BURNT_EEL_3383, 28, 95.0, 63, 382, 63, 382, stopBurning = 61)
    val TUNA = CookableDefinition(Items.TUNA_361, Items.RAW_TUNA_359, Items.BURNT_FISH_367, 30, 100.0, 58, 372, 58, 372, stopBurning = 63)
    val RAINBOW_FISH = CookableDefinition(Items.RAINBOW_FISH_10136, Items.RAW_RAINBOW_FISH_10138, Items.BURNT_RAINBOW_FISH_10140, 35, 110.0, 56, 370, 56, 370, stopBurning = 64)
    val CAVE_EEL = CookableDefinition(Items.CAVE_EEL_5003, Items.RAW_CAVE_EEL_5001, Items.BURNT_CAVE_EEL_5002, 38, 115.0, 38, 332, 38, 332, stopBurning = 74)
    val LOBSTER = CookableDefinition(Items.LOBSTER_379, Items.RAW_LOBSTER_377, Items.BURNT_LOBSTER_381, 40, 120.0, 38, 332, 38, 332, stopBurning = 74, gauntletStopBurning = 64)
    val GIANT_CARP = CookableDefinition(Items.GIANT_CARP_337, Items.RAW_GIANT_CARP_338, Items.BURNT_FISH_343, 10, 0.0, 68, 392, 68, 392, stopBurning = 45, lumbridgeStopBurning = 41)
    val BASS = CookableDefinition(Items.BASS_365, Items.RAW_BASS_363, Items.BURNT_FISH_367, 43, 130.0, 33, 312, 33, 312, stopBurning = 79)
    val SWORDFISH = CookableDefinition(Items.SWORDFISH_373, Items.RAW_SWORDFISH_371, Items.BURNT_SWORDFISH_375, 45, 140.0, 18, 292, 30, 310, stopBurning = 86, gauntletStopBurning = 80, rangeStopBurning = 80)
    val LAVA_EEL = CookableDefinition(Items.LAVA_EEL_2149, Items.RAW_LAVA_EEL_2148, Items.BURNT_EEL_3383, 53, 30.0, 256, 256, 256, 256, stopBurning = 53)
    val MONKFISH = CookableDefinition(Items.MONKFISH_7946, Items.RAW_MONKFISH_7944, Items.BURNT_MONKFISH_7948, 62, 150.0, 11, 275, 13, 280, stopBurning = 92, gauntletStopBurning = 86, rangeStopBurning = 90)
    val SHARK = CookableDefinition(Items.SHARK_385, Items.RAW_SHARK_383, Items.BURNT_SHARK_387, 80, 210.0, 1, 202, 1, 232, gauntletStopBurning = 94)
    val SEA_TURTLE = CookableDefinition(Items.SEA_TURTLE_397, Items.RAW_SEA_TURTLE_395, Items.BURNT_SEA_TURTLE_399, 82, 212.0, 1, 202, 1, 222)
    val MANTA_RAY = CookableDefinition(Items.MANTA_RAY_391, Items.RAW_MANTA_RAY_389, Items.BURNT_MANTA_RAY_393, 91, 216.0, 1, 202, 1, 222)
    val CAVEFISH = CookableDefinition(Items.CAVEFISH_15266, Items.RAW_CAVEFISH_15264, Items.BURNT_CAVEFISH_15268, 88, 214.0, 1, 202, 1, 222, gauntletStopBurning = 95)
    val ROCKTAIL = CookableDefinition(Items.ROCKTAIL_15272, Items.RAW_ROCKTAIL_15270, Items.BURNT_ROCKTAIL_15274, 93, 225.0, 1, 202, 1, 222, gauntletStopBurning = 95)
    val KARAMBWAN = CookableDefinition(Items.COOKED_KARAMBWAN_3144, Items.RAW_KARAMBWAN_3142, Items.BURNT_KARAMBWAN_3148, 30, 190.0, 70, 255, 70, 255, stopBurning = 99)
    val POISON_KARAMBWAN = CookableDefinition(Items.POISON_KARAMBWAN_3146, Items.RAW_KARAMBWAN_3142, Items.BURNT_KARAMBWAN_3148, 1, 80.0, 70, 255, 70, 255, stopBurning = 99)
}