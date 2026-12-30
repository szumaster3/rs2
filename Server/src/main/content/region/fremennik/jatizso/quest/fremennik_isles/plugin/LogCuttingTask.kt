package content.region.fremennik.jatizso.quest.fremennik_isles.plugin

import content.data.skill.SkillingTool
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items

class LogCuttingTask(
    player: Player,
    private var amount: Int
) : SkillingTask<Item>(player, cycleTicks = 5) {

    private val log = Items.ARCTIC_PINE_LOGS_10810

    override fun canStart(): Boolean {
        if (amount > 0) return true
        sendMessage(player, "You have run out of Arctic pine logs.")
        return false
    }

    override fun canContinue(): Boolean {
        return amount > 0 && inInventory(player, log)
    }

    override fun playAnimation() {
        val animation = when (SkillingTool.getAxe(player)) {
            SkillingTool.RUNE_AXE -> Animations.WC_UPDATE09_PLAYER_SPLITTING_LOGS_RUNE_AXE_12340
            SkillingTool.ADAMANT_AXE -> Animations.WC_UPDATE09_PLAYER_SPLITTING_LOGS_ADAMANT_AXE_12341
            SkillingTool.MITHRIL_AXE -> Animations.WC_UPDATE09_PLAYER_SPLITTING_LOGS_MITHRIL_AXE_12342
            SkillingTool.STEEL_AXE -> Animations.WC_UPDATE09_PLAYER_SPLITTING_LOGS_STEEL_AXE_12343
            SkillingTool.IRON_AXE -> Animations.WC_UPDATE09_PLAYER_SPLITTING_LOGS_IRON_AXE_12344
            SkillingTool.BRONZE_AXE -> Animations.WC_UPDATE09_PLAYER_SPLITTING_LOGS_BRONZE_AXE_12345
            SkillingTool.DRAGON_AXE -> Animations.WC_UPDATE09_PLAYER_SPLITTING_LOGS_DRAGON_AXE_12346
            SkillingTool.INFERNO_ADZE -> Animations.WC_UPDATE09_PLAYER_SPLITTING_LOGS_FIREDUP_ADZE_12347
            else -> Animations.TT2_SNAKE_WALK_RIGHT_TURN_5755
        }
        animate(player, animation)
    }

    override fun process(): Boolean {
        if (!removeItem(player, Item(log))) {
            sendMessage(player, "You have run out of Arctic pine logs.")
            return true
        }

        addItem(player, Items.SPLIT_LOG_10812)
        rewardXP(player, Skills.WOODCUTTING, 42.5)
        sendMessage(player, "You make a split log of Arctic pine.")

        amount--
        return amount <= 0
    }
}