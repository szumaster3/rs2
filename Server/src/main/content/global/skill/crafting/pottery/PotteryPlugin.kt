package content.global.skill.crafting.pottery

import content.data.Quests
import content.region.misthalin.lumbridge.diary.LumbridgeAchievementDiary
import content.region.misthalin.varrock.diary.VarrockAchievementDiary
import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.tools.StringUtils
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Sounds
import java.util.*

/**
 * @author 'Vexia
 * @author 'Vexia (original PotteryPlugin.FireOvenPlugin)
 * @author 'Vexia (original PotteryPlugin.FireUseHandler)
 * @author 'Vexia (original FirePotteryPulse)
 * @author 'Vexia (original PotteryPulse)
 */
class PotteryPlugin : InteractionListener {

    private val wheelItems by lazy { Pottery.values().map { it.unfinished }.toTypedArray() }

    override fun defineListeners() {

        /*
         * Handles use soft clay on pottery wheels.
         */

        onUseWith(IntType.SCENERY, Items.SOFT_CLAY_1761, *POTTERY_WHEELS) { player, _, wheel ->
            handlePotteryWheel(player, wheel)
            return@onUseWith true
        }

        /*
         * Handles unfired pottery in oven.
         */

        onUseWith(IntType.SCENERY, UNFIRED_POTTERY_ITEM_IDS, *POTTERY_OVENS) { player, used, oven ->
            val pottery = Pottery.forId(used.id)
                ?: return@onUseWith false

            firePottery(player, pottery, oven)
            return@onUseWith true
        }

        /*
         * Handles use of oven.
         */

        on(POTTERY_OVENS, IntType.SCENERY, "fire") { player, node ->
            handleOvenInteraction(player, node.asScenery())
            return@on true
        }

        /*
         * Handles cooking range interaction.
         */

        on(RANGE, IntType.SCENERY, "fire") { player, node ->
            if (inInventory(player, Items.UNCOOKED_STEW_2001, 1)) {
                faceLocation(player, node.location)
                openDialogue(player, 43989, Items.UNCOOKED_STEW_2001, "stew")
            }
            return@on true
        }
    }

    private fun handlePotteryWheel(player: Player, wheel: Node) {
        sendSkillDialogue(player) {
            withItems(*wheelItems)

            create { itemId, amount ->
                val pottery = Pottery.forId(itemId)
                    ?: return@create

                if (!checkRequirements(player, pottery.level, Items.SOFT_CLAY_1761)) {
                    return@create
                }

                process(
                    player = player,
                    amount = amount,
                    inputId = Items.SOFT_CLAY_1761,
                    output = pottery.unfinished.id,
                    exp = pottery.exp,
                    animation = 883
                ) {
                    handleDiaryWheel(player, pottery, wheel)

                    val article =
                        if (StringUtils.isPlusN(pottery.unfinished.name)) "an" else "a"

                    sendMessage(
                        player,
                        "You make the clay into $article ${pottery.unfinished.name.lowercase(Locale.getDefault())}."
                    )
                }
            }

            calculateMaxAmount {
                amountInInventory(player, Items.SOFT_CLAY_1761)
            }
        }
    }

    private fun canUseOven(player: Player, oven: Node): Boolean {
        if (oven.id == Scenery.POTTERY_OVEN_4308 && !isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
            sendMessage(player, "Only Fremenniks may use this ${oven.name.lowercase(Locale.getDefault())}.")
            return false
        }
        return true
    }

    private fun firePottery(player: Player, pottery: Pottery, oven: Node): Boolean {
        if (!canUseOven(player, oven) || !checkRequirements(player, pottery.level, pottery.unfinished.id)) {
            return false
        }

        openFiringDialogue(player, oven, arrayOf(pottery.unfinished))
        return true
    }

    private fun handleOvenInteraction(player: Player, node: Node) {
        if (!canUseOven(player, node)) return

        val items = wheelItems.filter { inInventory(player, it.id) }.toTypedArray()
        if (items.isEmpty()) {
            sendMessage(player, "You don't have the required item.")
            return
        }

        openFiringDialogue(player, node, items)
    }

    private fun openFiringDialogue(player: Player, oven: Node, items: Array<Item>) {
        sendSkillDialogue(player) {
            withItems(*items)

            create { itemId, amount ->
                val pottery = Pottery.forId(itemId) ?: return@create
                if (!canUseOven(player, oven) || !checkRequirements(player, pottery.level, pottery.unfinished.id)) {
                    return@create
                }

                process(
                    player = player,
                    amount = amount,
                    inputId = pottery.unfinished.id,
                    output = pottery.product.id,
                    exp = pottery.fireExp,
                    animation = Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243,
                    audio = Sounds.POTTERY_2588
                ) {
                    sendMessage(player, "You put ${pottery.unfinished.name.lowercase(Locale.getDefault())} in the oven.")
                    sendMessage(player, "You remove ${pottery.product.name.lowercase(Locale.getDefault())} from the oven.")
                    handleDiaryOven(player, pottery, oven)
                }
            }

            calculateMaxAmount { itemId ->
                amountInInventory(player, itemId)
            }
        }
    }

    private fun checkRequirements(
        player: Player,
        level: Int,
        itemId: Int
    ): Boolean {
        if (getStatLevel(player, Skills.CRAFTING) < level) {
            sendMessage(player, "You need a Crafting level of $level to do this.")
            return false
        }

        if (!inInventory(player, itemId)) {
            sendMessage(player, "You don't have the required item.")
            return false
        }

        return true
    }

    private fun process(
        player: Player,
        amount: Int,
        inputId: Int,
        output: Int,
        exp: Double,
        animation: Int,
        audio: Int? = null,
        diaryAction: (() -> Unit)? = null
    ) {
        var remaining = amount

        queueScript(player, 0, QueueStrength.WEAK) {

            if (remaining <= 0) {
                return@queueScript stopExecuting(player)
            }

            if (!clockReady(player, Clocks.SKILLING)) {
                return@queueScript delayScript(player, 1)
            }

            if (!inInventory(player, inputId)) {
                sendMessage(player, "You have run out of materials.")
                return@queueScript stopExecuting(player)
            }

            audio?.let { playAudio(player, it) }
            animate(player, animation)

            if (!removeItem(player, inputId)) {
                return@queueScript stopExecuting(player)
            }

            addItemOrDrop(player, output)
            rewardXP(player, Skills.CRAFTING, exp)
            diaryAction?.invoke()

            remaining--

            return@queueScript delayClock(player, Clocks.SKILLING, 5, true)
        }
    }

    private fun handleDiaryWheel(
        player: Player,
        pottery: Pottery,
        wheel: Node
    ) {
        when (pottery) {
            Pottery.BOWL ->
                if (wheel.location.withinDistance(Location(3086, 3410, 0))) {
                    setAttribute(player, "/save:diary:varrock:spun-bowl", true)
                }

            Pottery.POT ->
                if (wheel.id == Scenery.POTTERS_WHEEL_2642 && LumbridgeAchievementDiary.DRAYNOR_POTTERY_HOUSE.insideBorder(wheel) && inBorders(player, LumbridgeAchievementDiary.DRAYNOR_POTTERY_HOUSE)) {
                    finishDiaryTask(
                        player,
                        DiaryType.LUMBRIDGE,
                        0,
                        LumbridgeAchievementDiary.Companion.BeginnerTasks.DRAYNOR_MAKE_A_POT
                    )
                }

            else -> {}
        }
    }

    private fun handleDiaryOven(
        player: Player,
        pottery: Pottery,
        oven: Node
    ) {
        when (pottery) {
            Pottery.BOWL ->
                if (
                    oven.location.withinDistance(Location(3085, 3408, 0)) &&
                    getAttribute(player, "diary:varrock:spun-bowl", false)
                ) {
                    finishDiaryTask(
                        player,
                        DiaryType.VARROCK,
                        0,
                        VarrockAchievementDiary.Companion.EasyTasks.BARBARIAN_VILLAGE_SPIN_A_BOWL
                    )

                }

            Pottery.POT ->
                if (oven.id == Scenery.POTTERY_OVEN_11601 && LumbridgeAchievementDiary.DRAYNOR_POTTERY_HOUSE.insideBorder(oven) && inBorders(player, LumbridgeAchievementDiary.DRAYNOR_POTTERY_HOUSE)) {
                    finishDiaryTask(
                        player,
                        DiaryType.LUMBRIDGE,
                        0,
                        LumbridgeAchievementDiary.Companion.BeginnerTasks.DRAYNOR_FIRE_A_POT
                    )
                }

            else -> {}
        }
    }
}
