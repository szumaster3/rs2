package content.region.kandarin.guild.ranging.plugin

import core.cache.def.impl.SceneryDefinition
import core.game.global.action.ClimbActionHandler.climb
import core.game.global.action.DoorActionHandler
import core.game.global.action.DoorActionHandler.handleAutowalkDoor
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.warning.WarningManager
import core.game.node.entity.player.link.warning.WarningType
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Animations

/**
 * Ranging guild plugin.
 * @author 'Vexia
 * @author 'Vexia (original RangingGuildPlugin.RangingGuildDoorman)
 * @author 'Vexia (original RangingGuildPlugin.TribalWeaponSalesman)
 * @author 'Vexia (original RangingGuildPlugin.GuardDialogue)
 * @author 'Vexia (original RangingGuildPlugin.LeatherWorkerDialogue)
 * @author 'Vexia (original RangingGuildPlugin.ArmourSalesman)
 * @author 'Vexia (original RangingGuildPlugin.BowArrowSalesman)
 * @author 'Vexia (original RangingGuildPlugin.WarningInterface)
 * @author afaroutdude (original RangingGuildPlugin.CompetitionJudge)
 * @author afaroutdude (original RangingGuildPlugin.TowerAdvisor)
 * @author afaroutdude (original RangingGuildPlugin.TowerArcher)
 * @author Jamix77 (original RangingGuildPlugin.ArcheryCompetitionPulse)
 */
@Initializable
class RangingGuildPlugin : OptionHandler() {
    override fun newInstance(arg: Any?): Plugin<Any> {
        SceneryDefinition.forId(2514).handlers["option:open"] = this
        SceneryDefinition.forId(2511).handlers["option:climb-up"] = this
        SceneryDefinition.forId(2512).handlers["option:climb-down"] = this
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val id = if (node is Scenery) node.getId() else 0
        when (option) {
            "open" ->
                when (id) {
                    2514 -> {
                        if (player.location.y >= 3438) {
                            if (player.getSkills().getStaticLevel(Skills.RANGE) < 40) {
                                player.dialogueInterpreter.sendDialogue("You need a Ranging level of 40 to enter here.")
                                return true
                            }
                        }
                        handleAutowalkDoor(player, (node as Scenery),
                            if (player.location.y >= 3438) {
                                Location.create(2659, 3437, 0)
                            } else {
                                Location.create(2657, 3439, 0)
                            },)
                    }
                }

            "climb-up" ->
                when (id) {
                    2511 -> {
                        WarningManager.trigger(player, WarningType.RANGING_GUILD) {
                            climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location.create(2668, 3427, 2))
                        }
                    }
                }

            "climb-down" ->
                when (id) {
                    2512 -> climb(player, null, Location.create(2668, 3427, 0))
                }
        }
        return true
    }

    override fun getDestination(node: Node, n: Node): Location? {
        if (n is Scenery) {
            if (n.definition.hasAction("open")) {
                if (n.getId() == 2514) {
                    return if (node.location.y >= 3438) {
                        Location.create(2657, 3439, 0)
                    } else {
                        Location.create(2659, 3437, 0)
                    }
                }
                return DoorActionHandler.getDestination((node as Player), n)
            }
            if (n.getId() == 2513) return Location.create(2673, 3420, 0)
        }
        return null
    }
}
