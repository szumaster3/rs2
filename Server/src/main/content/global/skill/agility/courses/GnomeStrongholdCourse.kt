package content.global.skill.agility.courses

import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import core.api.animationCycles
import core.api.playAudio
import core.api.rewardXP
import core.api.sendMessage
import core.cache.def.impl.SceneryDefinition
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.NPCs
import shared.consts.Scenery as Locs
import shared.consts.Sounds

/**
 * @author Woah
 */
@Initializable
class GnomeStrongholdCourse
@JvmOverloads constructor(player: Player? = null) : AgilityCourse(player, 7, 39.0) {

    override fun handle(player: Player, node: Node, option: String): Boolean {
        getCourse(player)
        val scenery = node as Scenery
        when (scenery.id) {
            Locs.LOG_BALANCE_2295 -> {
                TRAINERS[0]?.sendChat("Okay get over that log, quick quick!")
                sendMessage(player, "You walk carefully across the slippery log...")
                AgilityHandler.walk(player, 0, Location.create(2474, 3436, 0), Location.create(2474, 3429, 0), Animation.create(Animations.GOLEM_READY_155), 7.5, "...You make it safely to the other side.")
                return true
            }

            Locs.OBSTACLE_NET_2285 -> {
                TRAINERS[1]?.sendChat("Move it, move it, move it!")
                sendMessage(player, "You climb the netting...")
                AgilityHandler.climb(player, 1, Animation.create(Animations.HUMAN_REACHFORLADDER_828), node.location.transform(0, -1, 1), 7.5, null)
                return true
            }

            Locs.TREE_BRANCH_35970 -> {
                TRAINERS[2]?.sendChat("That's it - straight up.")
                playAudio(player, Sounds.TREE_CLIMBING_1705)
                sendMessage(player, "You climb the tree..")
                AgilityHandler.climb(player, 2, Animation.create(Animations.HUMAN_REACHFORLADDER_828), Location.create(2473, 3420, 2), 5.0, "...To the platform above.")
                return true
            }

            Locs.BALANCING_ROPE_2312 -> {
                TRAINERS[3]?.sendChat("Come on scaredy cat, get across that rope!")
                sendMessage(player, "You carefully cross the tightrope.")
                AgilityHandler.walk(player, 3, Location.create(2477, 3420, 2), Location.create(2483, 3420, 2), Animation.create(Animations.GOLEM_READY_155), 7.5, null)
                return true
            }

            Locs.BALANCING_ROPE_4059 -> {
                sendMessage(player, "You can't do that from here.")
                return true
            }

            Locs.TREE_BRANCH_2314, Locs.TREE_BRANCH_2315 -> {
                sendMessage(player, "You climb down the tree..")
                AgilityHandler.climb(player, 4, Animation.create(Animations.HUMAN_REACHFORLADDER_828), Location.create(2487, 3420, 0), 5.0, "You land on the ground.")
                return true
            }

            Locs.OBSTACLE_NET_2286 -> {
                TRAINERS[4]?.sendChat("My Granny can move faster than you.")
                player.faceLocation(player.location.transform(0, 2, 0))
                sendMessage(player, "You climb the netting...")
                AgilityHandler.climb(player, 5, Animation.create(Animations.HUMAN_REACHFORLADDER_828), player.location.transform(0, 2, 0), 7.5, null)
                return true
            }

            Locs.OBSTACLE_PIPE_43543, Locs.OBSTACLE_PIPE_43544 -> {
                val index = if (node.id == Locs.OBSTACLE_PIPE_43544) 0 else 1
                val x = node.location.x
                if (node.location.y == 3435) {
                    sendMessage(player, "You can't do that from here.")
                    return true
                }
                if (USED_PIPES[index] > GameWorld.ticks) {
                    sendMessage(player, "The pipe is being used.")
                    return true
                }
                USED_PIPES[index] = GameWorld.ticks + 10

                val start = Location(x, 3430, 0)
                val inside = Location(x, 3433, 0)
                val exit = Location(x, 3435, 0)
                val end = Location(x, 3437, 0)
                AgilityHandler.move(player, start, inside, 120, Animations.HUMAN_DOUBLEPIPESQUEEZE_10580, 30, recovery = start) {
                    AgilityHandler.move(player, inside, exit, 60, Animations.HUMAN_CRAWLING_844, recovery = start) {
                        val animation = Animations.HUMAN_PIPEUNSQUEEZE_10579
                        AgilityHandler.move(player, exit, end, animationCycles(animation), animation, recovery = start) {
                            rewardXP(player, Skills.AGILITY, 7.5)
                            getCourse(player).flag(6)
                        }
                    }
                }
                return true
            }
        }
        return false
    }

    override fun getDestination(node: Node, n: Node): Location? {
        when (n.id) {
            Locs.LOG_BALANCE_2295 -> return Location.create(2474, 3436, 0)
            Locs.OBSTACLE_NET_2286 -> {
                val x = node.location.x.coerceIn(n.location.x, n.location.x + 1)
                return Location(x, n.location.y - 1, 0)
            }

            Locs.OBSTACLE_PIPE_43543, Locs.OBSTACLE_PIPE_43544 -> if (n.getLocation().y == 3431) {
                return n.getLocation().transform(0, -1, 0)
            }
        }
        return null
    }

    override fun configure() {
        TRAINERS[0] = NPC.create(NPCs.GNOMETRAINER_162, Location.create(2473, 3438, 0))
        TRAINERS[1] = NPC.create(NPCs.GNOMETRAINER_162, Location.create(2478, 3426, 0))
        TRAINERS[2] = NPC.create(NPCs.GNOMETRAINER_162, Location.create(2474, 3422, 1))
        TRAINERS[3] = NPC.create(NPCs.GNOMETRAINER_162, Location.create(2472, 3419, 2))
        TRAINERS[4] = NPC.create(NPCs.GNOMETRAINER_162, Location.create(2489, 3425, 0))

        for (npc in TRAINERS) {
            npc!!.init()
            npc.walkRadius = 3
        }

        SceneryDefinition.forId(Locs.LOG_BALANCE_2295).handlers["option:walk-across"] = this
        SceneryDefinition.forId(Locs.OBSTACLE_NET_2285).handlers["option:climb-over"] = this
        SceneryDefinition.forId(Locs.TREE_BRANCH_35970).handlers["option:climb"] = this
        SceneryDefinition.forId(Locs.BALANCING_ROPE_2312).handlers["option:walk-on"] = this
        SceneryDefinition.forId(Locs.BALANCING_ROPE_4059).handlers["option:walk-on"] = this
        SceneryDefinition.forId(Locs.TREE_BRANCH_2314).handlers["option:climb-down"] = this
        SceneryDefinition.forId(Locs.TREE_BRANCH_2315).handlers["option:climb-down"] = this
        SceneryDefinition.forId(Locs.OBSTACLE_NET_2286).handlers["option:climb-over"] = this
        SceneryDefinition.forId(Locs.OBSTACLE_PIPE_43544).handlers["option:squeeze-through"] = this
        SceneryDefinition.forId(Locs.OBSTACLE_PIPE_43543).handlers["option:squeeze-through"] = this
    }

    override fun createInstance(player: Player): AgilityCourse = GnomeStrongholdCourse(player)

    companion object {
        private val USED_PIPES = IntArray(2)
        private val TRAINERS = arrayOfNulls<NPC>(5)
    }

}
