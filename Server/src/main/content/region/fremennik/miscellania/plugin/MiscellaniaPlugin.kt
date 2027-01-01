package content.region.fremennik.miscellania.plugin

import content.region.fremennik.miscellania.dialogue.*
import core.api.*
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import shared.consts.NPCs
import shared.consts.Vars

/**
 * @author qmqz (original MiscCitizenGoodDayDialogue)
 */
class MiscellaniaPlugin : InteractionListener {

    companion object {
        internal fun isRuler(player: Player): Boolean =
            getVarp(player, Vars.VARP_QUEST_THRONE_OF_MISCELLANIA_PROGRESS_359) >= 100

        internal fun title(player: Player): String = when {
            isRuler(player) -> "Your Royal Highness"
            player.isMale -> "sir"
            else -> "madam"
        }

        private val MISC_CASTLE_NPC = intArrayOf(
            NPCs.ALRIK_1381,
            NPCs.BRODDI_1390,
            NPCs.EINAR_1380,
            NPCs.RAGNAR_1379,
            NPCs.RAGNVALD_1392,
            NPCs.RANNVEIG_1386,
            NPCs.THORA_1387,
            NPCs.THORHILD_1382,
            NPCs.VALGERD_1388
        )
        private val MISC_DUNG_NPC = intArrayOf(
            NPCs.INGRID_3926,
            NPCs.THORA_3927,
            NPCs.TJORVI_3925,
            NPCs.FERD_3937,
            NPCs.THORODIN_3936,
            NPCs.FULLANGR_3934,
            NPCs.RUNOLF_3924
        )
    }

    override fun defineListeners() {
        on(MISC_CASTLE_NPC, IntType.NPC, "talk-to") { player, node ->
            sendPlayerDialogue(player, "Hello.", Chathead.FRIENDLY)
            addDialogueAction(player) { _, button ->
                if (button > 0)
                    sendNPCDialogue(player, node.id, "Good day, ${title(player)}.")
            }
            return@on true
        }

        on(MISC_DUNG_NPC, IntType.NPC, "talk-to") { player, node ->
            when(node.id) {
                NPCs.FERD_3937 -> openDialogue(player, FerdDialogue(), node.asNpc())
                NPCs.THORODIN_3936 -> openDialogue(player, ThorodinDialogue(), node.asNpc())
                NPCs.FULLANGR_3934 -> openDialogue(player, FullangrDialogue(), node.asNpc())
                else -> {
                    sendPlayerDialogue(player, "Hello.", Chathead.FRIENDLY)
                    addDialogueAction(player) { _, button ->
                        if (button > 0)
                            sendNPCDialogue(player, node.id, "Good day, ${title(player)}.")
                    }
                }
            }
            return@on true
        }

        on(NPCs.MISC_FISHERMAN_1397, IntType.NPC, "talk-to") { player, node ->
            sendNPCDialogue(player, node.id, "Hello!")
            return@on true
        }

        on(NPCs.DERRIK_1376, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, DerrikDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.MISC_SAILOR_1385, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, MiscellaniaSailorDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.RUNA_3920, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, RunaDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.HALLA_3921, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, HallaDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.FINN_3922, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, FinnDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.OSVALD_3923, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, OsvaldDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ALVISS_3933, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, AlvissDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.JARI_3935, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, JariDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.DONAL_3938, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, DonalDialogue(), node.asNpc())
            return@on true
        }

        on(intArrayOf(NPCs.MISC_LUMBERJACK_1395,NPCs.MISC_ETC_CARPENTER_3916,NPCs.MISC_ETC_FARMER_3917), IntType.NPC, "talk-to") { player, node ->
            sendNPCDialogue(player, node.id, "Hey! This is the Queen's farm. You'll need her approval to make use of it.")
            return@on true
        }

        on(NPCs.GREENGROCER_1394, IntType.NPC, "talk-to") { player, node ->
            if (!isRuler(player)) {
                sendNPCDialogueLines(player, node.id, Chathead.NEUTRAL, false, "Welcome, ${if (player.isMale) "Sir" else "Madam"}.", "I sell only the finest and freshest vegetables!")
            } else {
                sendNPCDialogueLines(player, node.id, Chathead.NEUTRAL, false, "Welcome, Your Royal Highness.", "I sell only the finest and freshest vegetables.")
            }
            addDialogueAction(player) { _, button ->
                if (button > 0)
                    openNpcShop(player, node.id)
            }
            return@on true
        }
    }
}
