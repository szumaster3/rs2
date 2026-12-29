package core.api

import core.game.node.entity.player.Player
import core.game.node.item.Item

/**
 * Provides inventory operations that participate in a single transaction.
 * Any rejected operation cancels the entire transaction.
 */
internal interface InventoryOps {
    fun removeItem(item: Item): Boolean
    fun removeItem(id: Int, amount: Int = 1): Boolean = removeItem(Item(id, amount))

    /**
     * Removes items only from the selected stack and preserves the charge of any remainder.
     *
     * ```kotlin
     * val success = inventoryTransaction(player) {
     *     removeFromSlot(hilt)
     *     replaceItem(blade, sword)
     * }
     * ```
     *
     * @param item The exact stack selected by the player.
     * @param amount The number of items to remove from the selected slot.
     * @return True if the requested amount was staged for removal.
     */
    fun removeFromSlot(item: Item, amount: Int = 1): Boolean

    fun addItem(item: Item): Boolean
    fun addItem(id: Int, amount: Int = 1): Boolean = addItem(Item(id, amount))
    fun replaceItem(item: Item, replacement: Item?): Boolean
    fun discharge(item: Item, cost: Int): Boolean
    fun updateStack(item: Item, amount: Int, charge: Int): Boolean
    val replacementTool: Item?
}

/**
 * Stages slot changes during one synchronous action. Only commit publishes them.
 * Unchanged items retain their identity, including tools used across multiple ticks.
 */
internal class InventoryTransaction(player: Player) : InventoryOps {
    companion object {
        private val active = ThreadLocal<InventoryTransaction>()

        fun run(player: Player, block: InventoryOps.() -> Boolean): Boolean {
            val outer = active.get()
            if (outer != null) {
                if (outer.inventory !== player.inventory) return outer.reject()
                return try {
                    if (outer.valid && outer.block() && outer.valid) true else outer.reject()
                } catch (failure: Throwable) {
                    outer.reject()
                    throw failure
                }
            }
            val changes = InventoryTransaction(player)
            active.set(changes)
            try {
                if (!changes.block()) return false
            } finally {
                active.remove()
            }
            return changes.commit()
        }
    }

    private val inventory = player.inventory
    private val original = inventory.toArray().copyOf()
    private val hashes = IntArray(original.size) { original[it]?.idHash ?: 0 }
    private val amounts = IntArray(original.size) { original[it]?.amount ?: 0 }
    private val slots = original.copyOf()
    private var toolSlot = -1
    override var replacementTool: Item? = null
        private set
    var updatedTool: Item? = null
        private set
    private var valid = true

    override fun removeItem(item: Item): Boolean {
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

    override fun removeFromSlot(item: Item, amount: Int): Boolean {
        if (amount !in 1..item.amount) return reject()
        return updateStack(item, item.amount - amount, item.charge)
    }

    override fun replaceItem(item: Item, replacement: Item?): Boolean {
        if (!valid || slots.getOrNull(item.slot) !== item || item.amount != 1 || item.definition.isStackable ||
            (replacement != null && (replacement.amount != 1 || replacement.definition.isStackable))
        ) return reject()
        slots[item.slot] = replacement?.copy()
        return true
    }

    override fun discharge(item: Item, cost: Int): Boolean {
        if (!valid || slots.getOrNull(item.slot) !== item || item.amount != 1 ||
            toolSlot != -1 || cost <= 0 || item.charge < cost || item.definition.isStackable
        ) return reject()
        toolSlot = item.slot
        replacementTool = if (item.charge == cost) null else Item(item.id, 1, item.charge - cost)
        slots[toolSlot] = replacementTool
        return true
    }

    /**
     * Updates the amount and charge of a selected stack without changing its item ID.
     *
     * @param item The stack selected in the player's inventory.
     * @param amount The number of items to retain, or zero to clear the slot.
     * @param charge The charge of the remaining stack.
     * @return True if the stack was found and the change was staged.
     */
    override fun updateStack(item: Item, amount: Int, charge: Int): Boolean {
        if (!valid || slots.getOrNull(item.slot) !== item || amount !in 0..item.amount ||
            charge !in 0..0xFFFF || (!item.definition.isStackable && amount > 1)
        ) return reject()
        slots[item.slot] = if (amount == 0) null else Item(item.id, amount, charge)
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

    override fun addItem(item: Item): Boolean {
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
