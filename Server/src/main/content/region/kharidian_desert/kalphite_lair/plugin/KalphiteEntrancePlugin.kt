package content.region.kharidian_desert.kalphite_lair.plugin

import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.NodeUsageEvent
import core.game.interaction.OptionHandler
import core.game.interaction.QueueStrength
import core.game.interaction.UseWithHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Animations
import shared.consts.Items

/**
 * @author Emperor (original KalphiteEntranceHandler)
 */
@Initializable
class KalphiteEntrancePlugin : OptionHandler() {

    override fun newInstance(arg: Any?): Plugin<Any> {
        val handler = object : UseWithHandler(Items.ROPE_954) {
            override fun handle(event: NodeUsageEvent): Boolean {
                val node = event.usedWith as? Scenery ?: return false
                if (!node.isActive) return false
                val replacement = when (node.id) {
                    OUTER_ENTRANCE_3827 -> OUTER_ENTRANCE_WITH_ROPE_3828
                    INNER_ENTRANCE_23609 -> INNER_ENTRANCE_WITH_ROPE_23610
                    else -> return false
                }
                if (!removeItem(event.player, event.usedItem)) return false
                replaceScenery(node, replacement, 500)
                return true
            }
            override fun newInstance(arg: Any?): Plugin<Any> = this
        }
        UseWithHandler.addHandler(OUTER_ENTRANCE_3827, UseWithHandler.OBJECT_TYPE, handler)
        UseWithHandler.addHandler(INNER_ENTRANCE_23609, UseWithHandler.OBJECT_TYPE, handler)
        SceneryDefinition.forId(OUTER_ENTRANCE_WITH_ROPE_3828).handlers["option:climb-down"] = this
        SceneryDefinition.forId(OUTER_ROPE_3829).handlers["option:climb-up"] = this
        SceneryDefinition.forId(INNER_ENTRANCE_WITH_ROPE_23610).handlers["option:climb-down"] = this
        SceneryDefinition.forId(INNER_ROPE_3832).handlers["option:climb-up"] = this
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val scenery = node as? Scenery ?: return false
        if (!scenery.isActive) return false
        val destination = when (scenery.id) {
            INNER_ENTRANCE_WITH_ROPE_23610 -> Location.create(3508, 9493, 0)
            INNER_ROPE_3832 -> Location.create(3509, 9496, 2)
            else -> return false
        }
        val origin = player.location
        lock(player, 2)
        animate(player, Animations.HUMAN_REACHFORLADDER_828)
        queueScript(player, 1, QueueStrength.WEAK) {
            if (player.isActive && player.location == origin && scenery.isActive) {
                player.properties.teleportLocation = destination
            }
            return@queueScript stopExecuting(player)
        }
        return true
    }

    companion object {
        private const val OUTER_ENTRANCE_3827 = 3827
        private const val OUTER_ENTRANCE_WITH_ROPE_3828 = 3828
        private const val OUTER_ROPE_3829 = 3829
        private const val INNER_ROPE_3832 = 3832
        private const val INNER_ENTRANCE_23609 = 23609
        private const val INNER_ENTRANCE_WITH_ROPE_23610 = 23610
    }
}
