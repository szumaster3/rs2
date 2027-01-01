package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.AgilityShortcut
import core.api.playAudio
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Sounds
import shared.consts.Scenery as Locs
import shared.consts.Animations

/**
 * Handles the various log balance shortcuts.
 * @author Vexia
 */
@Initializable
class LogBalanceShortcut : AgilityShortcut {

    private var start: Location
    private var end: Location

    constructor(ids: IntArray, level: Int, experience: Double, start: Location, end: Location, vararg options: String) : super(ids, level, experience, *options) {
        this.start = start
        this.end = end
    }

    constructor() : this(intArrayOf(), 0, 0.0, Location(0, 0, 0), Location(0, 0, 0))

    override fun newInstance(arg: Any?): Plugin<Any> {
        configure(LogBalanceShortcut(intArrayOf(Locs.LOG_BALANCE_2296), 20, 8.5, Location(2598, 3477, 0), Location(2603, 3477, 0), "walk-across"))
        configure(LogBalanceShortcut(intArrayOf(Locs.A_WOODEN_LOG_2332), 1, 1.0, Location(2910, 3049, 0), Location(2906, 3049, 0), "cross"))
        configure(LogBalanceShortcut(intArrayOf(Locs.LOG_BALANCE_3933), 45, 0.0, Location(2290, 3232, 0), Location(2290, 3239, 0), "cross"))
        configure(LogBalanceShortcut(intArrayOf(Locs.LOG_BALANCE_3932), 45, 0.0, Location(2258, 3250, 0), Location(2264, 3250, 0), "cross"))
        configure(LogBalanceShortcut(intArrayOf(Locs.LOG_BALANCE_3931), 45, 0.0, Location(2202, 3237, 0), Location(2196, 3237, 0), "cross"))
        return this
    }

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val distanceToStart = player.location.getDistance(start)
        val distanceToEnd = player.location.getDistance(end)
        val destination = when {
            distanceToStart < distanceToEnd -> end
            distanceToStart > distanceToEnd -> start
            else -> end
        }
        player.lock(3)
        GameWorld.Pulser.submit(object : Pulse(1, player) {
            override fun pulse(): Boolean {
                playAudio(player, Sounds.LOG_BALANCE_2470)
                AgilityHandler.walk(player, -1, player.location, destination, Animation.create(Animations.GOLEM_READY_155), experience, null)
                return true
            }
        })
    }

    override fun getDestination(node: Node, n: Node): Location =
        if (node.location.getDistance(start) < node.location.getDistance(end)) start else end
}
