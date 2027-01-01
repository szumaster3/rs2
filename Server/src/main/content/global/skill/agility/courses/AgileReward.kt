package content.global.skill.agility.courses

import core.api.*
import core.game.node.entity.player.Player
import shared.consts.Items

enum class AgileReward(private val key: String, private val item: Int, private val worn: Int, private val trainer: String) {
    LEGS("agility:gnome-laps", Items.AGILE_LEGS_14938, Items.AGILE_LEGS_14939, "a Gnome Trainer"),
    TOP("agility:barbarian-laps", Items.AGILE_TOP_14936, Items.AGILE_TOP_14937, "Gunnjorn");

    fun laps(player: Player) = getAttribute(player, key, 0)

    fun complete(player: Player) {
        val count = laps(player) + 1
        setAttribute(player, "/save:$key", count)
        if (count == 250) sendMessage(player, "You've completed 250 perfect laps! Speak to $trainer to collect your reward.")
    }

    fun claim(player: Player): String {
        val count = laps(player)
        if (count < 250) return "There's no reward for you just yet. Your lap count is only $count. It's 250 successful laps or no reward."
        if (hasAnItem(player, item, worn).exists()) return "You've already got your reward."
        if (!addItem(player, item)) return "Make some room in your inventory first."
        return "Well done! Here's your reward for completing 250 perfect laps."
    }
}
