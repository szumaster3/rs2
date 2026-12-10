package content.global.skill.fletching.ogre

import content.global.skill.fletching.FEATHER_IDS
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
 * @author 'Vexia (original FlightedOgreArrowCraftScript)
 */
class OgreArrowListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles attaching the ogre arrow shafts and feathers to create flighted ogre arrows.
         */

        onUseWith(IntType.ITEM, OGRE_ARROW_SHAFT, *FEATHER_IDS) { player, used, _ ->

            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true

            val handler =
                object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(FLIGHTED_OGRE_ARROW)) {

                    fun getMaxAmount(): Int {
                        val shafts = amountInInventory(player, used.id)
                        val feathers =
                            FEATHER_IDS.sumOf {
                                amountInInventory(player, it)
                            }

                        return min(shafts, feathers)
                    }

                    override fun create(amount: Int, index: Int) {
                        var remaining = if (amount >= getAll(0)) getMaxAmount() else amount * 4

                        queueScript(player, 0, QueueStrength.WEAK) {
                            if (remaining <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!clockReady(player, Clocks.SKILLING)) {
                                return@queueScript stopExecuting(player)
                            }

                            if (getStatLevel(player, Skills.FLETCHING) < 5) {
                                sendDialogue(player, "You need a Fletching level of 5 to do this.")
                                return@queueScript stopExecuting(player)
                            }

                            val shaftAmount = amountInInventory(player, used.id)
                            val featherAmount =
                                FEATHER_IDS.sumOf {
                                    amountInInventory(player, it)
                                }

                            if (shaftAmount <= 0) {
                                sendMessage(player, "You have run out of ogre arrow shafts.")
                                return@queueScript stopExecuting(player)
                            }

                            if (featherAmount <= 0) {
                                sendMessage(player, "You have run out of feathers.")
                                return@queueScript stopExecuting(player)
                            }

                            val batch = min(4, min(min(shaftAmount, featherAmount), remaining))

                            if (batch <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!hasSpaceFor(player, Item(FLIGHTED_OGRE_ARROW, batch))) {
                                sendDialogue(player, "You do not have enough inventory space.")
                                return@queueScript stopExecuting(player)
                            }

                            val featherId =
                                FEATHER_IDS.firstOrNull {
                                    amountInInventory(player, it) > 0
                                } ?: run {
                                    sendMessage(player, "You have run out of feathers.")
                                    return@queueScript stopExecuting(player)
                                }

                            val actualBatch = min(batch, min(shaftAmount, amountInInventory(player, featherId)))

                            if (actualBatch <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            val removedShafts =
                                removeItem(player, Item(used.id, actualBatch))

                            val removedFeathers =
                                removeItem(player, Item(featherId, actualBatch))

                            if (!removedShafts || !removedFeathers) {
                                return@queueScript stopExecuting(player)
                            }

                            addItem(player, FLIGHTED_OGRE_ARROW, actualBatch)
                            rewardXP(player, Skills.FLETCHING, 5.4 * actualBatch)
                            sendMessage(player, "You attach $actualBatch feathers to the ogre arrow shafts.")

                            remaining -= actualBatch

                            return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
                        }
                    }

                    override fun getAll(index: Int) =
                        getMaxAmount() / 4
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
         * Handles attaching wolfbone arrow tips to flighted ogre arrows to create ogre arrows.
         */

        onUseWith(IntType.ITEM, WOLFBONE_ARROWTIP, FLIGHTED_OGRE_ARROW) { player, used, with ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true

            val handler =
                object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(Items.OGRE_ARROW_2866, 5)) {

                    fun getMaxAmount() =
                        min(
                            amountInInventory(player, used.id),
                            amountInInventory(player, with.id)
                        )

                    override fun create(amount: Int, index: Int) {
                        var remaining = if (amount >= getAll(0)) getMaxAmount() else amount * 6

                        queueScript(player, 0, QueueStrength.WEAK) {
                            if (remaining <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!clockReady(player, Clocks.SKILLING)) {
                                return@queueScript stopExecuting(player)
                            }

                            if (getStatLevel(player, Skills.FLETCHING) < 5) {
                                sendDialogue(player, "You need a Fletching level of 5 to do this.")
                                return@queueScript stopExecuting(player)
                            }

                            val tips = amountInInventory(player, used.id)
                            val arrows = amountInInventory(player, with.id)

                            if (tips <= 0) {
                                sendMessage(player, "You have run out of wolfbone arrow tips.")
                                return@queueScript stopExecuting(player)
                            }

                            if (arrows <= 0) {
                                sendMessage(player, "You have run out of flighted ogre arrows.")
                                return@queueScript stopExecuting(player)
                            }

                            val batch = min(6, min(min(tips, arrows), remaining))

                            if (batch <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!hasSpaceFor(player, Item(OGRE_ARROW, batch))) {
                                sendDialogue(player, "You do not have enough inventory space.")
                                return@queueScript stopExecuting(player)
                            }

                            val removedTips =
                                removeItem(player, Item(used.id, batch))

                            val removedArrows =
                                removeItem(player, Item(with.id, batch))

                            if (!removedTips || !removedArrows) {
                                return@queueScript stopExecuting(player)
                            }

                            addItem(player, OGRE_ARROW, batch)
                            rewardXP(player, Skills.FLETCHING, 6.0 * batch)
                            sendMessage(player, "You make $batch ogre arrows.")

                            remaining -= batch

                            return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
                        }
                    }

                    override fun getAll(index: Int) =
                        getMaxAmount() / 6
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
