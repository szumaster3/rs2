package content.global.skill.fletching.log

import core.game.node.item.Item
import shared.consts.Items

object LogFletchingDefinition {
    data class FletchData(val id: Int, val xp: Double, val level: Int, val amount: Int, val logId: Int)

    /**
     * Represents table of all log-based fletching products.
     */
    private val fletchTable = listOf(
        // Standard logs.
        FletchData(Items.ARROW_SHAFT_52,    5.0,  1,  15, Items.LOGS_1511),
        FletchData(Items.SHORTBOW_U_50,     5.0,  5,  1, Items.LOGS_1511),
        FletchData(Items.LONGBOW_U_48,      10.0, 10, 1, Items.LOGS_1511),
        FletchData(Items.WOODEN_STOCK_9440, 6.0,  9,  1, Items.LOGS_1511),

        // Achey logs.
        FletchData(Items.OGRE_ARROW_SHAFT_2864,  6.4,  5,  4, Items.ACHEY_TREE_LOGS_2862),
        FletchData(Items.UNSTRUNG_COMP_BOW_4825, 40.0, 30, 1, Items.ACHEY_TREE_LOGS_2862),

        // Oak.
        FletchData(Items.OAK_SHORTBOW_U_54, 16.5, 20, 1, Items.OAK_LOGS_1521),
        FletchData(Items.OAK_LONGBOW_U_56,  25.0, 25, 1, Items.OAK_LOGS_1521),
        FletchData(Items.OAK_STOCK_9442,    16.0, 24, 1, Items.OAK_LOGS_1521),

        // Willow.
        FletchData(Items.WILLOW_SHORTBOW_U_60, 33.3, 35, 1, Items.WILLOW_LOGS_1519),
        FletchData(Items.WILLOW_LONGBOW_U_58,  41.5, 40, 1, Items.WILLOW_LOGS_1519),
        FletchData(Items.WILLOW_STOCK_9444,    22.0, 39, 1, Items.WILLOW_LOGS_1519),

        // Maple.
        FletchData(Items.MAPLE_SHORTBOW_U_64, 50.0, 50, 1, Items.MAPLE_LOGS_1517),
        FletchData(Items.MAPLE_LONGBOW_U_62,  58.3, 55, 1, Items.MAPLE_LOGS_1517),
        FletchData(Items.MAPLE_STOCK_9448,    32.0, 54, 1, Items.MAPLE_LOGS_1517),

        // Yew.
        FletchData(Items.YEW_SHORTBOW_U_68, 67.5, 65, 1, Items.YEW_LOGS_1515),
        FletchData(Items.YEW_LONGBOW_U_66,  75.0, 70, 1, Items.YEW_LOGS_1515),
        FletchData(Items.YEW_STOCK_9452,    50.0, 69, 1, Items.YEW_LOGS_1515),

        // Magic.
        FletchData(Items.MAGIC_SHORTBOW_U_72, 83.3, 80, 1, Items.MAGIC_LOGS_1513),
        FletchData(Items.MAGIC_LONGBOW_U_70,  91.5, 85, 1, Items.MAGIC_LOGS_1513),

        // Teak & Mahogany stocks.
        FletchData(Items.TEAK_STOCK_9446,     27.0, 46, 1, Items.TEAK_LOGS_6333),
        FletchData(Items.MAHOGANY_STOCK_9450, 41.0, 61, 1, Items.MAHOGANY_LOGS_6332)
    )

    /**
     * Maps log id with list of fletchable products.
     */
    private val LOGS_MAP: Map<Int, List<FletchData>> = fletchTable.groupBy { it.logId }

    val FLETCH_LOGS       = intArrayOf(
        Items.LOGS_1511, Items.OAK_LOGS_1521, Items.WILLOW_LOGS_1519,
        Items.MAPLE_LOGS_1517, Items.YEW_LOGS_1515, Items.MAGIC_LOGS_1513,
        Items.ACHEY_TREE_LOGS_2862, Items.MAHOGANY_LOGS_6332, Items.TEAK_LOGS_6333
    )

    /**
     * Returns all possible fletching products for the given log id.
     */
    fun getEntries(id: Int) = LOGS_MAP[id]

    /**
     * Returns an array of item instances representing fletchable products.
     */
    fun getItems(id: Int) =
        getEntries(id)?.map { Item(it.id) }?.toTypedArray()
}
