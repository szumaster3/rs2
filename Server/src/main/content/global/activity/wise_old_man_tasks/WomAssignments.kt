package content.global.activity.wise_old_man_tasks

import core.api.*
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.GameWorld
import shared.consts.Items

internal object WomAssignments {
    private const val NOTES = "What use are bank notes to me? Please bring me the items themselves."

    fun offer(player: Player, id: Int): String {
        val task = WomDeliveryTasks.current(player)
        if (task != null && task.accepts(id)) return request(player)
        if (task != null && task.accepts(unnote(Item(id)).id)) return NOTES
        return "Humph! You could at least say hello before waving your items in my face."
    }

    fun assign(player: Player, task: WomDeliveryTasks) {
        setAttribute(player, "/save:wom-task", task.name)
        setAttribute(player, "/save:wom-amount", (task.minAmount..task.maxAmount).random())
        setAttribute(player, "/save:wom-start", true)
    }

    private fun finish(player: Player) {
        removeAttribute(player, "wom-task")
        removeAttribute(player, "wom-amount")
        removeAttribute(player, "wom-start")
        removeAttribute(player, "letter-delivery")
    }

    fun request(player: Player): String {
        val existing = WomDeliveryTasks.current(player)
        if (existing == null) {
            if (GameWorld.settings?.isMembers == false) return "I only have work for you on a members' world."
            if (player.questRepository.hasCompletedAll()) return "You've already done enough for me, thank you."
        }
        val task = existing ?: WomDeliveryTasks.values().filter { it.eligible(player) }.random().also { assign(player, it) }
        if (task.isLetter) {
            if (!inInventory(player, task.itemId)) {
                if (inBank(player, task.itemId)) return "My message is in your bank. Please take it to ${task.hint}."
                if (!addItem(player, task.itemId)) return "Make some room in your inventory and come back for my message."
            }
            return "Please deliver this message to ${task.hint}."
        }

        val amount = getAttribute(player, "wom-amount", task.minAmount).coerceIn(1, task.maxAmount)
        val name = if (task.itemId == Items.BRONZE_SWORD_1277) "bronze shortsword" else getItemName(task.itemId).lowercase()
        if (existing == null) return "Please bring me $amount x $name."

        var left = amount
        val accepted = if (task.itemId == Items.RUNE_ESSENCE_1436) {
            intArrayOf(task.itemId, Items.PURE_ESSENCE_7936)
        } else intArrayOf(task.itemId)
        for (id in accepted) {
            val count = minOf(left, amountInInventory(player, id))
            if (count > 0 && removeItem(player, Item(id, count))) {
                left -= count
                if (left == 0) {
                    finish(player)
                    WomTaskReward.give(player, task)
                    return "Thank you. That's everything I asked for."
                }
                setAttribute(player, "/save:wom-amount", left)
            }
        }
        if (left < amount) return "Thank you. I still need $left x $name."
        for (id in accepted) {
            val note = itemDefinition(id).noteId
            if (note > 0 && note != id && inInventory(player, note)) return NOTES
        }
        return "I still need $left x $name."
    }

    fun deliverLetter(player: Player, npcId: Int): Boolean {
        val task = WomDeliveryTasks.current(player) ?: return false
        if (!task.addressedTo(npcId) || !removeItem(player, task.itemId)) return false
        finish(player)
        WomTaskReward.give(player, task)
        return true
    }
}

