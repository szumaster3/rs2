package core.game.node.item

import core.tools.RandomFunction

/**
 * Defines an item stack with an integer selection weight.
 */
open class WeightedChanceItem(
    @JvmField internal var id: Int,
    @JvmField internal var minimum_amount: Int,
    @JvmField internal var maximum_amount: Int,
    @JvmField var weight: Int,
) {
    constructor(id: Int, amount: Int, weight: Int) : this(id, amount, amount, weight)

    open val item: Item
        get() = Item(id, RandomFunction.randomInclusive(minimum_amount, maximum_amount))
}
