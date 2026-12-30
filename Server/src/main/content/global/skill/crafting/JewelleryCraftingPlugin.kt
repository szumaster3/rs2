package content.global.skill.crafting

import content.data.Quests
import content.global.skill.slayer.SlayerManager
import content.global.skill.smithing.FURNACES
import core.api.*
import core.game.interaction.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.StringUtils
import shared.consts.Components
import shared.consts.Items
import shared.consts.Sounds

/**
 * Handles jewellery crafting, stringing gold and gem amulets.
 * @author 'Vexia (original JewelleryInterface)
 */
class JewelleryCraftingPlugin : InteractionListener, InterfaceListener {
    private val goldBarIds = intArrayOf(Items.GOLD_BAR_2357, Items.PERFECT_GOLD_BAR_2365)
    private val amuletIds = amulets.keys.toIntArray()
    override fun defineListeners() {

        /*
         * Handles crafting interface.
         */

        onUseWith(IntType.SCENERY, goldBarIds, *FURNACES) { player, used, _ ->
            if (used.id == Items.PERFECT_GOLD_BAR_2365 && isQuestComplete(player, Quests.FAMILY_CREST.questName)) {
                sendMessage(player, "You can no longer smelt this.")
                return@onUseWith false
            }
            openGoldJewelleryInterface(player)
            return@onUseWith true
        }

        /*
         * Handles stringing gold and gem amulets.
         */

        onUseWith(IntType.ITEM, Items.BALL_OF_WOOL_1759, *amuletIds) { player, used, with ->
            val amuletItem = with.asItem()
            val recipe = JewelleryRecipe.forProduct(amuletItem.id) ?: return@onUseWith false
            val resultId = strungProductFor(amuletItem.id) ?: return@onUseWith false

            if (getStatLevel(player, Skills.CRAFTING) < recipe.level) {
                sendMessage(player, "You need a Crafting level of at least ${recipe.level} to do that.")
                return@onUseWith false
            }

            if (removeItem(player, used.id) && removeItem(player, amuletItem)) {
                addItem(player, resultId, 1)
                sendMessage(player, "You put some string on your amulet.")
            }
            return@onUseWith true
        }

        /*
         * Handles crafting salve amulet.
         */

        onUseWith(IntType.ITEM, Items.BALL_OF_WOOL_1759, Items.SALVE_SHARD_4082) { player, used, with ->
            val resultId = strungProductFor(with.id) ?: return@onUseWith false
            if (removeItem(player, used.id) && removeItem(player, with.id)) {
                addItem(player, resultId, 1)
                sendMessage(player, "You carefully string the shard of crystal.")
            }
            return@onUseWith true
        }

        /*
         * Handles enchanting salve amulet.
         */

        onUseWith(IntType.ITEM, Items.TARNS_DIARY_10587, Items.SALVE_AMULET_4081) { player, _, with ->
            if (removeItem(player, with.id)) {
                addItem(player, Items.SALVE_AMULET_E_10588, 1)
            }
            return@onUseWith true
        }
    }

    override fun defineInterfaceListeners() {
        onNative(Components.CRAFTING_GOLD_446) { player, _, opcode, buttonID, slot, _ ->
            if (opcode !in InterfaceOperation.OP1..InterfaceOperation.OP4 || slot != -1) return@onNative false
            if (!clockReady(player, Clocks.SKILLING)) return@onNative true
            val recipe = JewelleryRecipe.forButton(player, buttonID) ?: return@onNative true

            val name = getItemName(recipe.productId).lowercase()

            if (getStatLevel(player, Skills.CRAFTING) < recipe.level) {
                val an = if (StringUtils.isPlusN(name)) "an" else "a"
                sendMessage(player, "You need a crafting level of " + recipe.level + " to craft " + an + " " + name + ".")
                return@onNative true
            }

            if (!inInventory(player, recipe.mould)) {
                sendMessage(player, "You don't have the required mould to make this.")
                return@onNative true
            }

            if (recipe == JewelleryRecipe.SLAYER_RING && !SlayerManager.getInstance(player).flags.isRingUnlocked()) {
                sendMessages(
                    player,
                    "You don't know how to make this. Talk to any Slayer master in order to learn the",
                    "ability that creates Slayer rings.",
                )
                return@onNative true
            }

            val amount = when (opcode) {
                InterfaceOperation.OP1 -> 1
                InterfaceOperation.OP2 -> 5
                InterfaceOperation.OP3 -> Int.MAX_VALUE
                InterfaceOperation.OP4 -> {
                    sendInputDialogue(player, true, "Enter the amount:") { value: Any ->
                        val inputAmount = (value.toString().toIntOrNull() ?: 0).coerceAtLeast(0)
                        if (inputAmount > 0) {
                            make(player, recipe, inputAmount)
                        } else {
                            sendMessage(player, "Invalid amount entered.")
                        }
                    }
                    return@onNative true
                }
                else -> return@onNative false
            }

            make(player, recipe, amount)
            return@onNative true
        }
    }

    companion object {
        private val mouldPanels = listOf(
            Triple(Items.RING_MOULD_1592, 14, 18),
            Triple(Items.NECKLACE_MOULD_1597, 36, 40),
            Triple(Items.AMULET_MOULD_1595, 55, 59),
            Triple(Items.BRACELET_MOULD_11065, 74, 78)
        )

        @JvmStatic
        fun openGoldJewelleryInterface(player: Player) {
            openInterface(player, Components.CRAFTING_GOLD_446)
            val interfaceId = Components.CRAFTING_GOLD_446
            for ((mould, missingMouldPanel, productPanel) in mouldPanels) {
                val hasMould = inInventory(player, mould)
                sendInterfaceConfig(player, interfaceId, missingMouldPanel, hasMould)
                sendInterfaceConfig(player, interfaceId, productPanel, !hasMould)
            }

            for (button in JewelleryRecipe.buttons) {
                val item = JewelleryRecipe.forButton(player, button) ?: continue
                val hasMould = inInventory(player, item.mould)
                if (!hasMould) continue

                val hasAllItems = item.items.all { inInventory(player, it) }
                val meetsRequirements = getStatLevel(player, Skills.CRAFTING) >= item.level
                val itemToSend = if (hasAllItems && meetsRequirements) item.productId else item.placeholder
                sendItemOnInterface(player, interfaceId, item.componentId, itemToSend, 1)
            }
        }

        private val amulets = mapOf(
            Items.GOLD_AMULET_1673      to Items.GOLD_AMULET_1692,
            Items.SAPPHIRE_AMULET_1675  to Items.SAPPHIRE_AMULET_1694,
            Items.EMERALD_AMULET_1677   to Items.EMERALD_AMULET_1696,
            Items.RUBY_AMULET_1679      to Items.RUBY_AMULET_1698,
            Items.DIAMOND_AMULET_1681   to Items.DIAMOND_AMULET_1700,
            Items.DRAGONSTONE_AMMY_1683 to Items.DRAGONSTONE_AMMY_1702,
            Items.ONYX_AMULET_6579      to Items.ONYX_AMULET_6581
        )

        internal fun strungProductFor(id: Int): Int? = when (id) {
            Items.SALVE_SHARD_4082     -> Items.SALVE_AMULET_4081
            Items.UNSTRUNG_SYMBOL_1714 -> Items.UNBLESSED_SYMBOL_1716
            Items.UNSTRUNG_EMBLEM_1720 -> Items.UNPOWERED_SYMBOL_1722
            else -> amulets[id]
        }
    }

    private fun make(player: Player, recipe: JewelleryRecipe, amount: Int) {
        if (amount <= 0 || !clockReady(player, Clocks.SKILLING)) return
        val available = recipe.items.minOf { amountInInventory(player, it) }
        if (available == 0) {
            sendMessage(player, "You don't have the required items to make this item.")
            return
        }
        if (getDynLevel(player, Skills.CRAFTING) < recipe.level) {
            sendMessage(player, "You need a crafting level of ${recipe.level} to craft this.")
            return
        }

        closeInterface(player)
        JewelleryTask(player, recipe, minOf(amount, available)).start()
    }
}

/**
 * Represents a jewellery item craftable with gold.
 * @author Ceikry, Vexia
 */
private enum class JewelleryRecipe(val level: Int, experience: Int, val componentId: Int, val productId: Int, vararg val items: Int) {
    GOLD_RING(5, 15, 19, Items.GOLD_RING_1635, Items.GOLD_BAR_2357),
    SAPPHIRE_RING(20, 40, 21, Items.SAPPHIRE_RING_1637, Items.SAPPHIRE_1607, Items.GOLD_BAR_2357),
    EMERALD_RING(27, 55, 23, Items.EMERALD_RING_1639, Items.EMERALD_1605, Items.GOLD_BAR_2357),
    RUBY_RING(34, 70, 25, Items.RUBY_RING_1641, Items.RUBY_1603, Items.GOLD_BAR_2357),
    PERFECT_RING(40, 70, 25, Items.PERFECT_RING_773, Items.RUBY_1603, Items.PERFECT_GOLD_BAR_2365),
    DIAMOND_RING(43, 85, 27, Items.DIAMOND_RING_1643, Items.DIAMOND_1601, Items.GOLD_BAR_2357),
    DRAGONSTONE_RING(55, 100, 29, Items.DRAGONSTONE_RING_1645, Items.DRAGONSTONE_1615, Items.GOLD_BAR_2357),
    ONYX_RING(67, 115, 31, Items.ONYX_RING_6575, Items.ONYX_6573, Items.GOLD_BAR_2357),

    GOLD_NECKLACE(6, 20, 41, Items.GOLD_NECKLACE_1654, Items.GOLD_BAR_2357),
    SAPPHIRE_NECKLACE(22, 55, 43, Items.SAPPHIRE_NECKLACE_1656, Items.SAPPHIRE_1607, Items.GOLD_BAR_2357),
    EMERALD_NECKLACE(29, 60, 45, Items.EMERALD_NECKLACE_1658, Items.EMERALD_1605, Items.GOLD_BAR_2357),
    RUBY_NECKLACE(40, 75, 47, Items.RUBY_NECKLACE_1660, Items.RUBY_1603, Items.GOLD_BAR_2357),
    PERFECT_NECKLACE(40, 75, 47, Items.PERFECT_NECKLACE_774, Items.RUBY_1603, Items.PERFECT_GOLD_BAR_2365),
    DIAMOND_NECKLACE(56, 90, 49, Items.DIAMOND_NECKLACE_1662, Items.DIAMOND_1601, Items.GOLD_BAR_2357),
    DRAGONSTONE_NECKLACE(72, 105, 51, Items.DRAGON_NECKLACE_1664, Items.DRAGONSTONE_1615, Items.GOLD_BAR_2357),
    ONYX_NECKLACE(82, 120, 53, Items.ONYX_NECKLACE_6577, Items.ONYX_6573, Items.GOLD_BAR_2357),
    SLAYER_RING(75, 15, 34, Items.RING_OF_SLAYING_8_13281, Items.ENCHANTED_GEM_4155, Items.GOLD_BAR_2357),

    GOLD_AMULET(8, 30, 60, Items.GOLD_AMULET_1673, Items.GOLD_BAR_2357),
    SAPPHIRE_AMULET(24, 63, 62, Items.SAPPHIRE_AMULET_1675, Items.SAPPHIRE_1607, Items.GOLD_BAR_2357),
    EMERALD_AMULET(31, 70, 64, Items.EMERALD_AMULET_1677, Items.EMERALD_1605, Items.GOLD_BAR_2357),
    RUBY_AMULET(50, 85, 66, Items.RUBY_AMULET_1679, Items.RUBY_1603, Items.GOLD_BAR_2357),
    DIAMOND_AMULET(70, 100, 68, Items.DIAMOND_AMULET_1681, Items.DIAMOND_1601, Items.GOLD_BAR_2357),
    DRAGONSTONE_AMULET(80, 150, 70, Items.DRAGONSTONE_AMMY_1683, Items.DRAGONSTONE_1615, Items.GOLD_BAR_2357),
    ONYX_AMULET(90, 165, 72, Items.ONYX_AMULET_6579, Items.ONYX_6573, Items.GOLD_BAR_2357),

    GOLD_BRACELET(7, 25, 79, Items.GOLD_BRACELET_11069, Items.GOLD_BAR_2357),
    SAPPHIRE_BRACELET(23, 60, 81, Items.SAPPHIRE_BRACELET_11072, Items.SAPPHIRE_1607, Items.GOLD_BAR_2357),
    EMERALD_BRACELET(30, 65, 83, Items.EMERALD_BRACELET_11076, Items.EMERALD_1605, Items.GOLD_BAR_2357),
    RUBY_BRACELET(42, 80, 85, Items.RUBY_BRACELET_11085, Items.RUBY_1603, Items.GOLD_BAR_2357),
    DIAMOND_BRACELET(58, 95, 87, Items.DIAMOND_BRACELET_11092, Items.DIAMOND_1601, Items.GOLD_BAR_2357),
    DRAGONSTONE_BRACELET(74, 110, 89, Items.DRAGON_BRACELET_11115, Items.DRAGONSTONE_1615, Items.GOLD_BAR_2357),
    ONYX_BRACELET(84, 125, 91, Items.ONYX_BRACELET_11130, Items.ONYX_6573, Items.GOLD_BAR_2357);

    val experience: Double = experience.toDouble()
    val buttonId: Int get() = componentId + 1

    val mould: Int = when {
        name.contains("RING")       -> Items.RING_MOULD_1592
        name.contains("NECKLACE")   -> Items.NECKLACE_MOULD_1597
        name.contains("AMULET")     -> Items.AMULET_MOULD_1595
        name.contains("BRACELET")   -> Items.BRACELET_MOULD_11065
        else -> -1
    }

    val placeholder: Int = when (mould) {
        Items.RING_MOULD_1592       -> Items.RING_PICTURE_1647
        Items.NECKLACE_MOULD_1597   -> Items.NECKLACE_PICTURE_1666
        Items.AMULET_MOULD_1595     -> Items.AMULET_PICTURE_1685
        Items.BRACELET_MOULD_11065  -> Items.BRACELET_PICTURE_11067
        else -> -1
    }

    companion object {
        private val definitions = values()
        private val productMap = definitions.associateBy { it.productId }
        private val byButton = definitions.groupBy { it.buttonId }

        val buttons = byButton.keys

        fun forButton(player: Player, button: Int): JewelleryRecipe? {
            val products = byButton[button] ?: return null
            return if (products.size > 1 && inInventory(player, Items.PERFECT_GOLD_BAR_2365)) {
                products.last()
            } else {
                products.first()
            }
        }

        fun forProduct(id: Int): JewelleryRecipe? {
            return productMap[id]
        }
    }
}

private class JewelleryTask(
    player: Player,
    private val recipe: JewelleryRecipe,
    private var remaining: Int,
) : SkillingTask<Item>(
    player,
    cycleTicks = 5,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false
) {
    private val initialAmount = remaining

    override fun canContinue(): Boolean {
        if (!inInventory(player, recipe.mould)) {
            sendMessage(player, "You don't have the required mould to make this.")
            return false
        }
        if (getStatLevel(player, Skills.CRAFTING) < recipe.level) {
            sendMessage(player, "You need a Crafting level of ${recipe.level} to make this.")
            return false
        }
        if (!allInInventory(player, *recipe.items)) {
            sendMessage(player, if (remaining == initialAmount) "You don't have the required items to make this item." else "You have run out of materials.")
            return false
        }
        return true
    }

    override fun process(): Boolean {
        val success = inventoryTransaction(player) {
            for (id in recipe.items) removeItem(id)
            addItem(recipe.productId)
        }
        if (!success) return true

        playAudio(player, Sounds.FURNACE_2725)
        animate(player, 3243)
        rewardXP(player, Skills.CRAFTING, recipe.experience)
        sendMessage(player, "You make ${getItemName(recipe.productId)}.")
        return --remaining == 0
    }
}
