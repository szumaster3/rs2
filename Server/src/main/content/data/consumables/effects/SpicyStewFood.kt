package content.data.consumables.effects

import content.global.skill.cooking.cookables.SpicyStew
import core.game.consumable.Food
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.RandomFunction
import shared.consts.Items

/**
 * Applies the skill changes of each spice present in a cooked stew.
 */
class SpicyStewFood : Food(intArrayOf(Items.SPICY_STEW_7479, Items.BOWL_1923), HealingEffect(11)) {
    override fun consume(item: Item, player: Player) {
        if (item.id != Items.SPICY_STEW_7479 || player.inventory.get(item.slot) !== item) return
        val charge = item.charge
        super.consume(item, player)
        val skills = player.skills
        for ((colour, group) in SpicyStew.skills.withIndex()) {
            val limit = SpicyStew.doses(charge, colour) * 2
            if (limit == 0) continue
            for (skill in group) {
                val change = RandomFunction.random(limit * 2 + 1) - limit
                if (change == 0) continue
                if (skill == Skills.PRAYER) {
                    val current = skills.prayerPoints
                    val target = (current + change).coerceAtLeast(0.0)
                    val cap = skills.getStaticLevel(skill) + change
                    if (change < 0 || current < cap) skills.updatePrayerPoints(if (change > 0) minOf(target, cap.toDouble()) else target)
                } else {
                    skills.updateLevel(skill, change, if (change > 0) skills.getStaticLevel(skill) + change else 0)
                }
            }
        }
    }
}
