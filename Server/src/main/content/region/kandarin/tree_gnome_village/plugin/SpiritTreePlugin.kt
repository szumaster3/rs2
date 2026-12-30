package content.region.kandarin.tree_gnome_village.plugin

import content.data.Quests
import content.region.kandarin.tree_gnome_village.dialogue.SpiritTreeDialogue
import core.api.*
import core.game.component.Component
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery

/**
 * Handles Gnome Spirit Tree transportation system.
 */
class SpiritTreePlugin : InteractionListener, InterfaceListener {

    override fun defineListeners() {
        on(SpiritTreeNetwork.interactionIds, IntType.SCENERY, "talk-to", "teleport") { player, node ->
            val tree = node.asScenery()
            val source = SpiritTreeNetwork.source(tree)
            if (source == null) {
                sendDialogue(player, "The spirit tree cannot take you anywhere at the moment.")
                return@on true
            }
            val showIntro = getUsedOption(player) == "talk-to"
            if (!SpiritTreeNetwork.canDepart(player, source)) {
                val message = if (!showIntro && source != SpiritTreeDestination.STRONGHOLD &&
                    !isQuestComplete(player, Quests.TREE_GNOME_VILLAGE.questName)) {
                    "You must have completed Tree Gnome Village to do this."
                } else {
                    "The tree doesn't feel like talking."
                }
                sendDialogue(player, message)
                return@on true
            }
            openDialogue(player, SpiritTreeDialogue(tree, source, showIntro))
            return@on true
        }
    }

    override fun defineInterfaceListeners() {
        onNative(INTERFACE_ID, DESTINATIONS_COMPONENT) { player, component, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || player.interfaceManager.opened !== component) return@onNative false
            val session = getAttribute<TravelSession?>(player, TRAVEL_SESSION, null) ?: return@onNative false
            val destination = session.rows.getOrNull(slot) ?: return@onNative false
            if (!SpiritTreeNetwork.canUse(player, session.tree, session.source)) {
                sendMessage(player, "You feel at one with the spirit tree.")
                closeInterface(player)
                return@onNative true
            }
            if (getVarp(player, VARP_IFACE_SPIRIT_TREE_SOURCE_1469) != session.source.mapCoordinate ||
                session.rows != SpiritTreeNetwork.visibleRows(player, session.source) ||
                destination !in SpiritTreeNetwork.destinations(player, session.source)) {
                closeInterface(player)
                return@onNative true
            }
            if (player.interfaceManager.close()) {
                SpiritTreeNetwork.travel(player, session.tree, session.source, destination)
            }
            return@onNative true
        }
        onClose(INTERFACE_ID) { player, _ ->
            removeAttribute(player, TRAVEL_SESSION)
            return@onClose true
        }
    }

    private data class TravelSession(
        val tree: Scenery,
        val source: SpiritTreeDestination,
        val rows: List<SpiritTreeDestination>,
    )

    companion object {
        private const val INTERFACE_ID = 864
        private const val DESTINATIONS_COMPONENT = 7
        private const val VARP_IFACE_SPIRIT_TREE_SOURCE_1469 = 1469
        private const val TRAVEL_SESSION = "spirit-tree:travel-session"

        internal fun openTravelInterface(player: Player, tree: Scenery, source: SpiritTreeDestination) {
            if (!SpiritTreeNetwork.canUse(player, tree, source)) return
            if (!player.interfaceManager.close()) return
            SpiritTreeNetwork.syncUnlock(player)
            val rows = SpiritTreeNetwork.visibleRows(player, source)
            val allowed = SpiritTreeNetwork.destinations(player, source)
            if (rows.isEmpty() || rows != allowed) return
            setVarp(player, VARP_IFACE_SPIRIT_TREE_SOURCE_1469, source.mapCoordinate)
            val component = Component(INTERFACE_ID)
            if (player.interfaceManager.open(component) !== component) return
            setAttribute(player, TRAVEL_SESSION, TravelSession(tree, source, rows))
            val mask = IfaceSettingsBuilder().enableOption(0).build()
            sendIfaceSettings(player, mask, DESTINATIONS_COMPONENT, INTERFACE_ID, 0, rows.lastIndex)
        }
    }
}
