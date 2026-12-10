package content.global.skill.fletching.bolt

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

class BarbedBoltListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles attaching the barb bolt tips with bronze bolts to create barbed bolts.
         */

        onUseWith(IntType.ITEM, Items.BARB_BOLTTIPS_47, Items.BRONZE_BOLTS_877) { player, used, with ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true

            val handler =
                object : SkillDialogueHandler(
                    player,
                    SkillDialogue.MAKE_SET_ONE_OPTION,
                    Item(Items.BARBED_BOLTS_881)
                ) {

                    fun getMaxAmount() =
                        min(
                            amountInInventory(player, used.id),
                            amountInInventory(player, with.id)
                        )

                    override fun create(amount: Int, index: Int) {
                        var remaining = if (amount >= getAll(0)) getMaxAmount() else amount * 10

                        queueScript(player, 0, QueueStrength.WEAK) {
                            if (remaining <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!clockReady(player, Clocks.SKILLING)) {
                                return@queueScript stopExecuting(player)
                            }

                            if (getStatLevel(player, Skills.FLETCHING) < 51) {
                                sendMessage(player, "You need a Fletching level of 51 to do this.")
                                return@queueScript stopExecuting(player)
                            }

                            val tips = amountInInventory(player, used.id)
                            val bolts = amountInInventory(player, with.id)

                            if (tips <= 0) {
                                sendMessage(player, "You have run out of barbed bolt tips.")
                                return@queueScript stopExecuting(player)
                            }

                            if (bolts <= 0) {
                                sendMessage(player, "You have run out of bronze bolts.")
                                return@queueScript stopExecuting(player)
                            }

                            val batch = min(
                                10,
                                min(
                                    min(tips, bolts),
                                    remaining
                                )
                            )

                            if (batch <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!hasSpaceFor(player, Item(Items.BARBED_BOLTS_881, batch))) {
                                sendDialogue(player, "You do not have enough inventory space.")
                                return@queueScript stopExecuting(player)
                            }

                            val removedTips = removeItem(player, Item(used.id, batch))
                            val removedBolts = removeItem(player, Item(with.id, batch))

                            if (!removedTips || !removedBolts) {
                                return@queueScript stopExecuting(player)
                            }

                            addItem(player, Items.BARBED_BOLTS_881, batch)
                            rewardXP(player, Skills.FLETCHING, 9.5 * batch)
                            sendMessage(player, "You attach $batch barbed tips to the bronze bolts.")

                            remaining -= batch

                            return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
                        }
                    }

                    override fun getAll(index: Int) =
                        getMaxAmount() / 10
                }

            val maxAmount = handler.getMaxAmount()

            if (maxAmount < 10) {
                handler.create(1, 0)
            } else {
                handler.open()
            }

            return@onUseWith true
        }
    }
}
