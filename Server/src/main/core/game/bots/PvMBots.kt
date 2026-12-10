package core.game.bots

import content.data.consumables.Consumables
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.prayer.PrayerType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.tools.RandomFunction

/**
 * Simple PvM-oriented bot implementation.
 */
open class PvMBots : AIPlayer {
    private var combatTicks = 0

    constructor(l: Location?) : super(l)

    constructor(copyFromFile: String?, l: Location?) : super(copyFromFile, l)

    /**
     * Finds valid targets among the first five nearby NPCs in viewport order.
     *
     * @return valid targets, or null if none are found.
     */
    open fun FindTargets(entity: Entity, radius: Int): List<Entity>? {
        val targets = ArrayList<Entity>(5)
        search@ for (plane in entity.viewport.viewingPlanes) {
            for (npc in plane.npcs) {
                if (!npc.location.withinDistance(entity.location, radius)) continue
                targets.add(npc)
                if (targets.size == 5) break@search
            }
        }

        var index = 0
        while (index < targets.size) {
            if (checkValidTargets(targets[index] as NPC)) {
                index++
            } else {
                targets.removeAt(index)
            }
        }
        return if (targets.isEmpty()) null else targets
    }

    /**
     * Checks whether the NPC is available for combat.
     */
    open fun checkValidTargets(target: NPC): Boolean =
        target.isActive && (target.properties.isMultiZone || !target.inCombat()) && target.definition.hasAction("attack")

    /**
     * Attempts to attack nearby NPCs.
     */
    open fun AttackNpcsInRadius(radius: Int): Boolean = AttackNpcsInRadius(this, radius)

    /**
     * Attempts to attack a randomly selected nearby target for the given player.
     */
    open fun AttackNpcsInRadius(bot: Player, radius: Int): Boolean {
        if (bot.inCombat()) return true
        val creatures = FindTargets(bot, radius) ?: return false
        bot.attack(creatures[RandomFunction.getRandom(creatures.size - 1)])
        return true
    }

    /**
     * Updates the bot and its basic sustain logic each game tick.
     */
    override fun tick() {
        super.tick()
        combatTicks++
        if (skills.lifepoints <= 5) {
            skills.updateHitpoints(20)
        }
        if (combatTicks == 100) combatTicks = 0
    }

    /**
     * Toggles the supplied prayers.
     */
    open fun CheckPrayer(type: Array<PrayerType>) {
        for (prayerType in type) prayer.toggle(prayerType)
    }

    /**
     * Attempts to consume food when health is low and restock outside PvP.
     */
    open fun eat(foodId: Int) {
        val food = if (skills.getStaticLevel(Skills.HITPOINTS) >= skills.lifepoints * 3) {
            inventory.findBotFood(foodId)
        } else null
        if (food != null) {
            lock(3)
            val consumable = Consumables.getConsumableById(food.id)!!.consumable
            consumable.consume(food, this)
            properties.combatPulse.delayNextAttack(3)
        }
        if (!checkVictimIsPlayer() && !inventory.contains(foodId, 1)) {
            inventory.add(Item(foodId, 5))
        }
    }
}
