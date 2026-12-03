package content.global.plugins.iface.tab

import content.data.GameAttributes
import core.api.getVarbit
import core.api.getAttribute
import core.api.sendDialogue
import core.api.sendMessage
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.prayer.PrayerType
import core.tools.DARK_BLUE
import shared.consts.Components

/**
 * Represents the prayer interface.
 * @author Vexia
 */
class PrayerTabInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.PRAYER_271, 8) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || getVarbit(player, 6840) != 0) return@onNative true
            val type = PrayerType.fromSlot(slot) ?: return@onNative true

            if (!additionalPrayers(player, type)) {
                return@onNative true
            }

            if (isPrayerLocked(player)) {
                type.toggle(player, false)
                return@onNative true
            }

            player.prayer.toggle(type)
            true
        }
    }

    private fun isPrayerLocked(player: Player): Boolean {
        if (getAttribute(player, GameAttributes.PRAYER_LOCK, false)) {
            sendMessage(player, "You can't use it right now.")
            return true
        }
        return false
    }

    private fun additionalPrayers(
        player: Player,
        type: PrayerType,
    ): Boolean {
        val hasRequirements = getAttribute(player, GameAttributes.KW_COMPLETE, false)
        val hasPrayerPoints = player.skills.prayerPoints >= 1

        if (!hasPrayerPoints) return false

        return when (type) {
            PrayerType.CHIVALRY -> {
                if (!hasRequirements) {
                    sendDialogue(
                        player,
                        "You need a$DARK_BLUE Prayer level of 60</col>, a$DARK_BLUE Defence level of ${PrayerType.CHIVALRY.defenceReq}</col> and have completed the$DARK_BLUE King's Ransom quest's Knight Wave</col> reward$DARK_BLUE to use Chivalry</col>.",
                    )
                    false
                } else {
                    true
                }
            }

            PrayerType.PIETY -> {
                if (!hasRequirements) {
                    sendDialogue(
                        player,
                        "You need a$DARK_BLUE Prayer level of 70</col>, a$DARK_BLUE Defence level of ${PrayerType.PIETY.defenceReq}</col> and to have completed the$DARK_BLUE King's Ransom quest's Knight Wave</col> reward$DARK_BLUE to use Piety</col>.",
                    )
                    false
                } else {
                    true
                }
            }

            else -> true
        }
    }
}
