package content.global.skill.construction.decoration.costumeroom

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import core.api.*
import core.cache.def.impl.DataMap
import core.cache.def.impl.ItemDefinition
import core.game.container.access.InterfaceContainer
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items

class StorageBoxInterface : InterfaceListener {
    companion object {
        private const val INTERFACE = Components.POH_COSTUME_ROOM_MENU_467
        private const val ICONS = 12
        private const val FIRST_NAME = 15
        private const val FIRST_BUTTON = 16
        private const val TITLE = 136
        private const val SIZE = 30
        private const val PAGED_SIZE = SIZE - 2
        private const val TYPE_ATTRIBUTE = "con:storage:type"
        private const val BUTTON_MORE = Items.MORE_10165
        private const val BUTTON_BACK = Items.BACK_10166

        lateinit var instance: StorageBoxInterface
            private set

        fun openStorage(player: Player, type: StorableType) {
            instance.openStorageForType(player, type)
        }
    }

    init {
        instance = this
    }

    override fun defineInterfaceListeners() {
        onNative(INTERFACE) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            // interface_467 alternates a name and a Select rectangle for each row.
            val offset = button - FIRST_BUTTON
            if (offset !in 0 until SIZE * 2 || offset % 2 != 0) return@onNative false
            val type = player.getAttribute<StorableType>(TYPE_ATTRIBUTE) ?: return@onNative false
            handleInteraction(player, offset / 2, type)
            true
        }
        onClose(INTERFACE) { player, _ ->
            removeAttribute(player, TYPE_ATTRIBUTE)
            true
        }
    }

    private fun getContainer(player: Player, type: StorableType): StorageContainer = player.getCostumeRoomState().getContainer(type)

    private fun getPageSlots(allItems: List<Storable>, pageIndex: Int): List<Any> {
        val pageSize = if (allItems.size <= SIZE) SIZE else PAGED_SIZE
        val start = pageIndex * pageSize
        return buildList {
            require(start >= 0)
            if (start < allItems.size) {
                addAll(allItems.subList(start, start + minOf(pageSize, allItems.size - start)))
            }
            if (start + pageSize < allItems.size) add("MORE")
            if (pageIndex > 0) add("BACK")
        }
    }

    private fun handleInteraction(player: Player, slotIndex: Int, type: StorableType) {
        val container = getContainer(player, type)
        val allItems = StorableRepository.getItems(type, container.getTier(type))
        val slots = getPageSlots(allItems, container.getPageIndex(type))
        when (val clicked = slots.getOrNull(slotIndex)) {
            "MORE" -> {
                container.nextPage(type, allItems.size, PAGED_SIZE)
                openStorageForType(player, type)
            }

            "BACK" -> {
                container.prevPage(type)
                openStorageForType(player, type)
            }

            is Storable -> processItem(player, clicked, type)
        }
    }

    private fun processItem(player: Player, item: Storable, type: StorableType) {
        val container = getContainer(player, type)
        val storedItems = container.getItems(type)

        /*
         * Quest books unlocked by quest.
         */
        if (Storable.isQuestUnlocked(player, item))
        {
            val bookId = item.takeIds.first()
            if (inInventory(player, bookId, 1))
            {
                sendMessage(player, "You already have this book in your inventory.")
                return
            }

            if (freeSlots(player) <= 0)
            {
                sendMessage(player, "You don't have enough inventory space.")
                return
            }

            sendMessage(player, "You take the book from the ${boxName(type)}.")
            addItem(player, bookId, 1)
            updateInterface(player, type)
            return
        }

        /*
         * Withdraw.
         */
        val storedIds = item.takeIds.filter { it in storedItems }
        if (storedIds.isNotEmpty())
        {
            val toGive = if (item.oneOf) listOf(storedIds.first()) else storedIds
            if (freeSlots(player) < toGive.size)
            {
                sendMessage(player, "You don't have enough inventory space.")
                return
            }
            sendMessage(player, "You take the item from the ${boxName(type)}.")
            toGive.forEach{
                addItem(player, it, 1)
                container.withdrawId(type, it)
            }
            updateInterface(player, type)
            return
        }

        /*
         * Deposit.
         */
        val toStore = if (item.oneOf) {
            listOfNotNull(item.takeIds.firstOrNull { inInventory(player, it, 1) })
        } else {
            item.takeIds.toList()
        }
        if (toStore.isEmpty() || toStore.any { !inInventory(player, it, 1) })
        {
            val msg = if (!item.oneOf && item.takeIds.size > 1) "You need all the pieces in your inventory to store this."
            else "You don't have that item in your inventory."
            sendMessage(player, msg)
            return
        }
        sendMessage(player, "You put the item into the ${boxName(type)}.")
        toStore.forEach {
            removeItem(player, Item(it))
            container.addItem(type, it)
        }
        updateInterface(player, type)
    }

    private fun updateInterface(player: Player, type: StorableType, populateIcons: Boolean = false) {
        val container = getContainer(player, type)
        val allItems = StorableRepository.getItems(type, container.getTier(type))
        val stored = container.getItems(type).toSet()
        val slots = getPageSlots(allItems, container.getPageIndex(type))

        if (populateIcons) {
            sendString(player, boxTitle(player, type), INTERFACE, TITLE)
            val items = List(SIZE) { index ->
                when (val slot = slots.getOrNull(index)) {
                    is Storable -> Item(slot.displayId)
                    "MORE" -> Item(BUTTON_MORE)
                    "BACK" -> Item(BUTTON_BACK)
                    else -> null
                }
            }
            // The 1848-pixel icon layer and script 150 produce the same 62-pixel row spacing as IF3.
            InterfaceContainer.generateItems(player, items, interfaceIndex = INTERFACE, childIndex = ICONS, x = 1, y = SIZE)
            sendIfaceSettings(player, 0, ICONS, INTERFACE, 0, SIZE - 1)
        }

        val namesMap = DataMap.get(380)
        repeat(SIZE) { index ->
            val obj = slots.getOrNull(index)
            val name = when (obj) {
                is Storable -> {
                    val displayName = namesMap.dataStore[obj.displayId] as? String ?: getItemName(obj.displayId)
                    val fullName = if (type == StorableType.BOOK) {
                        val examine = ItemDefinition.forId(obj.displayId)?.examine.orEmpty()
                        "$displayName<br>${core.tools.YELLOW}$examine</col>"
                    } else {
                        displayName
                    }
                    if (Storable.isAvailable(player, obj, stored)) fullName else "<col=807864>$fullName</col>"
                }
                "MORE" -> "More..."
                "BACK" -> "Back..."
                else -> ""
            }
            sendString(player, name, INTERFACE, FIRST_NAME + index * 2)
            setComponentVisibility(player, INTERFACE, FIRST_BUTTON + index * 2, obj == null)
        }
    }

    private fun openStorageForType(player: Player, type: StorableType) {
        if (player.interfaceManager.openComponent(INTERFACE) == null) return
        setAttribute(player, TYPE_ATTRIBUTE, type)
        updateInterface(player, type, populateIcons = true)
    }

    private fun boxName(type: StorableType): String = when (type) {
        StorableType.TRAILS -> "Treasure chest"
        StorableType.ARMOUR -> "Magic wardrobe"
        StorableType.ARMOUR_CASE -> "Armour case"
        StorableType.BOOK -> "Bookcase"
        StorableType.CAPE -> "Cape rack"
        StorableType.FANCY -> "Fancy dress box"
        StorableType.TOY -> "Toy box"
    }

    private fun boxTitle(player: Player, type: StorableType): String {
        if (type == StorableType.TRAILS) {
            val tier = getContainer(player, type).getTier(type)
            return when (tier) {
                0 -> "Low-level Treasure Trail rewards"
                1 -> "Medium-level Treasure Trail rewards"
                2 -> "High-level Treasure Trail rewards"
                else -> "Low-level Treasure Trail rewards"
            }
        }
        return boxName(type)
    }
}

class StorageState(val player: Player) {
    enum class ContainerGroup {
        BOOK, CAPE, FANCY, TOY, TRAILS, ARMOUR, ARMOUR_CASE;
        companion object {
            fun fromType(type: StorableType) = when (type) {
                StorableType.BOOK -> BOOK
                StorableType.CAPE -> CAPE
                StorableType.FANCY -> FANCY
                StorableType.TOY -> TOY
                StorableType.TRAILS -> TRAILS
                StorableType.ARMOUR -> ARMOUR
                StorableType.ARMOUR_CASE -> ARMOUR_CASE
            }
        }
    }
    private val containers = ContainerGroup.values().associateWith { StorageContainer() }.toMutableMap()
    fun getContainer(type: StorableType) = containers.getValue(ContainerGroup.fromType(type))
    fun toJson(): JsonObject = JsonObject().apply {
        add("containers", JsonObject().apply {
            containers.forEach { (group, container) -> add(group.name.lowercase(), container.toJson()) }
        })
    }

    fun readJson(data: JsonObject) {
        data.getAsJsonObject("containers")?.let { json ->
            ContainerGroup.values().forEach { group ->
                json.getAsJsonObject(group.name.lowercase())?.let {
                    containers[group] = StorageContainer.fromJson(it)
                }
            }
        }
    }
}

class StorageContainer {
    private val stored = mutableMapOf<StorableType, MutableList<Int>>()
    private val currentPage = mutableMapOf<StorableType, Int>()
    private val tiers = mutableMapOf<StorableType, Int>()
    fun addItem(type: StorableType, id: Int) = stored.getOrPut(type) { mutableListOf() }.add(id)
    fun withdraw(type: StorableType, item: Storable) {
        val id = item.takeIds.firstOrNull() ?: item.displayId
        stored[type]?.remove(id)
    }
    fun withdrawId(type: StorableType, id: Int) { stored[type]?.remove(id) }
    fun contains(type: StorableType, id: Int) = id in (stored[type] ?: emptyList())
    fun getItems(type: StorableType) = stored[type]?.toList() ?: emptyList()
    fun getTier(type: StorableType) = tiers.getOrDefault(type, 0)
    fun setTier(type: StorableType, tier: Int) {
        tiers[type] = tier.coerceAtLeast(0)
        currentPage[type] = 0
    }
    fun getPageIndex(type: StorableType) = currentPage.getOrDefault(type, 0)
    fun nextPage(type: StorableType, totalItems: Int, pageSize: Int) { currentPage[type] = (getPageIndex(type) + 1).takeIf { it * pageSize < totalItems } ?: getPageIndex(type) }
    fun prevPage(type: StorableType) { currentPage[type] = (getPageIndex(type) - 1).coerceAtLeast(0) }
    fun toJson(): JsonObject = JsonObject().apply {
        add("items", JsonObject().apply {
            stored.forEach { (type, list) ->
                add(type.name.lowercase(), JsonArray().apply { list.forEach(::add) })
            }
        })
        add("tiers", JsonObject().apply {
            tiers.forEach { (type, tier) -> addProperty(type.name.lowercase(), tier) }
        })
    }
    companion object {
        fun fromJson(json: JsonObject) = StorageContainer().apply {
            json.getAsJsonObject("items")?.entrySet()?.forEach { (key, value) ->
                val type = StorableType.valueOf(key.uppercase())
                stored[type] = value.asJsonArray.map { it.asInt }.toMutableList()
            }
            json.getAsJsonObject("tiers")?.entrySet()?.forEach { (key, value) ->
                val type = StorableType.valueOf(key.uppercase())
                tiers[type] = value.asInt
            }
        }
    }
}

object StorableRepository {
    private val byType = Storable.values().groupBy { it.type }
    private val byTier = byType.mapValues { (_, items) ->
        val maxTier = items.maxOf { it.tier }
        List(maxTier) { tier -> items.filter { it.tier <= tier } }
    }

    fun getItems(type: StorableType): List<Storable> = byType[type].orEmpty()

    fun getItems(type: StorableType, tier: Int): List<Storable> {
        if (tier < 0) return emptyList()
        return byTier[type]?.getOrNull(tier) ?: getItems(type)
    }
}

enum class StorableType {
    BOOK, CAPE, FANCY, TOY, TRAILS, ARMOUR, ARMOUR_CASE
}
