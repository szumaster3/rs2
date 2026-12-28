package core.api

import core.game.node.entity.player.Player
import core.game.node.item.Item

internal fun inventoryItem(player: Player, id: Int): Item? = player.inventory.getItem(Item(id))

/**
 * Stages slot changes during one synchronous action. Only commit publishes them.
 * Unchanged items retain their identity, including tools used across multiple ticks.
 */
internal class InventoryChanges(player: Player) {
    private val inventory = player.inventory
    private val original = inventory.toArray().copyOf()
    private val hashes = IntArray(original.size) { original[it]?.idHash ?: 0 }
    private val amounts = IntArray(original.size) { original[it]?.amount ?: 0 }
    private val slots = original.copyOf()
    private var toolSlot = -1
    private var replacementTool: Item? = null
    var updatedTool: Item? = null
        private set
    private var valid = true

    fun removeItem(item: Item): Boolean {
        if (!valid || item.amount <= 0) return reject()
        var remaining = item.amount
        for (slot in slots.indices) {
            val stack = slots[slot] ?: continue
            if (stack.idHash != item.idHash || stack.amount <= 0) continue
            val taken = minOf(remaining, stack.amount)
            slots[slot] = if (taken == stack.amount) null else Item(stack.id, stack.amount - taken, stack.charge)
            remaining -= taken
            if (remaining == 0) return true
        }
        return reject()
    }

    fun replaceItem(item: Item, replacement: Item?): Boolean {
        if (!valid || slots.getOrNull(item.slot) !== item || item.amount != 1 || item.definition.isStackable ||
            (replacement != null && (replacement.amount != 1 || replacement.definition.isStackable))
        ) return reject()
        slots[item.slot] = replacement?.copy()
        return true
    }

    fun consumeToolCharge(item: Item, cost: Int): Boolean {
        if (!valid || slots.getOrNull(item.slot) !== item || item.amount != 1 ||
            toolSlot != -1 || cost <= 0 || item.charge < cost || item.definition.isStackable
        ) return reject()
        toolSlot = item.slot
        replacementTool = if (item.charge == cost) null else Item(item.id, 1, item.charge - cost)
        slots[toolSlot] = replacementTool
        return true
    }

    fun hasSpaceFor(item: Item): Boolean {
        if (!valid || item.amount <= 0) return false
        if (!item.definition.isStackable) return slots.count { it == null } >= item.amount
        var capacity = Int.MAX_VALUE - item.amount
        var found = false
        for (stack in slots) {
            if (stack == null || stack.id != item.id) continue
            if (stack.idHash != item.idHash || stack.amount <= 0 || stack.amount > capacity) return false
            capacity -= stack.amount
            found = true
        }
        return found || slots.any { it == null }
    }

    fun addItem(item: Item): Boolean {
        if (!hasSpaceFor(item)) return reject()
        if (item.definition.isStackable) {
            val slot = slots.indexOfFirst { it?.id == item.id }
            if (slot < 0) {
                slots[slots.indexOfFirst { it == null }] = item.copy()
            } else {
                val stack = slots[slot] ?: return reject()
                slots[slot] = Item(stack.id, stack.amount + item.amount, stack.charge)
            }
        } else {
            var remaining = item.amount
            for (slot in slots.indices) {
                if (slots[slot] != null) continue
                slots[slot] = Item(item.id, 1, item.charge)
                if (--remaining == 0) break
            }
        }
        return true
    }

    fun commit(): Boolean {
        if (!valid) return false
        valid = false
        for (slot in original.indices) {
            val current = inventory[slot]
            if (current !== original[slot]) return false
            if (current != null && (current.slot != slot || current.idHash != hashes[slot] ||
                    current.amount != amounts[slot])) return false
        }
        if (replacementTool != null && slots[toolSlot] !== replacementTool) return false
        inventory.publishSlots(slots)
        updatedTool = replacementTool
        return true
    }

    private fun reject(): Boolean {
        valid = false
        return false
    }
}
