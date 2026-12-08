package content.global.skill.runecrafting.item

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import content.region.kandarin.west_ardougne.diary.ArdougneAchievementDiary
import content.region.kandarin.west_ardougne.diary.ArdougneAchievementDiary.Companion.EliteTasks
import core.api.*
import core.game.node.entity.player.link.diary.DiaryType
import core.game.container.Container
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items

/**
 * @author Ceikry, Player Name
 * @author Ceikry (original PouchManager.RCPouch)
 */
class PouchManager(val player: Player) {
    val pouches = mapOf(
        Items.SMALL_POUCH_5509 to Pouches(3, 3, 1),
        Items.MEDIUM_POUCH_5510 to Pouches(6, 264, 25),
        Items.LARGE_POUCH_5512 to Pouches(9, 186, 50),
        Items.GIANT_POUCH_5514 to Pouches(12, 140, 75),
    )

    /**
     * Fills a pouch using the available essence.
     */
    fun fillPouch(itemId: Int) {
        val runeAmount = player.inventory.getAmount(Items.RUNE_ESSENCE_1436)
        val pureAmount = player.inventory.getAmount(Items.PURE_ESSENCE_7936)
        if (runeAmount == 0 && pureAmount == 0) return

        val pouchId = if (isDecayedPouch(itemId)) itemId - 1 else itemId
        val pouch = pouches[pouchId] ?: return
        val usePure = pureAmount > runeAmount ||
            (pureAmount == runeAmount && pouch.container.contains(Items.PURE_ESSENCE_7936, 1))
        val essence = if (usePure) Items.PURE_ESSENCE_7936 else Items.RUNE_ESSENCE_1436
        addToPouch(itemId, if (usePure) pureAmount else runeAmount, essence)
    }

    /**
     * @author Ceikry, Player Name
     */
    fun addToPouch(itemId: Int, amount: Int, essence: Int) {
        val pouchId = if (isDecayedPouch(itemId)) itemId - 1 else itemId
        if (!checkRequirement(pouchId)) {
            sendMessage(player, "You lack the required level to use this pouch.")
            return
        }
        val pouch = pouches[pouchId] ?: return
        val otherEssence = when (essence) {
            Items.RUNE_ESSENCE_1436 -> Items.PURE_ESSENCE_7936
            Items.PURE_ESSENCE_7936 -> Items.RUNE_ESSENCE_1436
            else -> return
        }
        if (!player.inventory.contains(itemId, 1)) return
        val space = pouch.freeSlots()
        var amt = minOf(amount, space, player.inventory.getAmount(essence))
        if (space == 0) {
            sendMessage(player, "Your pouch is full.")
            return
        }
        if (amt <= 0) return
        if (pouch.container.contains(otherEssence, 1)) {
            sendMessage(player, "You can only store one type of essence in each pouch.")
            return
        }
        if (amt == space) {
            sendMessage(player, "Your pouch is full.")
        }

        val oldCharges = pouch.charges
        if (itemId != Items.SMALL_POUCH_5509) {
            pouch.charges -= amt
        }
        if (pouch.charges <= 0) {
            val newCap = pouch.currentCap - when (pouchId) {
                Items.MEDIUM_POUCH_5510 -> 1
                Items.LARGE_POUCH_5512 -> 2
                Items.GIANT_POUCH_5514 -> 3
                else -> 0
            }
            if (newCap <= 0) {
                if (removeItem(player, itemId)) {
                    sendMessage(player, "Your pouch has degraded completely.")
                    pouch.currentCap = pouch.capacity
                    pouch.charges = pouch.maxCharges
                    pouch.container = Container(pouch.capacity)
                } else {
                    pouch.charges = oldCharges
                }
                return
            }
            if (!isDecayedPouch(itemId)) {
                val slot = player.inventory.getSlot(Item(itemId))
                replaceSlot(player, slot, Item(itemId + 1))
            }
            pouch.currentCap = newCap
            sendMessage(player, "Your pouch has decayed through use.")
            pouch.charges = 9 * pouch.currentCap
            pouch.remakeContainer()
            amt = minOf(amt, pouch.freeSlots())
        }
        if (amt <= 0) return
        val essItem = Item(essence, amt)
        if (removeItem(player, essItem)) {
            if (!pouch.container.add(essItem)) {
                addItemOrDrop(player, essence, amt)
            }
        }
    }

    /**
     * @author Ceikry, Player Name
     */
    fun withdrawFromPouch(itemId: Int) {
        val pouchId = if (isDecayedPouch(itemId)) itemId - 1 else itemId
        val pouch = pouches[pouchId] ?: return
        if (!player.inventory.contains(itemId, 1)) return
        val stored = pouch.container.toArray().firstOrNull { it != null }
        if (stored == null) {
            sendMessage(player, "Your pouch has no essence left in it.")
            return
        }
        val amount = minOf(pouch.container.getAmount(stored), freeSlots(player))
        if (amount <= 0) {
            sendMessage(player, "You do not have enough space in your inventory.")
            return
        }
        val essence = Item(stored.id, amount)
        if (pouch.container.remove(essence)) {
            if (!addItem(player, essence.id, essence.amount)) {
                pouch.container.add(essence)
                return
            }
            pouch.remakeContainer()
            if (pouchId == Items.GIANT_POUCH_5514 && essence.id == Items.PURE_ESSENCE_7936 &&
                ArdougneAchievementDiary.isAtOuraniaAltar(player)) {
                finishDiaryTask(player, DiaryType.ARDOUGNE, 3, EliteTasks.EMPTY_GIANT_POUCH_AT_OURANIA)
            }
        }
    }

    /**
     * Repairs the player's essence pouches.
     */
    fun repairAll(): Boolean {
        val containers = arrayOf(player.inventory, player.bank)
        for ((id, pouch) in pouches) {
            pouch.currentCap = pouch.capacity
            pouch.charges = pouch.maxCharges
            pouch.remakeContainer()
            if (id == Items.SMALL_POUCH_5509) continue
            for (container in containers) {
                if (container.remove(Item(id + 1, 1))) {
                    container.add(Item(id, 1))
                }
            }
        }
        return true
    }

    /**
     * @author Ceikry
     */
    fun save(root: JsonObject) {
        val pouches = JsonArray()

        for ((id, pouch) in this.pouches) {
            val pouchJson = JsonObject()
            pouchJson.addProperty("id", id.toString())

            val items = JsonArray()
            for (item in pouch.container.toArray()) {
                if (item == null) continue
                val it = JsonObject()
                it.addProperty("itemId", item.id.toString())
                it.addProperty("amount", item.amount.toString())
                items.add(it)
            }
            pouchJson.add("container", items)
            pouchJson.addProperty("charges", pouch.charges.toString())
            pouchJson.addProperty("currentCap", pouch.currentCap.toString())

            pouches.add(pouchJson)
        }
        root.add("pouches", pouches)
    }

    /**
     * @author Ceikry
     */
    fun parse(data: JsonArray) {
        for (element in data) {
            val pouchJson = element.asJsonObject
            val id = pouchJson.get("id").asInt
            val p = pouches[id] ?: continue
            val charges = pouchJson.get("charges").asInt
            val currentCap = pouchJson.get("currentCap").asInt

            p.charges = charges
            p.currentCap = currentCap
            p.container = Container(maxOf(p.capacity, currentCap))

            val containerArray = pouchJson.getAsJsonArray("container")
            for (itemElement in containerArray) {
                val it = itemElement.asJsonObject
                if (!it.has("itemId")) continue
                val itemId = it.get("itemId").asInt
                val amount = it.get("amount").asInt
                p.container.add(Item(itemId, amount))
            }
            p.remakeContainer()
        }
    }

    /**
     * @author Ceikry
     */
    private fun checkRequirement(pouchId: Int): Boolean {
        val p = pouches[pouchId]
        p ?: return false
        return player.skills.getLevel(Skills.RUNECRAFTING) >= p.levelRequirement
    }

    /**
     * @author Ceikry, Player Name
     */
    fun checkAmount(itemId: Int) {
        val pouchId = if (isDecayedPouch(itemId)) itemId - 1 else itemId
        val p = pouches[pouchId]
        p ?: return
        player.sendMessage("This pouch has space for ${p.freeSlots()} more essence.")
    }

    private fun isDecayedPouch(pouchId: Int): Boolean {
        if (pouchId == Items.MEDIUM_POUCH_5510) return false
        return pouches[pouchId - 1] != null
    }

    class Pouches(val capacity: Int, val maxCharges: Int, val levelRequirement: Int) {
        var container = Container(capacity)
        var currentCap = capacity
        var charges = maxCharges

        fun freeSlots(): Int = (currentCap - container.itemCount()).coerceAtLeast(0)

        fun remakeContainer() {
            val size = maxOf(currentCap, container.itemCount())
            if (container.capacity() == size) return
            val resized = Container(size)
            for (item in container.toArray()) {
                if (item != null) resized.add(item)
            }
            container = resized
        }
    }
}
