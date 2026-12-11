package content.global.skill.crafting.jewellery

import content.data.Quests
import content.global.skill.crafting.FURNACES
import content.global.skill.slayer.SlayerManager
import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.StringUtils
import shared.consts.Components
import shared.consts.Items

/**
 * @author 'Vexia (original JewelleryInterface)
 */
class JewelleryCraftingPlugin : InteractionListener, InterfaceListener {

    private val goldBarIds = intArrayOf(Items.GOLD_BAR_2357, Items.PERFECT_GOLD_BAR_2365)
    private val amuletId = JewelleryStringing.amuletIds()

    override fun defineListeners() {

        /*
         * Handles crafting interface.
         */

        onUseWith(IntType.SCENERY, goldBarIds, *FURNACES) { player, used, _ ->
            if (used.id == Items.PERFECT_GOLD_BAR_2365 && isQuestComplete(player, Quests.FAMILY_CREST.questName)) {
                sendMessage(player, "You can no longer smelt this.")
                return@onUseWith false
            }
            GoldJewelleryCrafting.openGoldJewelleryInterface(player)
            return@onUseWith true
        }

        /*
         * Handles crafting onyx amulet.
         */

        onUseWith(IntType.ITEM, Items.BALL_OF_WOOL_1759, *amuletId) { player, used, with ->
            val amuletItem = with.asItem()
            val data = Jewellery.forProduct(amuletItem.id) ?: return@onUseWith false
            val resultId = JewelleryStringing.productFor(amuletItem.id) ?: return@onUseWith false

            if (getStatLevel(player, Skills.CRAFTING) < data.level) {
                sendMessage(player, "You need a Crafting level of at least ${data.level} to do that.")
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
            val resultId = JewelleryStringing.productFor(with.id) ?: return@onUseWith false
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
            var amount = 0
            val data = Jewellery.forButton(player, buttonID) ?: return@onNative true

            val name = getItemName(data.productId).lowercase()

            if (getStatLevel(player, Skills.CRAFTING) < data.level) {
                val an = if (StringUtils.isPlusN(name)) "an" else "a"
                sendMessage(player, "You need a crafting level of " + data.level + " to craft " + an + " " + name + ".")
                return@onNative true
            }

            var flag = false

            if (name.contains("ring") && !player.inventory.contains(RING_MOULD, 1)) {
                flag = true
            }
            if (name.contains("necklace") && !player.inventory.contains(NECKLACE_MOULD, 1)) {
                flag = true
            }
            if (name.contains("amulet") && !player.inventory.contains(AMULET_MOULD, 1)) {
                flag = true
            }
            if (name.contains("bracelet") && !player.inventory.contains(BRACELET_MOULD, 1)) {
                flag = true
            }

            if (flag) {
                sendMessage(player, "You don't have the required mould to make this.")
                return@onNative flag
            }

            if (!SlayerManager.getInstance(player).flags.isRingUnlocked() &&
                data == Jewellery.SLAYER_RING
            ) {
                sendMessages(
                    player,
                    "You don't know how to make this. Talk to any Slayer master in order to learn the",
                    "ability that creates Slayer rings.",
                )
                return@onNative true
            }

            when (opcode) {
                InterfaceOperation.OP1 -> amount = 1
                InterfaceOperation.OP2 -> amount = 5
                InterfaceOperation.OP3 -> {
                    amount = data.items.minOfOrNull { player.inventory.getAmount(Item(it)) } ?: 0
                }

                InterfaceOperation.OP4 -> {
                    val d: Jewellery = data
                    sendInputDialogue(player, true, "Enter the amount:") { value: Any ->
                        val inputAmount = (value.toString().toIntOrNull() ?: 0).coerceAtLeast(0)
                        if (inputAmount > 0) {
                            GoldJewelleryCrafting.make(player, d, inputAmount)
                        } else {
                            sendMessage(player, "Invalid amount entered.")
                        }
                    }
                    return@onNative true
                }
            }

            GoldJewelleryCrafting.make(player, data, amount)
            return@onNative true
        }
    }
}
