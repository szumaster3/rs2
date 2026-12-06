package content.global.plugins.iface.tab

import content.data.GameAttributes
import core.api.getVarbit
import core.api.getAttribute
import core.api.sendDialogue
import core.api.sendMessage
import core.api.setVarbit
import core.api.setVarc
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.prayer.PrayerType
import core.tools.DARK_BLUE
import shared.consts.Components
import shared.consts.Vars

/**
 * Represents the prayer interface.
 * @author Vexia
 */
class PrayerTabInterface : InterfaceListener {
    private val presetBits = intArrayOf(5971, 5972, 5973, 5989, 5990, 5974, 5975, 5976, 5977, 5978, 5979, 5991, 5992, 5980, 5981, 5982, 5995, 5983, 5984, 5985, 5993, 5994, 5986, 5987, 5988, 5996, 5997)

    override fun defineInterfaceListeners() {
        onNative(Components.TOPSTAT_PRAYER_749, 1) { player, _, operation, _, slot, _ ->
            if (slot != -1 || getVarbit(player, 6840) != 0) return@onNative false
            when (operation) {
                InterfaceOperation.OP2 -> {
                    val editing = !player.getAttribute("quick-prayer-edit", false)
                    player.setAttribute("quick-prayer-edit", editing)
                    if (editing) player.interfaceManager.setViewedTab(5)
                    setVarc(player, Vars.VARC_PRAYER_QUICK_EDIT_MODE_181, if (editing) 1 else 0)
                }
                InterfaceOperation.OP1 -> {
                    if (player.prayer.active.isNotEmpty()) {
                        player.prayer.reset()
                    } else if (!isPrayerLocked(player)) {
                        for (index in presetBits.indices) {
                            if (getVarbit(player, presetBits[index]) == 0) continue
                            val prayer = PrayerType.fromSlot(index) ?: continue
                            if (additionalPrayers(player, prayer)) player.prayer.toggle(prayer)
                        }
                    }
                    setVarc(player, Vars.VARC_PRAYER_ACTIVE_182, if (player.prayer.active.isEmpty()) 0 else 1)
                }
                else -> return@onNative false
            }
            true
        }
        onNative(Components.PRAYER_271, 43) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            player.removeAttribute("quick-prayer-edit")
            setVarc(player, Vars.VARC_PRAYER_QUICK_EDIT_MODE_181, 0)
            true
        }
        onNative(Components.PRAYER_271, 42) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot !in presetBits.indices ||
                !player.getAttribute("quick-prayer-edit", false) || getVarbit(player, 6840) != 0) return@onNative false
            val prayer = PrayerType.fromSlot(slot) ?: return@onNative false
            val selecting = getVarbit(player, presetBits[slot]) == 0
            if (selecting && !prayer.permitted(player)) return@onNative true
            if (selecting) for (index in presetBits.indices) {
                val other = PrayerType.fromSlot(index) ?: continue
                if (index != slot && getVarbit(player, presetBits[index]) != 0 &&
                    (other.restriction == prayer.restriction || prayer.secondRestriction != null && other.secondRestriction == prayer.secondRestriction))
                    setVarbit(player, presetBits[index], 0, true)
            }
            setVarbit(player, presetBits[slot], if (selecting) 1 else 0, true)
            true
        }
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
