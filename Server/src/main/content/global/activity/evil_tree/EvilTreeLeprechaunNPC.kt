package content.global.activity.evil_tree

import core.game.node.entity.npc.NPC
import shared.consts.NPCs
import core.tools.secondsToTicks

internal class EvilTreeLeprechaunNPC(val event: EvilTreeEvent) : NPC(
    if (event.stage == 6) NPCs.EVILTREE_LEPRECHAUN_418 else NPCs.EVILTREE_LEPRECHAUN_RUN_419
) {
    private var nextChat = 0

    fun encourage(now: Int) {
        val line = nextOverhead(now) ?: return
        sendChat(line)
    }

    fun nextOverhead(now: Int): String? {
        if (event.stage != 5 || now < nextChat) return null
        val first = nextChat == 0
        nextChat = now + secondsToTicks((20..40).random())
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
