package content.global.skill.agility.courses.barbarian

import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import content.region.fremennik.diary.FremennikAchievementDiary
import content.region.kandarin.miniquest.barcrawl.BarcrawlManager
import core.api.*
import core.cache.def.impl.ItemDefinition
import core.cache.def.impl.NPCDefinition
import core.cache.def.impl.SceneryDefinition
import core.game.global.action.ClimbActionHandler
import core.game.global.action.DoorActionHandler
import core.game.node.Node
import core.game.node.entity.combat.ImpactHandler.HitsplatType
import core.game.node.entity.player.Player
import core.game.diary.DiaryLevel
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds
import shared.consts.Scenery as Objects

/**
 * Handles the Barbarian Outpost Agility Course.
 * @author Woah
 * @author Woah (original BarbarianOutpostCourse.BarbarianGuardDialogue)
 */
@Initializable
class BarbarianOutpostCourse(player: Player? = null) : AgilityCourse(player, 6, 46.0) {

    companion object {
        /**
         * Represents the scorpions that damage the player.
         */
        private val SCORPIONS = listOf(
            NPCs.QUESTSCORPIONA_385,
            NPCs.QUESTSCORPIONB_386,
            NPCs.QUESTSCORPIONC_387
        )
    }

    override fun configure() {
        val sceneryHandlers = listOf(
            Objects.GATE_2115 to "option:open",
            Objects.GATE_2116 to "option:open",
            Objects.ROPE_SWING_43526 to "option:swing-on",
            Objects.LOG_BALANCE_43595 to "option:walk-across",
            Objects.ROPESWING_2282 to "option:swing-on",
            Objects.LOG_BALANCE_2294 to "option:walk-across",
            Objects.OBSTACLE_NET_20211 to "option:climb-over",
            Objects.BALANCING_LEDGE_2302 to "option:walk-across",
            Objects.CRUMBLING_WALL_1948 to "option:climb-over"
        )
        sceneryHandlers.forEach { (id, option) -> SceneryDefinition.forId(id).handlers[option] = this }
        ItemDefinition.forId(Items.BARCRAWL_CARD_455).handlers["option:read"] = this
        SCORPIONS.forEach { NPCDefinition.forId(it).handlers["option:pick-up"] = this }
    }

    override fun createInstance(player: Player): AgilityCourse = BarbarianOutpostCourse(player)

    override fun onLapComplete(player: Player) {
        finishDiaryTask(
            player, DiaryType.FREMENNIK, DiaryType.FREMENNIK.levelIndex(DiaryLevel.HARD),
            FremennikAchievementDiary.Companion.HardTasks.COMPLETE_BARBARIAN_OUTPOST_AGILITY_COURSE
        )
    }

    /**
     * Handles player interaction with course objects.
     */
    override fun handle(player: Player, node: Node, option: String): Boolean {
        if (node is Scenery && node.id != Objects.GATE_2115 && node.id != Objects.GATE_2116) {
            if (getDynLevel(player, Skills.AGILITY) < 35) {
                sendMessage(player, "You need an Agility level of 35 to use this course.")
                return true
            }
            getCourse(player)
        }
        return when (node.id) {
            Objects.GATE_2115, Objects.GATE_2116 -> { handleGate(player, node as Scenery); true }
            Objects.ROPESWING_2282, Objects.ROPE_SWING_43526 -> { handleRopeSwing(player, node as Scenery); true }
            Objects.LOG_BALANCE_2294, Objects.LOG_BALANCE_43595 -> { handleLogBalance(player); true }
            Objects.BALANCING_LEDGE_2302 -> { handleLedgeBalance(player); true }
            Objects.OBSTACLE_NET_20211 -> { handleObstacleNet(player, node as Scenery); true }
            Objects.CRUMBLING_WALL_1948 -> { handleCrumblingWall(player, node as Scenery); true }
            Items.BARCRAWL_CARD_455 -> { BarcrawlManager.getInstance(player).read(); true }
            in SCORPIONS -> { impactScorpion(player); true }
            else -> false
        }
    }

    override fun getDestination(node: Node, n: Node): Location? = when (n.id) {
        Objects.ROPE_SWING_43526 -> Location(n.location.x, 3554, 0)
        Objects.LOG_BALANCE_43595 -> Location(2551, 3546, 0)
        else -> null
    }

    private fun handleGate(player: Player, gate: Scenery) {
        val barCrawl = BarcrawlManager.getInstance(player)
        if (!barCrawl.isFinished || barCrawl.isStarted()) {
            player.dialogueInterpreter.open(NPCs.BARBGUARD1_384)
        } else {
            DoorActionHandler.handleAutowalkDoor(player, gate)
        }
    }

    private fun handleObstacleNet(player: Player, net: Scenery) {
        if (player.location.x < net.location.x) return
        AgilityHandler.climb(player, 2, ClimbActionHandler.CLIMB_UP, player.location.transform(-2, 0, 1), 8.0, "You climb the netting...")
    }

    private fun handleCrumblingWall(player: Player, wall: Scenery) {
        if (player.location.x > wall.location.x) {
            sendMessage(player, "You cannot climb from this side.")
            return
        }
        val flag = when (wall.location) {
            Location(2537, 3553, 0) -> 4
            Location(2542, 3553, 0) -> 5
            else -> return
        }
        sendMessage(player, "You climb the low wall...")
        AgilityHandler.forceWalk(player, flag, wall.location.transform(-2, 0, 0), wall.location.transform(2, 0, 0), Animation.create(Animations.HUMAN_WALK_STYLE_839), 10, 6.75, null)
    }

    private fun impactScorpion(player: Player) {
        sendMessage(player, "The scorpion stings you!")
        impact(player, 3, HitsplatType.NORMAL)
    }

    private fun handleRopeSwing(player: Player, scenery: Scenery) {
        if (player.location.y < 3554) {
            sendMessage(player, "You cannot do that from here.")
            return
        }
        if (!AgilityHandler.useRope(scenery.location)) {
            sendMessage(player, "The rope is being used.")
            return
        }
        animateScenery(player, scenery, Animations.ROPESWING_LONG_497, true)
        playAudio(player, Sounds.SWING_ACROSS_2494, 1)
        if (AgilityHandler.hasFailed(player, 1, 0.1)) {
            AgilityHandler.fail(player, 0, Location(2549, 9951, 0), null, getHitAmount(player), "You slip and fall to the pit below.")
        } else {
            AgilityHandler.forceWalk(player, 0, player.location, Location(2551, 3549, 0),
                Animation.create(Animations.HUMAN_ROPESWING_LONG_751), 22, 22.0, "You skillfully swing across.")
        }
    }

    private fun handleLogBalance(player: Player) {
        sendMessage(player, "You walk carefully across the slippery log...")
        playAudio(player, Sounds.LOG_BALANCE_2470)
        val start = Location(2551, 3546, 0)
        if (AgilityHandler.hasFailed(player, 1, 0.5)) {
            sendMessage(player, "...You lose your footing and fall into the water.")
            AgilityHandler.walk(player, -1, start, Location(2545, 3546, 0), Animation.create(Animations.GOLEM_READY_155), 0.0, null)
            GameWorld.Pulser.submit(getSwimPulse(player))
        } else {
            AgilityHandler.forceWalk(player, 1, start, Location(2541, 3546, 0), Animation.create(Animations.GOLEM_READY_155),
                13, 13.7, "...You make it safely to the other side.")
        }
    }

    private fun handleLedgeBalance(player: Player) {
        sendMessage(player, "You put your foot on the ledge and try to edge across...")
        if (AgilityHandler.hasFailed(player, 1, 0.3)) {
            sendMessage(player, "You slip and fall to the pit below.")
            AgilityHandler.fail(player, 0, Location(2534, 3545, 0),
                Animation.create(Animations.HUMAN_SIDESTEP_FALL_760), getHitAmount(player), null)
        } else {
            AgilityHandler.forceWalk(player, 3, Location(2536, 3547, 1), Location(2532, 3547, 1),
                Animation.create(Animations.DUNGEON_ULTHVEN_AMBASSADOR_IDLE_EXTRA_157), 22, 22.0, "You skillfully edge across the gap.")
        }
    }

    private fun getSwimPulse(player: Player) = object : Pulse(1, player) {
        var counter = 0
        override fun pulse(): Boolean {
            if (!AgilityHandler.alive(player)) return true
            counter++
            when (counter) {
                6 -> {
                    if (player.location != Location(2545, 3546, 0)) return true
                    player.animate(Animation.create(Animations.HUMAN_WOBBLEANDFALL_R_771))
                    sendMessage(player, "...You lose your footing and fall into the water. Something in the water bites you.")
                }
                7 -> {
                    player.graphics(Graphics.create(shared.consts.Graphics.WATERSPLASH_1_68))
                    player.properties.teleportLocation = Location.create(2545, 3545, 0)
                    impact(player, getHitAmount(player), HitsplatType.NORMAL)
                }
                8 -> {
                    if (player.location != Location(2545, 3545, 0)) return true
                    AgilityHandler.walk(player, -1, player.location, Location.create(2545, 3542, 0), Animation.create(Animations.GOLEM_WALK_152), 0.0, null)
                    return true
                }
            }
            return false
        }
    }
}
