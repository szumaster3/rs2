package content.global.skill.fletching.kebbit

import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import shared.consts.Animations

class KebbitBoltTask(player: Player, private val kebbit: KebbitBolt, private var remaining: Int) : SkillingTask<Item>(
    player, cycleTicks = 2, strength = QueueStrength.WEAK, waitForSkillingClock = false,
) {
    override fun canContinue(): Boolean {
        if (getStatLevel(player, Skills.FLETCHING) < kebbit.level) {
            sendDialogue(player, "You need a Fletching level of ${kebbit.level} to do this.")
            return false
        }
        if (!inInventory(player, kebbit.base)) {
            sendMessage(player, "You do not have enough materials to make kebbit bolts.")
            return false
        }
        if (!hasSpaceFor(player, Item(kebbit.product, 6))) {
            sendDialogue(player, "You do not have enough inventory space.")
            return false
        }
        return true
    }

    override fun playAnimation() {
        player.animate(Animation(Animations.HUMAN_OGRE_FLETCHING_4433))
    }

    override fun process(): Boolean {
        if (!removeItem(player, Item(kebbit.base))) return true
        if (!addItem(player, kebbit.product, 6)) return true
        rewardXP(player, Skills.FLETCHING, kebbit.xp)
        sendMessage(player, "You fletch the spike into 6 ${getItemName(kebbit.product).lowercase()}.")
        remaining--
        return remaining == 0
    }
}