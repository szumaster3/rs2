package core

import java.awt.image.BufferedImage
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Locale
import javax.imageio.ImageIO

/**
 * Stores rendered Photo Booth images locally.
 */
object PlayerAvatarStore {
    @Synchronized
    fun save(username: String, head: BufferedImage, body: BufferedImage) {
        val name = username.lowercase(Locale.ROOT)
        require(name.matches(Regex("[a-z0-9 _-]{1,32}"))) { "Invalid avatar username" }
        require(listOf(head, body).all { it.width in 1..1024 && it.height in 1..1024 })
        val root = java.io.File(requireNotNull(ServerConstants.STORE_PATH)).toPath()
        val directory = root.resolve("player_avatars").resolve(name)
        println("[PhotoBooth] Saving GIFs to ${directory.toAbsolutePath()}")
        Files.createDirectories(directory)
        val headTemp = Files.createTempFile(directory, "chat-", ".tmp")
        try {
            val bodyTemp = Files.createTempFile(directory, "full-", ".tmp")
            try {
                check(ImageIO.write(head, "gif", headTemp.toFile())) { "GIF writer unavailable" }
                check(ImageIO.write(body, "gif", bodyTemp.toFile())) { "GIF writer unavailable" }
                Files.move(headTemp, directory.resolve("chat.gif"), StandardCopyOption.REPLACE_EXISTING)
                Files.move(bodyTemp, directory.resolve("full.gif"), StandardCopyOption.REPLACE_EXISTING)
            } finally {
                Files.deleteIfExists(bodyTemp)
            }
        } finally {
            Files.deleteIfExists(headTemp)
        }
    }
}
