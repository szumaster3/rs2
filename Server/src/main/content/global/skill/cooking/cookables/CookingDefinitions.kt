package content.global.skill.cooking.cookables

/**
 * Defines a raw ingredient and its cooked and burnt products.
 */
internal data class CookableDefinition(
    val cooked: Int,
    val raw: Int,
    val burnt: Int,
    val level: Int,
    val experience: Double,
    val low: Int,
    val high: Int,
    val lowRange: Int,
    val highRange: Int,
    val stopBurning: Int? = null,
    val gauntletStopBurning: Int? = null,
    val rangeStopBurning: Int? = stopBurning,
    val lumbridgeStopBurning: Int? = rangeStopBurning
)

/**
 * Defines the ingredients and rewards for an item combination.
 */
internal data class RecipeDefinition(
    val ingredientID: Int,
    val secondaryID: Int,
    val productID: Int,
    val requiredLevel: Int = 1,
    val requiresKnife: Boolean = false,
    val message: String? = null,
    val xpReward: Double? = null,
    val returnsContainer: Int? = null
)

/**
 * Defines a brew and its normal and mature products.
 */
internal data class BrewDefinition(
    val displayName: String,
    val itemID: Int,
    val requiredLevel: Int,
    val productID: IntArray,
    val levelXP: Double,
    val vatVarBitOffset: Int,
    val barrelVarBitOffset: Int,
    val ingredientAmount: Int = 4
)
