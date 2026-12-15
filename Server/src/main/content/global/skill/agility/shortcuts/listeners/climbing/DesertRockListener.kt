package content.global.skill.agility.shortcuts.listeners.climbing

import core.api.animate
import core.api.location
import core.api.setVarbit
import core.api.teleport
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.system.task.Pulse
import core.game.world.GameWorld
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Vars

class DesertRockListener : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.SCENERY, Items.ROPE_954, ROCK) { player, _, _ ->
            animate(player, TIE_ROPE)
            setVarbit(player, Vars.VARBIT_DESERT_ROCK_SHORTCUT_ROPE_4231, 1)
            return@onUseWith true
        }

        on(UPPER_ROPE, IntType.SCENERY, "climb down") { player, _ ->
            GameWorld.Pulser.submit(
                object : Pulse() {
                    var counter = 0

                    override fun pulse(): Boolean {
                        when (counter++) {
                            1 -> teleport(player, location(3382, 2825, 1))
                            2 -> {
                                player.faceLocation(location(3382, 2823, 1))
                                animate(player, 1772)
                            }

                            5 -> {
                                teleport(player, location(3382, 2825, 0))
                                return true
                            }
                        }
                        return false
                    }
                },
            )
            return@on true
        }

        on(LOWER_ROPE, IntType.SCENERY, "climb up") { player, _ ->
            teleport(player, location(3382, 2825, 0))
            return@on true
        }
    }

    private val ROCK = Scenery.ROCK_28487
    private val UPPER_ROPE = Scenery.ROPE_28488
    private val LOWER_ROPE = Scenery.ROPE_28490
    private val TIE_ROPE = Animations.MYQ4_FIGHTERS_SEARCHING_COFFIN_9086

}
