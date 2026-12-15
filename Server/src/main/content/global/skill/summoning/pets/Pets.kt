package content.global.skill.summoning.pets

import core.api.log
import core.game.node.entity.player.Player
import core.tools.Log
import shared.consts.Items
import shared.consts.NPCs

private val CAT_FOOD = intArrayOf(Items.ANCHOVIES_319, Items.BASS_365, Items.BUCKET_OF_MILK_1927, Items.CHOCOLATEY_MILK_1977, Items.COD_339, Items.HERRING_347, Items.LOBSTER_379, Items.MACKEREL_355, Items.MANTA_RAY_391, Items.MONKFISH_7946, Items.PIKE_351, Items.RAW_ANCHOVIES_321, Items.RAW_BASS_363, Items.RAW_COD_341, Items.RAW_HERRING_345, Items.RAW_LOBSTER_377, Items.RAW_MACKEREL_353, Items.RAW_MANTA_RAY_389, Items.RAW_MONKFISH_7944, Items.RAW_PIKE_349, Items.RAW_SALMON_331, Items.RAW_SARDINE_327, Items.RAW_SEA_TURTLE_395, Items.RAW_SHARK_383, Items.RAW_SHRIMPS_317, Items.RAW_SWORDFISH_371, Items.RAW_TROUT_335, Items.RAW_TUNA_359, Items.SALMON_329, Items.SARDINE_325, Items.SEA_TURTLE_397, Items.SHARK_385, Items.SHRIMPS_315, Items.SWORDFISH_373, Items.TROUT_333, Items.TUNA_361)
private val DOG_FOOD = intArrayOf(Items.RAW_BEEF_2132, Items.RAW_RAT_MEAT_2134, Items.RAW_BEAR_MEAT_2136, Items.RAW_CHICKEN_2138, Items.RAW_YAK_MEAT_10816, Items.RAW_BEAST_MEAT_9986, Items.RAW_BIRD_MEAT_9978, Items.BONES_526)
private val PLATYPUS_FOOD = intArrayOf(Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, Items.RAW_ANCHOVIES_321, Items.RAW_BASS_363, Items.RAW_COD_341, Items.RAW_HERRING_345, Items.RAW_LOBSTER_377, Items.RAW_MACKEREL_353, Items.RAW_MANTA_RAY_389, Items.RAW_MONKFISH_7944, Items.RAW_PIKE_349, Items.RAW_SALMON_331, Items.RAW_SARDINE_327, Items.RAW_SEA_TURTLE_395, Items.RAW_SHARK_383, Items.RAW_SHRIMPS_317, Items.RAW_SWORDFISH_371, Items.RAW_TROUT_335, Items.RAW_TUNA_359)
private val RACCOON_FOOD = intArrayOf(Items.RAW_ANCHOVIES_321, Items.RAW_BASS_363, Items.RAW_COD_341, Items.RAW_HERRING_345, Items.RAW_LOBSTER_377, Items.RAW_MACKEREL_353, Items.RAW_MANTA_RAY_389, Items.RAW_MONKFISH_7944, Items.RAW_PIKE_349, Items.RAW_SALMON_331, Items.RAW_SARDINE_327, Items.RAW_SEA_TURTLE_395, Items.RAW_SHARK_383, Items.RAW_SHRIMPS_317, Items.RAW_SWORDFISH_371, Items.RAW_TROUT_335, Items.RAW_TUNA_359, Items.RAW_BEEF_2132, Items.RAW_RAT_MEAT_2134, Items.RAW_BEAR_MEAT_2136, Items.RAW_CHICKEN_2138, Items.RAW_YAK_MEAT_10816, Items.RAW_BEAST_MEAT_9986, Items.RAW_BIRD_MEAT_9978)
private val DRAGON_FOOD = intArrayOf(Items.RAW_BEEF_2132, Items.RAW_RAT_MEAT_2134, Items.RAW_BEAR_MEAT_2136, Items.RAW_CHICKEN_2138, Items.RAW_YAK_MEAT_10816, Items.RAW_BEAST_MEAT_9986, Items.RAW_BIRD_MEAT_9978, Items.RAW_ANCHOVIES_321, Items.RAW_BASS_363, Items.RAW_COD_341, Items.RAW_HERRING_345, Items.RAW_LOBSTER_377, Items.RAW_MACKEREL_353, Items.RAW_MANTA_RAY_389, Items.RAW_MONKFISH_7944, Items.RAW_PIKE_349, Items.RAW_SALMON_331, Items.RAW_SARDINE_327, Items.RAW_SEA_TURTLE_395, Items.RAW_SHARK_383, Items.RAW_SHRIMPS_317, Items.RAW_SWORDFISH_371, Items.RAW_TROUT_335, Items.RAW_TUNA_359)
private val FOOD = intArrayOf(Items.RAW_ANCHOVIES_321, Items.RAW_BASS_363, Items.RAW_COD_341, Items.RAW_HERRING_345, Items.RAW_LOBSTER_377, Items.RAW_MACKEREL_353, Items.RAW_MANTA_RAY_389, Items.RAW_MONKFISH_7944, Items.RAW_PIKE_349, Items.RAW_SALMON_331, Items.RAW_SARDINE_327, Items.RAW_SEA_TURTLE_395, Items.RAW_SHARK_383, Items.RAW_SHRIMPS_317, Items.RAW_SWORDFISH_371, Items.RAW_TROUT_335, Items.RAW_TUNA_359)

/**
 * Represents the Pets.
 * @author Emperor
 * @author Player Name
 */
enum class Pets(
    @JvmField val babyItemId: Int,
    @JvmField val grownItemId: Int,
    @JvmField val overgrownItemId: Int,
    @JvmField val babyNpcId: Int,
    @JvmField val grownNpcId: Int,
    @JvmField val overgrownNpcId: Int,
    @JvmField val growthRate: Double,
    @JvmField val summoningLevel: Int,
    @JvmField vararg val food: Int,
    private val menagerieBabyNpcId: Int = -1,
    private val menagerieGrownNpcId: Int = -1,
    private val menagerieOvergrownNpcId: Int = -1
) {
    GREY_AND_BLACK_CAT(Items.PET_KITTEN_1555, Items.PET_CAT_1561, Items.OVERGROWN_CAT_1567, NPCs.KITTENPET1_761, NPCs.GROWNCAT_768, NPCs.OVERGROWNCAT_774, 0.0154320987654321, 0, *CAT_FOOD, menagerieGrownNpcId = NPCs.POH_GROWNCAT_9272, menagerieOvergrownNpcId = NPCs.POH_OVERGROWNCAT_9288),
    WHITE_CAT(Items.PET_KITTEN_1556, Items.PET_CAT_1562, Items.OVERGROWN_CAT_1568, NPCs.KITTENPET_LIGHT_762, NPCs.GROWNCAT_LIGHT_769, NPCs.OVERGROWNCAT_LIGHT_775, 0.0154320987654321, 0, *CAT_FOOD, menagerieGrownNpcId = NPCs.POH_GROWNCAT_LIGHT_9273, menagerieOvergrownNpcId = NPCs.POH_OVERGROWNCAT_LIGHT_9289),
    BROWN_CAT(Items.PET_KITTEN_1557, Items.PET_CAT_1563, Items.OVERGROWN_CAT_1569, NPCs.KITTENPET_BROWN_763, NPCs.GROWNCAT_BROWN_770, NPCs.OVERGROWNCAT_BROWN_776, 0.0154320987654321, 0, *CAT_FOOD, menagerieGrownNpcId = NPCs.POH_GROWNCAT_BROWN_9274, menagerieOvergrownNpcId = NPCs.POH_OVERGROWNCAT_BROWN_9290),
    BLACK_CAT(Items.PET_KITTEN_1558, Items.PET_CAT_1564, Items.OVERGROWN_CAT_1570, NPCs.KITTENPET_BLACK_764, NPCs.GROWNCAT_BLACK_771, NPCs.OVERGROWNCAT_BLACK_777, 0.0154320987654321, 0, *CAT_FOOD, menagerieGrownNpcId = NPCs.POH_GROWNCAT_BLACK_9275, menagerieOvergrownNpcId = NPCs.POH_OVERGROWNCAT_BLACK_9291),
    GREY_AND_BROWN_CAT(Items.PET_KITTEN_1559, Items.PET_CAT_1565, Items.OVERGROWN_CAT_1571, NPCs.KITTENPET_BROWNGREY_765, NPCs.GROWNCAT_BROWNGREY_772, NPCs.OVERGROWNCAT_BROWNGREY_778, 0.0154320987654321, 0, *CAT_FOOD, menagerieGrownNpcId = NPCs.POH_GROWNCAT_BROWNGREY_9276, menagerieOvergrownNpcId = NPCs.POH_OVERGROWNCAT_BROWNGREY_9292),
    GREY_AND_BLUE(Items.PET_KITTEN_1560, Items.PET_CAT_1566, Items.OVERGROWN_CAT_1572, NPCs.KITTENPET_BLUEGREY_766, NPCs.GROWNCAT_BLUEGREY_773, NPCs.OVERGROWNCAT_BLUEGREY_779, 0.0154320987654321, 0, *CAT_FOOD, menagerieGrownNpcId = NPCs.POH_GROWNCAT_BLUEGREY_9277, menagerieOvergrownNpcId = NPCs.POH_OVERGROWNCAT_BLUEGREY_9293),
    PURPLE_CAT(Items.PET_KITTEN_14089, Items.PET_CAT_14090, Items.OVERGROWN_CAT_14092, NPCs.KITTENPET_SWEPT_PURPLE_8217, NPCs.GROWNCAT_SWEPT_PURPLE_8214, NPCs.OVERGROWNCAT_SWEPT_PURPLE_8216, 0.0154320987654321, 0, *CAT_FOOD, menagerieGrownNpcId = NPCs.POH_GROWNCAT_SWEPT_PURPLE_9279, menagerieOvergrownNpcId = NPCs.POH_OVERGROWNCAT_SWEPT_PURPLE_9295),
    CLOCKWORK_CAT(Items.CLOCKWORK_CAT_7771, Items.CLOCKWORK_CAT_7772, -1, NPCs.POH_TOY_CAT_3598, -1, -1, 0.0, 0, menagerieBabyNpcId = NPCs.POH_MENAGERIE_TOY_CAT_8736),
    HELLCAT(Items.HELL_KITTEN_7583, Items.HELLCAT_7582, Items.OVERGROWN_HELLCAT_7581, NPCs.KITTENPET_HELL_3505, NPCs.HELLCAT_3504, NPCs.OVERGROWNCAT_HELL_3503, 0.0154320987654321, 0, *CAT_FOOD, menagerieGrownNpcId = NPCs.HELLCAT_9278, menagerieOvergrownNpcId = NPCs.POH_OVERGROWNCAT_HELL_9294),
    WHITE_BULLDOG(Items.BULLDOG_PUPPY_12522, Items.BULLDOG_12523, -1, NPCs.LORE_DOG_BULLDOG_PUPPY_1_6969, NPCs.LORE_DOG_BULLDOG_1_6968, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_BULLDOG_1_9205),
    BLACK_BULLDOG(Items.BULLDOG_PUPPY_12720, Items.BULLDOG_12721, -1, NPCs.LORE_DOG_BULLDOG_PUPPY_2_7259, NPCs.LORE_DOG_BULLDOG_2_7257, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_BULLDOG_2_9206),
    GREY_BULLDOG(Items.BULLDOG_PUPPY_12722, Items.BULLDOG_12723, -1, NPCs.LORE_DOG_BULLDOG_PUPPY_3_7260, NPCs.LORE_DOG_BULLDOG_3_7258, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_BULLDOG_3_9207),
    BLACK_DALMATIAN(Items.DALMATIAN_PUPPY_12518, Items.DALMATIAN_12519, -1, NPCs.LORE_DOG_DALMATION_PUPPY_1_6964, NPCs.DALMATIAN_6965, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.DALMATIAN_9199),
    BLUE_DALMATIAN(Items.DALMATIAN_PUPPY_12712, Items.DALMATIAN_12713, -1, NPCs.LORE_DOG_DALMATION_PUPPY_2_7249, NPCs.DALMATIAN_7250, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.DALMATIAN_9200),
    RED_DALMATIAN(Items.DALMATIAN_PUPPY_12714, Items.DALMATIAN_12715, -1, NPCs.LORE_DOG_DALMATION_PUPPY_3_7251, NPCs.DALMATIAN_7252, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.DALMATIAN_9201),
    LIGHT_BROWN_GREYHOUND(Items.GREYHOUND_PUPPY_12514, Items.GREYHOUND_12515, -1, NPCs.LORE_DOG_GREYHOUND_PUPPY_1_6960, NPCs.LORE_DOG_GREYHOUND_1_6961, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_GREYHOUND_1_9193),
    GREY_GREYHOUND(Items.GREYHOUND_PUPPY_12704, Items.GREYHOUND_12705, -1, NPCs.LORE_DOG_GREYHOUND_PUPPY_2_7241, NPCs.LORE_DOG_GREYHOUND_2_7242, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_GREYHOUND_2_9194),
    DARK_BROWN_GREYHOUND(Items.GREYHOUND_PUPPY_12706, Items.GREYHOUND_12707, -1, NPCs.LORE_DOG_GREYHOUND_PUPPY_3_7243, NPCs.LORE_DOG_GREYHOUND_3_7244, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_GREYHOUND_3_9195),
    YELLOW_LABRADOR(Items.LABRADOR_PUPPY_12516, Items.LABRADOR_12517, -1, NPCs.LORE_DOG_LABRADOR_PUPPY_1_6962, NPCs.LORE_DOG_LABRADOR_1_6963, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_LABRADOR_1_9196),
    BLACK_LABRADOR(Items.LABRADOR_PUPPY_12708, Items.LABRADOR_12709, -1, NPCs.LORE_DOG_LABRADOR_PUPPY_2_7245, NPCs.LORE_DOG_LABRADOR_2_7246, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_LABRADOR_2_9197),
    GREY_LABRADOR(Items.LABRADOR_PUPPY_12710, Items.LABRADOR_12711, -1, NPCs.LORE_DOG_LABRADOR_PUPPY_3_7247, NPCs.LORE_DOG_LABRADOR_3_7248, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_LABRADOR_3_9198),
    GREY_SHEEPDOG(Items.SHEEPDOG_PUPPY_12520, Items.SHEEPDOG_12521, -1, NPCs.LORE_DOG_SHEEPDOG_PUPPY_1_6966, NPCs.LORE_DOG_SHEEPDOG_1_6967, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_SHEEPDOG_1_9202),
    BLACK_SHEEPDOG(Items.SHEEPDOG_PUPPY_12716, Items.SHEEPDOG_12717, -1, NPCs.LORE_DOG_SHEEPDOG_PUPPY_2_7253, NPCs.LORE_DOG_SHEEPDOG_2_7254, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_SHEEPDOG_2_9203),
    YELLOW_SHEEPDOG(Items.SHEEPDOG_PUPPY_12718, Items.SHEEPDOG_12719, -1, NPCs.LORE_DOG_SHEEPDOG_PUPPY_3_7255, NPCs.LORE_DOG_SHEEPDOG_3_7256, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_SHEEPDOG_3_9204),
    TAN_TERRIER(Items.TERRIER_PUPPY_12512, Items.TERRIER_12513, -1, NPCs.LORE_DOG_TERRIER_PUPPY_1_6958, NPCs.LORE_DOG_TERRIER_1_6959, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_TERRIER_1_9190),
    GREY_TERRIER(Items.TERRIER_PUPPY_12700, Items.TERRIER_12701, -1, NPCs.LORE_DOG_TERRIER_PUPPY_2_7237, NPCs.LORE_DOG_TERRIER_2_7238, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_TERRIER_2_9191),
    BLACK_TERRIER(Items.TERRIER_PUPPY_12702, Items.TERRIER_12703, -1, NPCs.LORE_DOG_TERRIER_PUPPY_3_7239, NPCs.LORE_DOG_TERRIER_3_7240, -1, 0.0033333333333333, 4, *DOG_FOOD, menagerieGrownNpcId = NPCs.POH_DOG_TERRIER_3_9192),
    ORANGE_GECKO(Items.BABY_GECKO_12488, Items.GECKO_12489, -1, NPCs.LORE_BABY_GECKO_1_6915, NPCs.LORE_GECKO_1_6916, -1, 0.005, 10, Items.FLIES_12125, Items.BEETLE_BITS_12127, menagerieGrownNpcId = NPCs.GECKO_9213),
    SPECKLED_GECKO(Items.BABY_GECKO_12738, Items.GECKO_12742, -1, NPCs.LORE_BABY_GECKO_2_7277, NPCs.LORE_GECKO_2_7281, -1, 0.005, 10, Items.FLIES_12125, Items.BEETLE_BITS_12127, menagerieGrownNpcId = NPCs.GECKO_9214),
    GREEN_GECKO(Items.BABY_GECKO_12739, Items.GECKO_12743, -1, NPCs.LORE_BABY_GECKO_3_7278, NPCs.LORE_GECKO_3_7282, -1, 0.005, 10, Items.FLIES_12125, Items.BEETLE_BITS_12127, menagerieGrownNpcId = NPCs.GECKO_9215),
    RED_GECKO(Items.BABY_GECKO_12740, Items.GECKO_12744, -1, NPCs.LORE_BABY_GECKO_4_7279, NPCs.LORE_GECKO_4_7283, -1, 0.005, 10, Items.FLIES_12125, Items.BEETLE_BITS_12127, menagerieGrownNpcId = NPCs.GECKO_9216),
    BLUE_GECKO(Items.BABY_GECKO_12741, Items.GECKO_12745, -1, NPCs.LORE_BABY_GECKO_5_7280, NPCs.LORE_GECKO_5_7284, -1, 0.005, 10, Items.FLIES_12125, Items.BEETLE_BITS_12127, menagerieGrownNpcId = NPCs.GECKO_9217),
    BROWN_PLATYPUS(Items.BABY_PLATYPUS_12551, Items.PLATYPUS_12548, -1, NPCs.AFR_LORE_PLATYPUS_BABY1_7018, NPCs.AFR_LORE_PLATYPUS1_7015, -1, 0.0046296296296296, 10, *PLATYPUS_FOOD, menagerieGrownNpcId = NPCs.POH_LORE_PLATYPUS1_9304),
    GREY_PLATYPUS(Items.BABY_PLATYPUS_12552, Items.PLATYPUS_12549, -1, NPCs.AFR_LORE_PLATYPUS_BABY2_7019, NPCs.AFR_LORE_PLATYPUS2_7016, -1, 0.0046296296296296, 10, *PLATYPUS_FOOD, menagerieGrownNpcId = NPCs.POH_LORE_PLATYPUS2_9305),
    TAN_PLATYPUS(Items.BABY_PLATYPUS_12553, Items.PLATYPUS_12550, -1, NPCs.AFR_LORE_PLATYPUS_BABY3_7020, NPCs.AFR_LORE_PLATYPUS3_7017, -1, 0.0046296296296296, 10, *PLATYPUS_FOOD, menagerieGrownNpcId = NPCs.POH_LORE_PLATYPUS3_9306),
    GREY_PENGUIN(Items.BABY_PENGUIN_12481, Items.PENGUIN_12482, -1, NPCs.LORE_BABY_PENGUIN_1_6908, NPCs.LORE_PENGUIN_1_6909, -1, 0.0046296296296296, 30, *FOOD, menagerieGrownNpcId = NPCs.PENGUIN_9233),
    BROWN_PENGUIN(Items.BABY_PENGUIN_12763, Items.PENGUIN_12762, -1, NPCs.LORE_BABY_PENGUIN_2_7313, NPCs.LORE_PENGUIN_2_7314, -1, 0.0046296296296296, 30, *FOOD, menagerieGrownNpcId = NPCs.PENGUIN_9234),
    BLUE_PENGUIN(Items.BABY_PENGUIN_12765, Items.PENGUIN_12764, -1, NPCs.LORE_BABY_PENGUIN_3_7316, NPCs.LORE_PENGUIN_3_7317, -1, 0.0046296296296296, 30, *FOOD, menagerieGrownNpcId = NPCs.PENGUIN_9235),
    RED_GIANT_CRAB(Items.BABY_GIANT_CRAB_12500, Items.GIANT_CRAB_12501, -1, NPCs.LORE_BABY_CRAB_1_6947, NPCs.LORE_GIANT_CRAB_1_6948, -1, 0.0069444444444444, 40, *FOOD, menagerieGrownNpcId = NPCs.POH_GIANT_CRAB_1_9218),
    BEIGE_GIANT_CRAB(Items.BABY_GIANT_CRAB_12746, Items.GIANT_CRAB_12747, -1, NPCs.LORE_BABY_CRAB_2_7293, NPCs.LORE_GIANT_CRAB_2_7294, -1, 0.0069444444444444, 40, *FOOD, menagerieGrownNpcId = NPCs.POH_GIANT_CRAB_2_9219),
    GREY_GIANT_CRAB(Items.BABY_GIANT_CRAB_12748, Items.GIANT_CRAB_12749, -1, NPCs.LORE_BABY_CRAB_3_7295, NPCs.LORE_GIANT_CRAB_3_7296, -1, 0.0069444444444444, 40, *FOOD, menagerieGrownNpcId = NPCs.POH_GIANT_CRAB_3_9220),
    RED_WITH_GREENS_SPOTS_GIANT_CRAB(Items.BABY_GIANT_CRAB_12750, Items.GIANT_CRAB_12751, -1, NPCs.LORE_BABY_CRAB_4_7297, NPCs.LORE_GIANT_CRAB_4_7298, -1, 0.0069444444444444, 40, *FOOD, menagerieGrownNpcId = NPCs.POH_GIANT_CRAB_4_9221),
    GOLDEN_GIANT_CRAB(Items.BABY_GIANT_CRAB_12752, Items.GIANT_CRAB_12753, -1, NPCs.LORE_BABY_CRAB_5_7299, NPCs.LORE_GIANT_CRAB_5_7300, -1, 0.0069444444444444, 40, *FOOD, menagerieGrownNpcId = NPCs.POH_GIANT_CRAB_5_9222),
    RAVEN(Items.RAVEN_CHICK_12484, Items.RAVEN_12485, -1, NPCs.LORE_RAVEN_CHICK_1_6911, NPCs.LORE_RAVEN_1_6912, -1, 0.00698888, 50, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_RAVEN_1_9239),
    CRESTED_RAVEN(Items.RAVEN_CHICK_12724, Items.RAVEN_12725, -1, NPCs.LORE_RAVEN_CHICK_2_7261, NPCs.LORE_RAVEN_2_7262, -1, 0.00698888, 50, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_RAVEN_2_9240),
    YELLOW_BEAK_RAVEN(Items.RAVEN_CHICK_12726, Items.RAVEN_12727, -1, NPCs.LORE_RAVEN_CHICK_3_7263, NPCs.LORE_RAVEN_3_7264, -1, 0.00698888, 50, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_RAVEN_3_9241),
    CRESTED_YELLOW_BEAK_RAVEN(Items.RAVEN_CHICK_12728, Items.RAVEN_12729, -1, NPCs.LORE_RAVEN_CHICK_4_7265, NPCs.LORE_RAVEN_4_7266, -1, 0.00698888, 50, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_RAVEN_4_9242),
    RED_RAVEN(Items.RAVEN_CHICK_12730, Items.RAVEN_12731, -1, NPCs.LORE_RAVEN_CHICK_5_7267, NPCs.LORE_RAVEN_5_7268, -1, 0.00698888, 50, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_RAVEN_5_9243),
    CRESTED_RED_RAVEN(Items.RAVEN_CHICK_12732, Items.RAVEN_12733, -1, NPCs.LORE_RAVEN_CHICK_6_7269, NPCs.LORE_RAVEN_6_7270, -1, 0.00698888, 50, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_RAVEN_6_9244),
    LIGHT_GREY_SQUIRREL(Items.BABY_SQUIRREL_12490, Items.SQUIRREL_12491, -1, NPCs.LORE_BABY_SQUIRREL_1_6919, NPCs.LORE_SQUIRREL_1_6920, -1, 0.0071225071225071, 60, Items.NUTS_12130, menagerieGrownNpcId = NPCs.POH_SQUIRREL_1_9250),
    LIGHT_BROWN_SQUIRREL(Items.BABY_SQUIRREL_12754, Items.SQUIRREL_12755, -1, NPCs.LORE_BABY_SQUIRREL_2_7301, NPCs.LORE_SQUIRREL_2_7302, -1, 0.0071225071225071, 60, Items.NUTS_12130, menagerieGrownNpcId = NPCs.POH_SQUIRREL_2_9251),
    WHITE_SQUIRREL(Items.BABY_SQUIRREL_12756, Items.SQUIRREL_12757, -1, NPCs.LORE_BABY_SQUIRREL_3_7303, NPCs.LORE_SQUIRREL_3_7304, -1, 0.0071225071225071, 60, Items.NUTS_12130, menagerieGrownNpcId = NPCs.POH_SQUIRREL_3_9252),
    DARK_GREY_SQUIRREL(Items.BABY_SQUIRREL_12758, Items.SQUIRREL_12759, -1, NPCs.LORE_BABY_SQUIRREL_4_7305, NPCs.LORE_SQUIRREL_4_7306, -1, 0.0071225071225071, 60, Items.NUTS_12130, menagerieGrownNpcId = NPCs.POH_SQUIRREL_4_9253),
    DARK_BROWN_SQUIRREL(Items.BABY_SQUIRREL_12760, Items.SQUIRREL_12761, -1, NPCs.LORE_BABY_SQUIRREL_5_7307, NPCs.LORE_SQUIRREL_5_7308, -1, 0.0071225071225071, 60, Items.NUTS_12130, menagerieGrownNpcId = NPCs.POH_SQUIRREL_5_9254),
    SARADOMIN_OWL(Items.SARADOMIN_CHICK_12503, Items.SARADOMIN_BIRD_12504, Items.SARADOMIN_OWL_12505, NPCs.LORE_BIRD_CHICK_SARA_6949, NPCs.LORE_BIRD_YOUNG_SARA_6950, NPCs.SARADOMIN_OWL_6951, 0.0069444444444444, 70, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieOvergrownNpcId = NPCs.SARADOMIN_OWL_7816),
    ZAMORAK_HAWK(Items.ZAMORAK_CHICK_12506, Items.ZAMORAK_BIRD_12507, Items.ZAMORAK_HAWK_12508, NPCs.LORE_BIRD_CHICK_ZAMORAK_6952, NPCs.LORE_BIRD_YOUNG_ZAMORAK_6953, NPCs.LORE_BIRD_ZAMORAK_6954, 0.0069444444444444, 70, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieOvergrownNpcId = NPCs.POH_BIRD_ZAMORAK_9186),
    GUTHIX_RAPTOR(Items.GUTHIX_CHICK_12509, Items.GUTHIX_BIRD_12510, Items.GUTHIX_RAPTOR_12511, NPCs.LORE_BIRD_CHICK_GUTHIX_6955, NPCs.LORE_BIRD_YOUNG_GUTHIX_6956, NPCs.LORE_BIRD_GUTHIX_6957, 0.0069444444444444, 70, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieOvergrownNpcId = NPCs.POH_BIRD_GUTHIX_9187),
    GREY_RACCOON(Items.BABY_RACCOON_12486, Items.RACCOON_12487, -1, NPCs.LORE_BABY_RACCOON_1_6913, NPCs.LORE_RACCOON_1_6914, -1, 0.0029444444444444, 80, *RACCOON_FOOD, menagerieGrownNpcId = NPCs.POH_RACCOON_1_9236),
    BROWN_RACCOON(Items.BABY_RACCOON_12734, Items.RACCOON_12735, -1, NPCs.LORE_BABY_RACCOON_2_7271, NPCs.LORE_RACCOON_2_7272, -1, 0.0029444444444444, 80, *RACCOON_FOOD, menagerieGrownNpcId = NPCs.POH_RACCOON_2_9237),
    RED_RACCOON(Items.BABY_RACCOON_12736, Items.RACCOON_12737, -1, NPCs.LORE_BABY_RACCOON_3_7273, NPCs.LORE_RACCOON_3_7274, -1, 0.0029444444444444, 80, *RACCOON_FOOD, menagerieGrownNpcId = NPCs.POH_RACCOON_3_9238),
    GREY_VULTURE(Items.VULTURE_CHICK_12498, Items.VULTURE_12499, -1, NPCs.LORE_VULTURE_CHICK_1_6945, NPCs.LORE_VULTURE_1_6946, -1, 0.0078, 85, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_VULTURE_1_9256),
    GREY_WITH_STRIPED_BEAK_VULTURE(Items.VULTURE_CHICK_12766, Items.VULTURE_12767, -1, NPCs.LORE_VULTURE_CHICK_2_7319, NPCs.LORE_VULTURE_2_7320, -1, 0.0078, 85, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_VULTURE_2_9257),
    BROWN_VULTURE(Items.VULTURE_CHICK_12768, Items.VULTURE_12769, -1, NPCs.LORE_VULTURE_CHICK_3_7321, NPCs.LORE_VULTURE_3_7322, -1, 0.0078, 85, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_VULTURE_3_9258),
    BROWN_WITH_STRIPED_BEAK_VULTURE(Items.VULTURE_CHICK_12770, Items.VULTURE_12771, -1, NPCs.LORE_VULTURE_CHICK_4_7323, NPCs.LORE_VULTURE_4_7324, -1, 0.0078, 85, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_VULTURE_4_9259),
    PINK_VULTURE(Items.VULTURE_CHICK_12772, Items.VULTURE_12773, -1, NPCs.LORE_VULTURE_CHICK_5_7325, NPCs.LORE_VULTURE_5_7326, -1, 0.0078, 85, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_VULTURE_5_9260),
    PINK_WITH_STRIPED_BEAK_VULTURE(Items.VULTURE_CHICK_12774, Items.VULTURE_12775, -1, NPCs.LORE_VULTURE_CHICK_6_7327, NPCs.LORE_VULTURE_6_7328, -1, 0.0078, 85, Items.FISHING_BAIT_313, Items.GROUND_FISHING_BAIT_12129, menagerieGrownNpcId = NPCs.POH_VULTURE_6_9261),
    CHAMELEON(Items.BABY_CHAMELEON_12492, Items.CHAMELEON_12493, -1, NPCs.LORE_CHAMELEON_BABY_GRASS_6922, NPCs.LORE_CHAMELEON_GRASS_6923, -1, 0.0069444444444444, 90, Items.FLIES_12125, menagerieGrownNpcId = NPCs.POH_CHAMELEON_GRASS_9262),
    GREY_AND_WHITE_MONKEY(Items.BABY_MONKEY_12496, Items.MONKEY_12497, -1, NPCs.LORE_BABY_MONKEY_1_6942, NPCs.LORE_MONKEY_1_6943, -1, 0.0069444444444444, 95, Items.BANANA_1963, menagerieGrownNpcId = NPCs.POH_MONKEY_1_9223),
    BROWN_AND_BEIGE_MONKEY(Items.BABY_MONKEY_12682, Items.MONKEY_12683, -1, NPCs.LORE_BABY_MONKEY_2_7210, NPCs.LORE_MONKEY_2_7211, -1, 0.0069444444444444, 95, Items.BANANA_1963, menagerieGrownNpcId = NPCs.POH_MONKEY_2_9224),
    BLACK_AND_BROWN_MONKEY(Items.BABY_MONKEY_12684, Items.MONKEY_12685, -1, NPCs.LORE_BABY_MONKEY_3_7212, NPCs.LORE_MONKEY_3_7213, -1, 0.0069444444444444, 95, Items.BANANA_1963, menagerieGrownNpcId = NPCs.POH_MONKEY_3_9225),
    BEIGE_MONKEY(Items.BABY_MONKEY_12686, Items.MONKEY_12687, -1, NPCs.LORE_BABY_MONKEY_4_7214, NPCs.LORE_MONKEY_4_7215, -1, 0.0069444444444444, 95, 1963, menagerieGrownNpcId = NPCs.POH_MONKEY_4_9226),
    TAN_AND_BEIGE_MONKEY(Items.BABY_MONKEY_12688, Items.MONKEY_12689, -1, NPCs.LORE_BABY_MONKEY_5_7216, NPCs.LORE_MONKEY_5_7217, -1, 0.0069444444444444, 95, Items.BANANA_1963, menagerieGrownNpcId = NPCs.POH_MONKEY_5_9227),
    GREY_AND_BEIGE_MONKEY(Items.BABY_MONKEY_12690, Items.MONKEY_12691, -1, NPCs.LORE_BABY_MONKEY_6_7218, NPCs.LORE_MONKEY_6_7219, -1, 0.0069444444444444, 95, Items.BANANA_1963, menagerieGrownNpcId = NPCs.POH_MONKEY_6_9228),
    BLUE_AND_GREY_MONKEY(Items.BABY_MONKEY_12692, Items.MONKEY_12693, -1, NPCs.LORE_BABY_MONKEY_7_7220, NPCs.LORE_MONKEY_7_7221, -1, 0.0069444444444444, 95, Items.BANANA_1963, menagerieGrownNpcId = NPCs.POH_MONKEY_7_9229),
    BLACK_AND_WHITE_MONKEY(Items.BABY_MONKEY_12694, Items.MONKEY_12695, -1, NPCs.LORE_BABY_MONKEY_8_7222, NPCs.LORE_MONKEY_8_7223, -1, 0.0069444444444444, 95, Items.BANANA_1963, menagerieGrownNpcId = NPCs.POH_MONKEY_8_9230),
    ORANGE_MONKEY(Items.BABY_MONKEY_12696, Items.MONKEY_12697, -1, NPCs.LORE_BABY_MONKEY_9_7224, NPCs.LORE_MONKEY_9_7225, -1, 0.0069444444444444, 95, Items.BANANA_1963, menagerieGrownNpcId = NPCs.POH_MONKEY_9_9231),
    BLUE_AND_WHITE_MONKEY(Items.BABY_MONKEY_12698, Items.MONKEY_12699, -1, NPCs.LORE_BABY_MONKEY_10_7226, NPCs.LORE_MONKEY_10_7227, -1, 0.0069444444444444, 95, Items.BANANA_1963, menagerieGrownNpcId = NPCs.POH_MONKEY_10_9232),
    RED_BABY_DRAGON(Items.HATCHLING_DRAGON_12469, Items.BABY_DRAGON_12470, -1, NPCs.LORE_HATCHLING_DRAGON_1_6900, NPCs.LORE_BABY_DRAGON_1_6901, -1, 0.0052, 99, *DRAGON_FOOD, menagerieGrownNpcId = NPCs.POH_BABY_DRAGON_1_9208),
    BLUE_BABY_DRAGON(Items.HATCHLING_DRAGON_12471, Items.BABY_DRAGON_12472, -1, NPCs.LORE_HATCHLING_DRAGON_2_6902, NPCs.LORE_BABY_DRAGON_2_6903, -1, 0.0052, 99, *DRAGON_FOOD, menagerieGrownNpcId = NPCs.POH_BABY_DRAGON_2_9209),
    GREEN_BABY_DRAGON(Items.HATCHLING_DRAGON_12473, Items.BABY_DRAGON_12474, -1, NPCs.LORE_HATCHLING_DRAGON_3_6904, NPCs.LORE_BABY_DRAGON_3_6905, -1, 0.0052, 99, *DRAGON_FOOD, menagerieGrownNpcId = NPCs.POH_BABY_DRAGON_3_9210),
    BLACK_BABY_DRAGON(Items.HATCHLING_DRAGON_12475, Items.BABY_DRAGON_12476, -1, NPCs.LORE_HATCHLING_DRAGON_4_6906, NPCs.LORE_BABY_DRAGON_4_6907, -1, 0.0052, 99, *DRAGON_FOOD, menagerieGrownNpcId = NPCs.POH_BABY_DRAGON_4_9211),
    EX_EX_PARROT(Items.EX_EX_PARROT_13335, -1, -1, NPCs.LORE_EX_EX_PARROT_7844, -1, -1, 0.0, 71, Items.ROCK_FRAGMENTS_13379, menagerieBabyNpcId = NPCs.POH_EX_EX_PARROT_9212),
    EEK(Items.EEK_15353, -1, -1, -1, -1, -1, 0.0, -1, -1, menagerieBabyNpcId = NPCs.POH_HW09_EEK_THE_SPIDER_8985),
    BROAV(Items.BROAV_14533, -1, -1, NPCs.LORE_BROAV_8491, -1, -1, 0.0, 23, Items.MORT_MYRE_FUNGUS_2970, menagerieBabyNpcId = NPCs.POH_BROAV_9188),
    CUTE_PHOENIX_EGGLING(Items.PHOENIX_EGGLING_14627, -1, -1, NPCs.LORE_PHOENIX_EGGLING_8578, -1, -1, 0.0, 72, Items.ASHES_592, menagerieBabyNpcId = NPCs.POH_PHOENIX_EGGLING_9189),
    MEAN_PHOENIX_EGGLING(Items.PHOENIX_EGGLING_14626, -1, -1, NPCs.LORE_PHOENIX_EVIL_EGGLING_8577, -1, -1, 0.0, 72, Items.ASHES_592, menagerieBabyNpcId = NPCs.POH_PHOENIX_EVIL_EGGLING_9255),

    ;

    /**
     * Gets the NPC id for the pet item.
     *
     * @param itemId item id.
     * @return npc id, or -1 if not found.
     */
    fun getNpcId(itemId: Int): Int {
        if (itemId == babyItemId) {
            return babyNpcId
        }
        if (itemId == grownItemId) {
            return grownNpcId
        }
        if (itemId == overgrownItemId) {
            return overgrownNpcId
        }
        log(this.javaClass, Log.ERR, "Could not locate NPC ID for pet item $itemId")
        return -1
    }

    /**
     * Returns the resident NPC for a storable pet.
     */
    fun getMenagerieNpcId(itemId: Int): Int {
        if (itemId <= 0) return -1
        if (growthRate > 0.0 && !isGrownCat(itemId)) {
            val matureItemId = if (overgrownItemId != -1) overgrownItemId else grownItemId
            if (itemId != matureItemId) return -1
        }
        return when (itemId) {
            babyItemId -> menagerieBabyNpcId
            grownItemId -> menagerieGrownNpcId
            overgrownItemId -> menagerieOvergrownNpcId
            else -> -1
        }
    }

    /**
     * Checks whether this growth stage can live in the Menagerie.
     */
    fun canStoreInMenagerie(itemId: Int): Boolean = getMenagerieNpcId(itemId) > 0

    /**
     * Gets the item id of the pet's next growth stage.
     *
     * @param itemId Current item id.
     * @return next item id, or -1 if none.
     */
    fun getNextStageItemId(itemId: Int): Int {
        if (itemId == babyItemId) {
            return grownItemId
        }
        if (itemId == grownItemId) {
            return overgrownItemId
        }
        return -1
    }

    /**
     * Checks if the given item id represents a kitten.
     *
     * @param id The item to check.
     * @return `true` if kitten, else `false`.
     */
    fun isKitten(id: Int): Boolean {
        return when (this) {
            GREY_AND_BLACK_CAT, WHITE_CAT, BROWN_CAT, BLACK_CAT, GREY_AND_BROWN_CAT, GREY_AND_BLUE, PURPLE_CAT, HELLCAT -> id == babyItemId
            else -> false
        }
    }

    companion object {
        /**
         * Pets which can live in a POH but do not use the active-follower catalogue.
         */
        private val specialNpcs = mapOf(
            Items.FISHBOWL_6670 to NPCs.POH_FISHBOWL_BLUEFISH_8737, // Fishbowl
            Items.FISHBOWL_6671 to NPCs.POH_FISHBOWL_GREENFISH_8738, // Fishbowl
            Items.FISHBOWL_6672 to NPCs.POH_FISHBOWL_SPINEFISH_8739, // Fishbowl
            Items.PET_ROCK_3695 to NPCs.POH_USELESS_ROCK_8741, // Pet rock
            Items.ABYSSAL_MINION_14656 to NPCs.ABYSSAL_MINION_9245, // Abyssal minion
            Items.CREEPING_HAND_14657 to NPCs.CREEPING_HAND_9246, // Creeping hand
            Items.MINITRICE_14658 to NPCs.MINITRICE_9247, // Minitrice
            Items.BABY_BASILISK_14659 to NPCs.POH_PET_BASILISK_9248, // Baby basilisk
            Items.BABY_KURASK_14660 to NPCs.POH_PET_KURASK_9249, // Baby kurask
            Items.LAZY_CAT_6549 to NPCs.POH_LAZYCAT_LIGHT_9280, // Lazy cat
            Items.LAZY_CAT_6550 to NPCs.POH_LAZYCAT_9281, // Lazy cat
            Items.LAZY_CAT_6551 to NPCs.POH_LAZYCAT_BROWN_9282, // Lazy cat
            Items.LAZY_CAT_6552 to NPCs.POH_LAZYCAT_BLACK_9283, // Lazy cat
            Items.LAZY_CAT_6553 to NPCs.POH_LAZYCAT_BROWNGREY_9284, // Lazy cat
            Items.LAZY_CAT_6554 to NPCs.POH_LAZYCAT_BLUEGREY_9285, // Lazy cat
            Items.LAZY_HELLCAT_7584 to NPCs.POH_LAZYCAT_HELL_9286, // Lazy hellcat
            Items.LAZY_CAT_14091 to NPCs.POH_LAZYCAT_SWEPT_PURPLE_9287, // Lazy cat
            Items.WILY_CAT_6555 to NPCs.POH_WILEYCAT_LIGHT_9296, // Wily cat
            Items.WILY_CAT_6556 to NPCs.POH_WILEYCAT_9297, // Wily cat
            Items.WILY_CAT_6557 to NPCs.POH_WILEYCAT_BROWN_9298, // Wily cat
            Items.WILY_CAT_6558 to NPCs.POH_WILEYCAT_BLACK_9299, // Wily cat
            Items.WILY_CAT_6559 to NPCs.POH_WILEYCAT_BROWNGREY_9300, // Wily cat
            Items.WILY_CAT_6560 to NPCs.POH_WILEYCAT_BLUEGREY_9301, // Wily cat
            Items.WILY_HELLCAT_7585 to NPCs.WILY_HELLCAT_9302, // Wily hellcat
            Items.WILY_CAT_14093 to NPCs.POH_WILEYCAT_SWEPT_PURPLE_9303, // Wily cat
        )

        /**
         * Resolve a resident through Summoning, or the special pet catalogue.
         */
        fun menagerieNpcId(itemId: Int): Int {
            if (itemId == EEK.babyItemId) return EEK.getMenagerieNpcId(itemId)
            return forId(itemId)?.getMenagerieNpcId(itemId) ?: specialNpcs[itemId] ?: -1
        }

        /**
         * Resolve the active pet's dialogue key, including cats outside the Pets enum.
         */
        fun menagerieDialogueNpcId(itemId: Int): Int = when (itemId) {
            Items.WILY_HELLCAT_7585 -> NPCs.WILY_HELLCAT_3507
            Items.LAZY_HELLCAT_7584 -> NPCs.LAZYCAT_HELL_3506
            else -> forId(itemId)?.getNpcId(itemId) ?: -1
        }

        /**
         * Fishbowls and pet rocks are stationary residents.
         */
        fun isStationaryResident(itemId: Int): Boolean = itemId == Items.PET_ROCK_3695 || itemId in Items.FISHBOWL_6670..6672

        fun isOvergrownCat(itemId: Int): Boolean =
            isGrownCat(itemId) && forId(itemId)?.overgrownItemId == itemId

        fun isWilyCat(itemId: Int): Boolean = itemId in Items.WILY_CAT_6555..6560 || itemId == Items.WILY_HELLCAT_7585 || itemId == Items.WILY_CAT_14093

        private val babyPets: MutableMap<Int, Pets> = HashMap()
        private val grownPets: MutableMap<Int, Pets> = HashMap()
        private val overgrownPets: MutableMap<Int, Pets> = HashMap()

        init {
            for (pet in values()) {
                if (pet == EEK) continue
                babyPets[pet.babyItemId] = pet
                if (pet.grownItemId > 0) {
                    grownPets[pet.grownItemId] = pet
                    if (pet.overgrownItemId > 0) {
                        overgrownPets[pet.overgrownItemId] = pet
                    }
                }
            }
        }

        /**
         * Gets the [Pets] instance for the given item id.
         *
         * @param itemId Pet item id.
         * @return Matching [Pets], or `null` if not found.
         */
        @JvmStatic
        fun forId(itemId: Int): Pets? {
            var pet = babyPets[itemId]
            if (pet == null) {
                pet = grownPets[itemId]
                if (pet == null) {
                    return overgrownPets[itemId]
                }
                return pet
            }
            return pet
        }

        /**
         * Checks if the player holds any pet item.
         *
         * @param player The player.
         * @return `true` if any pet found, else `false`.
         */
        fun hasPet(player: Player): Boolean {
            for (itemId in babyPets.keys) {
                if (player.inventory.containsAtLeastOneItem(itemId)) {
                    return true
                }
            }
            for (itemId in grownPets.keys) {
                if (player.inventory.containsAtLeastOneItem(itemId)) {
                    return true
                }
            }
            for (itemId in overgrownPets.keys) {
                if (player.inventory.containsAtLeastOneItem(itemId)) {
                    return true
                }
            }
            return false
        }

        /**
         * Checks if the given item id represents a grown or overgrown cat.
         *
         * @param id Pet item id.
         * @return true if grown/overgrown cat
         */
        @JvmStatic
        fun isGrownCat(id: Int): Boolean {
            val pet = forId(id) ?: return false

            return when (pet) {
                GREY_AND_BLACK_CAT,
                WHITE_CAT,
                BROWN_CAT,
                BLACK_CAT,
                GREY_AND_BROWN_CAT,
                GREY_AND_BLUE,
                PURPLE_CAT,
                HELLCAT ->
                    id == pet.grownItemId || id == pet.overgrownItemId
                else -> false
            }
        }
    }
}