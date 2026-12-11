package content.global.skill.cooking.cookables

import shared.consts.Items

/**
 * Snail cooking recipes.
 */
internal object Snails {
    val THIN_SNAIL = CookableDefinition(Items.THIN_SNAIL_MEAT_3369, Items.THIN_SNAIL_3363, Items.BURNT_SNAIL_3375, 12, 70.0, 93, 444, 93, 444, stopBurning = 47, lumbridgeStopBurning = 43)
    val LEAN_SNAIL = CookableDefinition(Items.LEAN_SNAIL_MEAT_3371, Items.LEAN_SNAIL_3365, Items.BURNT_SNAIL_3375, 17, 80.0, 85, 428, 93, 444, stopBurning = 47, rangeStopBurning = 50, lumbridgeStopBurning = 46)
    val FAT_SNAIL = CookableDefinition(Items.FAT_SNAIL_MEAT_3373, Items.FAT_SNAIL_3367, Items.BURNT_SNAIL_3375, 22, 95.0, 73, 402, 73, 402, stopBurning = 56, lumbridgeStopBurning = 51)
}
