package content.global.skill.crafting

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Sounds

/**
 * Handles crafting the battle staves.
 */
class BattlestaffCraftingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in BattlestaffRecipe.values()) {
            onUseWith(IntType.ITEM, recipe.orbId, Items.BATTLESTAFF_1391) { player, _, _ ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                if (!recipe.hasRequiredLevel(player)) return@onUseWith true

                when (recipe.availablePairs(player)) {
                    0 -> sendMessage(player, "You don't have the required materials.")
                    1 -> BattlestaffTask(player, recipe, 1).start()
                    else -> sendSkillDialogue(player) {
                        withItems(recipe.productId)
                        create { _, amount ->
                            if (amount > 0 && recipe.hasRequiredLevel(player)) {
                                BattlestaffTask(player, recipe, amount).start()
                            }
                        }
                        calculateMaxAmount { recipe.availablePairs(player) }
                    }
                }
                return@onUseWith true
            }
        }
    }
}

private enum class BattlestaffRecipe(
    val orbId: Int,
    val productId: Int,
    val level: Int,
    val experience: Double,
) {
    WATER(Items.WATER_ORB_571, Items.WATER_BATTLESTAFF_1395, 54, 100.0),
    EARTH(Items.EARTH_ORB_575, Items.EARTH_BATTLESTAFF_1399, 58, 112.5),
    FIRE(Items.FIRE_ORB_569, Items.FIRE_BATTLESTAFF_1393, 62, 125.0),
    AIR(Items.AIR_ORB_573, Items.AIR_BATTLESTAFF_1397, 66, 137.5);

    fun availablePairs(player: Player): Int = minOf(
        amountInInventory(player, orbId),
        amountInInventory(player, Items.BATTLESTAFF_1391),
    )

    fun hasRequiredLevel(player: Player): Boolean {
        if (hasLevelDyn(player, Skills.CRAFTING, level)) return true
        sendMessage(player, "You need a Crafting level of $level to make this.")
        return false
    }
}

private class BattlestaffTask(
    player: Player,
    private val recipe: BattlestaffRecipe,
    private var remaining: Int,
) : SkillingTask<Item>(
    player,
    cycleTicks = 2,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    private val initialAmount = remaining

    override fun canContinue(): Boolean {
        if (recipe.availablePairs(player) > 0) return true

        sendMessage(player, if (remaining == initialAmount) "You don't have the required materials." else "You have run out of battlestaves or orbs.")
        return false
    }

    override fun process(): Boolean {
        if (!craftBattlestaff(player, recipe)) return true
        return --remaining == 0 || !recipe.hasRequiredLevel(player)
    }
}

private fun craftBattlestaff(player: Player, recipe: BattlestaffRecipe): Boolean {
    val success = inventoryTransaction(player) {
        removeItem(recipe.orbId)
        removeItem(Items.BATTLESTAFF_1391)
        addItem(recipe.productId)
    }
    if (!success) return false

    playAudio(player, Sounds.ATTACH_ORB_2585)
    rewardXP(player, Skills.CRAFTING, recipe.experience)
    if (recipe == BattlestaffRecipe.AIR) finishDiaryTask(player, DiaryType.VARROCK, 2, 6)
    return true
}
