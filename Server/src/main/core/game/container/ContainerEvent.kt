package core.game.container

import core.game.node.item.Item

/**
 * Tracks changed slots within a container update.
 *
 * @author Emperor
 */
class ContainerEvent(size: Int) {
    val items: Array<Item?> = arrayOfNulls(size)
    var isClear: Boolean = false

    fun flagNull(slot: Int) {
        items[slot] = NULL_ITEM
    }

    fun flag(slot: Int, item: Item?) {
        items[slot] = item
    }

    val changeCount: Int
        get() = items.count { it != null }

    val slots: IntArray
        get() {
            val changed = IntArray(items.size)
            var count = 0
            for (slot in items.indices) {
                if (items[slot] != null) changed[count++] = slot
            }
            return changed.copyOf(count)
        }

    fun flagEmpty() {
        isClear = true
        items.fill(null)
    }

    companion object {
        @JvmField
        val NULL_ITEM = Item(0, 0)
    }
}
