package content.global.skill.fletching.bolt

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
import kotlin.math.min
import shared.consts.*

/**
 * @author ceik (original BoltCraftScript)
 */
class BoltListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles attaching feathers to bolts to create bolts.
         */

        onUseWith(IntType.ITEM, FEATHER_IDS, *UNF_BOLTS) { player, used, with ->

            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            val bolt =
                Bolt.product[used.id]
                    ?: Bolt.product[with.id]
                    ?: return@onUseWith true

            val featherId =
                if (used.id in FEATHER_IDS) {
                    used.id
                } else {
                    with.id
                }

            val handler =
                object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(bolt.boltId)) {
                    fun getMaxAmount(): Int {
                        return min(
                            amountInInventory(player, bolt.unfinished),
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

                            if (bolt.unfinished == Items.UNFINISHED_BROAD_BOLTS_13279 && !getInstance(player).flags.isBroadsUnlocked()) {
                                sendDialogue(player, "You need to unlock the ability to create broad bolts.")
                                return@queueScript stopExecuting(player)
                            }

                            if (getStatLevel(player, Skills.FLETCHING) < bolt.level) {
                                sendDialogue(player, "You need a Fletching level of ${bolt.level} or above to do that.")
                                return@queueScript stopExecuting(player)
                            }

                            if (!inInventory(player, bolt.unfinished, 1)) {
                                sendMessage(player, "You have run out of bolts.")
                                return@queueScript stopExecuting(player)
                            }

                            if (getFeatherAmount(player) <= 0) {
                                sendMessage(player, "You have run out of feathers.")
                                return@queueScript stopExecuting(player)
                            }

                            if (!hasSpaceFor(player, Item(bolt.boltId))) {
                                sendDialogue(player, "You do not have enough inventory space.")
                                return@queueScript stopExecuting(player)
                            }

                            val baseAmount =
                                amountInInventory(player, bolt.unfinished)

                            val featherAmount =
                                getFeatherAmount(player)

                            val batchAmount =
                                min(10, min(baseAmount, featherAmount))

                            val realBatch =
                                min(batchAmount, remaining)

                            if (realBatch <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!removeItem(player, Item(bolt.unfinished, realBatch))) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!removeFeathers(player, featherId, realBatch)) {
                                return@queueScript stopExecuting(player)
                            }

                            addItem(player, bolt.boltId, realBatch)
                            rewardXP(player, Skills.FLETCHING, bolt.xp * realBatch)

                            sendMessage(
                                player,
                                if (realBatch == 1) {
                                    "You attach a feather to the bolt."
                                } else {
                                    "You attach feathers to $realBatch bolts."
                                }
                            )

                            remaining -= realBatch

                            return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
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
