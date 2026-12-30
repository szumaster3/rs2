package content.global.ame.event.prison_pete

import core.game.node.entity.npc.NPCBehavior
import shared.consts.NPCs

/**
 * Prevents players from walking through Prison Pete in ScapeRune.
 */
class PrisonPeteBehavior : NPCBehavior(NPCs.PRISONPETE_BALLOON_L_3118) {
    override val blockPlayers = true
}
