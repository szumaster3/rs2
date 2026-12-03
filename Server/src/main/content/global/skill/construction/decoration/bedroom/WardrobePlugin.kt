package content.global.skill.construction.decoration.bedroom

import content.global.plugins.iface.AppearanceInterface
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import shared.consts.Animations
import shared.consts.Scenery as Objects

class WardrobePlugin : InteractionListener {

    override fun defineListeners() {
        on(WARDROBE_FURNITURE_IDS, IntType.SCENERY, "change-clothes") { player, node ->
            val scenery = node as Scenery
            lock(player, 3)
            animate(player, Animations.HUMAN_CLOSECHEST_535)
            openWardrobe(player, scenery)
            playAudio(player, 942)
            return@on true
        }
    }

    private fun openWardrobe(player: Player, node: Scenery) {
        when (node.id) {
            Objects.SHOE_BOX_13155 -> {
                val iface = AppearanceInterface.YRSA_SHOE_STORE_INTERFACE_ID
                if (player.interfaceManager.openComponent(iface) != null) {
                    sendString(player, node.name, iface, 83)
                }
            }
            else -> {
                val iface = AppearanceInterface.THESSALIA_INTERFACE_ID
                if (player.interfaceManager.openComponent(iface) != null) {
                    sendString(player, node.name, iface, 95)
                }
            }
        }
    }

    companion object {
        private val WARDROBE_FURNITURE_IDS = intArrayOf(
            Objects.SHOE_BOX_13155,
            Objects.OAK_DRAWERS_13156,
            Objects.OAK_WARDROBE_13157,
            Objects.TEAK_DRAWERS_13158,
            Objects.TEAK_WARDROBE_13159,
            Objects.MAHOGANY_WARDROBE_13160,
            Objects.GILDED_WARDROBE_13161
        )
    }
}
