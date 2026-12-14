package content.global.activity.eviltree

import core.game.node.entity.npc.NPC
import shared.consts.NPCs

internal class EvilTreeLeprechaunNPC(val event: EvilTreeEvent) : NPC(
    if (event.stage == 6) NPCs.EVILTREE_LEPRECHAUN_418 else NPCs.EVILTREE_LEPRECHAUN_RUN_419
) {
    private var nextChat = 0L

    fun encourage(now: Long) {
        val line = nextOverhead(now) ?: return
        sendChat(line)
    }

    fun nextOverhead(now: Long): String? {
        if (event.stage != 5 || now < nextChat) return null
        val first = nextChat == 0L
        nextChat = now + (20..40).random() * 1000L
        if (first) return null
        return (if (event.hp <= 2500) finishing else fighting).random()
    }

    private companion object {
        val fighting = listOf("Why does this always 'appen to me?!", "Ooh! 'E's a nasty one!")
        val finishing = listOf(
            "Don't stop choppin'!", "It's on its last legs! I mean... roots!",
            "The end is nigh!", "You can do it!",
        )
    }
}
