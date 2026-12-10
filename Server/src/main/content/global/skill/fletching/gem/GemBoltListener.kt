package content.global.skill.fletching.gem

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
 * @author Ceikry (original AttachGemTipToBoltScript)
 * @author Ceikry (original CutGemsIntoBoltTipsScript)
 */
class GemBoltListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles chiseling gems into bolt tips.
         */

        onUseWith(IntType.ITEM, Items.CHISEL_1755, *BOLT_GEM_IDS) { player, _, with ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
            val gem = GemBolt.gemToBolt[with.id] ?: return@onUseWith true

            sendSkillDialogue(player) {
                amountTitle = "How many gems would you like to cut into bolt tips?"
                withItems(gem.tip)

                create { _, amount ->
                    if (amount <= 0) return@create

                    var remaining = amount
                    queueScript(player, 0, QueueStrength.WEAK) {
                        val currentAmount = amountInInventory(player, gem.gem)
                        if (remaining <= 0 || currentAmount <= 0) return@queueScript stopExecuting(player)

                        if (getStatLevel(player, Skills.FLETCHING) < gem.level) {
                            sendDialogue(player, "You need a Fletching level of ${gem.level} or above to do that.")
                            return@queueScript stopExecuting(player)
                        }

                        playAudio(player, Sounds.CHISEL_2586)
                        animate(player, gem.animation)

                        val rewardAmount = when (gem.gem) {
                            Items.OYSTER_PEARLS_413, Items.ONYX_6573 -> 24
                            Items.OYSTER_PEARL_411 -> 6
                            else -> 12
                        }

                        if (removeItem(player, gem.gem)) {
                            addItem(player, gem.tip, rewardAmount)
                            rewardXP(player, Skills.FLETCHING, gem.xp)
                            sendMessage(player, "You use your chisel to fetch small bolt tips.")
                            remaining--
                        }

                        return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
                    }
                }

                calculateMaxAmount {
                    amountInInventory(player, with.id)
                }
            }

            return@onUseWith true
        }

        /*
         * Handles attaching gem bolt tips to bolt bases to create gem-tipped bolts.
         */

        onUseWith(IntType.ITEM, GEM_BOLT_IDS, *GEM_BOLT_TIPS_IDS) { player, used, with ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
            val bolt = GemBolt.forId(with.id) ?: return@onUseWith true

            if (used.id != bolt.base || with.id != bolt.tip) {
                return@onUseWith false
            }

            val handler =
                object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(bolt.boltTipId)) {

                    fun getMaxAmount(): Int {
                        return min(
                            amountInInventory(player, bolt.base),
                            amountInInventory(player, bolt.tip)
                        )
                    }

                    override fun create(amount: Int, index: Int) {
                        var remaining = if (amount >= getAll(0)) getMaxAmount() else amount * 10

                        queueScript(player, 0, QueueStrength.WEAK) {
                            if (remaining <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!clockReady(player, Clocks.SKILLING)) {
                                return@queueScript stopExecuting(player)
                            }

                            if (getStatLevel(player, Skills.FLETCHING) < bolt.level) {
                                sendDialogue(player, "You need a Fletching level of ${bolt.level} or above to do that.")
                                return@queueScript stopExecuting(player)
                            }

                            val available = getMaxAmount()

                            if (available <= 0) {
                                sendMessage(player, "You have run out of materials.")
                                return@queueScript stopExecuting(player)
                            }

                            if (!hasSpaceFor(player, Item(bolt.boltTipId))) {
                                sendDialogue(player, "You do not have enough inventory space.")
                                return@queueScript stopExecuting(player)
                            }

                            val batch = min(10, min(available, remaining))

                            if (batch <= 0) {
                                return@queueScript stopExecuting(player)
                            }


                            val removedBase = removeItem(player, Item(bolt.base, batch))

                            val removedTip = removeItem(player, Item(bolt.tip, batch))

                            if (!removedBase || !removedTip) {
                                return@queueScript stopExecuting(player)
                            }

                            addItem(player, bolt.boltTipId, batch)
                            rewardXP(player, Skills.FLETCHING, bolt.xp * batch)

                            sendMessage(
                                player,
                                if (batch == 1) {
                                    "You attach the tip to the bolt."
                                } else {
                                    "You fletch $batch bolts."
                                }
                            )

                            remaining -= batch

                            if(amountInInventory(player, bolt.base) <= 0 ||
                                amountInInventory(player, bolt.tip) <= 0){
                                return@queueScript stopExecuting(player)
                            }
                            return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
                        }
                    }

                    override fun getAll(index: Int): Int {
                        return getMaxAmount() / 10
                    }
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
