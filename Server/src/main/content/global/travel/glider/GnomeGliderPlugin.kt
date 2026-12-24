package content.global.travel.glider

import content.data.Quests
import content.global.travel.glider.GnomeGliderPlugin.Companion.canUseGlider

import core.api.*
import core.api.utils.PlayerCamera
import core.game.component.Component
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.CameraContext
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.NPCs
import shared.consts.Vars

private const val ACTIVE_FLIGHT = "glider:flight"

enum class GnomeGlider(val button: Int, val location: Location, val config: Int, val npc: Int) {
    CRASH_ISLAND(14, Location(2894, 2726, 0), 8, NPCs.CAPTAIN_ERRDO_3811),
    // Jungle
    GANDIUS(15, Location(2972, 2969, 0), 8, NPCs.CAPTAIN_KLEMFOODLE_3812),
    // The Guardian Tree
    TA_QUIR_PRIW(16, Location(2465, 3501, 3), 9, NPCs.CAPTAIN_DALBUR_3809),
    // Big Rocks
    SINDARPOS(17, Location(2848, 3497, 0), 1, NPCs.CAPTAIN_BLEEMADGE_3810),
    // Man City
    LEMANTO_ADRA(18, Location(3321, 3427, 0), 3, NPCs.CAPTAIN_ERRDO_3811),
    // No Grass
    KAR_HEWO(19, Location(3278, 3212, 0), 4, NPCs.CAPTAIN_KLEMFOODLE_3812),
    // Stupid Man Lands
    LEMANTOLLY_UNDRI(20, Location(2544, 2970, 0), 10, NPCs.GNORMADIUM_AVLAFRIM_1800);
    // Stupid Monkey Lands
    // OOKOOKOLLY_UNDRI(-1, Location.create(2390, 9886, 0), 11, NPCs.DAERO_1407);

    companion object {
        private val byNpc = values().reversed().associateBy { it.npc }
        private val byButton = values().associateBy { it.button }

        fun sendConfig(npc: NPC?, player: Player) {
            npc?.id?.let { id ->
                forNpc(id)?.let { g ->
                    setVarp(player, Vars.VARP_IFACE_GLIDER_CONFIG_153, g.config)
                }
            }
        }
        private fun forNpc(npcId: Int): GnomeGlider? = byNpc[npcId]
        fun forButtonId(id: Int): GnomeGlider? = byButton[id]
    }
}

/**
 * @author 'Vexia (original GliderPlugin)
 * @author 'Vexia (original Gliders)
 */
class GnomeGliderPlugin : InteractionListener, InterfaceListener {

    companion object {
        private val CAPTAIN_NPC_ID = intArrayOf(
            NPCs.CAPTAIN_DALBUR_3809,
            NPCs.CAPTAIN_BLEEMADGE_3810,
            NPCs.CAPTAIN_ERRDO_3811,
            NPCs.CAPTAIN_KLEMFOODLE_3812
        )

        fun canUseGlider(player: Player, npcId: Int): Boolean =
            when (npcId) {
                NPCs.CAPTAIN_ERRDO_3811 ->
                    getQuestStage(player, Quests.THE_GRAND_TREE.questName) >= 55

                else ->
                    isQuestComplete(player, Quests.THE_GRAND_TREE.questName)
            }
    }


    override fun defineListeners() {

        /*
         * Handles glider configs.
         */

        on(CAPTAIN_NPC_ID, IntType.NPC, "glider") { player, npc ->
            if (canUseGlider(player, npc.id)) {
                openInterface(player, Components.GLIDERMAP_138)
            } else {
                sendMessage(player, "You must complete The Grand Tree Quest to access the gnome glider.")
            }
            return@on true
        }

        /*
         * Handling a conversation with the captain npcs.
         */

        on(CAPTAIN_NPC_ID, IntType.NPC, "talk-to") { player, node ->
            node.asNpc()?.let { npc ->
                openDialogue(player, GnomeCaptainDialogue(), npc)
            }
            return@on true
        }
    }

    override fun defineInterfaceListeners() {
        onOpen(Components.GLIDERMAP_138) { player, _ ->
            setVarp(player, Vars.VARP_IFACE_GLIDER_CONFIG_153, 0)
            return@onOpen true
        }
        onNative(Components.GLIDERMAP_138) { player, component, operation, buttonID, _, _ ->
            if (operation != 0 || buttonID !in 15..20 || player.interfaceManager.opened !== component) return@onNative false
            if (player.getAttribute<GliderPulse?>(ACTIVE_FLIGHT, null) != null) return@onNative true
            val glider = GnomeGlider.forButtonId(buttonID) ?: return@onNative false
            val location = player.location
            if (location.regionId == glider.location.regionId && location.z == glider.location.z) {
                sendMessage(player, "You are already at this destination.")
                return@onNative true
            }
            submitWorldPulse(GliderPulse(1, player, glider))
            return@onNative true
        }
        onClose(Components.GLIDERMAP_138) { player, _ ->
            player.getAttribute<GliderPulse?>(ACTIVE_FLIGHT, null) == null
        }
    }
}

class GliderPulse(
    delay: Int,
    private val player: Player,
    private val glider: GnomeGlider,
) : Pulse(delay, player) {

    private var count = 0
    private val map = player.interfaceManager.opened
    private val session = player.session
    private var tabsRemoved = false
    private var minimapDisabled = false
    private var cameraShaken = false
    private var fade: Component? = null

    init {
        if (map?.id == Components.GLIDERMAP_138 && player.getAttribute<GliderPulse?>(ACTIVE_FLIGHT, null) == null) {
            player.setAttribute(ACTIVE_FLIGHT, this)
            lock(player, 100)
        }
    }

    override fun pulse(): Boolean {
        if (player.getAttribute<GliderPulse?>(ACTIVE_FLIGHT, null) !== this ||
            player.session !== session || player.interfaceManager.opened !== map) return true
        val crash = glider == GnomeGlider.LEMANTO_ADRA

        when (count) {
            0 -> {
                tabsRemoved = true
                removeAllTabs(player)
            }
            1 -> {
                setVarp(player, Vars.VARP_IFACE_GLIDER_CONFIG_153, glider.config)
                minimapDisabled = true
                setMinimapState(player, 2)
            }
            2 -> if (crash) {
                cameraShaken = true
                PacketRepository.send(
                    Encoders578.CAMERA_VIEW_PACKET,
                    CameraContext(player, CameraContext.CameraType.SHAKE, 4, 4, 1200, 4, 4)
                )
                sendMessage(player, "The glider almost gets blown from its path as it withstands heavy winds.")
            }
            3 -> {
                openOverlay(player, Components.EADGAR_FADE_TO_BLACK_115)
                fade = player.interfaceManager.overlay?.takeIf { it.id == Components.EADGAR_FADE_TO_BLACK_115 }
            }
            4 -> teleport(player, glider.location)
            5 -> {
                if (crash) {
                    sendMessage(player, "The glider becomes uncontrollable and crashes down...")
                }
                if (!crash && glider == GnomeGlider.GANDIUS) {
                    finishDiaryTask(player, DiaryType.KARAMJA, 1, 11)
                }
                return true
            }
        }
        count++
        return false
    }

    override fun stop() {
        super.stop()
        if (player.getAttribute<GliderPulse?>(ACTIVE_FLIGHT, null) !== this) return
        player.removeAttribute(ACTIVE_FLIGHT)
        if (!player.isActive || player.session !== session) return
        try {
            if (cameraShaken) PlayerCamera(player).reset()
            if (fade != null && player.interfaceManager.overlay === fade) closeOverlay(player)
            if (player.interfaceManager.opened === map) closeInterface(player)
            if (minimapDisabled) setMinimapState(player, 0)
            setVarp(player, Vars.VARP_IFACE_GLIDER_CONFIG_153, 0)
        } finally {
            try {
                if (tabsRemoved) restoreTabs(player)
            } finally {
                unlock(player)
            }
        }
    }
}

class GnomeCaptainDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val player = player ?: return

        when (stage) {
            0 -> npcl(Chathead.OLD_DEFAULT, "What do you want human?").also { stage++ }
            1 -> playerl(Chathead.HALF_GUILTY, "May you fly me somewhere on your glider?").also { stage++ }
            2 -> {
                if (canUseGlider(player, npc!!.id)) {
                    npcl(Chathead.OLD_DEFAULT, "If you wish.")
                    stage++
                } else {
                    npcl(Chathead.OLD_ANGRY3, "I only fly friends of the gnomes!")
                    sendMessage(player, "You must complete The Grand Tree Quest to access the gnome glider.")
                    stage = END_DIALOGUE
                }
            }
            3 -> {
                end()
                openInterface(player, Components.GLIDERMAP_138)
            }
        }
    }
}