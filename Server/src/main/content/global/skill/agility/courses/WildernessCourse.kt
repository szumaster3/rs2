package content.global.skill.agility.courses

import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.global.action.DoorActionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Scenery as Locs

/**
 * @author Woah
 */
@Initializable
class WildernessCourse : AgilityCourse {

    constructor() : super(null, 5, 499.0)

    constructor(player: Player?) : super(player, 5, 499.0)


    override fun handle(player: Player, node: Node, option: String): Boolean {
        getCourse(player)
        val scenery = node as Scenery

        when (scenery.id) {
            Locs.DOOR_2309 -> handleEntrance(player, scenery)
            Locs.GATE_2307, Locs.GATE_2308 -> {
                DoorActionHandler.handleAutowalkDoor(player, scenery)
                handleEntranceObstacle(player, scenery)
            }

            Locs.OBSTACLE_PIPE_2288 -> handlePipe(player, scenery)
            Locs.ROPESWING_2283 -> handleRopeSwing(player, scenery)
            Locs.STEPPING_STONE_37704 -> handleSteppingStones(player, scenery)
            Locs.LOG_BALANCE_2297 -> handleLogBalance(player, scenery)
            Locs.ROCKS_2328 -> handleRockClimb(player, scenery)
        }
        return true
    }

    private fun handleEntrance(player: Player, scenery: Scenery) {
        if (player.location.y > 3916 || player.skills.getLevel(Skills.AGILITY) >= 52) {
            DoorActionHandler.handleAutowalkDoor(player, scenery)
            if (player.location.y <= 3916) {
                handleEntranceObstacle(player, scenery)
            }
        } else {
            sendDialogue(player, "You need an Agility level of at least 52 to enter.")
        }
    }

    private fun handleEntranceObstacle(player: Player, scenery: Scenery) {
        GameWorld.Pulser.submit(
            object : Pulse(1, player) {
                var counter = 0
                val fail = AgilityHandler.hasFailed(player, 1, 0.3)

                override fun pulse(): Boolean {
                    if (!AgilityHandler.alive(player)) return true
                    when (++counter) {
                        2 -> {
                            val end =
                                if (fail) {
                                    Location.create(2998, 3924, 0)
                                } else if (scenery.id != Locs.DOOR_2309) {
                                    Location.create(
                                        2998,
                                        3917,
                                        0,
                                    )
                                } else {
                                    Location.create(2998, 3930, 0)
                                }
                            val start = if (scenery.id != Locs.DOOR_2309) player.location else Location.create(2998, 3917, 0)
                            sendMessage(player, "You go through the gate and try to edge over the ridge...")
                            AgilityHandler.walk(
                                player,
                                -1,
                                start,
                                end,
                                Animation.create(Animations.GOLEM_READY_155),
                                if (fail) 0.0 else 15.00,
                                if (fail) "You lose your footing and fall into the wolf pit." else "You skillfully balance across the ridge...",
                            )
                        }

                        9 -> {
                            if (fail) {
                                AgilityHandler.fail(
                                    player,
                                    0,
                                    player.location.transform(if (scenery.id != Locs.DOOR_2309) -2 else 2, 0, 0),
                                    Animation.create(Animations.HUMAN_WOBBLEANDFALL_R_771),
                                    getHitAmount(player),
                                    null,
                                )
                            }
                            return fail
                        }

                        15 -> player.lock(3)
                        16 -> {
                            val doorLoc =
                                if (scenery.id != Locs.DOOR_2309) {
                                    Location(2998, 3917, 0)
                                } else {
                                    Location(2998, 3931, 0)
                                }
                            RegionManager.getObject(doorLoc)?.let { DoorActionHandler.handleAutowalkDoor(player, it) }
                            return true
                        }
                    }
                    return false
                }
            },
        )
    }

    private fun handlePipe(player: Player, scenery: Scenery) {
        if (scenery.location.y == 3948) {
            sendMessage(player, "You can't do that from here.")
            return
        }
        if (getDynLevel(player, Skills.AGILITY) < 49) {
            sendDialogue(player, "You need an Agility level of at least 49 to do this.")
            return
        }
        val start = Location(3004, 3937, 0)
        val inside = Location(3004, 3940, 0)
        val exit = Location(3004, 3948, 0)
        AgilityHandler.move(player, start, inside, 120, Animations.HUMAN_DOUBLEPIPESQUEEZE_10580, 30, recovery = start) {
            AgilityHandler.move(player, inside, exit, 60, Animations.HUMAN_CRAWLING_844, recovery = start) {
                AgilityHandler.move(player, exit, Location(3004, 3950, 0), 90, Animations.HUMAN_PIPEUNSQUEEZE_10579, recovery = start) {
                    rewardXP(player, Skills.AGILITY, 12.5)
                    getCourse(player).flag(0)
                }
            }
        }
    }

    private fun handleRopeSwing(player: Player, scenery: Scenery) {
        if (player.location.y != 3953) {
            sendMessage(player, "You cannot do that from here.")
            return
        }
        if (!AgilityHandler.useRope(scenery.location)) {
            sendMessage(player, "The rope is being used.")
            return
        }
        if (AgilityHandler.hasFailed(player, 1, 0.1)) {
            AgilityHandler.fail(
                player,
                0,
                Location.create(3005, 10357, 0),
                null,
                getHitAmount(player),
                "You slip and fall to the pit below.",
            )
            return
        }
        player.packetDispatch.sendSceneryAnimation(scenery, Animation.create(Animations.ROPESWING_LONG_497), true)
        AgilityHandler.forceWalk(
            player,
            1,
            player.location,
            Location.create(3005, 3958, 0),
            Animation.create(Animations.HUMAN_ROPESWING_LONG_751),
            50,
            20.0,
            "You skillfully swing across.",
            1,
        )
    }

    private fun handleSteppingStones(player: Player, scenery: Scenery) {
        val fail = AgilityHandler.hasFailed(player, 1, 0.3)
        val origin = player.location
        fun jump(step: Int) {
            val from = origin.transform(-step, 0, 0)
            if (step == 3 && fail) {
                AgilityHandler.fail(player, 0, Location(3001, 3963, 0),
                    Animation.create(Animations.HUMAN_WOBBLEANDFALL_R_771), (player.skills.lifepoints * 0.266).toInt(),
                    "...You lose your footing and fall into the lava.")
                return
            }
            AgilityHandler.move(player, from, from.transform(-1, 0, 0), 30, Animations.HUMAN_SPOT_JUMP_741, recovery = origin) {
                if (step < 5) jump(step + 1)
                else {
                    rewardXP(player, Skills.AGILITY, 20.0)
                    getCourse(player).flag(2)
                }
            }
        }
        sendMessage(player, "You carefully start crossing the stepping stones...")
        jump(0)
    }

    private fun handleLogBalance(player: Player, scenery: Scenery) {
        val failed = AgilityHandler.hasFailed(player, 1, 0.5)
        val end = if (failed) Location.create(2998, 3945, 0) else Location.create(2994, 3945, 0)
        sendMessage(player, "You walk carefully across the slippery log...")
        AgilityHandler.walk(
            player,
            if (failed) -1 else 3,
            player.location,
            end,
            Animation.create(Animations.GOLEM_READY_155),
            if (failed) 0.0 else 20.0,
            if (failed) null else "You skillfully edge across the gap.",
        )
        if (failed) {
            GameWorld.Pulser.submit(
                object : Pulse(5, player) {
                    override fun pulse(): Boolean {
                        if (player.location != end || !AgilityHandler.alive(player)) return true
                        player.faceLocation(Location.create(2998, 3944, 0))
                        AgilityHandler.fail(
                            player,
                            3,
                            Location.create(2998, 10345, 0),
                            Animation.create(Animations.HUMAN_WOBBLEANDFALL_L_770),
                            getHitAmount(player),
                            "You slip and fall onto the spikes below.",
                        )
                        return true
                    }
                },
            )
            return
        }
    }

    private fun handleRockClimb(player: Player, scenery: Scenery) {
        AgilityHandler.forceWalk(
            player,
            4,
            Location.create(2994, 3937, 0),
            Location.create(2994, 3933, 0),
            Animation.create(Animations.HUMAN_CLIMBING_DOWN_740),
            8,
            0.0,
            "You reach the top.",
        )
    }

    override fun getDestination(node: Node, n: Node): Location? {
        when (n.id) {
            Locs.OBSTACLE_PIPE_2288 -> if (n.location.y == 3938) return Location(3004, 3937, 0)
            Locs.ROPESWING_2283 -> return Location.create(3005, 3953, 0)
            Locs.STEPPING_STONE_37704 -> return Location.create(3002, 3960, 0)
            Locs.LOG_BALANCE_2297 -> return Location.create(3002, 3945, 0)
            Locs.ROCKS_2328 -> return n.location.transform(0, 1, 0)
        }
        return null
    }

    override fun configure() {
        SceneryDefinition.forId(Locs.DOOR_2309).handlers["option:open"] = this
        SceneryDefinition.forId(Locs.GATE_2308).handlers["option:open"] = this
        SceneryDefinition.forId(Locs.GATE_2307).handlers["option:open"] = this
        SceneryDefinition.forId(Locs.OBSTACLE_PIPE_2288).handlers["option:squeeze-through"] = this
        SceneryDefinition.forId(Locs.ROPESWING_2283).handlers["option:swing-on"] = this
        SceneryDefinition.forId(Locs.STEPPING_STONE_37704).handlers["option:cross"] = this
        SceneryDefinition.forId(Locs.LOG_BALANCE_2297).handlers["option:walk-across"] = this
        SceneryDefinition.forId(Locs.ROCKS_2328).handlers["option:climb"] = this
    }

    override fun createInstance(player: Player): AgilityCourse = WildernessCourse(player)
}
