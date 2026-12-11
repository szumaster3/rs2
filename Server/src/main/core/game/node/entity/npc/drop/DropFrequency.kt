package core.game.node.entity.npc.drop

/**
 * Maps NPC drop frequencies to their configured rates.
 */
enum class DropFrequency {
    ALWAYS, COMMON, UNCOMMON, RARE, VERY_RARE;

    companion object {
        @JvmField
        internal var RATES = intArrayOf(1, 5, 15, 30, 60)

        @JvmField
        internal val rateMap = HashMap<DropFrequency, Int>()

        init {
            for (frequency in values()) {
                rateMap[frequency] = RATES[frequency.ordinal]
            }
        }

        @JvmStatic
        fun rate(frequency: DropFrequency?): Int = rateMap[frequency]!!
    }
}
