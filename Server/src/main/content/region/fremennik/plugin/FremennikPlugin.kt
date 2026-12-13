package content.region.fremennik.plugin

import content.data.Quests
import content.region.fremennik.dialogue.JarvaldTravelDialogue
import content.region.fremennik.rellekka.plugin.FremennikBoat
import content.region.fremennik.rellekka.plugin.Travel
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.world.map.Location
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * Handles Fremennik region travel options.
 */
class FremennikPlugin : InteractionListener {
    override fun defineListeners() {

        /*
         * Handles travel between Rellekka and Neitiznot.
         */

        on(NPCs.MARIA_GUNNARS_5508, IntType.NPC, "travel-neitiznot") { player, _ ->
            if (!requireQuest(player, Quests.THE_FREMENNIK_TRIALS.questName, "")) return@on true
            FremennikBoat.sail(player, Travel.RELLEKKA_TO_NEITIZNOT)
            return@on true
        }

        /*
         * Handles travel between Neitiznot and Rellekka.
         */

        on(NPCs.MARIA_GUNNARS_5507, IntType.NPC, "travel-rellekka") { player, _ ->
            FremennikBoat.sail(player, Travel.NEITIZNOT_TO_RELLEKKA)
            return@on true
        }

        /*
         * Handles travel between Rellekka and Jatizso.
         */

        on(NPCs.MORD_GUNNARS_5481, IntType.NPC, "travel-jatizso") { player, _ ->
            if (!requireQuest(player, Quests.THE_FREMENNIK_TRIALS.questName, "")) return@on true
            FremennikBoat.sail(player, Travel.RELLEKKA_TO_JATIZSO)
            return@on true
        }

        /*
         * Handles travel between Jatizso and Rellekka.
         */

        on(NPCs.MORD_GUNNARS_5482, IntType.NPC, "travel-rellekka") { player, _ ->
            FremennikBoat.sail(player, Travel.JATIZSO_TO_RELLEKKA)
            return@on true
        }

        /*
         * Handles travel between Rellekka and Miscellania.
         */

        on(NPCs.MISC_SAILOR_1385, IntType.NPC, "travel-rellekka") { player, _ ->
            if (!requireQuest(player, Quests.THE_FREMENNIK_TRIALS.questName, "")) return@on true
            FremennikBoat.sail(player, Travel.RELLEKKA_TO_MISC)
            return@on true
        }

        /*
         * Handles travel between Miscellania and Rellekka.
         */

        on(NPCs.VIKING_SAILOR_1304, IntType.NPC, "travel-miscellania") { player, _ ->
            if (!requireQuest(player, Quests.THE_FREMENNIK_TRIALS.questName, "")) return@on true
            FremennikBoat.sail(player, Travel.MISC_TO_RELLEKKA)
            return@on true
        }

        /*
         * Handles travel between Iceberg and Rellekka.
         */

        on(Scenery.BOAT_21175, IntType.SCENERY, "travel") { player, obj ->
            if (obj.location == Location(2654, 3985, 1)) {
                FremennikBoat.sail(player, Travel.ICEBERG_TO_RELLEKKA)
            }
            return@on true
        }

        /*
         * Handles travel between Rellekka and Iceberg.
         */

        on(Scenery.BOAT_21176, IntType.SCENERY, "travel", "iceberg") { player, obj ->
            val option = getUsedOption(player)
            if (obj.location == Location(2708, 3732)) {
                if (option.equals("iceberg", true)) {
                    FremennikBoat.sail(player, Travel.RELLEKKA_TO_ICEBERG)
                } else {
                    setTitle(player, 2)
                    sendOptions(player, "Where would you like to travel?", "Iceberg", "Stay here")
                    addDialogueAction(player) { _, button ->
                        if (button == 1) FremennikBoat.sail(player, Travel.RELLEKKA_TO_ICEBERG)
                        else closeDialogue(player)
                    }
                }
            }
            return@on true
        }

        /*
         * Handles travel between Waterbirth Island and Rellekka.
         */

        on(intArrayOf(NPCs.JARVALD_2435, NPCs.JARVALD_2437), IntType.NPC, "travel-waterbirth") { player, _ ->
            openDialogue(player, JarvaldTravelDialogue(NPCs.JARVALD_2437))
            return@on true
        }

        on(NPCs.JARVALD_2438, IntType.NPC, "travel-rellekka") { player, _ ->
            openDialogue(player, JarvaldTravelDialogue(NPCs.JARVALD_2438))
            return@on true
        }
    }

}
