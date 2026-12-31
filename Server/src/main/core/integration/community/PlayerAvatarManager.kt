package core.integration.community

import core.ServerConstants
import java.awt.image.BufferedImage
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Locale
import javax.imageio.ImageIO

/**
 * Stores rendered Photo Booth images locally.
 */
object PlayerAvatarManager {
    @Synchronized
    fun save(username: String, head: BufferedImage, body: BufferedImage) {
        val name = username.lowercase(Locale.ROOT)
        require(name.matches(Regex("[a-z0-9 _-]{1,32}"))) { "Invalid avatar username" }
        require(head.width == 113 && head.height == 117 && body.width == 129 && body.height == 210)
        val root = java.io.File(requireNotNull(ServerConstants.STORE_PATH)).toPath()
        val directory = root.resolve("player_avatars").resolve(name)
        Files.createDirectories(root)
        val avatars = root.resolve("player_avatars")
        require(!Files.isSymbolicLink(avatars))
        Files.createDirectories(avatars)
        require(!Files.isSymbolicLink(directory))
        Files.createDirectories(directory)
        val headTemp = Files.createTempFile(directory, "chat-", ".tmp")
        try {
            val bodyTemp = Files.createTempFile(directory, "full-", ".tmp")
            try {
                check(ImageIO.write(head, "gif", headTemp.toFile())) { "GIF writer unavailable" }
                check(ImageIO.write(body, "gif", bodyTemp.toFile())) { "GIF writer unavailable" }
                val chat = directory.resolve("chat.gif")
                val full = directory.resolve("full.gif")
                require(!Files.isSymbolicLink(chat) && !Files.isSymbolicLink(full))
                val backup = Files.createTempFile(directory, "chat-backup-", ".tmp")
                val hadChat = Files.exists(chat)
                var preserveBackup = false
                try {
                    if (hadChat) Files.copy(chat, backup, StandardCopyOption.REPLACE_EXISTING)
                    replace(headTemp, chat)
                    try {
                        replace(bodyTemp, full)
                    } catch (failure: Exception) {
                        try {
                            if (hadChat) replace(backup, chat) else Files.deleteIfExists(chat)
                        } catch (rollback: Exception) {
                            preserveBackup = true
                            failure.addSuppressed(rollback)
                            throw IllegalStateException("Avatar rollback failed; backup: $backup", failure)
                        }
                        throw failure
                    }
                } finally {
                    // Keep the backup if rollback itself failed.
                    if (!preserveBackup) Files.deleteIfExists(backup)
                }
            } finally {
                Files.deleteIfExists(bodyTemp)
            }
        } finally {
            Files.deleteIfExists(headTemp)
        }
    }
    private fun replace(source: java.nio.file.Path, target: java.nio.file.Path) {
        Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }
}
