package content.minigame.bounty_hunter.plugin

import core.api.sendMessages
import core.cache.misc.buffer.ByteBufferUtils
import core.game.node.entity.player.Player
import core.tools.StringUtils
import java.nio.ByteBuffer

/**
 * @author Emperor
 */
class BHScoreBoard {
    private val names = arrayOfNulls<String>(SIZE)
    private val scores = IntArray(SIZE)

    init {
        for (i in 0 until SIZE) {
            names[i] = "Nobody yet"
        }
    }

    fun open(player: Player) {
        val title = if (this == ROGUES) "Bounty Hunter Rogues" else "Bounty Hunters"
        val rows = scores.indices.filter { scores[it] > 0 }.map { i ->
            "${i + 1}) ${StringUtils.formatDisplayName(names[i]!!)}: ${scores[i]}"
        }
        sendMessages(player, title, *rows.ifEmpty { listOf("Nobody yet") }.toTypedArray())
    }

    fun check(player: Player) {
        var score = player.getSavedData().activityData.bountyHunterRate
        if (this == ROGUES) {
            score = player.getSavedData().activityData.bountyRogueRate
        }
        for (i in 0 until SIZE) {
            if (score > scores[i]) {
                insert(player, score, i)
                update()
                break
            }
        }
    }

    private fun insert(
        player: Player,
        score: Int,
        index: Int,
    ) {
        if (names[index] == player.name) {
            scores[index] = score
            return
        }
        var i: Int = SIZE - 2
        while (i >= index) {
            var name = names[i]
            if (name == player.name) {
                name = names[--i]
            }
            scores[i + 1] = scores[i]
            names[i + 1] = name
            i--
        }
        names[index] = player.name
        scores[index] = score
    }

    companion object {
        private const val SIZE = 10
        private val HUNTERS = BHScoreBoard()
        private val ROGUES = BHScoreBoard()

        fun init() {}

        fun update() {
            val buffer = ByteBuffer.allocate(500)
            for (i in 0 until SIZE) {
                buffer.putInt(HUNTERS.scores[i])
                ByteBufferUtils.putString(HUNTERS.names[i]!!, buffer)
            }
            for (i in 0 until SIZE) {
                buffer.putInt(ROGUES.scores[i])
                ByteBufferUtils.putString(ROGUES.names[i]!!, buffer)
            }
            buffer.flip()
        }

        val rogues: BHScoreBoard
            get() = ROGUES

        val hunters: BHScoreBoard
            get() = HUNTERS
    }
}
