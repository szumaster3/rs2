package content.global.skill.agility.courses.advancedbarbarian

import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.courses.AgileReward
import content.global.skill.agility.courses.barbarian.BarbarianOutpostCourse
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
class AdvancedBarbarianCourse(player: Player? = null) : AgilityCourse(player, 8, 615.0) {
    override fun createInstance(player: Player): AgilityCourse = AdvancedBarbarianCourse(player)

    override fun sharedStart(previous: AgilityCourse) = if (previous is BarbarianOutpostCourse) 2 else 0

    override fun onLapComplete(player: Player) {
        AgileReward.TOP.complete(player)
        sendMessage(player, "You land on your feet and finish a perfect lap!")
    }

    override fun configure() {
        val options = mapOf(
            Locs.WALL_43533 to "run-up",
            Locs.WALL_43597 to "climb-up",
            Locs.SPRING_DEVICE_43587 to "fire",
            Locs.BALANCE_BEAM_43527 to "walk-across",
            Locs.GAP_43531 to "jump-over",
            Locs.ROOF_43532 to "slide-down"
        )

        for ((id, option) in options) SceneryDefinition.forId(id).handlers["option:$option"] = this
    }

    override fun getDestination(node: Node, n: Node): Location? = when (n.id) {
        Locs.WALL_43533 -> Location(2538, 3542, 0)
        Locs.WALL_43597 -> Location(2538, 3546, 2)
        Locs.SPRING_DEVICE_43587 -> Location(2535, 3546, 3)
        Locs.BALANCE_BEAM_43527 -> Location(2533, 3553, 3)
        Locs.GAP_43531 -> Location(2536, 3553, 3)
        Locs.ROOF_43532 -> Location(2539, 3553, 2)
        else -> null
    }

    fun allowed(id: Int, level: Int) = id != Locs.WALL_43533 || level >= 90

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val scenery = node as Scenery
        val level = getDynLevel(player, Skills.AGILITY)
        if (!allowed(scenery.id, level)) {
            sendMessage(player, "You need an Agility level of 90 to run up this wall.")
            return true
        }
        val course = getCourse(player)
        fun complete(index: Int) {
            rewardXP(player, Skills.AGILITY, 15.0)
            if (index == 7 && course.nextObstacle != index) {
                sendMessage(player, "You need to complete the whole course from the rope swing for the lap bonus.")
            }
            course.flag(index)
        }
        val origin = player.location
        fun move(end: Location, animation: Int, done: () -> Unit) {
            AgilityHandler.move(player, player.location, end, animationCycles(animation), animation, recovery = origin, arrived = done)
        }
        when (scenery.id) {
            Locs.WALL_43533 -> move(Location(2538, 3546, 2), Animations.HLA_WALL_RUN_2922) {
                sendMessage(player, "You run up the wall and grab the ledge.")
                complete(2)
            }
            Locs.WALL_43597 -> move(Location(2536, 3546, 3), Animations.HLA_CLIMB_WALL_UPDATE_10023) {
                sendMessage(player, "You pull yourself onto the roof.")
                complete(3)
            }
            Locs.SPRING_DEVICE_43587 -> {
                sendMessage(player, "The spring launches you across the gap!")
                animateScenery(player, scenery, Animations.HLA_CROSSBOW_LAUNCHER_ACTIVATE_11819, true)
                move(Location(2532, 3553, 3), Animations.HLA_LONG_GAP_PLAYER_ANIM_4189) { complete(4) }
            }
            Locs.BALANCE_BEAM_43527 -> {
                // Approximate roll - safe from level 93.
                if (level < 93 && !SkillUtils.statRandom(level, 208, 258)) {
                    sendMessage(player, "You lose your balance and stumble back. This lap won't count towards the agile top.")
                    course.reset()
                    move(Location(2532, 3553, 3), Animations.HLA_FAILURE_BUFFER_START_10477) {}
                } else {
                    sendMessage(player, "You steady yourself and cross the beam.")
                    val animation = Animations.HUMAN_WALK_LOGBALANCE_762
                    AgilityHandler.move(player, player.location, Location(2536, 3553, 3), animationCycles(animation) * 2, animation) { complete(5) }
                }
            }
            Locs.GAP_43531 -> move(Location(2539, 3553, 2), Animations.HLA_WALL_JUMP_10492) {
                animate(player, Animations.HLA_WALL_JUMP_LAND_10493)
                sendMessage(player, "You leap across to the next roof.")
                complete(6)
            }
            Locs.ROOF_43532 -> move(Location(2540, 3553, 2), Animations.HLA_SLIDE_START_11792) {
                sendMessage(player, "You slide down the roof...")
                move(Location(2544, 3553, 0), Animations.HLA_SLIDE_11790) {
                    animate(player, Animations.HLA_SLIDE_JUMPDOWN_11791)
                    complete(7)
                }
            }
        }
        return true
    }
}
