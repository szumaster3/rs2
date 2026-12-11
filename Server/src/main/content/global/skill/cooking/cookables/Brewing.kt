package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Brewing ingredient recipes and cycle duration.
 */
internal object Brewing {
    val BARLEY_MALT = CookableDefinition(Items.BARLEY_MALT_6008, Items.BARLEY_6006, Items.BARLEY_MALT_6008, 1, 1.0, 0, 0, 0, 0)
    const val CYCLE_TICKS = 6 /*hours*/ * 60 /*minutes per hour*/ * 100 /*ticks per minute*/
}
