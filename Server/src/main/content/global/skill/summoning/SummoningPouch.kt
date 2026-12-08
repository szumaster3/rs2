package content.global.skill.summoning

import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents summoning pouches.
 * @author Emperor
 */
enum class SummoningPouch(val slot: Int, val pouchId: Int, val requiredLevel: Int, val createExperience: Double, val npcId: Int, val summonExperience: Double, val summonCost: Int, val peaceful: Boolean, vararg items: Item) {
    SPIRIT_WOLF_POUCH(       0,  Items.SPIRIT_WOLF_POUCH_12047,       1,   4.8,   NPCs.LORE_WOLF_6829,            0.1, 1, false, Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.WOLF_BONES_2859),          Item(Items.SPIRIT_SHARDS_12183, 7)),
    DREADFOWL_POUCH(         1,  Items.DREADFOWL_POUCH_12043,         4,   9.3,   NPCs.LORE_DREADFOWL_6825,              0.1, 1, false, Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.RAW_CHICKEN_2138),         Item(Items.SPIRIT_SHARDS_12183, 8)),
    SPIRIT_SPIDER_POUCH(     2,  Items.SPIRIT_SPIDER_POUCH_12059,     10,  12.6,  NPCs.LORE_SPIDER_6841,          0.2, 2, false, Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.SPIDER_CARCASS_6291),      Item(Items.SPIRIT_SHARDS_12183, 8)),
    THORNY_SNAIL_POUCH(      3,  Items.THORNY_SNAIL_POUCH_12019,      13,  12.6,  NPCs.LORE_SNAIL_6806,           0.2, 2, false, Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.THIN_SNAIL_3363),          Item(Items.SPIRIT_SHARDS_12183, 9)),
    GRANITE_CRAB_POUCH(      4,  Items.GRANITE_CRAB_POUCH_12009,      16,  21.6,  NPCs.LORE_ROCK_CRAB_6796,           0.2, 2, false, Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.IRON_ORE_440),             Item(Items.SPIRIT_SHARDS_12183, 7)),
    SPIRIT_MOSQUITO_POUCH(   5,  Items.SPIRIT_MOSQUITO_POUCH_12778,   17,  46.5,  NPCs.LORE_MOSQUITO_7331,        0.5, 2, false, Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.PROBOSCIS_6319),           Item(Items.SPIRIT_SHARDS_12183, 1)),
    DESERT_WYRM_POUCH(       6,  Items.DESERT_WYRM_POUCH_12049,       18,  31.2,  NPCs.LORE_DESERT_WORM_6831,            0.4, 1, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.BUCKET_OF_SAND_1783),      Item(Items.SPIRIT_SHARDS_12183, 45)),
    SPIRIT_SCORPION_POUCH(   7,  Items.SPIRIT_SCORPION_POUCH_12055,   19,  83.2,  NPCs.LORE_SCORPION_6837,        0.9, 2, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.BRONZE_CLAWS_3095),        Item(Items.SPIRIT_SHARDS_12183, 57)),
    SPIRIT_TZ_KIH_POUCH(     8,  Items.SPIRIT_TZ_KIH_POUCH_12808,     22,  96.8,  NPCs.LORE_TZ_KIH_7361,          1.1, 3, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.OBSIDIAN_CHARM_12168), Item(Items.POUCH_12155),     Item(Items.SPIRIT_SHARDS_12183, 64)),
    ALBINO_RAT_POUCH(        9,  Items.ALBINO_RAT_POUCH_12067,        23,  202.4, NPCs.LORE_GIANT_RAT_6847,             2.3, 3, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.RAW_RAT_MEAT_2134),        Item(Items.SPIRIT_SHARDS_12183, 75)),
    SPIRIT_KALPHITE_POUCH(   10, Items.SPIRIT_KALPHITE_POUCH_12063,   25,  220.0, NPCs.LORE_KALPHITE_6994,        2.5, 3, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.POTATO_CACTUS_3138),       Item(Items.SPIRIT_SHARDS_12183, 51)),
    COMPOST_MOUND_POUCH(     11, Items.COMPOST_MOUND_POUCH_12091,     28,  49.8,  NPCs.LORE_COMPOST_MOUND_6871,          0.6, 6, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.COMPOST_6032),             Item(Items.SPIRIT_SHARDS_12183, 47)),
    GIANT_CHINCHOMPA_POUCH(  12, Items.GIANT_CHINCHOMPA_POUCH_12800,  29,  255.2, NPCs.LORE_CHINCHOMPA_7353,       2.9, 1, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.CHINCHOMPA_10033),         Item(Items.SPIRIT_SHARDS_12183, 84)),
    VAMPIRE_BAT_POUCH(       13, Items.VAMPIRE_BAT_POUCH_12053,       31,  136.0, NPCs.LORE_VAMPIRE_BAT_6835,            1.5, 4, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.VAMPIRE_DUST_3325),        Item(Items.SPIRIT_SHARDS_12183, 81)),
    HONEY_BADGER_POUCH(      14, Items.HONEY_BADGER_POUCH_12065,      32,  140.8, NPCs.LORE_HONEY_BADGER_6845,           1.6, 4, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.HONEYCOMB_12156),          Item(Items.SPIRIT_SHARDS_12183, 84)),
    BEAVER_POUCH(            15, Items.BEAVER_POUCH_12021,            33,  57.6,  NPCs.LORE_BEAVER_6808,                 0.7, 4, true,  Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.WILLOW_LOGS_1519),         Item(Items.SPIRIT_SHARDS_12183, 72)),
    VOID_RAVAGER_POUCH(      16, Items.VOID_RAVAGER_POUCH_12818,      34,  59.6,  NPCs.LORE_RAVAGER_7370,           0.7, 4, false, Item(Items.GREEN_CHARM_12159),    Item(Items.RAVAGER_CHARM_12164), Item(Items.POUCH_12155),      Item(Items.SPIRIT_SHARDS_12183, 74)),
    VOID_SPINNER_POUCH(      17, Items.VOID_SPINNER_POUCH_12780,      34,  59.6,  NPCs.LORE_SPINNER_7333,           0.7, 4, true,  Item(Items.BLUE_CHARM_12163),     Item(Items.SPINNER_CHARM_12166), Item(Items.POUCH_12155),      Item(Items.SPIRIT_SHARDS_12183, 74)),
    VOID_TORCHER_POUCH(      18, Items.VOID_TORCHER_POUCH_12798,      34,  59.6,  NPCs.LORE_TORCHER_7351,           0.7, 4, false, Item(Items.BLUE_CHARM_12163),     Item(Items.TORCHER_CHARM_12167), Item(Items.POUCH_12155),      Item(Items.SPIRIT_SHARDS_12183, 74)),
    VOID_SHIFTER_POUCH(      19, Items.VOID_SHIFTER_POUCH_12814,      34,  59.6,  NPCs.LORE_SHIFTER_7367,           0.7, 4, false, Item(Items.BLUE_CHARM_12163),     Item(Items.SHIFTER_CHARM_12165), Item(Items.POUCH_12155),      Item(Items.SPIRIT_SHARDS_12183, 74)),
    BULL_ANT_POUCH(          20, Items.BULL_ANT_POUCH_12087,          40,  52.8,  NPCs.LORE_GIANT_ANT_6867,               0.6, 5, false, Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.MARIGOLDS_6010),           Item(Items.SPIRIT_SHARDS_12183, 11)),
    MACAW_POUCH(             21, Items.MACAW_POUCH_12071,             41,  72.4,  NPCs.LORE_MACAW_6851,                  0.8, 5, true,  Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.CLEAN_GUAM_249),           Item(Items.SPIRIT_SHARDS_12183, 78)),
    EVIL_TURNIP_POUCH(       22, Items.EVIL_TURNIP_POUCH_12051,       42,  184.8, NPCs.LORE_TURNIP_6833,            2.1, 5, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.CARVED_EVIL_TURNIP_12153), Item(Items.SPIRIT_SHARDS_12183, 104)),
    SPIRIT_COCKATRICE_POUCH( 23, Items.SP_COCKATRICE_POUCH_12095,     43,  75.2,  NPCs.LORE_COCKATRICE_6875,      0.9, 5, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.COCKATRICE_EGG_12109),     Item(Items.SPIRIT_SHARDS_12183, 88)),
    SPIRIT_GUTHATRICE_POUCH( 24, Items.SP_GUTHATRICE_POUCH_12097,     43,  75.2,  NPCs.SPIRIT_GUTHATRICE_6877,      0.9, 5, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.GUTHATRICE_EGG_12111),     Item(Items.SPIRIT_SHARDS_12183, 88)),
    SPIRIT_SARATRICE_POUCH(  25, Items.SP_SARATRICE_POUCH_12099,      43,  75.2,  NPCs.SPIRIT_SARATRICE_6879,       0.9, 5, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.SARATRICE_EGG_12113),      Item(Items.SPIRIT_SHARDS_12183, 88)),
    SPIRIT_ZAMATRICE_POUCH(  26, Items.SP_ZAMATRICE_POUCH_12101,      43,  75.2,  NPCs.SPIRIT_ZAMATRICE_6881,       0.9, 5, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.ZAMATRICE_EGG_12115),      Item(Items.SPIRIT_SHARDS_12183, 88)),
    SPIRIT_PENGATRICE_POUCH( 27, Items.SP_PENGATRICE_POUCH_12103,     43,  75.2,  NPCs.SPIRIT_PENGATRICE_6883,      0.9, 5, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.PENGATRICE_EGG_12117),     Item(Items.SPIRIT_SHARDS_12183, 88)),
    SPIRIT_CORAXATRICE_POUCH(28, Items.SP_CORAXATRICE_POUCH_12105,    43,  75.2,  NPCs.SPIRIT_CORAXATRICE_6885,     0.9, 5, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.CORAXATRICE_EGG_12119),    Item(Items.SPIRIT_SHARDS_12183, 88)),
    SPIRIT_VULATRICE(        29, Items.SP_VULATRICE_POUCH_12107,      43,  75.2,  NPCs.SPIRIT_VULATRICE_6887,       0.9, 5, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.VULATRICE_EGG_12121),      Item(Items.SPIRIT_SHARDS_12183, 88)),
    PYRELORD_POUCH(          30, Items.PYRELORD_POUCH_12816,          46,  202.4, NPCs.PYRELORD_7377,               2.3, 5, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.TINDERBOX_590),            Item(Items.SPIRIT_SHARDS_12183, 111)),
    MAGPIE_POUCH(            31, Items.MAGPIE_POUCH_12041,            47,  83.2,  NPCs.LORE_MAGPIE_6824,                 0.9, 5, true,  Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.GOLD_RING_1635),           Item(Items.SPIRIT_SHARDS_12183, 88)),
    BLOATED_LEECH_POUCH(     32, Items.BLOATED_LEECH_POUCH_12061,     49,  215.2, NPCs.LORE_LEECH_6843,          2.4, 5, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.RAW_BEEF_2132),            Item(Items.SPIRIT_SHARDS_12183, 117)),
    SPIRIT_TERRORBIRD_POUCH( 33, Items.SPIRIT_TERRORBIRD_POUCH_12007, 52,  68.4,  NPCs.LORE_TERRORBIRD_6794,      0.8, 6, true,  Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.RAW_BIRD_MEAT_9978),       Item(Items.SPIRIT_SHARDS_12183, 12)),
    ABYSSAL_PARASITE_POUCH(  34, true, Items.ABYSSAL_PARASITE_POUCH_12035, 54, 94.8, NPCs.LORE_ABYSSAL_LEECH_6818, 1.1, 6, false, Item(Items.GREEN_CHARM_12159),Item(Items.POUCH_12155), Item(Items.ABYSSAL_CHARM_12161),      Item(Items.SPIRIT_SHARDS_12183, 106)),
    SPIRIT_JELLY_POUCH(      35, Items.SPIRIT_JELLY_POUCH_12027,      55,  484.0, NPCs.LORE_JELLY_6992,           5.5, 6, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.JUG_OF_WATER_1937),        Item(Items.SPIRIT_SHARDS_12183, 151)),
    IBIS_POUCH(              36, Items.IBIS_POUCH_12531,              56,  98.8,  NPCs.IBIS_6991,                   1.1, 6, true,  Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.HARPOON_311),              Item(Items.SPIRIT_SHARDS_12183, 109)),
    SPIRIT_KYATT_POUCH(      37, Items.SPIRIT_KYATT_POUCH_12812,      57,  501.6, NPCs.LORE_KYATT_7365,           5.7, 6, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.KYATT_FUR_10103),          Item(Items.SPIRIT_SHARDS_12183, 153)),
    SPIRIT_LARUPIA_POUCH(    38, Items.SPIRIT_LARUPIA_POUCH_12784,    57,  501.6, NPCs.SPIRIT_LARUPIA_7337,         5.7, 6, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.LARUPIA_FUR_10095),        Item(Items.SPIRIT_SHARDS_12183, 155)),
    SPIRIT_GRAAHK_POUCH(     39, Items.SPIRIT_GRAAHK_POUCH_12810,     57,  501.6, NPCs.LORE_GRAAHK_7363,          5.7, 6, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.GRAAHK_FUR_10099),         Item(Items.SPIRIT_SHARDS_12183, 154)),
    KARAMTHULHU_POUCH(       40, Items.KARAM_OVERLORD_POUCH_12023,    58,  510.4, NPCs.LORE_KARAMTHULHU_6809,   5.8, 6, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.FISHBOWL_6667),            Item(Items.SPIRIT_SHARDS_12183, 144)),
    SMOKE_DEVIL_POUCH(       41, Items.SMOKE_DEVIL_POUCH_12085,       61,  268.0, NPCs.LORE_DUST_DEVIL_6865,            3.0, 7, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.GOAT_HORN_DUST_9736),      Item(Items.SPIRIT_SHARDS_12183, 141)),
    ABYSSAL_LUKRER(          42, true, Items.ABYSSAL_LURKER_POUCH_12037, 62, 109.6, NPCs.LORE_ABYSSAL_LURKER_6820,1.9, 7, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.ABYSSAL_CHARM_12161),      Item(Items.SPIRIT_SHARDS_12183, 119)),
    SPIRIT_COBRA_POUCH(      43, Items.SPIRIT_COBRA_POUCH_12015,      63,  276.8, NPCs.SPIRIT_COBRA_6802,           3.1, 7, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.SNAKE_HIDE_6287),          Item(Items.SPIRIT_SHARDS_12183, 116)),
    STRANGER_PLANT_POUCH(    44, Items.STRANGER_PLANT_POUCH_12045,    64,  281.6, NPCs.LORE_STRANGER_PLANT_6827,         3.2, 7, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.BAGGED_PLANT_1_8431),      Item(Items.SPIRIT_SHARDS_12183, 128)),
    BARKER_TOAD_POUCH(       45, Items.BARKER_TOAD_POUCH_12123,       66,  87.0,  NPCs.LORE_BARKER_TOAD_6889,            1.0, 7, false, Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.SWAMP_TOAD_2150),          Item(Items.SPIRIT_SHARDS_12183, 11)),
    WAR_TORTOISE_POUCH(      46, Items.WAR_TORTOISE_POUCH_12031,      67,  58.6,  NPCs.LORE_WAR_TURTLE_6815,           0.7, 7, true,  Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.TORTOISE_SHELL_7939),      Item(Items.SPIRIT_SHARDS_12183, 1)),
    BUNYIP_POUCH(            47, Items.BUNYIP_POUCH_12029,            68,  119.2, NPCs.LORE_BUNYIP_6813,                 1.4, 7, true,  Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.RAW_SHARK_383),            Item(Items.SPIRIT_SHARDS_12183, 110)),
    FRUIT_BAT_POUCH(         48, Items.FRUIT_BAT_POUCH_12033,         69,  121.2, NPCs.LORE_FRUIT_BAT_6817,              1.4, 7, true,  Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.BANANA_1963),              Item(Items.SPIRIT_SHARDS_12183, 130)),
    RAVENOUS_LOCUST_POUCH(   49, Items.RAVENOUS_LOCUST_POUCH_12820,   70,  132.0, NPCs.LORE_LOCUST_7372,        1.5, 4, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.POT_OF_FLOUR_1933),        Item(Items.SPIRIT_SHARDS_12183, 79)),
    ARCTIC_BEAR_POUCH(       50, Items.ARCTIC_BEAR_POUCH_12057,       71,  93.2,  NPCs.LORE_POLAR_BEAR_6839,            1.1, 8, false, Item(Items.GOLD_CHARM_12158),     Item(Items.POUCH_12155), Item(Items.POLAR_KEBBIT_FUR_10117),   Item(Items.SPIRIT_SHARDS_12183, 14)),
    PHOENIX_POUCH(           51, Items.PHOENIX_POUCH_14623,           72,  301.8,  NPCs.LORE_PHOENIX_8575,                7.0, 8, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155, 1), Item(Items.PHOENIX_QUILL_14616, 1), Item(Items.SPIRIT_SHARDS_12183, 165)),
    OBSIDIAN_GOLEM_POUCH(    52, Items.OBSIDIAN_GOLEM_POUCH_12792,    73,  642.4, NPCs.LORE_OBSIDIAN_GOLEM_7345,         7.3, 8, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.OBSIDIAN_CHARM_12168),     Item(Items.SPIRIT_SHARDS_12183, 195)),
    GRANITE_LOBSTER_POUCH(   53, Items.GRANITE_LOBSTER_POUCH_12069,   74,  325.6, NPCs.LORE_ROCK_LOBSTER_6849,        3.7, 8, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.GRANITE_500G_6979),        Item(Items.SPIRIT_SHARDS_12183, 166)),
    PRAYING_MANTIS_POUCH(    54, Items.PRAYING_MANTIS_POUCH_12011,    75,  329.6, NPCs.LORE_PRAYING_MANTIS_6798,         3.6, 8, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.FLOWERS_2462),             Item(Items.SPIRIT_SHARDS_12183, 168)),
    FORGE_REGENT_BEAST(      55, Items.FORGE_REGENT_POUCH_12782,      76,  134.0, NPCs.FORGE_REGENT_7335,           1.5, 9, false, Item(Items.GREEN_CHARM_12159),    Item(Items.POUCH_12155), Item(Items.RUBY_HARVEST_10020),       Item(Items.SPIRIT_SHARDS_12183, 141)),
    TALON_BEAST_POUCH(       56, Items.TALON_BEAST_POUCH_12794,       77,  1015.2,NPCs.LORE_NAIL_BEAST_7347,            3.8, 9, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.POUCH_12155), Item(Items.TALON_BEAST_CHARM_12162),  Item(Items.SPIRIT_SHARDS_12183, 174)),
    GIANT_ENT_POUCH(         57, Items.GIANT_ENT_POUCH_12013,         78,  136.8, NPCs.LORE_ENT_6800,              1.6, 8, false, Item(Items.GREEN_CHARM_12159),    Item(Items.WILLOW_BRANCH_5933),    Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 124)),
    FIRE_TITAN_POUCH(        58, Items.FIRE_TITAN_POUCH_12802,        79,  695.2, NPCs.LORE_FIRE_TITAN_7355,             7.9, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.FIRE_TALISMAN_1442),    Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 198)),
    MOSS_TITAN_POUCH(        59, Items.MOSS_TITAN_POUCH_12804,        79,  695.2, NPCs.LORE_MOSS_TITAN_7357,             7.9, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.EARTH_TALISMAN_1440),   Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 202)),
    ICE_TITAN_POUCH(         60, Items.ICE_TITAN_POUCH_12806,         79,  695.2, NPCs.LORE_ICE_TITAN_7359,              7.9, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.AIR_TALISMAN_1438),     Item(Items.WATER_TALISMAN_1444), Item(Items.POUCH_12155), Item(Items.SPIRIT_SHARDS_12183, 198)),
    HYDRA_POUCH(             61, Items.HYDRA_POUCH_12025,             80,  140.8, NPCs.LORE_HYDRA_6811,                  1.6, 9, false, Item(Items.GREEN_CHARM_12159),    Item(Items.WATER_ORB_571),         Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 128)),
    SPIRIT_DAGANNOTH_POUCH(  62, Items.SPIRIT_DAGANNOTH_POUCH_12017,  83,  364.8, NPCs.SPIRIT_DAGANNOTH_6804,       4.1, 9, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.DAGANNOTH_HIDE_6155),   Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 1)),
    LAVA_TITAN_POUCH(        63, Items.LAVA_TITAN_POUCH_12788,        83,  730.4, NPCs.LORE_LAVA_TITAN_7341,             8.3, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.OBSIDIAN_CHARM_12168),  Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 219)),
    SWAMP_TITAN_POUCH(       64, Items.SWAMP_TITAN_POUCH_12776,       85,  373.6, NPCs.LORE_SWAMP_TITAN_7329,            4.2, 9, false, Item(Items.CRIMSON_CHARM_12160),  Item(Items.SWAMP_LIZARD_10149),    Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 150)),
    BRONZE_MINOTAUR_POUCH(   65, Items.BRONZE_MINOTAUR_POUCH_12073,   36,  316.8, NPCs.LORE_MINOTAUR_6853,        3.6, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.BRONZE_BAR_2349),          Item(Items.SPIRIT_SHARDS_12183, 102)),
    IRON_MINOTAUR_POUCH(     66, Items.IRON_MINOTAUR_POUCH_12075,     46,  404.8, NPCs.LORE_MINOTAUR_2_6855,          4.6, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.IRON_BAR_2351),            Item(Items.SPIRIT_SHARDS_12183, 125)),
    STEEL_MINOTAUR_POUCH(    67, Items.STEEL_MINOTAUR_POUCH_12077,    56,  492.8, NPCs.LORE_MINOTAUR_3_6857,         5.6, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.STEEL_BAR_2353),           Item(Items.SPIRIT_SHARDS_12183, 141)),
    MITHRIL_MINOTAUR_POUCH(  68, Items.MITHRIL_MINOTAUR_POUCH_12079,  66,  580.8, NPCs.LORE_MINOTAUR_4_6859,       6.6, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.MITHRIL_BAR_2359),         Item(Items.SPIRIT_SHARDS_12183, 152)),
    ADAMANT_MINOTAUR_POUCH(  69, Items.ADAMANT_MINOTAUR_POUCH_12081,  76,  668.8, NPCs.LORE_MINOTAUR_5_6861,       7.6, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.ADAMANTITE_BAR_2361),      Item(Items.SPIRIT_SHARDS_12183, 144)),
    RUNE_MINOTAUR_POUCH(     70, Items.RUNE_MINOTAUR_POUCH_12083,     86,  756.8, NPCs.LORE_MINOTAUR_6_6863,          8.6, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.POUCH_12155), Item(Items.RUNITE_BAR_2363),          Item(Items.SPIRIT_SHARDS_12183, 1)),
    UNICORN_STALLION_POUCH(  71, Items.UNICORN_STALLION_POUCH_12039,  88,  154.4, NPCs.LORE_UNICORN_6822,       1.8, 9, true,  Item(Items.GREEN_CHARM_12159),    Item(Items.UNICORN_HORN_237),      Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 140)),
    GEYSER_TITAN_POUCH(      72, Items.GEYSER_TITAN_POUCH_12786,      89,  783.2, NPCs.LORE_GEYSER_TITAN_7339,           8.9, 9, false, Item(Items.BLUE_CHARM_12163),     Item(Items.WATER_TALISMAN_1444),   Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 222)),
    WOLPERTINGER_POUCH(      73, Items.WOLPERTINGER_POUCH_12089,      92,  404.8, NPCs.LORE_WOLPERTINGER_6869,           4.5, 10, false,Item(Items.CRIMSON_CHARM_12160),  Item(Items.WOLF_BONES_2859),       Item(Items.RAW_RABBIT_3226),Item(Items.POUCH_12155), Item(Items.SPIRIT_SHARDS_12183, 203)),
    ABYSSAL_TITAN_POUCH(     74, true, Items.ABYSSAL_TITAN_POUCH_12796, 93, 163.2, NPCs.LORE_ABYSSAL_TITAN_7349,  1.9, 10, false,Item(Items.GREEN_CHARM_12159),    Item(Items.ABYSSAL_CHARM_12161),   Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 113)),
    IRON_TITAN_POUCH(        75, Items.IRON_TITAN_POUCH_12822,        95,  417.6, NPCs.LORE_IRON_TITAN_7375,             4.7, 10, false,Item(Items.CRIMSON_CHARM_12160),  Item(Items.IRON_PLATEBODY_1115),   Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 198)),
    PACK_YAK_POUCH(          76, Items.PACK_YAK_POUCH_12093,          96,  422.4, NPCs.LORE_PACK_YAK_6873,               4.8, 10, true, Item(Items.CRIMSON_CHARM_12160),  Item(Items.YAK_HIDE_10818),        Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 211)),
    STEEL_TITAN_POUCH(       77, Items.STEEL_TITAN_POUCH_12790,       99,  435.2, NPCs.LORE_STEEL_TITAN_7343,            4.9, 10, false,Item(Items.CRIMSON_CHARM_12160),  Item(Items.STEEL_PLATEBODY_1119),  Item(Items.POUCH_12155),    Item(Items.SPIRIT_SHARDS_12183, 178)),
    SACRED_CLAY_POUCH_1(     -1, Items.SACRED_CLAY_POUCH_CLASS_1_14422,1,  0.0,   NPCs.CLAY_FAMILIAR_CLASS_1_8240,  0.0, 1, false, Item(Items.SACRED_CLAY_CLASS_1_14182)),
    SACRED_CLAY_POUCH_2(     -1, Items.SACRED_CLAY_POUCH_CLASS_2_14424,20, 0.0,   NPCs.CLAY_FAMILIAR_CLASS_2_8242,  0.0, 3, false, Item(Items.SACRED_CLAY_CLASS_2_14184)),
    SACRED_CLAY_POUCH_3(     -1, Items.SACRED_CLAY_POUCH_CLASS_3_14426,40, 0.0,   NPCs.CLAY_FAMILIAR_CLASS_3_8244,  0.0, 5, false, Item(Items.SACRED_CLAY_CLASS_3_14186)),
    SACRED_CLAY_POUCH_4(     -1, Items.SACRED_CLAY_POUCH_CLASS_4_14428,60, 0.0,   NPCs.CLAY_FAMILIAR_CLASS_4_8246,  0.0, 7, false, Item(Items.SACRED_CLAY_CLASS_4_14188)),
    SACRED_CLAY_POUCH_5(     -1, Items.SACRED_CLAY_POUCH_CLASS_5_14430,80, 0.0,   NPCs.CLAY_FAMILIAR_CLASS_5_8248,  0.0, 9, false, Item(Items.SACRED_CLAY_CLASS_5_14190));

    val items: Array<Item> = items as Array<Item>
    var abyssal: Boolean = false

    constructor(slot: Int, abyssal: Boolean, pouchId: Int, requiredLevel: Int, createExperience: Double, npcId: Int, summonExperience: Double, summonCost: Int, peaceful: Boolean, vararg items: Item) : this(slot, pouchId, requiredLevel, createExperience, npcId, summonExperience, summonCost, peaceful, *items) {
        this.abyssal = abyssal
    }

    companion object {
        private val valuesList = values()
        private val POUCH_MAP: Map<Int, SummoningPouch> = valuesList.associateBy { it.pouchId }
        private val SLOT_MAP: Map<Int, SummoningPouch> = valuesList.filter { it.slot >= 0 }.associateBy { it.slot }

        val POUCH_IDS: IntArray = valuesList.map { it.pouchId }.toIntArray()

        @JvmStatic
        fun get(pouchId: Int): SummoningPouch? = POUCH_MAP[pouchId]

        @JvmStatic
        fun forSlot(slot: Int): SummoningPouch? = SLOT_MAP[slot]
    }
}
