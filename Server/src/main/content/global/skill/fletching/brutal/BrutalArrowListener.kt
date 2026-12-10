package content.global.skill.fletching.brutal

import content.global.skill.fletching.ogre.FLIGHTED_OGRE_ARROW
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

class BrutalArrowListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles attaching nails to arrow shafts to create brutal arrows.
         */

        onUseWith(IntType.ITEM, FLIGHTED_OGRE_ARROW, *NAIL_IDS) {
                player,
                _,
                with ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true

            val brutalArrow = BrutalArrow.product[with.id]
                ?: return@onUseWith true

            val baseId = Items.FLIGHTED_OGRE_ARROW_2865
            val nailId = with.id

            val handler =
                object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(brutalArrow.product)) {

                    fun getMaxAmount() =
                        min(
                            amountInInventory(player, baseId),
                            amountInInventory(player, nailId)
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

                            if (getStatLevel(player, Skills.FLETCHING) < brutalArrow.level) {
                                sendDialogue(player, "You need a Fletching level of ${brutalArrow.level} to do this.")
                                return@queueScript stopExecuting(player)
                            }

                            if (!inInventory(player, Items.HAMMER_2347)) {
                                sendMessage(player, "You need a hammer to attach nails to these arrows.")
                                return@queueScript stopExecuting(player)
                            }

                            val availableBase = amountInInventory(player, baseId)
                            val availableNails = amountInInventory(player, nailId)

                            if (availableBase <= 0) {
                                sendMessage(player, "You have run out of flighted ogre arrows.")
                                return@queueScript stopExecuting(player)
                            }

                            if (availableNails <= 0) {
                                sendMessage(
                                    player,
                                    "You have run out of ${getItemName(nailId).lowercase()}."
                                )
                                return@queueScript stopExecuting(player)
                            }

                            val batchAmount = min(6, min(min(availableBase, availableNails), remaining))

                            if (batchAmount <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!hasSpaceFor(player, Item(brutalArrow.product, batchAmount))) {
                                sendDialogue(player, "You do not have enough inventory space.")
                                return@queueScript stopExecuting(player)
                            }

                            val removedBase = removeItem(player, Item(baseId, batchAmount))
                            val removedNails = removeItem(player, Item(nailId, batchAmount))

                            if (!removedBase || !removedNails) {
                                return@queueScript stopExecuting(player)
                            }

                            addItem(player, brutalArrow.product, batchAmount)
                            rewardXP(player, Skills.FLETCHING, brutalArrow.xp * batchAmount)

                            val message =
                                if (batchAmount == 1) {
                                    "You attach the ${getItemName(nailId).lowercase()} to the flighted ogre arrow."
                                } else {
                                    "You fletch $batchAmount ${getItemName(brutalArrow.product).lowercase()} arrows."
                                }

                            sendMessage(player, message)

                            remaining -= batchAmount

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
