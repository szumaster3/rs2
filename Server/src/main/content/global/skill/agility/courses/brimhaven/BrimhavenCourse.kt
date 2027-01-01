package content.global.skill.agility.courses.brimhaven

import content.global.skill.agility.AgilityCourse
import content.global.skill.agility.AgilityHandler
import core.api.animate
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Animations

/**
 * @author Emperor
 */
@Initializable
class BrimhavenCourse : OptionHandler() {

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val scenery = node as Scenery
        var dir = scenery.direction
        var start = player.location
        when (scenery.id) {
            3566 -> {
                start = scenery.location.transform(dir.stepX shl 1, dir.stepY shl 1, 0)
                val end = scenery.location.transform(-dir.stepX * 3, -dir.stepY * 3, 0)
                if (AgilityHandler.hasFailed(player, 1, 0.1)) {
                    AgilityHandler.failWalk(player, 2, start, start.transform(-dir.stepX, -dir.stepY, 0), player.location.transform(0, 0, -3), Animation.create(Animations.HUMAN_ROPESWING_LONG_MISS_1105), 26, AgilityCourse.getHitAmount(player), "You missed the rope!", endAnimation = Animation.RESET)
                    return true
                }
                AgilityHandler.forceWalk(player, -1, start, end, Animation.create(Animations.HUMAN_ROPESWING_LONG_751), 25, getExp(player, 20.0), null)
                Pulser.submit(
                    object : Pulse(1, player) {
                        var finish: Boolean = false

                        override fun pulse(): Boolean {
                            if (!AgilityHandler.alive(player)) {
                                return true
                            }
                            if (!finish) {
                                player.packetDispatch.sendSceneryAnimation(scenery, Animation.create(Animations.ELEMENTAL_PIPE_END_1052))
                                finish = true
                                return false
                            }
                            player.packetDispatch.sendSceneryAnimation(scenery, Animation.create(-1))
                            return true
                        }
                    },
                )
                return true
            }

            3578 -> {
                handlePillarObstacle(player, scenery)
                return true
            }

            3565 -> {
                dir = Direction.getLogicalDirection(player.location, scenery.location)
                start = player.location
                if (AgilityHandler.hasFailed(player, 1, 0.05)) {
                    val end = start.transform(dir)
                    AgilityHandler.failWalk(player, 2, start, end, end, Animation.create(Animations.HUMAN_LOWWALL_FAIL_1106), 15, AgilityCourse.getHitAmount(player), "You lost your balance!")
                    AgilityHandler.forceWalk(player, -1, end, player.location, Animation.create(819), 10, 0.0, null, 4)
                    return true
                }
                AgilityHandler.forceWalk(player, -1, start, start.transform(dir.stepX * 3, dir.stepY * 3, 0), Animation.create(Animations.HUMAN_LOWWALL_1252), 6, getExp(player, 8.0), null)
                return true
            }

            3553, 3557 -> {
                handleLogBalance(player, scenery)
                return true
            }

            3570, 3571, 3572 -> {
                handlePlankObstacle(player, scenery)
                return true
            }

            3559, 3561 -> {
                handleBalancingLedge(player, scenery)
                return true
            }

            3564 -> {
                handleMonkeyBars(player, scenery)
                return true
            }

            3551 -> {
                handleBalancingRope(player, scenery)
                return true
            }

            3583 -> {
                handleHandHolds(player, scenery)
                return true
            }
        }
        return false
    }

    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        SceneryDefinition.forId(3566).handlers["option:swing-on"] = this
        SceneryDefinition.forId(3578).handlers["option:jump-on"] = this
        SceneryDefinition.forId(3565).handlers["option:climb-over"] = this
        SceneryDefinition.forId(3553).handlers["option:walk-on"] = this
        SceneryDefinition.forId(3557).handlers["option:walk-on"] = this
        SceneryDefinition.forId(3570).handlers["option:walk-on"] = this
        SceneryDefinition.forId(3571).handlers["option:walk-on"] = this
        SceneryDefinition.forId(3572).handlers["option:walk-on"] = this
        SceneryDefinition.forId(3559).handlers["option:walk-across"] = this
        SceneryDefinition.forId(3561).handlers["option:walk-across"] = this
        SceneryDefinition.forId(3564).handlers["option:swing-across"] = this
        SceneryDefinition.forId(3551).handlers["option:walk-on"] = this
        SceneryDefinition.forId(3583).handlers["option:climb-across"] = this
        return this
    }

    override fun getDestination(node: Node, n: Node): Location? {
        val scenery = n as Scenery
        val dir = scenery.direction
        when (scenery.id) {
            3566 -> return n.getLocation().transform(dir.stepX shl 1, dir.stepY shl 1, 0)
            3564 -> {
                if (n.getLocation().x == 2771 && n.getLocation().y == 9570) {
                    return Location.create(2772, 9569, 3)
                }
                if (n.getLocation().x == 2771 && n.getLocation().y == 9577) {
                    return Location.create(2772, 9578, 3)
                }
                if (n.getLocation().x == 2793 && n.getLocation().y == 9566) {
                    return Location.create(2794, 9567, 3)
                }
                if (n.getLocation().x == 2793 && n.getLocation().y == 9559) {
                    return Location.create(2794, 9558, 3)
                }
                if (n.getLocation().x == 2781 && n.getLocation().y == 9545) {
                    return Location.create(2782, 9546, 3)
                }
                if (n.getLocation().x == 2774 && n.getLocation().y == 9545) {
                    return Location.create(2773, 9546, 3)
                }
            }

            3551 -> return n.getLocation()
        }
        return null
    }

    companion object {
        private fun handleHandHolds(player: Player, scenery: Scenery) {
            if (player.getSkills().getLevel(Skills.AGILITY) < 20) {
                player.packetDispatch.sendMessage("You need an Agility of at least 20 to get past this obstacle!")
                return
            }
            var mod = 0
            var direction = scenery.direction
            val x = scenery.location.x
            val y = scenery.location.y
            if ((x == 2785 && y == 9544) || (x == 2759 && y == 9566) || (x == 2792 && y == 9592)) {
                mod = 4
                direction = Direction.get(direction.toInteger() + 2 and 3)
            }
            val m = mod
            val dir = direction
            val faceDirection = Direction.get(scenery.direction.toInteger() - 1 and 3)
            val start = player.location
            fun cross(step: Int) {
                val from = start.transform(dir, step)
                if (step == 1 && AgilityHandler.hasFailed(player, 1, 0.15)) {
                    AgilityHandler.fail(player, 2, from.transform(0, 0, -3), Animation.create(1119 + m), AgilityCourse.getHitAmount(player), "You missed a hand hold!")
                    return
                }
                val animation = when (step) {
                    0 -> 1117 + m
                    6 -> 1120 + m
                    else -> 1118 + m
                }
                AgilityHandler.move(player, from, from.transform(dir), 60, animation, direction = faceDirection, recovery = start) {
                    if (step < 6) cross(step + 1)
                    else core.api.rewardXP(player, Skills.AGILITY, getExp(player, 22.0))
                }
            }
            cross(0)
        }

        private fun handleBalancingRope(player: Player, scenery: Scenery) {
            val dir = scenery.direction
            val failed = AgilityHandler.hasFailed(player, 1, 0.1)
            if (failed) {
                val end = player.location.transform(dir)
                AgilityHandler.forceWalk(player, -1, player.location, end, Animation.create(Animations.HUMAN_WALK_LOGBALANCE_762), 10, 0.0, null)
                Pulser.submit(object : Pulse(2, player) {
                        override fun pulse(): Boolean {
                            if (!AgilityHandler.alive(player)) {
                                return true
                            }
                            val d = Direction.get((dir.toInteger() + 3) % 4)
                            AgilityHandler.fail(player, 2, player.location.transform(d.stepX shl 1, d.stepY shl 1, -3), Animation.create(Animations.HUMAN_WALK_LOGBALANCE_STUMBLE_764), AgilityCourse.getHitAmount(player), "You lost your balance!")
                            return true
                        }
                    },)
                return
            }
            AgilityHandler.walk(player, -1, player.location, player.location.transform(dir.stepX * 7, dir.stepY * 7, 0), Animation.create(Animations.GOLEM_READY_155), getExp(player, 10.0), null)
        }

        private fun handleMonkeyBars(player: Player, scenery: Scenery) {
            player.lock(5)
            val dir = Direction.get((scenery.direction.toInteger() + 2) % 4)
            val start = player.location
            animate(player, Animations.HUMAN_MONKEYBARS_ON_742)
            val first = start.transform(dir, 2)
            AgilityHandler.move(player, start.transform(dir), first, 30, Animations.HUMAN_MONKEYBARS_WALK_744, 30, dir, start) {
                if (AgilityHandler.hasFailed(player, 1, 0.15)) {
                    animate(player, Animations.HUMAN_MONKEYBARS_OFF_743)
                    AgilityHandler.fail(player, 2, first.transform(0, 0, -3), Animation.create(Animations.HUMAN_FALLING_4_768), AgilityCourse.getHitAmount(player), "You missed a hand hold!")
                } else {
                    val last = start.transform(dir, 7)
                    AgilityHandler.move(player, first, last, 150, Animations.BOLT_IMPACT_662, recovery = start) {
                        AgilityHandler.forceWalk(player, -1, last, last.transform(dir), Animation.create(Animations.HUMAN_MONKEYBARS_OFF_743), 10, getExp(player, 14.0), null)
                    }
                }
            }
        }

        private fun handleBalancingLedge(player: Player, scenery: Scenery) {
            val diff = if (scenery.id == 3561) 0 else 1
            val start = player.location
            val dir = Direction.getLogicalDirection(start, scenery.location)
            var end = scenery.location
            var xp = 0.0
            if (AgilityHandler.hasFailed(player, 1, 0.15)) {
                player.lock(3)
                Pulser.submit(
                    object : Pulse(2, player) {
                        override fun pulse(): Boolean {
                            if (!AgilityHandler.alive(player)) {
                                return true
                            }
                            val d = Direction.get((dir.toInteger() + 1) % 4)
                            AgilityHandler.fail(player, 1, player.location.transform(d.stepX, d.stepY, -3), Animation.create(761 - diff), AgilityCourse.getHitAmount(player), "You lost your balance!")
                            return true
                        }
                    },
                )
            } else {
                xp = 16.0
                end = scenery.location.transform(dir.stepX * 6, dir.stepY * 6, 0)
            }
            AgilityHandler.walk(player, -1, player.location, end, Animation.create(157 - diff), getExp(player, xp), null)
        }

        private fun handlePlankObstacle(player: Player, scenery: Scenery) {
            val dir = Direction.getLogicalDirection(player.location, scenery.location)
            val start = player.location
            val end = start.transform(dir.stepX * 7, dir.stepY * 7, 0)
            player.faceLocation(end)
            if (scenery.charge == 500) {
                player.lock(7)
                AgilityHandler.walk(player, -1, start, start.transform(dir.stepX * 2, dir.stepY * 2, 0), Animation.create(Animations.HUMAN_BANNERTURNONSPOT_1426), 0.0, null)
                Pulser.submit(
                    object : Pulse(3) {
                        var finish: Boolean = false

                        override fun pulse(): Boolean {
                            if (!AgilityHandler.alive(player)) {
                                return true
                            }
                            if (!finish) {
                                delay = 2
                                AgilityHandler.fail(player, 1, player.location.transform(0, 0, -3), Animation.create(Animations.HUMAN_ACTOR_REST_TOO_HOT_SIT_189), AgilityCourse.getHitAmount(player), "You stepped on a broken piece of plank!")
                                finish = true
                                return false
                            }
                            AgilityHandler.walk(player, -1, player.location, start.transform(dir), null, 0.0, null)
                            return true
                        }
                    },
                )
                return
            }
            AgilityHandler.walk(player, -1, start, end, Animation.create(Animations.HUMAN_BANNERTURNONSPOT_1426), getExp(player, 6.0), null)
        }

        private fun handlePillarObstacle(player: Player, scenery: Scenery) {
            val dir = Direction.getLogicalDirection(player.location, scenery.location)
            val origin = player.location
            fun jump(step: Int) {
                val end = scenery.location.transform(dir, step)
                AgilityHandler.move(player, player.location, end, 30, Animations.HUMAN_SPOT_JUMP_741, recovery = origin) {
                    if (step == 0 && AgilityHandler.hasFailed(player, 1, 0.15)) {
                        val d = Direction.get((dir.toInteger() + 3) % 4)
                        AgilityHandler.fail(player, 2, end.transform(d.stepX shl 1, d.stepY shl 1, -3),
                            Animation.create(Animations.HUMAN_WALK_LOGBALANCE_STUMBLE_764), AgilityCourse.getHitAmount(player), "You lost your balance!")
                    } else if (step < 6) jump(step + 1)
                    else core.api.rewardXP(player, Skills.AGILITY, getExp(player, 18.0))
                }
            }
            jump(0)
        }

        private fun handleLogBalance(player: Player, scenery: Scenery) {
            val dir = Direction.getLogicalDirection(player.location, scenery.location)
            val failed = AgilityHandler.hasFailed(player, 1, 0.1)
            if (failed) {
                val end = player.location.transform(dir)
                AgilityHandler.forceWalk(player, -1, player.location, end, Animation.create(Animations.HUMAN_WALK_LOGBALANCE_762), 10, 0.0, null)
                Pulser.submit(
                    object : Pulse(2, player) {
                        override fun pulse(): Boolean {
                            if (!AgilityHandler.alive(player)) {
                                return true
                            }
                            val d = Direction.get((dir.toInteger() + 3) % 4)
                            AgilityHandler.fail(player, 2, player.location.transform(d.stepX shl 1, d.stepY shl 1, -3), Animation.create(Animations.HUMAN_WALK_LOGBALANCE_STUMBLE_764), AgilityCourse.getHitAmount(player), "You lost your balance!")
                            return true
                        }
                    },
                )
                return
            }
            AgilityHandler.walk(player, -1, player.location, player.location.transform(dir.stepX * 7, dir.stepY * 7, 0), Animation.create(Animations.GOLEM_READY_155), getExp(player, 12.0), null)
        }

        internal fun getExp(player: Player, exp: Double): Double = if (player.achievementDiaryManager.karamjaGlove >= 1) exp + (exp * 0.10) else exp

    }
}
