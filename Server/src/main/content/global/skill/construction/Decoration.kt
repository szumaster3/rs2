package content.global.skill.construction

import core.cache.def.impl.ItemDefinition
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import shared.consts.Items

/**
 * Represents a decoration and its construction requirements.
 *
 * @author Emperor, Player Name
 */
enum class Decoration(
    val objectId: Int,
    val interfaceItem: Int = -1,
    private val levelOverride: Int? = null,
    val experience: Int = -1,
    val flatpackItemID: Int = objectId,
    val objectIds: IntArray? = null,
    private val materialOverride: Array<Item>? = null,
    val tools: IntArray = intArrayOf(Items.HAMMER_2347, Items.SAW_8794),
    val refundItems: Array<Item> = emptyArray(),
    val isInvisibleNode: Boolean = false,
) {
    PORTAL(13405, Items.EXIT_PORTAL_8168, experience = 100),
    ROCK(13406, Items.DECORATIVE_ROCK_8169, experience = 100),
    POND(13407, Items.POND_8170, experience = 100),
    IMP_STATUE(13408, Items.IMP_STATUE_8171, experience = 150),
    DUNGEON_ENTRANCE(13409, Items.DUNGEON_ENTRANCE_8172, experience = 500),

    BIG_DEAD_TREE(13411, Items.TREE_8173, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_TREE(13412, Items.NICE_TREE_8174, experience = 44, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_OAK_TREE(13413, Items.OAK_TREE_8175, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_WILLOW_TREE(13414, Items.WILLOW_TREE_8176, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_MAPLE_TREE(13415, Items.MAPLE_TREE_8177, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_YEW_TREE(13416, Items.YEW_TREE_8178, experience = 141, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_MAGIC_TREE(13417, Items.MAGIC_TREE_8179, experience = 223, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    DEAD_TREE(13418, Items.TREE_8173, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TREE(13419, Items.NICE_TREE_8174, experience = 44, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    OAK_TREE(13420, Items.OAK_TREE_8175, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    WILLOW_TREE(13421, Items.WILLOW_TREE_8176, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    MAPLE_TREE(13423, Items.MAPLE_TREE_8177, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    YEW_TREE(13422, Items.YEW_TREE_8178, experience = 141, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    MAGIC_TREE(13424, Items.MAGIC_TREE_8179, experience = 223, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    FERN(13425, Items.FERN_8186, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BUSH(13426, Items.BUSH_8187, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_PLANT(13427, Items.TALL_PLANT_8188, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    SHORT_PLANT(13428, Items.SHORT_PLANT_8189, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    LARGE_LEAF_PLANT(13429, Items.LARGE_LEAF_PLANT_8190, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    HUGE_PLANT(13430, Items.HUGE_PLANT_8191, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    PLANT(13431, Items.PLANT_8180, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    SMALL_FERN(13432, Items.SMALL_FERN_8181, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    FERN_SP(13433, Items.FERN_8182, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    DOCK_LEAF(13434, Items.DOCK_LEAF_8183, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    THISTLE(13435, Items.THISTLE_8184, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    REEDS(13436, Items.REEDS_8185, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    CRUDE_CHAIR(13581, Items.CRUDE_WOODEN_CHAIR_8309, experience = 66, flatpackItemID = Items.CRUDE_WOODEN_CHAIR_8496),
    WOODEN_CHAIR(13582, Items.WOODEN_CHAIR_8310, experience = 96, flatpackItemID = Items.WOODEN_CHAIR_8498),
    ROCKING_CHAIR(13583, Items.ROCKING_CHAIR_8311, experience = 96, flatpackItemID = Items.ROCKING_CHAIR_8500),
    OAK_CHAIR(13584, Items.OAK_CHAIR_8312, experience = 120, flatpackItemID = Items.OAK_CHAIR_8502),
    OAK_ARMCHAIR(13585, Items.OAK_ARMCHAIR_8313, experience = 180, flatpackItemID = Items.OAK_ARMCHAIR_8504),
    TEAK_ARMCHAIR(13586, Items.TEAK_ARMCHAIR_8314, experience = 180, flatpackItemID = Items.TEAK_ARMCHAIR_8506),
    MAHOGANY_ARMCHAIR(13587, Items.MAHOGANY_ARMCHAIR_8315, experience = 280, flatpackItemID = Items.MAHOGANY_ARMCHAIR_8508),

    BROWN_RUG_CORNER(13588, Items.BROWN_RUG_8316, experience = 30),
    RED_RUG_CORNER(13591, Items.RUG_8317, experience = 60),
    OPULENT_RUG_CORNER(13594, Items.OPULENT_RUG_8318, experience = 360),
    BROWN_RUG_END(13589, Items.BROWN_RUG_8316, experience = 30),
    RED_RUG_END(13592, Items.RUG_8317, experience = 60),
    OPULENT_RUG_END(13595, Items.OPULENT_RUG_8318, experience = 360),
    BROWN_RUG_CENTER(13590, Items.BROWN_RUG_8316, experience = 30),
    RED_RUG_CENTER(13593, Items.RUG_8317, experience = 60),
    OPULENT_RUG_CENTER(13596, Items.OPULENT_RUG_8318, experience = 360),

    CLAY_FIREPLACE(13609, Items.CLAY_FIREPLACE_8325, experience = 30),
    STONE_FIREPLACE(13611, Items.STONE_FIREPLACE_8326, experience = 40),
    MARBLE_FIREPLACE(13613, Items.MARBLE_FIREPLACE_8327, experience = 500),

    TORN_CURTAINS(13603, Items.TORN_CURTAINS_8322, experience = 132),
    CURTAINS(13604, Items.CURTAINS_8323, experience = 225),
    OPULENT_CURTAINS(13605, Items.OPULENT_CURTAINS_8324, experience = 315),

    WOODEN_BOOKCASE(13597, Items.WOODEN_BOOKCASE_8319, experience = 132, flatpackItemID = Items.WOODEN_BOOKCASE_8510),
    OAK_BOOKCASE(13598, Items.OAK_BOOKCASE_8320, experience = 225, flatpackItemID = Items.OAK_BOOKCASE_8512),
    MAHOGANY_BOOKCASE(13599, Items.MAHOGANY_BKCASE_8321, experience = 315, flatpackItemID = Items.MAHOGANY_BKCASE_8514),

    BASIC_BEER_BARREL(13568, Items.BEER_BARREL_8239, experience = 87, flatpackItemID = Items.BEER_BARREL_8516),
    CIDER_BARREL(13569, Items.CIDER_BARREL_8240, experience = 91, flatpackItemID = Items.CIDER_BARREL_8518),
    ASGARNIAN_ALE_BARREL(13570, Items.ASGARNIAN_ALE_8241, experience = 184, flatpackItemID = Items.ASGARNIAN_ALE_8520),
    GREENMANS_ALE_BARREL(13571, Items.GREENMANS_ALE_8242, experience = 184, flatpackItemID = Items.GREENMANS_ALE_8522),
    DRAGON_BITTER_BARREL(13572, Items.DRAGON_BITTER_8243, experience = 224, flatpackItemID = Items.DRAGON_BITTER_8524, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.DRAGON_BITTER_1911, 8), Item(Items.STEEL_BAR_2353, 2))),
    CHEFS_DELIGHT_BARREL(13573, Items.CHEFS_DELIGHT_8244, experience = 224, flatpackItemID = Items.CHEFS_DELIGHT_8526, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.CHEFS_DELIGHT_5755, 8), Item(Items.STEEL_BAR_2353, 2))),

    KITCHEN_WOODEN_TABLE(13577, Items.WOOD_KITCHEN_TABLE_8246, experience = 87, flatpackItemID = Items.WOOD_KITCHEN_TABLE_8528),
    KITCHEN_OAK_TABLE(13578, Items.OAK_KITCHEN_TABLE_8247, experience = 180, flatpackItemID = Items.OAK_KITCHEN_TABLE_8530),
    KITCHEN_TEAK_TABLE(13579, Items.TEAK_KITCHEN_TABLE_8248, experience = 270, flatpackItemID = Items.TEAK_KITCHEN_TABLE_8532),

    BASIC_FIREPIT(13528, Items.FIREPIT_8216, experience = 40, materialOverride = arrayOf(Item(Items.SOFT_CLAY_1761, 2), Item(Items.STEEL_BAR_2353))),
    FIREPIT_WITH_HOOK(13529, Items.FIREPIT_WITH_HOOK_8217, experience = 60, materialOverride = arrayOf(Item(Items.SOFT_CLAY_1761, 2), Item(Items.STEEL_BAR_2353, 2))),
    FIREPIT_WITH_POT(13531, Items.FIREPIT_WITH_POT_8218, experience = 80, materialOverride = arrayOf(Item(Items.SOFT_CLAY_1761, 2), Item(Items.STEEL_BAR_2353, 3))),
    SMALL_OVEN(13533, Items.SMALL_OVEN_8219, experience = 80),
    LARGE_OVEN(13536, Items.LARGE_OVEN_8220, experience = 100),
    BASIC_RANGE(13539, Items.STEEL_RANGE_8221, experience = 120),
    FANCY_RANGE(13542, Items.FANCY_RANGE_8222, experience = 160),

    WOODEN_LARDER(13565, Items.WOODEN_LARDER_8233, experience = 228),
    OAK_LARDER(13566, Items.OAK_LARDER_8234, experience = 480),
    TEAK_LARDER(13567, Items.TEAK_LARDER_8235, experience = 750),

    WOODEN_SHELVES_1(13545, Items.WOODEN_SHELVES_1_8223, experience = 87),
    WOODEN_SHELVES_2(13546, Items.WOODEN_SHELVES_2_8224, experience = 147),
    WOODEN_SHELVES_3(13547, Items.WOODEN_SHELVES_3_8225, experience = 147),
    OAK_SHELVES_1(13548, Items.OAK_SHELVES_1_8226, experience = 240),
    OAK_SHELVES_2(13549, Items.OAK_SHELVES_2_8227, experience = 240),
    TEAK_SHELVES_1(13550, Items.TEAK_SHELVES_1_8228, experience = 330),
    TEAK_SHELVES_2(13551, Items.TEAK_SHELVES_2_8229, experience = 930),

    PUMP_AND_DRAIN(13559, Items.PUMP_AND_DRAIN_8230, experience = 100),
    PUMP_AND_TUB(13561, Items.PUMP_AND_TUB_8231, experience = 200),
    SINK(13563, Items.SINK_8232, experience = 300),

    CAT_BLANKET(13574, Items.CAT_BLANKET_8236, experience = 15),
    CAT_BASKET(13575, Items.CAT_BASKET_8237, experience = 58, materialOverride = arrayOf(Item(Items.PLANK_960, 2))),
    CAST_BASKET_CUSHIONED(13576, Items.CUSHIONED_BASKET_8238, experience = 58, materialOverride = arrayOf(Item(Items.PLANK_960, 2), Item(Items.WOOL_1737, 2))),

    DINING_TABLE_WOOD(13293, Items.WOOD_DINING_TABLE_8115, experience = 115, flatpackItemID = Items.WOOD_DINING_TABLE_8548),
    DINING_TABLE_OAK(13294, Items.OAK_DINING_TABLE_8116, experience = 240, flatpackItemID = Items.OAK_DINING_TABLE_8550),
    DINING_TABLE_CARVED_OAK(13295, Items.CARVED_OAK_TABLE_8117, experience = 360, flatpackItemID = Items.CARVED_OAK_TABLE_8552),
    DINING_TABLE_TEAK(13296, Items.CARVED_OAK_TABLE_8117, levelOverride = 38, experience = 360, flatpackItemID = Items.TEAK_TABLE_8554, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 4))),
    DINING_TABLE_CARVED_TEAK(13297, Items.CARVED_TEAK_TABLE_8119, experience = 600, flatpackItemID = Items.CARVED_TEAK_TABLE_8556),
    DINING_TABLE_MAHOGANY(13298, Items.MAHOGANY_TABLE_8120, experience = 840, flatpackItemID = Items.MAHOGANY_TABLE_8558),
    DINING_TABLE_OPULENT(13299, Items.OPULENT_TABLE_8121, experience = 3100, flatpackItemID = Items.OPULENT_TABLE_8560),

    BENCH_WOODEN(13300, Items.WOODEN_BENCH_8108, experience = 115, flatpackItemID = Items.WOODEN_BENCH_8562),
    BENCH_OAK(13301, Items.OAK_BENCH_8109, experience = 240, flatpackItemID = Items.OAK_BENCH_8564),
    BENCH_CARVED_OAK(13302, Items.CARVED_OAK_BENCH_8110, experience = 240, flatpackItemID = Items.CARVED_OAK_BENCH_8566),
    BENCH_TEAK(13303, Items.TEAK_DINING_BENCH_8111, experience = 360, flatpackItemID = Items.TEAK_DINING_BENCH_8568),
    BENCH_CARVED_TEAK(13304, Items.CARVED_TEAK_BENCH_8112, experience = 360, flatpackItemID = Items.CARVED_TEAK_BENCH_8570),
    BENCH_MAHOGANY(13305, Items.MAHOGANY_BENCH_8113, experience = 560, flatpackItemID = Items.MAHOGANY_BENCH_8572, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 6))),
    BENCH_GILDED(13306, Items.GILDED_BENCH_8114, experience = 1760, flatpackItemID = Items.GILDED_BENCH_8574),

    ROPE_PULL(13307, Items.ROPE_BELL_PULL_8099, levelOverride = 5, experience = 15, materialOverride = arrayOf(Item(Items.ROPE_954), Item(Items.OAK_PLANK_8778))),
    BELL_PULL(13308, Items.BELL_PULL_8100, levelOverride = 19, experience = 58),
    FANCY_BELL_PULL(13309, Items.POSH_BELL_PULL_8101, levelOverride = 33, experience = 58),

    WORKBENCH_WOODEN(13704, Items.WOODEN_WORKBENCH_8375, experience = 143),
    WORKBENCH_OAK(13705, Items.OAK_WORKBENCH_8376, experience = 300),
    WORKBENCH_STEEL_FRAME(13706, Items.STEEL_FRAMED_BENCH_8377, experience = 440),
    WORKBENCH_WITH_VICE(13707, Items.BENCH_WITH_VICE_8378, experience = 750, materialOverride = arrayOf(Item(Items.STEEL_FRAMED_BENCH_8377), Item(Items.OAK_PLANK_8778, 2), Item(Items.STEEL_BAR_2353))),
    WORKBENCH_WITH_LATHE(13708, Items.BENCH_WITH_LATHE_8379, experience = 1000, materialOverride = arrayOf(Item(Items.OAK_WORKBENCH_8376), Item(Items.OAK_PLANK_8778, 2), Item(Items.STEEL_BAR_2353))),

    REPAIR_BENCH(13713, Items.REPAIR_BENCH_8389, experience = 120),
    WHETSTONE(13714, Items.WHETSTONE_8390, experience = 260),
    ARMOUR_STAND(13715, Items.ARMOUR_STAND_8391, experience = 500),

    PLUMING_STAND(13716, Items.PLUMING_STAND_8392, experience = 120),
    SHIELD_EASEL(13717, Items.SHIELD_EASEL_8393, experience = 240),
    BANNER_EASEL(13718, Items.BANNER_EASEL_8394, experience = 510),

    CRAFTING_TABLE_1(13709, Items.CRAFTING_TABLE_1_8380, experience = 240),
    CRAFTING_TABLE_2(13710, Items.CRAFTING_TABLE_2_8381, experience = 1),
    CRAFTING_TABLE_3(13711, Items.CRAFTING_TABLE_3_8382, experience = 2),
    CRAFTING_TABLE_4(13712, Items.CRAFTING_TABLE_4_8383, experience = 120),

    TOOL_STORE_1(13699, Items.TOOL_STORE_1_8384, experience = 120),
    TOOL_STORE_2(13700, Items.TOOL_STORE_2_8385, experience = 120),
    TOOL_STORE_3(13701, Items.TOOL_STORE_3_8386, experience = 120),
    TOOL_STORE_4(13702, Items.TOOL_STORE_4_8387, experience = 120),
    TOOL_STORE_5(13703, Items.TOOL_STORE_5_8388, experience = 120),


    OAK_DECORATION(13606, Items.OAK_DECORATION_8102, experience = 120),
    TEAK_DECORATION(13606, Items.TEAK_DECORATION_8103, experience = 180),
    GILDED_DECORATION(13607, Items.GILDED_DECORATION_8104, experience = 1020),

    OAK_STAIRCASE(13497, Items.OAK_STAIRCASE_8249, experience = 680),
    TEAK_STAIRCASE(13499, Items.TEAK_STAIRCASE_8252, experience = 980),
    SPIRAL_STAIRCASE(13503, Items.SPIRAL_STAIRCASE_8258, experience = 1040),
    MARBLE_STAIRCASE(13501, Items.MARBLE_STAIRCASE_8257, experience = 3200),
    MARBLE_SPIRAL(13505, Items.MARBLE_SPIRAL_8259, experience = 4400),

    OAK_STAIRS_DOWN(13498, Items.OAK_STAIRCASE_8249, experience = 680),
    TEAK_STAIRS_DOWN(13500, Items.TEAK_STAIRCASE_8252, experience = 980),
    SPIRAL_STAIRS_DOWN(13504, Items.SPIRAL_STAIRCASE_8258, experience = 1040),
    MARBLE_STAIRS_DOWN(13502, Items.MARBLE_STAIRCASE_8257, experience = 3200),
    MARBLE_SPIRAL_DOWN(13506, Items.MARBLE_SPIRAL_8259, experience = 4400),

    TEAK_PORTAL(13636, Items.TEAK_PORTAL_8328, experience = 270),
    MAHOGANY_PORTAL(13637, Items.MAHOGANY_PORTAL_8329, experience = 420),
    MARBLE_PORTAL(13638, Items.MARBLE_PORTAL_8330, experience = 1500),
    TELEPORT_FOCUS(13640, Items.TELEPORT_FOCUS_8331, experience = 40),
    GREATER_TELEPORT_FOCUS(13641, Items.GREATER_FOCUS_8332, experience = 500),
    SCRYING_POOL(13639, Items.SCRYING_POOL_8333, experience = 2000),
    TEAK_VARROCK_PORTAL(13615, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_VARROCK_PORTAL(13622, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_VARROCK_PORTAL(13629, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_LUMBRIDGE_PORTAL(13616, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_LUMBRIDGE_PORTAL(13623, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_LUMBRIDGE_PORTAL(13630, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_FALADOR_PORTAL(13617, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_FALADOR_PORTAL(13624, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_FALADOR_PORTAL(13631, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_CAMELOT_PORTAL(13618, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_CAMELOT_PORTAL(13625, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_CAMELOT_PORTAL(13632, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_ARDOUGNE_PORTAL(13619, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_ARDOUGNE_PORTAL(13626, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_ARDOUGNE_PORTAL(13633, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_YANILLE_PORTAL(13620, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_YANILLE_PORTAL(13627, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_YANILLE_PORTAL(13634, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_KHARYRLL_PORTAL(13621, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_KHARYRLL_PORTAL(13628, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_KHARYRLL_PORTAL(13635, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),

    MITHRIL_ARMOUR(13491, Items.MITHRIL_ARMOUR_8270, experience = 135, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.MITHRIL_FULL_HELM_1159, 1), Item(Items.MITHRIL_PLATEBODY_1121, 1), Item(Items.MITHRIL_PLATESKIRT_1085, 1)), refundItems = arrayOf(Item(Items.MITHRIL_FULL_HELM_1159, 1), Item(Items.MITHRIL_PLATEBODY_1121, 1), Item(Items.MITHRIL_PLATESKIRT_1085, 1))),
    ADAMANT_ARMOUR(13492, Items.ADAMANTITE_ARMOUR_8271, experience = 150, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.ADAMANT_FULL_HELM_1161, 1), Item(Items.ADAMANT_PLATEBODY_1123, 1), Item(Items.ADAMANT_PLATESKIRT_1091, 1)), refundItems = arrayOf(Item(Items.ADAMANT_FULL_HELM_1161, 1), Item(Items.ADAMANT_PLATEBODY_1123, 1), Item(Items.ADAMANT_PLATESKIRT_1091, 1))),
    RUNE_ARMOUR(13493, Items.RUNITE_ARMOUR_8272, experience = 165, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.RUNE_FULL_HELM_1163, 1), Item(Items.RUNE_PLATEBODY_1127, 1), Item(Items.RUNE_PLATESKIRT_1093, 1)), refundItems = arrayOf(Item(Items.RUNE_FULL_HELM_1163, 1), Item(Items.RUNE_PLATEBODY_1127, 1), Item(Items.RUNE_PLATESKIRT_1093, 1))),
    CRAWLING_HAND(13481, Items.CRAWLING_HAND_8260, experience = 211),
    COCKATRICE_HEAD(13482, Items.COCKATRICE_HEAD_8261, experience = 224),
    BASILISK_HEAD(13483, Items.BASILISK_HEAD_8262, experience = 243),
    KURASK_HEAD(13484, Items.KURASK_HEAD_8263, experience = 357),
    ABYSSAL_DEMON_HEAD(13485, Items.ABYSSAL_HEAD_8264, experience = 389),
    KBD_HEAD(13486, Items.KBD_HEADS_8265, experience = 1103, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.KBD_HEADS_7987))),
    KQ_HEAD(13487, Items.KQ_HEAD_8266, experience = 1103, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.KQ_HEAD_7988))),
    MOUNTED_BASS(13488, Items.MOUNTED_BASS_8267, experience = 151),
    MOUNTED_SWORDFISH(13489, Items.MOUNTED_SWORDFISH_8268, experience = 230),
    MOUNTED_SHARK(13490, Items.MOUNTED_SHARK_8269, experience = 350),
    RUNE_CASE1(13507, Items.RUNE_DISPLAY_CASE_8095, experience = 190, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.MOLTEN_GLASS_1775, 2), Item(Items.FIRE_RUNE_554, 1), Item(Items.AIR_RUNE_556, 1), Item(Items.EARTH_RUNE_557, 1), Item(Items.WATER_RUNE_555, 1))),
    RUNE_CASE2(13508, Items.RUNE_DISPLAY_CASE_8095, experience = 212, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.MOLTEN_GLASS_1775, 2), Item(Items.BODY_RUNE_559, 1), Item(Items.COSMIC_RUNE_564, 1), Item(Items.CHAOS_RUNE_562, 1), Item(Items.NATURE_RUNE_561, 1))),

    CLAY_STONE(13392, Items.CLAY_ATTACK_STONE_8153, experience = 100),
    LIMESTONE_STONE(13393, Items.ATTACK_STONE_8154, experience = 200),
    MARBLE_STONE(13394, Items.MARBLE_ATT_STONE_8155, experience = 2000),
    HOOP_AND_STICK(13398, Items.HOOP_AND_STICK_8162, experience = 120),
    DARTBOARD(13400, Items.DARTBOARD_8163, experience = 290),
    ARCHERY_TARGET(13402, Items.ARCHERY_TARGET_8164, experience = 600),
    BALANCE_1(13395, Items.MAGICAL_BALANCE_1_8156, experience = 176, materialOverride = arrayOf(Item(Items.FIRE_RUNE_554, 500), Item(Items.AIR_RUNE_556, 500), Item(Items.EARTH_RUNE_557, 500), Item(Items.WATER_RUNE_555, 500))),
    BALANCE_2(13396, Items.MAGICAL_BALANCE_2_8157, experience = 252, materialOverride = arrayOf(Item(Items.FIRE_RUNE_554, 1000), Item(Items.AIR_RUNE_556, 1000), Item(Items.EARTH_RUNE_557, 1000), Item(Items.WATER_RUNE_555, 1000))),
    BALANCE_3(13397, Items.MAGICAL_BALANCE_3_8158, experience = 356, materialOverride = arrayOf(Item(Items.FIRE_RUNE_554, 2000), Item(Items.AIR_RUNE_556, 2000), Item(Items.EARTH_RUNE_557, 2000), Item(Items.WATER_RUNE_555, 2000))),
    OAK_CHEST(13385, Items.OAK_PRIZE_CHEST_8165, experience = 240),
    TEAK_CHEST(13387, Items.OAK_PRIZE_CHEST_8165, levelOverride = 44, experience = 660, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 4), Item(Items.GOLD_LEAF_8784))),
    MAHOGANY_CHEST(13389, Items.MAHOGANY_CHEST_8167, experience = 860),
    JESTER(13390, Items.JESTER_8159, experience = 360),
    TREASURE_HUNT(13379, Items.TREASURE_HUNT_8160, experience = 800),
    HANGMAN(13404, Items.HANGMAN_GAME_8161, experience = 1200),

    BOXING_RING(13129, Items.BOXING_RING_8023, experience = 570),
    FENCING_RING(13133, Items.FENCING_RING_8024, experience = 570),
    COMBAT_RING(13137, Items.COMBAT_RING_8025, experience = 630),
    BALANCE_BEAM_LEFT(13143, Items.BALANCE_BEAM_8027, experience = 1000),
    BALANCE_BEAM_CENTER(13142, Items.BALANCE_BEAM_8027, experience = 1000),
    BALANCE_BEAM_RIGHT(13144, Items.BALANCE_BEAM_8027, experience = 1000),
    RANGING_PEDESTALS(13147, Items.RANGING_PEDESTALS_8026, experience = 720),
    MAGIC_BARRIER(13145, Items.RANGING_PEDESTALS_8026, experience = 720),
    NOTHING(13721, Items.BALANCE_BEAM_8027, experience = 1000),
    NOTHING2(13721, Items.RANGING_PEDESTALS_8026, experience = 720),
    INVISIBLE_WALL(15283, Items.BOXING_RING_8023, experience = 570),
    INVISIBLE_WALL2(15284, Items.BOXING_RING_8023, experience = 570),
    INVISIBLE_WALL3(15285, Items.BOXING_RING_8023, experience = 570),
    GLOVE_RACK(13381, Items.GLOVE_RACK_8028, experience = 120),
    WEAPONS_RACK(13382, Items.WEAPONS_RACK_8029, experience = 180),
    EXTRA_WEAPONS_RACK(13383, Items.EXTRA_WEAPONS_RACK_8030, experience = 440),
    BOXING_MAT_CORNER(13126, Items.BOXING_RING_8023, experience = 570),
    FENCING_MAT_CORNER(13135, Items.FENCING_RING_8024, experience = 570),
    COMBAT_MAT_CORNER(13138, Items.COMBAT_RING_8025, experience = 630),
    BOXING_MAT_SIDE(13128, Items.BOXING_RING_8023, experience = 570),
    FENCING_MAT_SIDE(13134, Items.FENCING_RING_8024, experience = 570),
    COMBAT_MAT_SIDE(13139, Items.COMBAT_RING_8025, experience = 630),
    BOXING_MAT(13127, Items.BOXING_RING_8023, experience = 570),
    FENCING_MAT(13136, Items.FENCING_RING_8024, experience = 570),
    COMBAT_MAT(13140, Items.COMBAT_RING_8025, experience = 630),

    GAZEBO(13477, Items.GAZEBO_8192, experience = 1200),
    SMALL_FOUNTAIN(13478, Items.SMALL_FOUNTAIN_8193, experience = 500),
    LARGE_FOUNTAIN(13479, Items.LARGE_FOUNTAIN_8194, experience = 1000),
    POSH_FOUNTAIN(13480, Items.POSH_FOUNTAIN_8195, experience = 1500),
    SUNFLOWER(13446, Items.SUNFLOWER_8213, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    MARIGOLDS(13447, Items.MARIGOLDS_8214, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    ROSES(13448, Items.ROSES_8215, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    SUNFLOWER_BIG(13443, Items.SUNFLOWER_8213, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    MARIGOLDS_BIG(13444, Items.MARIGOLDS_8214, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    ROSES_BIG(13445, Items.ROSES_8215, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    ROSEMARY(13440, Items.ROSEMARY_8210, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    DAFFODILS(13441, Items.DAFFODILS_8211, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BLUEBELLS(13442, Items.BLUEBELLS_8212, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    ROSEMARY_BIG(13437, Items.ROSEMARY_8210, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    DAFFODILS_BIG(13438, Items.DAFFODILS_8211, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BLUEBELLS_BIG(13439, Items.BLUEBELLS_8212, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    THORNY_HEDGE1(13456, Items.THORNY_HEDGE_8203, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    THORNY_HEDGE2(13457, Items.THORNY_HEDGE_8203, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    THORNY_HEDGE3(13458, Items.THORNY_HEDGE_8203, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    NICE_HEDGE1(13459, Items.NICE_HEDGE_8204, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    NICE_HEDGE2(13461, Items.NICE_HEDGE_8204, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    NICE_HEDGE3(13460, Items.NICE_HEDGE_8204, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    SMALL_BOX_HEDGE1(13462, Items.SMALL_BOX_HEDGE_8205, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    SMALL_BOX_HEDGE2(13464, Items.SMALL_BOX_HEDGE_8205, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    SMALL_BOX_HEDGE3(13463, Items.SMALL_BOX_HEDGE_8205, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TOPIARY_HEDGE1(13465, Items.TOPIARY_HEDGE_8206, experience = 141, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TOPIARY_HEDGE2(13467, Items.TOPIARY_HEDGE_8206, experience = 141, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TOPIARY_HEDGE3(13466, Items.TOPIARY_HEDGE_8206, experience = 141, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    FANCY_HEDGE1(13468, Items.FANCY_HEDGE_8207, experience = 158, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    FANCY_HEDGE2(13470, Items.FANCY_HEDGE_8207, experience = 158, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    FANCY_HEDGE3(13469, Items.FANCY_HEDGE_8207, experience = 158, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_FANCY_HEDGE1(13471, Items.TALL_FANCY_HEDGE_8208, experience = 223, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_FANCY_HEDGE2(13473, Items.TALL_FANCY_HEDGE_8208, experience = 223, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_FANCY_HEDGE3(13472, Items.TALL_FANCY_HEDGE_8208, experience = 223, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_BOX_HEDGE1(13474, Items.TALL_BOX_HEDGE_8209, experience = 316, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_BOX_HEDGE2(13476, Items.TALL_BOX_HEDGE_8209, experience = 316, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_BOX_HEDGE3(13475, Items.TALL_BOX_HEDGE_8209, experience = 316, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BOUNDARY_STONES(13449, Items.BOUNDARY_STONES_8196, experience = 100),
    WOODEN_FENCE(13450, Items.WOODEN_FENCE_8197, experience = 280),
    STONE_WALL(13451, Items.STONE_WALL_8198, experience = 200),
    IRON_RAILINGS(13452, Items.IRON_RAILINGS_8199, experience = 220),
    PICKET_FENCE(13453, Items.PICKET_FENCE_8200, experience = 640),
    GARDEN_FENCE(13454, Items.GARDEN_FENCE_8201, experience = 940),
    MARBLE_WALL(13455, Items.MARBLE_WALL_8202, experience = 4000, materialOverride = arrayOf(Item(Items.MARBLE_BLOCK_8786, 10))),

    WOODEN_BED(13148, Items.WOODEN_BED_8031, experience = 117, flatpackItemID = Items.WOODEN_BED_8576),
    OAK_BED(13149, Items.OAK_BED_8032, experience = 210, flatpackItemID = Items.OAK_BED_8578),
    LARGE_OAK_BED(13150, Items.LARGE_OAK_BED_8033, experience = 330, flatpackItemID = Items.LARGE_OAK_BED_8580),
    TEAK_BED(13151, Items.TEAK_BED_8034, experience = 300, flatpackItemID = Items.TEAK_BED_8582),
    LARGE_TEAK_BED(13152, Items.LARGE_TEAK_BED_8035, experience = 480, flatpackItemID = Items.LARGE_TEAK_BED_8584),
    FOUR_POSTER(13153, Items.OBJ_4_POSTER_8036, experience = 450, flatpackItemID = Items.OBJ_4_POSTER_8586),
    GILDED_FOUR_POSTER(13154, Items.GILDED_4_POSTER_8037, experience = 1330, flatpackItemID = Items.GILDED_4_POSTER_8588),
    OAK_CLOCK(13169, Items.OAK_CLOCK_8052, experience = 142, flatpackItemID = Items.OAK_CLOCK_8590),
    TEAK_CLOCK(13170, Items.TEAK_CLOCK_8053, experience = 202, flatpackItemID = Items.TEAK_CLOCK_8592),
    GILDED_CLOCK(13171, Items.GILDED_CLOCK_8054, experience = 602, flatpackItemID = Items.GILDED_CLOCK_8594),
    SHAVING_STAND(13162, Items.SHAVING_STAND_8045, experience = 30, flatpackItemID = Items.SHAVING_STAND_8596),
    OAK_SHAVING_STAND(13163, Items.OAK_SHAVING_STAND_8046, experience = 61, flatpackItemID = Items.OAK_SHAVING_STAND_8598),
    OAK_DRESSER(13164, Items.OAK_DRESSER_8047, experience = 121, flatpackItemID = Items.OAK_DRESSER_8600),
    TEAK_DRESSER(13165, Items.TEAK_DRESSER_8048, experience = 181, flatpackItemID = Items.TEAK_DRESSER_8602),
    FANCY_TEAK_DRESSER(13166, Items.FANCY_TEAK_DRESSER_8049, experience = 182, flatpackItemID = Items.FANCY_TEAK_DRESSER_8604),
    MAHOGANY_DRESSER(13167, Items.MAHOGANY_DRESSER_8050, experience = 281, flatpackItemID = Items.MAHOGANY_DRESSER_8606),
    GILDED_DRESSER(13168, Items.GILDED_DRESSER_8051, experience = 582, flatpackItemID = Items.GILDED_DRESSER_8608),
    SHOE_BOX(13155, Items.SHOE_BOX_8038, experience = 58, flatpackItemID = Items.SHOE_BOX_8610),
    OAK_DRAWERS(13156, Items.OAK_DRAWERS_8039, experience = 120, flatpackItemID = Items.OAK_DRAWERS_8612),
    OAK_WARDROBE(13157, Items.OAK_WARDROBE_8040, experience = 180, flatpackItemID = Items.OAK_WARDROBE_8614),
    TEAK_DRAWERS(13158, Items.TEAK_DRAWERS_8041, experience = 180, flatpackItemID = Items.TEAK_DRAWERS_8616),
    TEAK_WARDROBE(13159, Items.TEAK_WARDROBE_8042, experience = 270, flatpackItemID = Items.TEAK_WARDROBE_8618),
    MAHOGANY_WARDROBE(13160, Items.MAHOGANY_DROBE_8043, experience = 420, flatpackItemID = Items.MAHOGANY_DROBE_8620, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2))),
    GILDED_WARDROBE(13161, Items.GILDED_WARDROBE_8044, experience = 720, flatpackItemID = Items.GILDED_WARDROBE_8622, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.GOLD_LEAF_8784, 1))),
    ANTIDRAGON_SHIELD(13522, Items.ANTI_DRAGON_SHIELD_8282, experience = 280, refundItems = arrayOf(Item(Items.ANTI_DRAGON_SHIELD_1540))),
    AMULET_OF_GLORY(13523, Items.AMULET_OF_GLORY_8283, experience = 290, refundItems = arrayOf(Item(Items.AMULET_OF_GLORY_1704))),
    CAPE_OF_LEGENDS(13524, Items.CAPE_OF_LEGENDS_8284, experience = 300, refundItems = arrayOf(Item(Items.CAPE_OF_LEGENDS_1052))),
    KING_ARTHUR(13510, Items.KING_ARTHUR_8285, experience = 211, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.ARTHUR_PORTRAIT_7995))),
    ELENA(13511, Items.ELENA_8286, experience = 211, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.ELENA_PORTRAIT_7996))),
    GIANT_DWARF(13512, Items.GIANT_DWARF_8287, experience = 211, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.KELDAGRIM_PORTRAIT_7997))),
    MISCELLANIANS(13513, Items.MISCELLANIANS_8288, levelOverride = 35, experience = 311, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.MISC_PORTRAIT_7998))),
    LUMBRIDGE(13517, Items.LUMBRIDGE_8289, experience = 314),
    THE_DESERT(13514, Items.THE_DESERT_8290, experience = 314),
    MORYTANIA(13518, Items.MORYTANIA_8291, experience = 314),
    KARAMJA(13516, Items.KARAMJA_8292, experience = 464),
    ISAFDAR(13515, Items.ISAFDAR_8293, experience = 464),
    SILVERLIGHT(13519, Items.SILVERLIGHT_8279, experience = 187, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.SILVERLIGHT_2402)), refundItems = arrayOf(Item(Items.SILVERLIGHT_2402))),
    EXCALIBUR(13521, Items.EXCALIBUR_8280, experience = 194, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.EXCALIBUR_35)), refundItems = arrayOf(Item(Items.EXCALIBUR_35))),
    DARKLIGHT(13520, Items.DARKLIGHT_8281, experience = 202, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.DARKLIGHT_6746)), refundItems = arrayOf(Item(Items.DARKLIGHT_6746))),
    SMALL_MAP(13525, Items.SMALL_MAP_8294, experience = 211, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.SMALL_MAP_8004))),
    MEDIUM_MAP(13526, Items.MEDIUM_MAP_8295, experience = 451),
    LARGE_MAP(13527, Items.LARGE_MAP_8296, experience = 591),

    SMALL_OBELISK(44837, Items.MINI_OBELISK_15236, experience = 676),
    OAK_PET_FEEDER(44834, Items.OAK_PET_FEEDER_15233, experience = 240),
    TEAK_PET_FEEDER(44835, Items.TEAK_PET_FEEDER_15234, experience = 380),
    MAHOGANY_PET_FEEDER(44836, Items.MAHOGANY_PET_FEEDER_15235, experience = 880),

    OAK_PET_HOUSE(44828, Items.OAK_PET_HOUSE_15227, experience = 240),
    TEAK_PET_HOUSE(44829, Items.TEAK_PET_HOUSE_15228, experience = 380),
    MAHOGANY_PET_HOUSE(44830, Items.MAHOGANY_PET_HOUSE_15229, experience = 580),
    CONSECRATED_PET_HOUSE(44831, Items.CONSECRATED_PET_HOUSE_15230, experience = 1580),
    DESECRATED_PET_HOUSE(44832, Items.DESECRATED_PET_HOUSE_15231, experience = 1580),
    NATURAL_PET_HOUSE(44833, Items.NATURAL_PET_HOUSE_15232, experience = 1580),

    GARDEN_HABITAT(44970, 15222, experience = 201, objectIds = intArrayOf(
            44970, 44980,
            44500, 44501, 44502, 44503, 44504, 44505, 44506, 44507,
            44508, 44509, 44510, 44511, 44512, 44513, 44514, 44515,
            44516, 44517, 44518, 44519, 44520, 44521, 44522, 44523,
            44524, 44525, 44526, 44527, 44528, 44529, 44530, 44531,
            44532, 44533, 44534, 44535, 44536, 44537, 44538, 44539,
            44540, 44541, 44542, 44543, 44544, 44545, 44546, 44547,
            44548, 44549, 44550, 44551, 44552, 44553, 44554, 44555,
            44556, 44557, 44558, 44559, 44560, 44561, 44562, 44563
    )),

    JUNGLE_HABITAT(44564, Items.JUNGLE_HABITAT_15223, experience = 278, objectIds = intArrayOf(
            44564, 44565, 44566, 44567, 44568, 44569, 44570, 44571,
            44572, 44573, 44574, 44575, 44576, 44577, 44578, 44579,
            44580, 44581, 44582, 44583, 44584, 44585, 44586, 44587,
            44588, 44589, 44590, 44591, 44592, 44593, 44594, 44595,
            44596, 44597, 44598, 44599, 44600, 44601, 44602, 44603,
            44604, 44605, 44606, 44607, 44608, 44609, 44610, 44611,
            44612, 44613, 44614, 44615, 44616, 44617, 44618, 44619,
            44620, 44621, 44622, 44623, 44624, 44625, 44626, 44627,
            44628, 44629
    ), materialOverride = arrayOf(
            Item(Items.BAGGED_PLANT_3_8435, 3),
            Item(Items.BAGGED_WILLOW_TREE_8423, 1),
            Item(Items.BUCKET_OF_WATER_1929, 5)
    )),

    DESERT_HABITAT(44630, Items.DESERT_HABITAT_15224, experience = 238, objectIds = intArrayOf(
            44630, 44631, 44632, 44633, 44634, 44635, 44636, 44637,
            44638, 44639, 44640, 44641, 44642, 44643, 44644, 44645,
            44646, 44647, 44648, 44649, 44650, 44651, 44652, 44653,
            44654, 44655, 44656, 44657, 44658, 44659, 44660, 44661,
            44662, 44663, 44664, 44665, 44666, 44667, 44668, 44669,
            44670, 44671, 44672, 44673, 44674, 44675, 44676, 44677,
            44678, 44679, 44680, 44681, 44682, 44683, 44684, 44685,
            44686, 44687, 44688, 44689, 44690, 44691, 44692, 44693,
            44694, 44695
    )),

    POLAR_HABITAT(44696, Items.POLAR_HABITAT_15225, experience = 373, objectIds = intArrayOf(
            44696, 44697, 44698, 44699, 44700, 44701, 44702, 44703,
            44704, 44705, 44706, 44707, 44708, 44709, 44710, 44711,
            44712, 44713, 44714, 44715, 44716, 44717, 44718, 44719,
            44720, 44721, 44722, 44723, 44724, 44725, 44726, 44727,
            44728, 44729, 44730, 44731, 44732, 44733, 44734, 44735,
            44736, 44737, 44738, 44739, 44740, 44741, 44742, 44743,
            44744, 44745, 44746, 44747, 44748, 44749, 44750, 44751,
            44752, 44753, 44754, 44755, 44756, 44757, 44758, 44759,
            44760, 44761
    )),

    VOLCANIC_HABITAT(44762, Items.VOLCANIC_HABITAT_15226, experience = 77, objectIds = intArrayOf(
            44762, 44763, 44764, 44765, 44766, 44767, 44768, 44769,
            44770, 44771, 44772, 44773, 44774, 44775, 44776, 44777,
            44778, 44779, 44780, 44781, 44782, 44783, 44784, 44785,
            44786, 44787, 44788, 44789, 44790, 44791, 44792, 44793,
            44794, 44795, 44796, 44797, 44798, 44799, 44800, 44801,
            44802, 44803, 44804, 44805, 44806, 44807, 44808, 44809,
            44810, 44811, 44812, 44813, 44814, 44815, 44816, 44817,
            44818, 44819, 44820, 44821, 44822, 44823, 44824, 44825,
            44826, 44827
    ), materialOverride = arrayOf(
            Item(Items.FIRE_RUNE_554, 1000),
            Item(Items.EARTH_RUNE_557, 1000),
            Item(Items.BAGGED_DEAD_TREE_8417, 1),
            Item(Items.STONE_SLAB_13245, 5)
    )),

    GLOBE(13649, 8341, experience = 180, flatpackItemID = Items.GLOBE_8630),
    ORNAMENTAL_GLOBE(13650, Items.ORNAMENTAL_GLOBE_8342, experience = 270, flatpackItemID = Items.ORNAMENTAL_GLOBE_8632),
    LUNAR_GLOBE(13651, Items.LUNAR_GLOBE_8343, experience = 570, flatpackItemID = Items.LUNAR_GLOBE_8634),
    CELESTIAL_GLOBE(13652, Items.CELESTIAL_GLOBE_8344, experience = 570, flatpackItemID = Items.CELESTIAL_GLOBE_8636),
    ARMILLARY_SPHERE(13653, Items.ARMILLARY_SPHERE_8345, experience = 960, flatpackItemID = Items.ARMILLARY_SPHERE_8638),
    SMALL_ORREY(13654, Items.SMALL_ORRERY_8346, experience = 1320, flatpackItemID = Items.SMALL_ORRERY_8640),
    LARGE_ORREY(13655, Items.LARGE_ORRERY_8347, experience = 1420, flatpackItemID = Items.LARGE_ORRERY_8642, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3), Item(Items.GOLD_LEAF_8784, 5))),
    OAK_LECTERN(13642, Items.OAK_LECTERN_8334, experience = 60, flatpackItemID = Items.OAK_LECTERN_8534),
    EAGLE_LECTERN(13643, Items.EAGLE_LECTERN_8335, experience = 120, flatpackItemID = Items.EAGLE_LECTERN_8536),
    DEMON_LECTERN(13644, Items.DEMON_LECTERN_8336, experience = 120, flatpackItemID = Items.DEMON_LECTERN_8538),
    TEAK_EAGLE_LECTERN(13645, Items.TEAK_EAGLE_LECTERN_8337, experience = 180, flatpackItemID = Items.TEAK_EAGLE_LECTERN_8540),
    TEAK_DEMON_LECTERN(13646, Items.TEAK_DEMON_LECTERN_8338, experience = 180, flatpackItemID = Items.TEAK_DEMON_LECTERN_8542),
    MAHOGANY_EAGLE_LECTERN(13647, Items.MAHOGANY_EAGLE_8339, experience = 580, flatpackItemID = Items.MAHOGANY_EAGLE_8544),
    MAHOGANY_DEMON_LECTERN(13648, Items.MAHOGANY_DEMON_8340, experience = 580, flatpackItemID = Items.MAHOGANY_DEMON_8546),
    CRYSTAL_BALL(13659, Items.CRYSTAL_BALL_8351, experience = 280, flatpackItemID = Items.CRYSTAL_BALL_8624),
    ELEMENTAL_SPHERE(13660, Items.ELEMENTAL_SPHERE_8352, experience = 580, flatpackItemID = Items.ELEMENTAL_SPHERE_8626),
    CRYSTAL_OF_POWER(13661, Items.CRYSTAL_OF_POWER_8353, experience = 890, flatpackItemID = Items.CRYSTAL_OF_POWER_8628),
    ALCHEMICAL_CHART(13662, Items.ALCHEMICAL_CHART_8354, experience = 30),
    ASTRONOMICAL_CHART(13663, Items.ASTRONOMICAL_CHART_8355, experience = 45),
    INFERNAL_CHART(13664, Items.INFERNAL_CHART_8356, experience = 60),
    TELESCOPE1(13656, Items.WOODEN_TELESCOPE_8348, experience = 121, flatpackItemID = Items.WOODEN_TELESCOPE_8644),
    TELESCOPE2(13657, Items.TEAK_TELESCOPE_8349, experience = 181, flatpackItemID = Items.TEAK_TELESCOPE_8646),
    TELESCOPE3(13658, Items.MAHOGANY_SCOPE_8350, experience = 580, flatpackItemID = Items.MAHOGANY_SCOPE_8648, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.MOLTEN_GLASS_1775, 1))),

    OAK_TREASURE_CHEST(18804, Items.OAK_TREASURE_CHEST_9839, experience = 120, flatpackItemID = Items.OAK_TREASURE_CHEST_9862),
    TEAK_TREASURE_CHEST(18806, Items.TEAK_TREAS_CHEST_9840, experience = 180, flatpackItemID = Items.TEAK_TREAS_CHEST_9863),
    MAHOGANY_TREASURE_CHEST(18808, Items.MGANY_TREAS_CHEST_9841, experience = 280, flatpackItemID = Items.MGANY_TREAS_CHEST_9864),
    OAK_ARMOUR_CASE(18778, Items.OAK_ARMOUR_CASE_9826, experience = 180, flatpackItemID = Items.OAK_ARMOUR_CASE_9859),
    TEAK_ARMOUR_CASE(18780, Items.TEAK_ARMOUR_CASE_9827, experience = 270, flatpackItemID = Items.TEAK_ARMOUR_CASE_9860),
    MGANY_ARMOUR_CASE(18782, Items.MGANY_ARMR_CASE_9828, experience = 420, flatpackItemID = Items.MGANY_ARMR_CASE_9861),
    OAK_MAGIC_WARDROBE(18784, Items.OAK_MAGIC_WARDROBE_9829, experience = 240, flatpackItemID = Items.OAK_MAGIC_WARDROBE_9852),
    C_OAK_MAGIC_WARDROBE(18786, Items.CARVED_OAK_MAGIC_WARDROBE_9830, experience = 360, flatpackItemID = Items.CARVED_OAK_MAGIC_WARDROBE_9853),
    TEAK_MAGIC_WARDROBE(18788, Items.TEAK_MAGIC_WARDROBE_9831, experience = 360, flatpackItemID = Items.TEAK_MAGIC_WARDROBE_9854),
    C_TEAK_MAGIC_WARDROBE(18790, Items.CARVED_TEAK_MAGIC_WARDROBE_9832, experience = 540, flatpackItemID = Items.CARVED_TEAK_MAGIC_WARDROBE_9855),
    MGANY_MAGIC_WARDROBE(18792, Items.MAHOGANY_MAGIC_WARDROBE_9833, experience = 560, flatpackItemID = Items.MAHOGANY_MAGIC_WARDROBE_9856),
    GILDED_MAGIC_WARDROBE(18794, Items.GILDED_MAGIC_WARDROBE_9834, experience = 860, flatpackItemID = Items.GILDED_MAGIC_WARDROBE_9857),
    MARBLE_MAGIC_WARDROBE(18796, Items.MARBLE_MAGIC_WARDROBE_9835, experience = 500, flatpackItemID = Items.MARBLE_MAGIC_WARDROBE_9858),
    OAK_CAPE_RACK(18766, Items.OAK_CAPE_RACK_9817, experience = 240, flatpackItemID = Items.OAK_CAPE_RACK_9843),
    TEAK_CAPE_RACK(18767, Items.TEAK_CAPE_RACK_9818, experience = 360, flatpackItemID = Items.TEAK_CAPE_RACK_9844),
    MGANY_CAPE_RACK(18768, Items.MGANY_CAPE_RACK_9819, experience = 560, flatpackItemID = Items.MGANY_CAPE_RACK_9845),
    GILDED_CAPE_RACK(18769, Items.GILDED_CAPE_RACK_9820, experience = 860, flatpackItemID = Items.GILDED_CAPE_RACK_9846),
    MARBLE_CAPE_RACK(18770, Items.MARBLE_CAPE_RACK_9821, experience = 500, flatpackItemID = Items.MARBLE_CAPE_RACK_9847),
    MAGIC_CAPE_RACK(18771, Items.MAGICAL_CAPE_RACK_9822, experience = 1000, flatpackItemID = Items.MAGICAL_CAPE_RACK_9848),
    OAK_TOY_BOX(18798, Items.OAK_TOY_BOX_9836, experience = 120, flatpackItemID = Items.OAK_TOY_BOX_9849),
    TEAK_TOY_BOX(18800, Items.TEAK_TOY_BOX_9837, experience = 180, flatpackItemID = Items.TEAK_TOY_BOX_9850),
    MAHOGANY_TOY_BOX(18802, Items.MAHOGANY_TOY_BOX_9838, experience = 280, flatpackItemID = Items.MAHOGANY_TOY_BOX_9851),
    OAK_COSTUME_BOX(18772, Items.OAK_COSTUME_BOX_9823, experience = 120, flatpackItemID = Items.OAK_COSTUME_BOX_9865),
    TEAK_COSTUME_BOX(18774, Items.TEAK_COSTUME_BOX_9824, experience = 180, flatpackItemID = Items.TEAK_COSTUME_BOX_9866),
    MAHOGANY_COSTUME_BOX(18776, Items.MAHOGANY_COS_BOX_9825, experience = 280, flatpackItemID = Items.MAHOGANY_COS_BOX_9867),

    OAK_ALTAR(13179, Items.OAK_ALTAR_8062, experience = 240),
    TEAK_ALTAR(13182, Items.TEAK_ALTAR_8063, experience = 360),
    CLOTH_ALTAR(13185, Items.CLOTH_COVERD_ALTAR_8064, experience = 390),
    MAHOGANY_ALTAR(13188, Items.MAHOGANY_ALTAR_8065, experience = 590),
    LIMESTONE_ALTAR(13191, Items.LIMESTONE_ALTAR_8066, experience = 910, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 6), Item(Items.BOLT_OF_CLOTH_8790, 2), Item(Items.LIMESTONE_BRICK_3420, 2))),
    MARBLE_ALTAR(13194, Items.MARBLE_ALTAR_8067, experience = 1030),
    GILDED_ALTAR(13197, Items.GILDED_ALTAR_8068, experience = 2230, materialOverride = arrayOf(Item(Items.MARBLE_BLOCK_8786, 2), Item(Items.BOLT_OF_CLOTH_8790, 2), Item(Items.GOLD_LEAF_8784, 4))),
    SMALL_STATUE(13271, Items.SMALL_STATUES_8082, experience = 40),
    MEDIUM_STATUE(13272, Items.MEDIUM_STATUES_8083, experience = 500),
    LARGE_STATUE(13282, Items.LARGE_STATUES_8084, experience = 1500),
    WINDCHIMES(13214, Items.WINDCHIMES_8079, experience = 323, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 4), Item(Items.STEEL_BAR_2353, 4))),
    BELLS(13215, Items.BELLS_8080, experience = 480),
    ORGAN(13216, Items.ORGAN_8081, experience = 680),
    SARADOMIN_SYMBOL(13172, Items.SARADOMIN_SYMBOL_8055, experience = 120),
    ZAMORAK_SYMBOL(13173, Items.ZAMORAK_SYMBOL_8056, experience = 120),
    GUTHIX_SYMBOL(13174, Items.GUTHIX_SYMBOL_8057, experience = 120),
    SARADOMIN_ICON(13175, Items.SARADOMIN_ICON_8058, experience = 960),
    ZAMORAK_ICON(13176, Items.ZAMORAK_ICON_8059, experience = 960),
    GUTHIX_ICON(13177, Items.GUTHIX_ICON_8060, experience = 960),
    ICON_OF_BOB(13178, Items.ICON_OF_BOB_8061, experience = 1160),
    STEEL_TORCHES(13202, Items.STEEL_TORCHES_8070, experience = 80),
    WOODEN_TORCHES(13200, Items.WOODEN_TORCHES_8069, experience = 58),
    STEEL_CANDLESTICKS(13204, Items.STEEL_CANDLESTICKS_8071, experience = 124),
    GOLD_CANDLESTICKS(13206, Items.GOLD_CANDLESTICKS_8072, experience = 46),
    INCENSE_BURNERS(13208, Items.INCENSE_BURNERS_8073, experience = 280),
    MAHOGANY_BURNERS(13210, Items.MAHOGANY_BURNERS_8074, experience = 600),
    MARBLE_BURNERS(13212, Items.MARBLE_BURNERS_8075, experience = 1600),
    SHUTTERED_WINDOW(13253, Items.SHUTTERED_WINDOW_8076, experience = 228, objectIds = intArrayOf(13253, 13226, 13235, 13244, 13217, 13262)),
    DECORATIVE_WINDOW(13254, Items.DECORATIVE_WINDOW_8077, experience = 200, objectIds = intArrayOf(13254, 13227, 13236, 13245, 13218, 13263)),
    STAINED_GLASS(13255, Items.STAINED_GLASS_8078, experience = 400, objectIds = intArrayOf(13255, 13228, 13237, 13246, 13219, 13264)),

    OAK_THRONE(13665, Items.OAK_THRONE_8357, experience = 800),
    TEAK_THRONE(13666, Items.TEAK_THRONE_8358, experience = 1450),
    MAHOGANY_THRONE(13667, Items.MAHOGANY_THRONE_8359, experience = 2200),
    GILDED_THRONE(13668, Items.GILDED_THRONE_8360, experience = 1700),
    SKELETON_THRONE(13669, Items.SKELETON_THRONE_8361, experience = 7003),
    CRYSTAL_THRONE(13670, Items.CRYSTAL_THRONE_8362, experience = 15000),
    DEMONIC_THRONE(13671, Items.DEMONIC_THRONE_8363, experience = 25000),
    OAK_LEVER(13672, Items.OAK_LEVER_8364, experience = 300),
    TEAK_LEVER(13673, Items.TEAK_LEVER_8365, experience = 450),
    MAHOGANY_LEVER(13674, Items.MAHOGANY_LEVER_8366, experience = 700),
    FLOOR_DECORATION(13689, Items.FLOOR_DECORATION_8370, experience = 700, objectIds = intArrayOf(13689, 13686, 13687, 13688, 13684, 13685)),
    STEEL_CAGE(13689, Items.STEEL_CAGE_8371, experience = 1100, objectIds = intArrayOf(13689, 13686, 13687, 13688, 13684, 13685)),
    FLOOR_TRAP(13689, Items.TRAPDOOR_8372, experience = 770, objectIds = intArrayOf(13689, 13686, 13687, 13688, 13684, 13685)),
    MAGIC_CIRCLE(13689, Items.LESSER_MAGIC_CAGE_8373, experience = 2700, objectIds = intArrayOf(13689, 13686, 13687, 13688, 13684, 13685)),
    MAGIC_CAGE(13689, Items.GREATER_MAGIC_CAGE_8374, experience = 4700, objectIds = intArrayOf(13689, 13686, 13687, 13688, 13684, 13685)),
    OAK_TRAPDOOR(13675, Items.TRAPDOOR_8367, experience = 300),
    TEAK_TRAPDOOR(13676, Items.TRAPDOOR_8368, experience = 450),
    MAHOGANY_TRAPDOOR(13677, Items.TRAPDOOR_8369, experience = 700),
    CARVED_TEAK_BENCH(13694, Items.CARVED_TEAK_BENCH_8112, experience = 360),
    MAHOGANY_BENCH(13695, Items.MAHOGANY_BENCH_8113, experience = 560),
    GILDED_BENCH(13696, Items.GILDED_BENCH_8114, experience = 1760),
    OAK_DECO(13798, Items.OAK_DECORATION_8102, experience = 120),
    TEAK_DECO(13814, Items.TEAK_DECORATION_8103, experience = 180),
    GILDED_DECO(13782, Items.GILDED_DECORATION_8104, experience = 1020),
    ROUND_SHIELD(13734, Items.ROUND_SHIELD_8105, experience = 120),
    SQUARE_SHIELD(13766, Items.SQUARE_SHIELD_8106, experience = 360),
    KITE_SHIELD(13750, Items.KITE_SHIELD_8107, experience = 420),

    SPIKES_MID(13334, Items.SPIKES_8302, experience = 623),
    SPIKES_SIDE(13335, Items.SPIKES_8302, experience = 623),
    SPIKES_CORNER(13336, Items.SPIKES_8302, experience = 623),
    SPIKES_FL(13338, Items.SPIKES_8302, experience = 623),
    TENTACLE_MID(13331, Items.TENTACLE_POOL_8303, experience = 326),
    TENTACLE_SIDE(13332, Items.TENTACLE_POOL_8303, experience = 326),
    TENTACLE_CORNER(13333, Items.TENTACLE_POOL_8303, experience = 326),
    TENTACLE_FL(13338, Items.TENTACLE_POOL_8303, experience = 326),
    FP_FLOOR_MID(13371, Items.FLAME_PIT_8304, experience = 357),
    FP_FLOOR_SIDE(13371, Items.FLAME_PIT_8304, experience = 357),
    FP_FLOOR_CORNER(13371, Items.FLAME_PIT_8304, experience = 357),
    FLAME_PIT(13337, Items.FLAME_PIT_8304, experience = 357),
    ROCNAR_FLOOR_MID(13371, Items.ROCNAR_8305, experience = 387),
    ROCNAR_FLOOR_SIDE(13371, Items.ROCNAR_8305, experience = 387),
    ROCNAR_FLOOR_CORNER(13371, Items.ROCNAR_8305, experience = 387),
    ROCNAR(13373, Items.ROCNAR_8305, experience = 387),
    ROCNAR_FL(13338, Items.ROCNAR_8305, experience = 387),
    OAK_CAGE(13313, Items.OAK_CAGE_8297, experience = 640),
    OAK_CAGE_DOOR(13314, Items.OAK_CAGE_8297, experience = 640),
    OAK_STEEL_CAGE(13316, Items.OAK_AND_STEEL_CAGE_8298, experience = 800),
    OAK_STEEL_CAGE_DOOR(13317, Items.OAK_AND_STEEL_CAGE_8298, experience = 800),
    STEEL_CAGE_OU(13319, Items.STEEL_CAGE_8299, experience = 400),
    STEEL_CAGE_DOOR(13320, Items.STEEL_CAGE_8299, experience = 400),
    SPIKED_CAGE(13322, Items.SPIKED_CAGE_8300, experience = 500),
    SPIKED_CAGE_DOOR(13323, Items.SPIKED_CAGE_8300, experience = 500),
    BONE_CAGE(13325, Items.BONE_CAGE_8301, experience = 603),
    BONE_CAGE_DOOR(13326, Items.BONE_CAGE_8301, experience = 603),
    SKELETON_GUARD(13366, Items.SKELETON_GUARD_8131, experience = 223),
    GUARD_DOG(13367, Items.GUARD_DOG_8132, experience = 273),
    HOBGOBLIN(13368, Items.HOBGOBLIN_GUARD_8133, experience = 316),
    BABY_RED_DRAGON(13372, Items.BABY_RED_DRAGON_8134, experience = 387),
    HUGE_SPIDER(13370, Items.HUGE_SPIDER_8135, experience = 447),
    TROLL(13369, Items.TROLL_GUARD_8136, experience = 1000),
    HELLHOUND(2715, Items.HELLHOUND_8137, experience = 2236),

    OAK_LADDER(13328, Items.OAK_LADDER_8306, experience = 300),
    TEAK_LADDER(13329, Items.TEAK_LADDER_8307, experience = 450),
    MAHOGANY_LADDER(13330, Items.MAHOGANY_LADDER_8308, experience = 700),
    DECORATIVE_BLOOD(13312, Items.DECORATIVE_BLOOD_8125, experience = 4),
    DECORATIVE_PIPE(13311, Items.DECORATIVE_PIPE_8126, experience = 120),
    HANGING_SKELETON(13310, Items.HANGING_SKELETON_8127, experience = 3),
    CANDLE(13342, Items.CANDLES_8128, experience = 243),
    TORCH(13341, Items.TORCHES_8129, experience = 244),
    SKULL_TORCH(13343, Items.SKULL_TORCHES_8130, experience = 246),

    OAK_DOOR_LEFT(13344, Items.OAK_DOOR_8122, experience = 600),
    OAK_DOOR_RIGHT(13345, Items.OAK_DOOR_8122, experience = 600),
    STEEL_DOOR_LEFT(13346, Items.STEEL_PLATED_DOOR_8123, experience = 800),
    STEEL_DOOR_RIGHT(13347, Items.STEEL_PLATED_DOOR_8123, experience = 800),
    MARBLE_DOOR_LEFT(13348, Items.MARBLE_DOOR_8124, experience = 2000),
    MARBLE_DOOR_RIGHT(13349, Items.MARBLE_DOOR_8124, experience = 2000),
    SPIKE_TRAP(13356, Items.SPIKE_TRAP_8143, experience = 223),
    MAN_TRAP(13357, Items.MAN_TRAP_8144, experience = 273),
    TANGLE_TRAP(13358, Items.TANGLE_VINE_8145, experience = 316),
    MARBLE_TRAP(13359, Items.MARBLE_TRAP_8146, experience = 387),
    TELEPORT_TRAP(13360, Items.TELEPORT_TRAP_8147, experience = 447),
    PIT_DOG(39260, 18791, levelOverride = 70, experience = 200, materialOverride = arrayOf(Item(Items.COINS_995, 40000))),
    PIT_OGRE(39261, 18792, levelOverride = 73, experience = 234, materialOverride = arrayOf(Item(Items.COINS_995, 55000))),
    PIT_ROCK_PROTECTOR(39262, 18793, levelOverride = 79, experience = 300, materialOverride = arrayOf(Item(Items.COINS_995, 90000))),
    PIT_SCABARITE(39263, 18794, levelOverride = 84, experience = 387, materialOverride = arrayOf(Item(Items.COINS_995, 150000))),
    PIT_BLACK_DEMON(39264, 18795, levelOverride = 89, experience = 547, materialOverride = arrayOf(Item(Items.COINS_995, 300000))),
    PIT_IRON_DRAGON(39265, 18796, levelOverride = 97, experience = 2738, materialOverride = arrayOf(Item(Items.COINS_995, 7500000))),

    DEMON(13378, Items.DEMON_8138, experience = 707),
    KALPHITE_SOLDIER(13374, Items.KALPHITE_SOLDIER_8139, experience = 866),
    TOK_XIL(13377, Items.TOK_XIL_8140, experience = 2236),
    DAGANNOTH(13376, Items.DAGANNOTH_8141, experience = 2738),
    STEEL_DRAGON(13375, Items.STEEL_DRAGON_8142, experience = 3162, materialOverride = arrayOf(Item(Items.COINS_995, 1000000))),
    WOODEN_CRATE(13283, Items.WOODEN_CRATE_8148, experience = 143),
    OAK_T_CHEST(13285, Items.OAK_CHEST_8149, experience = 340),
    TEAK_T_CHEST(13287, Items.TEAK_CHEST_8150, experience = 530),
    MGANY_T_CHEST(13289, Items.MAHOGANY_CHEST_8151, experience = 1000),
    MAGIC_CHEST(13291, Items.MAGIC_CHEST_8152, experience = 1000),

    BASIC_WOOD_WINDOW(13099, -1, levelOverride = 1, experience = 0, materialOverride = emptyArray()),
    BASIC_STONE_WINDOW(13091, -1, levelOverride = 1, experience = 0, materialOverride = emptyArray()),
    WHITEWASHED_STONE_WINDOW(13005, -1, levelOverride = 1, experience = 0, materialOverride = emptyArray()),
    FREMENNIK_WINDOW(13112, -1, levelOverride = 1, experience = 0, materialOverride = emptyArray()),
    TROPICAL_WOOD_WINDOW(10816, -1, levelOverride = 1, experience = 0, materialOverride = emptyArray()),
    FANCY_STONE_WINDOW(13117, -1, levelOverride = 1, experience = 0, materialOverride = emptyArray()),

    FLATPACK(-1, -1, levelOverride = 1, experience = 0, materialOverride = emptyArray()),
    ;


    val level: Int by lazy {
        levelOverride ?: ItemDefinition.forId(interfaceItem).getParam(LEVEL_PARAM, -1).also {
            check(it >= 0) { "Missing Construction level for item $interfaceItem" }
        }
    }

    val items: Array<Item> by lazy {
        materialOverride ?: loadMaterials(interfaceItem)
    }

    /**
     * Number of nails consumed by the existing plank building mechanic.
     */
    val nailAmount: Int
        get() = items.firstOrNull { it.id == Items.PLANK_960 }?.amount ?: 0

    fun getObjectId(house: HouseManager, hotspot: BuildHotspot): Int {
        val id = getObjectId(house.style)
        return if (hotspot.type == BuildHotspotType.CREST) id + house.crest.ordinal else id
    }

    fun getObjectId(style: HousingStyle): Int = objectIds?.get(style.ordinal) ?: objectId

    companion object {
        private const val LEVEL_PARAM = 23
        private const val FIRST_MATERIAL_PARAM = 211
        private const val LAST_MATERIAL_PARAM = 221

        private val byObjectId by lazy { indexBy { it.objectId } }
        private val byInterfaceItem by lazy { indexBy { it.interfaceItem } }
        private val byFlatpackItem by lazy { indexBy { it.flatpackItemID } }

        private fun indexBy(key: (Decoration) -> Int): Map<Int, Decoration> =
            HashMap<Int, Decoration>().apply {
                for (decoration in values()) putIfAbsent(key(decoration), decoration)
            }

        /**
         * Reads the material slots from the furniture's inventory definition.
         * Steel nail placeholders matching the plank requirement are handled by NailType.
         */
        private fun loadMaterials(interfaceItem: Int): Array<Item> {
            val definition = ItemDefinition.forId(interfaceItem)
            val materials = ArrayList<Item>(6)
            for (param in FIRST_MATERIAL_PARAM..LAST_MATERIAL_PARAM step 2) {
                val id = definition.getParam(param, -1)
                if (id < 0) continue
                val amount = definition.getParam(param + 1, 0)
                check(amount > 0) { "Invalid Construction material for item $interfaceItem, param $param" }
                materials.add(Item(id, amount))
            }
            check(materials.isNotEmpty()) { "Missing Construction materials for item $interfaceItem" }
            val nails = materials.firstOrNull { it.id == Items.PLANK_960 }?.amount ?: 0
            if (nails > 0) {
                val placeholder = materials.indexOfFirst { it.id == Items.STEEL_NAILS_1539 && it.amount == nails }
                if (placeholder >= 0) materials.removeAt(placeholder)
            }
            return materials.toTypedArray()
        }

        @JvmStatic
        fun getDecoration(player: Player, scenery: Scenery): Decoration? {
            val house = player.houseManager
            val location = scenery.location
            val room = house.getRoom(location) ?: return null
            for (hotspot in room.hotspots) {
                if (hotspot.currentX == location.chunkOffsetX && hotspot.currentY == location.chunkOffsetY) {
                    val decoration = hotspot.getDecoration()
                    if (decoration != null && decoration.getObjectId(house, hotspot.hotspot) == scenery.id) {
                        return decoration
                    }
                }
            }
            return null
        }

        @JvmStatic
        fun forObjectId(objectId: Int): Decoration? = byObjectId[objectId]

        @JvmStatic
        fun forInterfaceItemId(interfaceId: Int): Decoration? = byInterfaceItem[interfaceId]

        @JvmStatic
        fun forFlatpackItemId(flatpackId: Int): Decoration? = byFlatpackItem[flatpackId]

        @JvmStatic
        fun forName(name: String?): Decoration? = if (name == null) null else try {
            valueOf(name)
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
