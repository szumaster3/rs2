package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.AgilityShortcut
import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.RandomFunction
import shared.consts.Animations

/**
 * Handles the monkey bar shortcut.
 * @author Vexia
 */
@Initializable
class MonkeyBarShortcut : AgilityShortcut {
    constructor() : super(intArrayOf(29375), 1, 14.0, "swing across")
    constructor(ids: IntArray?, level: Int, experience: Double, option: String?) : super(ids, level, experience, option)

    override fun newInstance(arg: Any?): Plugin<Any> {
        configure(MonkeyBarShortcut(intArrayOf(2321), 57, 20.0, "swing across"))
        return super.newInstance(arg)
    }

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        player.lock(5)
        var direct = Direction.get((scenery.direction.toInteger() + 2) % 4)
        if (scenery.id == 29375) {
            if (direct == Direction.SOUTH && player.location.y < 9969) {
                direct = Direction.NORTH
            } else if (direct == Direction.NORTH && player.location.y >= 9969) {
                direct = Direction.SOUTH
            }
        } else if (scenery.id == 2321) {
            direct = if (player.location.y >= 9494) {
                Direction.SOUTH
            } else {
                Direction.NORTH
            }
        }

        val start = player.location
        val dir = direct
        val mounted = start.transform(dir.stepX * 2, dir.stepY * 2, 0)
        val farBar = mounted.transform(dir.stepX * 4, dir.stepY * 4, 0)
        val end = farBar.transform(dir)
        player.logoutListeners["monkey-bar"] = { p: Player -> p.location = start }
        val animId = Animations.HUMAN_MONKEYBARS_ON_742
        forceMove(player, start, mounted, 0, animationCycles(animId), dir, animId) {
            if (scenery.id == 2321 && AgilityHandler.hasFailed(player, 57, 0.01)) {
                val dismount = Animation(Animations.HUMAN_MONKEYBARS_OFF_743)
                animate(player, dismount, true)
                player.lock((dismount.definition?.fullDurationTicks ?: dismount.duration) + 1)
                queueScript(player, 2, QueueStrength.SOFT) {
                    AgilityHandler.fail(player, 2, Location(2599, 9564, 0),
                        Animation(Animations.HUMAN_FALLING_4_768), RandomFunction.random(1, 3), null)
                    player.logoutListeners.remove("monkey-bar")
                    stopExecuting(player)
                }
            } else {
                forceMove(player, mounted, farBar, 0, 120, dir, Animations.HUMAN_MONKEYBARS_WALK_744) {
                    val dismount = Animations.HUMAN_MONKEYBARS_OFF_743
                    forceMove(player, farBar, end, 0, animationCycles(dismount), dir, dismount) {
                        player.skills.addExperience(Skills.AGILITY, experience, true)
                        player.logoutListeners.remove("monkey-bar")
                        finishDiaryTask(player, DiaryType.ARDOUGNE, 2, 12)
                    }
                }
            }
        }
    }

    override fun getDestination(n: Node, node: Node): Location? {
        if (node.location == Location(2598, 9489, 0)) {
            return Location(2597, 9488, 0)
        } else if (node.location == Location(2598, 9494, 0)) {
            return Location(2597, 9495, 0)
        } else if (node.location == Location(2599, 9489, 0)) {
            return Location(2600, 9488, 0)
        }
        for (locations in MBAR_LOCATIONS) {
            if (n.location == locations[0]) {
                return locations[1]
            }
        }
        if (node.location == Location(2598, 9489, 0) || node.location == Location(2599, 9489, 0)) {
            return Location(2600, 9495, 0)
        }
        return null
    }

    companion object {
        private val MBAR_LOCATIONS = arrayOf(
            arrayOf(Location(3120, 9969, 0), Location.create(3121, 9969, 0)),
            arrayOf(Location(3119, 9969, 0), Location.create(3120, 9969, 0)),
            arrayOf(Location(3120, 9964, 0), Location.create(3121, 9964, 0)),
            arrayOf(Location.create(3120, 9963, 0), Location.create(3120, 9964, 0)),
            arrayOf(Location(2598, 9489, 0), Location(2597, 9488, 0)),
            arrayOf(Location(2598, 9489, 0), Location(2600, 9488, 0)),
            arrayOf(Location(2598, 9494, 0), Location(2597, 9495, 0)),
            arrayOf(Location(2599, 9494, 0), Location(2600, 9495, 0)),
        )
    }
}
