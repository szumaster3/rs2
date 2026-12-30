package content.region.fremennik.rellekka.quest.fremennik_trials.plugin

import content.data.GameAttributes
import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Components

/**
 * Handles the lock interface for the Seer's riddle door in the Fremennik Trials quest.
 */
class SeerLockInterface : InterfaceListener {

    /**
     * List of available letters A-Z.
     */
    private val letters = ('A'..'Z').toList()

    /**
     * Button ids to cycle the letters backward (A -> Z).
     */
    private val letterBacks = listOf(39, 35, 31, 27)

    /**
     * Button ids to cycle the letters forward (Z -> A).
     */
    private val letterForwards = listOf(40, 36, 32, 28)

    /**
     * Button id to submit the selected combination.
     */
    private val enterButton = 1

    /**
     * Seers interface id.
     */
    private val doorLockInterface = Components.SEER_COMBOLOCK_298

    override fun defineInterfaceListeners() {
        onOpen(doorLockInterface) { player, _ ->
            if (player.interfaceManager.isResizable && player.interfaceManager.overlay == null) {
                openOverlay(player, Components.TOTAL_BLACKNESS_333)
                setAttribute(player, "seer-lock-overlay", true)
            }
            resetPlayerAttributes(player)
            return@onOpen true
        }

        onClose(doorLockInterface) { player, _ ->
            if (getAttribute(player, "seer-lock-overlay", false) &&
                player.interfaceManager.overlay?.id == Components.TOTAL_BLACKNESS_333
            ) closeOverlay(player)
            removeAttribute(player, "seer-lock-overlay")
            clearPlayerAttributes(player)
            return@onClose true
        }

        onNative(doorLockInterface) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            if (buttonID != enterButton && buttonID !in letterBacks && buttonID !in letterForwards) return@onNative false
            handleButtonClick(player, buttonID)
            true
        }
    }

    private fun resetPlayerAttributes(player: Player) {
        (618..621).forEach { setVarc(player, it, 0) }
        sendIfaceSettings(player, 0, 2, doorLockInterface, 0, 1)
        (1..4).forEach { setAttribute(player, "riddle-letter-$it", 0) }
    }

    private fun clearPlayerAttributes(player: Player) {
        (1..4).forEach { removeAttribute(player, "riddle-letter-$it") }
    }

    private fun handleButtonClick(player: Player, buttonID: Int) {
        when (buttonID) {
            in letterBacks -> updateLetter(player, letterBacks.indexOf(buttonID), -1)
            in letterForwards -> updateLetter(player, letterForwards.indexOf(buttonID), 1)
            enterButton -> checkRiddleSolution(player)
        }
    }

    private fun updateLetter(player: Player, index: Int, change: Int) {
        val letterKey = "riddle-letter-${index + 1}"
        val currentValue = getAttribute(player, letterKey, 0)
        setAttribute(player, letterKey, Math.floorMod(currentValue + change, letters.size))
    }

    private fun checkRiddleSolution(player: Player) {
        val lettersSelected = (1..4).map { letters[getAttribute(player, "riddle-letter-$it", 0)] }
        val riddleAnswers = listOf("LIFE", "MIND", "TIME", "WIND")

        val currentRiddle = getAttribute(player, GameAttributes.QUEST_VIKING_PEER_RIDDLE, -1)
        if (getAttribute(player, GameAttributes.QUEST_VIKING_PEER_START, false) &&
            lettersSelected.joinToString("") == riddleAnswers.getOrNull(currentRiddle)
        ) {
            sendMessage(player, "You have solved the riddle!")
            removeAttribute(player, GameAttributes.QUEST_VIKING_PEER_RIDDLE)
            setAttribute(player, GameAttributes.QUEST_VIKING_PEER_RIDDLE_SOLVED, true)
        } else {
            sendMessage(player, "You have failed to solve the riddle.")
        }
        closeInterface(player)
    }
}
