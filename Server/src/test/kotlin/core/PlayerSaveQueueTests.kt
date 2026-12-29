package core

import core.game.node.entity.player.info.login.PlayerSaveQueue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.charset.Charset
import java.nio.file.Files
import java.nio.file.Path

class PlayerSaveQueueTests {
    @Test fun loginAndDiskSeeTheLatestSnapshot(@TempDir directory: Path) {
        val path = directory.resolve("player.json")
        assertNull(PlayerSaveQueue.read(path))
        PlayerSaveQueue.enqueue(path, """{"amount":5}""")
        PlayerSaveQueue.flush(path)
        val latest = """{"amount":1}"""
        PlayerSaveQueue.enqueue(path, """{"amount":3}""")
        PlayerSaveQueue.enqueue(path, latest)
        assertEquals(latest, PlayerSaveQueue.read(path))
        PlayerSaveQueue.flush(path)
        assertEquals(latest, Files.readString(path, Charset.defaultCharset()))
    }
}
