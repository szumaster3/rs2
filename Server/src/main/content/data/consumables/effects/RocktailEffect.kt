package content.data.consumables.effects

import core.game.consumable.ConsumableEffect
import core.game.node.entity.player.Player

/**
 * Heals 23 hitpoints, up to 10 above the player's maximum hitpoints.
 */
class RocktailEffect : ConsumableEffect() {
    override fun activate(player: Player) {
        val skills = player.skills
        val amount = (skills.maximumLifepoints + 10 - skills.lifepoints).coerceIn(0, 23)
        if (amount > 0) skills.healNoRestrictions(amount)
    }

    override fun getHealthEffectValue(player: Player): Int = 23
}
