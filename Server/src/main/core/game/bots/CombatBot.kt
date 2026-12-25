package core.game.bots

import content.data.consumables.Consumables
import content.data.consumables.effects.HealingEffect
import core.game.consumable.Consumable
import core.game.consumable.Food
import core.game.container.Container
import core.game.node.entity.player.link.appearance.Gender
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Direction
import core.game.world.map.Location
import core.tools.RandomFunction
import kotlin.random.Random

/**
 * Represents an AI-controlled combat bot.
 */
class CombatBot(location: Location) : AIPlayer(location) {
    var tick = 0

    /**
     * Randomizes the bot's appearance and direction.
     *
     * Randomly assigns a gender and facing direction,
     * then recalculates combat level and synchronizes the appearance.
     */
    override fun updateRandomValues() {
        appearance.gender = if (RandomFunction.random(5) == 1) Gender.FEMALE else Gender.MALE
        setDirection(directions[Random.nextInt(directions.size)])
        skills.updateCombatLevel()
        appearance.sync()
    }

    /**
     * Executes logic on each tick.
     */
    override fun tick() {
        super.tick()
        this.tick++

        if (skills.lifepoints == 0) {
            deregister(uid)
        }
    }

    /**
     * Makes the bot eat a food item if
     * its health is low enough.
     */
    fun eat(foodId: Int) {
        val food = if (skills.getStaticLevel(Skills.HITPOINTS) >= skills.lifepoints * 3) {
            inventory.findBotFood(foodId)
        } else null
        if (food != null) {
            this.lock(3)
            var consumable: Consumable? = Consumables.getConsumableById(food.id)?.consumable
            if (consumable == null) {
                consumable = Food(intArrayOf(food.id), HealingEffect(1))
            }
            consumable.consume(food, this)
            properties.combatPulse.delayNextAttack(3)
        }
        if (!checkVictimIsPlayer()) {
            if (!inventory.contains(foodId, 1)) {
                inventory.add(Item(foodId, 5))
            }
        }
    }

    companion object {
        private val directions = Direction.values()
    }
}

/**
 * Returns the first matching inventory item when at least one unit is available.
 */
internal fun Container.findBotFood(foodId: Int): Item? {
    val id = foodId and 0xFFFF
    var first: Item? = null
    var amount = 0
    for (item in toArray()) {
        if (item == null || item.id != id) continue
        if (first == null) first = item
        amount += item.amount
        if (amount >= 1) return first
    }
    return null
}
