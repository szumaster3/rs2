package content.global.skill.crafting.silver

import content.data.Quests
import content.global.skill.crafting.FURNACES
import core.api.*
import core.game.dialogue.InputType
import core.game.event.ResourceProducedEvent
import core.game.interaction.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items
import shared.consts.Sounds

/**
 * Handles crafting silver products.
 * @author vddCore (original SilverCraftingListener)
 * @author vddCore (original SilverCraftingPulse)
 */
class SilverCraftingPlugin : InteractionListener, InterfaceListener {

    private val REQUIRED_ITEM_IDS = intArrayOf(
        Items.SILVER_BAR_2355,
        Items.HOLY_MOULD_1599,
        Items.UNHOLY_MOULD_1594,
        Items.SICKLE_MOULD_2976,
        Items.TIARA_MOULD_5523,
        Items.CHAIN_LINK_MOULD_13153,
        Items.CONDUCTOR_MOULD_4200,
        Items.ROD_CLAY_MOULD_7649,
        Items.BOLT_MOULD_9434,
        Items.DEMONIC_SIGIL_MOULD_6747
    )

    override fun defineListeners() {

        /*
         * Handles use of silver bar on furnace.
         */

        onUseWith(IntType.SCENERY, REQUIRED_ITEM_IDS, *FURNACES) { player, _, with ->

            if (getDynLevel(player, Skills.CRAFTING) < 16) {
                sendDialogue(player, "You need a Crafting level of at least 16 to do this.")
                return@onUseWith true
            }

            setAttribute(player, "crafting:silver:furnace", with)
            openInterface(player, Components.CRAFTING_SILVER_CASTING_438)

            return@onUseWith true
        }

        /*
         * Handles stringing silver jewellery.
         */

        onUseWith(IntType.ITEM, Items.BALL_OF_WOOL_1759, Items.UNSTRUNG_SYMBOL_1714, Items.UNPOWERED_SYMBOL_1722) { player, used, with ->

            if (!inInventory(player, used.id, 1)) {
                sendMessage(
                    player,
                    "You don't have the required item to do that."
                )
                return@onUseWith true
            }

            if (!inInventory(player, with.id, 1)) {
                sendMessage(
                    player,
                    "You don't have the item to attach the wool to."
                )
                return@onUseWith true
            }

            val product =
                if (with.id == Items.UNSTRUNG_SYMBOL_1714) {
                    Items.UNBLESSED_SYMBOL_1716
                } else {
                    Items.UNHOLY_SYMBOL_1724
                }

            val removedUsed = removeItem(player, used.id, Container.INVENTORY)
            val removedWith = removeItem(player, with.id, Container.INVENTORY)

            if (removedUsed && removedWith) {
                addItem(player, product, 1)
                rewardXP(player, Skills.CRAFTING, 4.0)
                sendMessage(player, "You carefully attach the wool to the symbol.")
            }

            return@onUseWith true
        }
    }

    override fun defineInterfaceListeners() {
        onOpen(Components.CRAFTING_SILVER_CASTING_438) { player, component ->
            component.afterOpen = { initializeSilverInterface(player, component.id) }
            return@onOpen true
        }

        onNative(Components.CRAFTING_SILVER_CASTING_438) { player, _, opcode, buttonID, slot, _ ->
            if (opcode !in InterfaceOperation.OP1..InterfaceOperation.OP4 || slot != -1) return@onNative false
            if (!clockReady(player, Clocks.SKILLING)) return@onNative true

            val product =
                Silver.forButton(buttonID)
                    ?: return@onNative true

            val productName =
                getItemName(product.product).lowercase()

            if (!inInventory(player, Items.SILVER_BAR_2355)) {
                sendDialogue(player, "You need silver bar to make $productName.")
                return@onNative true
            }

            if (product.product == Items.CONDUCTOR_4201 && getQuestStage(player, Quests.CREATURE_OF_FENKENSTRAIN.questName) < 4) {
                sendMessage(player, "You need partial completion of Creature of Fenkenstrain to do that.")
                return@onNative true
            }

            if (product.product == Items.SILVTHRIL_CHAIN_13154 && !inInventory(player, Items.MITHRIL_BAR_2359)) {
                sendMessage(player, "You need mithril bar to make chain.")
                return@onNative true
            }

            when (opcode) {
                InterfaceOperation.OP1 ->
                    make(player, product, 1)
                InterfaceOperation.OP2 ->
                    make(player, product, 5)
                InterfaceOperation.OP3 ->
                    make(player, product, amountInInventory(player, Items.SILVER_BAR_2355))
                InterfaceOperation.OP4 -> {
                    sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->

                        val amount =
                            value.toString().toIntOrNull() ?: return@sendInputDialogue

                        if (amount > 0) {
                            make(player, product, amount)
                        }
                    }
                }

                else ->
                    return@onNative true
            }

            return@onNative true
        }
    }

    /**
     * Initializes the product and mould panels.
     */
    private fun initializeSilverInterface(player: Player, interfaceId: Int) {
        for (product in Silver.values()) {
            val button = product.buttonId
            val productPanel = if (product == Silver.SILVTHRILL_ROD) 50 else button - 1
            val productModel = if (product == Silver.SILVTHRIL_CHAIN) 76 else button + 1
            val mouldPanel = if (product == Silver.SILVTHRIL_CHAIN) 77 else button + 3
            val hasMould = inInventory(player, product.required)

            sendItemOnInterface(player, interfaceId, productModel, product.product, product.amount)
            sendItemOnInterface(player, interfaceId, mouldPanel + 1, product.required)
            sendInterfaceConfig(player, interfaceId, productPanel, !hasMould)
            sendInterfaceConfig(player, interfaceId, mouldPanel, hasMould)
        }
        sendInterfaceConfig(player, interfaceId, 51, true)
        sendInterfaceConfig(player, interfaceId, 74, true)
    }

    private fun make(player: Player, product: Silver, amount: Int) {
        closeInterface(player)
        handleSilverCrafting(player, product, amount)
    }

    private fun handleSilverCrafting(player: Player, product: Silver, amount: Int) {
        if (amount <= 0) return

        if (!clockReady(player, Clocks.SKILLING)) return

        if (!inInventory(player, product.required)) {
            sendMessage(
                player,
                "You need the ${getItemName(product.required).lowercase()} to make this."
            )
            return
        }

        var remaining = amount

        closeInterface(player)

        queueScript(player, 0, QueueStrength.WEAK) {

            if (remaining <= 0) {
                return@queueScript stopExecuting(player)
            }

            if (!clockReady(player, Clocks.SKILLING)) {
                return@queueScript stopExecuting(player)
            }

            if (getDynLevel(player, Skills.CRAFTING) < product.level) {
                sendMessage(
                    player,
                    "You need a Crafting level of ${product.level} to make this."
                )
                return@queueScript stopExecuting(player)
            }

            if (!inInventory(player, product.required)) {
                sendMessage(player, "You need the ${getItemName(product.required).lowercase()} to make this.")
                return@queueScript stopExecuting(player)
            }

            if (!inInventory(player, Items.SILVER_BAR_2355)) {
                sendMessage(player, "You have run out of silver bars.")
                return@queueScript stopExecuting(player)
            }

            val requiresMithril =
                product.product == Items.SILVTHRIL_CHAIN_13154

            if (requiresMithril && !inInventory(player, Items.MITHRIL_BAR_2359)) {
                sendMessage(player, "You have run out of mithril bars.")
                return@queueScript stopExecuting(player)
            }

            removeItem(player, Items.SILVER_BAR_2355)

            if (requiresMithril) {
                removeItem(player, Items.MITHRIL_BAR_2359)
            }

            animate(player, Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243)
            playAudio(player, Sounds.FURNACE_2725)
            rewardXP(player, Skills.CRAFTING, product.xp)
            addItem(player, product.product)

            val furnace = getAttribute(
                player,
                "crafting:silver:furnace",
                Scenery(-1, -1, 0)
            )

            player.dispatch(
                ResourceProducedEvent(
                    itemId = product.product,
                    amount = product.amount,
                    source = furnace,
                    original = Items.SILVER_BAR_2355
                )
            )

            remaining--

            return@queueScript delayClock(player, Clocks.SKILLING, 5, true)
        }
    }
}
