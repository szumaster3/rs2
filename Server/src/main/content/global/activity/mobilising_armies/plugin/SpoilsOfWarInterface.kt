package content.global.activity.mobilising_armies.plugin

import core.api.IfaceSettingsBuilder
import core.api.closeInterface
import core.api.getVarp
import core.api.itemDefinition
import core.api.openInterface
import core.api.sendIfaceSettings
import core.api.sendMessage
import core.api.sendString
import core.api.setVarc
import core.api.setVarp
import core.game.container.Container
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items

/**
 * Represents the Lord Marshal Brogan's spoils exchange.
 */
class SpoilsOfWarInterface : InterfaceListener {

    override fun defineInterfaceListeners() {
        onOpen(SPOILS_OF_WAR_ID) { player, component ->
            component.afterOpen = {
                if (hasRequiredRank(player)) {
                    refresh(player)
                } else {
                    closeInterface(player)
                    sendMessage(player, "You need a rank of at least 300 to purchase these spoils.")
                }
            }
            return@onOpen true
        }

        onNative(SPOILS_OF_WAR_ID) { player, _, operation, buttonId, slot, itemId ->
            if (player.interfaceManager.opened?.id != SPOILS_OF_WAR_ID) return@onNative true

            when (buttonId)
            {
                ITEMS_COMPONENT -> {
                    val stock = STOCK.getOrNull(slot) ?: return@onNative true
                    if (itemId != stock.displayId) return@onNative true
                    when (operation) {
                        InterfaceOperation.OP1 -> toggle(player, slot)
                        InterfaceOperation.OP2 -> sendMessage(player, itemDefinition(stock.displayId).examine)
                    }
                }

                in FIRST_SELECTION..LAST_SELECTION -> {
                    if (operation == InterfaceOperation.OP1) {
                        toggle(player, buttonId - FIRST_SELECTION)
                    }
                }

                BUY   -> if (operation == InterfaceOperation.OP1) buy(player)
                CLOSE_BUTTON -> if (operation == InterfaceOperation.OP1) closeInterface(player)
            }
            return@onNative true
        }

        onClose(SPOILS_OF_WAR_ID) { player, _ ->
            setSelection(player, 0)
            return@onClose true
        }
    }

    private fun refresh(player: Player) {
        setSelection(player, 0)

        // Script 2521 reads enum 1931 and varcs 876-880 to create the five item slots.
        STOCK.forEachIndexed { slot, stock ->
            setVarc(player, FIRST_AMOUNT_VARC + slot, stock.amount)
        }
        setVarc(player, STOCK_ENUM_VARC, STOCK_ENUM)
        player.packetDispatch.sendRunScript(POPULATE_SCRIPT, "")

        val settings = IfaceSettingsBuilder()
            .enableOptions(InterfaceOperation.OP1, InterfaceOperation.OP2)
            .build()
        sendIfaceSettings(player, settings, ITEMS_COMPONENT, SPOILS_OF_WAR_ID, 0, STOCK.lastIndex)

        updateCredits(player)
        sendString(player, format(COST), SPOILS_OF_WAR_ID, PRICE)
    }

    private fun toggle(player: Player, slot: Int) {
        val selected = getSelection(player)
        val bit = 1 shl slot

        if ((selected and bit) == 0 && Integer.bitCount(selected) >= REQ_SELECTIONS) {
            sendMessage(player, "You can only select three items.")
            return
        }

        setSelection(player, selected xor bit)
    }

    private fun buy(player: Player) {
        if (!hasRequiredRank(player)) {
            sendMessage(player, "You need a rank of at least 300 to purchase these spoils.")
            return
        }

        val selected = getSelection(player)
        if (Integer.bitCount(selected) != REQ_SELECTIONS) {
            sendMessage(player, "Please pick 3 of the 5 items.")
            return
        }

        val credits = getVarp(player, CREDITS_VARP)
        if (credits < COST) {
            sendMessage(player, "You don't have enough reward credits.")
            updateCredits(player)
            return
        }

        val rewards = STOCK.filterIndexed { slot, _ ->
            (selected and (1 shl slot)) != 0
        }.map { it.createItem() }

        val inventory = player.inventory
        val simulation = Container(inventory.capacity())
        simulation.addAll(inventory)
        if (!rewards.all { simulation.hasSpaceFor(it) && simulation.add(it, false) }) {
            sendMessage(player, "You don't have enough inventory space.")
            return
        }

        val before = rewards.associate { it.id to inventory.getAmount(it) }
        val added = rewards.all { item ->
            inventory.add(item, false) &&
                inventory.getAmount(item) - before.getValue(item.id) == item.amount
        }

        if (!added) {
            // Revert only the items added by this attempt; no credits were deducted.
            rewards.forEach { item ->
                val gained = inventory.getAmount(item) - before.getValue(item.id)
                if (gained > 0) inventory.remove(Item(item.id, gained), false)
            }
            inventory.update()
            sendMessage(player, "The purchase could not be completed.")
            return
        }

        setVarp(player, CREDITS_VARP, credits - COST, true)
        inventory.update()
        setSelection(player, 0)
        closeInterface(player)
        sendMessage(player, "You have purchased your spoils of war.")
    }

    private fun updateCredits(player: Player) {
        sendString(player, format(getVarp(player, CREDITS_VARP)), SPOILS_OF_WAR_ID, CREDITS)
    }

    /*
     * Varbits 6375-6379 occupy bits 27-31 of varp 1451.
     * Preserve its other fields when updating the selection.
     */

    private fun getSelection(player: Player): Int =
        (getVarp(player, SELECTION_VARP) ushr SELECTION_SHIFT) and SELECTION_MASK

    private fun setSelection(player: Player, selection: Int) {
        val previous = getVarp(player, SELECTION_VARP)
        val mask = SELECTION_MASK shl SELECTION_SHIFT
        val updated = (previous and mask.inv()) or ((selection and SELECTION_MASK) shl SELECTION_SHIFT)
        setVarp(player, SELECTION_VARP, updated, player.saveVarp[SELECTION_VARP] == true)
    }

    companion object {
        const val SPOILS_OF_WAR_ID          = 848

        private const val CLOSE_BUTTON      = 15
        private const val ITEMS_COMPONENT   = 2
        private const val FIRST_SELECTION   = 26
        private const val LAST_SELECTION    = 30
        private const val CREDITS           = 33
        private const val PRICE             = 35
        private const val BUY               = 37

        private const val RANK_VARP         = 1447
        private const val CREDITS_VARP      = 1448
        private const val SELECTION_VARP    = 1451
        private const val SELECTION_SHIFT   = 27
        private const val SELECTION_MASK    = 0x1F

        private const val STOCK_ENUM_VARC   = 875
        private const val FIRST_AMOUNT_VARC = 876
        private const val STOCK_ENUM        = 1931
        private const val POPULATE_SCRIPT   = 2521

        private const val REQUIRED_RANK     = 300
        private const val REQ_SELECTIONS    = 3
        private const val COST              = 80_000

        private val STOCK = SpoilsOfWarStock.values()

        private fun hasRequiredRank(player: Player): Boolean = getVarp(player, RANK_VARP) >= REQUIRED_RANK

        private fun format(value: Int): String = String.format("%,d", value)

        @JvmStatic
        fun openFor(player: Player) {
            if (!hasRequiredRank(player)) {
                sendMessage(player, "You need a rank of at least 300 to purchase these spoils.")
                return
            }
            openInterface(player, SPOILS_OF_WAR_ID)
        }
    }
}

/**
 * Represents the Spoils Of War item stock.
 *
 * @param rewardId The item granted by the purchase (noted where applicable).
 * @param displayId The item displayed by script 2521.
 * @param amount The number of items granted.
 */
private enum class SpoilsOfWarStock(
    val rewardId: Int,
    val displayId: Int,
    val amount: Int,
) {
    ADAMANTITE_ORE(Items.ADAMANTITE_ORE_450, Items.ADAMANTITE_ORE_449, 18),
    WILLOW_LOGS(Items.WILLOW_LOGS_1520,      Items.WILLOW_LOGS_1519, 2424),
    ADAMANT_BAR(Items.ADAMANTITE_BAR_2362,   Items.ADAMANTITE_BAR_2361, 8),
    GRIMY_TOADFLAX(Items.GRIMY_TOADFLAX_3050,Items.GRIMY_TOADFLAX_3049, 6),
    CACTUS_SEED(Items.CACTUS_SEED_5280,      Items.CACTUS_SEED_5280, 3809),
    ;

    fun createItem(): Item = Item(rewardId, amount)
}
