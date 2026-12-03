package content.region.desert.nardah.plugin

import content.data.consumables.Consumables
import core.api.sendMessage
import core.api.sendNPCDialogue
import core.game.consumable.Potion
import core.game.container.Container
import core.game.dialogue.FaceAnim
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs

private const val TARGET_DOSES = 3

internal fun decantToThreeDoses(player: Player) {
    val inventory = player.inventory
    val planned = Container(inventory.capacity()).apply { copy(inventory) }
    val doses = mutableMapOf<Pair<Potion, Boolean>, Long>()
    val vialBalance = mutableMapOf<Boolean, Long>()
    for (item in inventory.toArray().filterNotNull()) {
        val noted = !item.definition.isUnnoted
        val potionId = if (noted) item.noteChange else item.id
        val potion = Consumables.getConsumableById(potionId)?.consumable as? Potion ?: continue
        val index = potion.ids.indexOf(potionId)
        if (potion.ids.size < TARGET_DOSES || index < 0) continue
        val key = potion to noted
        doses[key] = (doses[key] ?: 0L) + (potion.ids.size - index).toLong() * item.amount
        vialBalance[noted] = (vialBalance[noted] ?: 0L) + item.amount
        if (!planned.remove(item, false)) return
    }

    if (doses.isEmpty()) {
        sendNPCDialogue(player, NPCs.ZAHUR_3037,"Sorry, I don't know how to decant any of that stuff you've got with you.")
        return
    }

    val results = mutableListOf<Item>()
    for ((key, count) in doses) {
        val (potion, noted) = key
        val remainder = count % TARGET_DOSES
        val outputs = listOf(TARGET_DOSES to count / TARGET_DOSES, remainder.toInt() to if (remainder > 0) 1L else 0L)
        for ((dose, amount) in outputs) {
            if (amount == 0L) continue
            val id = potion.ids[potion.ids.size - dose]
            val outputId = if (noted) Item(id).noteChange else id
            if (amount > Int.MAX_VALUE || noted && outputId == id) {
                return
            }
            results.add(Item(outputId, amount.toInt()))
            vialBalance[noted] = vialBalance.getValue(noted) - amount
        }
    }

    for ((noted, balance) in vialBalance) {
        val vial = if (noted) Items.VIAL_230 else Items.VIAL_229
        if (balance < 0) {
            if (-balance > Int.MAX_VALUE || !planned.remove(Item(vial, -balance.toInt()), false)) {
                return
            }
        } else if (balance > 0) {
            if (balance > Int.MAX_VALUE) {
                return
            }
            results.add(Item(vial, balance.toInt()))
        }
    }

    if (!results.all { planned.hasSpaceFor(it) && planned.add(it, false) }) {
        sendNPCDialogue(player, NPCs.ZAHUR_3037,"Are you trying to waste my time? You haven't got anything on you!", FaceAnim.ANNOYED)
        return
    }

    val after = planned.toArray()
    for ((slot, item) in inventory.toArray().withIndex()) {
        val replacement = after[slot]
        if (item?.id != replacement?.id || item?.amount != replacement?.amount) {
            inventory.replace(replacement, slot, false)
        }
    }
    inventory.update()
    sendNPCDialogue(player, NPCs.ZAHUR_3037,"There you go, enjoy.")
}
