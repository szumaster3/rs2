package content.global.skill.agility.courses

import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.tools.ticksToCycles
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery as Objects

@Initializable
class ApeAtollCourse : AgilityCourse {

    constructor() : super(null, 6, 300.0)
    constructor(player: Player?) : super(player, 6, 300.0)

    override fun createInstance(player: Player): AgilityCourse = ApeAtollCourse(player)

    override fun handle(player: Player, node: Node?, option: String?): Boolean {
        val scenery = node as? Scenery ?: return false
        if (!checkRequirements(player) || !player.location.withinDistance(scenery.location, 2)) return true
        getCourse(player)
        return when (scenery.id) {
            Objects.STEPPING_STONE_12568 -> jumpSteppingStone(player)
            Objects.TROPICAL_TREE_12570  -> climbUpTropicalTree(player)
            Objects.MONKEYBARS_12573     -> crossMonkeyBars(player)
            Objects.SKULL_SLOPE_12576    -> climbUpSkullSlope(player)
            Objects.ROPE_12578           -> swingRope(player, scenery)
            Objects.TROPICAL_TREE_12618  -> climbDownTropicalTree(player)
            else -> false
        }
    }

    override fun configure() {
        SceneryDefinition.forId(Objects.STEPPING_STONE_12568).handlers["option:jump-to"]      = this
        SceneryDefinition.forId(Objects.TROPICAL_TREE_12570 ).handlers["option:climb"]        = this
        SceneryDefinition.forId(Objects.MONKEYBARS_12573    ).handlers["option:swing across"] = this
        SceneryDefinition.forId(Objects.SKULL_SLOPE_12576   ).handlers["option:climb-up"]     = this
        SceneryDefinition.forId(Objects.ROPE_12578          ).handlers["option:swing"]        = this
        SceneryDefinition.forId(Objects.TROPICAL_TREE_12618 ).handlers["option:climb-down"]   = this
    }

    private fun checkRequirements(player: Player, level: Int = 48): Boolean {
        if (!hasLevelDyn(player, Skills.AGILITY, level)) {
            sendMessage(player, "You need an Agility level of at least $level to do this.")
            return false
        }
        if (!hasRequirement(player, content.data.Quests.MONKEY_MADNESS.questName)) return false
        if (!anyInEquipment(player, Items.MONKEY_GREEGREE_4024, Items.MONKEY_GREEGREE_4025)) {
            sendMessage(player, "You need to transform into a ninja monkey to use the ape atoll courses.")
            return false
        }
        return true
    }

    private fun jumpSteppingStone(player: Player): Boolean {
        player.walkingQueue.reset()

        val origin = player.location
        val stone = Location(2754, 2742, 0)
        val end = Location(if (player.location.x == 2755) 2753 else 2755, 2742, 0)
        val fail = getDynLevel(player, Skills.AGILITY) < 75 && AgilityHandler.hasFailed(player, 48, 0.5)
        getCourse(player).reset()
        sendMessage(player, "You jump to the stepping stone...")
        AgilityHandler.move(player, player.location, stone, animationCycles(Animations.SEQ_100_ILM_STEPPING_STONE_JUMP_TEST_3481), Animations.SEQ_100_ILM_STEPPING_STONE_JUMP_TEST_3481, recovery = origin) {
            if (fail) {
                AgilityHandler.fail(player, 0, Location(2754, 2743, 0), Animation(Animations.SEQ_100_ILM_STEPPING_STONE_FAIL_3489), 2, "...And accidentally fall to the water.")
            } else {
                AgilityHandler.move(player, stone, end, animationCycles(Animations.SEQ_100_ILM_STEPPING_STONE_JUMP_TEST_3481), Animations.SEQ_100_ILM_STEPPING_STONE_JUMP_TEST_3481, recovery = origin) {
                    rewardXP(player, Skills.AGILITY, 40.0)
                    if (end.x == 2753) getCourse(player).flag(0)
                    sendMessage(player, "..And made it carefully to the other side.")
                }
            }
        }
        return true
    }

    private fun climbUpTropicalTree(player: Player): Boolean {
        player.walkingQueue.reset()

        player.lock(4)
        val origin = player.location
        GameWorld.Pulser.submit(
            object : Pulse(0, player) {
                var pulseCounter = 0

                override fun pulse(): Boolean {
                    if (!AgilityHandler.alive(player) || player.location != origin) return true
                    when (pulseCounter++) {
                        0 -> animate(player, Animations.SEQ_100_ILM_CLIMB_TREE_3487)
                        3 -> {
                            sendMessage(player, "You climb up the tree...")
                            teleport(player, Location.create(2753, 2742, 2))
                            rewardXP(player, Skills.AGILITY, 40.0)
                            getCourse(player).flag(1)
                            return true
                        }
                    }
                    return false
                }
            }
        )
        return true
    }

    private fun climbUpSkullSlope(player: Player): Boolean {
        if (player.location.x < 2747) return true
        player.walkingQueue.reset()

        lock(player, 3)
        val toTile = Location.create(2743, 2741, 0)
        val origin = player.location
        animate(player, Animations.SEQ_100_ILM_CLIMB_SLOPE_3485)

        GameWorld.Pulser.submit(
            object : Pulse(0, player) {
                var pulseCounter = 0

                override fun pulse(): Boolean {
                    if (!AgilityHandler.alive(player) || player.properties.teleportLocation != null) return true
                    if (pulseCounter++ == 2) {
                        sendMessage(player, "You climb up the skull slope.")
                        if (player.location != origin) return true
                        AgilityHandler.move(player, origin, toTile, 60, Animations.SEQ_100_ILM_STEPPING_STONE_FAIL_3489, 25) {
                            rewardXP(player, Skills.AGILITY, 60.0)
                            getCourse(player).flag(3)
                        }
                        return true
                    }
                    return false
                }
            }
        )
        return true
    }

    private fun crossMonkeyBars(player: Player): Boolean {
        player.walkingQueue.reset()

        player.lock(4)
        val toTile = Location.create(2747, 2741, 0)
        val toTile2 = Location.create(2747, 2741, 2)
        animate(player, Animation(Animations.LUNARFARM_PAULINE_TIRED_READY_3482))
        player.walkingQueue.addPath(toTile2.x, toTile2.y, false)
        sendMessage(player, "You jump to the monkey bars...")

        GameWorld.Pulser.submit(
            object : Pulse(0, player) {
                var pulseCounter = 0

                override fun pulse(): Boolean {
                    if (!AgilityHandler.alive(player) || player.properties.teleportLocation != null) return true
                    if (pulseCounter++ == 3) {
                        sendMessage(player, "..And made it carefully to the other side.")
                        teleport(player, toTile)
                        rewardXP(player, Skills.AGILITY, 40.0)
                        getCourse(player).flag(2)
                        return true
                    }
                    return false
                }
            }
        )
        return true
    }

    private fun swingRope(player: Player, scenery: Scenery): Boolean {
        if (player.location.x == 2756) return true
        player.walkingQueue.reset()

        player.lock(4)
        val toTile = Location.create(2756, 2731, scenery.location.z)
        animate(player, Animations.M_MONKEY_JAILOFFICER_READY_1388)
        animateScenery(player, scenery, Animations.LOY_WEAPON_AURAS_PLAYER_CHARGE_2231, true)
        player.walkingQueue.addPath(toTile.x, toTile.y, false)
        sendMessage(player, "You skillfully swing across.")

        GameWorld.Pulser.submit(
            object : Pulse(0, player) {
                var pulseCounter = 0

                override fun pulse(): Boolean {
                    if (!AgilityHandler.alive(player) || player.properties.teleportLocation != null) return true
                    if (pulseCounter++ == 2) {
                        teleport(player, toTile)
                        rewardXP(player, Skills.AGILITY, 100.0)
                        getCourse(player).flag(4)
                        return true
                    }
                    return false
                }
            }
        )
        return true
    }

    private fun climbDownTropicalTree(player: Player): Boolean {
        player.walkingQueue.reset()

        val end = Location(2770, 2747, 0)
        AgilityHandler.move(player, player.location, end, ticksToCycles(9), Animations.SEQ_100_ILM_MONKEY_DOWN_VINE_3494) {
            animate(player, Animations.SEQ_100_ILM_VINE_SWING_3488)
            sendMessage(player, "..And make it carefully to the end of it.")
            getCourse(player).flag(5)
        }
        return true
    }
}
