package content.global.skill.crafting

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.RandomFunction.random
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

/**
 * Handles cutting and deliberately crushing uncut gems.
 * @author Vexia
 * @see <a href="https://runescape.wiki/w/Calculator:Crafting/Gem_cutting?oldid=1650553">Gem cutting reference</a>
 */
class GemCuttingPlugin : InteractionListener {
    override fun defineListeners() {
        for (gem in Gem.values()) {
            onUseWith(IntType.ITEM, Items.CHISEL_1755, gem.uncut) { player, _, _ ->
                offer(player, gem, Items.CHISEL_1755)
                return@onUseWith true
            }
            if (gem.crushedXp <= 0.0) continue
            onUseWith(IntType.ITEM, Items.HAMMER_2347, gem.uncut) { player, _, _ ->
                offer(player, gem, Items.HAMMER_2347)
                return@onUseWith true
            }
        }
    }

    private fun offer(player: Player, gem: Gem, toolId: Int) {
        if (!clockReady(player, Clocks.SKILLING)) return
        val amount = amountInInventory(player, gem.uncut)
        if (amount <= 0) return
        if (amount == 1) {
            GemTask(player, gem, toolId, 1).start()
            return
        }

        val product = if (toolId == Items.CHISEL_1755) gem.cut else Items.CRUSHED_GEM_1633
        sendSkillDialogue(player) {
            withItems(product)
            create { _, requested ->
                if (requested > 0) GemTask(player, gem, toolId, requested).start()
            }
            calculateMaxAmount { amountInInventory(player, gem.uncut) }
        }
    }
}

private class GemTask(
    player: Player,
    private val gem: Gem,
    private val toolId: Int,
    private var remaining: Int,
) : SkillingTask<Item>(
    player,
    cycleTicks = if (toolId == Items.CHISEL_1755) 2 else 1,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    private val cutting = toolId == Items.CHISEL_1755

    override fun canContinue(): Boolean {
        if (!inInventory(player, toolId)) return false
        if (!inInventory(player, gem.uncut)) {
            sendMessage(player, "You have run out of gems.")
            return false
        }
        if (cutting && getDynLevel(player, Skills.CRAFTING) < gem.level) {
            sendDialogue(player, "You need a Crafting level of ${gem.level} to cut this gem.")
            return false
        }
        return true
    }

    override fun process(): Boolean {
        val crushed = !cutting || crushWhileCutting()
        val product = if (crushed) Items.CRUSHED_GEM_1633 else gem.cut
        val changes = InventoryChanges(player)
        if (!changes.removeItem(Item(gem.uncut)) || !changes.addItem(Item(product)) || !changes.commit()) return true

        if (cutting) {
            animate(player, gem.animation)
            playAudio(player, Sounds.CHISEL_2586)
            rewardXP(player, Skills.CRAFTING, if (crushed) gem.crushedXp else gem.xp)
            if (crushed) {
                sendMessage(player, "You mis-hit the chisel and smash the gem to pieces!")
            } else {
                sendMessage(player, "You cut the ${getItemName(gem.cut)}.")
            }
        } else {
            animate(player, Animations.MOTWL_PLAYER_CLEARING_WALL_11041)
            sendMessage(player, "You deliberately crush the gem with the hammer.")
        }

        return --remaining == 0
    }

    private fun crushWhileCutting(): Boolean {
        if (gem.baseCrushChance == 0.0) return false
        val level = getDynLevel(player, Skills.CRAFTING).coerceIn(1, 50)
        return random(100) < gem.baseCrushChance * ((50 - level) / 49.0)
    }
}
