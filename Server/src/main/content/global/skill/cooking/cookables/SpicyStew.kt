package content.global.skill.cooking.cookables

import core.game.node.entity.skill.Skills
import shared.consts.Items

/**
 * Stores spice quantities in the item charge so each stew retains its recipe.
 */
internal object SpicyStew {
    private const val CHARGE_MARKER = 0x4000
    private const val DOSE_MASK = 3
    const val MAX_DOSES = 3
    const val LEVEL = 25

    val colours = arrayOf(
        intArrayOf(Items.RED_SPICE_4_7480, Items.RED_SPICE_3_7481, Items.RED_SPICE_2_7482, Items.RED_SPICE_1_7483),
        intArrayOf(Items.ORANGE_SPICE_4_7484, Items.ORANGE_SPICE_3_7485, Items.ORANGE_SPICE_2_7486, Items.ORANGE_SPICE_1_7487),
        intArrayOf(Items.BROWN_SPICE_4_7488, Items.BROWN_SPICE_3_7489, Items.BROWN_SPICE_2_7490, Items.BROWN_SPICE_1_7491),
        intArrayOf(Items.YELLOW_SPICE_4_7492, Items.YELLOW_SPICE_3_7493, Items.YELLOW_SPICE_2_7494, Items.YELLOW_SPICE_1_7495)
    )

    val skills = arrayOf(
        intArrayOf(Skills.ATTACK, Skills.DEFENCE, Skills.STRENGTH, Skills.RANGE, Skills.MAGIC),
        intArrayOf(Skills.CONSTRUCTION, Skills.COOKING, Skills.CRAFTING, Skills.FLETCHING, Skills.RUNECRAFTING, Skills.SMITHING),
        intArrayOf(Skills.FARMING, Skills.FISHING, Skills.FIREMAKING, Skills.HERBLORE, Skills.MINING, Skills.WOODCUTTING),
        intArrayOf(Skills.AGILITY, Skills.PRAYER, Skills.SLAYER, Skills.THIEVING, Skills.HUNTER)
    )

    fun doses(charge: Int, colour: Int): Int {
        if (charge and 0xFF00 != CHARGE_MARKER) return 0
        return (charge shr (colour * 2)) and DOSE_MASK
    }

    fun addDose(charge: Int, colour: Int): Int? {
        if (doses(charge, colour) >= MAX_DOSES) return null
        val packed = if (charge and 0xFF00 == CHARGE_MARKER) charge else CHARGE_MARKER
        return packed + (1 shl (colour * 2))
    }
}
