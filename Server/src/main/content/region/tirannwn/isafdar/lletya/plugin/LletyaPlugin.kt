package content.region.tirannwn.isafdar.lletya.plugin

import content.region.tirannwn.isafdar.lletya.dialogue.*
import core.api.openDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.NPCs

class LletyaPlugin : InteractionListener {

    override fun defineListeners() {

        on(NPCs.ARIANWYN_1202, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, ArianwynDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ARVEL_2365, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, ArvelDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.DALLDAV_2356, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, DalldavDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.EOIN_2368, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, EoinDialogue(), node.asNpc())
            return@on true
        }

        on(intArrayOf(NPCs.EUDAV_2352, NPCs.GETHIN_2357), IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, EudavDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.GOREU_2363, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, GoreuDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ILFEEN_1777, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, IlfeenDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.IONA_2369, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, IonaDialouge(), node.asNpc())
            return@on true
        }

        on(NPCs.KELYN_2367, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, KelynDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.MAWRTH_2366, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, MawrthDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ORONWEN_2353, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, OronwenDialogue(), node.asNpc())
            return@on true
        }
    }
}