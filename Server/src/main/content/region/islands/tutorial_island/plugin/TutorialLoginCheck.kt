package content.region.islands.tutorial_island.plugin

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
            if (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0) == 0 && (player.skills.totalLevel > 33 || player.bank.itemCount() > 0 || player.inventory.itemCount() > 0)) {
                setAttribute(player, GameAttributes.TUTORIAL_COMPLETE, true)
                return
            }
            GameWorld.Pulser.submit(object : Pulse(2) {
                override fun pulse(): Boolean {
                    TutorialStage.load(player, getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0), true)
                    return true
                }
            })
        }
    }
}
