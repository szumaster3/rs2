package content.data.consumables.effects

import core.game.consumable.ConsumableEffect
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.tools.RandomFunction

/**
 * Boosts a random combat skill by two levels.
 */
class CavefishEffect : ConsumableEffect() {
    override fun activate(player: Player) {
        val skill = combatSkills[RandomFunction.random(combatSkills.size)]
        val skills = player.getSkills()
        skills.updateLevel(skill, 2, skills.getStaticLevel(skill) + 2)
    }

    companion object {
        private val combatSkills = intArrayOf(Skills.ATTACK, Skills.STRENGTH, Skills.DEFENCE, Skills.RANGE, Skills.MAGIC)
    }
}
