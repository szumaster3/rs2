package core.game.dialogue

import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.StringUtils

/**
 * Handles item quantity dialogue data and runs the selected action.
 * @author Vexia
 */
open class SkillDialogueHandler(val player: Player, val type: SkillDialogue?, vararg data: Any) {
    @Suppress("UNCHECKED_CAST")
    val data: Array<Any> = data as Array<Any>
    open val amountTitle: String? = null
    open val sellAll: Boolean = false

    fun open() = player.dialogueInterpreter.open(SKILL_DIALOGUE, this)

    open fun create(amount: Int, index: Int) = Unit

    open fun getAll(index: Int): Int = player.inventory.getAmount(data[index] as Item)

    protected open fun getName(item: Item): String = when (type) {
        SkillDialogue.SELL_OPTION -> if (data.size == 1) "Sell" else item.name
        SkillDialogue.TWO_OPTION,
        SkillDialogue.WIDE_TWO_OPTION,
        SkillDialogue.FIVE_OPTION ->
            StringUtils.formatDisplayName(item.name.replace("Unfired", ""))

        else -> item.name
    }

    internal fun productNames(): List<String> =
        data.map { getName(it as Item) }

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
        WIDE_TWO_OPTION,
        ROAST_ONE_OPTION,
        OFFER_ONE_OPTION,
        SELL_OPTION,
    }

    companion object {
        const val SKILL_DIALOGUE = 3 shl 16
    }
}
