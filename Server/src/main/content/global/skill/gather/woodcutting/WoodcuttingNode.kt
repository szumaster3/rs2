package content.global.skill.gather.woodcutting

import content.global.skill.gather.registerVariants
import content.global.skill.gather.respawnTicks
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.Scenery

enum class Tree(
    val identifier: Byte,
    val level: Int,
    val experience: Double,
    val reward: Int,
    val respawn: Int,
    val successRates: WoodcuttingRates?,
    val baseLow: Double = 2.0,
    val baseHigh: Double = 6.0,
    val tierModLow: Double = 1.0,
    val tierModHigh: Double = 3.0,
) {
    NORMAL(1, 1, 25.0, Items.LOGS_1511, 0, WoodcuttingRates.NORMAL, 64.0, 200.0, 32.0, 100.0),
    DEAD(2, 1, 25.0, Items.LOGS_1511, 0, WoodcuttingRates.NORMAL, 64.0, 200.0, 32.0, 100.0),
    EVERGREEN(3, 1, 25.0, Items.LOGS_1511, 0, WoodcuttingRates.NORMAL, 64.0, 200.0, 32.0, 100.0),
    JUNGLE_TREE(4, 1, 100.0, Items.LOGS_1511, 4, null, 64.0, 200.0, 32.0, 100.0),
    JUNGLE_BUSH(5, 1, 100.0, Items.LOGS_1511, 100, null, 64.0, 200.0, 32.0, 100.0),
    ACHEY(6, 1, 25.0, Items.ACHEY_TREE_LOGS_2862, 0, WoodcuttingRates.ACHEY, 64.0, 200.0, 32.0, 100.0),
    OAK(7, 15, 37.5, Items.OAK_LOGS_1521, 30, WoodcuttingRates.OAK, 32.0, 100.0, 16.0, 50.0),
    WILLOW(8, 30, 67.5, Items.WILLOW_LOGS_1519, 30, WoodcuttingRates.WILLOW, 16.0, 50.0, 8.0, 25.0),
    TEAK(9, 35, 85.0, Items.TEAK_LOGS_6333, 60, WoodcuttingRates.TEAK, 15.0, 46.0, 8.0, 23.5),
    MAPLE(10, 45, 100.0, Items.MAPLE_LOGS_1517, 120, WoodcuttingRates.MAPLE, 8.0, 25.0, 4.0, 12.5),
    HOLLOW(11, 45, 82.5, Items.BARK_3239, 86, WoodcuttingRates.HOLLOW, 18.0, 26.0, 10.0, 14.0),
    MAHOGANY(12, 50, 125.0, Items.MAHOGANY_LOGS_6332, 115, WoodcuttingRates.MAHOGANY, 8.0, 25.0, 4.0, 12.5),
    ARCTIC_PINE(13, 54, 140.2, Items.ARCTIC_PINE_LOGS_10810, 130, WoodcuttingRates.ARCTIC_PINE, 6.0, 30.0, 3.0, 13.5),
    EUCALYPTUS(14, 58, 165.0, Items.EUCALYPTUS_LOGS_12581, 140, WoodcuttingRates.EUCALYPTUS),
    YEW(15, 60, 175.0, Items.YEW_LOGS_1515, 200, WoodcuttingRates.YEW, 4.0, 12.5, 2.0, 6.25),
    MAGIC(16, 75, 250.0, Items.MAGIC_LOGS_1513, 400, WoodcuttingRates.MAGIC, 2.0, 6.0, 1.0, 3.0),
    CURSED_MAGIC(17, 82, 275.0, Items.MAGIC_LOGS_1513, 317, null),
    DRAMEN(18, 36, 25.0, Items.DRAMEN_BRANCH_771, 0, null, 255.0, 255.0, 0.0, 0.0),
    FARM_OAK(19, 15, 37.5, Items.OAK_LOGS_1521, 30, WoodcuttingRates.OAK, 32.0, 100.0, 16.0, 50.0),
    FARM_WILLOW(20, 30, 67.5, Items.WILLOW_LOGS_1519, 30, WoodcuttingRates.WILLOW, 16.0, 50.0, 8.0, 25.0),
    FARM_MAPLE(21, 45, 100.0, Items.MAPLE_LOGS_1517, 120, WoodcuttingRates.MAPLE, 8.0, 25.0, 4.0, 12.5),
    FARM_YEW(22, 60, 175.0, Items.YEW_LOGS_1515, 200, WoodcuttingRates.YEW, 4.0, 12.5, 2.0, 6.25),
    FARM_MAGIC(23, 75, 250.0, Items.MAGIC_LOGS_1513, 400, WoodcuttingRates.MAGIC, 2.0, 6.0, 1.0, 3.0),
    WINDSWEPT(24, 50, 1.0, Items.WINDSWEPT_LOGS_11035, 100, null),
    SWAYING(30, 40, 1.0, Items.BRANCH_3692, 0, null),
    LIGHT_JUNGLE(31, 10, 32.0, Items.THATCH_SPAR_LIGHT_6281, 317, null, 0.0, 9.5, 0.065, 0.25),
    MEDIUM_JUNGLE(32, 20, 55.0, Items.THATCH_SPAR_MED_6283, 317, null, 0.0, 8.0, 0.065, 0.25),
    DENSE_JUNGLE(33, 35, 80.0, Items.THATCH_SPAR_DENSE_6285, 317, null, 0.0, 6.0, 0.06, 0.25),
    IVY(34, 68, 332.5, 0, 60, WoodcuttingRates.IVY),
    DREAM(35, 55, 0.0, Items.DREAM_LOG_9067, 60, WoodcuttingRates.NORMAL),
    ROOTS(36, 1, 0.0, 0, 100, null),
    VINES(37, 10, 0.0, 0, 0, null),
    BURNT(38, 1, 25.0, Items.CHARCOAL_973, 0, WoodcuttingRates.BURNT)
}

/**
 * Represents the woodcutting node.
 * @author ceik
 */
class WoodcuttingNode private constructor(val id: Int, val emptyId: Int, val type: Tree) {
    val identifier get() = type.identifier
    val level get() = type.level + if (isVine) (id - Scenery.VINES_5103) * 6 else 0
    val reward get() = type.reward
    val experience get() = type.experience
    val successRates get() = type.successRates
    val respawnDuration: Int
        get() = when (type) {
            Tree.NORMAL, Tree.DEAD, Tree.EVERGREEN, Tree.BURNT, Tree.ACHEY -> respawnTicks(120 + RandomFunction.random(80))
            Tree.IVY -> type.respawn
            else -> respawnTicks(type.respawn)
        }
    val isFarming get() = type in Tree.FARM_OAK..Tree.FARM_MAGIC
    val isIvy get() = type == Tree.IVY
    val isVine get() = type == Tree.VINES

    companion object {
        private val nodes = HashMap<Int, WoodcuttingNode>()
        private val depleted = HashSet<Int>()

        private fun register(type: Tree, vararg variants: Pair<Int, Int>) {
            for ((id, empty) in variants) {
                nodes[id] = WoodcuttingNode(id, empty, type)
                if (empty > 0) depleted.add(empty)
            }
        }

        init {
            register(Tree.NORMAL, Scenery.TREE_1276 to Scenery.TREE_STUMP_1342, Scenery.TREE_1277 to Scenery.TREE_STUMP_1343, Scenery.TREE_1278 to Scenery.TREE_STUMP_1342, Scenery.TREE_1280 to Scenery.TREE_STUMP_1343, Scenery.TREE_1330 to Scenery.TREE_STUMP_1341, Scenery.TREE_1331 to Scenery.TREE_STUMP_1341, Scenery.TREE_1332 to Scenery.TREE_STUMP_1341, Scenery.TREE_2409 to Scenery.TREE_STUMP_1342, Scenery.TREE_3033 to Scenery.TREE_STUMP_1345, Scenery.TREE_3034 to Scenery.TREE_STUMP_1345, Scenery.TREE_3035 to Scenery.TREE_STUMP_1347, Scenery.TREE_3036 to Scenery.TREE_STUMP_1351, Scenery.TREE_3879 to Scenery.TREE_STUMP_3880, Scenery.TREE_3881 to Scenery.TREE_STUMP_3880, Scenery.TREE_3882 to Scenery.TREE_STUMP_3880, Scenery.TREE_3883 to Scenery.TREE_STUMP_3884, Scenery.TREE_10041 to Scenery.TREE_STUMP_1342, Scenery.TREE_14308 to Scenery.TREE_STUMP_1342, Scenery.TREE_14309 to Scenery.TREE_STUMP_1342, Scenery.TREE_16264 to Scenery.TREE_STUMP_1342, Scenery.TREE_16265 to Scenery.TREE_STUMP_1342, Scenery.TREE_37477 to Scenery.TREE_STUMP_1342, Scenery.TREE_37478 to Scenery.TREE_STUMP_37653, Scenery.TREE_37652 to Scenery.TREE_STUMP_37653)
            register(Tree.DEAD, Scenery.DEAD_TREE_1282 to Scenery.TREE_STUMP_1347, Scenery.DEAD_TREE_1283 to Scenery.TREE_STUMP_1347, Scenery.DEAD_TREE_1284 to Scenery.TREE_STUMP_1348, Scenery.DEAD_TREE_1285 to Scenery.TREE_STUMP_1349, Scenery.DEAD_TREE_1286 to Scenery.TREE_STUMP_1351, Scenery.DEAD_TREE_1289 to Scenery.TREE_STUMP_1353, Scenery.DEAD_TREE_1291 to Scenery.TREE_STUMP_23054, Scenery.DEAD_TREE_1365 to Scenery.TREE_STUMP_1352, Scenery.DEAD_TREE_1383 to Scenery.TREE_STUMP_1358, Scenery.DEAD_TREE_5902 to Scenery.TREE_STUMP_1347, Scenery.DEAD_TREE_5903 to Scenery.TREE_STUMP_1353, Scenery.DEAD_TREE_5904 to Scenery.TREE_STUMP_1353, Scenery.DEAD_TREE_32294 to Scenery.TREE_STUMP_1353, Scenery.DEAD_TREE_37481 to Scenery.TREE_STUMP_1347, Scenery.DEAD_TREE_37482 to Scenery.TREE_STUMP_1351, Scenery.DEAD_TREE_37483 to Scenery.TREE_STUMP_1358, Scenery.DYING_TREE_24168 to Scenery.DYING_TREE_STUMP_24169, Scenery.DEAD_TREE_41713 to Scenery.TREE_STUMP_1347, Scenery.DEAD_TREE_COVERED_IN_SNOW_42893 to Scenery.TREE_STUMP_1347, Scenery.DEAD_TREE_47594 to Scenery.TREE_STUMP_47595, Scenery.DEAD_TREE_47596 to Scenery.TREE_STUMP_47597, Scenery.DEAD_TREE_47598 to Scenery.TREE_STUMP_47599, Scenery.DEAD_TREE_47600 to Scenery.TREE_STUMP_47601)
            register(Tree.BURNT, Scenery.DEAD_TREE_1384 to Scenery.TREE_STUMP_1359)
            register(Tree.EVERGREEN, Scenery.EVERGREEN_1315 to Scenery.TREE_STUMP_1342, Scenery.EVERGREEN_1316 to Scenery.TREE_STUMP_1355, Scenery.EVERGREEN_1318 to Scenery.TREE_STUMP_1355, Scenery.EVERGREEN_1319 to Scenery.TREE_STUMP_1355)
            register(Tree.JUNGLE_TREE, Scenery.JUNGLE_TREE_2887 to 0, Scenery.JUNGLE_TREE_2889 to Scenery.JUNGLE_TREE_STUMP_4819, Scenery.JUNGLE_TREE_2890 to Scenery.JUNGLE_TREE_STUMP_4821, Scenery.JUNGLE_TREE_4818 to Scenery.JUNGLE_TREE_STUMP_4819, Scenery.JUNGLE_TREE_4820 to Scenery.JUNGLE_TREE_STUMP_4821)
            register(Tree.JUNGLE_BUSH, Scenery.JUNGLE_BUSH_2892 to Scenery.SLASHED_BUSH_2894, Scenery.JUNGLE_BUSH_2893 to Scenery.SLASHED_BUSH_2895)
            register(Tree.ACHEY, Scenery.ACHEY_TREE_2023 to Scenery.ACHEY_TREE_STUMP_3371, Scenery.ACHEY_TREE_29088 to Scenery.ACHEY_TREE_STUMP_3371, Scenery.ACHEY_TREE_29089 to Scenery.ACHEY_TREE_STUMP_3371)
            register(Tree.OAK, Scenery.OAK_1281 to Scenery.TREE_STUMP_1356, Scenery.OAK_3037 to Scenery.TREE_STUMP_1357, Scenery.OAK_37479 to Scenery.TREE_STUMP_1356)
            register(Tree.WILLOW, Scenery.WILLOW_1308 to Scenery.TREE_STUMP_7399, Scenery.WILLOW_5551 to Scenery.TREE_STUMP_5554, Scenery.WILLOW_5552 to Scenery.TREE_STUMP_5554, Scenery.WILLOW_5553 to Scenery.TREE_STUMP_5554, Scenery.WILLOW_37480 to Scenery.TREE_STUMP_7399)
            register(Tree.TEAK, Scenery.TEAK_9036 to Scenery.TREE_STUMP_9037, Scenery.TEAK_15062 to Scenery.TREE_STUMP_9037, Scenery.TEAK_46275 to Scenery.TREE_STUMP_9037)
            register(Tree.MAPLE, Scenery.MAPLE_TREE_1307 to Scenery.TREE_STUMP_7400, Scenery.MAPLE_TREE_4674 to Scenery.TREE_STUMP_7400, Scenery.MAPLE_TREE_46277 to Scenery.TREE_STUMP_7400)
            register(Tree.HOLLOW, Scenery.HOLLOW_TREE_2289 to Scenery.TREE_STUMP_2310, Scenery.HOLLOW_TREE_4060 to Scenery.TREE_STUMP_4061)
            register(Tree.MAHOGANY, Scenery.MAHOGANY_9034 to Scenery.TREE_STUMP_9035, Scenery.MAHOGANY_46274 to Scenery.TREE_STUMP_9035)
            register(Tree.ARCTIC_PINE, Scenery.ARCTIC_PINE_21273 to Scenery.TREE_STUMP_21274)
            register(Tree.EUCALYPTUS, Scenery.EUCALYPTUS_TREE_28951 to Scenery.EUCALYPTUS_STUMP_28954, Scenery.EUCALYPTUS_TREE_28952 to Scenery.EUCALYPTUS_STUMP_28955, Scenery.EUCALYPTUS_TREE_28953 to Scenery.EUCALYPTUS_STUMP_28956)
            register(Tree.YEW, Scenery.YEW_1309 to Scenery.TREE_STUMP_7402)
            register(Tree.MAGIC, Scenery.MAGIC_TREE_1306 to Scenery.TREE_STUMP_7401, Scenery.MAGIC_TREE_37823 to Scenery.TREE_STUMP_37824)
            register(Tree.CURSED_MAGIC, Scenery.CURSED_MAGIC_TREE_37821 to Scenery.TREE_STUMP_37822)
            register(Tree.DRAMEN, Scenery.DRAMEN_TREE_1292 to 771)
            register(Tree.FARM_OAK, Scenery.OAK_8467 to Scenery.TREE_STUMP_1356)
            register(Tree.FARM_WILLOW, Scenery.WILLOW_TREE_8488 to Scenery.TREE_STUMP_7399)
            register(Tree.FARM_MAPLE, Scenery.MAPLE_TREE_8444 to Scenery.TREE_STUMP_7400)
            register(Tree.FARM_YEW, Scenery.YEW_TREE_8513 to Scenery.TREE_STUMP_7402)
            register(Tree.FARM_MAGIC, Scenery.MAGIC_TREE_8409 to Scenery.TREE_STUMP_37824)
            register(Tree.WINDSWEPT, Scenery.WINDSWEPT_TREE_18137 to Scenery.TREE_STUMP_1353)
            register(Tree.SWAYING, Scenery.SWAYING_TREE_4142 to -1)
            register(Tree.LIGHT_JUNGLE, Scenery.LIGHT_JUNGLE_9010 to Scenery.LIGHT_JUNGLE_9010, Scenery.LIGHT_JUNGLE_9011 to Scenery.LIGHT_JUNGLE_9010, Scenery.LIGHT_JUNGLE_9012 to Scenery.LIGHT_JUNGLE_9010, Scenery.LIGHT_JUNGLE_9013 to Scenery.LIGHT_JUNGLE_9010)
            register(Tree.MEDIUM_JUNGLE, Scenery.MEDIUM_JUNGLE_9015 to Scenery.MEDIUM_JUNGLE_9015, Scenery.MEDIUM_JUNGLE_9016 to Scenery.MEDIUM_JUNGLE_9015, Scenery.MEDIUM_JUNGLE_9017 to Scenery.MEDIUM_JUNGLE_9015, Scenery.MEDIUM_JUNGLE_9018 to Scenery.MEDIUM_JUNGLE_9015)
            register(Tree.DENSE_JUNGLE, Scenery.DENSE_JUNGLE_9020 to Scenery.DENSE_JUNGLE_9020, Scenery.DENSE_JUNGLE_9021 to Scenery.DENSE_JUNGLE_9020, Scenery.DENSE_JUNGLE_9022 to Scenery.DENSE_JUNGLE_9020, Scenery.DENSE_JUNGLE_9023 to Scenery.DENSE_JUNGLE_9020)
            register(Tree.IVY, Scenery.IVY_46318 to Scenery.IVY_STUMP_46319, Scenery.IVY_46320 to Scenery.IVY_STUMP_46321, Scenery.IVY_46322 to Scenery.IVY_STUMP_46323, Scenery.IVY_46324 to Scenery.IVY_STUMP_46325)
            register(Tree.DREAM, Scenery.DREAM_TREE_16604 to Scenery.DREAM_TREE_STUMP_16605)
            register(Tree.ROOTS, Scenery.ROOTS_45598 to Scenery.ROOTS_45599)
            register(Tree.VINES, Scenery.VINES_5103 to 0, Scenery.VINES_5104 to 0, Scenery.VINES_5105 to 0, Scenery.VINES_5106 to 0, Scenery.VINES_5107 to 0)
        }

        val vineIds = nodes.values.filter { it.isVine }.map { it.id }.toIntArray()

        val chopIds: IntArray by lazy {
            registerVariants(
                nodes, depleted, "chop", "chop down", "chop-down", "cut down",
                template = {
                    when (it.type) {
                        Tree.NORMAL, Tree.DEAD, Tree.EVERGREEN, Tree.ACHEY, Tree.OAK, Tree.WILLOW, Tree.TEAK,
                        Tree.MAPLE, Tree.HOLLOW, Tree.MAHOGANY, Tree.ARCTIC_PINE, Tree.EUCALYPTUS,
                        Tree.YEW, Tree.MAGIC, Tree.IVY, Tree.BURNT -> it.type to it.emptyId
                        else -> null
                    }
                },
                create = ::WoodcuttingNode,
            )
            /*
             * NOTE: Quest trees, machete bushes and Brimhaven vines have dedicated listeners.
             */
            nodes.values.filterNot {
                it.isVine || it.type == Tree.DRAMEN || it.type == Tree.SWAYING ||
                    it.type == Tree.JUNGLE_BUSH || it.type in Tree.LIGHT_JUNGLE..Tree.DENSE_JUNGLE
            }.map { it.id }.toIntArray()
        }

        fun forId(id: Int): WoodcuttingNode? = nodes[id]
        fun isEmpty(id: Int): Boolean = id in depleted

        val STANDARD_TREE_1 get() = nodes.getValue(Scenery.TREE_1276)
        val STANDARD_TREE_10 get() = nodes.getValue(Scenery.TREE_3033)
        val DEAD_TREE_1 get() = nodes.getValue(Scenery.DEAD_TREE_1282)
        val JUNGLE_BUSH_1 get() = nodes.getValue(Scenery.JUNGLE_BUSH_2892)
        val JUNGLE_BUSH_2 get() = nodes.getValue(Scenery.JUNGLE_BUSH_2893)
        val OAK_TREE_1 get() = nodes.getValue(Scenery.OAK_1281)
        val OAK_TREE_4 get() = nodes.getValue(Scenery.OAK_8467)
        val WILLOW_TREE_1 get() = nodes.getValue(Scenery.WILLOW_1308)
        val TEAK_1 get() = nodes.getValue(Scenery.TEAK_9036)
        val MAPLE_TREE_1 get() = nodes.getValue(Scenery.MAPLE_TREE_1307)
        val YEW get() = nodes.getValue(Scenery.YEW_1309)
        val MAGIC_TREE_1 get() = nodes.getValue(Scenery.MAGIC_TREE_1306)
    }
}
