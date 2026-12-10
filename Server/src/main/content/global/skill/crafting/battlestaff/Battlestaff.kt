package content.global.skill.crafting.battlestaff

import shared.consts.Items

enum class Battlestaff(val required: Int, val productId: Int, val amount: Int = 1, val requiredLevel: Int, val experience: Double) {
    WATER_BATTLESTAFF(Items.WATER_ORB_571, Items.WATER_BATTLESTAFF_1395, requiredLevel = 54, experience = 100.0),
    EARTH_BATTLESTAFF(Items.EARTH_ORB_575, Items.EARTH_BATTLESTAFF_1399, requiredLevel = 58, experience = 112.5),
    FIRE_BATTLESTAFF(Items.FIRE_ORB_569, Items.FIRE_BATTLESTAFF_1393, requiredLevel = 62, experience = 125.0),
    AIR_BATTLESTAFF(Items.AIR_ORB_573, Items.AIR_BATTLESTAFF_1397, requiredLevel = 66, experience = 137.5), ;

    companion object {
        private val requiredMap: Map<Int, Battlestaff> = Battlestaff.values().associateBy { it.required }
        val BATTLESTAFF_ID = Items.BATTLESTAFF_1391
        val ORB_ID = Battlestaff.values().map { it.required }.toIntArray()

        @JvmStatic
        fun forId(itemId: Int): Battlestaff? = requiredMap[itemId]
    }
}
