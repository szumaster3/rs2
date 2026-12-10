package content.global.skill.fletching.dart

import content.data.Quests
import content.global.skill.fletching.FEATHER_IDS
import content.global.skill.fletching.getFeatherAmount
import content.global.skill.fletching.getFeatherPriorityOrder
import core.api.*
import core.game.dialogue.SkillDialogueHandler
import core.game.dialogue.SkillDialogueHandler.SkillDialogue
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import kotlin.math.min
import shared.consts.*

/**
 * @author ceikry (original DartCraftScript)
 */
class DartListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles attaching feathers to darts to create darts.
         */

        onUseWith(IntType.ITEM, FEATHER_IDS, *UNF_DARTS) { player, used, with ->

            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            val dart =
                Dart.product[used.id]
                    ?: Dart.product[with.id]
                    ?: return@onUseWith true

            val handler =
                object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(dart.dartId)) {

                    fun getMaxAmount(): Int {
                        return min(
                            amountInInventory(player, dart.dartTipId),
                            getFeatherAmount(player)
                        )
                    }

                    override fun create(amount: Int, index: Int) {
                        if (amount <= 0) return
                        var remaining = if (amount >= getAll(0)) getMaxAmount() else amount * 10
                        queueScript(player, 0, QueueStrength.WEAK) {

                            if (remaining <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (getStatLevel(player, Skills.FLETCHING) < dart.level) {
                                sendDialogue(player, "You need a Fletching level of ${dart.level} to do this.")
                                return@queueScript stopExecuting(player)
                            }

                            if (!isQuestComplete(player, Quests.THE_TOURIST_TRAP.questName)) {
                                sendDialogue(player, "You need to have completed Tourist Trap to fletch darts.")
                                return@queueScript stopExecuting(player)
                            }

                            if (!inInventory(player, dart.dartTipId, 1)) {
                                sendMessage(player, "You have run out of dart tips.")
                                return@queueScript stopExecuting(player)
                            }

                            if (getFeatherAmount(player) <= 0) {
                                sendMessage(player, "You have run out of feathers.")
                                return@queueScript stopExecuting(player)
                            }

                            val unfinishedAmount =
                                amountInInventory(player, dart.dartTipId)

                            val featherAmount =
                                getFeatherAmount(player)

                            val batch =
                                min(10, min(unfinishedAmount, featherAmount))

                            val realBatch =
                                min(batch, remaining)

                            if (realBatch <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!removeItem(player, Item(dart.dartTipId, realBatch))) {
                                return@queueScript stopExecuting(player)
                            }

                            var toRemove = realBatch

                            for (id in getFeatherPriorityOrder()) {
                                if (toRemove <= 0) break

                                val have =
                                    amountInInventory(player, id)

                                if (have > 0) {
                                    val removeCount = min(have, toRemove)
                                    if (!removeItem(player, Item(id, removeCount))) {
                                        return@queueScript stopExecuting(player)
                                    }

                                    toRemove -= removeCount
                                }
                            }

                            if (toRemove > 0) {
                                return@queueScript stopExecuting(player)
                            }

                            addItem(player, dart.dartId, realBatch)
                            rewardXP(player, Skills.FLETCHING, dart.xp * realBatch)

                            remaining -= realBatch

                            return@queueScript delayClock(player, Clocks.SKILLING, 1, true)
                        }
                    }

                    override fun getAll(index: Int): Int {
                        return getMaxAmount() / 10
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
    }
}
