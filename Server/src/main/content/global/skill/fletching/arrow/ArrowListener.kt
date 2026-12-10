package content.global.skill.fletching.arrow

import content.global.skill.fletching.FEATHER_IDS
import content.global.skill.fletching.getFeatherAmount
import content.global.skill.fletching.removeFeathers
import content.global.skill.slayer.SlayerManager.Companion.getInstance
import core.api.*
import core.game.dialogue.SkillDialogueHandler
import core.game.dialogue.SkillDialogueHandler.SkillDialogue
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.RandomFunction
import kotlin.math.min
import shared.consts.*

/**
 * @author 'Vexia (original HeadlessArrowCraftScript)
 * @author 'Vexia (original TippedArrowCraftScript)
 */
class ArrowListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles attaching arrowheads to headless arrows to create arrows.
         */

        onUseWith(IntType.ITEM, ARROW_SHAFT, *FEATHER_IDS) { player, used, with ->
            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            val handler =
                object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(HEADLESS_ARROW)) {

                    override fun create(amount: Int, index: Int) {

                        if (amount <= 0) return

                        var remaining = if (amount >= getAll(0)) getMaxAmount() else amount * 15

                        queueScript(player, 0, QueueStrength.WEAK) {
                            if (remaining <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!inInventory(player, used.id, 1)) {
                                sendMessage(player, "You don't have any arrow shafts.")
                                return@queueScript stopExecuting(player)
                            }

                            if (getFeatherAmount(player) <= 0) {
                                sendMessage(player, "You don't have any feathers.")
                                return@queueScript stopExecuting(player)
                            }

                            val shaftAmount =
                                amountInInventory(player, used.id)

                            val featherAmount =
                                getFeatherAmount(player)

                            val batch =
                                min(15, min(shaftAmount, featherAmount))

                            val realBatch =
                                min(batch, remaining)

                            if (realBatch <= 0) {
                                return@queueScript stopExecuting(player)
                            }
                            if (!removeItem(player, Item(used.id, realBatch))) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!removeFeathers(player, with.id, realBatch)) {
                                return@queueScript stopExecuting(player)
                            }

                            addItem(player, HEADLESS_ARROW, realBatch)
                            rewardXP(player, Skills.FLETCHING, realBatch.toDouble())

                            val message =
                                if (realBatch == 1) {
                                    "You attach a feather to a shaft."
                                } else {
                                    "You attach feathers to $realBatch arrow shafts."
                                }

                            sendMessage(player, message)
                            remaining -= realBatch

                            return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
                        }
                    }

                    fun getMaxAmount(): Int {
                        return min(
                            amountInInventory(player, used.id),
                            getFeatherAmount(player)
                        )
                    }

                    override fun getAll(index: Int): Int {
                        return getMaxAmount() / 15
                    }
                }

            val maxAmount = handler.getAll(0)

            if (maxAmount < 1) {
                handler.create(1, 0)
            } else {
                handler.open()
            }

            return@onUseWith true
        }

        /*
         * Handles attaching arrowheads to headless arrows to create arrows.
         */

        onUseWith(IntType.ITEM, HEADLESS_ARROW, *UNF_ARROW_IDS) { player, _, with ->
            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            val arrow =
                ArrowHead.getByUnfinishedId(with.id)
                    ?: return@onUseWith true

            val handler =
                object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(arrow.arrowId)) {

                    fun getMaxAmount(): Int {
                        return min(
                            amountInInventory(player, HEADLESS_ARROW),
                            amountInInventory(player, arrow.arrowTipsId)
                        )
                    }

                    override fun create(amount: Int, index: Int) {
                        if (amount <= 0) return
                        var remaining = if (amount >= getAll(0)) getMaxAmount() else amount * 15

                        queueScript(player, 0, QueueStrength.WEAK) {
                            if (remaining <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (arrow.arrowId == Items.BROAD_ARROW_4160 && !getInstance(player).flags.isBroadsUnlocked()) {
                                sendDialogue(player, "You need to unlock the ability to create broad arrows.")
                                return@queueScript stopExecuting(player)
                            }

                            if (getStatLevel(player, Skills.FLETCHING) < arrow.level) {
                                sendDialogue(player, "You need a Fletching level of ${arrow.level} or above to do that.")
                                return@queueScript stopExecuting(player)
                            }

                            if (!inInventory(player, HEADLESS_ARROW, 1)) {
                                sendMessage(player, "You have run out of headless arrows.")
                                return@queueScript stopExecuting(player)
                            }

                            if (!inInventory(player, arrow.arrowTipsId, 1)) {
                                sendMessage(player, "You have run out of arrowheads.")
                                return@queueScript stopExecuting(player)
                            }

                            val realBatch = min(15, min(getMaxAmount(), remaining))

                            if (realBatch <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!removeItem(player, Item(HEADLESS_ARROW, realBatch))) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!removeItem(player, Item(arrow.arrowTipsId, realBatch))) {
                                addItem(player, HEADLESS_ARROW, realBatch)
                                return@queueScript stopExecuting(player)
                            }

                            val bonus = if (player.achievementDiaryManager.headband == 2) {
                                (0 until realBatch).count { RandomFunction.random(10) == 0 }
                            } else 0
                            addItemOrDrop(player, arrow.arrowId, realBatch + bonus)
                            rewardXP(player, Skills.FLETCHING, arrow.xp * realBatch)

                            sendMessage(
                                player,
                                if (realBatch == 1) {
                                    "You attach an arrow head to a headless arrow."
                                } else {
                                    "You attach arrow heads to $realBatch headless arrows."
                                }
                            )

                            remaining -= realBatch

                            return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
                        }
                    }

                    override fun getAll(index: Int): Int {
                        return getMaxAmount() / 15
                    }
                }

            if (handler.getMaxAmount() < 1) {
                return@onUseWith true
            }

            if (handler.getAll(0) < 1) {
                handler.create(1, 0)
            } else {
                handler.open()
            }

            return@onUseWith true
        }
    }
}
