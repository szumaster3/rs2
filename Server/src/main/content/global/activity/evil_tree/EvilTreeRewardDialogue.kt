package content.global.activity.evil_tree

import core.api.getItemName
import core.api.sendItemDialogue
import core.api.sendMessage
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

internal class EvilTreeRewardDialogue(
    private val log: Int,
    private val logCount: Int,
    private val extra: Int,
    private val coins: Int,
    seconds: Int,
    private val fromTrunk: Boolean,
    private val speaker: Int = NPCs.EVILTREE_LEPRECHAUN_418,
) : DialogueFile() {
    private val duration = when {
        seconds < 60 -> "$seconds seconds"
        seconds % 60 != 0 -> "${seconds / 60}m ${seconds % 60}s"
        seconds == 60 -> "1 minute"
        else -> "${seconds / 60} minutes"
    }

    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            0 -> {
                val intro = if (fromTrunk) "Inside the hollow stump you found" else "The leprechaun gives you"
                val logs = getItemName(log).lowercase().let { if (logCount == 1) it.removeSuffix("s") else it }
                val bonus = if (extra == Items.BIRDS_NEST_5073) "nest" else getItemName(extra).lowercase()
                val gold = if (coins == 1) "1 gold coin" else "$coins gold coins"
                sendItemDialogue(p, log, "$intro: $logCount $logs, 1 $bonus and $gold.")
                stage = 1
            }
            1 -> {
                sendMessage(p, "The leprechaun snaps their fingers, and you are granted magical log-banking ability for the next $duration.")
                val address = if (p.isMale) "lad" else "lass"
                npc(speaker, Chathead.FRIENDLY,
                    "Thanks for ya help, $address! For the next $duration, if ya",
                    "got a full inventory, any regular, oak, willow, maple, yew",
                    "or magic logs ya get I'll teleport straight to ya bank.",
                    "Honest, guv!")
                stage = 2
            }
            2 -> {
                npc(speaker, Chathead.FRIENDLY,
                    "I'll also sort some magic out, makin' ya less likely to fell",
                    "regular, oak, willow, maple, yew or magic trees, but this'll",
                    "only work on trees ya find on ya wanderin', not ones",
                    "ya've grown yarself.")
                stage = 3
            }
            3 -> {
                player(Chathead.FRIENDLY, "Thanks!")
                stage = END_DIALOGUE
            }
            else -> end()
        }
    }
}
