package content.region.misthalin.lumbridge.dialogue

import core.api.forceWalk
import core.api.sendChat
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.PlayerPlayTime
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs
import java.util.concurrent.TimeUnit

/**
 * Represents the Hans dialogue.
 */
@Initializable
class HansDialogue(player: Player? = null) : Dialogue(player) {

    private fun formatPlayTime(millis: Long): String {
        val days = TimeUnit.MILLISECONDS.toDays(millis)
        val hours = TimeUnit.MILLISECONDS.toHours(millis) % 24
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        return "%d days, %d hours, %d minutes".format(days, hours, minutes)
    }

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.NEUTRAL, "Hello. What are you doing here?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                options("I'm looking for whoever is in charge of this place.", "I have come to kill everyone in this castle!", "I don't know. I'm lost. Where am I?", "Have you been here as long as me?").also { stage++ }
            }

            1 -> {
                when (buttonId) {
                    1 -> {
                        npc(Chathead.NEUTRAL, "Who, the Duke? He's in his study, on the first floor.")
                        stage = END_DIALOGUE
                    }

                    2 -> {
                        sendChat(npc, "Help! Help!")
                        forceWalk(npc, npc.location.transform(npc!!.direction.opposite, 1), "direct")
                        end()
                    }

                    3 -> {
                        npc(Chathead.NEUTRAL, "You are in Lumbridge Castle.")
                        stage = END_DIALOGUE
                    }

                    4 -> {
                        npcl(Chathead.NEUTRAL, "I've been patrolling this castle for years, I remember you...")
                        stage++
                    }
                }
            }

            2 -> {
                val timePlayed = PlayerPlayTime.elapsedMillis(player)
                val lastLogin = player.details.lastLogin

                val totalPlayTime = formatPlayTime(timePlayed)

                val diff = System.currentTimeMillis() - lastLogin
                val safeDiff = if (diff >= 0) diff else 0L
                val timeSinceLastLogin = formatPlayTime(safeDiff) + " ago"

                npcl(Chathead.THINKING, "You've spent $totalPlayTime in the world since you arrived $timeSinceLastLogin.")
                stage++
            }

            3 -> {
                player(Chathead.ASKING, "You must be old then?")
                stage++
            }

            4 -> {
                npc(Chathead.LAUGH, "Haha, you could say I'm quite the veteran of these lands.", "Yes, I've been here a fair while...")
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.HANS_0)
}
