package content.global.plugins.`object`

import core.api.openBankAccount
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Scenery

private const val BANK_CHEST_42192 = 42192
private val BANK_CHESTS = intArrayOf(Scenery.BANK_CHEST_4483, Scenery.BANK_CHEST_21301, Scenery.BANK_CHEST_27663, BANK_CHEST_42192)

/**
 * @author vddCore (original BankChestListener)
 */
class BankChestOptionPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Bank chests scenery interaction.
         */

        defineInteraction(IntType.SCENERY, BANK_CHESTS, "bank", "use") { player, _, _ ->
            openBankAccount(player)
            return@defineInteraction true
        }
    }
}
