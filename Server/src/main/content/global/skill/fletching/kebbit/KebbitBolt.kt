package content.global.skill.fletching.kebbit

import core.game.node.item.Item
import shared.consts.Items

/**
 * Represents the types of Kebbit bolts.
 */
enum class KebbitBolt(val base: Int, val product: Int, val level: Int, val xp: Double) {
    KEBBIT_BOLT(Items.KEBBIT_SPIKE_10105, Items.KEBBIT_BOLTS_10158, 32, 5.80),
    LONG_KEBBIT_BOLT(Items.LONG_KEBBIT_SPIKE_10107, Items.LONG_KEBBIT_BOLTS_10159, 83, 7.90),
    ;

    companion object {
        private val bolts = values()

        fun forId(item: Item): KebbitBolt? = bolts.firstOrNull { it.base == item.id }
    }
}

/**
 * Kebbit spike ids used for long/regular darts.
 */
internal val KEBBIT_SPIKE_IDS  = intArrayOf(Items.KEBBIT_SPIKE_10105, Items.LONG_KEBBIT_SPIKE_10107)
