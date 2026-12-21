package content.global.skill.crafting.spinning

import content.region.kandarin.west_ardougne.diary.ArdougneAchievementDiary
import core.api.*
import core.game.interaction.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import shared.consts.Components
import shared.consts.Items
import shared.consts.Sounds

/**
 * @author 'Vexia (original SpinningPulse)
 */
class SpinningPlugin : InteractionListener, InterfaceListener {

    override fun defineListeners() {

        /*
         * Handles interaction with spinning wheel.
         */

        on(SPINNING_WHEEL, IntType.SCENERY, "spin") { player, obj ->
            setAttribute(player, "current_spinning_wheel", obj)
            openInterface(player, Components.CRAFTING_SPINNING_459)
            return@on true
        }

        /*
         * Handles creating golden wool.
         */

        onUseWith(IntType.SCENERY, Items.GOLDEN_FLEECE_3693, *SPINNING_WHEEL) { player, _, with ->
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
            val spin = Spinning.forId(buttonID) ?: return@onNative false

            if (!inInventory(player, spin.need, 1)) {
                sendMessage(player, "You need ${getItemName(spin.need).lowercase()} to make this.")
                return@onNative true
            }

            val wheel = getAttribute(player, "current_spinning_wheel", Scenery(0, Location(0, 0, 0)))

            val amount = when (operation) {
                InterfaceOperation.OP2 -> 5
                InterfaceOperation.OP3 -> amountInInventory(player, spin.need)
                InterfaceOperation.OP4 -> {
                    sendInputDialogue(player, true, "Enter the amount:") { value ->
                        val valueAmount =
                            if (value is String) {
                                value.toIntOrNull() ?: return@sendInputDialogue
                            } else {
                                value as Int
                            }

                        if (valueAmount <= 0) {
                            return@sendInputDialogue
                        }

                        closeInterface(player)
                        handleSpinning(player, spin, wheel, valueAmount)
                    }

                    return@onNative true
                }

                else -> 1
            }

            closeInterface(player)
            handleSpinning(player, spin, wheel, amount)
            return@onNative true
        }
    }

    fun handleSpinning(player: Player, spin: Spinning, wheel: Scenery, amount: Int) {
        if (amount <= 0) return
        if (!clockReady(player, Clocks.SKILLING)) return

        var remaining = amount

        queueScript(player, 0, QueueStrength.WEAK) {
            if (remaining <= 0 || !clockReady(player, Clocks.SKILLING)) {
                resetAnimator(player)
                return@queueScript stopExecuting(player)
            }

            if (!inInventory(player, spin.need, 1)) {
                sendMessage(player, "You have run out of ${getItemName(spin.need).lowercase()}.")
                resetAnimator(player)
                return@queueScript stopExecuting(player)
            }

            var delay = 5

            if (wheel.location.regionId == 10806 && wheel.location.z == 1 &&
                withinDistance(player, Location(2711, 3471, 1))) {
                delay = when (player.achievementDiaryManager.headband) {
                    1 -> 4
                    2 -> 2
                    else -> 5
                }
            }

            if (!removeItem(player, Item(spin.need, 1))) {
                animate(player, -1)
                return@queueScript stopExecuting(player)
            }

            playAudio(player, Sounds.SPINNING_2590)
            animate(player, 894)
            animateScenery(wheel, 466)

            val produced = addItem(player, spin.product, 1)
            if (produced && spin.product == Items.CROSSBOW_STRING_9438) {
                ArdougneAchievementDiary.makeRuneCrossbowFromScratch(player, spin.product, wheel.location, spin.need)
            }
            rewardXP(player, Skills.CRAFTING, spin.exp)
            remaining--

            /*
             * Seers' Village diary.
             */
            val spun = getAttribute(player, "diary:seers:bowstrings-spun", 0)
            if (spin.product == Items.BOW_STRING_1777 && player.viewport.region?.id == 10806 && !hasDiaryTaskComplete(player, DiaryType.SEERS_VILLAGE, 0, 4)) {
                if (spun >= 4) {
                    setAttribute(player, "/save:diary:seers:bowstrings-spun", 5)
                    finishDiaryTask(player, DiaryType.SEERS_VILLAGE, 0, 4)
                } else {
                    setAttribute(player, "/save:diary:seers:bowstrings-spun", spun + 1)
                }
            }

            return@queueScript delayClock(player, Clocks.SKILLING, delay, true)
        }
    }
}