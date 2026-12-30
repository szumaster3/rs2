package content.global.skill.crafting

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
 * Handles melting sand with soda ash, blowing glass and wiring light orbs.
 */
class GlassCraftingPlugin : InteractionListener, InterfaceListener {
    override fun defineListeners() {
        val inputs = intArrayOf(Items.SODA_ASH_1781, Items.BUCKET_OF_SAND_1783, Items.SANDBAG_9943)
        onUseWith(IntType.SCENERY, inputs, *FURNACES) { player, _, furnace ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
            if (availableGlass(player) == 0) {
                sendMessage(player, "You need soda ash and sand to make molten glass.")
                return@onUseWith true
            }
            sendSkillDialogue(player) {
                withItems(Items.MOLTEN_GLASS_1775)
                create { _, amount ->
                    if (amount > 0) MoltenGlassTask(player, furnace.asScenery(), amount).start()
                }
                calculateMaxAmount { availableGlass(player) }
            }
            return@onUseWith true
        }

        onUseWith(IntType.ITEM, Items.GLASSBLOWING_PIPE_1785, Items.MOLTEN_GLASS_1775) { player, _, _ ->
            openInterface(player, Components.CRAFTING_GLASS_542)
            return@onUseWith true
        }

        onUseWith(IntType.ITEM, Items.CAVE_GOBLIN_WIRE_10981, EMPTY_ORB_ID) { player, _, _ ->
            if (!GlassRecipe.EMPTY_LIGHT_ORB.hasLevel(player)) return@onUseWith true
            val success = inventoryTransaction(player) {
                removeItem(Items.CAVE_GOBLIN_WIRE_10981)
                removeItem(EMPTY_ORB_ID)
                addItem(Items.LIGHT_ORB_10973)
            }
            if (!success) return@onUseWith true

            rewardXP(player, Skills.CRAFTING, 104.0)
            player.dispatch(ResourceProducedEvent(Items.LIGHT_ORB_10973, 1, player))
            return@onUseWith true
        }
    }

    override fun defineInterfaceListeners() {
        on(Components.CRAFTING_GLASS_542) { player, _, opcode, buttonId, _, _ ->
            val recipe = GlassRecipe.byButton[buttonId] ?: return@on true
            if (!hasPipe(player)) return@on true
            if (!inInventory(player, Items.MOLTEN_GLASS_1775)) {
                sendMessage(player, "You need molten glass to do this.")
                return@on true
            }
            if (!recipe.hasLevel(player)) return@on true

            when (opcode) {
                155 -> make(player, recipe, 1)
                196 -> make(player, recipe, 5)
                124 -> make(player, recipe, amountInInventory(player, Items.MOLTEN_GLASS_1775))
                199 -> sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                    val amount = value.toString().toIntOrNull() ?: return@sendInputDialogue
                    make(player, recipe, amount)
                }
            }
            return@on true
        }
    }

    private fun make(player: Player, recipe: GlassRecipe, amount: Int) {
        if (amount <= 0 || !clockReady(player, Clocks.SKILLING)) return
        closeInterface(player)
        GlassblowingTask(player, recipe, amount).start()
    }

    companion object {
        internal fun blowUnpoweredOrbs(player: Player, amount: Int) {
            if (amount <= 0 || !clockReady(player, Clocks.SKILLING)) return
            GlassblowingTask(player, GlassRecipe.UNPOWERED_ORB, amount).start()
        }
    }
}

private const val EMPTY_ORB_ID = Items.EMPTY_LIGHT_ORB_10980

private enum class GlassRecipe(val buttonId: Int, val productId: Int, val level: Int, val xp: Double) {
    EMPTY_VIAL(38, Items.VIAL_229, 33, 35.0),
    UNPOWERED_ORB(39, Items.UNPOWERED_ORB_567, 46, 52.5),
    BEER_GLASS(40, Items.BEER_GLASS_1919, 1, 17.5),
    EMPTY_CANDLE_LANTERN(41, Items.CANDLE_LANTERN_4527, 4, 19.0),
    EMPTY_OIL_LAMP(42, Items.OIL_LAMP_4525, 12, 25.0),
    LANTERN_LENS(43, Items.LANTERN_LENS_4542, 49, 55.0),
    FISHBOWL(44, Items.FISHBOWL_6667, 42, 42.5),
    EMPTY_LIGHT_ORB(45, EMPTY_ORB_ID, 87, 70.0);

    fun hasLevel(player: Player): Boolean {
        if (hasLevelDyn(player, Skills.CRAFTING, level)) return true
        sendMessage(player, "You need a Crafting level of $level to make this.")
        return false
    }

    companion object {
        val byButton = values().associateBy { it.buttonId }
    }
}

private class GlassblowingTask(
    player: Player,
    private val recipe: GlassRecipe,
    private var remaining: Int,
) : SkillingTask<Item>(player, cycleTicks = 3, strength = QueueStrength.WEAK) {
    private val initialAmount = remaining

    override fun canContinue(): Boolean {
        if (!hasPipe(player)) return false
        if (inInventory(player, Items.MOLTEN_GLASS_1775)) return true
        sendMessage(player, if (remaining == initialAmount) "You need molten glass to do this." else "You have run out of molten glass.")
        return false
    }

    override fun process(): Boolean {
        val success = inventoryTransaction(player) {
            removeItem(Items.MOLTEN_GLASS_1775)
            addItem(recipe.productId)
        }
        if (!success) return true

        playAudio(player, Sounds.GLASSBLOWING_2724)
        animate(player, Animations.HUMAN_GLASSBLOWING_884)
        rewardXP(player, Skills.CRAFTING, recipe.xp)
        player.dispatch(ResourceProducedEvent(recipe.productId, 1, player))
        val article = when (recipe) {
            GlassRecipe.UNPOWERED_ORB, GlassRecipe.EMPTY_OIL_LAMP, GlassRecipe.EMPTY_LIGHT_ORB -> "an"
            else -> "a"
        }
        sendMessage(player, "You make $article ${getItemName(recipe.productId)}.")
        return --remaining == 0
    }
}

private class MoltenGlassTask(
    player: Player,
    furnace: Scenery,
    private var remaining: Int,
) : SkillingTask<Scenery>(player, furnace, cycleTicks = 2, strength = QueueStrength.WEAK) {
    private val initialAmount = remaining

    override fun canContinue(): Boolean {
        if (!inInventory(player, Items.SODA_ASH_1781)) {
            sendMessage(player, if (remaining == initialAmount) "You need soda ash and sand to make molten glass." else "You have run out of soda ash.")
            return false
        }
        if (anyInInventory(player, Items.BUCKET_OF_SAND_1783, Items.SANDBAG_9943)) return true
        sendMessage(player, if (remaining == initialAmount) "You need soda ash and sand to make molten glass." else "You have run out of sand.")
        return false
    }

    override fun process(): Boolean {
        val bucket = inInventory(player, Items.BUCKET_OF_SAND_1783)
        val sand = if (bucket) Items.BUCKET_OF_SAND_1783 else Items.SANDBAG_9943
        val container = if (bucket) Items.BUCKET_1925 else Items.EMPTY_SACK_5418
        val success = inventoryTransaction(player) {
            removeItem(Items.SODA_ASH_1781)
            removeItem(sand)
            addItem(container)
            addItem(Items.MOLTEN_GLASS_1775)
        }
        if (!success) return true

        playAudio(player, Sounds.FURNACE_2725)
        animate(player, Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243)
        sendMessage(player, "You heat the sand and soda ash in the furnace to make glass.")
        rewardXP(player, Skills.CRAFTING, 20.0)
        player.dispatch(ResourceProducedEvent(Items.MOLTEN_GLASS_1775, 1, player))
        return --remaining == 0
    }
}

private fun availableGlass(player: Player): Int {
    val sand = amountInInventory(player, Items.BUCKET_OF_SAND_1783) + amountInInventory(player, Items.SANDBAG_9943)
    return minOf(amountInInventory(player, Items.SODA_ASH_1781), sand)
}

private fun hasPipe(player: Player): Boolean {
    if (inInventory(player, Items.GLASSBLOWING_PIPE_1785)) return true
    sendMessage(player, "You need a glassblowing pipe to do this.")
    return false
}
