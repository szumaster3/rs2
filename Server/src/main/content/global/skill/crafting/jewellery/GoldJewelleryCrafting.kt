package content.global.skill.crafting.jewellery

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Sounds

object GoldJewelleryCrafting {
    private val mouldPanels = listOf(
        Triple(RING_MOULD, 14, 18),
        Triple(NECKLACE_MOULD, 36, 40),
        Triple(AMULET_MOULD, 55, 59),
        Triple(BRACELET_MOULD, 74, 78)
    )

    /**
     * Opens the gold jewellery crafting interface.
     */
    @JvmStatic
    fun openGoldJewelleryInterface(player: Player) {
        openInterface(player, Components.CRAFTING_GOLD_446)
        val interfaceId = Components.CRAFTING_GOLD_446
        for ((mould, missingMouldPanel, productPanel) in mouldPanels) {
            val hasMould = inInventory(player, mould)
            sendInterfaceConfig(player, interfaceId, missingMouldPanel, hasMould)
            sendInterfaceConfig(player, interfaceId, productPanel, !hasMould)
        }

        for (button in Jewellery.definitions.map { it.buttonId }.distinct()) {
            val item = Jewellery.forButton(player, button) ?: continue
            val hasMould = inInventory(player, item.mould)
            if (!hasMould) continue

            val hasAllItems = item.items.all { inInventory(player, it) }
            val meetsRequirements = getStatLevel(player, Skills.CRAFTING) >= item.level
            val itemToSend = if (hasAllItems && meetsRequirements) item.productId else item.placeholder
            sendItemOnInterface(player, interfaceId, item.componentId, itemToSend, 1)
        }
    }

    /**
     * Init crafting for a selected jewellery item.
     */
    @JvmStatic
    fun make(player: Player, data: Jewellery, amount: Int) {
        var amount = amount
        var length = 0
        var amt = 0
        amt = if (data.items.contains(GOLD_BAR))
            player.inventory.getAmount(Item(GOLD_BAR))
        else if (data.items.contains(PERFECT_GOLD_BAR)) {
            player.inventory.getAmount(Item(PERFECT_GOLD_BAR))
        } else {
            val first = player.inventory.getAmount(Item(data.items[0]))
            val second = player.inventory.getAmount(Item(data.items[1]))
            if (first == second) {
                first
            } else if (first > second) {
                second
            } else {
                first
            }
        }
        if (amount > amt) {
            amount = amt
        }
        for (i in data.items.indices) {
            if (player.inventory.contains(data.items[i], amount)) {
                length++
            }
        }
        if (length != data.items.size) {
            sendMessage(player, "You don't have the required items to make this item.")
            return
        }
        if (getStatLevel(player, Skills.CRAFTING) < data.level) {
            sendMessage(player, "You need a crafting level of " + data.level + " to craft this.")
            return
        }
        closeInterface(player)
        handleJewelleryCrafting(player, data, amount)
    }

    /**
     * Handles crafting the jewellery.
     */
    private fun handleJewelleryCrafting(player: Player, type: Jewellery, amount: Int) {
        if (!clockReady(player, Clocks.SKILLING)) return

        var remaining = amount

        queueScript(player, 0, QueueStrength.NORMAL) {
            if (remaining <= 0 || !clockReady(player, Clocks.SKILLING)) {
                return@queueScript stopExecuting(player)
            }

            if (getStatLevel(player, Skills.CRAFTING) < type.level) {
                sendMessage(player, "You need a Crafting level of ${type.level} to make this.")
                return@queueScript stopExecuting(player)
            }

            if (!allInInventory(player, *type.items)) {
                sendMessage(player, "You have run out of materials.")
                return@queueScript stopExecuting(player)
            }

            playAudio(player, Sounds.FURNACE_2725)
            animate(player, Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243)

            val removed = mutableListOf<Int>()
            val success = type.items.all { item ->
                val ok = removeItem(player, item)
                if (ok) removed += item
                ok
            }

            if (!success) {
                removed.forEach { addItem(player, it) }
                return@queueScript stopExecuting(player)
            }

            addItem(player, type.productId)
            rewardXP(player, Skills.CRAFTING, type.experience)
            sendMessage(player, "You make ${getItemName(type.productId)}.")

            remaining--

            return@queueScript delayClock(player, Clocks.SKILLING, 5, true)
        }
    }
}
