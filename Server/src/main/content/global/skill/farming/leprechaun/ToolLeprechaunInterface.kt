package content.global.skill.farming.leprechaun

import core.api.*
import core.game.dialogue.InputType
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation.*
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars

class ToolLeprechaunInterface : InterfaceListener {
    private val FARMING_TOOLS = Components.FARMING_TOOLS_125
    private val TOOLS_SIDE = Components.FARMING_TOOLS_SIDE_126

    override fun defineInterfaceListeners() {
        onOpen(FARMING_TOOLS) { player, _ ->
            openSingleTab(player, TOOLS_SIDE)
            return@onOpen true
        }

        onClose(FARMING_TOOLS) { player, _ ->
            closeTabInterface(player)
            return@onClose true
        }

        onNative(FARMING_TOOLS) { player, _, operation, buttonID, slot, _ ->
            if (slot != -1) return@onNative false
            // interface_125 passes each slot's item to farming_tools_main_update.
            if (buttonID in 11..21 && operation != OP1) return@onNative false
            if (buttonID in 3..9 && operation !in OP1..OP4) return@onNative false
            when (buttonID) {
                21 -> doWithdrawal(player, Items.RAKE_5341, ::setHasRake, ::hasRake)
                19 -> doWithdrawal(player, Items.SEED_DIBBER_5343, ::setHasDibber, ::hasDibber)
                17 -> doWithdrawal(player, Items.SPADE_952, ::setHasSpade, ::hasSpade)
                13 -> {
                    val sec = if (hasMagicSecateurs(player)) Items.MAGIC_SECATEURS_7409 else Items.SECATEURS_5329
                    doWithdrawal(player, sec, ::setHasSecateurs, ::hasSecateurs)
                }

                11 -> {
                    if (!hasWateringCan(player)) {
                        sendMessage(player, "You haven't got a watering can stored in here!")
                    } else {
                        if (freeSlots(player) == 0) {
                            sendMessage(player, "You don't have enough space for that.")
                        }
                        if (addItem(player, getWateringCan(player))) setNoWateringCan(player)
                    }
                }
                15 -> doWithdrawal(player, Items.GARDENING_TROWEL_5325, ::setHasGardeningTrowel, ::hasGardeningTrowel)
                7 -> doStackedWithdrawal(player, Items.BUCKET_1925, getAmount(operation), ::updateBuckets, ::getNumBuckets)
                5 -> doStackedWithdrawal(player, Items.COMPOST_6032, getAmount(operation), ::updateCompost, ::getNumCompost)
                3 -> doStackedWithdrawal(player, Items.SUPERCOMPOST_6034, getAmount(operation), ::updateSuperCompost, ::getNumSuperCompost)
                9 -> doStackedWithdrawal(player, SCARECROW, getAmount(operation), ::updateScarecrows, ::getNumScarecrows)
                else -> return@onNative false
            }
            true
        }

        onNative(TOOLS_SIDE) { player, _, operation, buttonID, slot, _ ->
            if (slot != -1) return@onNative false
            // interface_126 passes each slot's item to farming_tools_side_update.
            if (buttonID in 4..19 && operation != OP1) return@onNative false
            if (buttonID in 22..31 && operation !in OP1..OP4) return@onNative false
            when (buttonID) {
                4 -> doDeposit(player, Items.RAKE_5341, ::setHasRake, ::hasRake)
                7 -> doDeposit(player, Items.SEED_DIBBER_5343, ::setHasDibber, ::hasDibber)
                10 -> doDeposit(player, Items.SPADE_952, ::setHasSpade, ::hasSpade)
                13 -> {
                    if (!inInventory(player, Items.SECATEURS_5329) &&
                        !inInventory(player, Items.MAGIC_SECATEURS_7409))
                    {
                        sendMessage(player, "You haven't got any secateurs to store.")
                    } else if (!hasSecateurs(player)) {
                        if (inInventory(player, Items.MAGIC_SECATEURS_7409)) {
                            removeItem(player, Items.MAGIC_SECATEURS_7409)
                            setHasSecateurs(player, true)
                            setHasMagicSecateurs(player, true)
                        } else {
                            removeItem(player, Items.SECATEURS_5329)
                            setHasSecateurs(player, true)
                            setHasMagicSecateurs(player, false)
                        }
                    } else {
                        sendMessage(player, "You cannot store more than one pair of secateurs in here.")
                    }
                }

                16 -> {
                    val can = getHighestCan(player)
                    if (can == null) {
                        sendMessage(player, "You haven't got a watering can to store.")
                    } else if (!hasWateringCan(player)) {
                        removeItem(player, can)
                        setWateringCan(player, can)
                    } else {
                        sendMessage(player, "You cannot store more than one watering can in here.")
                    }
                }

                19 -> doDeposit(player, Items.GARDENING_TROWEL_5325, ::setHasGardeningTrowel, ::hasGardeningTrowel)
                22 -> doStackedDeposit(player, Items.BUCKET_1925, getAmount(operation), ::updateBuckets, ::getNumBuckets)
                25 -> doStackedDeposit(player, SCARECROW, getAmount(operation), ::updateScarecrows, ::getNumScarecrows)
                28 -> doStackedDeposit(player, Items.COMPOST_6032, getAmount(operation), ::updateCompost, ::getNumCompost)
                31 -> doStackedDeposit(
                    player,
                    Items.SUPERCOMPOST_6034,
                    getAmount(operation),
                    ::updateSuperCompost,
                    ::getNumSuperCompost,
                )
                else -> return@onNative false
            }
            true
        }
    }

    private fun doWithdrawal(player: Player?, item: Int, withdrawMethod: (Player?, Boolean) -> Unit, checkMethod: (Player?) -> Boolean) {
        player ?: return
        if (!checkMethod.invoke(player)) {
            val determiner = if (getItemName(item).lowercase().endsWith("s")) "any" else "a"
            sendMessage(player, "You haven't got $determiner ${getItemName(item).lowercase()} stored in here!")
        } else {
            if (!hasSpaceFor(player, Item(item))) {
                sendMessage(player, "You don't have enough space for that.")
                return
            }
            withdrawMethod.invoke(player, false)
            addItem(player, item)
        }
    }

    private fun doDeposit(player: Player?, item: Int, depositMethod: (Player?, Boolean) -> Unit, checkMethod: (Player?) -> Boolean) {
        player ?: return
        if (!inInventory(player, item)) {
            val determiner = if (getItemName(item).lowercase().endsWith("s")) "any" else "a"
            sendMessage(player, "You haven't got $determiner ${getItemName(item).lowercase()} to store.")
            return
        }
        if (!checkMethod.invoke(player)) {
            depositMethod.invoke(player, true)
            removeItem(player, item)
        } else {
            val itemName = when (item) {
                Items.RAKE_5341 -> "rake"
                Items.SEED_DIBBER_5343 -> "dibber"
                Items.SPADE_952 -> "spade"
                Items.GARDENING_TROWEL_5325 -> "trowel"
                else -> getItemName(item).lowercase()
            }
            sendMessage(player, "You cannot store more than one $itemName in here.")
        }
    }

    private fun doStackedDeposit(player: Player?, item: Int, amount: Int, updateQuantityMethod: (Player?, Int) -> Unit, quantityCheckMethod: (Player?) -> Int) {
        player ?: return
        val hasAmount = amountInInventory(player, item)
        var finalAmount = amount
        val capacity = when (item) {
            Items.BUCKET_1925 -> 31
            SCARECROW -> 4
            else -> 255
        }
        val spaceLeft = capacity - quantityCheckMethod.invoke(player)

        if (hasAmount == 0) {
            val itemName = if (item == Items.BUCKET_1925) "buckets" else getItemName(item).lowercase()
            sendMessage(player, "You haven't got any $itemName to store.")
            return
        }

        if (amount == -2) {
            sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                if (!player.interfaceManager.hasMainComponent(FARMING_TOOLS)) return@sendInputDialogue
                val requested = value as? Int ?: return@sendInputDialogue
                val amt = minOf(requested, amountInInventory(player, item), capacity - quantityCheckMethod.invoke(player))
                if (amt <= 0) return@sendInputDialogue
                if (removeItem(player, Item(item, amt))) updateQuantityMethod.invoke(player, amt)
            }
            return
        }

        if (amount == -1) {
            finalAmount = hasAmount
            if (finalAmount > spaceLeft) {
                finalAmount = spaceLeft
            }
        }

        if (finalAmount > hasAmount) {
            finalAmount = hasAmount
        }

        if (finalAmount > spaceLeft) {
            if (item == Items.BUCKET_1925) {
                sendMessage(player, "You can't store that many buckets in here.")
            } else {
                sendMessage(player, "You can't store that much ${getItemName(item).lowercase()} in here.")
            }
            return
        }

        if (finalAmount > 0 && removeItem(player, Item(item, finalAmount))) {
            updateQuantityMethod.invoke(player, finalAmount)
        }
    }

    private fun doStackedWithdrawal(player: Player?, item: Int, amount: Int, updateQuantityMethod: (Player?, Int) -> Unit, quantityCheckMethod: (Player?) -> Int) {
        player ?: return
        val hasAmount = quantityCheckMethod.invoke(player)
        var finalAmount = amount

        if (hasAmount == 0) {
            val itemName = if (item == Items.BUCKET_1925) "buckets" else getItemName(item).lowercase()
            sendMessage(player, "You haven't got any $itemName stored in here!")
            return
        }

        if (amount == -2) {
            sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                if (!player.interfaceManager.hasMainComponent(FARMING_TOOLS)) return@sendInputDialogue
                val requested = value as? Int ?: return@sendInputDialogue
                if (requested <= 0) return@sendInputDialogue
                val amt = minOf(requested, quantityCheckMethod.invoke(player), freeSlots(player))
                if (amt <= 0) {
                    sendMessage(player, "You don't have enough inventory space for that.")
                } else if (addItem(player, item, amt)) {
                    updateQuantityMethod.invoke(player, -amt)
                }
            }
            return
        }
        if (amount == -1) {
            finalAmount = freeSlots(player)
        }
        if (finalAmount > hasAmount) {
            finalAmount = hasAmount
        }
        if (!hasSpaceFor(player, Item(item, finalAmount)) || finalAmount == 0) {
            sendMessage(player, "You don't have enough inventory space for that.")
            return
        }
        if (addItem(player, item, finalAmount)) updateQuantityMethod.invoke(player, -finalAmount)
    }

    private fun getAmount(operation: Int): Int = when (operation) {
        OP1 -> 1
        OP2 -> 5
        OP3 -> -1
        OP4 -> -2
        else -> 0
    }

    private fun hasRake(player: Player?): Boolean = getVarbit(player!!, Vars.VARBIT_FARMING_TOOL_RAKE_LOW_1435) == 1

    private fun setHasRake(player: Player?, hasRake: Boolean) {
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOL_RAKE_LOW_1435, if (hasRake) 1 else 0, true)
    }

    private fun hasDibber(player: Player?): Boolean =
        getVarbit(player!!, Vars.VARBIT_FARMING_TOOL_SEED_DIBBER_LOW_1436) == 1

    private fun setHasDibber(player: Player?, hasDibber: Boolean) {
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOL_SEED_DIBBER_LOW_1436, if (hasDibber) 1 else 0, true)
    }

    private fun hasSpade(player: Player?): Boolean = getVarbit(player!!, Vars.VARBIT_FARMING_TOOL_SPADE_LOW_1437) == 1

    private fun setHasSpade(player: Player?, hasSpade: Boolean) {
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOL_SPADE_LOW_1437, if (hasSpade) 1 else 0, true)
    }

    private fun hasSecateurs(player: Player?): Boolean =
        getVarbit(player!!, Vars.VARBIT_FARMING_TOOL_SECATEURS_LOW_1438) == 1

    private fun setHasSecateurs(player: Player?, hasSecateurs: Boolean) {
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOL_SECATEURS_LOW_1438, if (hasSecateurs) 1 else 0, true)
    }

    private fun hasWateringCan(player: Player?): Boolean = getVarbit(player!!, Vars.VARBIT_FARMING_TOOLS_WATERING_CAN_1439) > 0

    private fun getWateringCan(player: Player?): Int {
        var can = getVarbit(player!!, Vars.VARBIT_FARMING_TOOLS_WATERING_CAN_1439)
        if (can == 1) can = 0
        return Items.WATERING_CAN_5331 + can
    }

    private fun setWateringCan(player: Player?, item: Item) {
        val can = when (item.id) {
            Items.WATERING_CAN_5331 -> 1
            Items.WATERING_CAN_1_5333 -> 2
            Items.WATERING_CAN_2_5334 -> 3
            Items.WATERING_CAN_3_5335 -> 4
            Items.WATERING_CAN_4_5336 -> 5
            Items.WATERING_CAN_5_5337 -> 6
            Items.WATERING_CAN_6_5338 -> 7
            Items.WATERING_CAN_7_5339 -> 8
            Items.WATERING_CAN_8_5340 -> 9
            else -> 0
        }
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOLS_WATERING_CAN_1439, can, true)
    }

    private fun setNoWateringCan(player: Player?) {
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOLS_WATERING_CAN_1439, 0, true)
    }

    private fun hasGardeningTrowel(player: Player?): Boolean =
        getVarbit(player!!, Vars.VARBIT_FARMING_TOOL_TROWEL_LOW_1440) == 1

    private fun setHasGardeningTrowel(player: Player?, hasTrowel: Boolean) {
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOL_TROWEL_LOW_1440, if (hasTrowel) 1 else 0, true)
    }

    private fun getNumBuckets(player: Player?): Int = getVarbit(player!!, Vars.VARBIT_FARMING_TOOL_BUCKET_LOW_1441)

    private fun updateBuckets(player: Player?, amount: Int) {
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOL_BUCKET_LOW_1441, getNumBuckets(player) + amount, true)
    }

    private fun getNumCompost(player: Player?): Int = getVarbit(player!!, Vars.VARBIT_FARMING_TOOLS_COMPOST_COUNT_1442)

    private fun updateCompost(player: Player?, amount: Int) {
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOLS_COMPOST_COUNT_1442, getNumCompost(player) + amount, true)
    }

    private fun getNumSuperCompost(player: Player?): Int = getVarbit(player!!, Vars.VARBIT_FARMING_TOOLS_SUPERCOMPOST_COUNT_1443)

    private fun getNumScarecrows(player: Player?): Int = getVarbit(player!!, SCARECROW_COUNT)

    private fun updateScarecrows(player: Player?, amount: Int) {
        setVarbit(player!!, SCARECROW_COUNT, getNumScarecrows(player) + amount, true)
    }

    private fun updateSuperCompost(player: Player?, amount: Int) {
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOLS_SUPERCOMPOST_COUNT_1443, getNumSuperCompost(player) + amount, true)
    }

    private fun hasMagicSecateurs(player: Player?): Boolean = getVarbit(player!!, Vars.VARBIT_FARMING_TOOL_SECATEURS_TYPE_1848) == 1

    private companion object {
        const val SCARECROW = 6059
        const val SCARECROW_COUNT = 1778
    }

    private fun setHasMagicSecateurs(player: Player?, hasMagic: Boolean) {
        setVarbit(player!!, Vars.VARBIT_FARMING_TOOL_SECATEURS_TYPE_1848, if (hasMagic) 1 else 0, true)
    }

    private fun getHighestCan(player: Player?): Item? {
        player ?: return null
        var highestCan = Item(0)
        for (item in player.inventory.toArray()) {
            if (item == null) continue
            if (item.name.contains("Watering")) {
                if (item.id > highestCan.id) highestCan = item
            }
        }
        return if (highestCan.id == 0) null else highestCan
    }
}
