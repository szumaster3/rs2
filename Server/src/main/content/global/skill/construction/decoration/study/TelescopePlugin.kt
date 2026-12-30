package content.global.skill.construction.decoration.study

import content.global.activity.shooting_star.ShootingStarPlugin
import core.api.*
import core.game.component.Component
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Scenery
import java.util.concurrent.TimeUnit

class TelescopePlugin : InteractionListener {
    private val telescopeSceneryIDs =
        intArrayOf(Scenery.TELESCOPE_13656, Scenery.TELESCOPE_13657, Scenery.TELESCOPE_13658)

    override fun defineListeners() {
        on(telescopeSceneryIDs, IntType.SCENERY, "observe") { player, node ->
            val obj = node?.asScenery() as core.game.node.scenery.Scenery
            val star = ShootingStarPlugin.getStar()
            val delay: Int = 25000 + (25000 / 3)
            val timeLeft = delay - star.ticks
            val window =
                when (obj.id) {
                    Scenery.TELESCOPE_13657 -> 9
                    Scenery.TELESCOPE_13658 -> 2
                    else -> 24
                }
            val time = RandomFunction.random(-window, window + 1) + TimeUnit.MILLISECONDS.toMinutes(timeLeft * 600L)
            lock(player, 3)
            animate(player, Animations.HUMAN_USE_TELESCOPE_3649)
            val view = Component(Components.STAR_TELESCOPE_METEOR_782)
            val opened = player.interfaceManager.open(view)
            unlock(player)
            if (opened !== view) return@on true

            Pulser.submit(
                object : Pulse(2, player) {
                    override fun pulse(): Boolean {
                        if (player.interfaceManager.opened !== view) return true
                        if (!obj.isActive || player.interfaceManager.hasChatbox() || player.dialogueInterpreter.dialogue != null) {
                            closeInterface(player)
                            return true
                        }
                        sendDialogueLines(
                            player,
                            "You see a shooting star! The star looks like it will land",
                            "in about $time minutes!",
                        )
                        addDialogueAction(player) { reader, _ ->
                            if (reader.interfaceManager.opened === view) closeInterface(reader)
                        }
                        return true
                    }
                },
            )
            return@on true
        }
    }
}
