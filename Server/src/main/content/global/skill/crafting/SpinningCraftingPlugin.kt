package content.global.skill.crafting

import content.region.kandarin.east_ardougne.diary.ArdougneAchievementDiary
import core.api.*
import core.game.interaction.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items
import shared.consts.Sounds
import shared.consts.Scenery as SceneryIds

/**
 * Handles the spinning wheel interface and spinning golden fleece.
 * @author 'Vexia (original SpinningPulse)
 * @see <a href="https://runescape.wiki/w/Spinning_wheel?oldid=2051469">Spinning wheel reference</a>
 */
class SpinningCraftingPlugin : InteractionListener, InterfaceListener {
    override fun defineListeners() {

        /*
         * Handles interaction with spinning wheel.
         */

        on(spinningWheels, IntType.SCENERY, "spin") { player, obj ->
            setAttribute(player, "current_spinning_wheel", obj)
            openInterface(player, Components.CRAFTING_SPINNING_459)
            return@on true
        }

        /*
         * Handles creating golden wool.
         */

        onUseWith(IntType.SCENERY, Items.GOLDEN_FLEECE_3693, *spinningWheels) { player, _, with ->
            if (removeItem(player, Items.GOLDEN_FLEECE_3693)) {
                lock(player, 3)
                playAudio(player, Sounds.SPINNING_2590)
                animate(player, 894)
                animateScenery(with.asScenery(), 466)
                addItem(player, Items.GOLDEN_WOOL_3694)
                sendDialogue(player, "You spin the Golden Fleece into a ball of Golden Wool.")
            }
            return@onUseWith true
        }
    }

    override fun defineInterfaceListeners() {

        onNative(Components.CRAFTING_SPINNING_459) { player, _, operation, buttonID, _, _ ->
            if (operation !in InterfaceOperation.OP1..InterfaceOperation.OP4) return@onNative false
            val recipe = SpinningRecipe.forButton(player, buttonID) ?: return@onNative false

            if (!inInventory(player, recipe.materialId, 1)) {
                sendMessage(player, "You need ${getItemName(recipe.materialId).lowercase()} to make this.")
                return@onNative true
            }

            val wheel = getAttribute<Scenery?>(player, "current_spinning_wheel", null) ?: return@onNative true

            val amount = when (operation) {
                InterfaceOperation.OP2 -> 5
                InterfaceOperation.OP3 -> amountInInventory(player, recipe.materialId)
                InterfaceOperation.OP4 -> {
                    sendInputDialogue(player, true, "Enter the amount:") { value ->
                        val valueAmount = value.toString().toIntOrNull() ?: return@sendInputDialogue
                        if (valueAmount <= 0) {
                            return@sendInputDialogue
                        }

                        closeInterface(player)
                        startSpinning(player, recipe, wheel, valueAmount)
                    }

                    return@onNative true
                }

                else -> 1
            }

            closeInterface(player)
            startSpinning(player, recipe, wheel, amount)
            return@onNative true
        }
    }

    companion object {
        internal fun spinFlax(player: Player, wheel: Scenery, amount: Int) {
            startSpinning(player, SpinningRecipe.FLAX, wheel, amount)
        }
    }
}

private val spinningWheels = intArrayOf(
    SceneryIds.SPINNING_WHEEL_2644,
    SceneryIds.SPINNING_WHEEL_4309,
    SceneryIds.SPINNING_WHEEL_8748,
    SceneryIds.SPINNING_WHEEL_20365,
    SceneryIds.SPINNING_WHEEL_21304,
    SceneryIds.SPINNING_WHEEL_25824,
    SceneryIds.SPINNING_WHEEL_26143,
    SceneryIds.SPINNING_WHEEL_34497,
    SceneryIds.SPINNING_WHEEL_36970,
    SceneryIds.SPINNING_WHEEL_37476,
)

private enum class SpinningRecipe(
    val buttonId: Int,
    val materialId: Int,
    val productId: Int,
    val level: Int,
    val experience: Double,
) {
    WOOL(25, Items.WOOL_1737, Items.BALL_OF_WOOL_1759, 1, 2.5),
    BLACK_WOOL(25, Items.BLACK_WOOL_15415, Items.BALL_OF_BLACK_WOOL_15416, 1, 2.5),
    FLAX(22, Items.FLAX_1779, Items.BOW_STRING_1777, 10, 15.0),
    MAGIC_ROOTS(27, Items.MAGIC_ROOTS_6051, Items.MAGIC_STRING_6038, 19, 30.0),
    SINEW(31, Items.SINEW_9436, Items.CROSSBOW_STRING_9438, 10, 15.0),
    OAK_ROOTS(35, Items.OAK_ROOTS_6043, Items.CROSSBOW_STRING_9438, 10, 15.0),
    WILLOW_ROOTS(35, Items.WILLOW_ROOTS_6045, Items.CROSSBOW_STRING_9438, 10, 15.0),
    MAPLE_ROOTS(35, Items.MAPLE_ROOTS_6047, Items.CROSSBOW_STRING_9438, 10, 15.0),
    YEW_ROOTS(35, Items.YEW_ROOTS_6049, Items.CROSSBOW_STRING_9438, 10, 15.0),
    YAK(39, Items.HAIR_10814, Items.ROPE_954, 30, 25.0);

    companion object {
        private val byButton = values().groupBy { it.buttonId }

        fun forButton(player: Player, buttonId: Int): SpinningRecipe? {
            val recipes = byButton[buttonId] ?: return null
            return recipes.firstOrNull { inInventory(player, it.materialId) } ?: recipes.first()
        }
    }
}

private class SpinningTask(
    player: Player,
    private val recipe: SpinningRecipe,
    private val wheel: Scenery,
    private var remaining: Int,
) : SkillingTask<Scenery>(
    player,
    wheel,
    strength = QueueStrength.WEAK,
    resetAnimation = true,
    waitForSkillingClock = false,
) {
    private val initialAmount = remaining

    override fun canContinue(): Boolean {
        if (remaining <= 0) return false
        if (!hasRequiredLevel(player, recipe)) return false
        if (inInventory(player, recipe.materialId)) return true
        val name = getItemName(recipe.materialId).lowercase()
        sendMessage(player, if (remaining == initialAmount) "You need $name to make this." else "You have run out of $name.")
        return false
    }

    override fun nextCycleTicks(): Int {
        if (wheel.location.regionId == 10806 && wheel.location.z == 1 &&
            withinDistance(player, Location(2711, 3471, 1))
        ) {
            return when (player.achievementDiaryManager.headband) {
                1 -> 4
                2 -> 2
                else -> 5
            }
        }
        return 5
    }

    override fun process(): Boolean {
        val success = inventoryTransaction(player) {
            removeItem(recipe.materialId)
            addItem(recipe.productId)
        }
        if (!success) return true

        playAudio(player, Sounds.SPINNING_2590)
        animate(player, 894)
        animateScenery(wheel, Animations.SPINNINGWHEEL_466)
        rewardXP(player, Skills.CRAFTING, recipe.experience)
        if (recipe.productId == Items.CROSSBOW_STRING_9438) {
            ArdougneAchievementDiary.makeRuneCrossbowFromScratch(player, recipe.productId, wheel.location, recipe.materialId)
        }
        if (recipe == SpinningRecipe.FLAX && player.viewport.region?.id == 10806 &&
            !hasDiaryTaskComplete(player, DiaryType.SEERS_VILLAGE, 0, 4)
        ) {
            val spun = getAttribute(player, "diary:seers:bowstrings-spun", 0)
            setAttribute(player, "/save:diary:seers:bowstrings-spun", (spun + 1).coerceAtMost(5))
            if (spun >= 4) finishDiaryTask(player, DiaryType.SEERS_VILLAGE, 0, 4)
        }
        remaining--
        return false
    }
}

private fun startSpinning(player: Player, recipe: SpinningRecipe, wheel: Scenery, amount: Int) {
    if (amount <= 0 || !clockReady(player, Clocks.SKILLING)) return
    if (!hasRequiredLevel(player, recipe)) return
    SpinningTask(player, recipe, wheel, amount).start()
}

private fun hasRequiredLevel(player: Player, recipe: SpinningRecipe): Boolean {
    if (getDynLevel(player, Skills.CRAFTING) >= recipe.level) return true
    sendMessage(player, "You need a Crafting level of at least ${recipe.level} to do this.")
    return false
}
