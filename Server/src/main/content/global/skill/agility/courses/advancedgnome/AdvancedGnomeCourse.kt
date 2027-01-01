package content.global.skill.agility.courses.advancedgnome

import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.courses.AgileReward
import content.global.skill.agility.courses.GnomeStrongholdCourse
import content.global.skill.gather.SkillUtils
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Scenery as Locs

@Initializable
class AdvancedGnomeCourse(player: Player? = null) : AgilityCourse(player, 7, 630.0) {
    override fun createInstance(player: Player): AgilityCourse = AdvancedGnomeCourse(player)

    override fun sharedStart(previous: AgilityCourse) = if (previous is GnomeStrongholdCourse) 3 else 0

    override fun onLapComplete(player: Player) {
        AgileReward.LEGS.complete(player)
        sendMessage(player, "You clear the barrier and finish a perfect lap!")
    }

    override fun configure() {
        val options = mapOf(Locs.TREE_43528 to "climb-up", Locs.SIGNPOST_43581 to "run-across", Locs.POLE_43529 to "swing-to", Locs.BARRIER_43539 to "jump-over")

        for ((id, option) in options) SceneryDefinition.forId(id).handlers["option:$option"] = this
    }

    override fun getDestination(node: Node, n: Node): Location? = when (n.id) {
        Locs.SIGNPOST_43581 -> Location(2477, 3418, 3)
        Locs.POLE_43529 -> Location(n.location.x.coerceIn(2485, 2488), 3421, 3)
        Locs.BARRIER_43539 -> Location(2485, 3432, 3)
        else -> null
    }

    fun allowed(id: Int, level: Int) = id != Locs.TREE_43528 || level >= 85

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val scenery = node as Scenery
        val level = getDynLevel(player, Skills.AGILITY)
        if (!allowed(scenery.id, level)) {
            sendMessage(player, "You need an Agility level of 85 to climb this tree.")
            return true
        }
        val course = getCourse(player)
        fun complete(index: Int, failed: Boolean = false) {
            if (index < 6) rewardXP(player, Skills.AGILITY, 25.0)
            if (index == 6 && course.nextObstacle != index) {
                sendMessage(player, "You missed an obstacle. Start at the log balance to earn the lap bonus.")
            }
            course.flag(index, failed)
        }
        val origin = player.location
        fun move(end: Location, animation: Int, done: () -> Unit) {
            AgilityHandler.move(player, player.location, end, animationCycles(animation), animation, recovery = origin, arrived = done)
        }
        when (scenery.id) {
            Locs.TREE_43528 -> {
                sendMessage(player, "You climb higher into the tree...")
                move(Location(2473, 3419, 3), Animations.HUMAN_REACHFORLADDER_828) { complete(3) }
            }
            Locs.SIGNPOST_43581 -> {
                sendMessage(player, "You take a run at the signpost...")
                // Reference roll is approximate. The 2009 course guide confirms the safe level.
                val failed = level < 89 && !SkillUtils.statRandom(level, 211, 261)
                val animation = if (failed) Animations.HLA_WALL_RUN_FAIL_11793 else Animations.HLA_WALL_RUN_2922
                move(Location(2485, 3418, 3), animation) {
                    if (failed) {
                        sendMessage(player, "You stumble across the signpost and stop to catch your breath. This lap won't count towards the agile legs.")
                        impact(player, minOf(6, player.skills.lifepoints))
                    } else sendMessage(player, "You run across the signpost without breaking stride.")
                    complete(4, failed)
                }
            }
            Locs.POLE_43529 -> {
                sendMessage(player, "You grab the pole and swing across the gap.")
                val x = scenery.location.x
                move(Location(x, 3425, 3), Animations.HLA_SWINGING_BARS_START_11783) {
                    move(Location(x, 3429, 3), Animations.HLA_SWINGING_BARS_RUN_11784) {
                        move(Location(x, 3432, 3), Animations.HLA_SWINGING_BARS_JUMP_11785) {
                            animate(player, Animations.HLA_SWINGING_BARS_END_11789)
                            complete(5)
                        }
                    }
                }
            }
            Locs.BARRIER_43539 -> move(Location(2485, 3435, 3), Animations.HLA_FENCE_JUMP_2923) {
                move(Location(2485, 3437, 0), Animations.HLA_FENCE_JUMP_LANDING_2924) { complete(6) }
            }
        }
        return true
    }
}
