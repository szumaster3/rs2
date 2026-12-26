package core.game.node.entity.player

import java.util.concurrent.TimeUnit

object PlayerPlayTime {
    private const val SESSION_CHECKPOINT = "adventurers-log:session-checkpoint"
    private const val PLAY_TIME = "adventurers-log:play-time-millis"
    private val checkpointInterval = TimeUnit.SECONDS.toNanos(30)

    fun enterWorld(player: Player) {
        checkpoint(player, System.nanoTime())
    }

    fun update(player: Player): Boolean {
        val previous = player.getAttribute<Long>(SESSION_CHECKPOINT) ?: return false
        val now = System.nanoTime()
        if (now - previous < checkpointInterval) return false
        checkpoint(player, now)
        return true
    }

    fun leaveWorld(player: Player): Boolean {
        if (player.getAttribute<Long>(SESSION_CHECKPOINT) == null) return false
        checkpoint(player, System.nanoTime())
        player.removeAttribute(SESSION_CHECKPOINT)
        return true
    }

    fun elapsedMillis(player: Player): Long = elapsedMillis(player, System.nanoTime())

    private fun checkpoint(player: Player, now: Long) {
        player.setAttribute("/save:$PLAY_TIME", elapsedMillis(player, now))
        player.setAttribute(SESSION_CHECKPOINT, now)
    }

    private fun elapsedMillis(player: Player, now: Long): Long {
        val previous = player.getAttribute(PLAY_TIME, player.details.timePlayed).coerceAtLeast(0L)
        val checkpoint = player.getAttribute<Long>(SESSION_CHECKPOINT) ?: return previous
        return previous + TimeUnit.NANOSECONDS.toMillis((now - checkpoint).coerceAtLeast(0L))
    }
}
