package content.global.skill.agility.courses.dorgeshkaan

import content.data.LightSources
import content.data.Quests
import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery

@Initializable
class DorgeshKaanCourse(player: Player? = null) : AgilityCourse(player, 4, 0.0) {
    private var heavy = 0
    private var delicate = 0
    private var carried = 0
    private var outboundGrapple = false
    private var activeRoute: List<Crossing>? = null
    private var crossed = 0

    override fun createInstance(player: Player) = DorgeshKaanCourse(player)

    override fun reset() {
        super.reset()
        heavy = 0
        delicate = 0
        carried = 0
        outboundGrapple = false
        activeRoute = null
        crossed = 0
    }

    override fun configure() {
        for ((id, option) in mapOf(
            Scenery.CABLE_22569 to "walk-across", Scenery.CABLE_22572 to "swing",
            Scenery.LADDER_22564 to "swing-across", Scenery.JUTTING_WALL_22552 to "squeeze-past",
            Scenery.TUNNEL_22557 to "squeeze-through", Scenery.PYLON_22664 to "grapple",
        )) SceneryDefinition.forId(id).handlers["option:$option"] = this
    }

    internal fun talk(player: Player) {
        if (!canTrain(player)) return
        if (nextObstacle == 3 && removeItem(player, carried)) {
            flag(3)
            sendMessage(player, "Turgall takes the part and thanks you for your help.")
            return
        }
        sendOptions(player, "Help Turgall repair the generator?", "Yes, I'll fetch a part.", "No, thanks.")
        addDialogueAction(player) { _, button ->
            closeInterface(player)
            if (button != 2 || getCourse(player) !== this || !canTrain(player)) return@addDialogueAction
            if (!inInventory(player, Items.SPANNER_10975) && !addItem(player, Items.SPANNER_10975)) {
                sendMessage(player, "You need space for a spanner.")
                return@addDialogueAction
            }
            if (heavy == 0 || nextObstacle != 0 || crossed != 0) {
                reset()
                heavy = heavyParts.random()
                delicate = delicateParts.random()
            }
            sendMessage(player, "Bring me a ${getItemName(heavy)} from the boiler or a ${getItemName(delicate)} from the console.")
            sendMessage(player, "Use the spanner. Take heavy parts over the obstacles and delicate parts by grapple.")
        }
    }

    internal fun extract(player: Player, boiler: Boolean) {
        if (!canTrain(player) || !inInventory(player, Items.SPANNER_10975)) return
        val part = if (boiler) heavy else delicate
        when {
            nextObstacle != 1 -> sendMessage(player, "Speak to Turgall and complete the outward journey first.")
            !addItem(player, part) -> sendMessage(player, "You need a free inventory space.")
            else -> {
                carried = part
                flag(1)
                val route = if (boiler) "Use the agility obstacles. It is too heavy for a grapple." else "Use the pylons. The tunnel will crush it."
                sendMessage(player, "You remove the ${getItemName(part)}. $route")
            }
        }
    }

    private fun crossing(node: Node): Crossing? = crossings.firstOrNull {
        it.id == node.id && node.location in it.anchors
    }

    override fun getDestination(node: Node, n: Node): Location? = crossing(n)?.near(node.location)

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val obstacle = crossing(node) ?: return false
        val start = player.location
        if (start != obstacle.from && start != obstacle.to) return true
        if (!canTrain(player)) return true
        val grapple = obstacle.id == Scenery.PYLON_22664
        if (grapple && !AgilityHandler.canGrapple(player, 80)) return true
        val course = getCourse(player) as DorgeshKaanCourse
        val forward = start == obstacle.from
        val end = if (forward) obstacle.to else obstacle.from
        if (grapple && heavyParts.any { inInventory(player, it) }) {
            val fall = Location((start.x + end.x) / 2, (start.y + end.y) / 2, 0)
            val animation = Animations.DORGESH_XBOW_SWING_FAIL_6068
            AgilityHandler.move(player, start, fall, animationCycles(animation), animation, recovery = start) {
                sendMessage(player, "The weight of the part pulls you off the grapple!")
                course.destroy(player, heavyParts)
                impact(player, 10)
            }
            return true
        }
        val message = when (obstacle.id) {
            Scenery.CABLE_22569 -> "You balance carefully on the cable..."
            Scenery.CABLE_22572 -> "You grab the cable and swing across."
            Scenery.LADDER_22564 -> "You swing hand over hand along the ladder."
            Scenery.JUTTING_WALL_22552 -> "You edge past the jutting wall."
            Scenery.TUNNEL_22557 -> "You squeeze through the narrow tunnel."
            else -> "You fire your grapple at the pylon and swing across."
        }
        sendMessage(player, message)
        val cycles = when (obstacle.id) {
            Scenery.CABLE_22569, Scenery.LADDER_22564, Scenery.TUNNEL_22557, Scenery.JUTTING_WALL_22552 ->
                core.tools.ticksToCycles(start.getDistance(end).toInt())
            else -> animationCycles(obstacle.animation)
        }
        AgilityHandler.move(player, start, end, cycles, obstacle.animation, recovery = start) {
            if (obstacle.id == Scenery.TUNNEL_22557) course.destroy(player, delicateParts)
            rewardXP(player, Skills.AGILITY, obstacle.xp)
            if (grapple) {
                rewardXP(player, Skills.RANGE, obstacle.xp)
                AgilityHandler.checkGrappleBreak(player)
            }
            course.advance(player, obstacle, forward, if (grapple) pylons else obstacles)
        }
        return true
    }

    private fun destroy(player: Player, parts: List<Int>) {
        for (part in parts) {
            if (inInventory(player, part) && removeItem(player, part)) {
                sendMessage(player, "The ${getItemName(part)} breaks.")
                if (carried == part) reset()
            }
        }
    }

    private fun advance(player: Player, obstacle: Crossing, forward: Boolean, route: List<Crossing>) {
        if (heavy == 0) return
        val returning = nextObstacle == 2
        val index = if (returning) route.lastIndex - crossed else crossed
        if ((nextObstacle != 0 && !returning) || forward == returning ||
            (returning && !inInventory(player, carried)) ||
            (activeRoute != null && activeRoute !== route) || route.getOrNull(index) !== obstacle) {
            reset()
            return
        }
        activeRoute = route
        if (++crossed != route.size) return
        if (returning && (carried == delicate) != (route === pylons)) {
            reset()
            return
        }
        if (!returning) outboundGrapple = route === pylons
        flag(if (returning) 2 else 0)
        if (returning) sendMessage(player, "Take the part downstairs to Turgall.")
        else sendMessage(player, "Use your spanner on the boiler for a ${getItemName(heavy)} or the console for a ${getItemName(delicate)}.")
        crossed = 0
        activeRoute = null
    }

    override fun onLapComplete(player: Player) {
        val grapples = listOf(outboundGrapple, carried == delicate).count { it }
        if (grapples > 0) rewardXP(player, Skills.RANGE, 571.0 * grapples)
        if (grapples < 2) rewardXP(player, Skills.AGILITY, 1028.5 * (2 - grapples))
        reset()
    }

    private class Crossing(
        val id: Int, val animation: Int, val xp: Double, val from: Location, val to: Location,
        vararg val anchors: Location,
    ) {
        fun near(location: Location) = if (location.getDistance(from) <= location.getDistance(to)) from else to
    }

    companion object {
        private val heavyParts = listOf(Items.COG_10983, Items.LEVER_10991, Items.POWERBOX_10993)
        private val delicateParts = listOf(Items.FUSE_10985, Items.METER_10987, Items.CAPACITOR_10989)

        private fun canTrain(player: Player): Boolean {
            when {
                !hasRequirement(player, Quests.DEATH_TO_THE_DORGESHUUN.questName) -> return false
                getDynLevel(player, Skills.AGILITY) < 80 -> sendMessage(player, "You need level 80 Agility to train here.")
                LightSources.getActiveLightSource(player) == null -> sendMessage(player, "You need a lit light source.")
                else -> return true
            }
            return false
        }

        private fun tile(x: Int, y: Int) = Location(x, y, 3)

        private val obstacles = listOf(
            Crossing(Scenery.CABLE_22569, Animations.TIGHTROPE_BALANCE_WALK_UPDATE_LOOP_4327, 25.0,
                tile(2721, 5240), tile(2721, 5231), tile(2721, 5240), tile(2721, 5231)),
            Crossing(Scenery.CABLE_22572, Animations.HUMAN_ROPESWING_LONG_751, 22.0,
                tile(2728, 5229), tile(2733, 5229), tile(2729, 5228), tile(2729, 5229)),
            Crossing(Scenery.LADDER_22564, Animations.HUMAN_MONKEYBARS_WALK_744, 25.0,
                tile(2740, 5225), tile(2740, 5214), tile(2740, 5224), tile(2740, 5215)),
            Crossing(Scenery.CABLE_22572, Animations.HUMAN_ROPESWING_LONG_751, 22.0,
                tile(2732, 5215), tile(2727, 5215), tile(2728, 5215), tile(2728, 5216)),
            Crossing(Scenery.JUTTING_WALL_22552, Animations.PLAYER_SHORTCUT_SHIMMY_ACROSS_483, 7.0,
                tile(2721, 5215), tile(2721, 5213), tile(2721, 5214)),
            Crossing(Scenery.TUNNEL_22557, Animations.HUMAN_CRAWLING_844, 8.0,
                tile(2721, 5209), tile(2721, 5205), tile(2721, 5206)),
            Crossing(Scenery.CABLE_22569, Animations.TIGHTROPE_BALANCE_WALK_UPDATE_LOOP_4327, 25.0,
                tile(2720, 5204), tile(2720, 5195), tile(2720, 5204), tile(2720, 5195)),
            Crossing(Scenery.LADDER_22564, Animations.HUMAN_MONKEYBARS_WALK_744, 25.0,
                tile(2718, 5192), tile(2707, 5192), tile(2717, 5192), tile(2708, 5192)),
        )
        private val pylons = listOf(
            Crossing(Scenery.PYLON_22664, Animations.DORGESH_XBOW_SWING_6067, 18.0,
                tile(2719, 5242), tile(2709, 5242), tile(2710, 5242)),
            Crossing(Scenery.PYLON_22664, Animations.DORGESH_XBOW_SWING_6067, 18.0,
                tile(2704, 5233), tile(2704, 5223), tile(2704, 5224)),
            Crossing(Scenery.PYLON_22664, Animations.DORGESH_XBOW_SWING_6067, 18.0,
                tile(2703, 5221), tile(2703, 5211), tile(2703, 5212)),
        )
        private val crossings = obstacles + pylons
    }
}
