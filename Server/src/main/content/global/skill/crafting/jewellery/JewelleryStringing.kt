package content.global.skill.crafting.jewellery

import shared.consts.Items

/**
 * Shared input and output definitions for manual and Lunar jewellery stringing.
 */
internal object JewelleryStringing {
    private val amulets = mapOf(
        Items.GOLD_AMULET_1673 to Items.GOLD_AMULET_1692,
        Items.SAPPHIRE_AMULET_1675 to Items.SAPPHIRE_AMULET_1694,
        Items.EMERALD_AMULET_1677 to Items.EMERALD_AMULET_1696,
        Items.RUBY_AMULET_1679 to Items.RUBY_AMULET_1698,
        Items.DIAMOND_AMULET_1681 to Items.DIAMOND_AMULET_1700,
        Items.DRAGONSTONE_AMMY_1683 to Items.DRAGONSTONE_AMMY_1702,
        Items.ONYX_AMULET_6579 to Items.ONYX_AMULET_6581
    )

    /**
     * Ordinary amulets handled by the gold jewellery listener, in registration order.
     */
    fun amuletIds(): IntArray = amulets.keys.toIntArray()

    fun productFor(id: Int): Int? = when (id) {
        Items.SALVE_SHARD_4082 -> Items.SALVE_AMULET_4081
        Items.UNSTRUNG_SYMBOL_1714 -> Items.UNBLESSED_SYMBOL_1716
        Items.UNSTRUNG_EMBLEM_1720 -> Items.UNPOWERED_SYMBOL_1722
        else -> amulets[id]
    }
}
