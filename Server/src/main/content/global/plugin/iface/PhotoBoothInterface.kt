package content.global.plugin.iface

import core.api.*
import content.region.asgarnia.falador.dialogue.IconisDialogue
import core.integration.community.PlayerAvatarManager
import core.game.component.Component
import core.game.dialogue.Chathead
import java.io.ByteArrayOutputStream
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import javax.imageio.ImageIO
import core.game.global.action.EquipHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.world.GameWorld
import core.tools.Log
import shared.consts.Components
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * Handles the Photo Booth preview and photo confirmation.
 */
class PhotoBoothInterface : InterfaceListener, InteractionListener, LogoutListener {

    override fun logout(player: Player) {
        finishUpload(player)
        removeAttribute(player, CONFIRMING)
    }

    override fun defineListeners() {
        on(Scenery.PHOTO_BOOTH_46396, IntType.SCENERY, "enter") { player, _ ->
            enter(player)
            return@on true
        }
        on(ICONIS, IntType.NPC, "take-picture") { player, _ ->
            enter(player)
            return@on true
        }
        on(ICONIS, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, IconisDialogue(), node.asNpc())
            return@on true
        }
    }

    override fun defineInterfaceListeners() {
        onOpen(ID) { player, component ->
            component.setUncloseEvent { p, _ ->
                finishUpload(p)
                removeAttribute(p, CONFIRMING)
                true
            }
            component.afterOpen = {
                // The inv_94 transmit hooks initialise the equipment and both previews.
                sendIfaceSettings(player, EQUIPMENT_OPTIONS, EQUIPMENT, ID, 0, 13)
                player.equipment.refresh()
            }
            return@onOpen true
        }

        onNative(ID) { player, _, operation, button, slot, itemId ->
            if (player.interfaceManager.opened?.id != ID) return@onNative false
            when (button) {
                EQUIPMENT -> {
                    if (getAttribute<Upload?>(player, PENDING, null) != null || getAttribute(player, CONFIRMING, false)) return@onNative true
                    if (slot !in 0..13) return@onNative false
                    val item = player.equipment[slot] ?: return@onNative true
                    if (item.id != itemId) return@onNative true
                    when (operation) {
                        InterfaceOperation.OP1 -> EquipHandler.unequip(player, slot, itemId)
                        InterfaceOperation.OP10 -> sendMessage(player, item.definition.examine)
                        else -> return@onNative false
                    }
                }
                CLOSE, NO, TAKE_PICTURE, YES -> {
                    if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
                    when (button) {
                        CLOSE -> closeInterface(player)
                        NO -> { removeAttribute(player, CONFIRMING); setComponentVisibility(player, ID, CONFIRMATION, true) }
                        TAKE_PICTURE -> {
                            if (getAttribute<Upload?>(player, PENDING, null) == null && retryAllowed(player)) {
                                setAttribute(player, CONFIRMING, true)
                                setComponentVisibility(player, ID, CONFIRMATION, false)
                            }
                        }
                        YES -> takePicture(player)
                    }
                }
                else -> return@onNative false
            }
            return@onNative true
        }
    }

    internal fun enter(player: Player) {
        if (canTakePicture(player)) openInterface(player, ID)
    }

    private fun canTakePicture(player: Player): Boolean {
        if (!ENABLED) {
            sendPlainDialogue(player, false, "The photobooth is currently unavailable.")
            return false
        }
        if (GameWorld.settings?.isMembers != true) {
            sendPlainDialogue(player, false, "I'm afraid you can't use the booth's services on a non-members world.")
            return false
        }
        if (player.appearance.isNpc) {
            sendNPCDialogue(player, ICONIS, "Aww how cute. Sorry, but I'm afraid this service is for humans only.")
            return false
        }
        if (player.equipment.toArray().any { it != null && it.definition.lendTemplateId != -1 } ||
            player.inventory.toArray().any { it != null && it.definition.lendTemplateId != -1 }) {
            sendMessage(player, "You cannot take lent items into the photo booth.")
            return false
        }
        val time = remainingTime(player)
        if (time != null) {
            sendMessage(player, "You will be able to have your picture taken in $time. You can only have your picture taken once every 2 hours.")
            return false
        }
        return true
    }

    private fun takePicture(player: Player) {
        if (!getAttribute(player, CONFIRMING, false)) return
        removeAttribute(player, CONFIRMING)
        if (!retryAllowed(player) || !canTakePicture(player)) return
        if (getAttribute<Upload?>(player, PENDING, null) != null) return

        val component = player.interfaceManager.opened ?: return
        val upload = Upload(component, System.currentTimeMillis() + 60_000L, snapshot(player))
        setAttribute(player, PENDING, upload)
        player.locks.lockComponent(PENDING, 100)
        runTask(player, 100) {
            if (getAttribute<Upload?>(player, PENDING, null) === upload) {
                finishUpload(player)
                sendMessage(player, "Your picture could not be saved. Please try again.")
            }
        }
        setComponentVisibility(player, ID, CONFIRMATION, true)
        sendMessage(player, "Taking your picture...")
    }

    private class Upload(val component: Component, val expires: Long, val appearance: String) {
        val bytes = ByteArrayOutputStream()
        var sequence = 0
    }

    companion object {
        private const val CONFIRMING = "photo-booth:confirming"
        private const val PENDING = "photo-booth:pending"
        private const val MAX_UPLOAD = 524288
        private const val RETRY = "photo-booth:retry"

        private fun retryAllowed(player: Player): Boolean {
            if (getAttribute(player, RETRY, 0L) <= System.currentTimeMillis()) return true
            sendMessage(player, "Please wait a few seconds before trying again.")
            return false
        }

        private fun finishUpload(player: Player) {
            if (getAttribute<Upload?>(player, PENDING, null) != null) {
                removeAttribute(player, PENDING)
                setAttribute(player, RETRY, System.currentTimeMillis() + 5000L)
            }
            player.locks.unlockComponent(PENDING)
        }

        private fun snapshot(player: Player): String {
            val appearance = player.appearance
            val parts = appearance.appearanceCache.joinToString(",") { "${it.look}:${it.color}" }
            val equipment = player.equipment.toArray().joinToString(",") { (it?.id ?: -1).toString() }
            return "${appearance.gender.ordinal}|$parts|$equipment"
        }

        private fun readImage(input: DataInputStream, width: Int, height: Int): java.awt.image.BufferedImage {
            val size = input.readInt()
            require(size in 1..MAX_UPLOAD && size <= input.available())
            val bytes = ByteArray(size).also { input.readFully(it) }
            require(bytes.size >= 33)
            val header = DataInputStream(ByteArrayInputStream(bytes))
            require(header.readLong() == -8552249625308161526L) { "Invalid PNG signature" }
            require(header.readInt() == 13 && header.readInt() == 0x49484452) { "Invalid PNG header" }
            require(header.readInt() == width && header.readInt() == height) { "Invalid PNG dimensions" }
            val stream = javax.imageio.stream.MemoryCacheImageInputStream(ByteArrayInputStream(bytes))
            stream.use {
                val reader = ImageIO.getImageReadersByFormatName("png").next()
                try {
                    reader.setInput(it, true, true)
                    require(reader.getWidth(0) == width && reader.getHeight(0) == height)
                    return reader.read(0)
                } finally { reader.dispose() }
            }
        }

        fun receivePhoto(player: Player, bytes: ByteArray) {
            val upload = getAttribute<Upload?>(player, PENDING, null) ?: return
            try {
                require(player.interfaceManager.opened === upload.component && System.currentTimeMillis() <= upload.expires)
                require(bytes.size in 4..255)
                val seq = ((bytes[0].toInt() and 255) shl 8) or (bytes[1].toInt() and 255)
                require(seq == upload.sequence) { "Unexpected chunk sequence $seq, expected ${upload.sequence}" }
                upload.sequence++
                val flag = bytes[2].toInt()
                require(flag in 0..1 && upload.bytes.size() + bytes.size - 3 <= MAX_UPLOAD)
                require(flag == 1 || bytes.size == 255) { "Short non-final chunk" }
                upload.bytes.write(bytes, 3, bytes.size - 3)
                if (flag == 0) return
                finishUpload(player)
                require(snapshot(player) == upload.appearance) { "Appearance changed" }
                if (!PhotoBoothInterface().canTakePicture(player)) return
                val input = DataInputStream(ByteArrayInputStream(upload.bytes.toByteArray()))
                val head = readImage(input, 113, 117)
                val body = readImage(input, 129, 210)
                require(input.available() == 0)
                PlayerAvatarManager.save(player.name, head, body)
                setAttribute(player, "/save:$PHOTO_SNAPSHOT", upload.appearance)
                setAttribute(player, "/save:$NEXT_PHOTO", System.currentTimeMillis() + COOLDOWN)
                closeInterface(player)
                sendNPCDialogue(player, NPCs.BOOTH_IMP_8881, "There ya go, guv!", Chathead.BOOTH_IMP_CHAT)
            } catch (e: Exception) {
                log(PhotoBoothInterface::class.java, Log.WARN, "Avatar upload failed: ${e.message}")
                finishUpload(player)
                sendMessage(player, "Your picture could not be saved. Please try again.")
            }
        }

        private val ID = Components.BOOTHPREVIEW_549
        private const val ICONIS = NPCs.ICONIS_8879
        private const val CLOSE = 13
        private const val CONFIRMATION = 15
        private const val NO = 31
        private const val YES = 33
        private const val TAKE_PICTURE = 35
        private const val EQUIPMENT = 110
        private const val ENABLED = true
        private const val COOLDOWN = 7_200_000L
        private const val NEXT_PHOTO = "photo-booth:next-photo"

        internal fun remainingTime(player: Player): String? {
            val remaining = getAttribute(player, NEXT_PHOTO, 0L) - System.currentTimeMillis()
            if (remaining <= 0) return null
            val minutes = (remaining + 59_999L) / 60_000L
            val hours = minutes / 60
            val rest = minutes % 60
            val parts = mutableListOf<String>()
            if (hours > 0) parts.add("$hours hour${if (hours == 1L) "" else "s"}")
            if (rest > 0) parts.add("$rest minute${if (rest == 1L) "" else "s"}")
            return parts.joinToString(" and ")
        }

        private const val PHOTO_SNAPSHOT = "photo-booth:snapshot"
        private val EQUIPMENT_OPTIONS = IfaceSettingsBuilder().enableOptions(0, 9).build()
    }
}
