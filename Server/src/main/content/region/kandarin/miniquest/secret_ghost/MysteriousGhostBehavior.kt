package content.region.kandarin.miniquest.secret_ghost

import core.game.node.entity.npc.NPCBehavior
import shared.consts.NPCs

/**
 * The Curse of Zaros ghosts obstruct players when visible, but do not obstruct other NPCs.
 */
class MysteriousGhostBehavior : NPCBehavior(
    NPCs.MYSTERIOUS_GHOST_2381,
    NPCs.MYSTERIOUS_GHOST_2382,
    NPCs.MYSTERIOUS_GHOST_2383,
    NPCs.MYSTERIOUS_GHOST_2384,
    NPCs.MYSTERIOUS_GHOST_2385,
    NPCs.MYSTERIOUS_GHOST_2386,
    NPCs.MYSTERIOUS_GHOST_2387,
    NPCs.MYSTERIOUS_GHOST_2388,
    NPCs.MYSTERIOUS_GHOST_2389,
    NPCs.MYSTERIOUS_GHOST_2390,
    NPCs.MYSTERIOUS_GHOST_2391,
    NPCs.MYSTERIOUS_GHOST_2392,
    NPCs.MYSTERIOUS_GHOST_2393,
    NPCs.MYSTERIOUS_GHOST_2394,
    NPCs.MYSTERIOUS_GHOST_2395,
    NPCs.MYSTERIOUS_GHOST_2396,
) {
    override val blockPlayers = true
}
