package content.global.skill.magic.iface

import core.api.*
import core.cache.def.impl.DataMap
import core.cache.def.impl.Struct
import core.game.component.Component
import core.game.dialogue.DialogueInterpreter
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import shared.consts.Components
import shared.consts.NPCs
import shared.consts.Vars

/**
 * Handles the NPC Contact selector.
 * @author szu
 */
class NPCContactInterface : InterfaceListener {

    override fun defineInterfaceListeners() {
        onClose(INTERFACE_ID) { player, _ ->
            removeAttribute(player, CALLER)
            return@onClose true
        }

        onNative(INTERFACE_ID, PORTRAITS) { player, component, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || player.interfaceManager.opened !== component) return@onNative false
            val caller = player.getAttribute<(() -> Boolean)?>(CALLER, null) ?: return@onNative false
            val structId = DataMap.get(CONTACT_ENUM).dataStore[slot] as? Int ?: return@onNative false
            val npcId = resolveContact(player, structId) ?: return@onNative false
            if (npcId != RANDOM && npcId != CYRISUS && !DialogueInterpreter.contains(npcId)) return@onNative false
            if (!player.interfaceManager.close()) return@onNative false
            if (!caller()) return@onNative true

            when (npcId) {
                RANDOM -> NPCContactDialogue.open(player, NPCContactDialogue.randomContact(player))
                CYRISUS -> NPCContactDialogue.open(player, NPCContactDialogue.Contact.CYRISUS)
                else -> openDialogue(player, npcId, NPC(npcId, Location(0, 0)))
            }
            return@onNative true
        }
    }

    companion object {
        const val INTERFACE_ID = Components.QUEST_LUNAR_CONTACT_NPC_SPELL_V2_88
        private const val PORTRAITS = 22
        private const val CONTACT_ENUM = 869
        private const val CALLER = "contact-caller"
        private const val RANDOM = -1
        private const val CYRISUS = NPCs.LUC2_CYRISUS_MELEE_8279
        private val SPEAK_MASK = IfaceSettingsBuilder().enableOption(0).build()

        fun open(player: Player, cast: () -> Boolean) {
            val component = Component(INTERFACE_ID)
            component.afterOpen = {
                player.setAttribute(CALLER, cast)
                for ((slot, value) in DataMap.get(CONTACT_ENUM).dataStore) {
                    val npcId = (value as? Int)?.let { resolveContact(player, it) }
                    val available =
                        npcId != null && (npcId == RANDOM || npcId == CYRISUS || DialogueInterpreter.contains(npcId))
                    sendIfaceSettings(player, if (available) SPEAK_MASK else 0, PORTRAITS, INTERFACE_ID, slot, slot)
                }
            }
            player.interfaceManager.open(component)
        }

        private fun resolveContact(player: Player, structId: Int): Int? {
            if (Struct.get(structId).getParam(935, null as String?) == null) return null
            return when (structId) {
                935 -> NPCs.HONEST_JIMMY_4362.takeIf { getStatLevel(player, Skills.COOKING) >= 40 }
                936 -> NPCs.HANDSAND_BERT_3108.takeIf { getVarbit(player, Vars.VARBIT_QUEST_THE_HAND_IN_THE_SAND_PROGRESS_1527) >= 160 }
                937 -> NPCs.MISC_ADVISOR_GHRIM_1375.takeIf { getVarp(player, Vars.VARP_QUEST_THRONE_OF_MISCELLANIA_PROGRESS_359) >= 100 }
                938 -> if (getVarbit(player, Vars.VARBIT_QUEST_WHILE_GUTHIX_SLEEPS_PROGRESS_5491) > 370) NPCs.SLAYER_MASTER_1_SPRIA_8462 else NPCs.TURAEL_8273
                939 -> NPCs.LANTHUS_1526
                940 -> NPCs.SMKI_SUMONA_MULTI_7780.takeIf { getVarbit(player, Vars.VARBIT_ICTHLARIN_S_LITTLE_HELPER_PROGRESS_418) >= 26 }
                941 -> if (getVarbit(player, 5525) == 1) NPCs.SLAYER_MASTER_2_ACHTRYN_8465 else NPCs.SLAYER_MASTER_2_MAZCHNA_LUC_8274
                942 -> if (getVarbit(player, Vars.VARBIT_QUEST_WHILE_GUTHIX_SLEEPS_PROGRESS_5491) > 370) NPCs.SLAYER_MASTER_5_LAPALOK_8467 else NPCs.SLAYER_MASTER_5_DURADEL_LUC_8275
                943 -> NPCs.VANNAKA_1597
                944 -> NPCs.MURPHY_NORMAL_464.takeIf { getStatLevel(player, Skills.FISHING) >= 15 }
                945 -> NPCs.CHAELDAR_1598
                946 -> CYRISUS.takeIf { getVarbit(player, Vars.VARBIT_QUEST_DREAM_MENTOR_PROGRESS_3618) >= 16 && getVarbit(player, 5550) != 1 }
                947 -> if (getVarbit(player, Vars.VARBIT_QUEST_COLD_WAR_PROGRESS_3293) < 135) null else if (getVarbit(player, 6180) == 140) NPCs.CHUCK_8678 else NPCs.PENG_LARRY_ZOO_5424
                948 -> NPCs.SLAYER_MASTER_6_KURADAL_9085
                949 -> RANDOM.takeIf { getVarbit(player, Vars.VARBIT_QUEST_DREAM_MENTOR_PROGRESS_3618) >= 28 }
                950 -> NPCs.RCU_ZAMMY_MAGE2_2262.takeIf { getVarp(player, Vars.VARP_ENTER_THE_ABYSS_PROGRESS_492) >= 4 }
                else -> null
            }
        }
    }
}
