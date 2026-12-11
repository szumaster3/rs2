package core.net.packet

object ServerProt {
    const val COUNT = 106
    const val GLOBAL_SPOT_ANIMATION = 0 // Client: PACKET_0
    const val SOUND_AREA = 1 // Client: SOUND_AREA
    const val CHAT_FILTER_SETTINGS = 2 // Client: CHAT_FILTER_SETTINGS
    const val OBJ_DEL = 3 // Client: OBJ_DEL
    const val UPDATE_RUNENERGY = 4 // Client: UPDATE_RUNENERGY
    const val CAM_LOOK_AT = 5 // Client: PACKET_5
    const val UPDATE_IGNORELIST = 6 // Client: PACKET_6
    const val UPDATE_RUNWEIGHT = 7 // Client: UPDATE_RUNWEIGHT
    const val UPDATE_REBOOT_TIMER = 8 // Client: UPDATE_REBOOT_TIMER
    const val IF_SETANIM = 9 // Client: PACKET_9
    const val IF_COMPONENT_24BIT_VALUES = 10 // Client: PACKET_10
    const val SET_WALK_OPTION = 11 // Client: PACKET_11
    const val ENTITY_RENDER_PRIORITY = 12 // Client: PACKET_12
    const val OBJ_ADD = 13 // Client: OBJ_ADD
    const val CAM_FORCE_ANGLE = 14 // Client: PACKET_14
    const val IF_DELAYED_STATE_13 = 15 // Client: PACKET_15
    const val LOC_ANIM_ABSOLUTE = 16 // Client: PACKET_16
    const val MINIMAP_FLAG = 17 // Client: PACKET_17
    const val REFLECTION_CHEAT_CHECK = 18 // Client: REFLECTION_CHEAT_CHECK
    const val FRIENDLIST_LOADING = 19 // Client: PACKET_19
    const val UPDATE_STAT = 20 // Client: UPDATE_STAT
    const val DELETE_CLIENT_CONTAINER = 21 // Client: PACKET_21
    const val VARC_LARGE = 22 // Client: PACKET_22
    const val CAM_SHAKE = 23 // Client: PACKET_23
    const val IF_SET_PLAYER_BODY_MODEL = 24 // Client: PACKET_24
    const val CAM_MOVE_TO = 25 // Client: CAM_LOOKAT
    const val CLIENT_RANDOM_DATA = 26 // Client: PACKET_26
    const val IF_SET_FONT = 27 // Client: PACKET_27
    const val IF_CLOSESUB = 28 // Client: PACKET_28
    const val VARP_SMALL = 29 // Client: PACKET_29
    const val CAM_SMOOTH_RESET = 30 // Client: PACKET_30
    const val IF_SET_SCROLL_Y = 31 // Client: PACKET_31
    const val NPC_INFO_SMALL = 32 // Client: PACKET_32
    const val MAP_PROJANIM_HALFSQ = 33 // Client: MAP_PROJANIM_HALFSQ
    const val MAP_PROJANIM = 34 // Client: MAP_PROJANIM
    const val UPDATE_CLAN_CHAT = 35 // Client: PACKET_35
    const val IF_SETSPRITE = 36 // Client: PACKET_36
    const val NPC_INFO_LARGE = 37 // Client: PACKET_37
    const val SET_INTERFACE_SETTINGS = 38 // Client: SET_INTERFACE_SETTINGS
    const val MAP_PROJANIM_SPECIFIC = 39 // Client: MAP_PROJANIM_SPECIFIC
    const val MINIMAP_STATE = 40 // Client: PACKET_40
    const val UPDATE_ZONE_PARTIAL_FOLLOWS = 41 // Client: PACKET_41
    const val UPDATE_ZONE_FULL_FOLLOWS = 42 // Client: PACKET_42
    const val MESSAGE_QUICKCHAT_PRIVATE_ECHO = 43 // Client: PACKET_43
    const val IF_SETCOLOUR = 44 // Client: PACKET_44
    const val PRIVATE_CHAT_FILTER = 45 // Client: PACKET_45
    const val SET_INTERACTION = 46 // Client: SET_INTERACTION
    const val VARBIT_LARGE = 47 // Client: PACKET_47
    const val VARC_SMALL = 48 // Client: PACKET_48
    const val CLIENT_SETTINGS_COOKIE = 49 // Client: PACKET_49
    const val IGNORE_LIST_INCREMENTAL = 50 // Client: PACKET_50
    const val MESSAGE_QUICKCHAT_CLAN = 51 // Client: PACKET_51
    const val IF_OPENSUB = 52 // Client: IF_OPENSUB
    const val VARCSTR_SMALL = 53 // Client: PACKET_53
    const val IF_SETOBJ = 54 // Client: PACKET_54
    const val MESSAGE_PRIVATE = 55 // Client: PACKET_55
    const val OPEN_URL = 56 // Client: PACKET_56
    const val IF_SETANGLE = 57 // Client: PACKET_57
    const val LOGOUT = 58 // Client: LOGOUT
    const val UPDATE_ZONE_PARTIAL_ENCLOSED = 59 // Client: UPDATE_ZONE_PARTIAL_ENCLOSED
    const val IF_SETTEXT = 60 // Client: PACKET_60
    const val MIDI_SONG = 61 // Client: MIDI_SONG
    const val MIDI_JINGLE = 62 // Client: MIDI_JINGLE
    const val TEXT_COORD = 63 // Client: TEXT_COORD
    const val VARBIT_SMALL = 64 // Client: PACKET_64
    const val NPC_ANIMATION_DIRECT = 65 // Client: PACKET_65
    const val IF_MOVESUB = 66 // Client: PACKET_66
    const val CLAN_MEMBER_INCREMENTAL = 67 // Client: PACKET_67
    const val LAST_LOGIN_INFO = 68 // Client: LAST_LOGIN_INFO
    const val UPDATE_INV_FULL = 69 // Client: PACKET_69
    const val UPDATE_FRIENDLIST = 70 // Client: UPDATE_FRIENDLIST
    const val GRAND_EXCHANGE_OFFER = 71 // Client: PACKET_71
    const val PLAYER_INFO = 72 // Client: PLAYER_INFO
    const val VARP_LARGE = 73 // Client: PACKET_73
    const val LOC_ANIM = 74 // Client: LOC_ANIM
    const val RESET_CLIENT_VARPS = 75 // Client: PACKET_75
    const val MESSAGE_PRIVATE_ECHO = 76 // Client: PACKET_76
    const val WIDGETSTRUCT_SETTING = 77 // Client: WIDGETSTRUCT_SETTING
    const val IF_SET_SELF_BODY_MODEL = 78 // Client: PACKET_78
    const val OBJ_REVEAL = 79 // Client: OBJ_REVEAL
    const val LOC_DEL = 80 // Client: LOC_DEL
    const val IF_SETMODEL = 81 // Client: PACKET_81
    const val RUN_DIALOG_ABORT_HOOKS = 82 // Client: PACKET_82
    const val OBJ_COUNT = 83 // Client: OBJ_COUNT
    const val MESSAGE_CLAN = 84 // Client: PACKET_84
    const val VARCSTR_LARGE = 85 // Client: PACKET_85
    const val IF_SETPOSITION = 86 // Client: PACKET_86
    const val RUNCLIENTSCRIPT = 87 // Client: PACKET_87
    const val REBUILD_REGION = 88 // Client: REBUILD_REGION
    const val IF_SETPLAYER_MODEL_TYPE3 = 89 // Client: PACKET_89
    const val IF_SET_IDENTITY_KIT_MODEL = 90 // Client: PACKET_90
    const val CAM_RESET = 91 // Client: PACKET_91
    const val SOUND_SYNTH = 92 // Client: PACKET_92
    const val IF_OPENTOP = 93 // Client: IF_OPENTOP
    const val LOC_PREFETCH = 94 // Client: LOC_PREFETCH
    const val IF_SETNPC_MODEL_TYPE2 = 95 // Client: PACKET_95
    const val MAP_ANIM = 96 // Client: MAP_ANIM
    const val IF_SETHIDE = 97 // Client: PACKET_97
    const val REBUILD_NORMAL = 98 // Client: REBUILD_NORMAL
    const val MESSAGE_GAME = 99 // Client: MESSAGE_GAME
    const val UPDATE_INV_PARTIAL = 100 // Client: PACKET_100
    const val LOC_MERGE = 101 // Client: LOC_MERGE
    const val HINT_ICON = 102 // Client: PACKET_102
    const val RESET_ENTITY_ANIMATIONS = 103 // Client: PACKET_103
    const val LOC_ADD_CHANGE = 104 // Client: LOC_ADD_CHANGE
    const val MESSAGE_QUICKCHAT_PRIVATE = 105 // Client: PACKET_105

    private val LENGTHS = intArrayOf(
        10, 6, 2, 3, 1, 8, -2, 2, 2, 8,
        -1, -1, 3, 5, 6, 10, 7, 2, -2, 0,
        6, 3, 8, 8, 12, 8, 28, 8, 6, 3,
        2, 8, -2, 15, 15, -2, 8, -2, 14, 17,
        1, 3, 3, -1, 8, 1, -1, 6, 5, -1,
        -1, -1, 9, -1, 12, -1, -1, 12, 0, -2,
        -2, 4, 6, -1, 3, 5, 10, -1, 4, -2,
        -2, 20, -2, 6, 4, 0, -1, 12, 6, 7,
        2, 8, 0, 7, -1, -2, 10, -2, -2, 6,
        12, 2, 6, 5, 3, 8, 6, 7, -2, -1,
        -2, 14, 12, 0, 4, -1
    )
    private val NAMES = arrayOf(
        "GLOBAL_SPOT_ANIMATION", "SOUND_AREA", "CHAT_FILTER_SETTINGS", "OBJ_DEL",
        "UPDATE_RUNENERGY", "CAM_LOOK_AT", "UPDATE_IGNORELIST", "UPDATE_RUNWEIGHT",
        "UPDATE_REBOOT_TIMER", "IF_SETANIM", "IF_COMPONENT_24BIT_VALUES", "SET_WALK_OPTION",
        "ENTITY_RENDER_PRIORITY", "OBJ_ADD", "CAM_FORCE_ANGLE", "IF_DELAYED_STATE_13",
        "LOC_ANIM_ABSOLUTE", "MINIMAP_FLAG", "REFLECTION_CHEAT_CHECK", "FRIENDLIST_LOADING",
        "UPDATE_STAT", "DELETE_CLIENT_CONTAINER", "VARC_LARGE", "CAM_SHAKE",
        "IF_SET_PLAYER_BODY_MODEL", "CAM_MOVE_TO", "CLIENT_RANDOM_DATA", "IF_SET_FONT",
        "IF_CLOSESUB", "VARP_SMALL", "CAM_SMOOTH_RESET", "IF_SET_SCROLL_Y",
        "NPC_INFO_SMALL", "MAP_PROJANIM_HALFSQ", "MAP_PROJANIM", "UPDATE_CLAN_CHAT",
        "IF_SETSPRITE", "NPC_INFO_LARGE", "SET_INTERFACE_SETTINGS", "MAP_PROJANIM_SPECIFIC",
        "MINIMAP_STATE", "UPDATE_ZONE_PARTIAL_FOLLOWS", "UPDATE_ZONE_FULL_FOLLOWS", "MESSAGE_QUICKCHAT_PRIVATE_ECHO",
        "IF_SETCOLOUR", "PRIVATE_CHAT_FILTER", "SET_INTERACTION", "VARBIT_LARGE",
        "VARC_SMALL", "CLIENT_SETTINGS_COOKIE", "IGNORE_LIST_INCREMENTAL", "MESSAGE_QUICKCHAT_CLAN",
        "IF_OPENSUB", "VARCSTR_SMALL", "IF_SETOBJ", "MESSAGE_PRIVATE",
        "OPEN_URL", "IF_SETANGLE", "LOGOUT", "UPDATE_ZONE_PARTIAL_ENCLOSED",
        "IF_SETTEXT", "MIDI_SONG", "MIDI_JINGLE", "TEXT_COORD",
        "VARBIT_SMALL", "NPC_ANIMATION_DIRECT", "IF_MOVESUB", "CLAN_MEMBER_INCREMENTAL",
        "LAST_LOGIN_INFO", "UPDATE_INV_FULL", "UPDATE_FRIENDLIST", "GRAND_EXCHANGE_OFFER",
        "PLAYER_INFO", "VARP_LARGE", "LOC_ANIM", "RESET_CLIENT_VARPS",
        "MESSAGE_PRIVATE_ECHO", "WIDGETSTRUCT_SETTING", "IF_SET_SELF_BODY_MODEL", "OBJ_REVEAL",
        "LOC_DEL", "IF_SETMODEL", "RUN_DIALOG_ABORT_HOOKS", "OBJ_COUNT",
        "MESSAGE_CLAN", "VARCSTR_LARGE", "IF_SETPOSITION", "RUNCLIENTSCRIPT",
        "REBUILD_REGION", "IF_SETPLAYER_MODEL_TYPE3", "IF_SET_IDENTITY_KIT_MODEL", "CAM_RESET",
        "SOUND_SYNTH", "IF_OPENTOP", "LOC_PREFETCH", "IF_SETNPC_MODEL_TYPE2",
        "MAP_ANIM", "IF_SETHIDE", "REBUILD_NORMAL", "MESSAGE_GAME",
        "UPDATE_INV_PARTIAL", "LOC_MERGE", "HINT_ICON", "RESET_ENTITY_ANIMATIONS",
        "LOC_ADD_CHANGE", "MESSAGE_QUICKCHAT_PRIVATE"
    )

    @JvmStatic
    fun name(opcode: Int): String = NAMES.getOrNull(opcode) ?: "UNKNOWN($opcode)"

    // Protocol.inboundBuffer: PacketBit(5000), payload read at offset zero.
    const val MAX_PAYLOAD_SIZE = 5000

    @JvmStatic
    fun validate(opcode: Int, header: PacketHeader?, payload: Int): Boolean {
        if (opcode !in LENGTHS.indices || payload !in 0..MAX_PAYLOAD_SIZE) return false
        return when (val expected = LENGTHS[opcode]) {
            -1 -> header == PacketHeader.BYTE && payload <= 255
            -2 -> header == PacketHeader.SHORT && payload <= 65535
            else -> header == PacketHeader.NORMAL && payload == expected
        }
    }

    @JvmStatic
    fun expected(opcode: Int): String {
        if (opcode !in LENGTHS.indices) return "unknown opcode"
        return name(opcode) + " " + when (val size = LENGTHS[opcode]) {
            -1 -> "BYTE"
            -2 -> "SHORT"
            else -> "NORMAL/$size"
        }
    }
}
