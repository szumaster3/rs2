package content.global.skill.crafting

import core.api.*
import core.game.dialogue.SkillDialogueHandler
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds
import shared.consts.Scenery as SceneryIds

private const val UNFINISHED_NET = Items.UNFINISHED_NET_14858
private const val EMPTY_SEAWEED_NET = Items.EMPTY_SEAWEED_NET_14859
private const val SEAWEED_NET_LEVEL = 52
private val faladorFarmLoom = Location.create(3039, 3287, 0)

/**
 * Handles weaving items using a loom.
 * @author Vexia
 * @see <a href="https://runescape.wiki/w/Loom?oldid=2093493">Loom crafting reference</a>
 */
class LoomCraftingPlugin : InteractionListener {
    override fun defineListeners() {
        on(IntType.SCENERY, "weave") { player, node ->
            val loom = node.asScenery()
            val recipes = LoomRecipe.values()
            val products = recipes.map { Item(it.productId) }.toTypedArray()
            object : SkillDialogueHandler(player, SkillDialogue.FOUR_OPTION, *products) {
                override fun create(amount: Int, index: Int) {
                    if (amount <= 0) return
                    val recipe = recipes.getOrNull(index) ?: return
                    LoomTask(player, loom, recipe, amount).start()
                }
            }.open()
            return@on true
        }

        onUseWith(IntType.ITEM, UNFINISHED_NET, Items.BRONZE_WIRE_1794) { player, _, _ ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
            if (!hasCraftingLevel(player, SEAWEED_NET_LEVEL)) return@onUseWith true

            if (replaceMaterials(player, EMPTY_SEAWEED_NET, Item(UNFINISHED_NET), Item(Items.BRONZE_WIRE_1794))) {
                rewardXP(player, Skills.CRAFTING, 83.0)
                delayClock(player, Clocks.SKILLING, 1)
            }
            return@onUseWith true
        }
    }
}

private enum class LoomRecipe(
    val productId: Int,
    val materialId: Int,
    val materialAmount: Int,
    val level: Int,
    val experience: Double,
    val materialName: String,
) {
    SACK(Items.EMPTY_SACK_5418, Items.JUTE_FIBRE_5931, 4, 21, 38.0, "jute fibres"),
    BASKET(Items.BASKET_5376, Items.WILLOW_BRANCH_5933, 6, 36, 56.0, "willow branches"),
    CLOTH(Items.STRIP_OF_CLOTH_3224, Items.BALL_OF_WOOL_1759, 4, 10, 12.0, "balls of wool"),
    NET(UNFINISHED_NET, Items.FLAX_1779, 5, SEAWEED_NET_LEVEL, 0.0, "flax"),
}

private class LoomTask(
    player: Player,
    private val loom: Scenery,
    private val recipe: LoomRecipe,
    private var remaining: Int,
) : SkillingTask<Scenery>(
    player,
    loom,
    cycleTicks = 4,
    strength = QueueStrength.NORMAL,
    waitForSkillingClock = false,
) {
    private val productName = getItemName(recipe.productId).lowercase()
    private val article = if (productName.firstOrNull()?.let { it in "aeiou" } == true) "an" else "a"
    private val productWithArticle = "$article $productName"

    override fun canContinue(): Boolean {
        if (!hasCraftingLevel(player, recipe.level)) return false
        if (inInventory(player, recipe.materialId, recipe.materialAmount)) return true

        sendMessage(player, "You need ${recipe.materialAmount} ${recipe.materialName} to weave $productWithArticle.")
        return false
    }

    override fun process(): Boolean {
        if (!replaceMaterials(player, recipe.productId, Item(recipe.materialId, recipe.materialAmount))) return true

        animate(player, Animations.FARMING_USELOOM_2270)
        playAudio(player, Sounds.LOOM_WEAVE_2587)
        if (recipe.experience > 0) rewardXP(player, Skills.CRAFTING, recipe.experience)
        sendMessage(player, "You weave the ${recipe.materialName} into $productWithArticle.")

        if (recipe == LoomRecipe.BASKET && loom.id == SceneryIds.LOOM_8717 &&
            loom.location.withinDistance(faladorFarmLoom) &&
            !hasDiaryTaskComplete(player, DiaryType.FALADOR, 1, 0)
        ) {
            finishDiaryTask(player, DiaryType.FALADOR, 1, 0)
        }

        return --remaining == 0
    }
}

private fun hasCraftingLevel(player: Player, level: Int): Boolean {
    if (getDynLevel(player, Skills.CRAFTING) >= level) return true
    sendMessage(player, "You need a Crafting level of at least $level to do this.")
    return false
}

private fun replaceMaterials(player: Player, productId: Int, vararg materials: Item): Boolean {
    val changes = InventoryChanges(player)
    for (material in materials) {
        if (!changes.removeItem(material)) return false
    }
    return changes.addItem(Item(productId)) && changes.commit()
}
