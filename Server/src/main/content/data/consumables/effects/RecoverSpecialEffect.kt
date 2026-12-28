package content.data.consumables.effects

import core.api.hasTimerActive
import core.api.registerTimer
import core.api.sendMessage
import core.game.consumable.ConsumableEffect
import core.game.consumable.Potion
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.timer.PersistTimer
import core.tools.secondsToTicks

private const val COOLDOWN = "herblore:recover-special"

internal class RecoverSpecialPotion(ids: IntArray) : Potion(ids, RecoverSpecialEffect()) {
    override fun consume(item: Item, player: Player) {
        if (hasTimerActive(player, COOLDOWN)) {
            sendMessage(player, "You can only drink a dose of this potion once every 30 seconds.")
            return
        }
        super.consume(item, player)
    }
}

class RecoverSpecialEffect : ConsumableEffect() {
    override fun activate(player: Player) {
        player.settings.specialEnergy = minOf(100, player.settings.specialEnergy + 25)
        registerTimer(player, RecoverSpecialTimer())
    }
}

class RecoverSpecialTimer : PersistTimer(secondsToTicks(30), COOLDOWN, isSoft = true) {
    override fun run(entity: Entity) = false
}
