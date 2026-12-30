package content.region.morytania.abandoned_mine.tarns_lair.plugin

import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Animations
import kotlin.random.Random

@Initializable
class SpikeWallPlugin: OptionHandler() {
    override fun newInstance(arg: Any?): Plugin<Any> {
        for (id in intArrayOf(20920, 20922, 20924, 20925, 20926, 20928, 20930, 20931)) {
            SceneryDefinition.forId(id).handlers["option:search"] = this
        }
        return this
    }

    override fun getDestination(n: Node, node: Node): Location? = FloorTrap.getFromLocation(node.location)?.location

    override fun handle(player: Player?, node: Node?, option: String?): Boolean {
        if (player == null || node !is Scenery || option != "search") return false

        val anim = Animation(Animations.HUMAN_PICKPOCKET_881)
        val animDuration = animationDuration(anim)
        val floorTrap = FloorTrap.getFromLocation(node.location)

        if (floorTrap == null) {
            sendMessage(player, "You find nothing of interest.")
            return true
        }
        if (player.location != floorTrap.location) return false

        animate(player, anim)
        sendMessage(player, "You try to disarm the trap...")
        player.walkingQueue.reset()

        submitIndividualPulse(player, object : Pulse(animDuration) {
            override fun pulse(): Boolean {
                if (!player.isActive || player.location != floorTrap.location) return true
                val chance = Random.nextInt(100)
                return when {
                    chance < 20 -> {
                        teleport(player, floorTrap.forceTo)
                        sendMessage(player, "...and succeed! You quickly walk past.")
                        true
                    }
                    chance < 25 -> {
                        animateScenery(node, 5631)
                        animate(player, Animations.HUMAN_STUMBLE_BACK_CONTINUOUS_1441)
                        teleport(player, floorTrap.pushTo)
                        impact(player, Random.nextInt(1, 5))
                        sendMessage(player, "...but unfortunately you fail.")
                        sendChat(player, "Ouch!")
                        true
                    }
                    else -> {
                        animate(player, anim)
                        false
                    }
                }
            }
        })
        return true
    }
}
