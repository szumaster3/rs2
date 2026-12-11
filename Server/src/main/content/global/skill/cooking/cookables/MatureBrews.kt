package content.global.skill.cooking.cookables

/**
 * Maturity roll parameters for brewing.
 */
internal object MatureBrews {
    fun rollBound(theStuff: Boolean): Int = if (theStuff) 2 else 20
}
