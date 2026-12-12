package core.game.dialogue

import core.api.sendInputDialogue
import core.api.setVarc
import core.game.node.item.Item
import core.game.dialogue.SkillDialogueHandler.SkillDialogue
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.Components
import shared.consts.Vars

/**
 * Represents the dialogue plugin used to automatically handle skill dialogues with creation amounts.
 * @author Vexia
 */
@Initializable
class SkillDialoguePlugin(player: Player? = null) : Dialogue(player) {

    private lateinit var handler: SkillDialogueHandler
    private var mode = 0
    override fun newInstance(player: Player?): Dialogue = SkillDialoguePlugin(player)

    override fun open(vararg args: Any?): Boolean {
        handler = args.firstOrNull() as? SkillDialogueHandler ?: return false
        val type = handler.type ?: return false
        if (handler.data.size !in 1..6 || handler.data.any { it !is Item }) return false
        mode = when (type) {
            SkillDialogue.COOK_ONE_OPTION -> 101
            SkillDialogue.WIDE_TWO_OPTION -> 102
            SkillDialogue.ROAST_ONE_OPTION -> 103
            SkillDialogue.OFFER_ONE_OPTION -> 104
            SkillDialogue.ONE_OPTION -> if (handler.data.size == 1) 100 else handler.data.size
            else -> handler.data.size
        }
        if ((mode in 100..104 && mode != 102 && handler.data.size != 1) ||
            (mode == 102 && handler.data.size != 2)) return false
        val products = handler.productNames()
        setVarc(player, Vars.VARC_SKILL_DIALOGUE_MODE_754, mode)
        player.packetDispatch.sendVarcString(131, handler.amountTitle ?: "What would you like to make?")
        for ((index, name) in products.withIndex()) {
            setVarc(player, 755 + index, (handler.data[index] as Item).id)
            player.packetDispatch.sendVarcString(132 + index, name)
        }
        player.interfaceManager.openChatbox(PRODUCTION)
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        if (interfaceId != PRODUCTION) return false
        // DialogueInterpreter subtracts one from the pause-button child in script952.
        val child = buttonId + 1
        val first = when (child) {
            in 21..26 -> 21
            in 27..32 -> 27
            in 33..38 -> 33
            in 39..44 -> 39
            else -> return false
        }
        val index = child - first
        if (index !in handler.data.indices) return false
        val makeAll = mode in 100..104 && mode != 102
        if (first == 21 && mode == 1) return false
        end()
        if (player.dialogueInterpreter.dialogue != null) return false
        when (first) {
            39 -> handler.create(1, index)
            33 -> handler.create(5, index)
            27 -> {
                val amount = if (makeAll) handler.getAll(index) else 10
                if (amount > 0) handler.create(amount, index)
            }
            21 -> {
                sendInputDialogue(player, true, "Enter the amount:") { value ->
                    val input = when (value) {
                        is String -> value.toIntOrNull()
                        is Number -> value.toInt()
                        else -> null
                    }
                    if (input != null && input > 0) handler.create(input, index)
                }
            }
        }
        return true
    }

    private companion object {
        const val PRODUCTION = Components.SKILL_DIALOGUE_513
    }

    override fun getIds(): IntArray = intArrayOf(SkillDialogueHandler.SKILL_DIALOGUE)
}
