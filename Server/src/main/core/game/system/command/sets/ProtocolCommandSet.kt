package core.game.system.command.sets

import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext
import core.plugin.Initializable
import core.game.system.command.Privilege

@Initializable
class ProtocolCommandSet : CommandSet(Privilege.ADMIN) {

    override fun defineCommands() {

        /*
         * Command for change the 'Walk here' menu text. No argument restores the default.
         */
        define(
            name = "walktext",
            privilege = Privilege.ADMIN,
            usage = "::walktext [text]",
            description = "Changes the 'Walk here' menu text.",
        ) { player, args ->
            val text = args.drop(1).joinToString(" ")
            PacketRepository.send(Encoders578.SET_WALK_OPTION, PacketContext.WalkOptionContext(player, text))
        }

        /*
         * Command for showing the text above the player's current tile.
         */

        define(
            name = "tiletext",
            privilege = Privilege.ADMIN,
            usage = "::tiletext text",
            description = "Shows text on your tile.",
        ) { player, args ->
            val text = args.drop(1).joinToString(" ")
            if (text.isNotEmpty()) {
                PacketRepository.send(
                    Encoders578.TEXT_COORD,
                    PacketContext.CoordText(player, player.location, 250, 100, 0xFFFF00, text),
                )
            }
        }
    }
}
