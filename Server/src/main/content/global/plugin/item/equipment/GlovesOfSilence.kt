package content.global.plugin.item.equipment

import core.api.*
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items

/**
 * Gloves of silence manager.
 */
object GlovesOfSilence {

    const val ITEM_ID = Items.GLOVES_OF_SILENCE_10075

    private const val MAX_FAILURES = 50
    private const val ATTRIBUTE = "/save:gloves-of-silence-failures"

    fun getFailures(player: Player): Int =
        getAttribute(player, ATTRIBUTE, 0).coerceIn(0, MAX_FAILURES)

    private fun setFailures(player: Player, amount: Int) {
        setAttribute(player, ATTRIBUTE, amount.coerceIn(0, MAX_FAILURES))
    }

    fun getRemainingUses(player: Player): Int =
        MAX_FAILURES - getFailures(player)

    fun isDamaged(player: Player): Boolean =
        getFailures(player) > 0

    fun onFailedPickpocket(player: Player, item: Item): Boolean {
        if (item.id != ITEM_ID) return false

        val failures = (getFailures(player) + 1).coerceAtMost(MAX_FAILURES)

        if (failures >= MAX_FAILURES) {
            val removed = if (inEquipment(player, ITEM_ID, 1)) {
                removeItem(player, item, Container.EQUIPMENT)
            } else {
                inventoryTransaction(player) {
                    removeFromSlot(item)
                }
            }

            if (removed) {
                setFailures(player, 0)
                return true
            }
        }

        setFailures(player, failures)
        return false
    }

    fun repair(player: Player) {
        setFailures(player, 0)
    }

    fun getConditionMessage(player: Player): String =
        when (getFailures(player)) {
            0 -> "These gloves are new."
            in 1..10 -> "These gloves are in good condition."
            in 11..20 -> "These gloves are starting to look quite shabby."
            in 21..30 -> "These gloves are starting to need repair."
            in 31..40 -> "These gloves are in need of repair."
            in 41..49 -> "These gloves are about to fall apart."
            else -> "These gloves are falling apart."
        }
}