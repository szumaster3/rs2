package content.global.plugins.iface.tab

import content.data.GameAttributes
import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.prayer.CurseType
import core.game.node.entity.player.link.prayer.PrayerType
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
            if (slot != -1) return@onNative false
            when (operation) {
                InterfaceOperation.OP2 -> {
                    val editing = !player.getAttribute("quick-prayer-edit", false)
                    player.setAttribute("quick-prayer-edit", editing)
                    if (editing) player.interfaceManager.setViewedTab(5)
                    setVarc(player, Vars.VARC_PRAYER_QUICK_EDIT_MODE_181, if (editing) 1 else 0)
                }

                InterfaceOperation.OP1 -> {
                    if (player.prayer.hasActivePrayers) {
                        player.prayer.reset()
                    } else if (!isPrayerLocked(player)) {
                        if (player.prayer.curses.isSelected) {
                            for (curse in CurseType.values()) {
                                if (getVarbit(player, curse.presetVarbit) != 0) player.prayer.curses.toggle(curse)
                            }
                        } else {
                            for (index in presetBits.indices) {
                                if (getVarbit(player, presetBits[index]) == 0) continue
                                val prayer = PrayerType.fromSlot(index) ?: continue
                                if (player.skills.prayerPoints >= 1) player.prayer.toggle(prayer)
                            }
                        }
                    }
                    setVarc(player, Vars.VARC_PRAYER_ACTIVE_182, if (player.prayer.hasActivePrayers) 1 else 0)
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
            if (operation != InterfaceOperation.OP1 || !player.getAttribute(
                    "quick-prayer-edit", false
                )
            ) return@onNative false
            if (player.prayer.curses.isSelected) {
                val curse = CurseType.fromSlot(slot) ?: return@onNative false
                val selecting = getVarbit(player, curse.presetVarbit) == 0
                if (selecting && !player.prayer.curses.permitted(curse)) return@onNative true
                if (selecting) for (other in CurseType.values()) {
                    if (curse.conflicts(other) && getVarbit(player, other.presetVarbit) != 0) setVarbit(
                        player, other.presetVarbit, 0, true
                    )
                }
                setVarbit(player, curse.presetVarbit, if (selecting) 1 else 0, true)
                return@onNative true
            }
            if (slot !in presetBits.indices) return@onNative false
            val prayer = PrayerType.fromSlot(slot) ?: return@onNative false
            val selecting = getVarbit(player, presetBits[slot]) == 0
            if (selecting && !prayer.permitted(player)) return@onNative true
            if (selecting) for (index in presetBits.indices) {
                val other = PrayerType.fromSlot(index) ?: continue
                if (index != slot && getVarbit(
                        player,
                        presetBits[index]
                    ) != 0 && (other.restriction == prayer.restriction || prayer.secondRestriction != null && other.secondRestriction == prayer.secondRestriction)
                ) setVarbit(player, presetBits[index], 0, true)
            }
            setVarbit(player, presetBits[slot], if (selecting) 1 else 0, true)
            true
        }
        onNative(Components.PRAYER_271, 8) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1) return@onNative true
            if (player.prayer.curses.isSelected) {
                val curse = CurseType.fromSlot(slot) ?: return@onNative true
                if (isPrayerLocked(player)) {
                    player.prayer.reset()
                    return@onNative true
                }
                player.prayer.curses.toggle(curse)
                return@onNative true
            }
            val type = PrayerType.fromSlot(slot) ?: return@onNative true

            if (player.skills.prayerPoints < 1) {
                return@onNative true
            }

            if (isPrayerLocked(player)) {
                type.toggle(player, false)
                return@onNative true
            }

            player.prayer.toggle(type)
            setVarc(player, Vars.VARC_PRAYER_ACTIVE_182, if (player.prayer.hasActivePrayers) 1 else 0)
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
}
