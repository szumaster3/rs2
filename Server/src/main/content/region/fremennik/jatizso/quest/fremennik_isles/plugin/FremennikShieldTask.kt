package content.region.fremennik.jatizso.quest.fremennik_isles.plugin

import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items

class FremennikShieldTask(
    player: Player,
    private var amount: Int
) : SkillingTask<Item>(player, cycleTicks = 3) {

    override fun canStart(): Boolean = amount > 0

    override fun canContinue(): Boolean {
        val hasHammer = inInventory(player, Items.HAMMER_2347)
        val hasNails = inInventory(player, Items.BRONZE_NAILS_4819)
        val hasRope = inInventory(player, Items.ROPE_954)
        val logCount = amountInInventory(player, Items.ARCTIC_PINE_LOGS_10810)

        if (!hasHammer) {
            sendMessage(player, "You need a hammer to force the nails in with.")
            return false
        }
        if (!hasNails) {
            sendMessage(player, "You need bronze nails for this.")
            return false
        }
        if (!hasRope) {
            sendMessage(player, "You will need a rope in order to do this.")
            return false
        }
        if (logCount < 2) {
            sendMessage(player, "You need at least 2 arctic pine logs to do this.")
            return false
        }
        return amount > 0
    }

    override fun playAnimation() {
        animate(player, Animations.HUMAN_WOODCRAFTING_HAMMER_5754)
    }

    override fun process(): Boolean {

        val materials = arrayOf(
            Item(Items.ARCTIC_PINE_LOGS_10810, 2),
            Item(Items.ROPE_954),
            Item(Items.BRONZE_NAILS_4819)
        )
        if (!player.inventory.containsItems(*materials) || !player.inventory.remove(*materials)) {
            sendMessage(player, "You don't have the required items to make this.")
            return true
        }

        rewardXP(player, Skills.CRAFTING, 34.0)
        addItem(player, Items.FREMENNIK_ROUND_SHIELD_10826)
        sendMessage(player, "You make a Fremennik round shield.")

        amount--
        return amount <= 0
    }
}
