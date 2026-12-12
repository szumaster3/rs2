package content.region.misthalin.lumbridge.plugin.gnomecopter.sign

import content.global.plugins.iface.BookInterface
import core.game.node.entity.player.Player
import core.game.world.map.Location

/**
 * @author Emperor (original GCInformationSign)
 */
interface InformationSign {
    val location: Location
    val info: Array<String>
    val scrollable: Boolean
    val button: String
        get() = "~ Gnomecopter Tours ~"

    fun read(player: Player) {
        val layout = BookInterface.Type.LONG
        val pages = BookInterface.decodePages("gnomecopter_sign", layout, info.asList().chunked(30))
        BookInterface.openBook(player, layout.interfaceId) { reader, _, _ ->
            BookInterface.pageSetup(reader, layout.interfaceId, button, pages, hasPagination = pages.size > 1)
            true
        }
    }
}
