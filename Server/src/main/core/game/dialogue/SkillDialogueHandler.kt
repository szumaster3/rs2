package core.game.dialogue

import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.StringUtils

/**
 * Handles production dialogue data and runs the selected recipe.
 * @author Vexia
 */
open class SkillDialogueHandler(val player: Player, val type: SkillDialogue?, vararg data: Any) {
    @Suppress("UNCHECKED_CAST")
    val data: Array<Any> = data as Array<Any>
    open val amountTitle: String? = null

    fun open() = player.dialogueInterpreter.open(SKILL_DIALOGUE, this)

    open fun create(amount: Int, index: Int) = Unit

    open fun getAll(index: Int): Int = player.inventory.getAmount(data[index] as Item)

    protected open fun getName(item: Item): String = StringUtils.formatDisplayName(item.name.replace("Unfired", ""))

    internal fun productNames(): List<String> = data.map { value ->
        val item = value as Item
        when (type) {
            SkillDialogue.TWO_OPTION, SkillDialogue.WIDE_TWO_OPTION, SkillDialogue.FIVE_OPTION -> getName(item)
            else -> item.name
        }
    }

    /**
     * @author 'Vexia
     */
    enum class SkillDialogue {
        ONE_OPTION,
        MAKE_SET_ONE_OPTION,
        TWO_OPTION,
        THREE_OPTION,
        FOUR_OPTION,
        FIVE_OPTION,
        SIX_OPTION,
        COOK_ONE_OPTION,
        /*
         * Two-product layout (varc 754 = 102) with 200 x 105 panels at x offsets -100 and +100.
         * Uses the same Make 1/5/10/X operations as TWO_OPTION (CS2 951/952).
         * No specific recipe is identified by the client scripts.
         */
        WIDE_TWO_OPTION,
        ROAST_ONE_OPTION,
        OFFER_ONE_OPTION,
    }

    companion object {
        const val SKILL_DIALOGUE = 3 shl 16
    }
}
