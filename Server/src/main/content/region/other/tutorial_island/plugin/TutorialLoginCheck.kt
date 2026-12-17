package content.region.other.tutorial_island.plugin

import content.data.GameAttributes
import core.api.LoginListener
import core.api.getAttribute
import core.api.setAttribute
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld

/**
 * @author Ceikry
 */
class TutorialLoginCheck : LoginListener {
    override fun login(player: Player) {
        if (!getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false)) {
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) == 0 &&
                player.location.regionId !in TUTORIAL_REGIONS && player.skills.totalLevel > 33) {
                setAttribute(player, GameAttributes.TUTORIAL_COMPLETE, true)
                return
            }
            GameWorld.Pulser.submit(object : Pulse(2) {
                override fun pulse(): Boolean {
                    if (!player.isActive) return true
                    val stage = getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)
                    val location = player.location
                    val recovered = when {
                        stage == 29 && location.y in 9472..9535 -> 30
                        stage == 55 && location.y in 3104..3135 && location.x in 3104..3135 -> 56
                        else -> stage
                    }
                    if (recovered != stage) setAttribute(player, GameAttributes.TUTORIAL_STAGE, recovered)
                    TutorialStage.load(player, recovered, true)
                    TutorialEquipReceiver.checkEquipment(player)
                    return true
                }
            })
        }
    }

    companion object {
        private val TUTORIAL_REGIONS = intArrayOf(12079, 12180, 12592, 12436, 12335, 12336)
    }
}
