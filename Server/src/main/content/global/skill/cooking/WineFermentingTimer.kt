package content.global.skill.cooking

import content.global.skill.cooking.cookables.Wine
import com.google.gson.JsonObject
import core.api.addItemOrDrop
import core.api.getStatLevel
import core.api.getWorldTicks
import core.api.rewardXP
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.timer.PersistTimer
import core.tools.RandomUtils
import shared.consts.Items

/**
 * Handles the wine fermenting.
 * @author 'Vexia
 */
class WineFermentingTimer : PersistTimer(1, "cooking:wine", isSoft = true) {
    private var deadline = 0

    fun restartFermentation() {
        deadline = getWorldTicks() + FERMENT_TICKS
    }

    override fun save(root: JsonObject, entity: Entity) {
        root.addProperty("ticksLeft", (deadline - getWorldTicks()).coerceAtLeast(0))
    }

    override fun parse(root: JsonObject, entity: Entity) {
        deadline = getWorldTicks() + (root.get("ticksLeft")?.asInt ?: FERMENT_TICKS).coerceIn(0, FERMENT_TICKS)
    }

    override fun run(entity: Entity): Boolean {
        val player = entity as? Player ?: return false
        if (getWorldTicks() < deadline) return true

        val chance = successRate(getStatLevel(player, Skills.COOKING))
        val unfermented = Item(Items.UNFERMENTED_WINE_1995)
        var successes = 0
        val inventory = player.inventory
        while (true) {
            val slot = inventory.getSlot(unfermented)
            if (slot == -1) break
            val success = RandomUtils.randomDouble() < chance
            val result = if (success) Items.JUG_OF_WINE_1993 else Items.JUG_OF_BAD_WINE_1991
            inventory.replace(Item(result), slot)
            if (success) successes++
        }

        val bank = player.bank
        var banked = 0
        while (true) {
            val slot = bank.getSlot(unfermented)
            if (slot == -1) break
            val amount = bank.get(slot)?.amount ?: break
            if (amount <= 0 || !bank.remove(Item(unfermented.id, amount), slot, true)) break
            banked += amount
        }
        var goodWine = 0
        repeat(banked) {
            if (RandomUtils.randomDouble() < chance) goodWine++
        }
        returnToBank(player, Items.JUG_OF_WINE_1993, goodWine)
        returnToBank(player, Items.JUG_OF_BAD_WINE_1991, banked - goodWine)
        successes += goodWine
        if (successes > 0) rewardXP(player, Skills.COOKING, successes * Wine.EXPERIENCE)
        return false
    }

    private fun returnToBank(player: Player, id: Int, amount: Int) {
        if (amount <= 0) return
        val bank = player.bank
        val item = Item(id, amount)
        val bankAmount = minOf(amount, bank.getMaximumAdd(item))
        val added = if (bankAmount > 0 && bank.add(Item(id, bankAmount))) bankAmount else 0
        if (added < amount) addItemOrDrop(player, id, amount - added)
    }

    companion object {
        private const val FERMENT_TICKS = Wine.FERMENT_TICKS

        internal fun successRate(level: Int): Double =
            Wine.successRate(level)
    }
}
