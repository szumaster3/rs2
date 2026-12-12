package content.minigame.barrows

import core.api.*
import core.api.utils.PlayerCamera
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.player.Player
import core.game.world.update.flag.context.Graphics
import core.tools.RandomFunction
import shared.consts.Components
import shared.consts.Vars

/**
 * Handles the Barrows overlay, prayer drain and catacomb collapse.
 * @author Emperor (original Barrows activity)
 */
internal object BarrowsEffects {
    private const val EFFECT_INTERVAL   = 17
    private const val BASE_PRAYER_DRAIN = 8
    private const val HEAD_DURATION     = 9
    private const val ROCKS_FALL_GFX = shared.consts.Graphics.ROCKFALL_4_405
    private val HEAD_COMPONENTS = intArrayOf(10, 8, 9, 11, 12, 13)

    fun resetTimer(player: Player) {
        player.setAttribute("barrow:next-drain", getWorldTicks() + EFFECT_INTERVAL)
    }

    fun refreshKillCount(player: Player, overflow: Boolean) {
        if (overflow && hasOverlay(player)) {
            player.setAttribute("barrow:killcount-text-tick", getWorldTicks() + 1)
        } else {
            player.removeAttribute("barrow:killcount-text-tick")
        }
    }

    fun tick(player: Player) {
        if (DeathTask.isDead(player)) return
        val now = getWorldTicks()
        val textTick = player.getAttribute("barrow:killcount-text-tick", -1)
        if (textTick >= 0 && now >= textTick) {
            player.removeAttribute("barrow:killcount-text-tick")
            if (hasOverlay(player)) sendString(player, "Too Many!", Components.BARROWS_OVERLAY_24, 6)
        }
        val component = player.getAttribute("barrow:drain-head-component", -1)
        if (component >= 0 && now >= player.getAttribute("barrow:drain-head-until", 0)) clearHead(player)
        if (now < player.getAttribute("barrow:next-drain", Int.MAX_VALUE)) return
        resetTimer(player)
        if (BarrowsSession.isLooted(player)) {
            if (player.location.z == 0) {
                sendGraphics(Graphics.create(ROCKS_FALL_GFX), player.location)
                impact(player, RandomFunction.randomInclusive(0, 6), ImpactHandler.HitsplatType.NORMAL)
            }
            return
        }
        val slain = player.savedData.activityData.barrowsBrothers.count { it }
        player.skills.decrementPrayerPoints((BASE_PRAYER_DRAIN + slain).toDouble())
        if (!hasOverlay(player)) return
        val head = RandomFunction.random(12)
        player.setAttribute("barrow:drain-head-component", HEAD_COMPONENTS[head / 2])
        player.setAttribute("barrow:drain-head-until", now + HEAD_DURATION)
        setVarc(player, Vars.VARC_BARROWS_BROTHER_HEAD_1043, 4761 + head)
    }

    fun shakeCamera(player: Player) {
        val camera = PlayerCamera(player)
        camera.shake(3, 2, 2, 2, 2)
    }

    fun closeOverlay(player: Player) {
        clearHead(player)
        player.removeAttribute("barrow:killcount-text-tick")
        if (hasOverlay(player)) player.interfaceManager.closeOverlay()
    }

    fun leave(player: Player, looted: Boolean) {
        closeOverlay(player)
        player.removeAttribute("barrow:next-drain")
        if (looted) PlayerCamera(player).reset()
    }

    private fun clearHead(player: Player) {
        val component = player.getAttribute("barrow:drain-head-component", -1)
        removeAttributes(player, "barrow:drain-head-component", "barrow:drain-head-until")
        if (component >= 0 && hasOverlay(player)) {
            setVarc(player, Vars.VARC_BARROWS_BROTHER_HEAD_1043, -1)
            sendItemOnInterface(player, Components.BARROWS_OVERLAY_24, component, -1, 0)
        }
    }

    fun hasOverlay(player: Player): Boolean = player.interfaceManager.overlay?.id == Components.BARROWS_OVERLAY_24
}
