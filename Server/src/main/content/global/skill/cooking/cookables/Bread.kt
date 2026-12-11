package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Bread baking recipes.
 */
internal object Bread {
    val BREAD = CookableDefinition(Items.BREAD_2309, Items.BREAD_DOUGH_2307, Items.BURNT_BREAD_2311, 1, 40.0, 118, 492, 118, 492, stopBurning = 38, lumbridgeStopBurning = 34)
    val PITTA_BREAD = CookableDefinition(Items.PITTA_BREAD_1865, Items.PITTA_DOUGH_1863, Items.BURNT_PITTA_BREAD_1867, 58, 40.0, 118, 492, 118, 492, stopBurning = 38)
}
