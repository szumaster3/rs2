package content.global.skill.gather.mining

import content.global.skill.gather.registerVariants
import content.global.skill.gather.respawnTicks
import core.cache.def.impl.SceneryDefinition
import core.game.node.item.WeightedChanceItem
import shared.consts.Items
import shared.consts.Scenery

enum class Ore(
    val identifier: Byte,
    val level: Int,
    val experience: Double,
    val reward: Int,
    val respawn: Int,
    val successRates: MiningRates?,
    val rate: Double,
) {
    COPPER(1, 1, 17.5, Items.COPPER_ORE_436, 10, MiningRates.COPPER_ROCK_TABLE, 0.05),
    TIN(2, 1, 17.5, Items.TIN_ORE_438, 10, MiningRates.TIN_ROCK_TABLE, 0.05),
    CLAY(3, 1, 5.0, Items.CLAY_434, 6, MiningRates.CLAY_ROCK_TABLE, 0.1),
    LIMESTONE(4, 10, 26.5, Items.LIMESTONE_3211, 10, MiningRates.LIMESTONE_ROCK1, 0.2),
    BLURITE(5, 10, 17.5, Items.BLURITE_ORE_668, 80, MiningRates.BLURITE_ROCK, 0.2),
    IRON(6, 15, 35.0, Items.IRON_ORE_440, 20, MiningRates.IRON_ROCK_TABLE, 0.2),
    SILVER(7, 20, 40.0, Items.SILVER_ORE_442, 200, MiningRates.SILVER_ROCK_TABLE, 0.3),
    COAL(8, 30, 50.0, Items.COAL_453, 100, MiningRates.COAL_ROCK_TABLE, 0.4),
    GOLD(9, 40, 65.0, Items.GOLD_ORE_444, 200, MiningRates.GOLD_ROCK_TABLE, 0.6),
    MITHRIL(10, 55, 80.0, Items.MITHRIL_ORE_447, 400, MiningRates.MITHRIL_ROCK_TABLE, 0.70),
    ADAMANTITE(11, 70, 95.0, Items.ADAMANTITE_ORE_449, 800, MiningRates.ADAMANTITE_ROCK_TABLE, 0.85),
    RUNITE(12, 85, 125.0, Items.RUNITE_ORE_451, 2000, MiningRates.RUNITE_ROCK_TABLE, 0.95),
    GEM(13, 40, 65.0, Items.UNCUT_OPAL_1625, 200, MiningRates.GEM_ROCK, 0.95),
    ESSENCE(14, 1, 5.0, Items.RUNE_ESSENCE_1436, 0, MiningRates.RUNE_ESSENCE_TABLE, 0.1),
    SANDSTONE(15, 35, 30.0, Items.SANDSTONE_1KG_6971, 60, null, 0.2),
    GRANITE(16, 45, 50.0, Items.GRANITE_500G_6979, 20, null, 0.2),
    RUBIUM(17, 46, 17.5, Items.RUBIUM_12630, 100, null, 0.6),
    MAGIC_STONE(18, 20, 0.0, Items.MAGIC_STONE_4703, 180, MiningRates.MAGIC_STONE, 0.3),
    OBSIDIAN(19, 41, 40.0, Items.STONE_SLAB_13245, 200, null, 0.74),
    PUNISHMENT(20, 1, 1.0, Items.ROCK_1855, 30, MiningRates.DESERTRESCUE_ROCK, 0.05),
    DAEYALT(21, 20, 17.5, Items.DAEYALT_ORE_9632, 47, null, 0.3),
    LUNAR(22, 60, 0.0, Items.LUNAR_ORE_9076, 0, null, 0.6)
}

/**
 * Represents the mining nodes.
 * @author ceik
 */
class MiningNode private constructor(val id: Int, val emptyId: Int, val type: Ore) {
    val identifier get() = type.identifier
    val level get() = type.level
    val reward get() = type.reward
    val experience get() = type.experience
    val successRates get() = when (id) {
        Scenery.PILE_OF_ROCK_4027 -> MiningRates.LIMESTONE_ROCK3
        Scenery.PILE_OF_ROCK_4028 -> MiningRates.LIMESTONE_ROCK2
        else -> type.successRates
    }
    val respawnDuration: Int
        get() = respawnTicks(when (id) {
            Scenery.PILE_OF_ROCK_4028 -> 20
            Scenery.PILE_OF_ROCK_4029 -> 40
            else -> type.respawn
        })

    companion object {
        val GEM_ROCK_REWARD: MutableList<WeightedChanceItem> = ArrayList(20)

        init {
            GEM_ROCK_REWARD.add(WeightedChanceItem(Items.UNCUT_OPAL_1625, 1, 60))
            GEM_ROCK_REWARD.add(WeightedChanceItem(Items.UNCUT_JADE_1627, 1, 30))
            GEM_ROCK_REWARD.add(WeightedChanceItem(Items.UNCUT_RED_TOPAZ_1629, 1, 15))
            GEM_ROCK_REWARD.add(WeightedChanceItem(Items.UNCUT_SAPPHIRE_1623, 1, 9))
            GEM_ROCK_REWARD.add(WeightedChanceItem(Items.UNCUT_EMERALD_1621, 1, 5))
            GEM_ROCK_REWARD.add(WeightedChanceItem(Items.UNCUT_RUBY_1619, 1, 5))
            GEM_ROCK_REWARD.add(WeightedChanceItem(Items.UNCUT_DIAMOND_1617, 1, 4))
        }

        private val nodes = HashMap<Int, MiningNode>()
        private val depleted = hashSetOf(Scenery.ROCKS_452, Scenery.ROCKS_453)

        private fun register(type: Ore, vararg variants: Pair<Int, Int>) {
            for ((id, empty) in variants) {
                nodes[id] = MiningNode(id, empty, type)
                if (empty > 0) depleted.add(empty)
            }
        }

        init {
            register(Ore.COPPER, Scenery.ROCKS_2091 to Scenery.ROCKS_451, Scenery.MINERAL_VEIN_4976 to Scenery.MINERAL_VEIN_4994, Scenery.MINERAL_VEIN_4977 to Scenery.MINERAL_VEIN_4995, Scenery.MINERAL_VEIN_4978 to Scenery.MINERAL_VEIN_4996, Scenery.ROCKS_9708 to Scenery.ROCKS_9723, Scenery.ROCKS_9709 to Scenery.ROCKS_9724, Scenery.ROCKS_9710 to Scenery.ROCKS_9725, Scenery.ROCKS_11936 to Scenery.ROCKS_11552, Scenery.ROCKS_11937 to Scenery.ROCKS_11553, Scenery.ROCKS_11938 to Scenery.ROCKS_11554, Scenery.ROCKS_11960 to Scenery.ROCKS_11555, Scenery.ROCKS_11961 to Scenery.ROCKS_11556, Scenery.ROCKS_11962 to Scenery.ROCKS_11557, Scenery.ROCKS_14906 to Scenery.ROCKS_14892, Scenery.ROCKS_14907 to Scenery.ROCKS_14893, Scenery.ROCKS_18991 to Scenery.ROCKS_19003, Scenery.ROCKS_18992 to Scenery.ROCKS_19004, Scenery.ROCKS_18993 to Scenery.ROCKS_19005, Scenery.ROCKS_19006 to Scenery.ROCKS_18952, Scenery.ROCKS_19007 to Scenery.ROCKS_18953, Scenery.ROCKS_19008 to Scenery.ROCKS_18954, Scenery.ROCKS_21284 to Scenery.ROCKS_21296, Scenery.ROCKS_21285 to Scenery.ROCKS_21297, Scenery.ROCKS_21286 to Scenery.ROCKS_21298, Scenery.ROCKS_29230 to Scenery.ROCKS_29218, Scenery.ROCKS_29231 to Scenery.ROCKS_29219, Scenery.ROCKS_29232 to Scenery.ROCKS_29220, Scenery.ROCKS_31080 to Scenery.ROCKS_37639, Scenery.ROCKS_31081 to Scenery.ROCKS_37639, Scenery.ROCKS_31082 to Scenery.ROCKS_37639, Scenery.ROCKS_37637 to Scenery.ROCKS_37648, Scenery.ROCKS_37645 to Scenery.ROCKS_31059, Scenery.ROCKS_37646 to Scenery.ROCKS_31060, Scenery.ROCKS_37647 to Scenery.ROCKS_31061, Scenery.ROCKS_37686 to Scenery.ROCKS_37700, Scenery.ROCKS_37687 to Scenery.ROCKS_37701, Scenery.ROCKS_37688 to Scenery.ROCKS_37702, Scenery.ROCKS_2090 to Scenery.ROCKS_450, Scenery.RUBBLE_12746 to Scenery.ROCKS_450, Scenery.ORE_VEIN_20448 to Scenery.ORE_VEIN_20445, Scenery.ORE_VEIN_20451 to Scenery.ORE_VEIN_20445, Scenery.ORE_VEIN_20446 to Scenery.ORE_VEIN_20443, Scenery.ORE_VEIN_20447 to Scenery.ORE_VEIN_20444, Scenery.ORE_VEIN_20408 to Scenery.ORE_VEIN_20407, Scenery.ROCKS_3042 to Scenery.ROCKS_11552)
            register(Ore.TIN, Scenery.ROCKS_2094 to Scenery.ROCKS_450, Scenery.ROCKS_2095 to Scenery.ROCKS_451, Scenery.MINERAL_VEIN_4979 to Scenery.MINERAL_VEIN_4994, Scenery.MINERAL_VEIN_4980 to Scenery.MINERAL_VEIN_4995, Scenery.MINERAL_VEIN_4981 to Scenery.MINERAL_VEIN_4996, Scenery.ROCKS_9737 to Scenery.ROCKS_37700, Scenery.ROCKS_11165 to Scenery.ROCKS_37701, Scenery.ROCKS_11933 to Scenery.ROCKS_11552, Scenery.ROCKS_11934 to Scenery.ROCKS_11553, Scenery.ROCKS_11935 to Scenery.ROCKS_11554, Scenery.ROCKS_11957 to Scenery.ROCKS_11555, Scenery.ROCKS_11958 to Scenery.ROCKS_11556, Scenery.ROCKS_11959 to Scenery.ROCKS_11557, Scenery.ROCKS_14902 to Scenery.ROCKS_14892, Scenery.ROCKS_14903 to Scenery.ROCKS_14893, Scenery.ROCKS_18994 to Scenery.ROCKS_19003, Scenery.ROCKS_18995 to Scenery.ROCKS_19004, Scenery.ROCKS_18996 to Scenery.ROCKS_19005, Scenery.ROCKS_19024 to Scenery.ROCKS_18952, Scenery.ROCKS_19025 to Scenery.ROCKS_18953, Scenery.ROCKS_19026 to Scenery.ROCKS_18954, Scenery.ROCKS_21293 to Scenery.ROCKS_21296, Scenery.ROCKS_21294 to Scenery.ROCKS_21297, Scenery.ROCKS_21295 to Scenery.ROCKS_21298, Scenery.ROCKS_29227 to Scenery.ROCKS_29218, Scenery.ROCKS_29228 to Scenery.ROCKS_29219, Scenery.ROCKS_29229 to Scenery.ROCKS_29220, Scenery.ROCKS_31077 to Scenery.ROCKS_37639, Scenery.ROCKS_31078 to Scenery.ROCKS_37639, Scenery.ROCKS_31079 to Scenery.ROCKS_37639, Scenery.ROCKS_37638 to Scenery.ROCKS_37648, Scenery.ROCKS_37642 to Scenery.ROCKS_31059, Scenery.ROCKS_37643 to Scenery.ROCKS_31060, Scenery.ROCKS_37644 to Scenery.ROCKS_31061, Scenery.ROCKS_37685 to Scenery.ROCKS_37702, Scenery.ROCKS_3043 to Scenery.ROCKS_11552)
            register(Ore.CLAY, Scenery.ROCKS_10577 to Scenery.ROCKS_10580, Scenery.ROCKS_10578 to Scenery.ROCKS_10581, Scenery.ROCKS_10579 to Scenery.ROCKS_10582, Scenery.ROCKS_2109 to Scenery.ROCKS_451, Scenery.ROCKS_2108 to Scenery.ROCKS_450, Scenery.ROCKS_9712 to Scenery.ROCKS_9724, Scenery.ROCKS_9713 to Scenery.ROCKS_9725, Scenery.ROCKS_9711 to Scenery.ROCKS_9723, Scenery.ROCKS_10949 to Scenery.ROCKS_10945, Scenery.ROCKS_11190 to Scenery.ROCKS_21297, Scenery.ROCKS_11191 to Scenery.ROCKS_21298, Scenery.ROCKS_11189 to Scenery.ROCKS_21296, Scenery.MINERAL_VEIN_12942 to Scenery.MINERAL_VEIN_4995, Scenery.MINERAL_VEIN_12943 to Scenery.MINERAL_VEIN_4996, Scenery.MINERAL_VEIN_12941 to Scenery.MINERAL_VEIN_4994, Scenery.ROCKS_14904 to Scenery.ROCKS_14894, Scenery.ROCKS_14905 to Scenery.ROCKS_14895, Scenery.ROCKS_15505 to Scenery.ROCKS_11557, Scenery.ROCKS_15504 to Scenery.ROCKS_11556, Scenery.ROCKS_15503 to Scenery.ROCKS_11555, Scenery.ORE_VEIN_20449 to Scenery.ORE_VEIN_20443, Scenery.ORE_VEIN_20450 to Scenery.ORE_VEIN_20444, Scenery.ORE_VEIN_20409 to Scenery.ORE_VEIN_20407, Scenery.ROCKS_32429 to Scenery.ROCKS_33400, Scenery.ROCKS_32430 to Scenery.ROCKS_33401, Scenery.ROCKS_32431 to Scenery.ROCKS_33402, Scenery.ROCKS_31062 to Scenery.ROCKS_37639, Scenery.ROCKS_31063 to Scenery.ROCKS_37649, Scenery.ROCKS_31064 to Scenery.ROCKS_37650)
            register(Ore.LIMESTONE, Scenery.PILE_OF_ROCK_4027 to Scenery.PILE_OF_ROCK_4028, Scenery.PILE_OF_ROCK_4028 to Scenery.PILE_OF_ROCK_4029, Scenery.PILE_OF_ROCK_4029 to Scenery.PILE_OF_ROCK_4030)
            register(Ore.BLURITE, Scenery.ROCKS_33220 to Scenery.ROCKS_33222, Scenery.ROCKS_33221 to Scenery.ROCKS_33223)
            register(Ore.IRON, Scenery.ROCKS_2093 to Scenery.ROCKS_451, Scenery.ROCKS_6943 to Scenery.ROCKS_6947, Scenery.ROCKS_6944 to Scenery.ROCKS_6948, Scenery.ROCKS_9717 to Scenery.ROCKS_9723, Scenery.ROCKS_9718 to Scenery.ROCKS_9724, Scenery.ROCKS_9719 to Scenery.ROCKS_9725, Scenery.ROCKS_11954 to Scenery.ROCKS_11555, Scenery.ROCKS_11955 to Scenery.ROCKS_11556, Scenery.ROCKS_11956 to Scenery.ROCKS_11557, Scenery.ROCKS_14856 to Scenery.ROCKS_14832, Scenery.ROCKS_14857 to Scenery.ROCKS_14833, Scenery.ROCKS_14858 to Scenery.ROCKS_14834, Scenery.ROCKS_14900 to Scenery.ROCKS_14894, Scenery.ROCKS_14901 to Scenery.ROCKS_14895, Scenery.ROCKS_14913 to Scenery.ROCKS_14892, Scenery.ROCKS_14914 to Scenery.ROCKS_14893, Scenery.ROCKS_19000 to Scenery.ROCKS_19003, Scenery.ROCKS_19001 to Scenery.ROCKS_19004, Scenery.ROCKS_19002 to Scenery.ROCKS_19005, Scenery.ROCKS_21281 to Scenery.ROCKS_21296, Scenery.ROCKS_21282 to Scenery.ROCKS_21297, Scenery.ROCKS_21283 to Scenery.ROCKS_21298, Scenery.ROCKS_29221 to Scenery.ROCKS_29218, Scenery.ROCKS_29222 to Scenery.ROCKS_29219, Scenery.ROCKS_29223 to Scenery.ROCKS_29220, Scenery.ROCKS_31071 to Scenery.ROCKS_31059, Scenery.ROCKS_31072 to Scenery.ROCKS_31060, Scenery.ROCKS_31073 to Scenery.ROCKS_31061, Scenery.ROCKS_32441 to Scenery.ROCKS_33400, Scenery.ROCKS_32442 to Scenery.ROCKS_33401, Scenery.ROCKS_32443 to Scenery.ROCKS_33402, Scenery.ROCKS_32451 to Scenery.ROCKS_32447, Scenery.ROCKS_32452 to Scenery.ROCKS_32448, Scenery.ROCKS_37307 to Scenery.ROCKS_11552, Scenery.ROCKS_37308 to Scenery.ROCKS_11553, Scenery.ROCKS_37309 to Scenery.ROCKS_11554, Scenery.ROCKS_2092 to Scenery.ROCKS_450, Scenery.MINERAL_VEIN_4982 to Scenery.MINERAL_VEIN_4994, Scenery.MINERAL_VEIN_4983 to Scenery.MINERAL_VEIN_4995, Scenery.MINERAL_VEIN_4984 to Scenery.MINERAL_VEIN_4996, Scenery.ORE_VEIN_20423 to Scenery.ORE_VEIN_20444, Scenery.ORE_VEIN_20422 to Scenery.ORE_VEIN_20443, Scenery.ORE_VEIN_20425 to Scenery.ORE_VEIN_20407, Scenery.ORE_VEIN_20424 to Scenery.ORE_VEIN_20445)
            register(Ore.SILVER, Scenery.ROCKS_2101 to Scenery.ROCKS_451, Scenery.ROCKS_6945 to Scenery.ROCKS_6947, Scenery.ROCKS_6946 to Scenery.ROCKS_6948, Scenery.ROCKS_9714 to Scenery.ROCKS_9723, Scenery.ROCKS_9715 to Scenery.ROCKS_9724, Scenery.ROCKS_9716 to Scenery.ROCKS_9725, Scenery.ROCKS_11186 to Scenery.ROCKS_37700, Scenery.ROCKS_11187 to Scenery.ROCKS_37701, Scenery.ROCKS_11188 to Scenery.ROCKS_37702, Scenery.ROCKS_11948 to Scenery.ROCKS_11555, Scenery.ROCKS_11949 to Scenery.ROCKS_11556, Scenery.ROCKS_11950 to Scenery.ROCKS_11557, Scenery.ROCKS_16998 to Scenery.ROCKS_17007, Scenery.ROCKS_16999 to Scenery.ROCKS_17008, Scenery.ROCKS_17000 to Scenery.ROCKS_17009, Scenery.ROCKS_17385 to Scenery.ROCKS_9724, Scenery.ROCKS_17386 to Scenery.ROCKS_9724, Scenery.ROCKS_17387 to Scenery.ROCKS_9724, Scenery.ROCKS_29224 to Scenery.ROCKS_29218, Scenery.ROCKS_29225 to Scenery.ROCKS_29219, Scenery.ROCKS_29226 to Scenery.ROCKS_29220, Scenery.ROCKS_31074 to Scenery.ROCKS_31059, Scenery.ROCKS_31075 to Scenery.ROCKS_31060, Scenery.ROCKS_31076 to Scenery.ROCKS_31061, Scenery.ROCKS_32444 to Scenery.ROCKS_33400, Scenery.ROCKS_32445 to Scenery.ROCKS_33401, Scenery.ROCKS_32446 to Scenery.ROCKS_33402, Scenery.ROCKS_37305 to Scenery.ROCKS_11553, Scenery.ROCKS_37304 to Scenery.ROCKS_11552, Scenery.ROCKS_37306 to Scenery.ROCKS_11554, Scenery.ROCKS_37670 to Scenery.ROCKS_11552, Scenery.ROCKS_2100 to Scenery.ROCKS_450, Scenery.ROCKS_15579 to Scenery.ROCKS_14832, Scenery.ROCKS_15580 to Scenery.ROCKS_14833, Scenery.ROCKS_15581 to Scenery.ROCKS_14834)
            register(Ore.COAL, Scenery.ROCKS_2097 to Scenery.ROCKS_451, Scenery.ROCKS_10948 to Scenery.ROCKS_10944, Scenery.ROCKS_11930 to Scenery.ROCKS_11552, Scenery.ROCKS_11931 to Scenery.ROCKS_11553, Scenery.ROCKS_11932 to Scenery.ROCKS_11554, Scenery.ROCKS_11963 to Scenery.ROCKS_11555, Scenery.ROCKS_11964 to Scenery.ROCKS_11556, Scenery.ROCKS_11965 to Scenery.ROCKS_11557, Scenery.ROCKS_14850 to Scenery.ROCKS_14832, Scenery.ROCKS_14851 to Scenery.ROCKS_14833, Scenery.ROCKS_14852 to Scenery.ROCKS_14834, Scenery.ROCKS_15246 to Scenery.ROCKS_15249, Scenery.ROCKS_15247 to Scenery.ROCKS_15250, Scenery.ROCKS_15248 to Scenery.ROCKS_15251, Scenery.ROCKS_18997 to Scenery.ROCKS_19003, Scenery.ROCKS_18998 to Scenery.ROCKS_19004, Scenery.ROCKS_18999 to Scenery.ROCKS_19005, Scenery.ROCKS_21287 to Scenery.ROCKS_21296, Scenery.ROCKS_21288 to Scenery.ROCKS_21297, Scenery.ROCKS_21289 to Scenery.ROCKS_21298, Scenery.ROCKS_29215 to Scenery.ROCKS_29218, Scenery.ROCKS_29216 to Scenery.ROCKS_29219, Scenery.ROCKS_29217 to Scenery.ROCKS_29220, Scenery.ROCKS_31068 to Scenery.ROCKS_31059, Scenery.ROCKS_31069 to Scenery.ROCKS_31060, Scenery.ROCKS_31070 to Scenery.ROCKS_31061, Scenery.ROCKS_32426 to Scenery.ROCKS_33400, Scenery.ROCKS_32427 to Scenery.ROCKS_33401, Scenery.ROCKS_32428 to Scenery.ROCKS_33402, Scenery.ROCKS_32449 to Scenery.ROCKS_32447, Scenery.ROCKS_32450 to Scenery.ROCKS_32448, Scenery.ROCKS_37697 to Scenery.ROCKS_37700, Scenery.ROCKS_37698 to Scenery.ROCKS_37701, Scenery.ROCKS_37699 to Scenery.ROCKS_37702, Scenery.ROCKS_2096 to Scenery.ROCKS_450, Scenery.MINERAL_VEIN_4985 to Scenery.MINERAL_VEIN_4994, Scenery.MINERAL_VEIN_4986 to Scenery.MINERAL_VEIN_4995, Scenery.MINERAL_VEIN_4987 to Scenery.MINERAL_VEIN_4996, Scenery.ROCKS_4676 to Scenery.ROCKS_450, Scenery.ORE_VEIN_20410 to Scenery.ORE_VEIN_20443, Scenery.ORE_VEIN_20411 to Scenery.ORE_VEIN_20444, Scenery.ORE_VEIN_20412 to Scenery.ORE_VEIN_20445, Scenery.ORE_VEIN_20413 to Scenery.ORE_VEIN_20407, Scenery.ROCKS_31168 to Scenery.ROCKS_14833, Scenery.ROCKS_31169 to Scenery.ROCKS_14834, Scenery.ROCKS_31167 to Scenery.ROCKS_14832)
            register(Ore.GOLD, Scenery.ROCKS_10574 to Scenery.ROCKS_19003, Scenery.ROCKS_10575 to Scenery.ROCKS_19004, Scenery.ROCKS_10576 to Scenery.ROCKS_19005, Scenery.ROCKS_45067 to Scenery.ROCKS_29218, Scenery.ROCKS_45068 to Scenery.ROCKS_29220, Scenery.ROCKS_2099 to Scenery.ROCKS_451, Scenery.ROCKS_2609 to Scenery.ROCKS_21296, Scenery.ROCKS_2610 to Scenery.ROCKS_21297, Scenery.ROCKS_2611 to Scenery.ROCKS_21298, Scenery.ROCKS_9720 to Scenery.ROCKS_9723, Scenery.ROCKS_9721 to Scenery.ROCKS_9724, Scenery.ROCKS_9722 to Scenery.ROCKS_9725, Scenery.ROCKS_11183 to Scenery.ROCKS_37700, Scenery.ROCKS_11184 to Scenery.ROCKS_37701, Scenery.ROCKS_11185 to Scenery.ROCKS_37702, Scenery.ROCKS_11951 to Scenery.ROCKS_11555, Scenery.ROCKS_11952 to Scenery.ROCKS_11556, Scenery.ROCKS_11953 to Scenery.ROCKS_11557, Scenery.ROCKS_17001 to Scenery.ROCKS_17007, Scenery.ROCKS_17002 to Scenery.ROCKS_17008, Scenery.ROCKS_17003 to Scenery.ROCKS_17009, Scenery.ROCKS_31065 to Scenery.ROCKS_31059, Scenery.ROCKS_31066 to Scenery.ROCKS_31060, Scenery.ROCKS_31067 to Scenery.ROCKS_31061, Scenery.ROCKS_32432 to Scenery.ROCKS_33400, Scenery.ROCKS_32433 to Scenery.ROCKS_33401, Scenery.ROCKS_32434 to Scenery.ROCKS_33402, Scenery.ROCKS_37310 to Scenery.ROCKS_11552, Scenery.ROCKS_37312 to Scenery.ROCKS_11554, Scenery.ROCKS_2098 to Scenery.ROCKS_450, Scenery.ROCKS_15578 to Scenery.ROCKS_14834, Scenery.ROCKS_15577 to Scenery.ROCKS_14833, Scenery.ROCKS_15576 to Scenery.ROCKS_14832, Scenery.ROCKS_21291 to Scenery.ROCKS_21297, Scenery.ROCKS_21290 to Scenery.ROCKS_21296, Scenery.ROCKS_21292 to Scenery.ROCKS_21298, Scenery.ROCKS_37471 to Scenery.ROCKS_15249, Scenery.ROCKS_37473 to Scenery.ROCKS_15251, Scenery.ROCKS_37472 to Scenery.ROCKS_15250)
            register(Ore.MITHRIL, Scenery.ROCKS_2103 to Scenery.ROCKS_451, Scenery.ROCKS_2102 to Scenery.ROCKS_450, Scenery.MINERAL_VEIN_4988 to Scenery.MINERAL_VEIN_4994, Scenery.MINERAL_VEIN_4989 to Scenery.MINERAL_VEIN_4995, Scenery.MINERAL_VEIN_4990 to Scenery.MINERAL_VEIN_4996, Scenery.ROCKS_11942 to Scenery.ROCKS_11552, Scenery.ROCKS_11943 to Scenery.ROCKS_11553, Scenery.ROCKS_11944 to Scenery.ROCKS_11554, Scenery.ROCKS_11945 to Scenery.ROCKS_11555, Scenery.ROCKS_11946 to Scenery.ROCKS_11556, Scenery.ROCKS_11947 to Scenery.ROCKS_11557, Scenery.ROCKS_14853 to Scenery.ROCKS_14832, Scenery.ROCKS_14854 to Scenery.ROCKS_14833, Scenery.ROCKS_14855 to Scenery.ROCKS_14834, Scenery.ROCKS_19012 to Scenery.ROCKS_18952, Scenery.ROCKS_19013 to Scenery.ROCKS_18953, Scenery.ROCKS_19014 to Scenery.ROCKS_18954, Scenery.ROCKS_21278 to Scenery.ROCKS_21296, Scenery.ROCKS_21279 to Scenery.ROCKS_21297, Scenery.ROCKS_21280 to Scenery.ROCKS_21298, Scenery.ROCKS_25369 to Scenery.ROCKS_10586, Scenery.ROCKS_25368 to Scenery.ROCKS_10585, Scenery.ROCKS_25370 to Scenery.ROCKS_10587, Scenery.ROCKS_29236 to Scenery.ROCKS_29218, Scenery.ROCKS_29237 to Scenery.ROCKS_29219, Scenery.ROCKS_29238 to Scenery.ROCKS_29220, Scenery.ROCKS_31086 to Scenery.ROCKS_31059, Scenery.ROCKS_31087 to Scenery.ROCKS_31060, Scenery.ROCKS_31088 to Scenery.ROCKS_31061, Scenery.ROCKS_31170 to Scenery.ROCKS_14832, Scenery.ROCKS_31171 to Scenery.ROCKS_14833, Scenery.ROCKS_31172 to Scenery.ROCKS_14834, Scenery.ROCKS_32438 to Scenery.ROCKS_33400, Scenery.ROCKS_32439 to Scenery.ROCKS_33401, Scenery.ROCKS_32440 to Scenery.ROCKS_33402, Scenery.ROCKS_37692 to Scenery.ROCKS_37700, Scenery.ROCKS_37693 to Scenery.ROCKS_37701, Scenery.ROCKS_37694 to Scenery.ROCKS_37702, Scenery.RUNE_ESSENCE_16687 to Scenery.ROCKS_450, Scenery.ORE_VEIN_20421 to Scenery.ORE_VEIN_20407, Scenery.ORE_VEIN_20420 to Scenery.ORE_VEIN_20445, Scenery.ORE_VEIN_20419 to Scenery.ORE_VEIN_20444, Scenery.ORE_VEIN_20418 to Scenery.ORE_VEIN_20443)
            register(Ore.ADAMANTITE, Scenery.ROCKS_2104 to Scenery.ROCKS_450, Scenery.ROCKS_2105 to Scenery.ROCKS_451, Scenery.MINERAL_VEIN_4991 to Scenery.MINERAL_VEIN_4994, Scenery.MINERAL_VEIN_4992 to Scenery.MINERAL_VEIN_4995, Scenery.MINERAL_VEIN_4993 to Scenery.MINERAL_VEIN_4996, Scenery.ROCKS_11941 to Scenery.ROCKS_11554, Scenery.ROCKS_11940 to Scenery.ROCKS_11553, Scenery.ROCKS_11939 to Scenery.ROCKS_11552, Scenery.ROCKS_14862 to Scenery.ROCKS_14832, Scenery.ROCKS_14863 to Scenery.ROCKS_14833, Scenery.ROCKS_14864 to Scenery.ROCKS_14834, Scenery.ROCKS_19018 to Scenery.ROCKS_18952, Scenery.ROCKS_19019 to Scenery.ROCKS_18953, Scenery.ROCKS_19020 to Scenery.ROCKS_18954, Scenery.ROCKS_21275 to Scenery.ROCKS_21296, Scenery.ROCKS_21276 to Scenery.ROCKS_21297, Scenery.ROCKS_21277 to Scenery.ROCKS_21298, Scenery.ROCKS_29233 to Scenery.ROCKS_29218, Scenery.ROCKS_29234 to Scenery.ROCKS_29219, Scenery.ROCKS_29235 to Scenery.ROCKS_29220, Scenery.ROCKS_31083 to Scenery.ROCKS_31059, Scenery.ROCKS_31084 to Scenery.ROCKS_31060, Scenery.ROCKS_31085 to Scenery.ROCKS_31061, Scenery.ROCKS_32435 to Scenery.ROCKS_33400, Scenery.ROCKS_32436 to Scenery.ROCKS_33401, Scenery.ROCKS_32437 to Scenery.ROCKS_33402, Scenery.ROCKS_37689 to Scenery.ROCKS_37700, Scenery.ROCKS_37690 to Scenery.ROCKS_37701, Scenery.ROCKS_37691 to Scenery.ROCKS_37702, Scenery.ORE_VEIN_20417 to Scenery.ORE_VEIN_20407, Scenery.ORE_VEIN_20416 to Scenery.ORE_VEIN_20445, Scenery.ORE_VEIN_20414 to Scenery.ORE_VEIN_20443, Scenery.ORE_VEIN_20415 to Scenery.ORE_VEIN_20444, Scenery.ROCKS_31173 to Scenery.ROCKS_14832, Scenery.ROCKS_31174 to Scenery.ROCKS_14833, Scenery.ROCKS_31175 to Scenery.ROCKS_14834, Scenery.ROCKS_37468 to Scenery.ROCKS_15249, Scenery.ROCKS_37469 to Scenery.ROCKS_15250, Scenery.ROCKS_37470 to Scenery.ROCKS_15251)
            register(Ore.RUNITE, Scenery.ROCKS_45069 to Scenery.ROCKS_29218, Scenery.ROCKS_45070 to Scenery.ROCKS_29220, Scenery.ROCKS_2106 to Scenery.ROCKS_450, Scenery.ROCKS_2107 to Scenery.ROCKS_451, Scenery.ROCKS_14859 to Scenery.ROCKS_14832, Scenery.ROCKS_14860 to Scenery.ROCKS_14833, Scenery.ROCKS_14861 to Scenery.ROCKS_14834, Scenery.ROCKS_33078 to Scenery.ROCKS_33400, Scenery.ROCKS_33079 to Scenery.ROCKS_33401, Scenery.ROCKS_37208 to Scenery.ROCKS_37700, Scenery.ROCKS_37465 to Scenery.ROCKS_15249, Scenery.ROCKS_37466 to Scenery.ROCKS_15250, Scenery.ROCKS_37467 to Scenery.ROCKS_15251, Scenery.ROCKS_37695 to Scenery.ROCKS_37701, Scenery.ROCKS_37696 to Scenery.ROCKS_37702)
            register(Ore.GEM, Scenery.GEM_ROCK_9030 to Scenery.LIGHT_JUNGLE_9010, Scenery.GEM_ROCK_9031 to Scenery.MEDIUM_JUNGLE_9015, Scenery.GEM_ROCK_9032 to Scenery.DENSE_JUNGLE_9020, Scenery.ROCKS_11179 to Scenery.ROCKS_6947, Scenery.ROCKS_11180 to Scenery.ROCKS_6948, Scenery.ROCKS_11181 to Scenery.ROCKS_11193, Scenery.ROCKS_11194 to Scenery.ROCKS_11365, Scenery.ROCKS_11195 to Scenery.ROCKS_11366, Scenery.ROCKS_11364 to Scenery.ROCKS_11367, Scenery.ROCKS_17004 to Scenery.ROCKS_17007, Scenery.ROCKS_17005 to Scenery.ROCKS_17008, Scenery.ROCKS_17006 to Scenery.ROCKS_17009)
            register(Ore.ESSENCE, Scenery.RUNE_ESSENCE_2491 to -1, Scenery.ROCK_16684 to -1)
            register(Ore.SANDSTONE, Scenery.ROCKS_10946 to Scenery.ROCKS_10944)
            register(Ore.GRANITE, Scenery.ROCKS_10947 to Scenery.ROCKS_10945)
            register(Ore.RUBIUM, Scenery.RUBIUM_29746 to Scenery.WALL_29747)
            register(Ore.MAGIC_STONE, Scenery.ROCKS_6669 to Scenery.ROCKS_21296, Scenery.ROCKS_6671 to Scenery.ROCKS_21298, Scenery.ROCKS_6670 to Scenery.ROCKS_21297)
            register(Ore.PUNISHMENT, Scenery.ROCKS_2704 to Scenery.ROCKS_450)
            register(Ore.DAEYALT, Scenery.DAEYALT_ROCKS_17962 to Scenery.DAEYALT_ROCKS_17963, Scenery.DAEYALT_ROCKS_17963 to Scenery.DAEYALT_ROCKS_17964, Scenery.DAEYALT_ROCKS_17964 to Scenery.DAEYALT_ROCKS_17965)
            register(Ore.LUNAR, Scenery.STALAGMITES_16679 to -1, Scenery.STALAGMITE_16680 to -1)
            register(Ore.OBSIDIAN, Scenery.OBSIDIAN_WALL_9376 to Scenery.OBSIDIAN_WALL_31229, Scenery.OBSIDIAN_WALL_31229 to Scenery.OBSIDIAN_WALL_31230, Scenery.OBSIDIAN_WALL_31230 to Scenery.OBSIDIAN_WALL_9376)
        }

        val mineIds: IntArray by lazy {
            registerVariants(
                nodes,
                depleted,
                "mine",
                template = { if (it.type in Ore.COPPER..Ore.RUNITE) it.type to it.emptyId else null },
                create = ::MiningNode
            )
            val empty = depleted.filter { it !in nodes && SceneryDefinition.getDefinitions()[it]?.hasAction("mine") == true }
            (nodes.keys + empty).toIntArray()
        }

        fun forId(id: Int): MiningNode? = nodes[id]
        fun isEmpty(id: Int): Boolean = id in depleted && id !in nodes

        val LIMESTONE_0 get() = nodes.getValue(Scenery.PILE_OF_ROCK_4027)
        val LIMESTONE_2 get() = nodes.getValue(Scenery.PILE_OF_ROCK_4029)
    }
}
