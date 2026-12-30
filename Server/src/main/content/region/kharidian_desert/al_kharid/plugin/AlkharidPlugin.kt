package content.region.kharidian_desert.al_kharid.plugin

import content.data.Quests
import content.region.kharidian_desert.al_kharid.dialogue.AablaDialogue
import content.region.kharidian_desert.al_kharid.dialogue.AlKharidHealDialogue
import content.region.kharidian_desert.al_kharid.dialogue.AliMorrisaneDialogue
import content.region.kharidian_desert.al_kharid.dialogue.AliTheFarmerDialogue
import content.region.kharidian_desert.al_kharid.dialogue.AliTheGuardDialogue
import content.region.kharidian_desert.al_kharid.dialogue.AliTheLeafletDialogue
import content.region.kharidian_desert.al_kharid.dialogue.AliTheSmithDialogue
import content.region.kharidian_desert.al_kharid.dialogue.AliTheTailorDialogue
import content.region.kharidian_desert.al_kharid.dialogue.BorderGuardDialogue
import content.region.kharidian_desert.al_kharid.dialogue.CaptainDaerkinDialogue
import content.region.kharidian_desert.al_kharid.dialogue.CaptainNintoDialogue
import content.region.kharidian_desert.al_kharid.dialogue.DommikDialogue
import content.region.kharidian_desert.al_kharid.dialogue.FadliDialogue
import content.region.kharidian_desert.al_kharid.dialogue.JaraahDialogue
import content.region.kharidian_desert.al_kharid.dialogue.LeafletInteractionDialogue
import content.region.kharidian_desert.al_kharid.dialogue.LouieLegsDialogue
import content.region.kharidian_desert.al_kharid.dialogue.RanaelDialogue
import content.region.kharidian_desert.al_kharid.dialogue.SabreenDialogue
import content.region.kharidian_desert.al_kharid.dialogue.ZekeDialogue
import core.api.*
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.map.RegionManager
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

class AlkharidPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles crossing the tollgate.
         */

        on(TOLL_GATES, IntType.SCENERY, "open", "pay-toll(10gp)") { player, node ->
            val door = node.asScenery()
            if (isQuestComplete(player, Quests.PRINCE_ALI_RESCUE.questName)) {
                crossTollGate(player, door.location, false)
            } else if (getUsedOption(player) == "pay-toll(10gp)") {
                crossTollGate(player, door.location, true)
            } else {
                val guard = RegionManager.getLocalNpcs(player, 5)
                    .filter { it.id == BORDER_GUARD && it.isActive }
                    .minByOrNull { it.location.getDistance(player.location) }
                val dialogue = BorderGuardDialogue(door.location)
                if (guard != null) openDialogue(player, dialogue, guard)
                else openDialogue(player, dialogue)
            }
            return@on true
        }

        /*
         * Handles options for Faldi NPC.
         */

        on(FADLI_NPC, IntType.NPC, "buy") { player, _ ->
            openNpcShop(player, NPCs.DUEL_FADLI_958)
            return@on true
        }

        on(FADLI_NPC, IntType.NPC, "bank", "collect") { player, _ ->
            val option = getUsedOption(player)
            when (option) {
                "bank" -> openBankAccount(player)
                else -> openGrandExchangeCollectionBox(player)
            }
            return@on true
        }

        /*
         * Handles taking the leaflet.
         */

        on(LEAFLET_DROPPER, IntType.NPC, "Take-flyer") { player, node ->

            if (inInventory(player, Items.AL_KHARID_FLYER_7922)) {
                sendNPCDialogue(player, node.id, "Are you trying to be funny or has age turned your brain to mush? You already have a flyer!", Chathead.CHILD_SUSPICIOUS)
                return@on true
            }

            if (freeSlots(player) == 0) {
                sendMessage(player, "You don't have enough inventory space.")
                return@on true
            }

            sendNPCDialogue(player, node.id, "Here! Take one and let me get back to work. I still have hundreds of these flyers to hand out, I wonder if Ali would notice if I quietly dumped them somewhere?", Chathead.CHILD_THINKING)
            addItem(player, Items.AL_KHARID_FLYER_7922, 1)
            return@on true
        }

        /*
         * Handles talking to NPCs around city.
         */

        on(BORDER_GUARD, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, BorderGuardDialogue(), node.asNpc())
            return@on true
        }

        on(HEALERS_NPC, IntType.NPC, "heal") { player, node ->
            openDialogue(player, AlKharidHealDialogue(false), node.asNpc())
            return@on true
        }

        on(NPCs.AABLA_959, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, AablaDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.FEUD_ALI_M_1862, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, AliMorrisaneDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ALI_THE_FARMER_2821, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, AliTheFarmerDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ALI_THE_GUARD_2823, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, AliTheGuardDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ALI_THE_LEAFLET_DROPPER_3680, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, AliTheLeafletDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ALI_THE_SMITH_2820, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, AliTheSmithDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ALI_THE_TAILOR_2822, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, AliTheTailorDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ALUFT_PILOT_NINTO_4594, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, CaptainNintoDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ALUFT_PILOT_DAERKIN_4595, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, CaptainDaerkinDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.DOMMIK_545, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, DommikDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.DUEL_FADLI_958, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, FadliDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.DUEL_JARAAH_962, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, JaraahDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.LOUIE_LEGS_542, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, LouieLegsDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.RANAEL_544, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, RanaelDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.SABREEN_960, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, SabreenDialogue(), node.asNpc())
            return@on true
        }

        on(NPCs.ZEKE_541, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, ZekeDialogue(), node.asNpc())
            return@on true
        }

        on(Items.AL_KHARID_FLYER_7922, IntType.ITEM, "read") { player, node ->
            player.dialogueInterpreter.sendItemMessage(node.id, "Come to the Al Kharid Market place! High quality", "produce at low, low prices! Show this flyer to a", "merchant for money off your next purchase,", "courtesy of Ali Morrisane!")
            sendMessage(player, "You notice that the money off voucher is out of date.")
            return@on true
        }

        onUseWith(IntType.NPC, Items.AL_KHARID_FLYER_7922, *LEAFLET_INTERACTION_NPC){ player, _, with->
            openDialogue(player,LeafletInteractionDialogue(with.id),with)
            return@onUseWith true
        }
    }

    companion object {
        private const val FADLI_NPC = NPCs.DUEL_FADLI_958
        private const val LEAFLET_DROPPER = NPCs.ALI_THE_LEAFLET_DROPPER_3680
        private val HEALERS_NPC = intArrayOf(NPCs.AABLA_959, NPCs.SABREEN_960, NPCs.SURGEON_GENERAL_TAFANI_961, NPCs.DUEL_JARAAH_962)
        private val TOLL_GATES = intArrayOf(Scenery.GATE_10565, Scenery.GATE_10566, Scenery.GATE_10567, Scenery.GATE_10568)
        private val NORMAL_GATE_IDS = intArrayOf(Scenery.GATE_35549, Scenery.GATE_10565, Scenery.GATE_10567)
        private val MIRRORED_GATE_IDS = intArrayOf(Scenery.GATE_35551, Scenery.GATE_10566, Scenery.GATE_10568)
        private const val BORDER_GUARD = NPCs.BORDER_GUARD_7912

        internal fun findTollGate(player: Player): Location? =
            RegionManager.getLocalScenery(player, 4)
                .filter { it.isActive && (it.id in NORMAL_GATE_IDS || it.id in MIRRORED_GATE_IDS) }
                .minByOrNull { it.location.getDistance(player.location) }?.location

        private fun findGateAt(location: Location, ids: IntArray): core.game.node.scenery.Scenery? =
            ids.asSequence().mapNotNull { id ->
                RegionManager.getObject(location.z, location.x, location.y, id)?.wrapper
            }.firstOrNull { it.location == location && it.isActive && it.id in ids }

        internal fun crossTollGate(player: Player, location: Location?, payToll: Boolean) {
            if (player.locks.isInteractionLocked()) return
            if (location == null || !player.location.withinDistance(location, 4)) {
                sendMessage(player, "You need to be closer to the gates.")
                return
            }
            val gate = findGateAt(location, NORMAL_GATE_IDS + MIRRORED_GATE_IDS) ?: return
            val normal = gate.id in NORMAL_GATE_IDS
            if (!normal && gate.id !in MIRRORED_GATE_IDS) return
            val otherIds = if (normal) MIRRORED_GATE_IDS else NORMAL_GATE_IDS
            val second = sequenceOf(
                location.transform(0, -1, 0), location.transform(0, 1, 0),
                location.transform(-1, 0, 0), location.transform(1, 0, 0),
            ).mapNotNull { findGateAt(it, otherIds) }.firstOrNull()
            if (second == null) {
                sendMessage(player, "The gates appear to be stuck.")
                return
            }

            val free = isQuestComplete(player, Quests.PRINCE_ALI_RESCUE.questName)
            if (!free && !payToll) return
            if (!free && !removeItem(player, Item(Items.COINS_995, 10))) {
                sendMessage(player, "You need 10 gold coins to pay the toll.")
                return
            }

            val opened = if (normal) Scenery.GATE_35550 else Scenery.GATE_35552
            val secondOpened = if (normal) Scenery.GATE_35552 else Scenery.GATE_35550
            if (!DoorActionHandler.handleAutowalkDoor(
                    player, gate, DoorActionHandler.getEndLocation(player, gate), second, opened, secondOpened,
                )) {
                if (!free) addItemOrDrop(player, Items.COINS_995, 10)
                sendMessage(player, "The gates appear to be stuck.")
                return
            }
            sendMessage(player, if (free) "The guards let you through for free."
                else "You quickly pay the 10 gold toll and go through the gates.")
        }

        val LEAFLET_INTERACTION_NPC = intArrayOf(
            NPCs.FEUD_ALI_M_1862,NPCs.VC_PARTYGUESTS_ALI_M_2961,
            NPCs.DOMMIK_545,NPCs.LOUIE_LEGS_542,NPCs.RANAEL_544,
            NPCs.ZEKE_541
        )
    }
}
