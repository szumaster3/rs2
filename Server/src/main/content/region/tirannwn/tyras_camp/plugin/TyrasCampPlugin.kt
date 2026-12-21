package content.region.tirannwn.tyras_camp.plugin

import content.region.tirannwn.tyras_camp.dialogue.GeneralHiningDialogue
import content.region.tirannwn.tyras_camp.dialogue.QuarterMasterDialogue
import content.region.tirannwn.tyras_camp.dialogue.TyrasGuardDialogue
import content.region.tirannwn.tyras_camp.dialogue.TyrasGuardTentDialogue
import core.api.openDialogue
import core.api.sendDialogue
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.tools.END_DIALOGUE
import shared.consts.NPCs

class TyrasCampPlugin : InteractionListener {
    override fun defineListeners() {
        on(NPCs.REGICIDE_TYRAS_CAMP_GUARD_1203, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, TyrasGuardDialogue(), node.asNpc())
            return@on true
        }
        on(NPCs.REGICIDE_TYRAS_CAMP_TENT_GUARD_1206, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, TyrasGuardTentDialogue(), node.asNpc())
            return@on true
        }
        on(NPCs.QUARTERMASTER_1208, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, QuarterMasterDialogue(), node.asNpc())
            return@on true
        }
        on(NPCs.SAILING_TRANSPORT_TYRAS_GUARD_4649, IntType.NPC, "talk-to") { player, node ->
            sendMessage(player, "The guard seems too busy to talk.")
            return@on true
        }
        on(NPCs.REGICIDE_GENERAL_HINING_7121, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, GeneralHiningDialogue(), node.asNpc())
            return@on true
        }
    }
}