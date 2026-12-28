package content.data.consumables.effects

import com.google.gson.JsonObject
import core.api.hasTimerActive
import core.api.impact
import core.api.registerTimer
import core.api.sendMessage
import core.api.visualize
import core.game.consumable.ConsumableEffect
import core.game.consumable.Potion
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.timer.PersistTimer
import core.game.system.timer.TimerFlag
import core.tools.minutesToTicks
import core.tools.secondsToTicks

internal val extremeBoosts = listOf(
    SkillEffect(Skills.ATTACK, 5.0, 0.22),
    SkillEffect(Skills.STRENGTH, 5.0, 0.22),
    SkillEffect(Skills.DEFENCE, 5.0, 0.22),
    SkillEffect(Skills.MAGIC, 7.0, 0.0),
    SkillEffect(Skills.RANGE, 4.0, 0.20),
)

internal class ExtremePotion(ids: IntArray, private val boost: ConsumableEffect) : Potion(ids, boost) {
    override fun consume(item: Item, player: Player) {
        when {
            player.zoneMonitor.isInZone("Wilderness") ->
                sendMessage(player, "You cannot drink this potion in the Wilderness.")
            boost is OverloadEffect && hasTimerActive(player, OVERLOAD) ->
                sendMessage(player, "You are already under the effects of an overload.")
            boost is OverloadEffect && player.skills.lifepoints <= 50 ->
                sendMessage(player, "You need more than 50 Hitpoints to survive the power of overload.")
            else -> super.consume(item, player)
        }
    }
}

private const val OVERLOAD = "herblore:overload"

class OverloadEffect : ConsumableEffect() {
    override fun activate(player: Player) {
        if (hasTimerActive(player, OVERLOAD)) return
        extremeBoosts.forEach { it.activate(player) }
        registerTimer(player, OverloadTimer())
    }
}

class OverloadTimer : PersistTimer(1, OVERLOAD, isSoft = true, flags = arrayOf(TimerFlag.ClearOnDeath)) {
    private var elapsed = 0

    override fun save(root: JsonObject, entity: Entity) {
        root.addProperty("elapsed", elapsed)
    }

    override fun parse(root: JsonObject, entity: Entity) {
        elapsed = root.get("elapsed").asInt
    }

    override fun run(entity: Entity): Boolean {
        if (entity !is Player || entity.skills.lifepoints <= 0) return false
        val skills = entity.skills
        val wilderness = entity.zoneMonitor.isInZone("Wilderness")
        if (++elapsed >= minutesToTicks(5) || wilderness) {
            for (boost in extremeBoosts) {
                val skill = boost.skillSlot
                val base = skills.getStaticLevel(skill)
                val limit = base + if (!wilderness) 0 else when (skill) {
                    Skills.MAGIC -> 5
                    Skills.RANGE -> 4 + base / 10
                    else -> 5 + base * 15 / 100
                }
                if (skills.getLevel(skill) > limit) skills.setLevel(skill, limit)
            }
            if (!wilderness && skills.lifepoints < skills.maximumLifepoints) skills.heal(50)
            sendMessage(entity, "The effects of your overload have worn off.")
            return false
        }
        // Five shocks, two ticks apart, following the drinking animation.
        if (elapsed in 1..9 step 2 && skills.lifepoints > 10) {
            visualize(entity, 3170, 560)
            impact(entity, 10)
        }
        if (elapsed % secondsToTicks(15) == 0) extremeBoosts.forEach { it.activate(entity) }
        return true
    }
}
