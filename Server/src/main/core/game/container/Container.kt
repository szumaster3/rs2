package core.game.container

import com.google.errorprone.annotations.CheckReturnValue
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import core.api.ContainerListener
import core.cache.def.impl.ItemDefinition
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import shared.consts.Items
import java.util.*

/**
 * Represents a container which contains items.
 *
 * @author Emperor
 */
open class Container @JvmOverloads constructor(
    private val capacity: Int,
    private val type: ContainerType = ContainerType.DEFAULT,
    private val sortType: SortType = SortType.ID,
) {
    private var items = arrayOfNulls<Item>(capacity)
    var event = ContainerEvent(capacity)
        private set
    val listeners: MutableList<ContainerListener> = ArrayList(20)

    constructor(capacity: Int, vararg items: Item?) : this(capacity) {
        add(*items)
    }

    fun register(listener: ContainerListener): Container {
        listeners.add(listener)
        return this
    }

    fun add(vararg items: Item?): Boolean {
        var addedAll = true
        for (item in items) {
            if (item != null && !add(item, false)) {
                addedAll = false
                break
            }
        }
        update()
        return addedAll
    }

    fun addList(items: List<Item?>) {
        for (item in items) if (item != null) add(item)
        update()
    }

    fun parse(itemArray: JsonArray) {
        for (element in itemArray) {
            val json = element as JsonObject
            val slot = json["slot"].asInt
            val id = json["id"].asInt
            val amount = json["amount"].asInt
            val charge = json["charge"].asInt

            if (id >= ItemDefinition.getDefinitions().size || id < 0 || slot >= items.size || id == Items.MAGIC_CARPET_5614) continue

            items[slot] = Item(id, amount, charge).also { it.index = slot }
        }
    }

    @JvmOverloads
    fun insert(fromSlot: Int, toSlot: Int, update: Boolean = true) {
        val item = items[fromSlot]
        if (toSlot > fromSlot) {
            for (slot in fromSlot until toSlot) replace(get(slot + 1), slot, false)
        } else {
            for (slot in fromSlot downTo toSlot + 1) replace(get(slot - 1), slot, false)
        }
        replace(item, toSlot, update)
    }

    fun add(item: Item, player: Player): Boolean {
        if (add(item, true, -1)) return true
        GroundItemManager.create(item, player)
        return false
    }

    fun addIfDoesntHave(item: Item): Boolean = !containsItem(item) && add(item)

    fun add(item: Item): Boolean = add(item, true, -1)

    open fun add(item: Item, fireListener: Boolean): Boolean = add(item, fireListener, -1)

    fun add(item: Item, fireListener: Boolean, preferredSlot: Int): Boolean {
        val added = item.copy()
        val maximum = getMaximumAdd(added)
        if (maximum == 0) return false
        val preferred = if (preferredSlot >= 0 && items[preferredSlot] == null) preferredSlot else -1
        if (added.amount > maximum) added.amount = maximum

        if (stacks(added)) {
            val existingSlot = stackSlot(added)
            if (existingSlot >= 0) {
                val old = items[existingSlot]!!
                setSlot(existingSlot, Item(old.id, old.amount + added.amount, added.charge))
            } else {
                val slot = if (preferred >= 0) preferred else freeSlot()
                if (slot < 0) return false
                setSlot(slot, added)
            }
        } else {
            if (freeSlots() < added.amount) return false
            var remaining = added.amount
            if (remaining > 0 && preferred >= 0) {
                setSlot(preferred, Item(added.id, 1, added.charge))
                remaining--
            }
            for (slot in items.indices) {
                if (remaining <= 0) break
                if (items[slot] != null) continue
                setSlot(slot, Item(added.id, 1, added.charge))
                remaining--
            }
        }
        if (fireListener) update()
        return true
    }

    private fun stacks(item: Item): Boolean =
        type != ContainerType.NEVER_STACK &&
                (item.definition.isStackable || type == ContainerType.ALWAYS_STACK || type == ContainerType.SHOP)

    private fun stackSlot(item: Item): Int = items.indexOfFirst { existing ->
        existing != null && if (sortType == SortType.HASH) existing.idHash == item.idHash else existing.id == item.id
    }

    private fun setSlot(slot: Int, item: Item?) {
        items[slot] = item
        if (item == null) {
            event.flagNull(slot)
        } else {
            item.index = slot
            event.flag(slot, item)
        }
    }

    @CheckReturnValue
    fun remove(vararg items: Item?): Boolean {
        var removedAll = true
        for (item in items) if (!remove(item, false)) removedAll = false
        update()
        return removedAll
    }

    @CheckReturnValue
    fun remove(item: Item?): Boolean = remove(item, true)

    @CheckReturnValue
    fun remove(item: Item?, fireListener: Boolean): Boolean {
        if (item == null) return false
        val slot = getSlot(item)
        return slot >= 0 && remove(item, slot, fireListener)
    }

    @CheckReturnValue
    fun remove(item: Item, slot: Int, fireListener: Boolean): Boolean {
        if (!contains(item.id, item.amount)) return false
        val old = items[slot] ?: return false
        if (old.id != item.id) return false
        if (item.amount < 1) return true

        if (old.definition.isStackable || type == ContainerType.ALWAYS_STACK || type == ContainerType.SHOP) {
            setSlot(slot, if (item.amount >= old.amount) null else Item(item.id, old.amount - item.amount, item.charge))
        } else {
            setSlot(slot, null)
            for (index in 1 until item.amount) {
                val next = getSlot(item)
                if (next < 0) break
                setSlot(next, null)
            }
        }
        if (fireListener) update()
        return true
    }

    fun removeAll(ids: IntArray): Boolean {
        var removedAll = true
        for (id in ids) if (!removeAll(id)) removedAll = false
        update()
        return removedAll
    }

    fun removeAll(id: Int): Boolean {
        val matching = items.filterNotNull().filter { it.id == id }
        var removedAll = true
        for (item in matching) if (!remove(item, false)) removedAll = false
        return removedAll
    }

    @JvmOverloads
    fun replace(item: Item?, slot: Int, fireListener: Boolean = true): Item? {
        val replacement = item?.takeIf { it.amount >= 1 || type == ContainerType.SHOP }?.copy()
        val old = items[slot]
        setSlot(slot, replacement)
        if (fireListener) update()
        return old
    }

    /** Publish one validated game-thread edit. No listener runs during preparation. */
    internal fun publishSlots(next: Array<Item?>) {
        require(next.size == capacity)
        val replacement = next.copyOf()
        val changes = ContainerEvent(capacity)
        if (event.isClear || event.changeCount > 0) changes.flagEmpty()
        for (slot in replacement.indices) {
            val item = replacement[slot]
            if (item === items[slot]) continue
            if (item == null) {
                changes.flagNull(slot)
            } else {
                item.index = slot
                changes.flag(slot, item)
            }
        }
        if (!changes.isClear && changes.changeCount == 0) return
        val observers = listeners.toList()
        val pending = ContainerEvent(capacity)
        items = replacement
        event = pending
        // A notification failure cannot undo an edit already observed by another listener.
        for (listener in observers) {
            try {
                listener.update(this, changes)
            } catch (failure: Exception) {
                event.flagEmpty()
                java.util.logging.Logger.getLogger(Container::class.java.name).log(
                    java.util.logging.Level.WARNING, "Container update failed; full refresh pending", failure
                )
            }
        }
    }

    fun update() {
        if (event.changeCount < 1 && !event.isClear) return
        for (listener in listeners) listener.update(this, event)
        event.isClear = false
        event = ContainerEvent(capacity)
    }

    fun update(force: Boolean) {
        if (event.changeCount < 1 && !force && !event.isClear) return
        for (listener in listeners) listener.update(this, event)
        event = ContainerEvent(capacity)
    }

    fun refresh() {
        for (listener in listeners) listener.refresh(this)
        event = ContainerEvent(capacity)
    }

    fun refresh(listener: ContainerListener) {
        listener.refresh(this)
        event = ContainerEvent(capacity)
    }

    fun getAsId(slot: Int): Int = get(slot)?.id ?: 0

    operator fun get(slot: Int): Item? = items.getOrNull(slot)

    fun getNew(slot: Int): Item = items[slot] ?: Item(0)

    fun getId(slot: Int): Int = if (slot >= items.size) -1 else items[slot]?.id ?: -1

    fun copy(c: Container) {
        items = Array(c.items.size) { slot ->
            c.items[slot]?.let { Item(it.id, it.amount, it.charge).also { copy -> copy.index = slot } }
        }
    }

    fun format(): String {
        val amounts = HashMap<Int, Int>()
        for (item in items) {
            if (item != null) amounts[item.id] = (amounts[item.id] ?: 0) + item.amount
        }
        return amounts.entries.joinToString("|") { "${it.key},${it.value}" }
    }

    fun containsItem(item: Item?): Boolean = item != null && contains(item.id, item.amount)

    fun containsItems(vararg items: Item?): Boolean = items.all { containsItem(it) }

    fun contains(itemId: Int, amount: Int): Boolean {
        var count = 0
        for (item in items) {
            if (item?.id == itemId) {
                count += item.amount
                if (count >= amount) return true
            }
        }
        return false
    }

    fun containsAtLeastOneItem(itemId: Int): Boolean = items.any { it?.id == itemId && it.amount > 0 }

    fun containsAtLeastOneItem(itemIds: IntArray): Boolean = itemIds.any { getAmount(it) > 0 }

    fun containsAtLeastOneItem(vararg items: Item?): Boolean = items.any { containsItem(it) }

    fun containsAll(vararg itemIds: Int): Boolean = itemIds.all { containsAtLeastOneItem(it) }

    fun addAll(container: Container?) {
        if (container == null) return
        add(*container.items)
    }

    fun getMaximumAdd(item: Item): Int {
        if (!stacks(item)) return freeSlots()
        if (contains(item.id, 1)) return Int.MAX_VALUE - getAmount(item)
        return if (freeSlots() > 0) Int.MAX_VALUE else 0
    }

    fun hasSpaceFor(item: Item): Boolean = item.amount <= getMaximumAdd(item)

    fun hasSpaceFor(vararg items: Item?): Boolean {
        val check = Container(28, ContainerType.DEFAULT)
        check.add(*items)
        return hasSpaceFor(check)
    }

    fun hasSpaceFor(c: Container?): Boolean {
        if (c == null) return false
        val check = Container(capacity, type)
        check.addAll(this)
        return c.items.all { it == null || check.add(it, false) }
    }

    fun getSlot(item: Item?): Int = if (item == null) -1 else items.indexOfFirst { it?.id == item.id }

    fun getSlotHash(item: Item?): Int = if (item == null) -1 else items.indexOfFirst { it?.idHash == item.idHash }

    fun getItem(item: Item?): Item? = get(getSlot(item))

    operator fun get(item: Item): Item? = items.firstOrNull { it?.id == item.id }

    fun getAll(item: Item): ArrayList<Item> = items.filterNotNull().filterTo(ArrayList()) { it.id == item.id }

    fun freeSlot(): Int = items.indexOfFirst { it == null }

    fun getAddSlot(item: Item): Int {
        val existing = if (stacks(item)) stackSlot(item) else -1
        return if (existing >= 0) existing else freeSlot()
    }

    fun freeSlots(): Int = capacity - itemCount()

    fun itemCount(): Int = items.count { it != null }

    fun containItems(vararg itemIds: Int): Boolean = itemIds.all { contains(it, 1) }

    fun getAmount(item: Item?): Int = if (item == null) 0 else getAmount(item.id)

    fun getAmount(id: Int): Int {
        val itemId = id and 0xFFFF
        return items.sumOf { if (it?.id == itemId) it.amount else 0 }
    }

    open fun shift() {
        val previous = items
        clear(false)
        for (item in previous) if (item != null) add(item, false)
        refresh()
    }

    val isEmpty: Boolean get() = items.all { it == null }
    val isFull: Boolean get() = freeSlots() < 1

    @JvmOverloads
    fun clear(update: Boolean = true) {
        items = arrayOfNulls(capacity)
        event.flagEmpty()
        if (update) refresh()
    }

    val wealth: Int
        get() = items.sumOf { if (it == null) 0 else it.definition.cost * it.amount }

    fun toArray(): Array<Item?> = items

    fun toList(): List<Item?> = Collections.unmodifiableList(items.asList())

    fun capacity(): Int = capacity

    override fun toString(): String = "Container{items=${items.contentToString()}, capacity=$capacity, sortType=$sortType, type=$type, event=$event, listeners=$listeners}"
}
