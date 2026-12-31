package content.region.kandarin.gnome_stronghold.plugin

import content.data.Quests
import content.global.skill.agility.AgilityHandler
import content.region.kandarin.gnome_stronghold.dialogue.GnomeGateGuardDialogue
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.system.task.Pulse
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.path.Pathfinder
import core.game.world.map.zone.ZoneBorders
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations
import shared.consts.Sounds

/**
 * Handles the Stronghold gates and Grand Tree entrances.
 * @author Emperor
 */
@Initializable
class GnomeStrongholdPlugin : OptionHandler() {
    override fun newInstance(arg: Any?): Plugin<Any> {
        for (id in intArrayOf(190, 1967, 1968)) SceneryDefinition.forId(id).handlers["option:open"] = this
        for (id in intArrayOf(9316, 9317)) SceneryDefinition.forId(id).handlers["option:climb"] = this
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val scenery = node as Scenery
        when (scenery.id) {
            9316, 9317 -> {
                val scale = player.location.y <= scenery.location.y
                val end = scenery.location.transform(if (scale) 3 else -3, if (scale) 6 else -6, 0)
                if (getQuestStage(player, Quests.THE_GRAND_TREE.questName) == 55) {
                    sendDialogue(player, "You feel eyes upon you. It wouldn't be a good idea to enter this way right now.")
                    return true
                }
                if (!player.skills.hasLevel(Skills.AGILITY, 37)) {
                    sendMessage(player, "You must be level 37 agility or higher to climb down the rocks.")
                    return true
                }
                val animation = Animation.create(if (scale) Animations.DEATH_HUMAN_CLIMBING_DOWN_1148 else Animations.HUMAN_CLIMBING_DOWN_740)
                val travel = ticksToCycles(ceil(player.location.getDistance(end) / 1.3).toInt())
                forceMove(player, player.location, end, 0, travel, Direction.SOUTH, animation.id) {
                    resetAnimator(player)
                }
            }
            1967, 1968 -> if (GRAND_TREE.insideBorder(player)) openTreeDoor(player, scenery) else sendMessage(player, "You can't reach that.")
            190 -> openGates(player, scenery)
        }
        return true
    }

    private fun openTreeDoor(player: Player, scenery: Scenery) {
        if (scenery.charge == 88) return
        scenery.charge = 88
        playAudio(player, Sounds.TREEDOOR_OPEN_93)
        SceneryBuilder.replace(scenery, scenery.transform(if (scenery.id == 1967) 1969 else 1970), 4)
        AgilityHandler.walk(player, -1, player.location, player.location.transform(0, if (player.location.y <= 3491) 2 else -2, 0), Animation(Animations.HUMAN_BANNERTURNONSPOT_1426), 0.0, null, false)
        submitWorldPulse(object : Pulse(4) {
            override fun pulse(): Boolean {
                playAudio(player, Sounds.TREEDOOR_CLOSE_92)
                scenery.charge = 1000
                return true
            }
        })
    }

    private fun openGates(player: Player, scenery: Scenery) {
        if (inBorders(player, 2460, 3381, 2463, 3383) && getQuestStage(player, Quests.THE_GRAND_TREE.questName) == 55) {
            openDialogue(player, GnomeGateGuardDialogue())
            return
        }
        if (scenery.charge == 0) return
        scenery.charge = 0
        SceneryBuilder.replace(scenery, scenery.transform(191), 4)
        SceneryBuilder.add(Scenery(192, Location.create(2462, 3383, 0)), 4)
        val end = Location.create(2461, if (player.location.y > scenery.location.y) 3382 else 3385, 0)
        Pathfinder.find(player, end).walk(player)
        submitWorldPulse(object : Pulse(4) {
            override fun pulse(): Boolean {
                scenery.charge = 1000
                return true
            }
        })
    }

    override fun getDestination(node: Node, target: Node): Location? =
        if (target is Scenery && target.id == 190) Location.create(2461, if (node.location.y < target.location.y) 3382 else 3385, 0) else null

    companion object {
        @JvmField
        val GRAND_TREE = ZoneBorders(2465, 3491, 2466, 3493)
    }
}
