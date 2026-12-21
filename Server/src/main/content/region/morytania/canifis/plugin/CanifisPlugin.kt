package content.region.morytania.canifis.plugin

import content.region.morytania.canifis.dialogue.BarkerDialogue
import content.region.morytania.canifis.dialogue.FidelioDialogue
import content.region.morytania.canifis.dialogue.RoavarDialogue
import content.region.morytania.canifis.dialogue.RufusDialogue
import content.region.morytania.canifis.dialogue.SbottDialogue
import content.region.morytania.canifis.dialogue.VanstromKlauseDialogue
import core.api.openDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.NPCs

class CanifisPlugin : InteractionListener {

    override fun defineListeners() {
        on(NPCs.BARKER_1039, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, BarkerDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.FIDELIO_1040, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, FidelioDialogue(), node.asNpc())
            return@on true
        }
        on(NPCs.ROAVAR_1042, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, RoavarDialogue(), node.asNpc())
            return@on true
        }
        on(NPCs.RUFUS_1038, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, RufusDialogue(), node.asNpc())
            return@on true
        }
        on(NPCs.SBOTT_1041, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, SbottDialogue(), node.asNpc())
            return@on true
        }
        on(intArrayOf(2020, NPCs.ROUTE_VANSTROM_KLAUSE_SITTING_1577), IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, VanstromKlauseDialogue(), node.asNpc())
            return@on true
        }
    }
}