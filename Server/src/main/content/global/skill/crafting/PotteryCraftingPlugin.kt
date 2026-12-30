package content.global.skill.crafting

import content.data.Quests
import content.region.misthalin.lumbridge.diary.LumbridgeAchievementDiary
import content.region.misthalin.varrock.diary.VarrockAchievementDiary
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.tools.StringUtils
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds
import java.util.*
import shared.consts.Scenery as SceneryIds

/**
 * Handles shaping soft clay on a potter's wheel and firing pottery in an oven.
 * @author 'Vexia
 */
class PotteryCraftingPlugin : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.SCENERY, Items.SOFT_CLAY_1761, *POTTERY_WHEELS) { player, _, wheel ->
            openPotteryDialogue(player, wheel.asScenery(), PotteryRecipe.unfiredIds, firing = false)
            return@onUseWith true
        }

        onUseWith(IntType.SCENERY, PotteryRecipe.unfiredIds, *POTTERY_OVENS) { player, used, oven ->
            val recipe = PotteryRecipe.byUnfiredId[used.id] ?: return@onUseWith false
            val station = oven.asScenery()
            if (canUseOven(player, station) && recipe.canMake(player, used.id)) {
                openPotteryDialogue(player, station, intArrayOf(used.id), firing = true)
            }
            return@onUseWith true
        }

        on(POTTERY_OVENS, IntType.SCENERY, "fire") { player, node ->
            val oven = node.asScenery()
            if (!canUseOven(player, oven)) return@on true
            val available = PotteryRecipe.unfiredIds.filter { inInventory(player, it) }
            if (available.isEmpty()) {
                sendMessage(player, "You don't have the required item.")
                return@on true
            }
            openPotteryDialogue(player, oven, available.toIntArray(), firing = true)
            return@on true
        }

        on(COOKING_RANGES, IntType.SCENERY, "fire") { player, node ->
            if (inInventory(player, Items.UNCOOKED_STEW_2001, 1)) {
                faceLocation(player, node.location)
                openDialogue(player, 43989, Items.UNCOOKED_STEW_2001, "stew")
            }
            return@on true
        }
    }

    private fun openPotteryDialogue(player: Player, station: Scenery, items: IntArray, firing: Boolean) {
        sendSkillDialogue(player) {
            withItems(*items)
            create { id, amount ->
                if (amount <= 0 || (firing && !canUseOven(player, station))) return@create
                val recipe = PotteryRecipe.byUnfiredId[id] ?: return@create
                val inputId = if (firing) id else Items.SOFT_CLAY_1761
                if (!recipe.canMake(player, inputId)) return@create
                PotteryTask(player, station, recipe, firing, amount).start()
            }
            calculateMaxAmount { id -> amountInInventory(player, if (firing) id else Items.SOFT_CLAY_1761) }
        }
    }

    private fun canUseOven(player: Player, oven: Scenery): Boolean {
        if (oven.id == SceneryIds.POTTERY_OVEN_4308 && !isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
            sendMessage(player, "Only Fremenniks may use this ${oven.name.lowercase(Locale.getDefault())}.")
            return false
        }
        return true
    }
}

private enum class PotteryRecipe(
    val unfiredId: Int,
    val productId: Int,
    val level: Int,
    val shapingXp: Double,
    val firingXp: Double,
) {
    POT(Items.UNFIRED_POT_1787, Items.EMPTY_POT_1931, 1, 6.3, 6.3),
    DISH(Items.UNFIRED_PIE_DISH_1789, Items.PIE_DISH_2313, 7, 15.0, 10.0),
    BOWL(Items.UNFIRED_BOWL_1791, Items.BOWL_1923, 8, 18.0, 15.0),
    PLANT(Items.UNFIRED_PLANT_POT_5352, Items.PLANT_POT_5350, 19, 20.0, 17.5),
    LID(Items.UNFIRED_POT_LID_4438, Items.POT_LID_4440, 25, 20.0, 20.0);

    fun canMake(player: Player, inputId: Int): Boolean {
        if (getStatLevel(player, Skills.CRAFTING) < level) {
            sendMessage(player, "You need a Crafting level of $level to do this.")
            return false
        }
        if (inInventory(player, inputId)) return true
        sendMessage(player, "You don't have the required item.")
        return false
    }

    companion object {
        val byUnfiredId = values().associateBy { it.unfiredId }
        val unfiredIds = byUnfiredId.keys.toIntArray()
    }
}

private class PotteryTask(
    player: Player,
    private val station: Scenery,
    private val recipe: PotteryRecipe,
    private val firing: Boolean,
    private var remaining: Int,
) : SkillingTask<Scenery>(player, station, cycleTicks = 5, strength = QueueStrength.WEAK) {
    private val initialAmount = remaining
    private val inputId = if (firing) recipe.unfiredId else Items.SOFT_CLAY_1761
    private val outputId = if (firing) recipe.productId else recipe.unfiredId
    private val unfiredName = getItemName(recipe.unfiredId)

    override fun canContinue(): Boolean {
        if (inInventory(player, inputId)) return true
        sendMessage(player, if (remaining == initialAmount) "You don't have the required item." else "You have run out of materials.")
        return false
    }

    override fun process(): Boolean {
        val success = inventoryTransaction(player) {
            removeItem(inputId)
            addItem(outputId)
        }
        if (!success) return true

        val name = unfiredName.lowercase(Locale.getDefault())
        if (firing) {
            playAudio(player, Sounds.POTTERY_2588)
            animate(player, Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243)
            rewardXP(player, Skills.CRAFTING, recipe.firingXp)
            sendMessage(player, "You put $name in the oven.")
            sendMessage(player, "You remove ${getItemName(outputId).lowercase(Locale.getDefault())} from the oven.")
        } else {
            animate(player, 883)
            rewardXP(player, Skills.CRAFTING, recipe.shapingXp)
            val article = if (StringUtils.isPlusN(unfiredName)) "an" else "a"
            sendMessage(player, "You make the clay into $article $name.")
        }
        updateDiary()
        return --remaining == 0
    }

    private fun updateDiary() {
        if (recipe == PotteryRecipe.BOWL) {
            if (!firing && station.location.withinDistance(Location(3086, 3410, 0))) {
                setAttribute(player, "/save:diary:varrock:spun-bowl", true)
            }
            if (firing && station.location.withinDistance(Location(3085, 3408, 0)) &&
                getAttribute(player, "diary:varrock:spun-bowl", false)
            ) {
                finishDiaryTask(player, DiaryType.VARROCK, 0, VarrockAchievementDiary.Companion.EasyTasks.BARBARIAN_VILLAGE_SPIN_A_BOWL)
            }
            return
        }

        if (recipe != PotteryRecipe.POT) return
        val house = LumbridgeAchievementDiary.DRAYNOR_POTTERY_HOUSE
        if (!house.insideBorder(station) || !inBorders(player, house)) return
        val task = when (station.id) {
            SceneryIds.POTTERS_WHEEL_2642 -> LumbridgeAchievementDiary.Companion.BeginnerTasks.DRAYNOR_MAKE_A_POT
            SceneryIds.POTTERY_OVEN_11601 -> LumbridgeAchievementDiary.Companion.BeginnerTasks.DRAYNOR_FIRE_A_POT
            else -> return
        }
        finishDiaryTask(player, DiaryType.LUMBRIDGE, 0, task)
    }
}

private val POTTERY_OVENS = intArrayOf(
    SceneryIds.POTTERY_OVEN_2643,
    SceneryIds.POTTERY_OVEN_4308,
    SceneryIds.POTTERY_OVEN_11601,
    SceneryIds.POTTERY_OVEN_34802
)

private val POTTERY_WHEELS = intArrayOf(
    SceneryIds.POTTERS_WHEEL_2642,
    SceneryIds.POTTERS_WHEEL_4310,
    SceneryIds.POTTERS_WHEEL_20375,
    SceneryIds.POTTERS_WHEEL_34801
)

private val COOKING_RANGES = intArrayOf(
    SceneryIds.COOKING_RANGE_114,
    SceneryIds.COOKING_RANGE_2859,
    SceneryIds.COOKING_RANGE_4172,
    SceneryIds.COOKING_RANGE_5275,
    SceneryIds.COOKING_RANGE_8750,
    SceneryIds.COOKING_RANGE_16893,
    SceneryIds.COOKING_RANGE_22154,
    SceneryIds.COOKING_RANGE_34565,
    SceneryIds.COOKING_RANGE_34410,
    SceneryIds.RANGE_2728,
    SceneryIds.RANGE_2729,
    SceneryIds.RANGE_2730,
    SceneryIds.RANGE_2731,
    SceneryIds.RANGE_3039,
    SceneryIds.RANGE_9682,
    SceneryIds.RANGE_12102,
    SceneryIds.RANGE_14919,
    SceneryIds.RANGE_21792,
    SceneryIds.RANGE_22713,
    SceneryIds.RANGE_22714,
    SceneryIds.RANGE_24283,
    SceneryIds.RANGE_24284,
    SceneryIds.RANGE_25730,
    SceneryIds.RANGE_33500,
    SceneryIds.RANGE_34495,
    SceneryIds.RANGE_34546,
    SceneryIds.RANGE_36973,
    SceneryIds.RANGE_37629
)
