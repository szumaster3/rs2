package content.global.random.event.surprise_exam

import content.data.GameAttributes
import core.api.closeInterface
import core.api.getAttribute
import core.api.openDialogue
import core.api.sendMessage
import core.game.interaction.InterfaceListener
import core.game.node.entity.npc.NPC
import shared.consts.Components
import shared.consts.NPCs

/**
 * Represents the pattern recognition interface for surprise exam random event.
 */
class PatternRecognitionInterface : InterfaceListener {
    val COMPONENT = Components.PATTERN_NEXT_103

    override fun defineInterfaceListeners() {
        onNative(COMPONENT) { player, _, operation, buttonID, slot, _ ->
            if (operation != 0 || slot != -1 || buttonID !in 10..13) return@onNative false
            val index = buttonID - 10
            val correctIndex = getAttribute(player, GameAttributes.RE_PATTERN_INDEX, 0)
            sendMessage(player, "Pick the object that should come next in the pattern.")
            closeInterface(player)
            if (index == correctIndex) {
                player.incrementAttribute(GameAttributes.RE_PATTERN_CORRECT)
                val done = getAttribute(player, GameAttributes.RE_PATTERN_CORRECT, 0) == 3
                openDialogue(
                    player,
                    MordautDialogue(examComplete = done, questionCorrect = true, fromInterface = true),
                    NPC(NPCs.MR_MORDAUT_6117),
                )
            } else {
                openDialogue(
                    player,
                    MordautDialogue(examComplete = false, questionCorrect = false, fromInterface = true),
                    NPC(NPCs.MR_MORDAUT_6117),
                )
            }
            return@onNative true
        }

        onOpen(COMPONENT) { player, component ->
            component.afterOpen = { SurpriseExamUtils.generateInterface(player) }
            return@onOpen true
        }
    }
}
