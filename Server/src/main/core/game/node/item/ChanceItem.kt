package core.game.node.item

import core.game.node.entity.npc.drop.DropFrequency
import core.tools.RandomFunction

/**
 * Defines a drop weight and an inclusive quantity range.
 *
 * @author Emperor
 * @author Bishop (Kotlin conversion)
 */
class ChanceItem @JvmOverloads constructor(
    id: Int,
    var minimumAmount: Int,
    var maximumAmount: Int,
    charge: Int,
    var chanceRate: Double,
    var dropFrequency: DropFrequency? = DropFrequency.UNCOMMON,
    var setRate: Int = -1,
) : Item(id, minimumAmount, charge) {
    var tableSlot: Int = 0

    constructor(id: Int) : this(id, 1, 1, 1000, 1.0)

    constructor(id: Int, minimumAmount: Int, chanceRate: Double) :
        this(id, minimumAmount, minimumAmount, 1000, chanceRate)

    constructor(id: Int, minimumAmount: Int, chanceRate: Int) :
        this(id, minimumAmount, chanceRate.toDouble())

    constructor(id: Int, minimumAmount: Int, maximumAmount: Int, chanceRate: Double) :
        this(id, minimumAmount, maximumAmount, 1000, chanceRate)

    constructor(id: Int, minimumAmount: Int, maximumAmount: Int, frequency: DropFrequency?) :
        this(id, minimumAmount, maximumAmount, 1000, DropFrequency.rate(frequency).toDouble())

    constructor(id: Int, amount: Int, frequency: DropFrequency?) : this(id, amount, amount, frequency)

    val randomItem: Item
        get() = Item(getId(), RandomFunction.randomInclusive(minimumAmount, maximumAmount))

    val copy: ChanceItem
        get() = ChanceItem(getId(), minimumAmount, maximumAmount, charge, chanceRate, dropFrequency)

    override fun toString(): String =
        "ChanceItem ${super.toString()} [chanceRate=$chanceRate, minimumAmount=$minimumAmount, " +
            "maximumAmount=$maximumAmount, tableSlot=$tableSlot, dropFrequency=$dropFrequency]"

    companion object {
        @JvmField
        val DROP_RATES = intArrayOf(5, 15, 150, 750)

        @JvmStatic
        fun getItem(vararg table: ChanceItem): ChanceItem? = RandomFunction.getChanceItem(table)

        @JvmStatic
        fun getItem(chance: Double, vararg table: ChanceItem): ChanceItem? {
            if (!chance.isFinite() || chance < 0.0) return null
            var cumulativeWeight = 0.0
            for (item in table) {
                val weight = item.chanceRate
                if (!weight.isFinite() || weight <= 0.0) continue
                cumulativeWeight += weight
                if (chance < cumulativeWeight) return item
            }
            return null
        }
    }
}
