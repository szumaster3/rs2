package content.global.skill.construction

import core.cache.def.impl.ItemDefinition
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import shared.consts.Items
import shared.consts.Scenery as Objects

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
    PORTAL(Objects.PORTAL_13405, Items.EXIT_PORTAL_8168, experience = 100),
    ROCK(Objects.ROCK_13406, Items.DECORATIVE_ROCK_8169, experience = 100),
    POND(Objects.POND_13407, Items.POND_8170, experience = 100),
    IMP_STATUE(Objects.STATUE_13408, Items.IMP_STATUE_8171, experience = 150),
    DUNGEON_ENTRANCE(Objects.DUNGEON_ENTRANCE_13409, Items.DUNGEON_ENTRANCE_8172, experience = 500),

    BIG_DEAD_TREE(Objects.DEAD_TREE_13411, Items.TREE_8173, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_TREE(Objects.TREE_13412, Items.NICE_TREE_8174, experience = 44, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_OAK_TREE(Objects.OAK_TREE_13413, Items.OAK_TREE_8175, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_WILLOW_TREE(Objects.WILLOW_TREE_13414, Items.WILLOW_TREE_8176, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_MAPLE_TREE(Objects.MAPLE_TREE_13415, Items.MAPLE_TREE_8177, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_YEW_TREE(Objects.YEW_TREE_13416, Items.YEW_TREE_8178, experience = 141, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BIG_MAGIC_TREE(Objects.MAGIC_TREE_13417, Items.MAGIC_TREE_8179, experience = 223, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    DEAD_TREE(Objects.DEAD_TREE_13418, Items.TREE_8173, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TREE(Objects.TREE_13419, Items.NICE_TREE_8174, experience = 44, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    OAK_TREE(Objects.OAK_TREE_13420, Items.OAK_TREE_8175, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    WILLOW_TREE(Objects.WILLOW_TREE_13421, Items.WILLOW_TREE_8176, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    MAPLE_TREE(Objects.MAPLE_TREE_13423, Items.MAPLE_TREE_8177, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    YEW_TREE(Objects.YEW_TREE_13422, Items.YEW_TREE_8178, experience = 141, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    MAGIC_TREE(Objects.MAGIC_TREE_13424, Items.MAGIC_TREE_8179, experience = 223, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    FERN(Objects.FERN_13425, Items.FERN_8186, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BUSH(Objects.BUSH_13426, Items.BUSH_8187, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_PLANT(Objects.TALL_PLANT_13427, Items.TALL_PLANT_8188, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    SHORT_PLANT(Objects.SHORT_PLANT_13428, Items.SHORT_PLANT_8189, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    LARGE_LEAF_PLANT(Objects.LARGE_LEAF_PLANT_13429, Items.LARGE_LEAF_PLANT_8190, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    HUGE_PLANT(Objects.HUGE_PLANT_13430, Items.HUGE_PLANT_8191, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    PLANT(Objects.PLANT_13431, Items.PLANT_8180, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    SMALL_FERN(Objects.SMALL_FERN_13432, Items.SMALL_FERN_8181, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    FERN_SP(Objects.FERN_13433, Items.FERN_8182, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    DOCK_LEAF(Objects.DOCK_LEAF_13434, Items.DOCK_LEAF_8183, experience = 31, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    THISTLE(Objects.THISTLE_13435, Items.THISTLE_8184, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    REEDS(Objects.REEDS_13436, Items.REEDS_8185, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),

    CRUDE_CHAIR(Objects.CHAIR_13581, Items.CRUDE_WOODEN_CHAIR_8309, experience = 66, flatpackItemID = Items.CRUDE_WOODEN_CHAIR_8496),
    WOODEN_CHAIR(Objects.CHAIR_13582, Items.WOODEN_CHAIR_8310, experience = 96, flatpackItemID = Items.WOODEN_CHAIR_8498),
    ROCKING_CHAIR(Objects.CHAIR_13583, Items.ROCKING_CHAIR_8311, experience = 96, flatpackItemID = Items.ROCKING_CHAIR_8500),
    OAK_CHAIR(Objects.CHAIR_13584, Items.OAK_CHAIR_8312, experience = 120, flatpackItemID = Items.OAK_CHAIR_8502),
    OAK_ARMCHAIR(Objects.CHAIR_13585, Items.OAK_ARMCHAIR_8313, experience = 180, flatpackItemID = Items.OAK_ARMCHAIR_8504),
    TEAK_ARMCHAIR(Objects.CHAIR_13586, Items.TEAK_ARMCHAIR_8314, experience = 180, flatpackItemID = Items.TEAK_ARMCHAIR_8506),
    MAHOGANY_ARMCHAIR(Objects.CHAIR_13587, Items.MAHOGANY_ARMCHAIR_8315, experience = 280, flatpackItemID = Items.MAHOGANY_ARMCHAIR_8508),

    BROWN_RUG_CORNER(Objects.RUG_13588, Items.BROWN_RUG_8316, experience = 30),
    RED_RUG_CORNER(Objects.RUG_13591, Items.RUG_8317, experience = 60),
    OPULENT_RUG_CORNER(Objects.RUG_13594, Items.OPULENT_RUG_8318, experience = 360),
    BROWN_RUG_END(Objects.RUG_13589, Items.BROWN_RUG_8316, experience = 30),
    RED_RUG_END(Objects.RUG_13592, Items.RUG_8317, experience = 60),
    OPULENT_RUG_END(Objects.RUG_13595, Items.OPULENT_RUG_8318, experience = 360),
    BROWN_RUG_CENTER(Objects.RUG_13590, Items.BROWN_RUG_8316, experience = 30),
    RED_RUG_CENTER(Objects.RUG_13593, Items.RUG_8317, experience = 60),
    OPULENT_RUG_CENTER(Objects.RUG_13596, Items.OPULENT_RUG_8318, experience = 360),

    CLAY_FIREPLACE(Objects.CLAY_FIREPLACE_13609, Items.CLAY_FIREPLACE_8325, experience = 30),
    STONE_FIREPLACE(Objects.LIMESTONE_FIREPLACE_13611, Items.STONE_FIREPLACE_8326, experience = 40),
    MARBLE_FIREPLACE(Objects.MARBLE_FIREPLACE_13613, Items.MARBLE_FIREPLACE_8327, experience = 500),

    TORN_CURTAINS(Objects.CURTAINS_13603, Items.TORN_CURTAINS_8322, experience = 132),
    CURTAINS(Objects.CURTAINS_13604, Items.CURTAINS_8323, experience = 225),
    OPULENT_CURTAINS(Objects.CURTAINS_13605, Items.OPULENT_CURTAINS_8324, experience = 315),

    WOODEN_BOOKCASE(Objects.BOOKCASE_13597, Items.WOODEN_BOOKCASE_8319, experience = 132, flatpackItemID = Items.WOODEN_BOOKCASE_8510),
    OAK_BOOKCASE(Objects.BOOKCASE_13598, Items.OAK_BOOKCASE_8320, experience = 225, flatpackItemID = Items.OAK_BOOKCASE_8512),
    MAHOGANY_BOOKCASE(Objects.BOOKCASE_13599, Items.MAHOGANY_BKCASE_8321, experience = 315, flatpackItemID = Items.MAHOGANY_BKCASE_8514),

    BASIC_BEER_BARREL(Objects.BEER_BARREL_13568, Items.BEER_BARREL_8239, experience = 87, flatpackItemID = Items.BEER_BARREL_8516),
    CIDER_BARREL(Objects.CIDER_BARREL_13569, Items.CIDER_BARREL_8240, experience = 91, flatpackItemID = Items.CIDER_BARREL_8518),
    ASGARNIAN_ALE_BARREL(Objects.ASGARNIAN_ALE_13570, Items.ASGARNIAN_ALE_8241, experience = 184, flatpackItemID = Items.ASGARNIAN_ALE_8520),
    GREENMANS_ALE_BARREL(Objects.GREENMANS_ALE_13571, Items.GREENMANS_ALE_8242, experience = 184, flatpackItemID = Items.GREENMANS_ALE_8522),
    DRAGON_BITTER_BARREL(Objects.DRAGON_BITTER_13572, Items.DRAGON_BITTER_8243, experience = 224, flatpackItemID = Items.DRAGON_BITTER_8524, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.DRAGON_BITTER_1911, 8), Item(Items.STEEL_BAR_2353, 2))),
    CHEFS_DELIGHT_BARREL(Objects.CHEFS_DELIGHT_13573, Items.CHEFS_DELIGHT_8244, experience = 224, flatpackItemID = Items.CHEFS_DELIGHT_8526, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.CHEFS_DELIGHT_5755, 8), Item(Items.STEEL_BAR_2353, 2))),

    KITCHEN_WOODEN_TABLE(Objects.WOODEN_TABLE_13577, Items.WOOD_KITCHEN_TABLE_8246, experience = 87, flatpackItemID = Items.WOOD_KITCHEN_TABLE_8528),
    KITCHEN_OAK_TABLE(Objects.OAK_TABLE_13578, Items.OAK_KITCHEN_TABLE_8247, experience = 180, flatpackItemID = Items.OAK_KITCHEN_TABLE_8530),
    KITCHEN_TEAK_TABLE(Objects.TEAK_TABLE_13579, Items.TEAK_KITCHEN_TABLE_8248, experience = 270, flatpackItemID = Items.TEAK_KITCHEN_TABLE_8532),

    BASIC_FIREPIT(Objects.FIREPIT_13528, Items.FIREPIT_8216, experience = 40, materialOverride = arrayOf(Item(Items.SOFT_CLAY_1761, 2), Item(Items.STEEL_BAR_2353))),
    FIREPIT_WITH_HOOK(Objects.FIREPIT_WITH_HOOK_13529, Items.FIREPIT_WITH_HOOK_8217, experience = 60, materialOverride = arrayOf(Item(Items.SOFT_CLAY_1761, 2), Item(Items.STEEL_BAR_2353, 2))),
    FIREPIT_WITH_POT(Objects.FIREPIT_WITH_POT_13531, Items.FIREPIT_WITH_POT_8218, experience = 80, materialOverride = arrayOf(Item(Items.SOFT_CLAY_1761, 2), Item(Items.STEEL_BAR_2353, 3))),
    SMALL_OVEN(Objects.SMALL_OVEN_13533, Items.SMALL_OVEN_8219, experience = 80),
    LARGE_OVEN(Objects.LARGE_OVEN_13536, Items.LARGE_OVEN_8220, experience = 100),
    BASIC_RANGE(Objects.STEEL_RANGE_13539, Items.STEEL_RANGE_8221, experience = 120),
    FANCY_RANGE(Objects.FANCY_RANGE_13542, Items.FANCY_RANGE_8222, experience = 160),

    WOODEN_LARDER(Objects.LARDER_13565, Items.WOODEN_LARDER_8233, experience = 228),
    OAK_LARDER(Objects.LARDER_13566, Items.OAK_LARDER_8234, experience = 480),
    TEAK_LARDER(Objects.LARDER_13567, Items.TEAK_LARDER_8235, experience = 750),

    WOODEN_SHELVES_1(Objects.SHELVES_13545, Items.WOODEN_SHELVES_1_8223, experience = 87),
    WOODEN_SHELVES_2(Objects.SHELVES_13546, Items.WOODEN_SHELVES_2_8224, experience = 147),
    WOODEN_SHELVES_3(Objects.SHELVES_13547, Items.WOODEN_SHELVES_3_8225, experience = 147),
    OAK_SHELVES_1(Objects.SHELVES_13548, Items.OAK_SHELVES_1_8226, experience = 240),
    OAK_SHELVES_2(Objects.SHELVES_13549, Items.OAK_SHELVES_2_8227, experience = 240),
    TEAK_SHELVES_1(Objects.SHELVES_13550, Items.TEAK_SHELVES_1_8228, experience = 330),
    TEAK_SHELVES_2(Objects.SHELVES_13551, Items.TEAK_SHELVES_2_8229, experience = 930),

    PUMP_AND_DRAIN(Objects.PUMP_AND_DRAIN_13559, Items.PUMP_AND_DRAIN_8230, experience = 100),
    PUMP_AND_TUB(Objects.PUMP_AND_TUB_13561, Items.PUMP_AND_TUB_8231, experience = 200),
    SINK(Objects.SINK_13563, Items.SINK_8232, experience = 300),

    CAT_BLANKET(Objects.CAT_BLANKET_13574, Items.CAT_BLANKET_8236, experience = 15),
    CAT_BASKET(Objects.CAT_BASKET_13575, Items.CAT_BASKET_8237, experience = 58, materialOverride = arrayOf(Item(Items.PLANK_960, 2))),
    CAST_BASKET_CUSHIONED(Objects.CUSHIONED_BASKET_13576, Items.CUSHIONED_BASKET_8238, experience = 58, materialOverride = arrayOf(Item(Items.PLANK_960, 2), Item(Items.WOOL_1737, 2))),

    DINING_TABLE_WOOD(Objects.WOODEN_TABLE_13293, Items.WOOD_DINING_TABLE_8115, experience = 115, flatpackItemID = Items.WOOD_DINING_TABLE_8548),
    DINING_TABLE_OAK(Objects.OAK_TABLE_13294, Items.OAK_DINING_TABLE_8116, experience = 240, flatpackItemID = Items.OAK_DINING_TABLE_8550),
    DINING_TABLE_CARVED_OAK(Objects.OAK_TABLE_13295, Items.CARVED_OAK_TABLE_8117, experience = 360, flatpackItemID = Items.CARVED_OAK_TABLE_8552),
    DINING_TABLE_TEAK(Objects.TEAK_TABLE_13296, Items.CARVED_OAK_TABLE_8117, levelOverride = 38, experience = 360, flatpackItemID = Items.TEAK_TABLE_8554, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 4))),
    DINING_TABLE_CARVED_TEAK(Objects.TEAK_TABLE_13297, Items.CARVED_TEAK_TABLE_8119, experience = 600, flatpackItemID = Items.CARVED_TEAK_TABLE_8556),
    DINING_TABLE_MAHOGANY(Objects.MAHOGANY_TABLE_13298, Items.MAHOGANY_TABLE_8120, experience = 840, flatpackItemID = Items.MAHOGANY_TABLE_8558),
    DINING_TABLE_OPULENT(Objects.OPULENT_TABLE_13299, Items.OPULENT_TABLE_8121, experience = 3100, flatpackItemID = Items.OPULENT_TABLE_8560),

    BENCH_WOODEN(Objects.WOODEN_BENCH_13300, Items.WOODEN_BENCH_8108, experience = 115, flatpackItemID = Items.WOODEN_BENCH_8562),
    BENCH_OAK(Objects.OAK_BENCH_13301, Items.OAK_BENCH_8109, experience = 240, flatpackItemID = Items.OAK_BENCH_8564),
    BENCH_CARVED_OAK(Objects.CARVED_OAK_BENCH_13302, Items.CARVED_OAK_BENCH_8110, experience = 240, flatpackItemID = Items.CARVED_OAK_BENCH_8566),
    BENCH_TEAK(Objects.TEAK_BENCH_13303, Items.TEAK_DINING_BENCH_8111, experience = 360, flatpackItemID = Items.TEAK_DINING_BENCH_8568),
    BENCH_CARVED_TEAK(Objects.CARVED_TEAK_BENCH_13304, Items.CARVED_TEAK_BENCH_8112, experience = 360, flatpackItemID = Items.CARVED_TEAK_BENCH_8570),
    BENCH_MAHOGANY(Objects.MAHOGANY_BENCH_13305, Items.MAHOGANY_BENCH_8113, experience = 560, flatpackItemID = Items.MAHOGANY_BENCH_8572, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 6))),
    BENCH_GILDED(Objects.GILDED_BENCH_13306, Items.GILDED_BENCH_8114, experience = 1760, flatpackItemID = Items.GILDED_BENCH_8574),

    ROPE_PULL(Objects.ROPE_BELL_PULL_13307, Items.ROPE_BELL_PULL_8099, levelOverride = 5, experience = 15, materialOverride = arrayOf(Item(Items.ROPE_954), Item(Items.OAK_PLANK_8778))),
    BELL_PULL(Objects.BELL_PULL_13308, Items.BELL_PULL_8100, levelOverride = 19, experience = 58),
    FANCY_BELL_PULL(Objects.POSH_BELL_PULL_13309, Items.POSH_BELL_PULL_8101, levelOverride = 33, experience = 58),

    WORKBENCH_WOODEN(Objects.WORKBENCH_13704, Items.WOODEN_WORKBENCH_8375, experience = 143),
    WORKBENCH_OAK(Objects.WORKBENCH_13705, Items.OAK_WORKBENCH_8376, experience = 300),
    WORKBENCH_STEEL_FRAME(Objects.WORKBENCH_13706, Items.STEEL_FRAMED_BENCH_8377, experience = 440),
    WORKBENCH_WITH_VICE(Objects.WORKBENCH_13707, Items.BENCH_WITH_VICE_8378, experience = 750, materialOverride = arrayOf(Item(Items.STEEL_FRAMED_BENCH_8377), Item(Items.OAK_PLANK_8778, 2), Item(Items.STEEL_BAR_2353))),
    WORKBENCH_WITH_LATHE(Objects.WORKBENCH_13708, Items.BENCH_WITH_LATHE_8379, experience = 1000, materialOverride = arrayOf(Item(Items.OAK_WORKBENCH_8376), Item(Items.OAK_PLANK_8778, 2), Item(Items.STEEL_BAR_2353))),

    REPAIR_BENCH(Objects.REPAIR_BENCH_13713, Items.REPAIR_BENCH_8389, experience = 120),
    WHETSTONE(Objects.WHETSTONE_13714, Items.WHETSTONE_8390, experience = 260),
    ARMOUR_STAND(Objects.ARMOUR_REPAIR_STAND_13715, Items.ARMOUR_STAND_8391, experience = 500),

    PLUMING_STAND(Objects.HELMET_PLUMING_STAND_13716, Items.PLUMING_STAND_8392, experience = 120),
    SHIELD_EASEL(Objects.PAINTING_STAND_13717, Items.SHIELD_EASEL_8393, experience = 240),
    BANNER_EASEL(Objects.BANNER_MAKING_STAND_13718, Items.BANNER_EASEL_8394, experience = 510),

    CRAFTING_TABLE_1(Objects.CLOCKMAKERS_BENCH_13709, Items.CRAFTING_TABLE_1_8380, experience = 240),
    CRAFTING_TABLE_2(Objects.CLOCKMAKERS_BENCH_13710, Items.CRAFTING_TABLE_2_8381, experience = 1),
    CRAFTING_TABLE_3(Objects.CLOCKMAKERS_BENCH_13711, Items.CRAFTING_TABLE_3_8382, experience = 2),
    CRAFTING_TABLE_4(Objects.CLOCKMAKERS_BENCH_13712, Items.CRAFTING_TABLE_4_8383, experience = 120),

    TOOL_STORE_1(Objects.TOOLS_13699, Items.TOOL_STORE_1_8384, experience = 120),
    TOOL_STORE_2(Objects.TOOLS_13700, Items.TOOL_STORE_2_8385, experience = 120),
    TOOL_STORE_3(Objects.TOOLS_13701, Items.TOOL_STORE_3_8386, experience = 120),
    TOOL_STORE_4(Objects.TOOLS_13702, Items.TOOL_STORE_4_8387, experience = 120),
    TOOL_STORE_5(Objects.TOOLS_13703, Items.TOOL_STORE_5_8388, experience = 120),


    OAK_DECORATION(Objects.WALL_DECORATION_13606, Items.OAK_DECORATION_8102, experience = 120),
    TEAK_DECORATION(Objects.WALL_DECORATION_13606, Items.TEAK_DECORATION_8103, experience = 180),
    GILDED_DECORATION(Objects.WALL_DECORATION_13607, Items.GILDED_DECORATION_8104, experience = 1020),

    OAK_STAIRCASE(Objects.STAIRCASE_13497, Items.OAK_STAIRCASE_8249, experience = 680),
    TEAK_STAIRCASE(Objects.STAIRCASE_13499, Items.TEAK_STAIRCASE_8252, experience = 980),
    SPIRAL_STAIRCASE(Objects.STAIRCASE_13503, Items.SPIRAL_STAIRCASE_8258, experience = 1040),
    MARBLE_STAIRCASE(Objects.STAIRCASE_13501, Items.MARBLE_STAIRCASE_8257, experience = 3200),
    MARBLE_SPIRAL(Objects.STAIRCASE_13505, Items.MARBLE_SPIRAL_8259, experience = 4400),

    OAK_STAIRS_DOWN(Objects.STAIRCASE_13498, Items.OAK_STAIRCASE_8249, experience = 680),
    TEAK_STAIRS_DOWN(Objects.STAIRCASE_13500, Items.TEAK_STAIRCASE_8252, experience = 980),
    SPIRAL_STAIRS_DOWN(Objects.STAIRCASE_13504, Items.SPIRAL_STAIRCASE_8258, experience = 1040),
    MARBLE_STAIRS_DOWN(Objects.STAIRCASE_13502, Items.MARBLE_STAIRCASE_8257, experience = 3200),
    MARBLE_SPIRAL_DOWN(Objects.STAIRCASE_13506, Items.MARBLE_SPIRAL_8259, experience = 4400),

    TEAK_PORTAL(Objects.PORTAL_FRAME_13636, Items.TEAK_PORTAL_8328, experience = 270),
    MAHOGANY_PORTAL(Objects.PORTAL_FRAME_13637, Items.MAHOGANY_PORTAL_8329, experience = 420),
    MARBLE_PORTAL(Objects.PORTAL_FRAME_13638, Items.MARBLE_PORTAL_8330, experience = 1500),
    TELEPORT_FOCUS(Objects.TELEPORTATION_FOCUS_13640, Items.TELEPORT_FOCUS_8331, experience = 40),
    GREATER_TELEPORT_FOCUS(Objects.GREATER_TELEPORT_FOCUS_13641, Items.GREATER_FOCUS_8332, experience = 500),
    SCRYING_POOL(Objects.SCRYING_POOL_13639, Items.SCRYING_POOL_8333, experience = 2000),
    TEAK_VARROCK_PORTAL(Objects.VARROCK_PORTAL_13615, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_VARROCK_PORTAL(Objects.VARROCK_PORTAL_13622, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_VARROCK_PORTAL(Objects.VARROCK_PORTAL_13629, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_LUMBRIDGE_PORTAL(Objects.LUMBRIDGE_PORTAL_13616, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_LUMBRIDGE_PORTAL(Objects.LUMBRIDGE_PORTAL_13623, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_LUMBRIDGE_PORTAL(Objects.LUMBRIDGE_PORTAL_13630, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_FALADOR_PORTAL(Objects.FALADOR_PORTAL_13617, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_FALADOR_PORTAL(Objects.FALADOR_PORTAL_13624, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_FALADOR_PORTAL(Objects.FALADOR_PORTAL_13631, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_CAMELOT_PORTAL(Objects.CAMELOT_PORTAL_13618, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_CAMELOT_PORTAL(Objects.CAMELOT_PORTAL_13625, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_CAMELOT_PORTAL(Objects.CAMELOT_PORTAL_13632, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_ARDOUGNE_PORTAL(Objects.ARDOUGNE_PORTAL_13619, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_ARDOUGNE_PORTAL(Objects.ARDOUGNE_PORTAL_13626, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_ARDOUGNE_PORTAL(Objects.ARDOUGNE_PORTAL_13633, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_YANILLE_PORTAL(Objects.YANILLE_PORTAL_13620, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_YANILLE_PORTAL(Objects.YANILLE_PORTAL_13627, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_YANILLE_PORTAL(Objects.YANILLE_PORTAL_13634, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    TEAK_KHARYRLL_PORTAL(Objects.KHARYRLL_PORTAL_13621, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MAHOGANY_KHARYRLL_PORTAL(Objects.KHARYRLL_PORTAL_13628, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),
    MARBLE_KHARYRLL_PORTAL(Objects.KHARYRLL_PORTAL_13635, isInvisibleNode = true, levelOverride = -1, materialOverride = emptyArray()),

    MITHRIL_ARMOUR(Objects.MITHRIL_ARMOUR_13491, Items.MITHRIL_ARMOUR_8270, experience = 135, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.MITHRIL_FULL_HELM_1159, 1), Item(Items.MITHRIL_PLATEBODY_1121, 1), Item(Items.MITHRIL_PLATESKIRT_1085, 1)), refundItems = arrayOf(Item(Items.MITHRIL_FULL_HELM_1159, 1), Item(Items.MITHRIL_PLATEBODY_1121, 1), Item(Items.MITHRIL_PLATESKIRT_1085, 1))),
    ADAMANT_ARMOUR(Objects.ADAMANT_ARMOUR_13492, Items.ADAMANTITE_ARMOUR_8271, experience = 150, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.ADAMANT_FULL_HELM_1161, 1), Item(Items.ADAMANT_PLATEBODY_1123, 1), Item(Items.ADAMANT_PLATESKIRT_1091, 1)), refundItems = arrayOf(Item(Items.ADAMANT_FULL_HELM_1161, 1), Item(Items.ADAMANT_PLATEBODY_1123, 1), Item(Items.ADAMANT_PLATESKIRT_1091, 1))),
    RUNE_ARMOUR(Objects.RUNE_ARMOUR_13493, Items.RUNITE_ARMOUR_8272, experience = 165, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.RUNE_FULL_HELM_1163, 1), Item(Items.RUNE_PLATEBODY_1127, 1), Item(Items.RUNE_PLATESKIRT_1093, 1)), refundItems = arrayOf(Item(Items.RUNE_FULL_HELM_1163, 1), Item(Items.RUNE_PLATEBODY_1127, 1), Item(Items.RUNE_PLATESKIRT_1093, 1))),
    CRAWLING_HAND(Objects.CRAWLING_HAND_13481, Items.CRAWLING_HAND_8260, experience = 211),
    COCKATRICE_HEAD(Objects.COCKATRICE_HEAD_13482, Items.COCKATRICE_HEAD_8261, experience = 224),
    BASILISK_HEAD(Objects.BASILISK_HEAD_13483, Items.BASILISK_HEAD_8262, experience = 243),
    KURASK_HEAD(Objects.KURASK_HEAD_13484, Items.KURASK_HEAD_8263, experience = 357),
    ABYSSAL_DEMON_HEAD(Objects.ABYSSAL_DEMON_HEAD_13485, Items.ABYSSAL_HEAD_8264, experience = 389),
    KBD_HEAD(Objects.KBD_HEADS_13486, Items.KBD_HEADS_8265, experience = 1103, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.KBD_HEADS_7987))),
    KQ_HEAD(Objects.KQ_HEAD_13487, Items.KQ_HEAD_8266, experience = 1103, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.KQ_HEAD_7988))),
    MOUNTED_BASS(Objects.MOUNTED_SEA_BASS_13488, Items.MOUNTED_BASS_8267, experience = 151),
    MOUNTED_SWORDFISH(Objects.MOUNTED_SWORDFISH_13489, Items.MOUNTED_SWORDFISH_8268, experience = 230),
    MOUNTED_SHARK(Objects.MOUNTED_SHARK_13490, Items.MOUNTED_SHARK_8269, experience = 350),
    RUNE_CASE1(Objects.RUNE_DISPLAY_CASE_13507, Items.RUNE_DISPLAY_CASE_8095, experience = 190, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.MOLTEN_GLASS_1775, 2), Item(Items.FIRE_RUNE_554, 1), Item(Items.AIR_RUNE_556, 1), Item(Items.EARTH_RUNE_557, 1), Item(Items.WATER_RUNE_555, 1))),
    RUNE_CASE2(Objects.RUNE_DISPLAY_CASE_13508, Items.RUNE_DISPLAY_CASE_8095, experience = 212, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.MOLTEN_GLASS_1775, 2), Item(Items.BODY_RUNE_559, 1), Item(Items.COSMIC_RUNE_564, 1), Item(Items.CHAOS_RUNE_562, 1), Item(Items.NATURE_RUNE_561, 1))),

    CLAY_STONE(Objects.ATTACK_STONE_13392, Items.CLAY_ATTACK_STONE_8153, experience = 100),
    LIMESTONE_STONE(Objects.ATTACK_STONE_13393, Items.ATTACK_STONE_8154, experience = 200),
    MARBLE_STONE(Objects.ATTACK_STONE_13394, Items.MARBLE_ATT_STONE_8155, experience = 2000),
    HOOP_AND_STICK(Objects.STICK_13398, Items.HOOP_AND_STICK_8162, experience = 120),
    DARTBOARD(Objects.DARTBOARD_13400, Items.DARTBOARD_8163, experience = 290),
    ARCHERY_TARGET(Objects.ARCHERY_TARGET_13402, Items.ARCHERY_TARGET_8164, experience = 600),
    BALANCE_1(Objects.ELEMENTAL_BALANCE_13395, Items.MAGICAL_BALANCE_1_8156, experience = 176, materialOverride = arrayOf(Item(Items.FIRE_RUNE_554, 500), Item(Items.AIR_RUNE_556, 500), Item(Items.EARTH_RUNE_557, 500), Item(Items.WATER_RUNE_555, 500))),
    BALANCE_2(Objects.ELEMENTAL_BALANCE_13396, Items.MAGICAL_BALANCE_2_8157, experience = 252, materialOverride = arrayOf(Item(Items.FIRE_RUNE_554, 1000), Item(Items.AIR_RUNE_556, 1000), Item(Items.EARTH_RUNE_557, 1000), Item(Items.WATER_RUNE_555, 1000))),
    BALANCE_3(Objects.ELEMENTAL_BALANCE_13397, Items.MAGICAL_BALANCE_3_8158, experience = 356, materialOverride = arrayOf(Item(Items.FIRE_RUNE_554, 2000), Item(Items.AIR_RUNE_556, 2000), Item(Items.EARTH_RUNE_557, 2000), Item(Items.WATER_RUNE_555, 2000))),
    OAK_CHEST(Objects.OAK_PRIZE_CHEST_13385, Items.OAK_PRIZE_CHEST_8165, experience = 240),
    TEAK_CHEST(Objects.TEAK_PRIZE_CHEST_13387, Items.OAK_PRIZE_CHEST_8165, levelOverride = 44, experience = 660, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 4), Item(Items.GOLD_LEAF_8784))),
    MAHOGANY_CHEST(Objects.MAHOGANY_PRIZE_CHEST_13389, Items.MAHOGANY_CHEST_8167, experience = 860),
    JESTER(Objects.JACKY_JESTER_13390, Items.JESTER_8159, experience = 360),
    TREASURE_HUNT(Objects.TREASURE_HUNT_FAIRY_HOUSE_13379, Items.TREASURE_HUNT_8160, experience = 800),
    HANGMAN(Objects.HANGMAN_GAME_13404, Items.HANGMAN_GAME_8161, experience = 1200),

    BOXING_RING(Objects.BOXING_RING_13129, Items.BOXING_RING_8023, experience = 570),
    FENCING_RING(Objects.FENCING_RING_13133, Items.FENCING_RING_8024, experience = 570),
    COMBAT_RING(Objects.COMBAT_RING_13137, Items.COMBAT_RING_8025, experience = 630),
    BALANCE_BEAM_LEFT(Objects.BALANCE_BEAM_13143, Items.BALANCE_BEAM_8027, experience = 1000),
    BALANCE_BEAM_CENTER(Objects.BALANCE_BEAM_13142, Items.BALANCE_BEAM_8027, experience = 1000),
    BALANCE_BEAM_RIGHT(Objects.BALANCE_BEAM_13144, Items.BALANCE_BEAM_8027, experience = 1000),
    RANGING_PEDESTALS(Objects.RANGING_SPOT_13147, Items.RANGING_PEDESTALS_8026, experience = 720),
    MAGIC_BARRIER(Objects.MAGIC_BARRIER_13145, Items.RANGING_PEDESTALS_8026, experience = 720),
    NOTHING(Objects.NOTHING_13721, Items.BALANCE_BEAM_8027, experience = 1000),
    NOTHING2(Objects.NOTHING_13721, Items.RANGING_PEDESTALS_8026, experience = 720),
    INVISIBLE_WALL(Objects.COMBAT_RING_SPACE_15283, Items.BOXING_RING_8023, experience = 570),
    INVISIBLE_WALL2(Objects.COMBAT_RING_SPACE_15284, Items.BOXING_RING_8023, experience = 570),
    INVISIBLE_WALL3(Objects.COMBAT_RING_SPACE_15285, Items.BOXING_RING_8023, experience = 570),
    GLOVE_RACK(Objects.GLOVE_RACK_13381, Items.GLOVE_RACK_8028, experience = 120),
    WEAPONS_RACK(Objects.WEAPONS_RACK_13382, Items.WEAPONS_RACK_8029, experience = 180),
    EXTRA_WEAPONS_RACK(Objects.WEAPONS_RACK_13383, Items.EXTRA_WEAPONS_RACK_8030, experience = 440),
    BOXING_MAT_CORNER(Objects.BOXING_MAT_13126, Items.BOXING_RING_8023, experience = 570),
    FENCING_MAT_CORNER(Objects.FENCING_RING_13135, Items.FENCING_RING_8024, experience = 570),
    COMBAT_MAT_CORNER(Objects.COMBAT_RING_13138, Items.COMBAT_RING_8025, experience = 630),
    BOXING_MAT_SIDE(Objects.BOXING_MAT_13128, Items.BOXING_RING_8023, experience = 570),
    FENCING_MAT_SIDE(Objects.FENCING_RING_13134, Items.FENCING_RING_8024, experience = 570),
    COMBAT_MAT_SIDE(Objects.COMBAT_RING_13139, Items.COMBAT_RING_8025, experience = 630),
    BOXING_MAT(Objects.BOXING_MAT_13127, Items.BOXING_RING_8023, experience = 570),
    FENCING_MAT(Objects.FENCING_RING_13136, Items.FENCING_RING_8024, experience = 570),
    COMBAT_MAT(Objects.COMBAT_RING_13140, Items.COMBAT_RING_8025, experience = 630),

    GAZEBO(Objects.GAZEBO_13477, Items.GAZEBO_8192, experience = 1200),
    SMALL_FOUNTAIN(Objects.SMALL_FOUNTAIN_13478, Items.SMALL_FOUNTAIN_8193, experience = 500),
    LARGE_FOUNTAIN(Objects.LARGE_FOUNTAIN_13479, Items.LARGE_FOUNTAIN_8194, experience = 1000),
    POSH_FOUNTAIN(Objects.ORNAMENTAL_FOUNTAIN_13480, Items.POSH_FOUNTAIN_8195, experience = 1500),
    SUNFLOWER(Objects.SUNFLOWERS_13446, Items.SUNFLOWER_8213, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    MARIGOLDS(Objects.MARIGOLDS_13447, Items.MARIGOLDS_8214, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    ROSES(Objects.ROSES_13448, Items.ROSES_8215, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    SUNFLOWER_BIG(Objects.SUNFLOWER_13443, Items.SUNFLOWER_8213, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    MARIGOLDS_BIG(Objects.MARIGOLDS_13444, Items.MARIGOLDS_8214, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    ROSES_BIG(Objects.ROSES_13445, Items.ROSES_8215, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    ROSEMARY(Objects.ROSEMARY_13440, Items.ROSEMARY_8210, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    DAFFODILS(Objects.DAFFODILS_13441, Items.DAFFODILS_8211, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BLUEBELLS(Objects.BLUEBELLS_13442, Items.BLUEBELLS_8212, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    ROSEMARY_BIG(Objects.ROSEMARY_13437, Items.ROSEMARY_8210, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    DAFFODILS_BIG(Objects.DAFFODILS_13438, Items.DAFFODILS_8211, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BLUEBELLS_BIG(Objects.BLUEBELLS_13439, Items.BLUEBELLS_8212, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    THORNY_HEDGE1(Objects.HEDGE_13456, Items.THORNY_HEDGE_8203, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    THORNY_HEDGE2(Objects.HEDGE_13457, Items.THORNY_HEDGE_8203, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    THORNY_HEDGE3(Objects.HEDGE_13458, Items.THORNY_HEDGE_8203, experience = 70, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    NICE_HEDGE1(Objects.HEDGE_13459, Items.NICE_HEDGE_8204, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    NICE_HEDGE2(Objects.HEDGE_13461, Items.NICE_HEDGE_8204, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    NICE_HEDGE3(Objects.HEDGE_13460, Items.NICE_HEDGE_8204, experience = 100, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    SMALL_BOX_HEDGE1(Objects.HEDGE_13462, Items.SMALL_BOX_HEDGE_8205, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    SMALL_BOX_HEDGE2(Objects.HEDGE_13464, Items.SMALL_BOX_HEDGE_8205, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    SMALL_BOX_HEDGE3(Objects.HEDGE_13463, Items.SMALL_BOX_HEDGE_8205, experience = 122, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TOPIARY_HEDGE1(Objects.HEDGE_13465, Items.TOPIARY_HEDGE_8206, experience = 141, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TOPIARY_HEDGE2(Objects.HEDGE_13467, Items.TOPIARY_HEDGE_8206, experience = 141, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TOPIARY_HEDGE3(Objects.HEDGE_13466, Items.TOPIARY_HEDGE_8206, experience = 141, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    FANCY_HEDGE1(Objects.HEDGE_13468, Items.FANCY_HEDGE_8207, experience = 158, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    FANCY_HEDGE2(Objects.HEDGE_13470, Items.FANCY_HEDGE_8207, experience = 158, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    FANCY_HEDGE3(Objects.HEDGE_13469, Items.FANCY_HEDGE_8207, experience = 158, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_FANCY_HEDGE1(Objects.HEDGE_13471, Items.TALL_FANCY_HEDGE_8208, experience = 223, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_FANCY_HEDGE2(Objects.HEDGE_13473, Items.TALL_FANCY_HEDGE_8208, experience = 223, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_FANCY_HEDGE3(Objects.HEDGE_13472, Items.TALL_FANCY_HEDGE_8208, experience = 223, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_BOX_HEDGE1(Objects.HEDGE_13474, Items.TALL_BOX_HEDGE_8209, experience = 316, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_BOX_HEDGE2(Objects.HEDGE_13476, Items.TALL_BOX_HEDGE_8209, experience = 316, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    TALL_BOX_HEDGE3(Objects.HEDGE_13475, Items.TALL_BOX_HEDGE_8209, experience = 316, tools = intArrayOf(BuildingUtils.WATERING_CAN)),
    BOUNDARY_STONES(Objects.BOUNDARY_STONES_13449, Items.BOUNDARY_STONES_8196, experience = 100),
    WOODEN_FENCE(Objects.WOODEN_FENCE_13450, Items.WOODEN_FENCE_8197, experience = 280),
    STONE_WALL(Objects.STONE_WALL_13451, Items.STONE_WALL_8198, experience = 200),
    IRON_RAILINGS(Objects.IRON_RAILINGS_13452, Items.IRON_RAILINGS_8199, experience = 220),
    PICKET_FENCE(Objects.PICKET_FENCE_13453, Items.PICKET_FENCE_8200, experience = 640),
    GARDEN_FENCE(Objects.GARDEN_FENCE_13454, Items.GARDEN_FENCE_8201, experience = 940),
    MARBLE_WALL(Objects.MARBLE_WALL_13455, Items.MARBLE_WALL_8202, experience = 4000, materialOverride = arrayOf(Item(Items.MARBLE_BLOCK_8786, 10))),

    WOODEN_BED(Objects.BED_13148, Items.WOODEN_BED_8031, experience = 117, flatpackItemID = Items.WOODEN_BED_8576),
    OAK_BED(Objects.BED_13149, Items.OAK_BED_8032, experience = 210, flatpackItemID = Items.OAK_BED_8578),
    LARGE_OAK_BED(Objects.BED_13150, Items.LARGE_OAK_BED_8033, experience = 330, flatpackItemID = Items.LARGE_OAK_BED_8580),
    TEAK_BED(Objects.BED_13151, Items.TEAK_BED_8034, experience = 300, flatpackItemID = Items.TEAK_BED_8582),
    LARGE_TEAK_BED(Objects.BED_13152, Items.LARGE_TEAK_BED_8035, experience = 480, flatpackItemID = Items.LARGE_TEAK_BED_8584),
    FOUR_POSTER(Objects.BED_13153, Items.OBJ_4_POSTER_8036, experience = 450, flatpackItemID = Items.OBJ_4_POSTER_8586),
    GILDED_FOUR_POSTER(Objects.BED_13154, Items.GILDED_4_POSTER_8037, experience = 1330, flatpackItemID = Items.GILDED_4_POSTER_8588),
    OAK_CLOCK(Objects.CLOCK_13169, Items.OAK_CLOCK_8052, experience = 142, flatpackItemID = Items.OAK_CLOCK_8590),
    TEAK_CLOCK(Objects.CLOCK_13170, Items.TEAK_CLOCK_8053, experience = 202, flatpackItemID = Items.TEAK_CLOCK_8592),
    GILDED_CLOCK(Objects.CLOCK_13171, Items.GILDED_CLOCK_8054, experience = 602, flatpackItemID = Items.GILDED_CLOCK_8594),
    SHAVING_STAND(Objects.SHAVING_STAND_13162, Items.SHAVING_STAND_8045, experience = 30, flatpackItemID = Items.SHAVING_STAND_8596),
    OAK_SHAVING_STAND(Objects.SHAVING_STAND_13163, Items.OAK_SHAVING_STAND_8046, experience = 61, flatpackItemID = Items.OAK_SHAVING_STAND_8598),
    OAK_DRESSER(Objects.DRESSER_13164, Items.OAK_DRESSER_8047, experience = 121, flatpackItemID = Items.OAK_DRESSER_8600),
    TEAK_DRESSER(Objects.DRESSER_13165, Items.TEAK_DRESSER_8048, experience = 181, flatpackItemID = Items.TEAK_DRESSER_8602),
    FANCY_TEAK_DRESSER(Objects.DRESSER_13166, Items.FANCY_TEAK_DRESSER_8049, experience = 182, flatpackItemID = Items.FANCY_TEAK_DRESSER_8604),
    MAHOGANY_DRESSER(Objects.DRESSER_13167, Items.MAHOGANY_DRESSER_8050, experience = 281, flatpackItemID = Items.MAHOGANY_DRESSER_8606),
    GILDED_DRESSER(Objects.DRESSER_13168, Items.GILDED_DRESSER_8051, experience = 582, flatpackItemID = Items.GILDED_DRESSER_8608),
    SHOE_BOX(Objects.SHOE_BOX_13155, Items.SHOE_BOX_8038, experience = 58, flatpackItemID = Items.SHOE_BOX_8610),
    OAK_DRAWERS(Objects.OAK_DRAWERS_13156, Items.OAK_DRAWERS_8039, experience = 120, flatpackItemID = Items.OAK_DRAWERS_8612),
    OAK_WARDROBE(Objects.OAK_WARDROBE_13157, Items.OAK_WARDROBE_8040, experience = 180, flatpackItemID = Items.OAK_WARDROBE_8614),
    TEAK_DRAWERS(Objects.TEAK_DRAWERS_13158, Items.TEAK_DRAWERS_8041, experience = 180, flatpackItemID = Items.TEAK_DRAWERS_8616),
    TEAK_WARDROBE(Objects.TEAK_WARDROBE_13159, Items.TEAK_WARDROBE_8042, experience = 270, flatpackItemID = Items.TEAK_WARDROBE_8618),
    MAHOGANY_WARDROBE(Objects.MAHOGANY_WARDROBE_13160, Items.MAHOGANY_DROBE_8043, experience = 420, flatpackItemID = Items.MAHOGANY_DROBE_8620, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2))),
    GILDED_WARDROBE(Objects.GILDED_WARDROBE_13161, Items.GILDED_WARDROBE_8044, experience = 720, flatpackItemID = Items.GILDED_WARDROBE_8622, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.GOLD_LEAF_8784, 1))),
    ANTIDRAGON_SHIELD(Objects.ANTI_DRAGON_BREATH_SHIELD_13522, Items.ANTI_DRAGON_SHIELD_8282, experience = 280, refundItems = arrayOf(Item(Items.ANTI_DRAGON_SHIELD_1540))),
    AMULET_OF_GLORY(Objects.AMULET_OF_GLORY_13523, Items.AMULET_OF_GLORY_8283, experience = 290, refundItems = arrayOf(Item(Items.AMULET_OF_GLORY_1704))),
    CAPE_OF_LEGENDS(Objects.CAPE_OF_LEGENDS_13524, Items.CAPE_OF_LEGENDS_8284, experience = 300, refundItems = arrayOf(Item(Items.CAPE_OF_LEGENDS_1052))),
    KING_ARTHUR(Objects.PORTRAIT_13510, Items.KING_ARTHUR_8285, experience = 211, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.ARTHUR_PORTRAIT_7995))),
    ELENA(Objects.PORTRAIT_13511, Items.ELENA_8286, experience = 211, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.ELENA_PORTRAIT_7996))),
    GIANT_DWARF(Objects.PAINTING_13512, Items.GIANT_DWARF_8287, experience = 211, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.KELDAGRIM_PORTRAIT_7997))),
    MISCELLANIANS(Objects.PORTRAIT_13513, Items.MISCELLANIANS_8288, levelOverride = 35, experience = 311, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.MISC_PORTRAIT_7998))),
    LUMBRIDGE(Objects.LUMBRIDGE_PAINTING_13517, Items.LUMBRIDGE_8289, experience = 314),
    THE_DESERT(Objects.DESERT_PAINTING_13514, Items.THE_DESERT_8290, experience = 314),
    MORYTANIA(Objects.MORYTANIA_PAINTING_13518, Items.MORYTANIA_8291, experience = 314),
    KARAMJA(Objects.KARAMJA_PAINTING_13516, Items.KARAMJA_8292, experience = 464),
    ISAFDAR(Objects.ISAFDAR_PAINTING_13515, Items.ISAFDAR_8293, experience = 464),
    SILVERLIGHT(Objects.SILVERLIGHT_13519, Items.SILVERLIGHT_8279, experience = 187, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.SILVERLIGHT_2402)), refundItems = arrayOf(Item(Items.SILVERLIGHT_2402))),
    EXCALIBUR(Objects.EXCALIBUR_13521, Items.EXCALIBUR_8280, experience = 194, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.EXCALIBUR_35)), refundItems = arrayOf(Item(Items.EXCALIBUR_35))),
    DARKLIGHT(Objects.DARKLIGHT_13520, Items.DARKLIGHT_8281, experience = 202, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.DARKLIGHT_6746)), refundItems = arrayOf(Item(Items.DARKLIGHT_6746))),
    SMALL_MAP(Objects.MAP_13525, Items.SMALL_MAP_8294, experience = 211, materialOverride = arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.SMALL_MAP_8004))),
    MEDIUM_MAP(Objects.MAP_13526, Items.MEDIUM_MAP_8295, experience = 451),
    LARGE_MAP(Objects.MAP_13527, Items.LARGE_MAP_8296, experience = 591),

    SMALL_OBELISK(Objects.SMALL_OBELISK_44837, Items.MINI_OBELISK_15236, experience = 676),
    OAK_PET_FEEDER(Objects.OAK_PET_FEEDER_44834, Items.OAK_PET_FEEDER_15233, experience = 240),
    TEAK_PET_FEEDER(Objects.TEAK_PET_FEEDER_44835, Items.TEAK_PET_FEEDER_15234, experience = 380),
    MAHOGANY_PET_FEEDER(Objects.MAHOGANY_PET_FEEDER_44836, Items.MAHOGANY_PET_FEEDER_15235, experience = 880),

    OAK_PET_HOUSE(Objects.OAK_PET_HOUSE_44828, Items.OAK_PET_HOUSE_15227, experience = 240),
    TEAK_PET_HOUSE(Objects.TEAK_PET_HOUSE_44829, Items.TEAK_PET_HOUSE_15228, experience = 380),
    MAHOGANY_PET_HOUSE(Objects.MAHOGANY_PET_HOUSE_44830, Items.MAHOGANY_PET_HOUSE_15229, experience = 580),
    CONSECRATED_PET_HOUSE(Objects.CONSECRATED_PET_HOUSE_44831, Items.CONSECRATED_PET_HOUSE_15230, experience = 1580),
    DESECRATED_PET_HOUSE(Objects.DESECRATED_PET_HOUSE_44832, Items.DESECRATED_PET_HOUSE_15231, experience = 1580),
    NATURAL_PET_HOUSE(Objects.NATURAL_PET_HOUSE_44833, Items.NATURAL_PET_HOUSE_15232, experience = 1580),

    GARDEN_HABITAT(Objects.BUFFERS_44970, 15222, experience = 201, objectIds = intArrayOf(
        Objects.BUFFERS_44970, 44980,
        Objects.GARDEN_HABITAT_44500, Objects.GARDEN_HABITAT_44501, Objects.GARDEN_HABITAT_44502, Objects.GARDEN_HABITAT_44503, Objects.GARDEN_HABITAT_44504, Objects.GARDEN_HABITAT_44505, Objects.GARDEN_HABITAT_44506, Objects.GARDEN_HABITAT_44507,
        Objects.GARDEN_HABITAT_44508, Objects.GARDEN_HABITAT_44509, Objects.GARDEN_HABITAT_44510, Objects.GARDEN_HABITAT_44511, Objects.GARDEN_HABITAT_44512, Objects.GARDEN_HABITAT_44513, Objects.GARDEN_HABITAT_44514, Objects.GARDEN_HABITAT_44515,
        Objects.GARDEN_HABITAT_44516, Objects.GARDEN_HABITAT_44517, Objects.GARDEN_HABITAT_44518, Objects.GARDEN_HABITAT_44519, Objects.GARDEN_HABITAT_44520, Objects.GARDEN_HABITAT_44521, Objects.GARDEN_HABITAT_44522, Objects.GARDEN_HABITAT_44523,
        Objects.GARDEN_HABITAT_44524, Objects.GARDEN_HABITAT_44525, Objects.GARDEN_HABITAT_44526, Objects.GARDEN_HABITAT_44527, Objects.GARDEN_HABITAT_44528, Objects.GARDEN_HABITAT_44529, Objects.GARDEN_HABITAT_44530, Objects.GARDEN_HABITAT_44531,
        Objects.GARDEN_HABITAT_44532, Objects.GARDEN_HABITAT_44533, Objects.GARDEN_HABITAT_44534, Objects.GARDEN_HABITAT_44535, Objects.GARDEN_HABITAT_44536, Objects.GARDEN_HABITAT_44537, Objects.GARDEN_HABITAT_44538, Objects.GARDEN_HABITAT_44539,
        Objects.GARDEN_HABITAT_44540, Objects.GARDEN_HABITAT_44541, Objects.GARDEN_HABITAT_44542, Objects.GARDEN_HABITAT_44543, Objects.GARDEN_HABITAT_44544, Objects.GARDEN_HABITAT_44545, Objects.GARDEN_HABITAT_44546, Objects.GARDEN_HABITAT_44547,
        Objects.GARDEN_HABITAT_44548, Objects.GARDEN_HABITAT_44549, Objects.GARDEN_HABITAT_44550, Objects.GARDEN_HABITAT_44551, Objects.GARDEN_HABITAT_44552, Objects.GARDEN_HABITAT_44553, Objects.GARDEN_HABITAT_44554, Objects.GARDEN_HABITAT_44555,
        Objects.GARDEN_HABITAT_44556, Objects.GARDEN_HABITAT_44557, Objects.GARDEN_HABITAT_44558, Objects.GARDEN_HABITAT_44559, Objects.GARDEN_HABITAT_44560, Objects.GARDEN_HABITAT_44561, Objects.GARDEN_HABITAT_44562, Objects.GARDEN_HABITAT_44563
    )),

    JUNGLE_HABITAT(Objects.JUNGLE_HABITAT_44564, Items.JUNGLE_HABITAT_15223, experience = 278, objectIds = intArrayOf(
        Objects.JUNGLE_HABITAT_44564, Objects.JUNGLE_HABITAT_44565, Objects.JUNGLE_HABITAT_44566, Objects.JUNGLE_HABITAT_44567, Objects.JUNGLE_HABITAT_44568, Objects.JUNGLE_HABITAT_44569, Objects.JUNGLE_HABITAT_44570, Objects.JUNGLE_HABITAT_44571,
        Objects.JUNGLE_HABITAT_44572, Objects.JUNGLE_HABITAT_44573, Objects.JUNGLE_HABITAT_44574, Objects.JUNGLE_HABITAT_44575, Objects.JUNGLE_HABITAT_44576, Objects.JUNGLE_HABITAT_44577, Objects.JUNGLE_HABITAT_44578, Objects.JUNGLE_HABITAT_44579,
        Objects.JUNGLE_HABITAT_44580, Objects.JUNGLE_HABITAT_44581, Objects.JUNGLE_HABITAT_44582, Objects.JUNGLE_HABITAT_44583, Objects.JUNGLE_HABITAT_44584, Objects.JUNGLE_HABITAT_44585, Objects.JUNGLE_HABITAT_44586, Objects.JUNGLE_HABITAT_44587,
        Objects.JUNGLE_HABITAT_44588, Objects.JUNGLE_HABITAT_44589, Objects.JUNGLE_HABITAT_44590, Objects.JUNGLE_HABITAT_44591, Objects.JUNGLE_HABITAT_44592, Objects.JUNGLE_HABITAT_44593, Objects.JUNGLE_HABITAT_44594, Objects.JUNGLE_HABITAT_44595,
        Objects.JUNGLE_HABITAT_44596, Objects.JUNGLE_HABITAT_44597, Objects.JUNGLE_HABITAT_44598, Objects.JUNGLE_HABITAT_44599, Objects.JUNGLE_HABITAT_44600, Objects.JUNGLE_HABITAT_44601, Objects.JUNGLE_HABITAT_44602, Objects.JUNGLE_HABITAT_44603,
        Objects.JUNGLE_HABITAT_44604, Objects.JUNGLE_HABITAT_44605, Objects.JUNGLE_HABITAT_44606, Objects.JUNGLE_HABITAT_44607, Objects.JUNGLE_HABITAT_44608, Objects.JUNGLE_HABITAT_44609, Objects.JUNGLE_HABITAT_44610, Objects.JUNGLE_HABITAT_44611,
        Objects.JUNGLE_HABITAT_44612, Objects.JUNGLE_HABITAT_44613, Objects.JUNGLE_HABITAT_44614, Objects.JUNGLE_HABITAT_44615, Objects.JUNGLE_HABITAT_44616, Objects.JUNGLE_HABITAT_44617, Objects.JUNGLE_HABITAT_44618, Objects.JUNGLE_HABITAT_44619,
        Objects.JUNGLE_HABITAT_44620, Objects.JUNGLE_HABITAT_44621, Objects.JUNGLE_HABITAT_44622, Objects.JUNGLE_HABITAT_44623, Objects.JUNGLE_HABITAT_44624, Objects.JUNGLE_HABITAT_44625, Objects.JUNGLE_HABITAT_44626, Objects.JUNGLE_HABITAT_44627,
        Objects.JUNGLE_HABITAT_44628, Objects.JUNGLE_HABITAT_44629
    ), materialOverride = arrayOf(
        Item(Items.BAGGED_PLANT_3_8435, 3),
        Item(Items.BAGGED_WILLOW_TREE_8423, 1),
        Item(Items.BUCKET_OF_WATER_1929, 5)
    )),

    DESERT_HABITAT(Objects.DESERT_HABITAT_44630, Items.DESERT_HABITAT_15224, experience = 238, objectIds = intArrayOf(
        Objects.DESERT_HABITAT_44630, Objects.DESERT_HABITAT_44631, Objects.DESERT_HABITAT_44632, Objects.DESERT_HABITAT_44633, Objects.DESERT_HABITAT_44634, Objects.DESERT_HABITAT_44635, Objects.DESERT_HABITAT_44636, Objects.DESERT_HABITAT_44637,
        Objects.DESERT_HABITAT_44638, Objects.DESERT_HABITAT_44639, Objects.DESERT_HABITAT_44640, Objects.DESERT_HABITAT_44641, Objects.DESERT_HABITAT_44642, Objects.DESERT_HABITAT_44643, Objects.DESERT_HABITAT_44644, Objects.DESERT_HABITAT_44645,
        Objects.DESERT_HABITAT_44646, Objects.DESERT_HABITAT_44647, Objects.DESERT_HABITAT_44648, Objects.DESERT_HABITAT_44649, Objects.DESERT_HABITAT_44650, Objects.DESERT_HABITAT_44651, Objects.DESERT_HABITAT_44652, Objects.DESERT_HABITAT_44653,
        Objects.DESERT_HABITAT_44654, Objects.DESERT_HABITAT_44655, Objects.DESERT_HABITAT_44656, Objects.DESERT_HABITAT_44657, Objects.DESERT_HABITAT_44658, Objects.DESERT_HABITAT_44659, Objects.DESERT_HABITAT_44660, Objects.DESERT_HABITAT_44661,
        Objects.DESERT_HABITAT_44662, Objects.DESERT_HABITAT_44663, Objects.DESERT_HABITAT_44664, Objects.DESERT_HABITAT_44665, Objects.DESERT_HABITAT_44666, Objects.DESERT_HABITAT_44667, Objects.DESERT_HABITAT_44668, Objects.DESERT_HABITAT_44669,
        Objects.DESERT_HABITAT_44670, Objects.DESERT_HABITAT_44671, Objects.DESERT_HABITAT_44672, Objects.DESERT_HABITAT_44673, Objects.DESERT_HABITAT_44674, Objects.DESERT_HABITAT_44675, Objects.DESERT_HABITAT_44676, Objects.DESERT_HABITAT_44677,
        Objects.DESERT_HABITAT_44678, Objects.DESERT_HABITAT_44679, Objects.DESERT_HABITAT_44680, Objects.DESERT_HABITAT_44681, Objects.DESERT_HABITAT_44682, Objects.DESERT_HABITAT_44683, Objects.DESERT_HABITAT_44684, Objects.DESERT_HABITAT_44685,
        Objects.DESERT_HABITAT_44686, Objects.DESERT_HABITAT_44687, Objects.DESERT_HABITAT_44688, Objects.DESERT_HABITAT_44689, Objects.DESERT_HABITAT_44690, Objects.DESERT_HABITAT_44691, Objects.DESERT_HABITAT_44692, Objects.DESERT_HABITAT_44693,
        Objects.DESERT_HABITAT_44694, Objects.DESERT_HABITAT_44695
    )),

    POLAR_HABITAT(Objects.POLAR_HABITAT_44696, Items.POLAR_HABITAT_15225, experience = 373, objectIds = intArrayOf(
        Objects.POLAR_HABITAT_44696, Objects.POLAR_HABITAT_44697, Objects.POLAR_HABITAT_44698, Objects.POLAR_HABITAT_44699, Objects.POLAR_HABITAT_44700, Objects.POLAR_HABITAT_44701, Objects.POLAR_HABITAT_44702, Objects.POLAR_HABITAT_44703,
        Objects.POLAR_HABITAT_44704, Objects.POLAR_HABITAT_44705, Objects.POLAR_HABITAT_44706, Objects.POLAR_HABITAT_44707, Objects.POLAR_HABITAT_44708, Objects.POLAR_HABITAT_44709, Objects.POLAR_HABITAT_44710, Objects.POLAR_HABITAT_44711,
        Objects.POLAR_HABITAT_44712, Objects.POLAR_HABITAT_44713, Objects.POLAR_HABITAT_44714, Objects.POLAR_HABITAT_44715, Objects.POLAR_HABITAT_44716, Objects.POLAR_HABITAT_44717, Objects.POLAR_HABITAT_44718, Objects.POLAR_HABITAT_44719,
        Objects.POLAR_HABITAT_44720, Objects.POLAR_HABITAT_44721, Objects.POLAR_HABITAT_44722, Objects.POLAR_HABITAT_44723, Objects.POLAR_HABITAT_44724, Objects.POLAR_HABITAT_44725, Objects.POLAR_HABITAT_44726, Objects.POLAR_HABITAT_44727,
        Objects.POLAR_HABITAT_44728, Objects.POLAR_HABITAT_44729, Objects.POLAR_HABITAT_44730, Objects.POLAR_HABITAT_44731, Objects.POLAR_HABITAT_44732, Objects.POLAR_HABITAT_44733, Objects.POLAR_HABITAT_44734, Objects.POLAR_HABITAT_44735,
        Objects.POLAR_HABITAT_44736, Objects.POLAR_HABITAT_44737, Objects.POLAR_HABITAT_44738, Objects.POLAR_HABITAT_44739, Objects.POLAR_HABITAT_44740, Objects.POLAR_HABITAT_44741, Objects.POLAR_HABITAT_44742, Objects.POLAR_HABITAT_44743,
        Objects.POLAR_HABITAT_44744, Objects.POLAR_HABITAT_44745, Objects.POLAR_HABITAT_44746, Objects.POLAR_HABITAT_44747, Objects.POLAR_HABITAT_44748, Objects.POLAR_HABITAT_44749, Objects.POLAR_HABITAT_44750, Objects.POLAR_HABITAT_44751,
        Objects.POLAR_HABITAT_44752, Objects.POLAR_HABITAT_44753, Objects.POLAR_HABITAT_44754, Objects.POLAR_HABITAT_44755, Objects.POLAR_HABITAT_44756, Objects.POLAR_HABITAT_44757, Objects.POLAR_HABITAT_44758, Objects.POLAR_HABITAT_44759,
        Objects.POLAR_HABITAT_44760, Objects.POLAR_HABITAT_44761
    )),

    VOLCANIC_HABITAT(Objects.VOLCANIC_HABITAT_44762, Items.VOLCANIC_HABITAT_15226, experience = 77, objectIds = intArrayOf(
        Objects.VOLCANIC_HABITAT_44762, Objects.VOLCANIC_HABITAT_44763, Objects.VOLCANIC_HABITAT_44764, Objects.VOLCANIC_HABITAT_44765, Objects.VOLCANIC_HABITAT_44766, Objects.VOLCANIC_HABITAT_44767, Objects.VOLCANIC_HABITAT_44768, Objects.VOLCANIC_HABITAT_44769,
        Objects.VOLCANIC_HABITAT_44770, Objects.VOLCANIC_HABITAT_44771, Objects.VOLCANIC_HABITAT_44772, Objects.VOLCANIC_HABITAT_44773, Objects.VOLCANIC_HABITAT_44774, Objects.VOLCANIC_HABITAT_44775, Objects.VOLCANIC_HABITAT_44776, Objects.VOLCANIC_HABITAT_44777,
        Objects.VOLCANIC_HABITAT_44778, Objects.VOLCANIC_HABITAT_44779, Objects.VOLCANIC_HABITAT_44780, Objects.VOLCANIC_HABITAT_44781, Objects.VOLCANIC_HABITAT_44782, Objects.VOLCANIC_HABITAT_44783, Objects.VOLCANIC_HABITAT_44784, Objects.VOLCANIC_HABITAT_44785,
        Objects.VOLCANIC_HABITAT_44786, Objects.VOLCANIC_HABITAT_44787, Objects.VOLCANIC_HABITAT_44788, Objects.VOLCANIC_HABITAT_44789, Objects.VOLCANIC_HABITAT_44790, Objects.VOLCANIC_HABITAT_44791, Objects.VOLCANIC_HABITAT_44792, Objects.VOLCANIC_HABITAT_44793,
        Objects.VOLCANIC_HABITAT_44794, Objects.VOLCANIC_HABITAT_44795, Objects.VOLCANIC_HABITAT_44796, Objects.VOLCANIC_HABITAT_44797, Objects.VOLCANIC_HABITAT_44798, Objects.VOLCANIC_HABITAT_44799, Objects.VOLCANIC_HABITAT_44800, Objects.VOLCANIC_HABITAT_44801,
        Objects.VOLCANIC_HABITAT_44802, Objects.VOLCANIC_HABITAT_44803, Objects.VOLCANIC_HABITAT_44804, Objects.VOLCANIC_HABITAT_44805, Objects.VOLCANIC_HABITAT_44806, Objects.VOLCANIC_HABITAT_44807, Objects.VOLCANIC_HABITAT_44808, Objects.VOLCANIC_HABITAT_44809,
        Objects.VOLCANIC_HABITAT_44810, Objects.VOLCANIC_HABITAT_44811, Objects.VOLCANIC_HABITAT_44812, Objects.VOLCANIC_HABITAT_44813, Objects.VOLCANIC_HABITAT_44814, Objects.VOLCANIC_HABITAT_44815, Objects.VOLCANIC_HABITAT_44816, Objects.VOLCANIC_HABITAT_44817,
        Objects.VOLCANIC_HABITAT_44818, Objects.VOLCANIC_HABITAT_44819, Objects.VOLCANIC_HABITAT_44820, Objects.VOLCANIC_HABITAT_44821, Objects.VOLCANIC_HABITAT_44822, Objects.VOLCANIC_HABITAT_44823, Objects.VOLCANIC_HABITAT_44824, Objects.VOLCANIC_HABITAT_44825,
        Objects.VOLCANIC_HABITAT_44826, Objects.VOLCANIC_HABITAT_44827
    ), materialOverride = arrayOf(
        Item(Items.FIRE_RUNE_554, 1000),
        Item(Items.EARTH_RUNE_557, 1000),
        Item(Items.BAGGED_DEAD_TREE_8417, 1),
        Item(Items.STONE_SLAB_13245, 5)
    )),

    GLOBE(Objects.GLOBE_13649, 8341, experience = 180, flatpackItemID = Items.GLOBE_8630),
    ORNAMENTAL_GLOBE(Objects.ORNAMENTAL_GLOBE_13650, Items.ORNAMENTAL_GLOBE_8342, experience = 270, flatpackItemID = Items.ORNAMENTAL_GLOBE_8632),
    LUNAR_GLOBE(Objects.LUNAR_GLOBE_13651, Items.LUNAR_GLOBE_8343, experience = 570, flatpackItemID = Items.LUNAR_GLOBE_8634),
    CELESTIAL_GLOBE(Objects.CELESTIAL_GLOBE_13652, Items.CELESTIAL_GLOBE_8344, experience = 570, flatpackItemID = Items.CELESTIAL_GLOBE_8636),
    ARMILLARY_SPHERE(Objects.ARMILLARY_SPHERE_13653, Items.ARMILLARY_SPHERE_8345, experience = 960, flatpackItemID = Items.ARMILLARY_SPHERE_8638),
    SMALL_ORREY(Objects.SMALL_ORRERY_13654, Items.SMALL_ORRERY_8346, experience = 1320, flatpackItemID = Items.SMALL_ORRERY_8640),
    LARGE_ORREY(Objects.LARGE_ORRERY_13655, Items.LARGE_ORRERY_8347, experience = 1420, flatpackItemID = Items.LARGE_ORRERY_8642, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3), Item(Items.GOLD_LEAF_8784, 5))),
    OAK_LECTERN(Objects.LECTERN_13642, Items.OAK_LECTERN_8334, experience = 60, flatpackItemID = Items.OAK_LECTERN_8534),
    EAGLE_LECTERN(Objects.LECTERN_13643, Items.EAGLE_LECTERN_8335, experience = 120, flatpackItemID = Items.EAGLE_LECTERN_8536),
    DEMON_LECTERN(Objects.LECTERN_13644, Items.DEMON_LECTERN_8336, experience = 120, flatpackItemID = Items.DEMON_LECTERN_8538),
    TEAK_EAGLE_LECTERN(Objects.LECTERN_13645, Items.TEAK_EAGLE_LECTERN_8337, experience = 180, flatpackItemID = Items.TEAK_EAGLE_LECTERN_8540),
    TEAK_DEMON_LECTERN(Objects.LECTERN_13646, Items.TEAK_DEMON_LECTERN_8338, experience = 180, flatpackItemID = Items.TEAK_DEMON_LECTERN_8542),
    MAHOGANY_EAGLE_LECTERN(Objects.LECTERN_13647, Items.MAHOGANY_EAGLE_8339, experience = 580, flatpackItemID = Items.MAHOGANY_EAGLE_8544),
    MAHOGANY_DEMON_LECTERN(Objects.LECTERN_13648, Items.MAHOGANY_DEMON_8340, experience = 580, flatpackItemID = Items.MAHOGANY_DEMON_8546),
    CRYSTAL_BALL(Objects.CRYSTAL_BALL_13659, Items.CRYSTAL_BALL_8351, experience = 280, flatpackItemID = Items.CRYSTAL_BALL_8624),
    ELEMENTAL_SPHERE(Objects.ELEMENTAL_SPHERE_13660, Items.ELEMENTAL_SPHERE_8352, experience = 580, flatpackItemID = Items.ELEMENTAL_SPHERE_8626),
    CRYSTAL_OF_POWER(Objects.CRYSTAL_OF_POWER_13661, Items.CRYSTAL_OF_POWER_8353, experience = 890, flatpackItemID = Items.CRYSTAL_OF_POWER_8628),
    ALCHEMICAL_CHART(Objects.ALCHEMICAL_CHART_13662, Items.ALCHEMICAL_CHART_8354, experience = 30),
    ASTRONOMICAL_CHART(Objects.ASTRONOMICAL_CHART_13663, Items.ASTRONOMICAL_CHART_8355, experience = 45),
    INFERNAL_CHART(Objects.INFERNAL_CHART_13664, Items.INFERNAL_CHART_8356, experience = 60),
    TELESCOPE1(Objects.TELESCOPE_13656, Items.WOODEN_TELESCOPE_8348, experience = 121, flatpackItemID = Items.WOODEN_TELESCOPE_8644),
    TELESCOPE2(Objects.TELESCOPE_13657, Items.TEAK_TELESCOPE_8349, experience = 181, flatpackItemID = Items.TEAK_TELESCOPE_8646),
    TELESCOPE3(Objects.TELESCOPE_13658, Items.MAHOGANY_SCOPE_8350, experience = 580, flatpackItemID = Items.MAHOGANY_SCOPE_8648, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.MOLTEN_GLASS_1775, 1))),

    OAK_TREASURE_CHEST(Objects.TREASURE_CHEST_18804, Items.OAK_TREASURE_CHEST_9839, experience = 120, flatpackItemID = Items.OAK_TREASURE_CHEST_9862),
    TEAK_TREASURE_CHEST(Objects.TREASURE_CHEST_18806, Items.TEAK_TREAS_CHEST_9840, experience = 180, flatpackItemID = Items.TEAK_TREAS_CHEST_9863),
    MAHOGANY_TREASURE_CHEST(Objects.TREASURE_CHEST_18808, Items.MGANY_TREAS_CHEST_9841, experience = 280, flatpackItemID = Items.MGANY_TREAS_CHEST_9864),
    OAK_ARMOUR_CASE(Objects.ARMOUR_CASE_18778, Items.OAK_ARMOUR_CASE_9826, experience = 180, flatpackItemID = Items.OAK_ARMOUR_CASE_9859),
    TEAK_ARMOUR_CASE(Objects.ARMOUR_CASE_18780, Items.TEAK_ARMOUR_CASE_9827, experience = 270, flatpackItemID = Items.TEAK_ARMOUR_CASE_9860),
    MGANY_ARMOUR_CASE(Objects.ARMOUR_CASE_18782, Items.MGANY_ARMR_CASE_9828, experience = 420, flatpackItemID = Items.MGANY_ARMR_CASE_9861),
    OAK_MAGIC_WARDROBE(Objects.MAGIC_WARDROBE_18784, Items.OAK_MAGIC_WARDROBE_9829, experience = 240, flatpackItemID = Items.OAK_MAGIC_WARDROBE_9852),
    C_OAK_MAGIC_WARDROBE(Objects.MAGIC_WARDROBE_18786, Items.CARVED_OAK_MAGIC_WARDROBE_9830, experience = 360, flatpackItemID = Items.CARVED_OAK_MAGIC_WARDROBE_9853),
    TEAK_MAGIC_WARDROBE(Objects.MAGIC_WARDROBE_18788, Items.TEAK_MAGIC_WARDROBE_9831, experience = 360, flatpackItemID = Items.TEAK_MAGIC_WARDROBE_9854),
    C_TEAK_MAGIC_WARDROBE(Objects.MAGIC_WARDROBE_18790, Items.CARVED_TEAK_MAGIC_WARDROBE_9832, experience = 540, flatpackItemID = Items.CARVED_TEAK_MAGIC_WARDROBE_9855),
    MGANY_MAGIC_WARDROBE(Objects.MAGIC_WARDROBE_18792, Items.MAHOGANY_MAGIC_WARDROBE_9833, experience = 560, flatpackItemID = Items.MAHOGANY_MAGIC_WARDROBE_9856),
    GILDED_MAGIC_WARDROBE(Objects.MAGIC_WARDROBE_18794, Items.GILDED_MAGIC_WARDROBE_9834, experience = 860, flatpackItemID = Items.GILDED_MAGIC_WARDROBE_9857),
    MARBLE_MAGIC_WARDROBE(Objects.MAGIC_WARDROBE_18796, Items.MARBLE_MAGIC_WARDROBE_9835, experience = 500, flatpackItemID = Items.MARBLE_MAGIC_WARDROBE_9858),
    OAK_CAPE_RACK(Objects.OAK_CAPE_RACK_18766, Items.OAK_CAPE_RACK_9817, experience = 240, flatpackItemID = Items.OAK_CAPE_RACK_9843),
    TEAK_CAPE_RACK(Objects.TEAK_CAPE_RACK_18767, Items.TEAK_CAPE_RACK_9818, experience = 360, flatpackItemID = Items.TEAK_CAPE_RACK_9844),
    MGANY_CAPE_RACK(Objects.MAHOGANY_CAPE_RACK_18768, Items.MGANY_CAPE_RACK_9819, experience = 560, flatpackItemID = Items.MGANY_CAPE_RACK_9845),
    GILDED_CAPE_RACK(Objects.GILDED_CAPE_RACK_18769, Items.GILDED_CAPE_RACK_9820, experience = 860, flatpackItemID = Items.GILDED_CAPE_RACK_9846),
    MARBLE_CAPE_RACK(Objects.MARBLE_CAPE_RACK_18770, Items.MARBLE_CAPE_RACK_9821, experience = 500, flatpackItemID = Items.MARBLE_CAPE_RACK_9847),
    MAGIC_CAPE_RACK(Objects.MAGIC_CAPE_RACK_18771, Items.MAGICAL_CAPE_RACK_9822, experience = 1000, flatpackItemID = Items.MAGICAL_CAPE_RACK_9848),
    OAK_TOY_BOX(Objects.TOY_BOX_18798, Items.OAK_TOY_BOX_9836, experience = 120, flatpackItemID = Items.OAK_TOY_BOX_9849),
    TEAK_TOY_BOX(Objects.TOY_BOX_18800, Items.TEAK_TOY_BOX_9837, experience = 180, flatpackItemID = Items.TEAK_TOY_BOX_9850),
    MAHOGANY_TOY_BOX(Objects.TOY_BOX_18802, Items.MAHOGANY_TOY_BOX_9838, experience = 280, flatpackItemID = Items.MAHOGANY_TOY_BOX_9851),
    OAK_COSTUME_BOX(Objects.FANCY_DRESS_BOX_18772, Items.OAK_COSTUME_BOX_9823, experience = 120, flatpackItemID = Items.OAK_COSTUME_BOX_9865),
    TEAK_COSTUME_BOX(Objects.FANCY_DRESS_BOX_18774, Items.TEAK_COSTUME_BOX_9824, experience = 180, flatpackItemID = Items.TEAK_COSTUME_BOX_9866),
    MAHOGANY_COSTUME_BOX(Objects.FANCY_DRESS_BOX_18776, Items.MAHOGANY_COS_BOX_9825, experience = 280, flatpackItemID = Items.MAHOGANY_COS_BOX_9867),

    OAK_ALTAR(Objects.ALTAR_13179, Items.OAK_ALTAR_8062, experience = 240),
    TEAK_ALTAR(Objects.ALTAR_13182, Items.TEAK_ALTAR_8063, experience = 360),
    CLOTH_ALTAR(Objects.ALTAR_13185, Items.CLOTH_COVERD_ALTAR_8064, experience = 390),
    MAHOGANY_ALTAR(Objects.ALTAR_13188, Items.MAHOGANY_ALTAR_8065, experience = 590),
    LIMESTONE_ALTAR(Objects.ALTAR_13191, Items.LIMESTONE_ALTAR_8066, experience = 910, materialOverride = arrayOf(Item(Items.MAHOGANY_PLANK_8782, 6), Item(Items.BOLT_OF_CLOTH_8790, 2), Item(Items.LIMESTONE_BRICK_3420, 2))),
    MARBLE_ALTAR(Objects.ALTAR_13194, Items.MARBLE_ALTAR_8067, experience = 1030),
    GILDED_ALTAR(Objects.ALTAR_13197, Items.GILDED_ALTAR_8068, experience = 2230, materialOverride = arrayOf(Item(Items.MARBLE_BLOCK_8786, 2), Item(Items.BOLT_OF_CLOTH_8790, 2), Item(Items.GOLD_LEAF_8784, 4))),
    SMALL_STATUE(Objects.STATUE_13271, Items.SMALL_STATUES_8082, experience = 40),
    MEDIUM_STATUE(Objects.STATUE_13272, Items.MEDIUM_STATUES_8083, experience = 500),
    LARGE_STATUE(Objects.STATUE_13282, Items.LARGE_STATUES_8084, experience = 1500),
    WINDCHIMES(Objects.WINDCHIMES_13214, Items.WINDCHIMES_8079, experience = 323, materialOverride = arrayOf(Item(Items.OAK_PLANK_8778, 4), Item(Items.STEEL_BAR_2353, 4))),
    BELLS(Objects.BELLS_13215, Items.BELLS_8080, experience = 480),
    ORGAN(Objects.ORGAN_13216, Items.ORGAN_8081, experience = 680),
    SARADOMIN_SYMBOL(Objects.SYMBOL_OF_SARADOMIN_13172, Items.SARADOMIN_SYMBOL_8055, experience = 120),
    ZAMORAK_SYMBOL(Objects.SYMBOL_OF_ZAMORAK_13173, Items.ZAMORAK_SYMBOL_8056, experience = 120),
    GUTHIX_SYMBOL(Objects.SYMBOL_OF_GUTHIX_13174, Items.GUTHIX_SYMBOL_8057, experience = 120),
    SARADOMIN_ICON(Objects.ICON_OF_SARADOMIN_13175, Items.SARADOMIN_ICON_8058, experience = 960),
    ZAMORAK_ICON(Objects.ICON_OF_ZAMORAK_13176, Items.ZAMORAK_ICON_8059, experience = 960),
    GUTHIX_ICON(Objects.ICON_OF_GUTHIX_13177, Items.GUTHIX_ICON_8060, experience = 960),
    ICON_OF_BOB(Objects.ICON_OF_BOB_13178, Items.ICON_OF_BOB_8061, experience = 1160),
    STEEL_TORCHES(Objects.TORCH_13202, Items.STEEL_TORCHES_8070, experience = 80),
    WOODEN_TORCHES(Objects.TORCH_13200, Items.WOODEN_TORCHES_8069, experience = 58),
    STEEL_CANDLESTICKS(Objects.TORCH_13204, Items.STEEL_CANDLESTICKS_8071, experience = 124),
    GOLD_CANDLESTICKS(Objects.TORCH_13206, Items.GOLD_CANDLESTICKS_8072, experience = 46),
    INCENSE_BURNERS(Objects.INCENSE_BURNER_13208, Items.INCENSE_BURNERS_8073, experience = 280),
    MAHOGANY_BURNERS(Objects.INCENSE_BURNER_13210, Items.MAHOGANY_BURNERS_8074, experience = 600),
    MARBLE_BURNERS(Objects.INCENSE_BURNER_13212, Items.MARBLE_BURNERS_8075, experience = 1600),
    SHUTTERED_WINDOW(Objects.SHUTTERED_WINDOW_13253, Items.SHUTTERED_WINDOW_8076, experience = 228, objectIds = intArrayOf(Objects.SHUTTERED_WINDOW_13253, Objects.SHUTTERED_WINDOW_13226, Objects.SHUTTERED_WINDOW_13235, Objects.SHUTTERED_WINDOW_13244, Objects.SHUTTERED_WINDOW_13217, Objects.SHUTTERED_WINDOW_13262)),
    DECORATIVE_WINDOW(Objects.DECORATIVE_WINDOW_13254, Items.DECORATIVE_WINDOW_8077, experience = 200, objectIds = intArrayOf(Objects.DECORATIVE_WINDOW_13254, Objects.DECORATIVE_WINDOW_13227, Objects.DECORATIVE_WINDOW_13236, Objects.DECORATIVE_WINDOW_13245, Objects.DECORATIVE_WINDOW_13218, Objects.DECORATIVE_WINDOW_13263)),
    STAINED_GLASS(Objects.STAINED_GLASS_WINDOW_13255, Items.STAINED_GLASS_8078, experience = 400, objectIds = intArrayOf(Objects.STAINED_GLASS_WINDOW_13255, Objects.STAINED_GLASS_WINDOW_13228, Objects.STAINED_GLASS_WINDOW_13237, Objects.STAINED_GLASS_WINDOW_13246, Objects.STAINED_GLASS_WINDOW_13219, Objects.STAINED_GLASS_WINDOW_13264)),

    OAK_THRONE(Objects.THRONE_13665, Items.OAK_THRONE_8357, experience = 800),
    TEAK_THRONE(Objects.THRONE_13666, Items.TEAK_THRONE_8358, experience = 1450),
    MAHOGANY_THRONE(Objects.THRONE_13667, Items.MAHOGANY_THRONE_8359, experience = 2200),
    GILDED_THRONE(Objects.THRONE_13668, Items.GILDED_THRONE_8360, experience = 1700),
    SKELETON_THRONE(Objects.THRONE_13669, Items.SKELETON_THRONE_8361, experience = 7003),
    CRYSTAL_THRONE(Objects.THRONE_13670, Items.CRYSTAL_THRONE_8362, experience = 15000),
    DEMONIC_THRONE(Objects.THRONE_13671, Items.DEMONIC_THRONE_8363, experience = 25000),
    OAK_LEVER(Objects.LEVER_13672, Items.OAK_LEVER_8364, experience = 300),
    TEAK_LEVER(Objects.LEVER_13673, Items.TEAK_LEVER_8365, experience = 450),
    MAHOGANY_LEVER(Objects.LEVER_13674, Items.MAHOGANY_LEVER_8366, experience = 700),
    FLOOR_DECORATION(Objects.FLOOR_DECORATION_13689, Items.FLOOR_DECORATION_8370, experience = 700, objectIds = intArrayOf(Objects.FLOOR_DECORATION_13689, Objects.FLOOR_DECORATION_13686, Objects.FLOOR_DECORATION_13687, Objects.FLOOR_DECORATION_13688, Objects.FLOOR_DECORATION_13684, Objects.FLOOR_DECORATION_13685)),
    STEEL_CAGE(Objects.FLOOR_DECORATION_13689, Items.STEEL_CAGE_8371, experience = 1100, objectIds = intArrayOf(Objects.FLOOR_DECORATION_13689, Objects.FLOOR_DECORATION_13686, Objects.FLOOR_DECORATION_13687, Objects.FLOOR_DECORATION_13688, Objects.FLOOR_DECORATION_13684, Objects.FLOOR_DECORATION_13685)),
    FLOOR_TRAP(Objects.FLOOR_DECORATION_13689, Items.TRAPDOOR_8372, experience = 770, objectIds = intArrayOf(Objects.FLOOR_DECORATION_13689, Objects.FLOOR_DECORATION_13686, Objects.FLOOR_DECORATION_13687, Objects.FLOOR_DECORATION_13688, Objects.FLOOR_DECORATION_13684, Objects.FLOOR_DECORATION_13685)),
    MAGIC_CIRCLE(Objects.FLOOR_DECORATION_13689, Items.LESSER_MAGIC_CAGE_8373, experience = 2700, objectIds = intArrayOf(Objects.FLOOR_DECORATION_13689, Objects.FLOOR_DECORATION_13686, Objects.FLOOR_DECORATION_13687, Objects.FLOOR_DECORATION_13688, Objects.FLOOR_DECORATION_13684, Objects.FLOOR_DECORATION_13685)),
    MAGIC_CAGE(Objects.FLOOR_DECORATION_13689, Items.GREATER_MAGIC_CAGE_8374, experience = 4700, objectIds = intArrayOf(Objects.FLOOR_DECORATION_13689, Objects.FLOOR_DECORATION_13686, Objects.FLOOR_DECORATION_13687, Objects.FLOOR_DECORATION_13688, Objects.FLOOR_DECORATION_13684, Objects.FLOOR_DECORATION_13685)),
    OAK_TRAPDOOR(Objects.TRAPDOOR_13675, Items.TRAPDOOR_8367, experience = 300),
    TEAK_TRAPDOOR(Objects.TRAPDOOR_13676, Items.TRAPDOOR_8368, experience = 450),
    MAHOGANY_TRAPDOOR(Objects.TRAPDOOR_13677, Items.TRAPDOOR_8369, experience = 700),
    CARVED_TEAK_BENCH(Objects.TEAK_BENCH_13694, Items.CARVED_TEAK_BENCH_8112, experience = 360),
    MAHOGANY_BENCH(Objects.MAHOGANY_BENCH_13695, Items.MAHOGANY_BENCH_8113, experience = 560),
    GILDED_BENCH(Objects.GILDED_BENCH_13696, Items.GILDED_BENCH_8114, experience = 1760),
    OAK_DECO(Objects.OAK_WALL_DECORATION_13798, Items.OAK_DECORATION_8102, experience = 120),
    TEAK_DECO(Objects.TEAK_WALL_DECORATION_13814, Items.TEAK_DECORATION_8103, experience = 180),
    GILDED_DECO(Objects.MAHOGANY_WALL_DECORATION_13782, Items.GILDED_DECORATION_8104, experience = 1020),
    ROUND_SHIELD(Objects.ROUND_SHIELD_13734, Items.ROUND_SHIELD_8105, experience = 120),
    SQUARE_SHIELD(Objects.SQUARE_SHIELD_13766, Items.SQUARE_SHIELD_8106, experience = 360),
    KITE_SHIELD(Objects.KITE_SHIELD_13750, Items.KITE_SHIELD_8107, experience = 420),

    SPIKES_MID(Objects.SPIKES_13334, Items.SPIKES_8302, experience = 623),
    SPIKES_SIDE(Objects.SPIKES_13335, Items.SPIKES_8302, experience = 623),
    SPIKES_CORNER(Objects.SPIKES_13336, Items.SPIKES_8302, experience = 623),
    SPIKES_FL(Objects.FLOOR_13338, Items.SPIKES_8302, experience = 623),
    TENTACLE_MID(Objects.SLIMY_WATER_13331, Items.TENTACLE_POOL_8303, experience = 326),
    TENTACLE_SIDE(Objects.SLIMY_WATER_13332, Items.TENTACLE_POOL_8303, experience = 326),
    TENTACLE_CORNER(Objects.SLIMY_WATER_13333, Items.TENTACLE_POOL_8303, experience = 326),
    TENTACLE_FL(Objects.FLOOR_13338, Items.TENTACLE_POOL_8303, experience = 326),
    FP_FLOOR_MID(13371, Items.FLAME_PIT_8304, experience = 357),
    FP_FLOOR_SIDE(13371, Items.FLAME_PIT_8304, experience = 357),
    FP_FLOOR_CORNER(13371, Items.FLAME_PIT_8304, experience = 357),
    FLAME_PIT(Objects.FIRE_13337, Items.FLAME_PIT_8304, experience = 357),
    ROCNAR_FLOOR_MID(13371, Items.ROCNAR_8305, experience = 387),
    ROCNAR_FLOOR_SIDE(13371, Items.ROCNAR_8305, experience = 387),
    ROCNAR_FLOOR_CORNER(13371, Items.ROCNAR_8305, experience = 387),
    ROCNAR(Objects.ROCNAR_13373, Items.ROCNAR_8305, experience = 387),
    ROCNAR_FL(Objects.FLOOR_13338, Items.ROCNAR_8305, experience = 387),
    OAK_CAGE(Objects.CAGE_13313, Items.OAK_CAGE_8297, experience = 640),
    OAK_CAGE_DOOR(Objects.DOOR_13314, Items.OAK_CAGE_8297, experience = 640),
    OAK_STEEL_CAGE(Objects.CAGE_13316, Items.OAK_AND_STEEL_CAGE_8298, experience = 800),
    OAK_STEEL_CAGE_DOOR(Objects.DOOR_13317, Items.OAK_AND_STEEL_CAGE_8298, experience = 800),
    STEEL_CAGE_OU(Objects.CAGE_13319, Items.STEEL_CAGE_8299, experience = 400),
    STEEL_CAGE_DOOR(Objects.DOOR_13320, Items.STEEL_CAGE_8299, experience = 400),
    SPIKED_CAGE(Objects.CAGE_13322, Items.SPIKED_CAGE_8300, experience = 500),
    SPIKED_CAGE_DOOR(Objects.DOOR_13323, Items.SPIKED_CAGE_8300, experience = 500),
    BONE_CAGE(Objects.CAGE_13325, Items.BONE_CAGE_8301, experience = 603),
    BONE_CAGE_DOOR(Objects.DOOR_13326, Items.BONE_CAGE_8301, experience = 603),
    SKELETON_GUARD(Objects.BONES_13366, Items.SKELETON_GUARD_8131, experience = 223),
    GUARD_DOG(Objects.GUARD_DOG_13367, Items.GUARD_DOG_8132, experience = 273),
    HOBGOBLIN(Objects.HOBGOBLIN_13368, Items.HOBGOBLIN_GUARD_8133, experience = 316),
    BABY_RED_DRAGON(Objects.BABY_RED_DRAGON_13372, Items.BABY_RED_DRAGON_8134, experience = 387),
    HUGE_SPIDER(Objects.HUGE_SPIDER_13370, Items.HUGE_SPIDER_8135, experience = 447),
    TROLL(Objects.TROLL_13369, Items.TROLL_GUARD_8136, experience = 1000),
    HELLHOUND(Objects.HELLHOUND_2715, Items.HELLHOUND_8137, experience = 2236),

    OAK_LADDER(Objects.LADDER_13328, Items.OAK_LADDER_8306, experience = 300),
    TEAK_LADDER(Objects.LADDER_13329, Items.TEAK_LADDER_8307, experience = 450),
    MAHOGANY_LADDER(Objects.LADDER_13330, Items.MAHOGANY_LADDER_8308, experience = 700),
    DECORATIVE_BLOOD(Objects.BLOOD_13312, Items.DECORATIVE_BLOOD_8125, experience = 4),
    DECORATIVE_PIPE(Objects.PIPE_13311, Items.DECORATIVE_PIPE_8126, experience = 120),
    HANGING_SKELETON(Objects.SKELETON_13310, Items.HANGING_SKELETON_8127, experience = 3),
    CANDLE(Objects.CANDLE_13342, Items.CANDLES_8128, experience = 243),
    TORCH(Objects.TORCH_13341, Items.TORCHES_8129, experience = 244),
    SKULL_TORCH(Objects.SKULL_13343, Items.SKULL_TORCHES_8130, experience = 246),

    OAK_DOOR_LEFT(Objects.DOOR_13344, Items.OAK_DOOR_8122, experience = 600),
    OAK_DOOR_RIGHT(Objects.DOOR_13345, Items.OAK_DOOR_8122, experience = 600),
    STEEL_DOOR_LEFT(Objects.DOOR_13346, Items.STEEL_PLATED_DOOR_8123, experience = 800),
    STEEL_DOOR_RIGHT(Objects.DOOR_13347, Items.STEEL_PLATED_DOOR_8123, experience = 800),
    MARBLE_DOOR_LEFT(Objects.DOOR_13348, Items.MARBLE_DOOR_8124, experience = 2000),
    MARBLE_DOOR_RIGHT(Objects.DOOR_13349, Items.MARBLE_DOOR_8124, experience = 2000),
    SPIKE_TRAP(Objects.SPIKE_TRAP_13356, Items.SPIKE_TRAP_8143, experience = 223),
    MAN_TRAP(Objects.MAN_TRAP_13357, Items.MAN_TRAP_8144, experience = 273),
    TANGLE_TRAP(Objects.TANGLE_VINE_13358, Items.TANGLE_VINE_8145, experience = 316),
    MARBLE_TRAP(Objects.MARBLE_TRAP_13359, Items.MARBLE_TRAP_8146, experience = 387),
    TELEPORT_TRAP(Objects.TELEPORT_TRAP_13360, Items.TELEPORT_TRAP_8147, experience = 447),
    PIT_DOG(Objects.BUNTING_39260, 18791, levelOverride = 70, experience = 200, materialOverride = arrayOf(Item(Items.COINS_995, 40000))),
    PIT_OGRE(Objects.BUNTING_39261, 18792, levelOverride = 73, experience = 234, materialOverride = arrayOf(Item(Items.COINS_995, 55000))),
    PIT_ROCK_PROTECTOR(Objects.BUNTING_39262, 18793, levelOverride = 79, experience = 300, materialOverride = arrayOf(Item(Items.COINS_995, 90000))),
    PIT_SCABARITE(Objects.BUNTING_39263, 18794, levelOverride = 84, experience = 387, materialOverride = arrayOf(Item(Items.COINS_995, 150000))),
    PIT_BLACK_DEMON(Objects.BUNTING_39264, 18795, levelOverride = 89, experience = 547, materialOverride = arrayOf(Item(Items.COINS_995, 300000))),
    PIT_IRON_DRAGON(Objects.BUNTING_39265, 18796, levelOverride = 97, experience = 2738, materialOverride = arrayOf(Item(Items.COINS_995, 7500000))),

    DEMON(Objects.DEMON_13378, Items.DEMON_8138, experience = 707),
    KALPHITE_SOLDIER(Objects.KALPHITE_SOLDIER_13374, Items.KALPHITE_SOLDIER_8139, experience = 866),
    TOK_XIL(Objects.TOK_XIL_13377, Items.TOK_XIL_8140, experience = 2236),
    DAGANNOTH(Objects.DAGANNOTH_13376, Items.DAGANNOTH_8141, experience = 2738),
    STEEL_DRAGON(Objects.STEEL_DRAGON_13375, Items.STEEL_DRAGON_8142, experience = 3162, materialOverride = arrayOf(Item(Items.COINS_995, 1000000))),
    WOODEN_CRATE(Objects.WOODEN_CRATE_13283, Items.WOODEN_CRATE_8148, experience = 143),
    OAK_T_CHEST(Objects.OAK_CHEST_13285, Items.OAK_CHEST_8149, experience = 340),
    TEAK_T_CHEST(Objects.TEAK_CHEST_13287, Items.TEAK_CHEST_8150, experience = 530),
    MGANY_T_CHEST(Objects.MAHOGANY_CHEST_13289, Items.MAHOGANY_CHEST_8151, experience = 1000),
    MAGIC_CHEST(Objects.MAGIC_CHEST_13291, Items.MAGIC_CHEST_8152, experience = 1000),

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
