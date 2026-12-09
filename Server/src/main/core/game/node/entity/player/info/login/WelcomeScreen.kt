package core.game.node.entity.player.info.login

import core.ServerConstants
import core.api.sendIfaceSettings
import core.api.sendString
import core.cache.Cache
import core.game.component.Component
import core.game.node.entity.player.Player
import core.game.world.GameWorld
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.InterfaceContext
import core.net.packet.out.PacketContext.LastLoginInfoContext
import shared.consts.Components
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Displays the welcome screen and its animated message of the week.
 */
internal object WelcomeScreen {
    private const val ROOT = Components.WELCOME_SCREEN_378
    private const val BANNER_LAYER = 20
    private const val LAST_LOGIN_TEXT = 5
    private const val LAST_LOGIN_ADDRESS = 6
    private const val PLAY_BUTTON = 18

    /**
     * Maps the native banner interfaces to their message text components in revision 578.
     */
    private val banners = mapOf(
        16 to 7, 17 to 5, 18 to 6, 19 to 6, 20 to 8,
        21 to 7, 22 to 6, 23 to 6, 33 to 5, 77 to 4,
        302 to 6, 307 to 5, 405 to 6, 447 to 6, 622 to 9,
        623 to 8, 642 to 5, 679 to 3, 715 to 4, 800 to 6,
    )

    fun open(player: Player) {
        val settings = GameWorld.settings
        val name = settings?.name ?: ServerConstants.SERVER_NAME
        val previousLogin = player.details.lastLogin
        val previousIp = player.details.accountInfo.lastUsedIp
        val loginInfo = LastLoginInfoContext(player, previousIp)
        val showAddress = previousLogin > 0L && loginInfo.address != null

        player.interfaceManager.openWindowsPane(Component(ROOT))
        sendString(player, "Welcome to $name", ROOT, 4)
        sendString(player, loginPrefix(previousLogin, showAddress), ROOT, LAST_LOGIN_TEXT)
        player.packetDispatch.sendInterfaceConfig(ROOT, LAST_LOGIN_ADDRESS, !showAddress)
        if (showAddress) PacketRepository.send(Encoders578.LAST_LOGIN_INFO, loginInfo)
        player.bankPinManager.drawLoginMessage()
        drawAccountPanels(player)
        drawMessage(player, settings?.message_model ?: 0, settings?.message_string.orEmpty(), name)
        sendIfaceSettings(player, 2, PLAY_BUTTON, ROOT, -1, -1)
    }

    /**
     * Releases the modal banner attachment before the gameframe replaces the welcome screen.
     */
    fun close(player: Player) {
        PacketRepository.send(Encoders578.IF_CLOSESUB, InterfaceContext(player, ROOT, BANNER_LAYER, 0, false))
    }

    private fun drawMessage(player: Player, requested: Int, text: String, name: String) {
        val interfaces = Cache.getIndexes()[3] ?: return
        val available = banners.filter { (group, child) -> interfaces.validFile(group, child) }
        val group = requested.takeIf { it in available } ?: available.keys.randomOrNull() ?: return
        val child = available.getValue(group)
        val message = text.replace("@name", name).replace("\r\n", "\n").replace('\r', '\n')
            .replace("\n", "<br>").replace("\u0000", "").ifBlank { "Welcome to $name!" }

        PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player, ROOT, BANNER_LAYER, group, false))
        sendString(player, message, group, child)
    }

    private fun drawAccountPanels(player: Player) {
        // The server stores account credits, not subscription days or a web message inbox.
        sendString(player, "${player.details.credits.coerceAtLeast(0)}", ROOT, 217)
        sendString(player, "Account credits", ROOT, 215)
        sendString(player, "Your current account credit balance.", ROOT, 214)
        sendString(player, "", ROOT, 253)
        sendString(player, "Message Centre unavailable", ROOT, 251)
        sendString(player, "This world does not provide a web message centre.", ROOT, 252)
        sendString(player, "Recovery questions are not managed in this world.", ROOT, 166)
        sendString(player, "Email registration is not available in this world.", ROOT, 153)

        // Do not expose inactive website actions or their tooltips.
        for (child in intArrayOf(129, 130, 131, 132)) {
            player.packetDispatch.sendInterfaceConfig(ROOT, child, true)
        }
    }

    fun lastLoginMessage(player: Player): String {
        val time = player.details.lastLogin
        val ip = player.details.accountInfo.lastUsedIp
        val prefix = loginPrefix(time, time > 0L && ip.isNotBlank())
        return if (time > 0L && ip.isNotBlank()) "$prefix $ip" else prefix
    }

    private fun loginPrefix(previousLogin: Long, showAddress: Boolean): String {
        if (previousLogin <= 0L) return "This is your first login."
        val zone = ZoneId.systemDefault()
        val previousDay = Instant.ofEpochMilli(previousLogin).atZone(zone).toLocalDate()
        val currentDay = Instant.now().atZone(zone).toLocalDate()
        val days = ChronoUnit.DAYS.between(previousDay, currentDay).coerceAtLeast(0L)
        val elapsed = when (days) {
            0L -> "earlier today"
            1L -> "yesterday"
            else -> "$days days ago"
        }
        return "You last logged in $elapsed" + if (showAddress) " from:" else "."
    }
}
