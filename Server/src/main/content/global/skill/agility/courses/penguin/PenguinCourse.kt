package content.global.skill.agility.courses.penguin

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
import shared.consts.NPCs
import shared.consts.Scenery as Locs

@Initializable
class PenguinCourse(player: Player? = null) : AgilityCourse(player, 14, 65.0) {
    override fun createInstance(player: Player): AgilityCourse = PenguinCourse(player)

    override fun configure() {
        SceneryDefinition.forId(Locs.STEPPING_STONE_21120).handlers["option:climb"] = this
        for (id in stones.keys) SceneryDefinition.forId(id).handlers["option:jump"] = this
        SceneryDefinition.forId(Locs.ICICLES_21134).handlers["option:tread-softly"] = this
        for (id in Locs.ICE_21148..Locs.ICE_21156) SceneryDefinition.forId(id).handlers["option:cross"] = this
        SceneryDefinition.forId(Locs.SNOW_JUMP_21142).handlers["option:jump"] = this
        SceneryDefinition.forId(Locs.SNOW_JUMP_21143).handlers["option:jump"] = this
        SceneryDefinition.forId(Locs.GATE_21172).handlers["option:open"] = this
    }

    override fun getDestination(node: Node, n: Node): Location? = when (n.id) {
        Locs.STEPPING_STONE_21120 -> if (n.location.y != 4057) null else if (node.location.z == 1) entry else water
        in stones -> node.location
        Locs.ICICLES_21134 -> n.location.transform(-1, 0, 0)
        in Locs.ICE_21148..Locs.ICE_21156 -> slope
        Locs.SNOW_JUMP_21142, Locs.SNOW_JUMP_21143 -> jumps[n.location]?.first
        Locs.GATE_21172 -> if (node.location.x >= n.location.x) n.location else n.location.transform(-1, 0, 0)
        else -> null
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val tile = node.location
        if (node.id == Locs.GATE_21172) {
            if (player.location.x >= tile.x) {
                val course = getCourse(player)
                val exit = tile.transform(-1, 0, 0)
                AgilityHandler.move(player, player.location, exit, animationCycles(Animations.PENG_GENTOO_WALK_5666), Animations.PENG_GENTOO_WALK_5666) {
                    if (course.nextObstacle == 13 && canTrain(player)) course.flag(13) else course.reset()
                }
            } else sendMessage(player, "This is the exit. Start the course at the diving platform.")
            return true
        }
        if (!canTrain(player)) return true
        val course = getCourse(player)
        fun cross(index: Int, end: Location, animation: Int) {
            AgilityHandler.move(player, player.location, end, animationCycles(animation), animation) {
                val xp = experience(index)
                if (xp > 0) rewardXP(player, Skills.AGILITY, xp)
                course.flag(index)
                if (index == 7) sendMessage(player, "You land safely on the last stone.")
            }
        }
        when (node.id) {
            Locs.STEPPING_STONE_21120 -> {
                if (tile.y != 4057 || player.location != water) return false
                sendMessage(player, "You haul yourself out of the water onto the platform.")
                cross(0, platform, Animations.PENG_JUMP_PLATFORM_5730)
            }
            in stones -> {
                val index = stones.keys.indexOf(node.id)
                val previous = if (index == 0) platform else stones.values.elementAt(index - 1)
                if (tile != stones[node.id] || player.location != previous) {
                    sendMessage(player, "That stone is too far away. Try the next one along.")
                    return true
                }
                if (index == 0) sendMessage(player, "You start hopping across the stepping stones.")
                cross(index + 1, tile, Animations.PENG_JUMP_5691)
            }
            Locs.ICICLES_21134 -> {
                val index = icicles.indexOfFirst { tile in it }
                if (index < 0 || player.location != tile.transform(-1, 0, 0)) return true
                sendMessage(player, "You tread softly under the icicles...")
                cross(8 + index, tile.transform(1, 0, 0), Animations.PENG_ICICLE_WALK_5701)
            }
            in Locs.ICE_21148..Locs.ICE_21156 -> {
                if (player.location != slope) return true
                val animation = Animations.PENG_SLIPPERY_WALK_5703
                sendMessage(player, "You pick your way up the slippery ice...")
                val bottom = Location(2665, 4068, 1)
                AgilityHandler.move(player, slope, bottom, animationCycles(animation) * (slope.y - bottom.y), animation) {
                    rewardXP(player, Skills.AGILITY, experience(12))
                    course.flag(12)
                    sendMessage(player, "You reach the top. The snow jumps lead back to the gate.")
                }
            }
            Locs.SNOW_JUMP_21142, Locs.SNOW_JUMP_21143 -> {
                val (start, end) = jumps[tile] ?: return false
                if (player.location != start) return true
                val animation = if (node.id == Locs.SNOW_JUMP_21143) Animations.PENG_JUMP_A_5708 else Animations.PENG_JUMP_B_5709
                sendMessage(player, "You slide down the ramp and leap into the air!")
                AgilityHandler.move(player, start, end, animationCycles(animation), animation, recovery = start) {}
            }
            else -> return false
        }
        return true
    }

    override fun onLapComplete(player: Player) {
        sendMessage(player, "You've completed the penguin agility course!")
    }

    companion object {
        private val jumps = mapOf(
            Location(2662, 4064, 1) to (Location(2663, 4067, 1) to Location(2663, 4063, 1)),
            Location(2661, 4057, 1) to (Location(2662, 4059, 1) to Location(2662, 4056, 1)),
            Location(2656, 4043, 1) to (Location(2657, 4046, 1) to Location(2657, 4042, 1)),
        )

        internal fun experience(index: Int) = when (index) {
            0 -> 55.0
            7 -> 80.0
            in 8..11 -> 40.0
            12 -> 180.0
            else -> 0.0
        }

        internal val entry = Location(2636, 4054, 1)
        internal val water = Location(2630, 4056, 0)
        internal val platform = Location(2630, 4057, 1)
        internal val slope = Location(2665, 4078, 1)
        internal val stones = linkedMapOf(
            Locs.STEPPING_STONE_21126 to Location(2631, 4057, 1),
            Locs.STEPPING_STONE_21128 to Location(2631, 4059, 1),
            Locs.STEPPING_STONE_21129 to Location(2633, 4059, 1),
            Locs.STEPPING_STONE_21130 to Location(2635, 4059, 1),
            Locs.STEPPING_STONE_21131 to Location(2635, 4061, 1),
            Locs.STEPPING_STONE_21132 to Location(2635, 4063, 1),
            Locs.STEPPING_STONE_21133 to Location(2635, 4065, 1)
        )
        internal val icicles = listOf(
            setOf(Location(2644, 4083, 1), Location(2644, 4084, 1)),
            setOf(Location(2652, 4079, 1), Location(2652, 4080, 1)),
            setOf(Location(2658, 4082, 1), Location(2658, 4083, 1)),
            setOf(Location(2662, 4082, 1), Location(2662, 4083, 1))
        )

        internal fun canTrain(player: Player): Boolean {
            if (getDynLevel(player, Skills.AGILITY) < 30) {
                sendMessage(player, "You need an Agility level of 30 to use this course.")
                return false
            }
            if (player.appearance.npcId != NPCs.PENG_SUIT_NPC_5446) {
                sendMessage(player, "You need to be wearing your penguin suit.")
                return false
            }
            return hasRequirement(player, Quests.COLD_WAR.questName)
        }
    }
}
