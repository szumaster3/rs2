package content.global.skill.agility.shortcuts.listeners.passages

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.shortcuts.canUseShortcut
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.RandomUtils
import shared.consts.Scenery
import shared.consts.Sounds

/**
 * Handles the jutting wall shortcut.
 * @author Splinter
 */
class ZanarisSqueezeListener : InteractionListener {

    override fun defineListeners() {
        on(Scenery.JUTTING_WALL_12127, IntType.SCENERY, "squeeze-past") { player, node ->
            if (!canUseShortcut(player, 0)) return@on true
            val sc = node.asScenery()
            val direction = Direction.getLogicalDirection(player.location, sc.location)
            val end = player.location.transform(direction.stepX * 2, direction.stepY * 2, 0)

            sendMessage(player, "You try to squeeze past.")

            if (!checkRequirements(player, sc.location)) return@on true

            playAudio(player, Sounds.SQUEEZE_THROUGH_ROCKS_1310, 1, 2)

            player.lock(3)
            GameWorld.Pulser.submit(object : Pulse(1, player) {
                override fun pulse(): Boolean {
                    if (AgilityHandler.hasFailed(player, 1, 0.015)) {
                        handleFailure(player, direction, sc.rotation, end)
                    } else {
                        AgilityHandler.walk(
                            player,
                            -1,
                            player.location,
                            end,
                            Animation.create(157 - calculateRotation(sc.rotation, direction)),
                            0.0,
                            null,
                        )
                    }
                    return true
                }
            })
            return@on true
        }
    }

    private fun checkRequirements(player: Player, location: Location): Boolean {
        val agilityLevel = getStatLevel(player, Skills.AGILITY)
        val requiredLevel = when (location) {
            Location(2400, 4403) -> 46
            Location(2415, 4402), Location(2408, 4395) -> 66
            else -> return true
        }
        return if (agilityLevel < requiredLevel) {
            sendMessage(player, "You need an agility level of $requiredLevel to negotiate this obstacle.", 1)
            false
        } else true
    }

    private fun calculateRotation(sceneryRotation: Int, direction: Direction): Int = when {
        sceneryRotation == 3 && direction == Direction.SOUTH -> 1
        sceneryRotation == 3 && direction == Direction.NORTH -> 0
        direction == Direction.NORTH || (direction == Direction.SOUTH && sceneryRotation != 0) -> 1
        else -> 0
    }

    private fun handleFailure(player: Player, direction: Direction, sceneryRotation: Int, end: Location) {
        val forceChat = arrayOf("Arrgghhhh!", "Owww...", "Ahhh...")
        var repeat = 3
        val rand = RandomUtils.random(4)
        AgilityHandler.walk(
            player,
            -1,
            player.location,
            end,
            Animation.create(157 - calculateRotation(sceneryRotation, direction)),
            0.0,
            null,
        )
        lock(player, 4)
        GameWorld.Pulser.submit(object : Pulse(repeat, player) {
            override fun pulse(): Boolean {
                runTask(player, repeat - 3, repeat) {
                    sendChat(player, forceChat[--repeat])
                    player.impactHandler.manualHit(player, rand, ImpactHandler.HitsplatType.NORMAL)
                }
                AgilityHandler.fail(
                    player,
                    1,
                    end,
                    Animation.create(761 - calculateRotation(sceneryRotation, direction)),
                    -1,
                    null,
                )
                return true
            }
        })
    }

}
