package content.global.skill.crafting

import shared.consts.Animations
import shared.consts.Items

/**
 * Represents different types of gems that can be cut.
 */
enum class Gem(
    val uncut: Int,
    val cut: Int,
    val animation: Int,
    val level: Int,
    val xp: Double,
    val baseCrushChance: Double = 0.0,
    val crushedXp: Double = 0.0,
) {
    OPAL(Items.UNCUT_OPAL_1625, Items.OPAL_1609, Animations.HUMAN_OPALCUTTING_890, 1, 15.0, 7.42, 3.8),
    JADE(Items.UNCUT_JADE_1627, Items.JADE_1611, Animations.HUMAN_JADECUTTING_891, 13, 20.0, 9.66, 5.0),
    RED_TOPAZ(Items.UNCUT_RED_TOPAZ_1629, Items.RED_TOPAZ_1613, Animations.HUMAN_REDTOPAZCUTTING_892, 16, 25.0, 9.2, 6.3),
    SAPPHIRE(Items.UNCUT_SAPPHIRE_1623, Items.SAPPHIRE_1607, Animations.HUMAN_SAPPHIRECUTTING_888, 20, 50.0),
    EMERALD(Items.UNCUT_EMERALD_1621, Items.EMERALD_1605, Animations.HUMAN_EMERALDCUTTING_889, 27, 67.5),
    RUBY(Items.UNCUT_RUBY_1619, Items.RUBY_1603, Animations.HUMAN_RUBYCUTTING_887, 34, 85.0),
    DIAMOND(Items.UNCUT_DIAMOND_1617, Items.DIAMOND_1601, Animations.HUMAN_DIAMONDCUTTING_886, 43, 107.5),
    DRAGONSTONE(Items.UNCUT_DRAGONSTONE_1631, Items.DRAGONSTONE_1615, Animations.HUMAN_DRAGONSTONECUTTING_885, 55, 137.5),
    ONYX(Items.UNCUT_ONYX_6571, Items.ONYX_6573, Animations.HUMAN_ONYXCUTTING_2717, 67, 167.5);

    companion object {
        private val byUncut = values().reversed().associateBy { it.uncut }

        fun forId(uncutId: Int): Gem? = byUncut[uncutId]
    }
}
