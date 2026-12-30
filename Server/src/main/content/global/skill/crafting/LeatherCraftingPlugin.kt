package content.global.skill.crafting

import core.api.*
import core.game.interaction.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.StringUtils
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items

/**
 * Handles sewing leather armour, fitting steel studs and adding kebbit claws to vambraces.
 * @author 'Vexia
 */
class LeatherCraftingPlugin : InteractionListener, InterfaceListener {
    override fun defineListeners() {
        for ((materialId, recipes) in LeatherRecipe.values().groupBy { it.materialId }) {
            val toolId = recipes.first().attachmentId ?: Items.NEEDLE_1733
            val products = recipes.map { it.productId }.toIntArray()
            onUseWith(IntType.ITEM, toolId, materialId) { player, _, _ ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                if (toolId == Items.NEEDLE_1733 && !inInventory(player, Items.THREAD_1734)) {
                    sendDialogue(player, "You need thread to make this.")
                    return@onUseWith true
                }

                closeDialogue(player)
                if (materialId == Items.LEATHER_1741) {
                    openInterface(player, Components.LEATHER_CRAFTING_154)
                    return@onUseWith true
                }

                sendSkillDialogue(player) {
                    withItems(*products)
                    create { id, amount ->
                        val recipe = recipes.first { it.productId == id }
                        recipe.start(player, amount)
                    }
                    calculateMaxAmount { id -> recipes.first { it.productId == id }.available(player) }
                }
                return@onUseWith true
            }
        }
    }

    override fun defineInterfaceListeners() {
        on(Components.LEATHER_CRAFTING_154) { player, _, opcode, buttonId, _, _ ->
            val recipe = when (buttonId) {
                28 -> LeatherRecipe.LEATHER_BODY
                29 -> LeatherRecipe.LEATHER_GLOVES
                30 -> LeatherRecipe.LEATHER_BOOTS
                31 -> LeatherRecipe.LEATHER_VAMBRACES
                32 -> LeatherRecipe.LEATHER_CHAPS
                33 -> LeatherRecipe.LEATHER_COIF
                34 -> LeatherRecipe.LEATHER_COWL
                else -> return@on true
            }
            when (opcode) {
                155 -> recipe.start(player, 1)
                196 -> recipe.start(player, 5)
                124 -> recipe.start(player, recipe.available(player))
                199 -> sendInputDialogue(player, true, "Enter the amount:") { value ->
                    val amount = value.toString().toIntOrNull() ?: return@sendInputDialogue
                    recipe.start(player, amount)
                }
            }
            return@on true
        }
    }
}

private enum class LeatherRecipe(
    val materialId: Int,
    val productId: Int,
    val amount: Int,
    val level: Int,
    val xp: Double,
    val pair: Boolean = false,
    val attachmentId: Int? = null,
) {
    LEATHER_BODY(Items.LEATHER_1741, Items.LEATHER_BODY_1129, 1, 14, 25.0),
    LEATHER_GLOVES(Items.LEATHER_1741, Items.LEATHER_GLOVES_1059, 1, 1, 13.8, pair = true),
    LEATHER_BOOTS(Items.LEATHER_1741, Items.LEATHER_BOOTS_1061, 1, 7, 16.0, pair = true),
    LEATHER_COWL(Items.LEATHER_1741, Items.LEATHER_COWL_1167, 1, 9, 18.5),
    LEATHER_VAMBRACES(Items.LEATHER_1741, Items.LEATHER_VAMBRACES_1063, 1, 11, 22.0, pair = true),
    LEATHER_CHAPS(Items.LEATHER_1741, Items.LEATHER_CHAPS_1095, 1, 18, 27.0),
    LEATHER_COIF(Items.LEATHER_1741, Items.COIF_1169, 1, 38, 37.0),
    HARD_LEATHER_BODY(Items.HARD_LEATHER_1743, Items.HARDLEATHER_BODY_1131, 1, 28, 35.0),
    STUDDED_BODY(Items.LEATHER_BODY_1129, Items.STUDDED_BODY_1133, 1, 41, 40.0, attachmentId = Items.STEEL_STUDS_2370),
    STUDDED_CHAPS(Items.LEATHER_CHAPS_1095, Items.STUDDED_CHAPS_1097, 1, 44, 42.0, attachmentId = Items.STEEL_STUDS_2370),
    SNAKESKIN_BODY(Items.SNAKESKIN_6289, Items.SNAKESKIN_BODY_6322, 15, 53, 55.0),
    SNAKESKIN_CHAPS(Items.SNAKESKIN_6289, Items.SNAKESKIN_CHAPS_6324, 12, 51, 50.0),
    SNAKESKIN_VAMBRACES(Items.SNAKESKIN_6289, Items.SNAKESKIN_VAMBRACES_6330, 8, 47, 35.0, pair = true),
    SNAKESKIN_BANDANA(Items.SNAKESKIN_6289, Items.SNAKESKIN_BANDANA_6326, 5, 48, 45.0),
    SNAKESKIN_BOOTS(Items.SNAKESKIN_6289, Items.SNAKESKIN_BOOTS_6328, 6, 45, 30.0, pair = true),
    GREEN_DHIDE_VAMBRACES(Items.GREEN_D_LEATHER_1745, Items.GREEN_DHIDE_VAMBRACES_1065, 1, 57, 62.0, pair = true),
    GREEN_DHIDE_CHAPS(Items.GREEN_D_LEATHER_1745, Items.GREEN_DHIDE_CHAPS_1099, 2, 60, 124.0),
    GREEN_DHIDE_BODY(Items.GREEN_D_LEATHER_1745, Items.GREEN_DHIDE_BODY_1135, 3, 63, 186.0),
    BLUE_DHIDE_VAMBRACES(Items.BLUE_D_LEATHER_2505, Items.BLUE_DHIDE_VAMBRACES_2487, 1, 66, 70.0, pair = true),
    BLUE_DHIDE_CHAPS(Items.BLUE_D_LEATHER_2505, Items.BLUE_DHIDE_CHAPS_2493, 2, 68, 140.0),
    BLUE_DHIDE_BODY(Items.BLUE_D_LEATHER_2505, Items.BLUE_DHIDE_BODY_2499, 3, 71, 210.0),
    RED_DHIDE_VAMBRACES(Items.RED_DRAGON_LEATHER_2507, Items.RED_DHIDE_VAMBRACES_2489, 1, 73, 78.0, pair = true),
    RED_DHIDE_CHAPS(Items.RED_DRAGON_LEATHER_2507, Items.RED_DHIDE_CHAPS_2495, 2, 73, 156.0),
    RED_DHIDE_BODY(Items.RED_DRAGON_LEATHER_2507, Items.RED_DHIDE_BODY_2501, 3, 77, 234.0),
    BLACK_DHIDE_VAMBRACES(Items.BLACK_D_LEATHER_2509, Items.BLACK_DHIDE_VAMBRACES_2491, 1, 79, 86.0, pair = true),
    BLACK_DHIDE_CHAPS(Items.BLACK_D_LEATHER_2509, Items.BLACK_DHIDE_CHAPS_2497, 2, 82, 172.0),
    BLACK_DHIDE_BODY(Items.BLACK_D_LEATHER_2509, Items.BLACK_DHIDE_BODY_2503, 3, 84, 258.0),
    YAK_BODY(Items.CURED_YAK_HIDE_10820, Items.YAK_HIDE_ARMOUR_10822, 2, 46, 32.0),
    YAK_LEGS(Items.CURED_YAK_HIDE_10820, Items.YAK_HIDE_ARMOUR_10824, 1, 43, 32.0),
    SPIKED_VAMBRACES_LEATHER(Items.LEATHER_VAMBRACES_1063, Items.SPIKY_VAMBRACES_10077, 1, 32, 6.0, attachmentId = Items.KEBBIT_CLAWS_10113),
    SPIKED_VAMBRACES_GREEN(Items.GREEN_DHIDE_VAMBRACES_1065, Items.GREEN_SPIKY_VAMBRACES_10079, 1, 32, 6.0, attachmentId = Items.KEBBIT_CLAWS_10113),
    SPIKED_VAMBRACES_BLUE(Items.BLUE_DHIDE_VAMBRACES_2487, Items.BLUE_SPIKY_VAMBRACES_10081, 1, 32, 6.0, attachmentId = Items.KEBBIT_CLAWS_10113),
    SPIKED_VAMBRACES_RED(Items.RED_DHIDE_VAMBRACES_2489, Items.RED_SPIKY_VAMBRACES_10083, 1, 32, 6.0, attachmentId = Items.KEBBIT_CLAWS_10113),
    SPIKED_VAMBRACES_BLACK(Items.BLACK_DHIDE_VAMBRACES_2491, Items.BLACK_SPIKY_VAMBRACES_10085, 1, 32, 6.0, attachmentId = Items.KEBBIT_CLAWS_10113);

    fun available(player: Player): Int {
        val count = amountInInventory(player, materialId) / amount
        val attachment = attachmentId ?: return count
        return minOf(count, amountInInventory(player, attachment))
    }

    fun start(player: Player, quantity: Int) {
        if (quantity <= 0 || !clockReady(player, Clocks.SKILLING)) return
        closeInterface(player)
        LeatherTask(player, this, quantity).start()
    }
}

private class LeatherTask(
    player: Player,
    private val recipe: LeatherRecipe,
    private var remaining: Int,
) : SkillingTask<Item>(
    player,
    cycleTicks = 2,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    private val initialAmount = remaining
    private val product = getItemName(recipe.productId).lowercase()
    private val article = if (StringUtils.isPlusN(product)) "an" else "a"

    override fun canContinue(): Boolean {
        val level = if (recipe.materialId == Items.LEATHER_1741) {
            getDynLevel(player, Skills.CRAFTING)
        } else {
            getStatLevel(player, Skills.CRAFTING)
        }
        if (level < recipe.level) {
            sendDialogue(player, "You need a Crafting level of ${recipe.level} to make $article $product.")
            return false
        }

        val attachment = recipe.attachmentId
        if (attachment != null && !inInventory(player, attachment)) {
            sendDialogue(player, "You need ${getItemName(attachment).lowercase()} to make this.")
            return false
        }
        if (attachment == null && !inInventory(player, Items.NEEDLE_1733)) {
            sendDialogue(player, "You need a needle to make this.")
            return false
        }
        if (attachment == null && !inInventory(player, Items.THREAD_1734)) {
            sendDialogue(player, "You need thread to make this.")
            return false
        }
        if (inInventory(player, recipe.materialId, recipe.amount)) return true
        val name = getItemName(recipe.materialId).lowercase()
        sendMessage(
            player,
            if (remaining == initialAmount) "You do not have enough $name to make this."
            else "You have run out of ${if (recipe.amount == 1) name else "${name}s"}."
        )
        return false
    }

    override fun process(): Boolean {
        val attachment = recipe.attachmentId
        val thread = if (attachment == null) findItem(player, Items.THREAD_1734) ?: return true else null
        val usedReel = thread != null && thread.charge >= 1003
        val success = inventoryTransaction(player) {
            removeItem(recipe.materialId, recipe.amount)
            if (attachment != null) removeItem(attachment)
            if (thread != null) {
                if (usedReel) updateStack(thread, thread.amount - 1, 1000)
                else updateStack(thread, thread.amount, thread.charge + 1)
            }
            addItem(recipe.productId)
        }
        if (!success) return true
        if (usedReel) sendMessage(player, "You use up one of your reels of thread.")

        animate(player, Animations.HUMAN_LEATHER_CRAFTING_1249)
        rewardXP(player, Skills.CRAFTING, recipe.xp)
        sendMessage(player, if (recipe.pair) "You make a pair of $product." else "You make $article $product.")
        if (recipe == LeatherRecipe.LEATHER_GLOVES) finishDiaryTask(player, DiaryType.LUMBRIDGE, 1, 3)
        return --remaining == 0
    }
}
