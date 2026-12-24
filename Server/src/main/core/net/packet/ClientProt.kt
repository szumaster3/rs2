package core.net.packet

object ClientProt {
    const val COUNT = 83
    const val OPOBJ_EXAMINE = 0 // Client: PACKET_0
    const val MESSAGE_PRIVATE = 1 // Client: MESSAGE_PRIVATE
    const val IF_BUTTON3 = 2 // Client: PACKET_2
    const val OPLOC2 = 3 // Client: PACKET_3
    const val IF_BUTTON2 = 4 // Client: PACKET_4
    const val OPOBJ2 = 5 // Client: PACKET_5
    const val IF_ON_GROUNDITEM = 6 // Client: PACKET_6
    const val EVENT_CAMERA_POSITION = 7 // Client: EVENT_CAMERA_POSITION
    const val WINDOW_STATUS = 8 // Client: WINDOW_STATUS
    const val IF_ON_LOC = 9 // Client: PACKET_9
    const val IF_BUTTON7 = 10 // Client: PACKET_10
    const val IF_ON_IF = 11 // Client: PACKET_11
    const val IF_BUTTON1 = 12 // Client: IF_BUTTON
    const val IF_DRAG = 13 // Client: PACKET_13
    const val IF_BUTTON10 = 14 // Client: PACKET_14
    const val CLAN_KICK = 15 // Client: PACKET_15
    const val IGNORE_ADD = 16 // Client: PACKET_16
    const val IF_BUTTON8 = 17 // Client: PACKET_17
    const val FRIEND_ADD = 18 // Client: PACKET_18
    const val MESSAGE_QUICKCHAT_PUBLIC = 19 // Client: MESSAGE_QUICKCHAT_PUBLIC
    const val SOUND_SONGEND = 20 // Client: SOUND_SONGEND
    const val IF_BUTTON_CONTINUE = 21 // Client: PACKET_21
    const val OPOBJ1 = 22 // Client: PACKET_22
    const val EVENT_KEYBOARD = 23 // Client: EVENT_KEYBOARD
    const val IGNORE_REMOVE = 24 // Client: PACKET_24
    const val TRANSMITVAR_VERIFYID = 25 // Client: TRANSMITVAR_VERIFYID
    const val OPOBJ5 = 26 // Client: PACKET_26
    const val OPPLAYER7 = 27 // Client: PACKET_27
    const val OPNPC1 = 28 // Client: PACKET_28
    const val RESUME_P_NAMEDIALOG = 29 // Client: RESUME_P_NAMEDIALOG
    const val MESSAGE_QUICKCHAT_PRIVATE = 30 // Client: MESSAGE_QUICKCHAT_PRIVATE
    const val OPNPC4 = 31 // Client: PACKET_31
    const val OPPLAYER2 = 32 // Client: PACKET_32
    const val EVENT_FRAME_MAP_LOADED = 33 // Client: EVENT_FRAME_MAP_LOADED
    const val REFLECTION_CHECK = 34 // Client: REFLECTION_CHECK
    const val OPPLAYER8 = 35 // Client: PACKET_35
    const val OPPLAYER5 = 36 // Client: PACKET_36
    const val EVENT_MOUSE_CLICK = 37 // Client: EVENT_MOUSE_CLICK
    const val FACE_HERE = 38 // Client: PACKET_38
    const val OPPLAYER1 = 39 // Client: PACKET_39
    const val OPLOC3 = 40 // Client: PACKET_40
    const val OPPLAYER3 = 41 // Client: PACKET_41
    const val CLIENT_PREFERENCES = 42 // Client: PACKET_42
    const val IF_BUTTON4 = 43 // Client: PACKET_43
    const val EVENT_APPLET_FOCUS = 44 // Client: EVENT_APPLET_FOCUS
    const val OPPLAYER6 = 45 // Client: PACKET_45
    const val OPNPC_EXAMINE = 46 // Client: PACKET_46
    const val OPLOC5 = 47 // Client: PACKET_47
    const val IF_ON_PLAYER = 48 // Client: PACKET_48
    const val FRIEND_SETRANK = 49 // Client: PACKET_49
    const val OPNPC2 = 50 // Client: PACKET_50
    const val CLOSE_MODAL = 51 // Client: CLOSE_MODAL
    const val IF_ON_TILE = 52 // Client: PACKET_52
    const val FRIEND_REMOVE = 53 // Client: PACKET_53
    const val IF_BUTTON9 = 54 // Client: PACKET_54
    const val MAP_BUILD_COMPLETE = 55 // Client: MAP_BUILD_COMPLETE
    const val URL_REQUEST = 56 // Client: URL_REQUEST
    const val IF_BUTTON6 = 57 // Client: PACKET_57
    const val RESUME_P_OBJDIALOG = 58 // Client: RESUME_P_OBJDIALOG
    const val MOVE_MINIMAPCLICK = 59 // Client: MOVE_MINIMAPCLICK
    const val MESSAGE_PUBLIC = 60 // Client: MESSAGE_PUBLIC
    const val EVENT_MOUSE_MOVE = 61 // Client: EVENT_MOUSE_MOVE
    const val SET_CHATFILTERSETTINGS = 62 // Client: SET_CHATFILTERSETTINGS
    const val IF_BUTTON5 = 63 // Client: PACKET_63
    const val CLAN_JOIN_LEAVE = 64 // Client: PACKET_64
    const val WORLD_MAP_CLICK = 65 // Client: PACKET_65
    const val OPLOC_EXAMINE = 66 // Client: GET_EXAMINE
    const val RESUME_P_COUNTDIALOG = 67 // Client: RESUME_P_COUTNDIALOG
    const val OPNPC5 = 68 // Client: PACKET_68
    const val OPPLAYER4 = 69 // Client: PACKET_69
    const val OPNPC3 = 70 // Client: PACKET_70
    const val NO_TIMEOUT = 71 // Client: NO_TIMEOUT
    const val OPLOC4 = 72 // Client: PACKET_72
    const val OPLOC1 = 73 // Client: OPLOC1
    const val RESUME_P_STRINGDIALOG = 74 // Client: RESUME_P_STRINGDIALOG
    const val IF_ON_NPC = 75 // Client: PACKET_75
    const val CLIENT_CHEAT = 76 // Client: CLIENT_CHEAT
    const val REPORT_ABUSE = 77 // Client: BUG_REPORT
    const val MOVE_GAMECLICK = 78 // Client: MOVE_GAMECLICK
    const val OPOBJ4 = 79 // Client: PACKET_79
    const val OPOBJ3 = 80 // Client: PACKET_80
    const val EVENT_HOST_PING = 81 // Client: IDLE_TIMER

    const val PHOTO_UPLOAD = 82 // Private RS2 extension.

    private val LENGTHS = intArrayOf(
        2, -1, 8, 7, 8, 7, 15, 4, 6, 15,
        8, 16, 8, 16, 8, -1, -1, 8, -1, -1,
        4, 6, 7, -1, -1, 2, 7, 3, 3, -1,
        -1, 3, 3, 4, -1, 3, 3, 6, 4, 3,
        7, 3, -1, 8, 1, 3, 2, 7, 11, -1,
        3, 0, 12, -1, 8, 0, -1, 8, 2, 18,
        -1, -1, 3, 8, -1, 4, 2, 4, 3, 3,
        3, 0, 7, 7, -1, 11, -1, -1, 5, 7,
        7, 2, -1
    )
    private val NAMES = arrayOf(
        "OPOBJ_EXAMINE", "MESSAGE_PRIVATE", "IF_BUTTON3", "OPLOC2",
        "IF_BUTTON2", "OPOBJ2", "IF_ON_GROUNDITEM", "EVENT_CAMERA_POSITION",
        "WINDOW_STATUS", "IF_ON_LOC", "IF_BUTTON7", "IF_ON_IF",
        "IF_BUTTON1", "IF_DRAG", "IF_BUTTON10", "CLAN_KICK",
        "IGNORE_ADD", "IF_BUTTON8", "FRIEND_ADD", "MESSAGE_QUICKCHAT_PUBLIC",
        "SOUND_SONGEND", "IF_BUTTON_CONTINUE", "OPOBJ1", "EVENT_KEYBOARD",
        "IGNORE_REMOVE", "TRANSMITVAR_VERIFYID", "OPOBJ5", "OPPLAYER7",
        "OPNPC1", "RESUME_P_NAMEDIALOG", "MESSAGE_QUICKCHAT_PRIVATE", "OPNPC4",
        "OPPLAYER2", "EVENT_FRAME_MAP_LOADED", "REFLECTION_CHECK", "OPPLAYER8",
        "OPPLAYER5", "EVENT_MOUSE_CLICK", "FACE_HERE", "OPPLAYER1",
        "OPLOC3", "OPPLAYER3", "CLIENT_PREFERENCES", "IF_BUTTON4",
        "EVENT_APPLET_FOCUS", "OPPLAYER6", "OPNPC_EXAMINE", "OPLOC5",
        "IF_ON_PLAYER", "FRIEND_SETRANK", "OPNPC2", "CLOSE_MODAL",
        "IF_ON_TILE", "FRIEND_REMOVE", "IF_BUTTON9", "MAP_BUILD_COMPLETE",
        "URL_REQUEST", "IF_BUTTON6", "RESUME_P_OBJDIALOG", "MOVE_MINIMAPCLICK",
        "MESSAGE_PUBLIC", "EVENT_MOUSE_MOVE", "SET_CHATFILTERSETTINGS", "IF_BUTTON5",
        "CLAN_JOIN_LEAVE", "WORLD_MAP_CLICK", "OPLOC_EXAMINE", "RESUME_P_COUNTDIALOG",
        "OPNPC5", "OPPLAYER4", "OPNPC3", "NO_TIMEOUT",
        "OPLOC4", "OPLOC1", "RESUME_P_STRINGDIALOG", "IF_ON_NPC",
        "CLIENT_CHEAT", "REPORT_ABUSE", "MOVE_GAMECLICK", "OPOBJ4",
        "OPOBJ3", "EVENT_HOST_PING", "PHOTO_UPLOAD"
    )

    @JvmStatic
    fun name(opcode: Int): String = NAMES.getOrNull(opcode) ?: "UNKNOWN($opcode)"

    /** Zero-based operation index for the ten native widget action opcodes. */
    @JvmStatic
    fun interfaceOperationIndex(opcode: Int): Int = when (opcode) {
        IF_BUTTON1 -> 0
        IF_BUTTON2 -> 1
        IF_BUTTON3 -> 2
        IF_BUTTON4 -> 3
        IF_BUTTON5 -> 4
        IF_BUTTON6 -> 5
        IF_BUTTON7 -> 6
        IF_BUTTON8 -> 7
        IF_BUTTON9 -> 8
        IF_BUTTON10 -> 9
        else -> -1
    }

    @JvmStatic
    fun length(opcode: Int): Int {
        require(opcode in LENGTHS.indices) { "Unknown client opcode $opcode" }
        return LENGTHS[opcode]
    }
}
