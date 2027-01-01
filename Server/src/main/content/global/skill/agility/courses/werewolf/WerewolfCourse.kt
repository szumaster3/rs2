package content.global.skill.agility.courses.werewolf

import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.dialogue.Chathead
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.tools.RandomFunction
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery as Objects

@Initializable
class WerewolfCourse : AgilityCourse {

    constructor() : super(null, 11, 0.0)
    constructor(player: Player?) : super(player, 11, 0.0)

    override fun createInstance(player: Player): AgilityCourse = WerewolfCourse(player)

    override fun handle(p: Player, node: Node, option: String): Boolean {
        if (!checkRequirements(p)) return true
        getCourse(p)
        val scenery = node as? Scenery ?: return false
        return when (scenery.id) {
            Objects.STEPPING_STONE_35996 -> steppingStoneObstacle(p, scenery)
            Objects.HURDLE_5133, Objects.HURDLE_5134, Objects.HURDLE_5135 -> jumpHurdleObstacle(p, scenery)
            Objects.PIPE_5152 -> squeezeThroughPipeObstacle(p, scenery)
            Objects.SKULL_SLOPE_5136 -> climbSkullSlopeObstacle(p, scenery)
            Objects.ZIP_LINE_5139, Objects.ZIP_LINE_5140, Objects.ZIP_LINE_5141 -> zipLineObstacle(p, scenery)
            else -> false
        }
    }

    private fun checkRequirements(p: Player, level: Int = 60): Boolean {
        if (getDynLevel(p, Skills.AGILITY) < level) {
            sendMessage(p, "You need an Agility level of $level to do this.")
            return false
        }
        if (!anyInEquipment(p, Items.RING_OF_CHAROS_4202, Items.RING_OF_CHAROS_A_6465)) {
            sendNPCDialogue(p, NPCs.WEREWOLF_TRAINER_2_1663, "Grrr - you don't belong in here, human!", Chathead.WEREWOLF_ANGRY)
            return false
        }
        return true
    }

    /**
     * Handles steeping stone obstacle.
     */
    private fun steppingStoneObstacle(p: Player, scenery: Scenery): Boolean {
        val loc = p.location
        val index = steppingPath.indexOf(p.location)

        if (index == -1 || loc.y >= 9882) {
            sendMessage(p, "You can't do that from here.")
            return true
        }

        if (index == steppingPath.lastIndex || steppingPath[index + 1] != scenery.location) {
            return true
        }

        val next = steppingPath[index + 1]

        if (index == 0) {
            if (!inInventory(p, Items.STICK_4179)) {
                produceGroundItem(p, Items.STICK_4179, 1, Location.getRandomLocation(stickLocation, 2, true))
            }
            findLocalNPC(p, NPCs.AGILITY_BOSS_1661)?.let {
                face(it, p, 3)
                it.sendChat("FETCH!!!!!")
                animate(it, Animations.WEREWOLF_UPDATE_ATTACK_6536)
            }
        }
        lock(p, 3)
        GameWorld.Pulser.submit(object : Pulse(1, p) {
            override fun pulse(): Boolean {
                if (!AgilityHandler.alive(p) || p.location != loc) return true
                AgilityHandler.forceWalk(p, index, p.location, next, Animation.create(Animations.HUMAN_JUMP_STONES_1604), 20, 10.0, null)
                return true
            }
        })
        return true
    }

    /**
     * Handles jump hurdle obstacle
     */
    private fun jumpHurdleObstacle(p: Player, scenery: Scenery): Boolean {
        val loc = p.location
        if (loc.y >= scenery.location.y) return true
        val index = when (scenery.location.y) {
            9893 -> 5
            9896 -> 6
            9899 -> 7
            else -> return false
        }
        sendMessage(p, "You leap over the hurdle.")
        AgilityHandler.forceWalk(p, index, loc, loc.transform(Direction.NORTH, 2), Animation.create(Animations.HUMAN_JUMP_HURDLE_1603), 10, 20.0, null)
        runTask(p, 2) { p.faceLocation(loc.transform(Direction.SOUTH)) }
        return true
    }

    /**
     * Handles squeeze through pipe obstacle.
     */
    private fun squeezeThroughPipeObstacle(p: Player, scenery: Scenery): Boolean {
        val loc = p.location
        if (loc.y >= scenery.location.y || scenery.location.y != 9905) {
            sendMessage(p, "You can't do that from here.")
            return false
        }

        sendMessage(p, "You squeeze into the pipe...")
        val middle = loc.transform(Direction.NORTH, 3)
        val exit = middle.transform(Direction.NORTH)
        AgilityHandler.move(p, loc, middle, 120, Animations.HUMAN_DOUBLEPIPESQUEEZE_10580, 30) {
            AgilityHandler.move(p, middle, exit, 60, Animations.HUMAN_CRAWLING_844) {
                val animation = Animations.HUMAN_PIPEUNSQUEEZE_10579
                AgilityHandler.move(p, exit, loc.transform(Direction.NORTH, 5), animationCycles(animation), animation) {
                    rewardXP(p, Skills.AGILITY, 15.0)
                    getCourse(p).flag(8)
                    if (!inInventory(p, Items.STICK_4179)) sendMessage(p, "Remember to fetch the stick before you climb the skull slope.")
                }
            }
        }
        return true
    }

    /**
     * Handles skull slope obstacle
     */
    private fun climbSkullSlopeObstacle(p: Player, scenery: Scenery): Boolean {
        val loc = p.location
        if (loc.x == 3530) {
            sendMessage(p, "You can't do that from here.")
            return false
        }
        lock(p, 3)
        GameWorld.Pulser.submit(object : Pulse(1, p) {
            override fun pulse(): Boolean {
                if (!AgilityHandler.alive(p) || p.location != loc) return true
                AgilityHandler.forceWalk(p, 9, loc, loc.transform(Direction.WEST, 3), Animation.create(Animations.HUMAN_CLIMBING_DOWN_740), 15, 25.0, null)
                p.animate(Animation(-1), 2)
                return true
            }
        })
        return true
    }

    /**
     * Handles zip line obstacle
     */
    private fun zipLineObstacle(p: Player, scenery: Scenery): Boolean {
        val loc = p.location
        val helmet = getItemFromEquipment(p, EquipmentSlot.HEAD)

        val randomMessage = messages.random()
        if (helmet != null) {
            sendNPCDialogue(p, NPCs.WEREWOLF_TRAINER_STICK_1664, randomMessage)
            return true
        }

        if (!finishedMoving(p))
            return false

        val level = getDynLevel(p, Skills.AGILITY).coerceIn(1, 99)
        val weight = p.settings.weight
        // Weight scaling and partial XP follow Deathslide.kt. Only the safe level is documented.
        val chance = RandomFunction.getSkillSuccessChance(0.0, 320.0, level) * (80.0 - weight) / 100.0
        val failed = level < 93 && !(level >= 80 && weight <= 2.0) && RandomFunction.random(0.0, 100.0) >= chance
        val (y, xp) = when {
            !failed -> 9874 to 200.0
            chance <= 20.0 -> 9890 to 140.0
            chance <= 40.0 -> 9885 to 160.0
            else -> 9880 to 180.0
        }
        lock(p, 16)
        face(p, loc.transform(Direction.SOUTH))
        animate(p, Animations.ZIPLINE_BITE_1601)
        replaceScenery(scenery, Objects.ZIP_LINE_5142, 6)
        sendMessage(p, "You bravely cling on to the death slide by your teeth.")

        GameWorld.Pulser.submit(object : Pulse(1, p) {
            override fun pulse(): Boolean {
                if (!AgilityHandler.alive(p) || p.location != loc) return true
                sendChat(p, "WAAAAAARRRGGGHHHH!!!!!!", 4)
                val end = Location(3528, y, 0)
                AgilityHandler.move(p, loc, end, ticksToCycles(ceil(loc.getDistance(end) / 3.0).toInt()), Animations.ZIPLINE_SLIDE_1602) {
                    if (failed) {
                        val landing = Location(listOf(3526, 3530).random(), y - 2, 0)
                        AgilityHandler.fail(p, 2, landing, Animation(Animations.HUMAN_FALLING_END_767), (1..40).random(), ".. only to fall from a great height!")
                    } else {
                        sendMessage(p, "... and land safely on your feet.")
                    }
                    rewardXP(p, Skills.AGILITY, xp)
                    getCourse(p).flag(10, failed)
                    if (inInventory(p, Items.STICK_4179)) sendMessage(p, "Give the stick to the trainer at the bottom of the slide.")
                }
                return true
            }
        })
        return true
    }

    override fun configure() {
        SceneryDefinition.forId(Objects.STEPPING_STONE_35996).handlers["option:jump-to"] = this
        intArrayOf(Objects.HURDLE_5133, Objects.HURDLE_5134, Objects.HURDLE_5135).forEach { SceneryDefinition.forId(it).handlers["option:jump"] = this }
        SceneryDefinition.forId(Objects.PIPE_5152).handlers["option:squeeze-through"] = this
        SceneryDefinition.forId(Objects.SKULL_SLOPE_5136).handlers["option:climb-up"] = this
        intArrayOf(Objects.ZIP_LINE_5139, Objects.ZIP_LINE_5140, Objects.ZIP_LINE_5141).forEach { SceneryDefinition.forId(it).handlers["option:teeth-grip"] = this }
    }

    override fun getDestination(node: Node, n: Node): Location?
    {
        return when (n.id)
        {
            Objects.PIPE_5152 -> n.location.transform(0, -1, 0)
            Objects.ZIP_LINE_5139 -> Location.create(3528, 9910, 0)
            Objects.STEPPING_STONE_35996 -> steppingPath.getOrNull(steppingPath.indexOf(n.location) - 1) ?: node.location
            else -> super.getDestination(node, n)
        }
    }

    companion object {
        private val stickLocation = Location.create(3542, 9912, 0)
        val messages = listOf(
            "That headgear won't help you here, human! Take it off!",
            "You need to take your headgear off before you try the Deathslide, otherwise you won't be able to get a good enough grip with your teeth."
        )
        private val steppingPath = listOf(
            Location.create(3538, 9873, 0),
            Location.create(3538, 9875, 0),
            Location.create(3538, 9877, 0),
            Location.create(3540, 9877, 0),
            Location.create(3540, 9879, 0),
            Location.create(3540, 9881, 0)
        )
    }
}
