package content.global.plugin.iface.tab

import content.global.skill.summoning.SummoningScroll
import content.region.asgarnia.taverley.quest.wolf_whistle.plugin.SummoningTrainingRoom.FluffyCutscene.FluffyDialogue
import content.global.skill.summoning.familiar.BurdenBeast
import content.global.skill.summoning.familiar.FamiliarSpecial
import content.global.skill.summoning.pets.Pet
import core.api.closeSingleTab
import core.api.getVarbit
import core.api.openSingleTab
import core.api.sendMessage
import core.api.setVarbit
import core.cache.def.impl.IfaceDefinition
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.item.Item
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
                69 -> {
                    if (operation != InterfaceOperation.OP1) return@onNative false
                    renewFollower(player)
                }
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
                    20 -> renewFollower(player)
                    else -> return@onNative castFromOrb(player, button)
                }
                InterfaceOperation.OP6 -> when (button) {
                    10 -> callFollower(player)
                    11 -> dismissFollower(player, immediate = false)
                    12 -> takeBurden(player)
                    13 -> renewFollower(player)
                    else -> return@onNative false
                }
                InterfaceOperation.OP10 -> when (button) {
                    7 -> openLeftClickOptions(player)
                    else -> return@onNative false
                }
                else -> return@onNative false
            }
            true
        }

        onNative(LEFT_CLICK_OPTIONS) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1 ||
                player.interfaceManager.singleTab?.id != LEFT_CLICK_OPTIONS) return@onNative false
            when (button) {
                in 7..20 -> setVarbit(player, VARBIT_SUMMONING_ORB_PENDING_OPTION_6455, (button - 7) / 2)
                21 -> {
                    val selected = getVarbit(player, VARBIT_SUMMONING_ORB_PENDING_OPTION_6455)
                    if (selected !in 0..6) return@onNative false
                    setVarbit(player, VARBIT_SUMMONING_ORB_LEFT_CLICK_OPTION_6454, selected, true)
                    closeSingleTab(player)
                }
                else -> return@onNative false
            }
            true
        }
    }

    private fun openLeftClickOptions(player: Player) {
        val manager = player.interfaceManager
        if (manager.isOpened() || manager.singleTab?.id?.let { it != LEFT_CLICK_OPTIONS } == true) return
        val selected = getVarbit(player, VARBIT_SUMMONING_ORB_LEFT_CLICK_OPTION_6454).let { if (it in 0..6) it else 0 }
        setVarbit(player, VARBIT_SUMMONING_ORB_PENDING_OPTION_6455, selected)
        openSingleTab(player, LEFT_CLICK_OPTIONS)
        // script2672 observes varp 1494; initialize even if the client already has that value.
        player.packetDispatch.sendRunScript(2673, "i", selected)
    }

    private fun renewFollower(player: Player) {
        val manager = player.familiarManager
        val familiar = manager.familiar
        if (familiar == null || familiar is Pet) {
            sendMessage(player, "You don't have a familiar to renew.")
            return
        }
        if (!player.inventory.contains(familiar.pouchId, 1)) {
            sendMessage(player, "You need another pouch to renew your familiar.")
            return
        }
        manager.summon(Item(familiar.pouchId, 1), false)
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
            familiar.container.isEmpty -> sendMessage(player, "Your familiar is not carrying any items.")
            else -> familiar.withdrawAll()
        }
    }

    private fun castFromDetails(player: Player, button: Int): Boolean =
        castSpecialMove(player, Components.LORE_STATS_SIDE_662, button)

    private fun castFromOrb(player: Player, button: Int): Boolean =
        castSpecialMove(player, Components.TOPSTAT_LORE_747, button)

    private fun castSpecialMove(player: Player, iface: Int, button: Int): Boolean {
        val definition = IfaceDefinition.forId(iface, button) ?: return false
        if (definition.ops?.getOrNull(0) != "Cast" || !matchesSpecialMove(player, iface, button)) return false
        val familiar = player.familiarManager.familiar ?: return false
        val dialogue = player.getAttribute<FluffyDialogue?>("wolf-dial", null)
        if (dialogue != null && player.getAttribute<Any?>("in-cutscene", null) != null) {
            dialogue.executeHowl()
            return true
        }
        player.settings.interruptRest()
        familiar.executeSpecialMove(FamiliarSpecial(player))
        return true
    }

    companion object {
        private const val LEFT_CLICK_OPTIONS = 880
        private const val VARBIT_SUMMONING_ORB_LEFT_CLICK_OPTION_6454 = 6454
        private const val VARBIT_SUMMONING_ORB_PENDING_OPTION_6455 = 6455

        /**
         * Resolve the scroll advertised by the native special-move component.
         * CS2 775 substitutes the appropriate Bull Rush scroll for the current minotaur.
         */
        fun matchesSpecialMove(player: Player, iface: Int, button: Int): Boolean {
            val familiar = player.familiarManager.familiar ?: return false
            val scroll = SummoningScroll.forPouch(familiar.pouchId) ?: return false
            val load = IfaceDefinition.forId(iface, button)?.scripts?.unknown ?: return false
            val argument = when (iface) {
                Components.LORE_STATS_SIDE_662 -> if (load.id == 774) 8 else return false
                Components.TOPSTAT_LORE_747 -> if (load.id == 2472) 6 else return false
                else -> return false
            }
            val advertised = load.args?.getOrNull(argument) as? Int ?: return false
            return advertised == scroll.itemId || (advertised == 12461 && scroll.itemId in 12461..12466)
        }
    }
}
