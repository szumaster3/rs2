package content.global.ame.event.certer_brothers

import content.data.GameAttributes
import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.system.timer.impl.AntiMacro
import shared.consts.Components
import shared.consts.Vars

class CerterInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onOpen(INTERFACE) { player, component ->
            generateQuestion(player)
            runTask(player, 1) {
                if (player.interfaceManager.opened !== component) return@runTask
                sendIfaceSettings(player, SELECT, QUESTION, INTERFACE, 0, 2)
                // Child 5 has a client-side Change spin hook.
                sendIfaceSettings(player, SELECT, QUESTION, INTERFACE, 5, 5)
            }
            true
        }

        onNative(INTERFACE) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1) return@onNative false
            val answer = when {
                button in 4..6 && slot == -1 -> button - 4
                button == QUESTION && slot in 0..2 -> slot
                else -> return@onNative false
            }
            val correctAnswer = getAttribute(player, GameAttributes.CERTER_INDEX, -1)
            if (correctAnswer !in 0..2) return@onNative false
            val npc = AntiMacro.getEventNpc(player) ?: return@onNative false
            if (player.interfaceManager.close()) {
                setAttribute(player, GameAttributes.CERTER_CORRECT, correctAnswer == answer)
                player.dialogueInterpreter.open(CerterBrothersDialogue(false), npc)
            }
            true
        }

        onClose(INTERFACE) { player, _ ->
            removeAttribute(player, GameAttributes.CERTER_INDEX)
            true
        }
    }

    private fun generateQuestion(player: Player) {
        val answers = Figure.values().toList().shuffled().take(3)
        val correct = answers.indices.random()
        setAttribute(player, GameAttributes.CERTER_INDEX, correct)

        // macro_certers_init reads the option indices from enum_2224 and selects enum_2225 when 5857 is zero.
        ANSWER_VARBITS.forEachIndexed { index, varbit -> setVarbit(player, varbit, answers[index].ordinal) }
        setVarbit(player, Vars.VARBIT_CERTER_MODEL_CATEGORY_5857, 0)
        setVarbit(player, Vars.VARBIT_CERTER_CORRECT_MODEL_INDEX_5862, answers[correct].modelIndex)
        // These offsets centre the preview. The spinner uses them for rotation speed as well.
        setVarbit(player, Vars.VARBIT_CERTER_MODEL_X_OFFSET_5855, 5)
        setVarbit(player, Vars.VARBIT_CERTER_MODEL_Y_OFFSET_5859, 4)
        setVarbit(player, Vars.VARBIT_CERTER_MODEL_ROTATION_5861, 7)
        setVarbit(player, Vars.VARBIT_CERTER_MODEL_ZOOM_AND_ROTATION_MODE_5863, 1)
    }

    // Enum order follows enum_2224. Model indices follow enum_2225.
    // Verified against the decoded model meshes and the shapes shown by the 530 item models.
    private enum class Figure(val modelIndex: Int) {
        BATTLEAXE(2),
        FISH(3),
        BOWL(4),
        SHIELD(5),
        HELMET(6),
        RING(7),
        SHEARS(8),
        SWORD(0),
        SPADE(1),
    }

    private companion object {
        const val INTERFACE = Components.MACRO_CERTER_184
        const val QUESTION = 8
        val ANSWER_VARBITS = intArrayOf(5856, 5858, 5860)
        val SELECT = IfaceSettingsBuilder().enableOption(0).build()
    }
}
