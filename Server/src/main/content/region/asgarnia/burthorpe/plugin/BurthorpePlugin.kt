package content.region.asgarnia.burthorpe.plugin

import content.global.plugins.`object`.ObjectManagerPlugin
import content.region.asgarnia.burthorpe.dialogue.*
import core.api.*
import core.game.dialogue.Chathead
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * @author ovenbread (original BurthorpeBusySoldierListener)
 */
class BurthorpePlugin : InteractionListener {

    companion object {
        private const val BENEDICT = NPCs.EMERALD_BENEDICT_2271
        private const val MARTIN = NPCs.MARTIN_THWAIT_2270
        private const val STAIRS_1 = Scenery.STAIRS_4624
        private const val STAIRS_2 = Scenery.STAIRS_4627
        private val THIEVING_GUILD_PASSAGE = intArrayOf(Scenery.TRAPDOOR_7257, Scenery.PASSAGEWAY_7258)
        private val BURTHORPE_NPC_IDS = intArrayOf(NPCs.BREOCA_1084, NPCs.CEOLBURG_1089, NPCs.OCGA_1085, NPCs.HILD_1090, NPCs.HYGD_1088)
    }

    override fun defineListeners() {
        /*
         * Handles entering through the Thieving Guild passage.
         */

        on(THIEVING_GUILD_PASSAGE, IntType.SCENERY, "enter") { player, node ->
            if (node.id == Scenery.TRAPDOOR_7257) {
                teleport(player, Location(3061, 4985, 1))
            } else {
                teleport(player, Location(2906, 3537, 0))
            }
            return@on true
        }

        /*
         * Handles climbing up/down set of stairs.
         */

        on(STAIRS_1, IntType.SCENERY, "climb-down") { player, _ ->
            ClimbActionHandler.climb(player, null, Location(2205, 4934, 1))
            return@on true
        }
        on(STAIRS_2, IntType.SCENERY, "climb-up") { player, _ ->
            ClimbActionHandler.climb(player, null, Location(2899, 3565, 0))
            return@on true
        }

        /*
         * Handles banking interaction with Benedict.
         */

        on(BENEDICT, IntType.NPC, "bank") { player, _ ->
            openBankAccount(player)
            return@on true
        }

        /*
         * Handles collecting items from the Grand Exchange collection box via Benedict NPC.
         */

        on(BENEDICT, IntType.NPC, "collect") { player, _ ->
            openGrandExchangeCollectionBox(player)
            return@on true
        }

        /*
         * Handles dunstan drawer interaction (Treasure trail).
         */

        on(Scenery.DRAWERS_350, IntType.SCENERY, "open") { player, node ->
            val location = node.location
            if (location.z != 0 || location.x !in 2920..2922 || location.y !in 3576..3578) {
                return@on ObjectManagerPlugin().handle(player, node, "open")
            }
            val hasClue = inInventory(player, Items.CLUE_SCROLL_10236)
            val hasKey = inInventory(player, Items.KEY_2836)

            if (hasClue && hasKey) {
                if (removeItem(player, Items.KEY_2836)) {
                    replaceScenery(node.asScenery(), Scenery.DRAWERS_351, 80, node.location)
                } else {
                    sendMessage(player, "The chest is locked.")
                }
            } else {
                sendMessage(player, "The chest is locked.")
            }

            return@on true
        }

        on(Scenery.DRAWERS_351, IntType.SCENERY, "shut") { player, node ->
            val location = node.location
            if (location.z != 0 || location.x !in 2920..2922 || location.y !in 3576..3578) {
                return@on ObjectManagerPlugin().handle(player, node, "shut")
            }
            replaceScenery(node.asScenery(), Scenery.DRAWERS_350, -1)
            return@on true
        }

        /*
         * Handles trading with Martin Thwait.
         */

        on(MARTIN, IntType.NPC, "trade") { player, _ ->
            val thievingLevel = getStatLevel(player, Skills.THIEVING)
            val agilityLevel = getStatLevel(player, Skills.AGILITY)

            if (thievingLevel < 50 || agilityLevel < 50) {
                val skillMessage = when {
                    thievingLevel < 50 && agilityLevel < 50 -> "Thieving and Agility"
                    thievingLevel < 50 -> "Thieving"
                    else -> "Agility"
                }

                sendNPCDialogue(
                    player,
                    NPCs.MARTIN_THWAIT_2270,
                    "Sorry, mate. Train up your $skillMessage skill to at least 50 and I might be able to help you out.",
                    Chathead.HALF_GUILTY,
                )
            } else {
                openNpcShop(player, NPCs.MARTIN_THWAIT_2270)
            }
            return@on true
        }

        /*
         * Handles dialogue when talking to Sergeants.
         */

        on(NPCs.DEATH_IG_SERGEANT_DRILLING_1061, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The Sergeant is busy training the soldiers.")
            return@on true
        }
        on(NPCs.DEATH_IG_SERGEANT_TRAINING_1062, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The Sergeant is busy training the soldiers.")
            return@on true
        }

        /*
         * Handles dialogue when talking to soldiers.
         */

        on(NPCs.SOLDIER_1063, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The soldier is busy training.")
            return@on true
        }
        on(NPCs.SOLDIER_1064, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The soldier is busy training.")
            return@on true
        }
        on(NPCs.SOLDIER_1066, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The soldier is busy eating.")
            return@on true
        }
        on(NPCs.SOLDIER_1067, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The soldier is busy eating.")
            return@on true
        }
        on(NPCs.SOLDIER_1068, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The soldier is busy eating.")
            return@on true
        }

        /*
         * Handles dialogue when talking to archers.
         */

        on(NPCs.DEATH_ARCHER1_1073, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The archer won't talk whilst on duty.")
            return@on true
        }
        on(NPCs.DEATH_ARCHER2_1074, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The archer won't talk whilst on duty.")
            return@on true
        }

        /*
         * Handles talking to guards.
         */

        on(NPCs.DEATH_GUARD1_1076, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The guard won't talk whilst on duty.")
            return@on true
        }
        on(NPCs.DEATH_GUARD2_1077, IntType.NPC, "talk-to") { player, _ ->
            sendDialogue(player, "The guard won't talk whilst on duty.")
            return@on true
        }

        /*
         * Handles talking to citizens.
         */

        on(BURTHORPE_NPC_IDS, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, BurthorpeNPCDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.BERNALD_2580, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, BernaldDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.SOLDIER_1065, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, BurthorpeSoldierDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.EADBURG_1072, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, EadburgDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.HELEMOS_797, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, HelemosDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.PENDA_1087, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, PendaDialogue(), node.asNpc())
            return@on true
        }

        on(intArrayOf(NPCs.SAM_1357, NPCs.RACHAEL_1358), IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, RachaelDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.DEATH_SERVANT1_1081, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, ServantDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.TOSTIG_1079, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, TostigDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.WISTAN_1083, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, WistanDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.TWOCATS_UNFERTH_BALD_2655, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, UnferthDialogue(), node.asNpc())
            return@on true
        }

    }

}
