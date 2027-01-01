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
import shared.consts.Scenery as Locs

/**
 * Handles the monkey bar shortcut.
 * @author Vexia
 */
@Initializable
class MonkeyBarShortcut : AgilityShortcut {
    constructor() : super(intArrayOf(Locs.MONKEY_BARS_29375), 15, 20.0, "swing across")
    constructor(ids: IntArray?, level: Int, experience: Double, option: String?) : super(ids, level, experience, option)

    override fun newInstance(arg: Any?): Plugin<Any> {
        configure(MonkeyBarShortcut(intArrayOf(Locs.MONKEYBARS_2321), 57, 18.0, "swing across"))
        return super.newInstance(arg)
    }

    override fun run(player: Player, scenery: Scenery, option: String, failed: Boolean) {
        val start = player.location
        val dir = if (start.y < scenery.location.y) Direction.NORTH else Direction.SOUTH
        val mounted = start.transform(dir.stepX * 2, dir.stepY * 2, 0)
        val farBar = mounted.transform(dir.stepX * 4, dir.stepY * 4, 0)
        val end = farBar.transform(dir)
        sendMessage(player, "You reach up and grab the bars...")
        val animId = Animations.HUMAN_MONKEYBARS_ON_742
        AgilityHandler.move(player, start, mounted, animationCycles(animId), animId, direction = dir, recovery = start) {
            if (scenery.id == Locs.MONKEYBARS_2321 && AgilityHandler.hasFailed(player, 57, 0.01)) {
                val dismount = Animation(Animations.HUMAN_MONKEYBARS_OFF_743)
                animate(player, dismount, true)
                player.lock((dismount.definition?.fullDurationTicks ?: dismount.duration) + 1)
                queueScript(player, 2, QueueStrength.SOFT) {
                    if (!AgilityHandler.alive(player) || player.location != mounted) return@queueScript stopExecuting(player)
                    AgilityHandler.fail(player, 2, Location(2599, 9564, 0),
                        Animation(Animations.HUMAN_FALLING_4_768), RandomFunction.random(1, 3), "You lose your grip and fall!")
                    stopExecuting(player)
                }
            } else {
                AgilityHandler.move(player, mounted, farBar, 120, Animations.HUMAN_MONKEYBARS_WALK_744, direction = dir, recovery = start) {
                    val dismount = Animations.HUMAN_MONKEYBARS_OFF_743
                    AgilityHandler.move(player, farBar, end, animationCycles(dismount), dismount, direction = dir, recovery = start) {
                        rewardXP(player, Skills.AGILITY, experience)
                        sendMessage(player, "You swing across and drop to the ground.")
                        if (scenery.id == Locs.MONKEYBARS_2321) finishDiaryTask(player, DiaryType.ARDOUGNE, 2, 12)
                    }
                }
            }
        }
    }

    override fun getDestination(n: Node, node: Node): Location? {
        val tile = node.location
        return when (node.id) {
            Locs.MONKEY_BARS_29375 -> Location(tile.x + 1, if (tile.y == 9964) 9963 else 9970, 0)
            Locs.MONKEYBARS_2321 -> Location(if (tile.x == 2598) 2597 else 2600, if (tile.y == 9489) 9488 else 9495, 0)
            else -> null
        }
    }
}
