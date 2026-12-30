package content.global.activity.evil_tree

import com.google.gson.JsonObject
import shared.consts.Items
import shared.consts.Scenery

/**
 * Represents the Evil tree activity data.
 * [Sources](https://youtu.be/Bvi8Cr17MRM?si=gIqfqmBTpbSSWek7&t=28) (19.12.2009)
 */
internal enum class EvilTreeType(
    val typeId: Int,
    val level: Int,
    val farming: Int,
    val nurtureXp: Double,
    val fireXp: Double,
    val rootXp: Double,
    val chopXp: Double,
    val coins: Int,
    val minutes: Int,
    val logs: Map<Int, Int>,
    val models: IntArray,
    val fallen: Int,
) {
    NORMAL(0, 1, 1, 20.0, 200.0, 3.0, 15.1, 166, 6, mapOf(Items.LOGS_1511 to 12),
        intArrayOf(Scenery.EVIL_TREE_11434, Scenery.EVIL_TREE_11435, Scenery.EVIL_TREE_11436), Scenery.FALLEN_TREE_14839),
    OAK(1, 15, 7, 45.0, 300.0, 6.5, 32.5, 311, 10, mapOf(Items.OAK_LOGS_1521 to 34),
        intArrayOf(Scenery.EVIL_OAK_TREE_11437, Scenery.EVIL_OAK_TREE_11438, Scenery.EVIL_OAK_TREE_11439), Scenery.FALLEN_TREE_14840),
    WILLOW(2, 30, 15, 66.0, 450.0, 9.0, 45.5, 567, 14, mapOf(Items.WILLOW_LOGS_1519 to 226),
        intArrayOf(Scenery.EVIL_WILLOW_TREE_11440, Scenery.EVIL_WILLOW_TREE_11441, Scenery.EVIL_WILLOW_TREE_11442), Scenery.FALLEN_TREE_14841),
    MAPLE(3, 45, 22, 121.0, 675.0, 11.0, 55.0, 1103, 18, mapOf(Items.MAPLE_LOGS_1517 to 131),
        intArrayOf(Scenery.EVIL_MAPLE_TREE_11443, Scenery.EVIL_MAPLE_TREE_11444, Scenery.EVIL_MAPLE_TREE_11915), Scenery.FALLEN_TREE_14842),
    YEW(4, 60, 30, 172.5, 1112.5, 12.5, 64.0, 2352, 22, mapOf(Items.YEW_LOGS_1515 to 15),
        intArrayOf(Scenery.EVIL_YEW_TREE_11916, Scenery.EVIL_YEW_TREE_11917, Scenery.EVIL_YEW_TREE_11918), Scenery.FALLEN_TREE_14843),
    MAGIC(5, 75, 37, 311.0, 1517.5, 15.0, 71.0, 4598, 26, mapOf(Items.MAGIC_LOGS_1513 to 10),
        intArrayOf(Scenery.EVIL_MAGIC_TREE_11919, Scenery.EVIL_MAGIC_TREE_11920, Scenery.EVIL_MAGIC_TREE_11921), Scenery.FALLEN_TREE_14844),
    ELDER(6, 85, 42, 687.5, 2000.5, 17.0, 77.8, 8183, 30,
        mapOf(Items.TEAK_LOGS_6333 to 181, Items.MAHOGANY_LOGS_6332 to 102, Items.YEW_LOGS_1515 to 56, Items.MAGIC_LOGS_1513 to 18),
        intArrayOf(Scenery.ELDER_EVIL_TREE_11922, Scenery.ELDER_EVIL_TREE_11923, Scenery.ELDER_EVIL_TREE_11924), Scenery.FALLEN_TREE_14845);

    companion object {
        fun read(data: JsonObject): EvilTreeType {
            val stored = data.getAsJsonPrimitive("type")
            require(stored.isNumber) { "Expected numeric Evil Tree type: $stored" }
            return values().firstOrNull { it.typeId.toString() == stored.asString }
                ?: throw IllegalArgumentException("Unknown saved Evil Tree type: $stored")
        }

        val growth = intArrayOf(Scenery.SEEDLING_11391, Scenery.SAPLING_11392, Scenery.SAPLING_11393,
            Scenery.YOUNG_TREE_11394, Scenery.YOUNG_TREE_11395)
        val roots = intArrayOf(Scenery.EVIL_ROOT_11426, Scenery.EVIL_ROOT_11428, Scenery.EVIL_ROOT_11430, Scenery.EVIL_ROOT_11432)
        val trunks = values().flatMap { it.models.toList() }.toIntArray()
    }
}
