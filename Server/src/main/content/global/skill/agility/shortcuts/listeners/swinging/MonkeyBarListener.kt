package content.global.skill.agility.shortcuts.listeners.swinging

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.shortcuts.finishShortcut
import content.global.skill.agility.shortcuts.forceMoveShortcut
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Scenery

/**
 * Handles the monkey bar shortcuts.
 * @author Vexia
 */
class MonkeyBarListener : InteractionListener {

    override fun defineListeners() {
        on(intArrayOf(Scenery.MONKEY_BARS_29375, Scenery.MONKEYBARS_2321), IntType.SCENERY, "swing across") { player, node ->
            val scenery = node.asScenery()
            val requiredLevel = if (scenery.id == Scenery.MONKEYBARS_2321) 57 else 1
            val experience = if (scenery.id == Scenery.MONKEYBARS_2321) 20.0 else 14.0

            if (getStatLevel(player, Skills.AGILITY) < requiredLevel) {
                sendMessage(player, "You need an Agility level of at least $requiredLevel to do this.")
                return@on true
            }

            player.lock(5)

            var direction = Direction.get((scenery.direction.toInteger() + 2) % 4)

            when (scenery.id) {
                Scenery.MONKEY_BARS_29375 -> {
                    if (direction == Direction.SOUTH && player.location.y < 9969) {
                        direction = Direction.NORTH
                    } else if (direction == Direction.NORTH && player.location.y >= 9969) {
                        direction = Direction.SOUTH
                    }
                }

                Scenery.MONKEYBARS_2321 -> {
                    direction = if (player.location.y >= 9494) Direction.SOUTH else Direction.NORTH
                }
            }

            val start = player.location
            val mounted = start.transform(direction.stepX * 2, direction.stepY * 2, 0)
            val farBar = mounted.transform(direction.stepX * 4, direction.stepY * 4, 0)
            val end = farBar.transform(direction)

            player.logoutListeners["monkey-bar"] = { p: Player -> p.location = start }

            forceMoveShortcut(
                player,
                start,
                mounted,
                Animation(Animations.HUMAN_MONKEYBARS_ON_742),
                direction
            ) {
                if (scenery.id == Scenery.MONKEYBARS_2321 && AgilityHandler.hasFailed(player, 57, 0.01)) {
                    finishShortcut(player, Animation(Animations.HUMAN_MONKEYBARS_OFF_743))

                    queueScript(player, 2, QueueStrength.SOFT) {
                        AgilityHandler.fail(
                            player,
                            2,
                            Location(2599, 9564, 0),
                            Animation(Animations.HUMAN_FALLING_4_768),
                            RandomFunction.random(1, 3),
                            null
                        )

                        player.logoutListeners.remove("monkey-bar")
                        stopExecuting(player)
                    }
                } else {
                    forceMoveShortcut(
                        player,
                        mounted,
                        farBar,
                        Animation(Animations.HUMAN_MONKEYBARS_WALK_744),
                        direction,
                        120
                    ) {
                        forceMoveShortcut(
                            player,
                            farBar,
                            end,
                            Animation(Animations.HUMAN_MONKEYBARS_OFF_743),
                            direction
                        ) {
                            player.skills.addExperience(Skills.AGILITY, experience, true)
                            player.logoutListeners.remove("monkey-bar")
                            finishDiaryTask(player, DiaryType.ARDOUGNE, 2, 12)
                        }
                    }
                }
            }
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, intArrayOf(Scenery.MONKEY_BARS_29375, Scenery.MONKEYBARS_2321), "swing across") { entity, node ->
            when (node.location) {
                Location(2598, 9489, 0) -> Location(2597, 9488, 0)
                Location(2598, 9494, 0) -> Location(2597, 9495, 0)
                Location(2599, 9489, 0) -> Location(2600, 9488, 0)
                else -> MBAR_LOCATIONS[entity.location] ?: node.location
            }
        }
    }

    private companion object {
        val MBAR_LOCATIONS = mapOf(
            Location(3120, 9969, 0) to Location(3121, 9969, 0),
            Location(3119, 9969, 0) to Location(3120, 9969, 0),
            Location(3120, 9964, 0) to Location(3121, 9964, 0),
            Location(3120, 9963, 0) to Location(3120, 9964, 0),
            Location(2598, 9489, 0) to Location(2597, 9488, 0),
            Location(2598, 9494, 0) to Location(2597, 9495, 0),
            Location(2599, 9494, 0) to Location(2600, 9495, 0)
        )
    }
}
