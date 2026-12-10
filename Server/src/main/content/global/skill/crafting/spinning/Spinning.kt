package content.global.skill.crafting.spinning

import shared.consts.Items
import shared.consts.Scenery

/**
 * Represents different types of spinning.
 *
 * @author 'Vexia (original SpinningItem)
 */
enum class Spinning(val button: Int, val need: Int, val product: Int, val level: Int, val exp: Double) {
    WOOL(25, Items.WOOL_1737, Items.BALL_OF_WOOL_1759, 1, 2.5),
    FLAX(22, Items.FLAX_1779, Items.BOW_STRING_1777, 10, 15.0),
    ROOT(27, Items.MAGIC_ROOTS_6051, Items.MAGIC_STRING_6038, 19, 30.0),
    ROOT_OAK(27, Items.OAK_ROOTS_6043, Items.MAGIC_STRING_6038, 19, 30.0),
    ROOT_WILLOW(27, Items.WILLOW_ROOTS_6045, Items.MAGIC_STRING_6038, 19, 30.0),
    ROOT_MAPLE(27, Items.MAPLE_ROOTS_6047, Items.MAGIC_STRING_6038, 19, 30.0),
    ROOT_YEW(27, Items.YEW_ROOTS_6049, Items.MAGIC_STRING_6038, 19, 30.0),
    ROOT_SPIRIT(27, Items.SPIRIT_ROOTS_6053, Items.MAGIC_STRING_6038, 19, 30.0),
    SINEW(31, Items.SINEW_9436, Items.CROSSBOW_STRING_9438, 10, 15.0),
    TREE_ROOTS(35, Items.OAK_ROOTS_6043, Items.CROSSBOW_STRING_9438, 10, 15.0),
    YAK(39, Items.HAIR_10814, Items.ROPE_954, 30, 25.0);

    companion object {
        private val buttonMap: Map<Int, Spinning> = Spinning.values().associateBy { it.button }
        fun forId(id: Int): Spinning? = buttonMap[id]
    }
}

internal val SPINNING_WHEEL = intArrayOf(Scenery.SPINNING_WHEEL_2644, Scenery.SPINNING_WHEEL_4309, Scenery.SPINNING_WHEEL_8748, Scenery.SPINNING_WHEEL_20365, Scenery.SPINNING_WHEEL_21304, Scenery.SPINNING_WHEEL_25824, Scenery.SPINNING_WHEEL_26143, Scenery.SPINNING_WHEEL_34497, Scenery.SPINNING_WHEEL_36970, Scenery.SPINNING_WHEEL_37476)
