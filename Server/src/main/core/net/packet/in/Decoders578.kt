package core.net.packet.`in`

import core.ServerConstants
import core.game.node.entity.player.Player
import core.net.packet.ClientProt
import core.net.packet.IoBuffer
import core.net.packet.ReflectionCheck
import core.tools.CP1252
import core.tools.StringUtils

enum class Decoders578(val opcode: Int) {
    /******************************************
     * PHOTO BOOTH
     ******************************************/
    PHOTO_UPLOAD(ClientProt.PHOTO_UPLOAD) {
        override fun decode(player: Player, buffer: IoBuffer): Packet =
            Packet.PhotoUpload(player, buffer.readRemainingBytes())
    },
    /******************************************
     * INTERFACE INTERACTIONS
     ******************************************/
    IF_BUTTON1(ClientProt.IF_BUTTON1) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return decodeInterfaceAction(player, buffer, opcode)
        }
    },
    IF_BUTTON2(ClientProt.IF_BUTTON2) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return decodeInterfaceAction(player, buffer, opcode)
        }
    },
    IF_BUTTON3(ClientProt.IF_BUTTON3) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return decodeInterfaceAction(player, buffer, opcode)
        }
    },
    IF_BUTTON4(ClientProt.IF_BUTTON4) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return decodeInterfaceAction(player, buffer, opcode)
        }
    },
    IF_BUTTON5(ClientProt.IF_BUTTON5) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return decodeInterfaceAction(player, buffer, opcode)
        }
    },
    IF_BUTTON6(ClientProt.IF_BUTTON6) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return decodeInterfaceAction(player, buffer, opcode)
        }
    },
    IF_BUTTON7(ClientProt.IF_BUTTON7) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return decodeInterfaceAction(player, buffer, opcode)
        }
    },
    IF_BUTTON8(ClientProt.IF_BUTTON8) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return decodeInterfaceAction(player, buffer, opcode)
        }
    },
    IF_BUTTON9(ClientProt.IF_BUTTON9) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return decodeInterfaceAction(player, buffer, opcode)
        }
    },
    IF_BUTTON10(ClientProt.IF_BUTTON10) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return decodeInterfaceAction(player, buffer, opcode)
        }
    },
    IF_BUTTON_CONTINUE(ClientProt.IF_BUTTON_CONTINUE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val component = buffer.int
            // Protocol.method2045 writes p2_alt3(activeComponentId).
            val slot = buffer.leShortA
            val (iface, child) = deHash(component)
            return Packet.ContinueOption(player, iface, child, if (slot == 65535) -1 else slot, opcode)
        }
    },
    CLOSE_MODAL(ClientProt.CLOSE_MODAL) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.CloseIface(player)
        }
    },
    IF_DRAG(ClientProt.IF_DRAG) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // Protocol.method5096 / Cs1ScriptRunner: source then destination.
            val source = buffer.int
            val item = buffer.leShortA
            val slot = buffer.shortA
            val target = buffer.intB
            val targetItem = buffer.leShortA
            val targetSlot = buffer.leShort
            if (!active(player, source) || !active(player, target)) return null
            // Keep both wire item IDs and widget hashes until the game-thread validation.
            return Packet.NativeDrag(player, source, item, slot, target, targetItem, targetSlot)
        }
    },

    /******************************************
     * NPC INTERACTIONS
     ******************************************/
    OPNPC1(ClientProt.OPNPC1) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val run = readModifier(buffer.c and 0xFF)
            return withRun(Packet.NpcAction(player, 0, buffer.leShort), run)
        }
    },
    OPNPC2(ClientProt.OPNPC2) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val index = buffer.leShortA
            val run = readModifier(buffer.s and 0xFF)
            return withRun(Packet.NpcAction(player, 1, index), run)
        }
    },
    OPNPC3(ClientProt.OPNPC3) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val index = buffer.leShortA
            val run = readModifier(buffer.g1())
            return withRun(Packet.NpcAction(player, 2, index), run)
        }
    },
    OPNPC4(ClientProt.OPNPC4) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val index = buffer.g2()
            val run = readModifier(buffer.c and 0xFF)
            return withRun(Packet.NpcAction(player, 3, index), run)
        }
    },
    OPNPC5(ClientProt.OPNPC5) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val index = buffer.g2()
            val run = readModifier(buffer.a and 0xFF)
            return withRun(Packet.NpcAction(player, 4, index), run)
        }
    },

    /******************************************
     * SCENERY INTERACTIONS
     ******************************************/
    OPLOC1(ClientProt.OPLOC1) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val id = buffer.leShort
            val x = buffer.leShort
            val z = buffer.leShort
            val run = readModifier(buffer.g1())
            return withRun(Packet.SceneryAction(player, 0, id, x, z), run)
        }
    },
    OPLOC2(ClientProt.OPLOC2) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val z = buffer.leShortA
            val id = buffer.shortA
            val x = buffer.g2()
            val run = readModifier(buffer.c and 0xFF)
            return withRun(Packet.SceneryAction(player, 1, id, x, z), run)
        }
    },
    OPLOC3(ClientProt.OPLOC3) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val id = buffer.leShortA
            val z = buffer.leShortA
            val x = buffer.g2()
            val run = readModifier(buffer.g1())
            return withRun(Packet.SceneryAction(player, 2, id, x, z), run)
        }
    },
    OPLOC4(ClientProt.OPLOC4) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val id = buffer.leShortA
            val run = readModifier(buffer.g1())
            val x = buffer.g2()
            val z = buffer.leShort
            return withRun(Packet.SceneryAction(player, 3, id, x, z), run)
        }
    },
    OPLOC5(ClientProt.OPLOC5) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val z = buffer.shortA
            val id = buffer.leShort
            val x = buffer.shortA
            val run = readModifier(buffer.c and 0xFF)
            return withRun(Packet.SceneryAction(player, 4, id, x, z), run)
        }
    },

    /******************************************
     * PLAYER INTERACTIONS
     ******************************************/
    OPPLAYER1(ClientProt.OPPLAYER1) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val run = readModifier(buffer.g1())
            return withRun(Packet.PlayerAction(player, 0, buffer.leShortA), run)
        }
    },
    OPPLAYER2(ClientProt.OPPLAYER2) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val id = buffer.leShortA
            val run = readModifier(buffer.c and 0xFF)
            return withRun(Packet.PlayerAction(player, 1, id), run)
        }
    },
    OPPLAYER3(ClientProt.OPPLAYER3) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val run = readModifier(buffer.g1())
            return withRun(Packet.PlayerAction(player, 2, buffer.leShort), run)
        }
    },
    OPPLAYER4(ClientProt.OPPLAYER4) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val run = readModifier(buffer.c and 0xFF)
            return withRun(Packet.PlayerAction(player, 3, buffer.leShort), run)
        }
    },
    OPPLAYER5(ClientProt.OPPLAYER5) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val id = buffer.leShort
            val run = readModifier(buffer.s and 0xFF)
            return withRun(Packet.PlayerAction(player, 4, id), run)
        }
    },
    OPPLAYER6(ClientProt.OPPLAYER6) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val id = buffer.leShort
            val run = readModifier(buffer.a and 0xFF)
            return withRun(Packet.PlayerAction(player, 5, id), run)
        }
    },
    OPPLAYER7(ClientProt.OPPLAYER7) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val run = readModifier(buffer.s and 0xFF)
            return withRun(Packet.PlayerAction(player, 6, buffer.leShortA), run)
        }
    },
    OPPLAYER8(ClientProt.OPPLAYER8) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val id = buffer.leShortA
            val run = readModifier(buffer.a and 0xFF)
            return withRun(Packet.PlayerAction(player, 7, id), run)
        }
    },

    /******************************************
     * GROUND ITEM INTERACTIONS
     ******************************************/
    OPOBJ1(ClientProt.OPOBJ1) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val id = buffer.leShortA
            val z = buffer.shortA
            val x = buffer.leShortA
            val run = readModifier(buffer.s and 0xFF)
            return withRun(Packet.GroundItemAction(player, 0, id, x, z), run)
        }
    },
    OPOBJ2(ClientProt.OPOBJ2) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val z = buffer.leShort
            val id = buffer.g2()
            val run = readModifier(buffer.s and 0xFF)
            val x = buffer.shortA
            return withRun(Packet.GroundItemAction(player, 1, id, x, z), run)
        }
    },
    OPOBJ3(ClientProt.OPOBJ3) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val id = buffer.leShortA
            val run = readModifier(buffer.a and 0xFF)
            val z = buffer.g2()
            val x = buffer.leShort
            return withRun(Packet.GroundItemAction(player, 2, id, x, z), run)
        }
    },
    OPOBJ4(ClientProt.OPOBJ4) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val id = buffer.g2()
            val run = readModifier(buffer.a and 0xFF)
            val x = buffer.shortA
            val z = buffer.g2()
            return withRun(Packet.GroundItemAction(player, 3, id, x, z), run)
        }
    },
    OPOBJ5(ClientProt.OPOBJ5) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val z = buffer.leShortA
            val x = buffer.g2()
            val run = readModifier(buffer.s and 0xFF)
            val id = buffer.leShort
            return withRun(Packet.GroundItemAction(player, 4, id, x, z), run)
        }
    },

    /******************************************
     * SELECTED COMPONENT INTERACTIONS
     ******************************************/
    IF_ON_NPC(ClientProt.IF_ON_NPC) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            val source = buffer.int
            val run = readModifier(buffer.s and 0xFF)
            val item = buffer.leShortA
            val slot = buffer.leShort
            val npc = buffer.g2()
            if (!active(player, source) || npc <= 0 || npc > minOf(32766, ServerConstants.MAX_NPCS)) return null
            val (iface, child) = deHash(source)
            val packet = if (item == 65535) {
                Packet.ComponentNpcAction(player, iface, child, npc)
            } else {
                Packet.UseWithNpc(player, item, npc, iface, slot)
            }
            return withSelection(packet, source, null, slot, run)
        }
    },
    IF_ON_PLAYER(ClientProt.IF_ON_PLAYER) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            val source = buffer.leInt
            val run = readModifier(buffer.s and 0xFF)
            val slot = buffer.leShort
            val item = buffer.leShortA
            val target = buffer.leShort
            if (!active(player, source) || target <= 0 || target > minOf(2047, ServerConstants.MAX_PLAYERS)) return null
            val (iface, child) = deHash(source)
            val packet = if (item == 65535) {
                Packet.ComponentPlayerAction(player, target, iface, child)
            } else {
                Packet.UseWithPlayer(player, item, target, iface, slot)
            }
            return withSelection(packet, source, null, slot, run)
        }
    },
    IF_ON_GROUNDITEM(ClientProt.IF_ON_GROUNDITEM) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            val item = buffer.g2()
            val target = buffer.leShortA
            val x = buffer.leShort
            val run = readModifier(buffer.c and 0xFF)
            val slot = buffer.leShortA
            val source = buffer.intB
            val z = buffer.leShortA
            if (!active(player, source) || x > 16383 || z > 16383) return null
            val (iface, child) = deHash(source)
            val packet = if (item == 65535) {
                Packet.ComponentGroundItemAction(player, iface, child, slot, target, x, z)
            } else {
                Packet.UseWithGroundItem(player, item, target, iface, child, slot, x, z)
            }
            return withSelection(packet, source, null, slot, run)
        }
    },
    IF_ON_LOC(ClientProt.IF_ON_LOC) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            val target = buffer.leShort
            val source = buffer.intA
            val item = buffer.g2()
            val run = readModifier(buffer.g1())
            val slot = buffer.leShortA
            val x = buffer.g2()
            val z = buffer.g2()
            if (!active(player, source) || x > 16383 || z > 16383) return null
            val (iface, child) = deHash(source)
            val packet = if (item == 65535) {
                Packet.ComponentSceneryAction(player, iface, child, target, x, z)
            } else {
                Packet.UseWithScenery(player, item, slot, target, x, z)
            }
            return withSelection(packet, source, null, slot, run)
        }
    },
    IF_ON_IF(ClientProt.IF_ON_IF) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // Protocol.method6129: component target.
            val target = buffer.int
            val targetSlot = buffer.shortA
            val slot = buffer.shortA
            val item = buffer.g2()
            val source = buffer.intB
            val targetItem = buffer.g2()
            if (!active(player, source) || !active(player, target) || targetItem == 65535) return null
            val (sourceIface, sourceChild) = deHash(source)
            val (targetIface, targetChild) = deHash(target)
            val packet = if (item == 65535) {
                Packet.ComponentItemAction(player, sourceIface, sourceChild, targetItem, targetSlot)
            } else {
                Packet.UseWithItem(
                    player, item, targetItem, slot, targetSlot,
                    sourceIface, targetIface, sourceChild, targetChild
                )
            }
            return withSelection(packet, source, target, slot, null)
        }
    },
    IF_ON_TILE(ClientProt.IF_ON_TILE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // Protocol.method4427, menu action 51: selected component on tile.
            val item = buffer.leShort
            val component = buffer.int
            val z = buffer.leShortA
            val slot = buffer.leShort
            val x = buffer.leShortA
            if (!active(player, component) || x > 16383 || z > 16383) return null
            return Packet.ComponentTileAction(
                player, component, if (slot == 65535) -1 else slot,
                if (item == 65535) -1 else item, x, z
            )
        }
    },

    /******************************************
     * EXAMINE
     ******************************************/
    OPNPC_EXAMINE(ClientProt.OPNPC_EXAMINE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.NpcExamine(player, buffer.g2())
        }
    },
    OPLOC_EXAMINE(ClientProt.OPLOC_EXAMINE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.SceneryExamine(player, buffer.g2())
        }
    },
    OPOBJ_EXAMINE(ClientProt.OPOBJ_EXAMINE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.ItemExamine(player, buffer.g2())
        }
    },

    /******************************************
     * CLANS
     ******************************************/
    CLAN_JOIN_LEAVE(ClientProt.CLAN_JOIN_LEAVE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // ClanChat.leave sends a zero-length frame, ClanChat.join never sends an empty name.
            if (!buffer.hasRemaining()) return Packet.JoinClan(player, "")
            val name = readSocialName(buffer)
            return if (name.isEmpty()) null else Packet.JoinClan(player, name)
        }
    },
    FRIEND_SETRANK(ClientProt.FRIEND_SETRANK) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // FriendsList.setRank: signed rank + 128, CP1252 name.
            val rank = buffer.a.toByte().toInt()
            val name = readSocialName(buffer)
            if (name.isEmpty() || rank < 0 || rank > 6) return null
            return Packet.SetClanRank(player, name, rank)
        }
    },
    CLAN_KICK(ClientProt.CLAN_KICK) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.KickFromClan(player, readSocialName(buffer))
        }
    },

    /******************************************
     * FRIENDS AND IGNORES
     ******************************************/
    FRIEND_ADD(ClientProt.FRIEND_ADD) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.AddFriend(player, readSocialName(buffer))
        }
    },
    FRIEND_REMOVE(ClientProt.FRIEND_REMOVE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.RemoveFriend(player, readSocialName(buffer))
        }
    },
    IGNORE_ADD(ClientProt.IGNORE_ADD) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            val name = readSocialName(buffer)
            if (buffer.remaining() != 1) return null
            val temporary = readModifier(buffer.g1())
            return Packet.AddIgnore(player, name, temporary)
        }
    },
    IGNORE_REMOVE(ClientProt.IGNORE_REMOVE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.RemoveIgnore(player, readSocialName(buffer))
        }
    },

    /******************************************
     * CHAT
     ******************************************/
    MESSAGE_PUBLIC(ClientProt.MESSAGE_PUBLIC) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // Chat.sendPublicMessage: channel, colour, effect, WordPack.
            if (buffer.remaining() < 4) return null
            val channel = buffer.g1()
            val colour = buffer.g1()
            val effect = buffer.g1()
            if (channel > 1 || colour > 11 || effect > 5) return null
            val message = readChat(buffer)
            if (message.isEmpty()) return null
            return Packet.ChatMessage(player, (colour shl 8) or effect, message, channel == 1)
        }
    },
    MESSAGE_PRIVATE(ClientProt.MESSAGE_PRIVATE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // ScriptRunner 5009: recipient string, WordPack.
            val recipient = readSocialName(buffer)
            val message = readChat(buffer)
            return if (recipient.isEmpty() || message.isEmpty()) null else Packet.PrivateMessage(player, recipient, message)
        }
    },
    MESSAGE_QUICKCHAT_PUBLIC(ClientProt.MESSAGE_QUICKCHAT_PUBLIC) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            if (buffer.remaining() < 3) return null
            val channel = buffer.g1()
            if (channel > 1) return null
            val phrase = buffer.g2()
            val parameters = buffer.readRemainingBytes()
            return Packet.NativeQuickChat(player, channel, null, phrase, parameters)
        }
    },
    MESSAGE_QUICKCHAT_PRIVATE(ClientProt.MESSAGE_QUICKCHAT_PRIVATE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            val recipient = readSocialName(buffer)
            if (recipient.isEmpty() || buffer.remaining() < 2) return null
            val phrase = buffer.g2()
            val parameters = buffer.readRemainingBytes()
            return Packet.NativeQuickChat(player, 2, recipient, phrase, parameters)
        }
    },
    SET_CHATFILTERSETTINGS(ClientProt.SET_CHATFILTERSETTINGS) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            val pub = buffer.g1()
            val priv = buffer.g1()
            val trade = buffer.g1()
            if (pub !in 0..3 || priv !in 0..2 || trade !in 0..2) return null
            return Packet.ChatSetting(player, pub, priv, trade)
        }
    },
    REPORT_ABUSE(ClientProt.REPORT_ABUSE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            // ScriptRunner 5002: name, rule-1, mute, comment.
            val target = buffer.string
            val rule = buffer.g1()
            val mute = readModifier(buffer.g1())
            val comment = readText(buffer)
            return Packet.ReportAbuse(player, target, rule, mute, comment)
        }
    },

    /******************************************
     * INPUT TRACKING
     ******************************************/
    EVENT_APPLET_FOCUS(ClientProt.EVENT_APPLET_FOCUS) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val focused = readModifier(buffer.g1())
            return Packet.TrackingFocus(player, focused)
        }
    },
    EVENT_CAMERA_POSITION(ClientProt.EVENT_CAMERA_POSITION) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val x = buffer.g2()
            val y = buffer.leShort
            return Packet.TrackingCameraPos(player, x, y)
        }
    },
    WINDOW_STATUS(ClientProt.WINDOW_STATUS) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // Protocol.method2002: window mode, canvas size, antialiasing mode.
            val mode = buffer.g1()
            val width = buffer.g2()
            val height = buffer.g2()
            val antiAliasing = buffer.g1()
            if (mode < 1 || mode > 3 || width == 0 || height == 0 || antiAliasing > 2) return null
            return Packet.TrackingDisplayUpdate(player, mode, width, height, antiAliasing)
        }
    },
    EVENT_MOUSE_CLICK(ClientProt.EVENT_MOUSE_CLICK) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val timing = buffer.g2()
            val coords = buffer.leInt
            val x = coords ushr 16
            val y = coords and 0xFFFF
            val rightClick = (timing and 0x8000) != 0
            val delay = timing and 0x7FFF
            return Packet.TrackingMouseClick(player, x, y, rightClick, delay)
        }
    },
    EVENT_MOUSE_MOVE(ClientProt.EVENT_MOUSE_MOVE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            // EVENT_MOUSE_MOVE: compressed records in Protocol.mainLogic.
            var mouseMoves = 0
            while (buffer.hasRemaining()) {
                val prefix = buffer.g1()
                when {
                    prefix < 128 -> buffer.get()
                    prefix < 192 -> buffer.short
                    prefix < 224 -> buffer.int
                    else -> {
                        buffer.get()
                        buffer.int
                    }
                }
                mouseMoves++
            }
            return Packet.InputCounts(player, 0, mouseMoves)
        }
    },
    EVENT_KEYBOARD(ClientProt.EVENT_KEYBOARD) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            // EVENT_KEYBOARD: Protocol.mainLogic, key byte + BE elapsed u16.
            require(buffer.remaining() % 3 == 0 && buffer.remaining() <= 225) {
                "Invalid keyboard telemetry length"
            }
            val keyPresses = buffer.remaining() / 3
            buffer.skip(buffer.remaining())
            return Packet.InputCounts(player, keyPresses, 0)
        }
    },
    EVENT_HOST_PING(ClientProt.EVENT_HOST_PING) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.HostPing(player, buffer.g2())
        }
    },
    CLIENT_PREFERENCES(ClientProt.CLIENT_PREFERENCES) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            // Preferences.encode: version 16, 39 bytes including version.
            require(buffer.remaining() == 39 && buffer.g1() == 16) {
                "Invalid revision 578 preferences payload"
            }
            val brightness = buffer.g1()
            buffer.skip(14)
            val effectsVolume = buffer.g1()
            val musicVolume = buffer.g1()
            val areaVolume = buffer.g1()
            buffer.skip(buffer.remaining())
            return Packet.ClientPreferences(player, brightness, effectsVolume, musicVolume, areaVolume)
        }
    },

    /******************************************
     * WALKING
     ******************************************/
    MOVE_GAMECLICK(ClientProt.MOVE_GAMECLICK) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            val run = readModifier(buffer.a and 0xFF)
            val x = buffer.g2()
            val z = buffer.leShort
            return Packet.WorldspaceWalk(player, x, z, run)
        }
    },
    MOVE_MINIMAPCLICK(ClientProt.MOVE_MINIMAPCLICK) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            val run = readModifier(buffer.a and 0xFF)
            val x = buffer.g2()
            val z = buffer.leShort
            val clickX = buffer.get()
            val clickY = buffer.get()
            val yaw = buffer.g2()
            // Protocol.method4427: fixed check bytes around the camera and fine coordinates.
            if (buffer.g1() != 57) return null
            buffer.get() // client camera telemetry
            buffer.get() // client camera telemetry
            if (buffer.g1() != 89) return null
            buffer.short // local player fine X
            buffer.short // local player fine Z
            if (buffer.g1() != 63) return null
            return Packet.MinimapWalk(player, x, z, clickX, clickY, yaw, run)
        }
    },
    WORLD_MAP_CLICK(ClientProt.WORLD_MAP_CLICK) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // Protocol.mainLogic / Static45: packed source coordinate, little-endian.
            val coordinate = buffer.leInt
            if ((coordinate ushr 28) > 3) return null
            return Packet.WorldMapClick(player, coordinate)
        }
    },
    FACE_HERE(ClientProt.FACE_HERE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // Stellar Dawn-only Face here action, not a RuneScape action.
            buffer.skip(buffer.remaining())
            return null
        }
    },

    /******************************************
     * INPUT PROMPT RESPONSE
     ******************************************/
    RESUME_P_COUNTDIALOG(ClientProt.RESUME_P_COUNTDIALOG) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            // ScriptRunner.java:1326-1327
            return Packet.InputPromptResponse(player, buffer.int, opcode)
        }
    },
    RESUME_P_NAMEDIALOG(ClientProt.RESUME_P_NAMEDIALOG) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            // ScriptRunner.java:1341-1343
            return Packet.InputPromptResponse(player, readText(buffer), opcode)
        }
    },
    RESUME_P_STRINGDIALOG(ClientProt.RESUME_P_STRINGDIALOG) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            // ScriptRunner.java:1341-1343
            return Packet.InputPromptResponse(player, readText(buffer), opcode)
        }
    },
    RESUME_P_OBJDIALOG(ClientProt.RESUME_P_OBJDIALOG) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.ObjDialogResponse(player, buffer.g2()) // ScriptRunner 3110: resume_objdialog.
        }
    },

    /******************************************
     * ASSORTED
     ******************************************/
    CLIENT_CHEAT(ClientProt.CLIENT_CHEAT) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // Cheat.java:428-431
            readModifier(buffer.g1()) // console flag
            val command = readText(buffer)
            if (command.isEmpty()) return null
            val name = command.substringBefore(' ')
            return Packet.Command(player, name.lowercase() + command.substring(name.length))
        }
    },
    TRANSMITVAR_VERIFYID(ClientProt.TRANSMITVAR_VERIFYID) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            // Protocol.method2432: acknowledgement of the last transmit verify ID.
            // Never let a delayed or forged acknowledgement rewind the outgoing counter.
            // Bind the acknowledgement to the receiving session in GameReadEvent.
            return Packet.TransmitVerifyAck(buffer.g2())
        }
    },
    NO_TIMEOUT(ClientProt.NO_TIMEOUT) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.Ping(player)
        }
    },
    SOUND_SONGEND(ClientProt.SOUND_SONGEND) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            return Packet.TrackFinished(player, buffer.int)
        }
    },
    EVENT_FRAME_MAP_LOADED(ClientProt.EVENT_FRAME_MAP_LOADED) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // EVENT_FRAME_MAP_LOADED: desktop frame telemetry, LoginManager.java (1057001181).
            if (buffer.int != 1057001181) return null
            return Packet.MapLoadReport(player, true)
        }
    },
    MAP_BUILD_COMPLETE(ClientProt.MAP_BUILD_COMPLETE) {
        override fun decode(player: Player, buffer: IoBuffer): Packet {
            // Client finished building the map. No reply is required.
            return Packet.MapLoadReport(player, false)
        }
    },
    REFLECTION_CHECK(ClientProt.REFLECTION_CHECK) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // ReflectionCheck.mainLogic: challenge ID, typed results, CRC32.
            validateReflectionEnvelope(player, buffer)
            return null
        }
    },
    URL_REQUEST(ClientProt.URL_REQUEST) {
        override fun decode(player: Player, buffer: IoBuffer): Packet? {
            // ScriptRunner opcode 5400: two CP1252 strings and a mode byte.
            buffer.string
            buffer.string
            buffer.get()
            if (buffer.hasRemaining()) throw IllegalArgumentException("Trailing URL request bytes")
            // Local-only policy: never relay arbitrary client URLs or launch a browser.
            return null
        }
    };

    abstract fun decode(player: Player, buffer: IoBuffer): Packet?

    companion object {
        private val opcodeMap = values().associateBy { it.opcode }

        @JvmStatic
        fun decode(player: Player, opcode: Int, buffer: IoBuffer): Packet? {
            val length = ClientProt.length(opcode)
            val actual = buffer.remaining()
            require(when {
                length >= 0 -> actual == length
                length == -1 -> actual <= 255
                length == -2 -> actual <= 65535
                else -> false
            }) { "Invalid payload length for ${ClientProt.name(opcode)}" }

            val decoder = opcodeMap[opcode]
                ?: throw IllegalArgumentException("Unhandled revision 578 opcode $opcode")
            val packet = decoder.decode(player, buffer)
            require(packet == null || !buffer.hasRemaining()) {
                "Trailing payload for ${ClientProt.name(opcode)}"
            }
            return packet
        }

        private fun decodeInterfaceAction(player: Player, buffer: IoBuffer, opcode: Int): Packet {
            val option = ClientProt.interfaceOperationIndex(opcode)
            val component = buffer.int
            val item = buffer.shortA
            val slot = buffer.g2()
            val (iface, child) = deHash(component)
            return Packet.IfAction(
                player, opcode, option, iface, child,
                if (slot == 65535) -1 else slot, if (item == 65535) -1 else item
            )
        }

        private fun deHash(hash: Int): Pair<Int, Int> = Pair(hash ushr 16, hash and 0xFFFF)

        private fun validateReflectionEnvelope(player: Player, buffer: IoBuffer) {
            require(buffer.remaining() >= 8) { "Truncated reflection response" }
            require(buffer.hasValidTrailingCrc32()) { "Invalid reflection response CRC" }
            ReflectionCheck.receive(player, buffer)
            buffer.skip(buffer.remaining())
        }

        private fun readChat(buffer: IoBuffer): String {
            if (!buffer.hasRemaining()) return ""
            val count = buffer.smart
            if (count !in 1..255) return ""
            val raw = StringUtils.decryptPlayerChat(buffer, count)
            if (raw.length != count || buffer.hasRemaining()) return ""
            val text = StringBuilder(count)
            for (character in raw) {
                val value = character.code.toByte()
                if (value.toInt() == 0) return ""
                text.append(CP1252.getFromByte(value))
            }
            return text.toString()
        }

        private fun active(player: Player, component: Int): Boolean {
            val widget = player.interfaceManager.getComponent(component ushr 16)
            return widget != null && !widget.isHidden
        }

        private fun withRun(packet: Packet, run: Boolean): Packet {
            packet.interactionRun = run
            return packet
        }

        private fun withSelection(packet: Packet, source: Int, target: Int?, sourceSlot: Int, run: Boolean?): Packet {
            packet.nativeSelection = Packet.NativeSelection(source, target, sourceSlot)
            packet.interactionRun = run
            return packet
        }

        private fun readModifier(value: Int): Boolean {
            require(value <= 1) { "Invalid interaction modifier" }
            return value == 1
        }

        private fun readSocialName(buffer: IoBuffer): String =
            StringUtils.longToString(StringUtils.stringToLong(buffer.string))

        private fun readText(buffer: IoBuffer): String {
            val value = buffer.string
            require(!buffer.hasRemaining()) { "Trailing bytes after client string" }
            return value
        }
    }
}
