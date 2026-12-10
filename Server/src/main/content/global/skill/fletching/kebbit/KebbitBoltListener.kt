package content.global.skill.fletching.kebbit

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import shared.consts.*

class KebbitBoltListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles attaching kebbit spikes to create kebbit bolts.
         */

        onUseWith(IntType.ITEM, Items.CHISEL_1755, *KEBBIT_SPIKE_IDS) { player, _, base ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true

            val kebbit = KebbitBolt.forId(base.asItem())
                ?: return@onUseWith true

            sendSkillDialogue(player) {
                withItems(kebbit.product)

                create { _, amount ->
                    var remaining = amount

                    queueScript(player, 0, QueueStrength.WEAK) {
                        if (remaining <= 0) {
                            return@queueScript stopExecuting(player)
                        }

                        if (!clockReady(player, Clocks.SKILLING)) {
                            return@queueScript stopExecuting(player)
                        }

                        if (getStatLevel(player, Skills.FLETCHING) < kebbit.level) {
                            sendDialogue(player, "You need a Fletching level of ${kebbit.level} to do this.")
                            return@queueScript stopExecuting(player)
                        }

                        if (amountInInventory(player, kebbit.base) <= 0) {
                            sendMessage(player, "You do not have enough materials to make kebbit bolts.")
                            return@queueScript stopExecuting(player)
                        }

                        if (!hasSpaceFor(player, Item(kebbit.product, 6))) {
                            sendDialogue(player, "You do not have enough inventory space.")
                            return@queueScript stopExecuting(player)
                        }

                        val batch = 1

                        player.animate(Animation(Animations.HUMAN_OGRE_FLETCHING_4433))

                        if (!removeItem(player, Item(kebbit.base, batch))) {
                            return@queueScript stopExecuting(player)
                        }

                        addItem(player, kebbit.product, 6)
                        rewardXP(player, Skills.FLETCHING, kebbit.xp)

                        sendMessage(
                            player,
                            "You fletch the spike into 6 ${getItemName(kebbit.product).lowercase()}."
                        )

                        remaining--

                        return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
                    }
                }

                calculateMaxAmount {
                    amountInInventory(player, kebbit.base)
                }
            }

            return@onUseWith true
        }
    }
}
