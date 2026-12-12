package content.global.plugins.iface.bank

import core.api.*
import core.game.component.Component
import core.game.dialogue.FaceAnim
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author vddCore (original BankChargeInterface)
 * @author vddCore (original EniolaListener)
 */
class OuraniaBankPlugin : InteractionListener, InterfaceListener {

    override fun defineListeners() {

        /*
         * Handles interaction with zmi banker.
         */

        on(NPCs.ENIOLA_6362, IntType.NPC, "bank", "collect") { player, _ ->
            when (getUsedOption(player)) {
                "bank" -> openPayment(player, collect = false)
                "collect" -> openPayment(player, collect = true)
            }
            return@on true
        }
    }

    override fun defineInterfaceListeners() {

        /*
         * Handles rune payment when accessing the ZMI bank interface.
         */

        onNative(Components.RC_ZMI_RUNE_619) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.CONTINUE_INDEX || slot != -1) return@onNative false
            val runeItemId = BUTTON_TO_RUNE[buttonID] ?: return@onNative false
            val action = getAttribute(player, BANK_ACTION, "")
            if (action != "open" && action != "collect") return@onNative false

            if (!removeItem(player, Item(runeItemId, 20))) {
                sendNPCDialogue(player, NPCs.ENIOLA_6362, "You need at least 20 of that rune type to access your bank.", FaceAnim.NEUTRAL)
                return@onNative true
            }

            removeAttribute(player, BANK_ACTION)
            when (action) {
                "open" -> openBankAccount(player)
                "collect" -> openGrandExchangeCollectionBox(player)
            }
            return@onNative true
        }

        onClose(Components.RC_ZMI_RUNE_619) { player, _ ->
            removeAttribute(player, BANK_ACTION)
            true
        }
    }

    companion object {
        private const val BANK_ACTION = "zmi:bankaction"

        fun openPayment(player: Player, collect: Boolean) {
            if (player.interfaceManager.open(Component(Components.RC_ZMI_RUNE_619)) != null) {
                setAttribute(player, BANK_ACTION, if (collect) "collect" else "open")
            }
        }

        private val BUTTON_TO_RUNE = mapOf(
            28 to Items.AIR_RUNE_556,
            29 to Items.MIND_RUNE_558,
            30 to Items.WATER_RUNE_555,
            31 to Items.EARTH_RUNE_557,
            32 to Items.FIRE_RUNE_554,
            33 to Items.BODY_RUNE_559,
            34 to Items.COSMIC_RUNE_564,
            35 to Items.CHAOS_RUNE_562,
            36 to Items.ASTRAL_RUNE_9075,
            37 to Items.LAW_RUNE_563,
            38 to Items.DEATH_RUNE_560,
            39 to Items.BLOOD_RUNE_565,
            40 to Items.NATURE_RUNE_561,
            41 to Items.SOUL_RUNE_566,
        )
    }
}