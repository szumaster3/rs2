package content.global.skill.fletching.kebbit

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Items

class KebbitBoltListener : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.ITEM, Items.CHISEL_1755, *KEBBIT_SPIKE_IDS) { player, _, base ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
            val kebbit = KebbitBolt.forId(base.asItem()) ?: return@onUseWith true

            sendSkillDialogue(player) {
                withItems(kebbit.product)
                create { _, amount ->
                    if (amount > 0) KebbitBoltTask(player, kebbit, amount).start()
                }
                calculateMaxAmount { amountInInventory(player, kebbit.base) }
            }
            return@onUseWith true
        }
    }
}