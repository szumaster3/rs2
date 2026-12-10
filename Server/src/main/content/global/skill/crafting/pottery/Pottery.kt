package content.global.skill.crafting.pottery

import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Scenery

/**
 * Represents pottery definitions.
 *
 * @author 'Vexia (original PotteryItem)
 */
enum class Pottery(val unfinished: Item, val product: Item, val level: Int, val exp: Double, val fireExp: Double) {
    POT(Item(Items.UNFIRED_POT_1787), Item(Items.EMPTY_POT_1931), 1, 6.3, 6.3),
    DISH(Item(Items.UNFIRED_PIE_DISH_1789), Item(Items.PIE_DISH_2313), 7, 15.0, 10.0),
    BOWL(Item(Items.UNFIRED_BOWL_1791), Item(Items.BOWL_1923), 8, 18.0, 15.0),
    PLANT(Item(Items.UNFIRED_PLANT_POT_5352), Item(Items.PLANT_POT_5350), 19, 20.0, 17.5),
    LID(Item(Items.UNFIRED_POT_LID_4438), Item(Items.POT_LID_4440), 25, 20.0, 20.0),
    ;

    companion object {
        private val unfinishedMap: Map<Int, Pottery> = Pottery.values().associateBy { it.unfinished.id }

        /**
         * Get pottery definition by unfired item id.
         */
        fun forId(id: Int): Pottery? = unfinishedMap[id]
    }
}

internal val POTTERY_OVENS = intArrayOf(Scenery.POTTERY_OVEN_2643, Scenery.POTTERY_OVEN_4308, Scenery.POTTERY_OVEN_11601, Scenery.POTTERY_OVEN_34802)
internal val POTTERY_WHEELS = intArrayOf(Scenery.POTTERS_WHEEL_2642, Scenery.POTTERS_WHEEL_4310, Scenery.POTTERS_WHEEL_20375, Scenery.POTTERS_WHEEL_34801)
internal val RANGE = intArrayOf(Scenery.COOKING_RANGE_114, Scenery.COOKING_RANGE_2859, Scenery.COOKING_RANGE_4172, Scenery.COOKING_RANGE_5275, Scenery.COOKING_RANGE_8750, Scenery.COOKING_RANGE_16893, Scenery.COOKING_RANGE_22154, Scenery.COOKING_RANGE_34565, Scenery.COOKING_RANGE_34410, Scenery.RANGE_2728, Scenery.RANGE_2729, Scenery.RANGE_2730, Scenery.RANGE_2731, Scenery.RANGE_3039, Scenery.RANGE_9682, Scenery.RANGE_12102, Scenery.RANGE_14919, Scenery.RANGE_21792, Scenery.RANGE_22713, Scenery.RANGE_22714, Scenery.RANGE_24283, Scenery.RANGE_24284, Scenery.RANGE_25730, Scenery.RANGE_33500, Scenery.RANGE_34495, Scenery.RANGE_34546, Scenery.RANGE_36973, Scenery.RANGE_37629)

internal val UNFIRED_POTTERY_ITEM_IDS by lazy { Pottery.values().map { it.unfinished.id }.toIntArray() }
