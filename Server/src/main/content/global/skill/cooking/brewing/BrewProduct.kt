package content.global.skill.cooking.brewing

import content.global.skill.cooking.cookables.Ales
import content.global.skill.cooking.cookables.BrewDefinition
import content.global.skill.cooking.cookables.Cider

/**
 * @author GregF, Makar, Bishop
 */
enum class BrewProduct(
    val displayName: String,
    val itemID: Int,
    val requiredLevel: Int,
    val productID: IntArray,
    val levelXP: Double,
    val vatVarBitOffset: Int,
    val barrelVarBitOffset: Int,
    val ingredientAmount: Int = 4
) {
    DWARVEN_STOUT(Ales.DWARVEN_STOUT),
    ASGARNIAN_ALE(Ales.ASGARNIAN_ALE),
    GREENMANS_ALE(Ales.GREENMANS_ALE),
    WIZARD_BOMB(Ales.WIZARD_BOMB),
    DRAGON_BITTER(Ales.DRAGON_BITTER),
    MOONLIGHT_MEAD(Ales.MOONLIGHT_MEAD),
    AXEMANS_FOLLY(Ales.AXEMANS_FOLLY),
    CHEFS_DELIGHT(Ales.CHEFS_DELIGHT),
    SLAYERS_RESPITE(Ales.SLAYERS_RESPITE),
    CIDER(Cider.CIDER),
    KELDA_STOUT(Ales.KELDA_STOUT);

    private constructor(definition: BrewDefinition) : this(
        definition.displayName,
        definition.itemID,
        definition.requiredLevel,
        definition.productID,
        definition.levelXP,
        definition.vatVarBitOffset,
        definition.barrelVarBitOffset,
        definition.ingredientAmount
    )


    companion object {
        private val all = values()
        private val byIngredient = all.reversed().associateBy { it.itemID }
        private val ingredients = all.map { it.itemID }.toIntArray()

        /**
         * Returns a brew product by its persisted ordinal.
         */
        internal fun forOrdinal(ordinal: Int): BrewProduct = all[ordinal]

        internal fun forOrdinalOrNull(ordinal: Int): BrewProduct? = all.getOrNull(ordinal)

        fun getIngredients(): IntArray {
            return ingredients.copyOf()
        }

        fun getBrewable(itemId: Int): BrewProduct? {
            return byIngredient[itemId]
        }

    }

}