package content.global.skill.fletching.bolt

import core.api.*
import core.game.dialogue.SkillDialogueHandler
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items

private const val BATCH_SIZE = 10

class BarbedBoltListener : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.ITEM, Items.BARB_BOLTTIPS_47, Items.BRONZE_BOLTS_877) { player, _, _ ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true

            val handler =
                object : SkillDialogueHandler(player, SkillDialogue.MAKE_SET_ONE_OPTION, Item(Items.BARBED_BOLTS_881)) {
                    override fun create(amount: Int, index: Int) {
                        val bolts = minOf(amount.toLong() * BATCH_SIZE, availablePairs(player).toLong()).toInt()
                        if (bolts > 0) BarbedBoltTask(player, bolts).start()
                    }

                    override fun getAll(index: Int): Int {
                        val pairs = availablePairs(player)
                        return pairs / BATCH_SIZE + if (pairs % BATCH_SIZE == 0) 0 else 1
                    }
                }

            if (availablePairs(player) < BATCH_SIZE) handler.create(1, 0) else handler.open()
            return@onUseWith true
        }
    }
}

private fun availablePairs(player: Player): Int = minOf(
    amountInInventory(player, Items.BARB_BOLTTIPS_47),
    amountInInventory(player, Items.BRONZE_BOLTS_877),
)

private class BarbedBoltTask(player: Player, private var remaining: Int) : SkillingTask<Item>(
    player, cycleTicks = 2, strength = QueueStrength.WEAK, waitForSkillingClock = false,
) {
    private var batch = 0

    override fun canContinue(): Boolean {
        if (getStatLevel(player, Skills.FLETCHING) < 51) {
            sendMessage(player, "You need a Fletching level of 51 to do this.")
            return false
        }
        val tips = amountInInventory(player, Items.BARB_BOLTTIPS_47)
        val bolts = amountInInventory(player, Items.BRONZE_BOLTS_877)
        if (tips <= 0 || bolts <= 0) {
            sendMessage(
                player, if (tips <= 0) "You have run out of barbed bolt tips." else "You have run out of bronze bolts."
            )
            return false
        }
        batch = minOf(BATCH_SIZE, remaining, minOf(tips, bolts))
        if (!hasSpaceFor(player, Item(Items.BARBED_BOLTS_881, batch))) {
            sendDialogue(player, "You do not have enough inventory space.")
            return false
        }
        return true
    }

    override fun process(): Boolean {
        if (!player.inventory.remove(
                Item(Items.BARB_BOLTTIPS_47, batch), Item(Items.BRONZE_BOLTS_877, batch)
            )
        ) return true
        if (!addItem(player, Items.BARBED_BOLTS_881, batch)) return true
        rewardXP(player, Skills.FLETCHING, 9.5 * batch)
        sendMessage(player, "You attach $batch barbed tips to the bronze bolts.")
        remaining -= batch
        return remaining == 0
    }
}
