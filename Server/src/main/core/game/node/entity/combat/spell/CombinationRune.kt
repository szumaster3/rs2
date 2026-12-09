package core.game.node.entity.combat.spell

import shared.consts.Items

/**
 * Represents combination runes used by Magic and Runecrafting.
 * @author Vexia (original Runecrafting definition)
 */
enum class CombinationRune(
    val id: Int,
    val level: Int,
    val experience: Double,
    private vararg val types: Runes,
) {
    LAVA_RUNE(Items.LAVA_RUNE_4699, 23, 10.0, Runes.FIRE_RUNE, Runes.EARTH_RUNE),
    STEAM_RUNE(Items.STEAM_RUNE_4694, 19, 9.3, Runes.FIRE_RUNE, Runes.WATER_RUNE),
    MIST_RUNE(Items.MIST_RUNE_4695, 6, 8.0, Runes.WATER_RUNE, Runes.AIR_RUNE),
    DUST_RUNE(Items.DUST_RUNE_4696, 10, 8.3, Runes.AIR_RUNE, Runes.EARTH_RUNE),
    SMOKE_RUNE(Items.SMOKE_RUNE_4697, 15, 8.5, Runes.FIRE_RUNE, Runes.AIR_RUNE),
    MUD_RUNE(Items.MUD_RUNE_4698, 13, 9.3, Runes.EARTH_RUNE, Runes.WATER_RUNE),
    ELEMENTAL_RUNE(Items.ELEMENTAL_RUNE_12850, 0, 0.0, Runes.AIR_RUNE, Runes.WATER_RUNE, Runes.EARTH_RUNE, Runes.FIRE_RUNE),
    CATALYTIC_RUNE(Items.CATALYTIC_RUNE_12851, 0, 0.0, Runes.MIND_RUNE, Runes.CHAOS_RUNE, Runes.DEATH_RUNE, Runes.BLOOD_RUNE, Runes.SOUL_RUNE, Runes.ASTRAL_RUNE);

    companion object {
        private val combinations = values()
        private val byRune = buildMap<Runes, List<CombinationRune>> {
            for (rune in Runes.values()) {
                val eligible = combinations.filter { rune in it.types }
                if (eligible.isNotEmpty()) put(rune, eligible)
            }
        }
        private val byCraftingRunes = buildMap {
            for (combination in combinations) {
                if (combination.level == 0) continue
                val first = combination.types[0]
                val second = combination.types[1]
                put(first to second, combination)
                put(second to first, combination)
            }
        }

        /**
         * Gets combination runes that can substitute the specified rune in consumption order.
         */
        fun eligibleFor(rune: Runes): List<CombinationRune> = byRune[rune].orEmpty()

        /**
         * Gets the craftable combination of two distinct base runes.
         */
        fun forCrafting(first: Runes, second: Runes): CombinationRune? = byCraftingRunes[first to second]
    }
}
