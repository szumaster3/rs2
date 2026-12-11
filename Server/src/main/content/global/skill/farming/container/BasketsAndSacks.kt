package content.global.skill.farming.container

import shared.consts.Items

enum class BasketsAndSacks(val produceID: Int, val baseContainer: Int, val capacity: Int) {
    POTATO(produceID = Items.POTATO_1942, baseContainer = Items.POTATOES_1_5420, capacity = 10),
    ONION(produceID = Items.ONION_1957, baseContainer = Items.ONIONS_1_5440, capacity = 10),
    CABBAGE(produceID = Items.CABBAGE_1965, baseContainer = Items.CABBAGES_1_5460, capacity = 10),
    APPLE(produceID = Items.COOKING_APPLE_1955, baseContainer = Items.APPLES_1_5378, capacity = 5),
    BANANA(produceID = Items.BANANA_1963, baseContainer = Items.BANANAS_1_5408, capacity = 5),
    ORANGE(produceID = Items.ORANGE_2108, baseContainer = Items.ORANGES_1_5388, capacity = 5),
    STRAWBERRY(produceID = Items.STRAWBERRY_5504, baseContainer = Items.STRAWBERRIES_1_5398, capacity = 5),
    TOMATO(produceID = Items.TOMATO_1982, baseContainer = Items.TOMATOES_1_5960, capacity = 5),
    ;

    val containers = ArrayList<Int>()

    companion object {
        private val map = HashMap<Int, BasketsAndSacks>()

        init {
            values().associateByTo(BasketsAndSacks.map) { it.produceID }
            for (b in values()) {
                for (i in 0 until b.capacity) {
                    BasketsAndSacks.map[b.baseContainer + (i * 2)] = b
                    b.containers.add(b.baseContainer + (i * 2))
                }
            }
        }

        @JvmStatic
        fun forId(itemId: Int): BasketsAndSacks? = BasketsAndSacks.map[itemId]
    }

    fun checkIsLast(containerID: Int): Boolean = containerID == containers.last()

    fun checkIsFirst(containerID: Int): Boolean = containerID == containers.first()

    fun checkWhich(containerID: Int): Int = containers.indexOf(containerID)
}
