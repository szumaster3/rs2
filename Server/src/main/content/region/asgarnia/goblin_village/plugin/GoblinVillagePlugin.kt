package content.region.asgarnia.goblin_village.plugin

import content.region.asgarnia.goblin_village.dialogue.GoblinVillageGuardDialogue
import core.api.openDialogue
import core.api.sendNPCDialogue
import core.api.sendPlainDialogue
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.combat.DeathTask
import core.game.world.map.RegionManager.getLocalNpcs
import shared.consts.NPCs
import shared.consts.Scenery

class GoblinVillagePlugin: InteractionListener {

    override fun defineListeners() {

        /*
         * Handles interaction with goblin at Tree gnome village labyrinth.
         */

        on(NPCs.GOBLIN_444, IntType.NPC, "Talk-To") { player, _ ->
            sendNPCDialogue(player, NPCs.GOBLIN_444, "Go away, human!", Chathead.OLD_ANGRY1)
            return@on true
        }

        /*
         * Handles showing current population at Goblin Village.
         */

        on(Scenery.SIGNPOST_31301, IntType.SCENERY, "read") { player, _ ->
            var population = 3
            val localNPC = getLocalNpcs(player, 50)
            for (n in localNPC) {
                if (n.name == "Goblin" && !DeathTask.isDead(n)) {
                    population++
                }
            }
            sendPlainDialogue(player, false, "Welcome to Goblin Village.", "Current population: $population")
            return@on true
        }

        /*
         * Handles talking to NPCs around village.
         */

        on(NPCs.FALADOR_DORIC_AREA_GUARD_3241, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, GoblinVillageGuardDialogue(), node.asNpc())
            return@on true
        }
    }
}
