package content.global.skill.crafting.jewellery

import core.api.inInventory
import core.game.node.entity.player.Player
import shared.consts.Items

/**
 * Represents a jewellery item craftable with gold.
 *
 * @author Ceikry (original JewelleryCrafting)
 * @author 'Vexia (original JewelleryCrafting.JewelleryItem)
 */
enum class Jewellery(val level: Int, experience: Int, val componentId: Int, val productId: Int, vararg val items: Int) {
    GOLD_RING(5, 15, 19, Items.GOLD_RING_1635, Items.GOLD_BAR_2357),
    SAPPHIRE_RING(20, 40, 21, Items.SAPPHIRE_RING_1637, Items.SAPPHIRE_1607, Items.GOLD_BAR_2357),
    EMERALD_RING(27, 55, 23, Items.EMERALD_RING_1639, Items.EMERALD_1605, Items.GOLD_BAR_2357),
    RUBY_RING(34, 70, 25, Items.RUBY_RING_1641, Items.RUBY_1603, Items.GOLD_BAR_2357),
    PERFECT_RING(40, 70, 25, Items.PERFECT_RING_773, Items.RUBY_1603, Items.PERFECT_GOLD_BAR_2365),
    DIAMOND_RING(43, 85, 27, Items.DIAMOND_RING_1643, Items.DIAMOND_1601, Items.GOLD_BAR_2357),
    DRAGONSTONE_RING(55, 100, 29, Items.DRAGONSTONE_RING_1645, Items.DRAGONSTONE_1615, Items.GOLD_BAR_2357),
    ONYX_RING(67, 115, 31, Items.ONYX_RING_6575, Items.ONYX_6573, Items.GOLD_BAR_2357),

    GOLD_NECKLACE(6, 20, 41, Items.GOLD_NECKLACE_1654, Items.GOLD_BAR_2357),
    SAPPHIRE_NECKLACE(22, 55, 43, Items.SAPPHIRE_NECKLACE_1656, Items.SAPPHIRE_1607, Items.GOLD_BAR_2357),
    EMERALD_NECKLACE(29, 60, 45, Items.EMERALD_NECKLACE_1658, Items.EMERALD_1605, Items.GOLD_BAR_2357),
    RUBY_NECKLACE(40, 75, 47, Items.RUBY_NECKLACE_1660, Items.RUBY_1603, Items.GOLD_BAR_2357),
    PERFECT_NECKLACE(40, 75, 47, Items.PERFECT_NECKLACE_774, Items.RUBY_1603, Items.PERFECT_GOLD_BAR_2365),
    DIAMOND_NECKLACE(56, 90, 49, Items.DIAMOND_NECKLACE_1662, Items.DIAMOND_1601, Items.GOLD_BAR_2357),
    DRAGONSTONE_NECKLACE(72, 105, 51, Items.DRAGON_NECKLACE_1664, Items.DRAGONSTONE_1615, Items.GOLD_BAR_2357),
    ONYX_NECKLACE(82, 120, 53, Items.ONYX_NECKLACE_6577, Items.ONYX_6573, Items.GOLD_BAR_2357),
    SLAYER_RING(75, 15, 34, Items.RING_OF_SLAYING_8_13281, Items.ENCHANTED_GEM_4155, Items.GOLD_BAR_2357),

    GOLD_AMULET(8, 30, 60, Items.GOLD_AMULET_1673, Items.GOLD_BAR_2357),
    SAPPHIRE_AMULET(24, 63, 62, Items.SAPPHIRE_AMULET_1675, Items.SAPPHIRE_1607, Items.GOLD_BAR_2357),
    EMERALD_AMULET(31, 70, 64, Items.EMERALD_AMULET_1677, Items.EMERALD_1605, Items.GOLD_BAR_2357),
    RUBY_AMULET(50, 85, 66, Items.RUBY_AMULET_1679, Items.RUBY_1603, Items.GOLD_BAR_2357),
    DIAMOND_AMULET(70, 100, 68, Items.DIAMOND_AMULET_1681, Items.DIAMOND_1601, Items.GOLD_BAR_2357),
    DRAGONSTONE_AMULET(80, 150, 70, Items.DRAGONSTONE_AMMY_1683, Items.DRAGONSTONE_1615, Items.GOLD_BAR_2357),
    ONYX_AMULET(90, 165, 72, Items.ONYX_AMULET_6579, Items.ONYX_6573, Items.GOLD_BAR_2357),

    GOLD_BRACELET(7, 25, 79, Items.GOLD_BRACELET_11069, Items.GOLD_BAR_2357),
    SAPPHIRE_BRACELET(23, 60, 81, Items.SAPPHIRE_BRACELET_11072, Items.SAPPHIRE_1607, Items.GOLD_BAR_2357),
    EMERALD_BRACELET(30, 65, 83, Items.EMERALD_BRACELET_11076, Items.EMERALD_1605, Items.GOLD_BAR_2357),
    RUBY_BRACELET(42, 80, 85, Items.RUBY_BRACELET_11085, Items.RUBY_1603, Items.GOLD_BAR_2357),
    DIAMOND_BRACELET(58, 95, 87, Items.DIAMOND_BRACELET_11092, Items.DIAMOND_1601, Items.GOLD_BAR_2357),
    DRAGONSTONE_BRACELET(74, 110, 89, Items.DRAGON_BRACELET_11115, Items.DRAGONSTONE_1615, Items.GOLD_BAR_2357),
    ONYX_BRACELET(84, 125, 91, Items.ONYX_BRACELET_11130, Items.ONYX_6573, Items.GOLD_BAR_2357);

    /**
     * Converts the integer experience to a double.
     */
    val experience: Double = experience.toDouble()
    val buttonId: Int get() = componentId + 1

    val mould: Int = when {
        name.contains("RING") -> RING_MOULD
        name.contains("NECKLACE") -> NECKLACE_MOULD
        name.contains("AMULET") -> AMULET_MOULD
        name.contains("BRACELET") -> BRACELET_MOULD
        else -> -1
    }

    val placeholder: Int = when (mould) {
        RING_MOULD -> Items.RING_PICTURE_1647
        NECKLACE_MOULD -> Items.NECKLACE_PICTURE_1666
        AMULET_MOULD -> Items.AMULET_PICTURE_1685
        BRACELET_MOULD -> Items.BRACELET_PICTURE_11067
        else -> -1
    }

    companion object {
        internal val definitions = values()
        private val productMap = definitions.associateBy { it.productId }
        private val byButton = definitions.groupBy { it.buttonId }

        fun forButton(player: Player, button: Int): Jewellery? {
            val products = byButton[button] ?: return null
            return if (products.size > 1 && inInventory(player, PERFECT_GOLD_BAR)) {
                products.last()
            } else {
                products.first()
            }
        }

        /**
         * Gets a [Jewellery] by product item id.
         * @param id the item id.
         * @return The matching [Jewellery] or null if not found.
         */
        @JvmStatic
        fun forProduct(id: Int): Jewellery? {
            return productMap[id]
        }
    }
}

/**
 * Base item ids for crafting.
 */
internal const val GOLD_BAR: Int = Items.GOLD_BAR_2357
internal const val PERFECT_GOLD_BAR: Int = Items.PERFECT_GOLD_BAR_2365
internal const val SAPPHIRE: Int = Items.SAPPHIRE_1607
internal const val EMERALD: Int = Items.EMERALD_1605
internal const val RUBY: Int = Items.RUBY_1603
internal const val DIAMOND: Int = Items.DIAMOND_1601
internal const val DRAGONSTONE: Int = Items.DRAGONSTONE_1615
internal const val ONYX: Int = Items.ONYX_6573

/**
 * Base moulds for crafting.
 */
internal const val RING_MOULD: Int = Items.RING_MOULD_1592
internal const val AMULET_MOULD: Int = Items.AMULET_MOULD_1595
internal const val NECKLACE_MOULD: Int = Items.NECKLACE_MOULD_1597
internal const val BRACELET_MOULD: Int = Items.BRACELET_MOULD_11065
