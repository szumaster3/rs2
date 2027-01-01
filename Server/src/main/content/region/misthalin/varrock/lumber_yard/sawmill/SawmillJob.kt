package content.region.misthalin.varrock.lumber_yard.sawmill

import content.data.GameAttributes
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillTrainingArea.Companion.insideMill
import content.region.misthalin.varrock.lumber_yard.sawmill.BoardType.Companion.boards
import core.api.*
import core.game.node.item.Item
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

// Order used by the saved keys and the target varbits.
internal enum class BoardType(val label: String, val withdraw: Int, val progressBit: Int, val item: Int) {
    SHORT("Short", 76, 4216, Items.SHORT_PLANK_15292),
    LONG("Long", 68, 4217, Items.LONG_PLANK_15293),
    DIAGONAL("Diagonal", 58, 4218, Items.DIAGONAL_CUT_PLANK_15294),
    TOOTH("Tooth", 50, 4219, Items.TOOTH_PLANK_15295),
    GROOVE("Groove", 42, 4220, Items.GROOVE_PLANK_15296),
    CURVED("Curved", 34, 5008, Items.CURVED_PLANK_15297);

    companion object {
        val boards = values()
    }
}

internal class SawmillJob(val player: Player) {
    companion object {
        private const val QUICK_JOB = 1
        private const val LARGE_JOB = 2
        private const val NO_JOB = 0
        private const val CART_CAPACITY = 63
        private const val DIAGONAL_CAPACITY = 127
        private const val TRAY_VARBIT = 4214
        private const val ACTIVE_VARBIT = 4215
        private const val LARGE_VARBIT = 5007
        private const val TARGET_VARBIT = 4208
        internal const val TRAY_CAPACITY = 126
        internal const val LOG = Items.LOGS_11760
        internal const val PLANK = Items.PLANK_15291
        internal const val OVERLAY = Components.WC_UPDATE09_SAWMILL_OVERLAY_766
        internal const val BOARD = Components.WC_UPDATE09_SAWMILL_JOB_BOARD_901
        internal const val BENCH = Components.WC_UPDATE09_SAWMILL_WORKBENCH_902
        internal const val CART = Components.WC_UPDATE09_SAWMILL_WAGON_903
        internal const val SIDE = Components.WC_UPDATE09_SAWMILL_WAGON_SIDE_771
        internal const val JILL = NPCs.WC_UPDATE09_OVERSEER_8904
    }

    private fun read(key: String) = getAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + key, 0)
    private fun save(key: String, value: Int) = setAttribute(player, GameAttributes.SAWMILL_STATE_PREFIX + key, value)

    val hasCompletedJob get() = read("completed") != 0
    val active get() = read("size") != NO_JOB
    private val large get() = read("size") == LARGE_JOB
    private fun target(type: BoardType) = read("need:${type.ordinal}")
    private fun count(type: BoardType) = read("cart:${type.ordinal}")
    private fun space(type: BoardType) =
        ((if (type == BoardType.DIAGONAL) DIAGONAL_CAPACITY else CART_CAPACITY) - count(type)).coerceAtLeast(0)
    val canWork get() = active && !player.isTeleporting && insideMill(player)
    val complete get() = active && boards.all { target(it) in 1..count(it) }

    var tray: Int
        get() = read("tray")
        set(value) {
            save("tray", value)
            setVarbit(player, TRAY_VARBIT, value)
        }

    // Keep the two offers stable until delivery. Quantities are in batches of five.
    fun offer(big: Boolean): List<Int> {
        val key = if (big) "large" else "quick"
        if (read("$key:0") == 0) {
            fun batches(largeRange: IntRange) = (if (big) largeRange else 2..6).random()
            val straight = batches(7..12)
            val tooth = (if (big) 7..11 else 2..5).random()
            val maxGroove = if (big) 12 else 6
            val groove = tooth + listOf(1, 1, 2, 2, 3).filter { tooth + it <= maxGroove }.random()
            listOf(straight, straight, batches(7..13), tooth, groove, batches(7..12))
                .forEachIndexed { index, n -> save("$key:$index", n * 5) }
        }
        return boards.indices.map { read("$key:$it") }
    }

    fun accept(big: Boolean) {
        if (active || player.isTeleporting || !insideMill(player)) return
        offer(big).forEachIndexed { i, amount -> save("need:$i", amount) }
        save("size", if (big) LARGE_JOB else QUICK_JOB)
        refresh()
        refreshBoard()
    }

    fun refreshBoard() {
        if (player.interfaceManager.opened?.id != BOARD) return
        for ((child, big) in listOf(24 to true, 33 to false)) {
            val offer = offer(big)
            val lines = boards.joinToString("<br>") { "${offer[it.ordinal]} x ${it.label} Plank" }
            sendString(player, lines, BOARD, child)
        }
        for (child in intArrayOf(30, 31, 39, 40)) {
            setComponentVisibility(player, BOARD, child, !active)
        }
        for (button in intArrayOf(25, 34)) {
            sendIfaceSettings(player, if (active) 0 else 2, button, BOARD, -1, -1)
        }
    }

    fun refresh() {
        setVarbit(player, TRAY_VARBIT, tray)
        setVarbit(player, ACTIVE_VARBIT, if (active) 1 else 0)
        if (!active) {
            if (player.interfaceManager.overlay?.id == OVERLAY) closeOverlay(player)
            return
        }
        setVarbit(player, LARGE_VARBIT, if (large) 1 else 0)
        for (type in boards) {
            setVarbit(player, TARGET_VARBIT + type.ordinal, target(type) / 5 - 1)
            setVarbit(player, type.progressBit, count(type))
        }
        if (player.interfaceManager.overlay?.id != OVERLAY) openOverlay(player, OVERLAY)
    }

    fun sendCartCounts() {
        for (type in boards) {
            sendCartCount(type, count(type))
        }
    }

    private fun sendCartCount(type: BoardType, amount: Int) {
        sendString(player, "x$amount", CART, type.withdraw - 1)
    }

    private fun change(type: BoardType, delta: Int) {
        val total = count(type) + delta
        save("cart:${type.ordinal}", total)
        setVarbit(player, type.progressBit, total)
        if (player.interfaceManager.opened?.id == CART) {
            sendCartCount(type, total)
        }
    }

    // Consuming the raw plank frees one slot. Only two overflow pieces need extra space.
    fun canFitCut(output: Array<out BoardType>): Boolean {
        if (output.size == 1 || freeSlots(player) > 0 || output.any { space(it) > 0 }) return true
        sendMessage(player, "Your inventory is full.")
        return false
    }

    fun storeCut(made: List<BoardType>): Boolean {
        if (made.isEmpty()) return removeItem(player, PLANK)

        val quantities = made.groupingBy { it }.eachCount()
        val deposits = quantities.mapValues { (type, amount) -> minOf(amount, space(type)) }
        val success = if (made.size == deposits.values.sum()) {
            removeItem(player, PLANK)
        } else {
            inventoryTransaction(player) {
                removeItem(PLANK) && quantities.all { (type, amount) ->
                    val excess = amount - deposits.getValue(type)
                    excess == 0 || addItem(type.item, excess)
                }
            }
        }
        if (!success) return false
        for ((type, amount) in deposits) {
            if (amount > 0) change(type, amount)
        }
        return true
    }

    fun transfer(type: BoardType, amount: Int, deposit: Boolean) {
        if (!canWork || amount <= 0) return
        if (deposit) {
            val available = minOf(amount, amountInInventory(player, type.item))
            if (available == 0) return
            val n = minOf(available, space(type))
            if (n == 0) {
                sendMessage(player, "There's not space for that many.")
                return
            }
            if (removeItem(player, Item(type.item, n))) change(type, n)
        } else {
            val stored = count(type)
            if (stored == 0) return
            val n = minOf(amount, stored, player.inventory.getMaximumAdd(Item(type.item)))
            if (n == 0) {
                if (freeSlots(player) == 0) sendMessage(player, "Your inventory is full.")
                return
            }
            if (addItem(player, type.item, n)) change(type, -n)
        }
    }

    fun deliver(): Boolean {
        if (!canWork || !complete) return false
        val bonus = if (large) 9500.0 else 4500.0
        save("size", NO_JOB)
        save("quick:0", 0)
        save("large:0", 0)
        for (type in boards) {
            change(type, -count(type))
            save("need:${type.ordinal}", 0)
        }
        refresh()
        save("completed", 1)
        rewardXP(player, Skills.WOODCUTTING, bonus)
        return true
    }
}
