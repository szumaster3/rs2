package content.global.plugins.iface

import content.data.Quests

import core.api.*
import core.game.dialogue.Chathead
import core.game.event.FairyRingDialEvent
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.node.entity.player.link.warning.WarningManager
import core.game.node.entity.player.link.warning.WarningType
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.tools.RandomFunction
import shared.consts.Components
import shared.consts.Vars

/**
 * Handles the fairy ring interface.
 * @author Ceikry
 */
class FairyRingInterface : InterfaceListener {
    companion object {
        const val RINGS_IFACE = Components.FAIRY_RINGS_734
        const val LOG_IFACE_ID = Components.FAIRY_TRAVEL_LOG_735
        const val VARP_F_RING = 816
        const val VB_LOG_SORT_ORDER = Vars.VARBIT_IFACE_FAIRY_RING_LOG_SORT_4618
        const val VB_RING_1 = Vars.VARBIT_IFACE_FAIRY_RING_INDEX_2341
        const val VB_RING_2 = Vars.VARBIT_IFACE_FAIRY_RING_INDEX_2342
        const val VB_RING_3 = Vars.VARBIT_IFACE_FAIRY_RING_INDEX_2343
        val RING_1 = arrayOf('a', 'd', 'c', 'b')
        val RING_2 = arrayOf('i', 'l', 'k', 'j')
        val RING_3 = arrayOf('p', 's', 'r', 'q')
        private val RINGS = FairyRing.values()
        private val LOG_RINGS = RINGS.filter { it.tip.isNotEmpty() }.associateBy { it.childId }
    }

    override fun defineInterfaceListeners() {
        onOpen(RINGS_IFACE) { player, _ ->
            openSingleTab(player, LOG_IFACE_ID)
            drawLog(player)
            saveVarp(player, VARP_F_RING)
            // script957 refreshes the log after the interface and destination text have arrived.
            val log = LOG_IFACE_ID shl 16
            player.packetDispatch.sendRunScript(957, "III", log or 12, log or 79, log or 13)
            return@onOpen true
        }

        onClose(RINGS_IFACE) { player, _ ->
            closeTabInterface(player)
            return@onClose true
        }

        onNative(RINGS_IFACE) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            when (buttonID) {
                23 -> increment(player, 1)
                25 -> increment(player, 2)
                27 -> increment(player, 3)
                24 -> decrement(player, 1)
                26 -> decrement(player, 2)
                28 -> decrement(player, 3)
                21, 22 -> confirm(player)
                else -> return@onNative false
            }
            true
        }

        onNative(LOG_IFACE_ID) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1 ||
                !player.interfaceManager.hasMainComponent(RINGS_IFACE)) return@onNative false
            if (button == 12) {
                toggleSortOrder(player)
                return@onNative true
            }
            // interface_735 lists the destination codes. Only discovered entries are selectable.
            val ring = LOG_RINGS[button] ?: return@onNative false
            if (!player.savedData.globalData.hasTravelLog(ring.ordinal)) return@onNative false
            val code = ring.name.lowercase()
            val first = RING_1.indexOf(code[0])
            val second = RING_2.indexOf(code[1])
            val third = RING_3.indexOf(code[2])
            if (first < 0 || second < 0 || third < 0) return@onNative false
            setVarbit(player, VB_RING_1, first, true)
            setVarbit(player, VB_RING_2, second, true)
            setVarbit(player, VB_RING_3, third, true)
            return@onNative true
        }
    }

    private fun drawLog(player: Player) {
        for (ring in RINGS) {
            if (!player.savedData.globalData.hasTravelLog(ring.ordinal)) {
                continue
            }
            if (ring.childId == -1) {
                continue
            }
            sendString(player, "<br>${ring.tip}", LOG_IFACE_ID, ring.childId)
        }
    }

    private fun toggleSortOrder(player: Player) {
        val curSort = getVarbit(player, VB_LOG_SORT_ORDER) == 0
        setVarbit(player, VB_LOG_SORT_ORDER, if (curSort) 1 else 0, true)
    }

    private fun increment(player: Player, ring: Int) {
        val vbit =
            when (ring) {
                1 -> VB_RING_1
                2 -> VB_RING_2
                3 -> VB_RING_3
                else -> return
            }
        val curIndex = getVarbit(player, vbit)
        val nextIndex: Int =
            if (curIndex == 3) {
                0
            } else {
                curIndex + 1
            }
        setVarbit(player, vbit, nextIndex, true)
    }

    private fun decrement(player: Player, ring: Int) {
        val vbit =
            when (ring) {
                1 -> VB_RING_1
                2 -> VB_RING_2
                3 -> VB_RING_3
                else -> return
            }
        val curIndex = getVarbit(player, vbit)
        val nextIndex: Int =
            if (curIndex == 0) {
                3
            } else {
                curIndex - 1
            }
        setVarbit(player, vbit, nextIndex, true)
    }

    private fun confirm(player: Player) {
        val ring1index = getVarbit(player, VB_RING_1)
        val ring2index = getVarbit(player, VB_RING_2)
        val ring3index = getVarbit(player, VB_RING_3)
        val code = "${RING_1[ring1index]}${RING_2[ring2index]}${RING_3[ring3index]}"
        val ring: FairyRing? = try {
            FairyRing.valueOf(code.uppercase())
        } catch (e: Exception) {
            null
        }

        if (ring == FairyRing.AJQ) {
            WarningManager.trigger(player, WarningType.FAIRY_RING_TO_DORGESH_KAAN) {
                player.dispatch(FairyRingDialEvent(FairyRing.AJQ))
                teleport(player, FairyRing.AJQ.tile!!, TeleportManager.TeleportType.FAIRY_RING)

                if (!player.savedData.globalData.hasTravelLog(2)) {
                    player.savedData.globalData.setTravelLog(2)
                }
            }
            return
        }

        var tile = ring?.tile
        if (ring?.checkAccess(player) != true) {
            sendMessage(player, "You don't have permission to access this location.")
            tile = null
        }
        if (ring == null || tile == null) {
            val center = Location(2412, 4434, 0)
            tile =
                if (RandomFunction.random(2) == 1) {
                    center.transform(RandomFunction.random(2, 6), RandomFunction.random(2, 6), 0)
                } else {
                    center.transform(RandomFunction.random(-2, -6), RandomFunction.random(-2, -6), 0)
                }
            if (!RegionManager.isTeleportPermitted(tile) || RegionManager.getObject(tile) != null) {
                tile = Location.create(2412, 4431, 0)
            }
            GameWorld.Pulser.submit(
                object : Pulse(4, player) {
                    override fun pulse(): Boolean {
                        sendPlayerDialogue(
                            player,
                            "Wow, fairy magic sure is useful, I hardly moved at all!",
                            Chathead.AMAZED,
                        )
                        return true
                    }
                },
            )
        } else {
            if (!player.savedData.globalData.hasTravelLog(ring.ordinal)) {
                player.savedData.globalData.setTravelLog(ring.ordinal)
            }
        }
        closeInterface(player)

        ring.let {
            if (it == null) {
                return@let
            }

            player.dispatch(FairyRingDialEvent(it))
            teleport(player, tile!!, TeleportManager.TeleportType.FAIRY_RING)
        }
    }
}

enum class FairyRing(val tile: Location?, val tip: String = "", val childId: Int = -1) {
    AIQ(Location.create(2996, 3114, 0), "Asgarnia: Mudskipper Point", 15),
    AIR(Location.create(2700, 3247, 0), "Islands: South of Witchaven", 16),
    AJQ(Location.create(2735, 5221, 0), "Dungeons: Dark cave south of Dorgesh-Kaann", 19),
    ALR(Location.create(3059, 4875, 0), "Other realms: Abyssal Area", 28),
    AJR(Location.create(2780, 3613, 0), "Kandarin: Slayer cave south-east of Rellekka", 20),
    AJS(Location.create(2500, 3896, 0), "Islands: Penguins near Miscellania", 21),
    AKQ(Location.create(2319, 3619, 0), "Kandarin: Piscatoris Hunter area", 23),
    AKS(Location.create(2571, 2956, 0), "Feldip Hills: Jungle Hunter area", 25),
    ALQ(Location.create(3597, 3495, 0), "Morytania: Haunted Woods east of Canifis", 27) {
        override fun checkAccess(player: Player): Boolean = requireQuest(player, Quests.PRIEST_IN_PERIL.questName, "to use this ring.")
    },
    ALS(Location.create(2644, 3495, 0), "Kandarin: McGrubor's Wood", 29),
    BIP(Location.create(3410, 3324, 0), "Islands: River Salve", 30),
    BIQ(Location.create(3251, 3095, 0), "Kharidian Desert: Near Kalphite hive", 31),
    BIS(Location.create(2635, 3266, 0), "Kandarin: Ardougne Zoo unicorns", 33),
    BJR(Location.create(2650, 4730, 0), "Other realms: Realm of the Fisher King", 36){
        override fun checkAccess(player: Player): Boolean = requireQuest(player, Quests.HOLY_GRAIL.questName, "to use this ring.")
    },
    BKP(Location.create(2385, 3035, 0), "Feldip Hills: South of Castle Wars", 38),
    BKQ(Location.create(3041, 4532, 0), "Other realms: Enchanted Valley", 39),
    BKR(Location.create(3469, 3431, 0), "Morytania: Mort Myre, south of Canifis", 40) {
        override fun checkAccess(player: Player): Boolean = requireQuest(player, Quests.PRIEST_IN_PERIL.questName, "to use this ring.")
    },
    BLP(Location.create(2437, 5126, 0), "Dungeons: TzHaar area", 42),
    BLQ(null, "Other realms: Yu'biusk", 43),
    BLR(Location.create(2740, 3351, 0), "Kandarin: Legends' Guild", 44),
    CIP(Location.create(2513, 3884, 0), "Islands: Miscellania", 46) {
        override fun checkAccess(player: Player): Boolean = requireQuest(player, Quests.THE_FREMENNIK_TRIALS.questName, "to use this ring.")
    },
    CIQ(Location.create(2528, 3127, 0), "Kandarin: North-west of Yanille", 47),
    CJR(Location.create(2705, 3576, 0), "Kandarin: Sinclair Mansion", 52),
    CKP(Location.create(2075, 4848, 0), "Other realms: Cosmic Entity's plane", 54),
    CKR(Location.create(2801, 3003, 0), "Karamja: South of Tai Bwo Wannai Village", 56),
    CKS(Location.create(3447, 3470, 0), "Morytania: Canifis", 57) {
        override fun checkAccess(player: Player): Boolean = requireQuest(player, Quests.PRIEST_IN_PERIL.questName, "to use this ring.")
    },
    CLP(Location.create(3082, 3206, 0), "Islands: South of Draynor Village", 58),
    CLS(Location.create(2682, 3081, 0), "Islands: Jungle spiders near Yanille", 61),
    DIR(Location.create(3038, 5348, 0), "Other realms: Goraks' Plane", 64),
    DIS(Location.create(3108, 3149, 0), "Misthalin: Wizards' Tower", 65),
    DJP(Location.create(2658, 3230, 0), "Kandarin: Tower of Life", 66),
    DJR(Location.create(2676, 3587, 0), "Kandarin: Sinclair Mansion (west)", 68),
    DKP(Location.create(2900, 3111, 0), "Karamja: South of Musa Point", 70),
    DKR(Location.create(3129, 3496, 0), "Misthalin: Edgeville", 72),
    DKS(Location.create(2744, 3719, 0), "Kandarin: Snowy Hunter area", 73),
    DLQ(Location.create(3423, 3016, 0), "Kharidian Desert: North of Nardah", 75),
    DLR(Location.create(2213, 3099, 0), "Islands: Poison Waste south of Isafdar", 76),
    AIS(null),
    AIP(null),
    AKP(null),
    FAIRY_HOME(Location.create(2412, 4434, 0)),
    ;

    open fun checkAccess(player: Player): Boolean = true
}
