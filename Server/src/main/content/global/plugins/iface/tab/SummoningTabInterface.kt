package content.global.plugins.iface.tab

import content.global.skill.summoning.SummoningScroll
import content.global.skill.summoning.familiar.BurdenBeast
import content.global.skill.summoning.familiar.FamiliarSpecial
import content.global.skill.summoning.pets.Pet
import core.api.sendMessage
import core.cache.def.impl.InterfaceComponent
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Components

class SummoningTabInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.LORE_STATS_SIDE_662) { player, _, operation, button, slot, _ ->
            if (slot != -1) return@onNative false
            when (button) {
                49 -> if (operation == InterfaceOperation.OP1) callFollower(player)
                51 -> when (operation) {
                    InterfaceOperation.OP1 -> dismissFollower(player, immediate = false)
                    InterfaceOperation.OP2 -> dismissFollower(player, immediate = true)
                    else -> return@onNative false
                }
                67 -> if (operation == InterfaceOperation.OP1) takeBurden(player)
                else -> return@onNative operation == InterfaceOperation.OP1 && castFromDetails(player, button)
            }
            true
        }

        onNative(Components.TOPSTAT_LORE_747) { player, _, operation, button, slot, _ ->
            if (slot != -1) return@onNative false
            when (operation) {
                InterfaceOperation.OP1 -> when (button) {
                    17 -> callFollower(player)
                    18 -> dismissFollower(player, immediate = false)
                    19 -> takeBurden(player)
                    else -> return@onNative castFromOrb(player, button)
                }
                InterfaceOperation.OP6 -> when (button) {
                    10 -> callFollower(player)
                    11 -> dismissFollower(player, immediate = false)
                    12 -> takeBurden(player)
                    else -> return@onNative false
                }
                else -> return@onNative false
            }
            true
        }
    }

    private fun callFollower(player: Player) {
        val familiar = player.familiarManager.familiar
        if (familiar == null) sendMessage(player, "You don't have a follower.")
        else familiar.call()
    }

    private fun dismissFollower(player: Player, immediate: Boolean) {
        val manager = player.familiarManager
        val familiar = manager.familiar
        if (familiar == null) {
            sendMessage(player, "You don't have a follower.")
        } else if (immediate) {
            if (familiar is Pet) manager.removeDetails(familiar.getItemIdHash())
            manager.dismiss()
        } else {
            player.dialogueInterpreter.open("dismiss_dial")
        }
    }

    private fun takeBurden(player: Player) {
        val familiar = player.familiarManager.familiar
        when {
            familiar == null -> sendMessage(player, "You don't have a follower.")
            familiar.isInvisible || !familiar.location.withinDistance(player.location) ->
                sendMessage(player, "Your familiar is too far away to use that Scroll, or it cannot see you.")
            familiar !is BurdenBeast -> sendMessage(player, "Your familiar is not a beast of burden.")
            familiar.container.isEmpty() -> sendMessage(player, "Your familiar is not carrying any items.")
            else -> familiar.withdrawAll()
        }
    }

    private fun castFromDetails(player: Player, button: Int): Boolean {
        val definition = InterfaceComponent.forId(Components.LORE_STATS_SIDE_662, button) ?: return false
        if (definition.ops?.getOrNull(0) != "Cast") return false
        // The script774 load hook carries the scroll object for this Cast component.
        val load = definition.scripts?.unknown ?: return false
        if (load.id != 774) return false
        return castSpecialMove(player, load.args?.getOrNull(8) as? Int ?: return false)
    }

    private fun castFromOrb(player: Player, button: Int): Boolean {
        val definition = InterfaceComponent.forId(Components.TOPSTAT_LORE_747, button) ?: return false
        if (definition.ops?.getOrNull(0) != "Cast") return false
        val load = definition.scripts?.unknown ?: return false
        if (load.id != 2472) return false
        return castSpecialMove(player, load.args?.getOrNull(6) as? Int ?: return false)
    }

    private fun castSpecialMove(player: Player, scrollItemId: Int): Boolean {
        val familiar = player.familiarManager.familiar ?: return false
        val scroll = SummoningScroll.forPouch(familiar.pouchId) ?: return false
        if (scrollItemId != scroll.itemId) return false
        familiar.executeSpecialMove(FamiliarSpecial(player))
        return true
    }
}
