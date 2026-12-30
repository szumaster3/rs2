package content.global.skill.crafting

import content.data.Quests
import content.global.skill.smithing.FURNACES
import core.api.*
import core.game.dialogue.InputType
import core.game.event.ResourceProducedEvent
import core.game.interaction.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items
import shared.consts.Sounds

/**
 * Handles crafting silver products.
 * @author vddCore
 */
class SilverCraftingPlugin : InteractionListener, InterfaceListener {

    override fun defineListeners() {
        val inputs = intArrayOf(Items.SILVER_BAR_2355, *SilverRecipe.values().map { it.mouldId }.toIntArray())
        onUseWith(IntType.SCENERY, inputs, *FURNACES) { player, _, furnace ->
            if (getDynLevel(player, Skills.CRAFTING) < 16) {
                sendDialogue(player, "You need a Crafting level of at least 16 to do this.")
                return@onUseWith true
            }
            setAttribute(player, "crafting:silver:furnace", furnace.asScenery())
            openInterface(player, Components.CRAFTING_SILVER_CASTING_438)
            return@onUseWith true
        }

        onUseWith(IntType.ITEM, Items.BALL_OF_WOOL_1759, Items.UNSTRUNG_SYMBOL_1714, Items.UNSTRUNG_EMBLEM_1720) { player, _, symbol ->
            val product = JewelleryCraftingPlugin.strungProductFor(symbol.id) ?: return@onUseWith false
            if (!inInventory(player, Items.BALL_OF_WOOL_1759)) {
                sendMessage(player, "You don't have the required item to do that.")
                return@onUseWith true
            }
            val success = inventoryTransaction(player) {
                removeItem(Items.BALL_OF_WOOL_1759)
                replaceItem(symbol.asItem(), Item(product))
            }
            if (!success) {
                sendMessage(player, "You don't have the item to attach the wool to.")
                return@onUseWith true
            }
            rewardXP(player, Skills.CRAFTING, 4.0)
            sendMessage(player, "You carefully attach the wool to the symbol.")
            return@onUseWith true
        }
    }

    override fun defineInterfaceListeners() {
        onOpen(Components.CRAFTING_SILVER_CASTING_438) { player, component ->
            component.afterOpen = { initializeSilverInterface(player, component.id) }
            return@onOpen true
        }

        onNative(Components.CRAFTING_SILVER_CASTING_438) { player, _, opcode, buttonId, slot, _ ->
            if (opcode !in InterfaceOperation.OP1..InterfaceOperation.OP4 || slot != -1) return@onNative false
            if (!clockReady(player, Clocks.SKILLING)) return@onNative true
            val recipe = SilverRecipe.byButton[buttonId] ?: return@onNative true
            val furnace = player.getAttribute<Scenery>("crafting:silver:furnace") ?: return@onNative true
            if (!inInventory(player, Items.SILVER_BAR_2355)) {
                sendDialogue(player, "You need silver bar to make ${getItemName(recipe.productId).lowercase()}.")
                return@onNative true
            }
            if (recipe == SilverRecipe.LIGHTNING_ROD && getQuestStage(player, Quests.CREATURE_OF_FENKENSTRAIN.questName) < 4) {
                sendMessage(player, "You need partial completion of Creature of Fenkenstrain to do that.")
                return@onNative true
            }
            if (recipe == SilverRecipe.SILVTHRIL_CHAIN && !inInventory(player, Items.MITHRIL_BAR_2359)) {
                sendMessage(player, "You need mithril bar to make chain.")
                return@onNative true
            }
            if (!recipe.hasExtras(player)) return@onNative true

            fun make(amount: Int) {
                if (amount <= 0 || !clockReady(player, Clocks.SKILLING)) return
                closeInterface(player)
                SilverTask(player, furnace, recipe, amount).start()
            }

            when (opcode) {
                InterfaceOperation.OP1 -> make(1)
                InterfaceOperation.OP2 -> make(5)
                InterfaceOperation.OP3 -> make(recipe.available(player))
                InterfaceOperation.OP4 -> sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                    make(value.toString().toIntOrNull() ?: return@sendInputDialogue)
                }
            }
            return@onNative true
        }
    }

    private fun initializeSilverInterface(player: Player, interfaceId: Int) {
        for (recipe in SilverRecipe.values()) {
            val button = recipe.buttonId
            val productPanel = if (recipe == SilverRecipe.SILVTHRILL_ROD) 50 else button - 1
            val productModel = if (recipe == SilverRecipe.SILVTHRIL_CHAIN) 76 else button + 1
            val mouldPanel = if (recipe == SilverRecipe.SILVTHRIL_CHAIN) 77 else button + 3
            val hasMould = inInventory(player, recipe.mouldId)

            sendItemOnInterface(player, interfaceId, productModel, recipe.productId, recipe.amount)
            sendItemOnInterface(player, interfaceId, mouldPanel + 1, recipe.mouldId)
            sendInterfaceConfig(player, interfaceId, productPanel, !hasMould)
            sendInterfaceConfig(player, interfaceId, mouldPanel, hasMould)
        }
        sendInterfaceConfig(player, interfaceId, 51, true)
        sendInterfaceConfig(player, interfaceId, 74, true)
    }
}

private enum class SilverRecipe(
    val buttonId: Int,
    val mouldId: Int,
    val productId: Int,
    val amount: Int,
    val level: Int,
    val xp: Double,
    vararg val extras: Int,
) {
    HOLY(16, Items.HOLY_MOULD_1599, Items.UNSTRUNG_SYMBOL_1714, 1, 16, 50.0),
    UNHOLY(23, Items.UNHOLY_MOULD_1594, Items.UNSTRUNG_EMBLEM_1720, 1, 17, 50.0),
    SICKLE(30, Items.SICKLE_MOULD_2976, Items.SILVER_SICKLE_2961, 1, 18, 50.0),
    TIARA(44, Items.TIARA_MOULD_5523, Items.TIARA_5525, 1, 23, 52.5),
    SILVTHRIL_CHAIN(73, Items.CHAIN_LINK_MOULD_13153, Items.SILVTHRIL_CHAIN_13154, 1, 47, 100.0, Items.MITHRIL_BAR_2359),
    LIGHTNING_ROD(37, Items.CONDUCTOR_MOULD_4200, Items.CONDUCTOR_4201, 1, 20, 50.0),
    SILVTHRILL_ROD(52, Items.ROD_CLAY_MOULD_7649, Items.SILVTHRILL_ROD_7637, 1, 25, 55.0, Items.MITHRIL_BAR_2359, Items.SAPPHIRE_1607),
    CROSSBOW_BOLTS(66, Items.BOLT_MOULD_9434, Items.SILVER_BOLTS_UNF_9382, 10, 21, 50.0),
    DEMONIC_SIGIL(59, Items.DEMONIC_SIGIL_MOULD_6747, Items.DEMONIC_SIGIL_6748, 1, 30, 50.0);

    fun available(player: Player): Int {
        var count = amountInInventory(player, Items.SILVER_BAR_2355)
        for (id in extras) count = minOf(count, amountInInventory(player, id))
        return count
    }

    fun hasExtras(player: Player, hasProcessed: Boolean = false): Boolean {
        val missing = extras.firstOrNull { !inInventory(player, it) } ?: return true
        val message = if (missing == Items.MITHRIL_BAR_2359) {
            if (hasProcessed) "You have run out of mithril bars." else "You need a mithril bar to make this."
        } else {
            if (hasProcessed) "You have run out of sapphires." else "You need a sapphire to make this."
        }
        sendMessage(player, message)
        return false
    }

    companion object {
        val byButton = values().associateBy { it.buttonId }
    }
}

private class SilverTask(
    player: Player,
    private val furnace: Scenery,
    private val recipe: SilverRecipe,
    private var remaining: Int,
) : SkillingTask<Scenery>(
    player,
    furnace,
    cycleTicks = 5,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false
) {
    private val initialAmount = remaining

    override fun canContinue(): Boolean {
        if (getDynLevel(player, Skills.CRAFTING) < recipe.level) {
            sendMessage(player, "You need a Crafting level of ${recipe.level} to make this.")
            return false
        }
        if (!inInventory(player, recipe.mouldId)) {
            sendMessage(player, "You need the ${getItemName(recipe.mouldId).lowercase()} to make this.")
            return false
        }
        if (!inInventory(player, Items.SILVER_BAR_2355)) {
            sendMessage(player, if (remaining == initialAmount) "You need a silver bar to make this." else "You have run out of silver bars.")
            return false
        }
        return recipe.hasExtras(player, hasProcessed = remaining < initialAmount)
    }

    override fun process(): Boolean {
        val success = inventoryTransaction(player) {
            removeItem(Items.SILVER_BAR_2355)
            for (id in recipe.extras) removeItem(id)
            addItem(recipe.productId, recipe.amount)
        }
        if (!success) return true

        animate(player, Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243)
        playAudio(player, Sounds.FURNACE_2725)
        rewardXP(player, Skills.CRAFTING, recipe.xp)
        player.dispatch(ResourceProducedEvent(recipe.productId, recipe.amount, furnace, original = Items.SILVER_BAR_2355))
        return --remaining == 0
    }
}
