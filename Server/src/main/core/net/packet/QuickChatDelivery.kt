package core.net.packet

import core.game.node.entity.player.Player
import core.game.node.entity.player.info.PlayerMonitor
import core.game.node.entity.player.info.Rights
import core.game.system.communication.CommunicationInfo
import core.game.world.repository.Repository
import core.game.world.update.flag.EntityFlag
import core.game.world.update.flag.context.ChatMessage
import core.net.amsc.WorldCommunicator
import core.tools.StringUtils.stringToLong
import java.util.concurrent.atomic.AtomicInteger

/**
 * Delivers validated native Quick Chat phrases through the local-world chat channels.
 */
object QuickChatDelivery {
    private val sequence = AtomicInteger()

    private fun nextMessageId(): Int = sequence.updateAndGet { if (it == -1) 1 else it + 1 }

    /**
     * Writes the message identifier using the existing revision 578 social chat layout.
     * Shared with the ordinary private and clan chat encoders.
     */
    fun putMessageId(buffer: IoBuffer): IoBuffer = putMessageId(buffer, nextMessageId())

    private fun putMessageId(buffer: IoBuffer, id: Int): IoBuffer =
        buffer.putShort((id ushr 24) shl 8).putTri(id and 0xffffff)

    /**
     * Resolves the phrase once and routes it to the selected native chat channel.
     */
    fun send(sender: Player, channel: Int, recipient: String?, phrase: Int, parameters: ByteArray) {
        if (channel !in 0..2 || (channel == 2 && recipient.isNullOrBlank())) return
        if (!canSend(sender)) return
        val payload = QuickChat.encode(sender, phrase, parameters)
        if (payload == null || payload.size !in 2..255) {
            sender.sendMessage("This Quick Chat phrase is not yet supported.")
            return
        }
        when (channel) {
            0 -> publicMessage(sender, payload)
            1 -> clan(sender, payload)
            2 -> privateMessage(sender, recipient, payload)
        }
    }

    private fun canSend(sender: Player): Boolean {
        if (sender.session?.isActive != true) return false
        if (sender.details.isMuted) {
            sender.sendMessage("You have been muted due to breaking a rule.")
            return false
        }
        return true
    }

    private fun publicMessage(sender: Player, payload: ByteArray) {
        val context = ChatMessage(sender, "", 0, 0).apply { nativeQuickChat = payload }
        if (sender.updateMasks.register(EntityFlag.Chat, context)) {
            PlayerMonitor.logChat(sender, "public", description(payload))
        }
    }

    /**
     * Checks the complete BYTE-framed payload, including the terminated sender name.
     */
    internal fun fits(name: String, payloadSize: Int, fixedSize: Int): Boolean =
        name.isNotEmpty() && '\u0000' !in name && payloadSize in 2..255 &&
                fixedSize.toLong() + name.length + 1 + payloadSize <= 255

    private fun incoming(opcode: Int, sender: Player, id: Int, clanName: String? = null): IoBuffer {
        val buffer = IoBuffer(opcode, PacketHeader.BYTE).put(0).putString(sender.name)
        if (clanName != null) buffer.putLong(stringToLong(clanName))
        return putMessageId(buffer, id).put(Rights.getChatIcon(sender))
    }

    private fun privateMessage(sender: Player, recipient: String?, payload: ByteArray) {
        val target = Repository.getPlayerByName(recipient)
        if (target == null && WorldCommunicator.isEnabled()) {
            sender.sendMessage("Cross-world Quick Chat is not yet supported.")
            return
        }
        if (target == null || target === sender || target.session?.isActive != true ||
            !CommunicationInfo.showActive(sender, target)
        ) {
            sender.sendMessage("That player is not available.")
            return
        }
        if (!fits(target.name, payload.size, 0) || !fits(sender.name, payload.size, 7)) return
        val echo = IoBuffer(ServerProt.MESSAGE_QUICKCHAT_PRIVATE_ECHO, PacketHeader.BYTE)
            .putString(target.name).put(payload)
        val message = incoming(ServerProt.MESSAGE_QUICKCHAT_PRIVATE, sender, nextMessageId()).put(payload)
        target.session.write(message)
        sender.session.write(echo)
        target.setAttribute("replyTo", sender.name)
        PlayerMonitor.logPrivateChat(sender, target.name, description(payload))
    }

    private fun clan(sender: Player, payload: ByteArray) {
        val clan = sender.communication.clan ?: return
        if (WorldCommunicator.isEnabled()) {
            sender.sendMessage("Cross-world Quick Chat is not yet supported.")
            return
        }
        if (sender.locks.isLocked("cc_message") || clan.isBanned(sender.name)) return
        if (clan.players.none { it.player === sender }) return
        if (sender.name != clan.owner && sender.details.rights != Rights.ADMINISTRATOR &&
            clan.getRank(sender).ordinal < clan.messageRequirement.ordinal
        ) {
            sender.sendMessage("You do not have a high enough rank to talk in this clan channel.:clan:")
            return
        }
        if (!fits(sender.name, payload.size, 15)) return
        sender.locks.lock("cc_message", 1)
        val id = nextMessageId()
        for (entry in clan.players) {
            val target = entry.player ?: continue
            if (target.session?.isActive != true || target.communication.clan !== clan ||
                target.communication.isIgnoring(sender.name)
            ) continue
            target.session.write(incoming(ServerProt.MESSAGE_QUICKCHAT_CLAN, sender, id, clan.name).put(payload))
        }
        PlayerMonitor.logChat(sender, "clan", description(payload))
    }

    private fun description(payload: ByteArray): String =
        "Quick Chat phrase ${((payload[0].toInt() and 255) shl 8) or (payload[1].toInt() and 255)}"
}
