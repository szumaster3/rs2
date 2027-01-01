package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityHandler
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Animations
import shared.consts.Scenery

/**
 * Handles the stepping stone shortcut.
 * @author Ceikry
 */
@Initializable
class SteppingStoneShortcut : OptionHandler() {
    private class Crossing(val start: Location, val end: Location, val level: Int, val xp: Double) {
        fun approach(location: Location) = if (location.getDistance(start) <= location.getDistance(end)) start else end
    }

    private val crossings = mutableMapOf<Int, Crossing>()

    override fun getDestination(node: Node, n: Node): Location? = crossings[n.id]?.approach(node.location)

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val crossing = crossings[node.id] ?: return false
        if (getDynLevel(player, Skills.AGILITY) < crossing.level) {
            sendMessage(player, "You need an Agility level of ${crossing.level} for this shortcut.")
            return true
        }
        val origin = player.location
        val destination = when (origin) {
            crossing.start -> crossing.end
            crossing.end -> crossing.start
            else -> return false
        }
        closeAllInterfaces(player)
        sendMessage(player, "You start hopping across the stones...")
        val animation = Animations.HUMAN_SPOT_JUMP_741
        val cycles = animationCycles(animation)
        fun jump() {
            val from = player.location
            val next = from.transform((destination.x - from.x).coerceIn(-1, 1), (destination.y - from.y).coerceIn(-1, 1), 0)
            AgilityHandler.move(player, from, next, cycles, animation, recovery = origin) {
                if (next != destination) jump() else {
                    if (crossing.xp > 0) rewardXP(player, Skills.AGILITY, crossing.xp)
                    sendMessage(player, "You reach the other side.")
                }
            }
        }
        jump()
        return true
    }

    override fun newInstance(arg: Any?): Plugin<Any> {
        val southern = Crossing(Location(2925, 2947, 0), Location(2925, 2951, 0), 30, 0.0)
        for (id in intArrayOf(Scenery.STEPPING_STONES_2335, Scenery.STEPPING_STONES_2333)) {
            crossings[id] = southern
            SceneryDefinition.forId(id).handlers["option:cross"] = this
        }
        crossings[Scenery.STONE_9315] = Crossing(Location(3149, 3363, 0), Location(3154, 3363, 0), 31, 3.0)
        SceneryDefinition.forId(Scenery.STONE_9315).handlers["option:jump-onto"] = this
        return this
    }
}
