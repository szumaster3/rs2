package content.global.skill.agility.courses.bandos

import content.data.Quests
import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Scenery

@Initializable
class BandosCourse(player: Player? = null) : AgilityCourse(player, 11, 364.0) {
    override fun createInstance(player: Player) = BandosCourse(player)

    override fun configure() {
        SceneryDefinition.forId(Scenery.GOBLIN_STATUE_42586).handlers["option:climb-on"] = this
        SceneryDefinition.forId(Scenery.SPEAR_42623).handlers["option:grapple"] = this
        for (id in intArrayOf(Scenery.GOBLIN_STATUE_42588, Scenery.ORK_STATUE_42591, Scenery.STATUE_42594,
            Scenery.OURG_STATUE_42600, Scenery.LEDGE_42609, Scenery.THRONE_42610)) {
            val handlers = SceneryDefinition.forId(id).handlers
            if (id != Scenery.THRONE_42610) handlers["option:jump-to"] = this
            handlers["option:jump-down"] = this
        }
    }

    override fun getDestination(node: Node, n: Node): Location? =
        if (n.location.z == 1 && n.location.y < 4256) node.location else null

    override fun handle(player: Player, node: Node, option: String): Boolean {
        if (node.location.y >= 4256) return false
        val origin = player.location
        val course = getCourse(player)
        if (option.equals("jump-down", true)) {
            if (origin.z != 1 || !origin.withinDistance(node.location, 2)) return true
            val ground = Location(origin.x, origin.y, 0)
            val end = sequenceOf(ground.transform(0, -1, 0), ground.transform(-1, 0, 0),
                ground.transform(1, 0, 0), ground.transform(0, 1, 0), ground.transform(-2, 0, 0))
                .firstOrNull { RegionManager.isTeleportPermitted(it) } ?: return true
            val jump = Animations.CHOSEN_PLAYER_JUMP_ONE_SQ_11230
            AgilityHandler.move(player, origin, end, animationCycles(jump), jump) { course.reset() }
            return true
        }
        val quest = Quests.CHOSEN_COMMANDER.questName
        if (player.questRepository.getQuest(quest) != null) {
            if (!isQuestComplete(player, quest)) {
                sendMessage(player, "You must complete The Chosen Commander first.")
                return true
            }
        } else {
            // The Chosen Commander has no entry in QuestRequirements yet.
            if (!hasRequirement(player, Quests.LAND_OF_THE_GOBLINS.questName)) return true
            if (getStatLevel(player, Skills.THIEVING) < 46 || getStatLevel(player, Skills.AGILITY) < 46 ||
                getStatLevel(player, Skills.STRENGTH) < 46) {
                sendMessage(player, "You need 46 Agility, Strength and Thieving for The Chosen Commander.")
                return true
            }
        }
        if (getDynLevel(player, Skills.AGILITY) < 60) {
            sendMessage(player, "You need level 60 Agility to climb the statues.")
            return true
        }
        val step = when (node.id) {
            Scenery.GOBLIN_STATUE_42586 -> 0
            Scenery.SPEAR_42623 -> 10
            Scenery.LEDGE_42609 -> 9
            else -> route.indexOf(node.location)
        }
        if (step == 0) {
            if (origin.z != 0 || !AgilityHandler.canGrapple(player, 60)) return true
        } else if (step < 1 || step != course.nextObstacle || origin != route[step - 1]) {
            sendMessage(player, "You can't reach that from here.")
            return true
        }
        if (step == 10 && !AgilityHandler.canGrapple(player, 60)) return true
        val animation = when (step) {
            0 -> Animations.HUMAN_REACHFORLADDER_828
            2 -> Animations.CHOSEN_PLAYER_JUMP_ONE_DIAG_RIGHT_11236
            7 -> Animations.CHOSEN_PLAYER_JUMP_TWO_DIAG_RIGHT_11238
            10 -> Animations.CHOSEN_PLAYER_CROSSBOW_SHORTCUT_PLAYER_ANIM_11342
            else -> Animations.CHOSEN_PLAYER_JUMP_TWO_SQ_11229
        }
        when (step) {
            0 -> sendMessage(player, "You climb onto the goblin statue.")
            5 -> sendMessage(player, "You leap towards the bowl held by the ourg.")
            9 -> sendMessage(player, "You jump onto the ledge. You can grapple the spear from here.")
            10 -> sendMessage(player, "Your grapple catches the spear and you swing towards the throne...")
            else -> sendMessage(player, "You jump to the next statue.")
        }
        AgilityHandler.move(player, origin, route[step], animationCycles(animation), animation, recovery = origin) {
            if (step in 1..8) rewardXP(player, Skills.AGILITY, 2.0)
            course.flag(step)
        }
        return true
    }

    override fun onLapComplete(player: Player) {
        rewardXP(player, Skills.RANGE, 125.0)
        rewardXP(player, Skills.STRENGTH, 125.0)
        sendMessage(player, "You land on Bandos's throne. Jump down to start another lap.")
        AgilityHandler.checkGrappleBreak(player)
    }

    companion object {
        private val route = listOf(
            Location(2338, 4238, 1), Location(2338, 4240, 1), Location(2339, 4239, 1),
            Location(2341, 4239, 1), Location(2343, 4239, 1), Location(2343, 4241, 1),
            Location(2343, 4244, 1), Location(2344, 4246, 1), Location(2344, 4248, 1),
            Location(2344, 4250, 1), Location(2349, 4241, 1),
        )
    }
}
