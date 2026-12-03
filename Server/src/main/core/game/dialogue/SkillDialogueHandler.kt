package core.game.dialogue

import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.StringUtils

/**
 * Handles production dialogue data and runs the selected recipe.
 */
open class SkillDialogueHandler(val player: Player, val type: SkillDialogue?, vararg data: Any) {
    @Suppress("UNCHECKED_CAST")
    val data: Array<Any> = data as Array<Any>
    open val amountTitle: String? = null

    fun open() = player.dialogueInterpreter.open(SKILL_DIALOGUE, this)

    open fun create(amount: Int, index: Int) = Unit

    open fun getAll(index: Int): Int = player.inventory.getAmount(data[0] as Item)

    protected open fun getName(item: Item): String = StringUtils.formatDisplayName(item.name.replace("Unfired", ""))

    internal fun productNames(): List<String> = data.map { value ->
        val item = value as Item
        when (type) {
            SkillDialogue.TWO_OPTION, SkillDialogue.FIVE_OPTION -> getName(item)
            else -> item.name
        }
    }

    enum class SkillDialogue {
        ONE_OPTION,
        MAKE_SET_ONE_OPTION,
        TWO_OPTION,
        THREE_OPTION,
        FOUR_OPTION,
        FIVE_OPTION,
    }

    companion object {
        const val SKILL_DIALOGUE = 3 shl 16
    }
}
