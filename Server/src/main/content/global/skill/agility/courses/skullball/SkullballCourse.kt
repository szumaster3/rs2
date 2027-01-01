package content.global.skill.agility.courses.skullball

import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import core.api.*
import core.cache.def.impl.NPCDefinition
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Components
import shared.consts.NPCs
import shared.consts.Scenery as Locs

@Initializable
class SkullballCourse(player: Player? = null) : AgilityCourse(player, 11, 0.0) {
    override fun createInstance(player: Player): AgilityCourse = SkullballCourse(player)

    override fun configure() {
        for (option in distances.keys + "show-goal") NPCDefinition.forId(NPCs.WAA_SKULLBALL_1659).handlers["option:$option"] = this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val ball = node.asNpc()
        if (getAttribute<NPC?>(player, BALL, null) !== ball) {
            sendMessage(player, "That is not your skullball.")
            return true
        }
        if (option == "show-goal") {
            showGoal(player)
            return true
        }
        val distance = distances[option] ?: return false
        if (player.location == ball.location) return true
        clearHintIcon(player)
        registerHintIcon(player, ball)
        animate(player, Animations.KICK_SKULL_BALL_1606)

        var direction = Direction.getLogicalDirection(player.location, ball.location)
        var tile = ball.location
        ball.walkingQueue.reset()
        for (step in 1..distance) {
            var next = tile.transform(direction)
            if (!RegionManager.isTeleportPermitted(next) &&
                next !in goals && !next.equals(3563, 9865, 0)) {
                direction = Direction.getLogicalDirection(next, tile)
                next = tile.transform(direction)
                if (!RegionManager.isTeleportPermitted(next) && next !in goals) break
            }
            ball.walkingQueue.addPath(next.x, next.y, true)
            tile = next
            if (tile == goals.last()) break
        }

        return true
    }

    override fun onLapComplete(player: Player) {
        val seconds = (getWorldTicks() - getAttribute(player, START_TIME, getWorldTicks())) * 600L / 1000
        val time = "%d:%02d".format(seconds / 60, seconds % 60)
        val xp = experience(seconds)
        clearBall(player)
        sendMessage(player, "Well done - you've finished the skullball course!!!")
        val duration = animationDuration(Animation(Animations.GOAL_LAZIO_1605))
        lock(player, duration + 1)
        animate(player, Animations.GOAL_LAZIO_1605)
        queueScript(player, duration, QueueStrength.SOFT) {
            if (AgilityHandler.alive(player)) {
                openInterface(player, Components.WEREWOLF_GOAL_379)
                sendString(player, time, Components.WEREWOLF_GOAL_379, 5)
                sendString(player, xp.toString(), Components.WEREWOLF_GOAL_379, 6)
                rewardXP(player, Skills.AGILITY, xp.toDouble())
            }
            true
        }
    }

    companion object {
        internal val distances = mapOf("tap" to 1, "kick" to 5, "shoot" to 10)

        internal fun experience(seconds: Long) = (750L - (seconds - 240).coerceAtLeast(0) / 3).coerceAtLeast(0)

        const val BALL = "skullball-instance"
        const val START_TIME = "skullball-starttime"

        private val startingBall = listOf(
            Location(3552, 9859, 0), Location(3554, 9860, 0),
            Location(3555, 9860, 0), Location(3557, 9859, 0)
        )

        val goals = listOf(
            Location(3555, 9870, 0),
            Location(3556, 9883, 0),
            Location(3558, 9891, 0),
            Location(3557, 9900, 0),
            Location(3558, 9906, 0),
            Location(3563, 9911, 0),
            Location(3575, 9905, 0),
            Location(3574, 9888, 0),
            Location(3575, 9878, 0),
            Location(3568, 9864, 0),
            Location(3563, 9866, 0)
        )

        fun active(player: Player) = player.getExtension<AgilityCourse>(AgilityCourse::class.java) as? SkullballCourse

        fun startBall(player: Player) {
            if (getAttribute<NPC?>(player, BALL, null) != null) return
            sendMessage(player, "Tap the ball one square, kick it five or shoot it ten. Use Show-goal to find the next goal.")
            val ball = NPC.create(NPCs.WAA_SKULLBALL_1659, startingBall.random())
            setAttribute(ball, "target", player)
            setAttribute(ball, "skullball-expiry", getWorldTicks() + 800)
            setAttribute(player, BALL, ball)
            SkullballCourse().getCourse(player).reset()
            ball.init()
            faceLocation(ball, ball.location.transform(Direction.NORTH))
            ball.isRespawn = false
            ball.isWalks = false
            ball.walkRadius = 100
            clearHintIcon(player)
            registerHintIcon(player, ball)
            val exit = ball.location.transform(Direction.NORTH, 4)
            ball.walkingQueue.addPath(exit.x, exit.y, true)
        }

        fun clearBall(player: Player) {
            val ball = getAttribute<NPC?>(player, BALL, null) ?: return
            removeAttributes(player, BALL, START_TIME)
            clearHintIcon(player)
            removeAttribute(ball, "target")
            if (ball.isActive) ball.clear()
        }

        fun showGoal(player: Player) {
            val goal = goals.getOrNull(active(player)?.nextObstacle ?: return) ?: return
            clearHintIcon(player)
            val scenery = getScenery(goal)
            if (goal != goals.last() && scenery?.id == Locs.GOAL_5146) {
                registerHintIcon(player, scenery)
            } else {
                registerHintIcon(player, goal, 5)
            }
        }
    }
}
