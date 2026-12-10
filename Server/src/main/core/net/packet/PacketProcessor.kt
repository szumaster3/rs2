package core.net.packet

import content.global.plugins.iface.tab.NotesInterface
import content.global.plugins.iface.BookInterface
import content.minigame.trawler.plugin.FishingTrawlerContainer
import content.global.plugins.iface.tab.SummoningTabInterface
import core.game.node.entity.Entity

import core.game.interaction.InterfaceOperation

import content.data.GameAttributes
import content.global.skill.magic.SpellListener
import content.global.skill.magic.SpellListeners
import content.global.skill.magic.SpellUtils
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.ServerConstants
import core.api.*
import core.cache.def.impl.ItemDefinition
import core.cache.def.impl.ParamDefinition
import core.cache.def.impl.NPCDefinition
import core.cache.def.impl.SceneryDefinition
import core.cache.def.impl.IfaceDefinition
import core.game.container.Container
import core.game.container.impl.BankContainer
import core.game.event.ButtonClickEvent
import core.game.event.ComponentTileEvent
import core.game.event.WorldMapClickEvent
import core.game.dialogue.ItemDialogue
import core.game.interaction.*
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.combat.spell.MagicSpell
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.LogType
import core.game.node.entity.player.info.PlayerMonitor
import core.game.node.entity.player.info.Rights
import core.game.node.entity.player.info.login.LoginConfiguration
import core.game.node.entity.player.link.SpellBookManager
import core.game.node.item.GroundItem
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.command.CommandSystem
import core.game.system.communication.ClanRank
import core.game.system.communication.CommunicationInfo
import core.game.system.communication.GlobalChat
import core.game.system.communication.ProfanityFilter
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.repository.Repository
import core.game.world.update.flag.*
import core.game.world.update.flag.context.ChatMessage
import core.net.IoSession
import core.net.amsc.MSPacketRepository
import core.net.packet.`in`.Packet
import core.net.packet.`in`.RunScript
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.PlayerContext
import core.tools.Log
import core.worker.ManagementEvents
import proto.management.ClanMessage
import proto.management.JoinClanRequest
import proto.management.LeaveClanRequest
import shared.consts.Components
import java.io.PrintWriter
import java.io.StringWriter
import java.lang.Math.min
import java.util.*

object PacketProcessor {
    // The network reader and game thread share this queue. Bind each frame to
    // its original session so a reconnect cannot replay stale actions.
    private class QueuedPacket(val player: Player, val session: IoSession, val packet: Packet)
    private val queue = java.util.ArrayDeque<QueuedPacket>()

    @JvmStatic fun enqueue(player: Player, session: IoSession, pkt: Packet) {
        if (!session.isActive || player.session !== session || isLegacyOnly(pkt)) return
        // These operations carry both the wire opcode and the semantic operation.
        // Do not let historical decoder IDs enter the native listener boundary.
        if (pkt is Packet.IfAction && (pkt.optIndex !in 0..9 || ClientProt.interfaceOperationIndex(pkt.wireOpcode) != pkt.optIndex)) return
        if (pkt is Packet.ContinueOption && pkt.wireOpcode != ClientProt.IF_BUTTON_CONTINUE) return
        synchronized(queue) { queue.addLast(QueuedPacket(player, session, pkt)) }
    }

    /** Retain the historical definitions for comparison, but never dispatch them
     * through the native 578 queue. Verify acknowledgements are handled by the
     * receiving session itself, before gameplay dispatch.
     */
    private fun isLegacyOnly(pkt: Packet): Boolean = when (pkt) {
        is Packet.SlotSwitchSingleComponent, is Packet.SlotSwitchMultiComponent,
        is Packet.InteractWalk, is Packet.TrackingAfkTimeout,
        is Packet.PlayerPrefsUpdate, is Packet.PacketCountUpdate,
        is Packet.UnhandledOp, is Packet.DecodingError, is Packet.NoProcess,
        is Packet.TransmitVerifyAck, is Packet.GESetOfferItem -> true
        is Packet.InputPromptResponse -> pkt.wireOpcode != ClientProt.RESUME_P_COUNTDIALOG &&
            pkt.wireOpcode != ClientProt.RESUME_P_NAMEDIALOG && pkt.wireOpcode != ClientProt.RESUME_P_STRINGDIALOG
        else -> false
    }

    @JvmStatic fun processQueue() {
        val countThisCycle = synchronized(queue) { queue.size }
        repeat(countThisCycle) {
            val queued = synchronized(queue) { queue.pollFirst() } ?: return
            if (!queued.session.isActive || queued.player.session !== queued.session) return@repeat
            val pkt = queued.packet
            try {
                processWithNativeRun(pkt)
            } catch (e: Exception) {
                val sw = StringWriter()
                e.printStackTrace(PrintWriter(sw))
                log(this::class.java, Log.ERR, "Error Processing ${pkt::class.java.simpleName}: $sw")
            }
        }
    }

    private fun processWithNativeRun(pkt: Packet) {
        val player = when (pkt) {
            is Packet.NpcAction -> pkt.player
            is Packet.PlayerAction -> pkt.player
            is Packet.SceneryAction -> pkt.player
            is Packet.GroundItemAction -> pkt.player
            is Packet.UseWithNpc -> pkt.player
            is Packet.UseWithPlayer -> pkt.player
            is Packet.UseWithScenery -> pkt.player
            is Packet.UseWithGroundItem -> pkt.player
            is Packet.ComponentNpcAction -> pkt.player
            is Packet.ComponentPlayerAction -> pkt.player
            is Packet.ComponentSceneryAction -> pkt.player
            is Packet.ComponentGroundItemAction -> pkt.player
            else -> null
        }
        val previous = player?.currentMovement
        process(pkt)
        if (pkt.interactionRun == true && player != null) {
            val movement = player.currentMovement
            if (movement != null && movement !== previous && movement.isRunning) movement.enableInteractionRun()
        }
    }

    private fun process(pkt: Packet) {
        // Enforce the same boundary even if another internal caller is added later.
        if (isLegacyOnly(pkt)) return
        when (pkt) {
            is Packet.ItemAction -> processItemAction(pkt)
            is Packet.NpcAction -> processNpcAction(pkt)
            is Packet.SceneryAction -> processSceneryAction(pkt)
            is Packet.PlayerAction -> processPlayerAction(pkt)
            is Packet.GroundItemAction -> processGroundItemAction(pkt)
            is Packet.UseWithNpc,
            is Packet.UseWithItem,
            is Packet.UseWithScenery,
            is Packet.UseWithGroundItem,
            is Packet.UseWithPlayer -> processUseWith(pkt)

            is Packet.IfAction -> processIfAction(pkt)
            is Packet.CloseIface -> processCloseIface(pkt)
            is Packet.WorldspaceWalk,
            is Packet.MinimapWalk -> processWalkPacket(pkt)

            is Packet.AddFriend -> CommunicationInfo.add(pkt.player, pkt.username)
            is Packet.RemoveFriend -> CommunicationInfo.remove(pkt.player, pkt.username, false)
            is Packet.AddIgnore -> CommunicationInfo.block(pkt.player, pkt.username, pkt.temporary)
            is Packet.RemoveIgnore -> CommunicationInfo.remove(pkt.player, pkt.username, true)
            is Packet.ComponentItemAction,
            is Packet.ComponentPlayerAction,
            is Packet.ComponentNpcAction,
            is Packet.ComponentSceneryAction,
            is Packet.ComponentGroundItemAction -> processComponentUseWith(pkt)

            is Packet.NativeDrag -> processNativeDrag(pkt)
            is Packet.ComponentTileAction -> {
                val player = pkt.player
                if (player.locks.isInteractionLocked() || player.locks.isComponentLocked() || !activeWidget(player, pkt.source)) return
                val properties = player.interfaceManager.activeProperties(pkt.source, pkt.slot)
                if (((properties.events ushr 11) and 0x40) == 0) return
                val location = sceneLocation(player, pkt.x, pkt.z) ?: return
                player.dispatch(ComponentTileEvent(pkt.source, pkt.slot, pkt.item, location))
            }
            is Packet.WorldMapClick -> {
                if (pkt.player.interfaceManager.getComponent(Components.WORLDMAP_755)?.isHidden != false) return
                val coordinate = pkt.coordinate
                val location = Location.create((coordinate ushr 14) and 0x3fff, coordinate and 0x3fff, coordinate ushr 28)
                pkt.player.session.clientInfo.reports.lastMapSelection = location
                pkt.player.dispatch(WorldMapClickEvent(location))
            }

            is Packet.TrackingMouseClick,
            is Packet.TrackingFocus,
            is Packet.TrackingCameraPos,
            is Packet.TrackingDisplayUpdate -> processTrackingPacket(pkt)

            is Packet.Ping -> pkt.player.session.lastPing = System.currentTimeMillis()
            is Packet.HostPing -> pkt.player.session.clientInfo.reports.hostPingMillis = pkt.millis
            is Packet.ClientPreferences -> with(pkt.player.session.clientInfo.reports) {
                brightness = pkt.brightness
                effectsVolume = pkt.effectsVolume
                musicVolume = pkt.musicVolume
                areaVolume = pkt.areaVolume
            }
            is Packet.InputCounts -> with(pkt.player.session.clientInfo.reports) {
                keyPresses += pkt.keyPresses
                mouseMoves += pkt.mouseMoves
            }
            is Packet.MapLoadReport -> with(pkt.player.session.clientInfo.reports) {
                if (pkt.desktopFrame) desktopMapLoads++ else completedMapBuilds++
            }
            is Packet.JoinClan -> {
                if (pkt.clanName.isEmpty()) {
                    // ClanChat.leave sends an empty frame even when no channel is joined.
                    // It must never fall through to a JoinClanRequest with an empty name.
                    if (pkt.player.communication.currentClan.isEmpty()) return
                    val builder = LeaveClanRequest.newBuilder()
                    builder.clanName = pkt.player.communication.currentClan
                    builder.username = pkt.player.name
                    ManagementEvents.publish(builder.build())
                    return
                }
                sendMessage(pkt.player, "Attempting to join channel....:clan:")
                val builder = JoinClanRequest.newBuilder()
                builder.clanName = pkt.clanName
                builder.username = pkt.player.name
                ManagementEvents.publish(builder.build())
            }

            is Packet.SetClanRank -> {
                val rank = ClanRank.forValue(pkt.rank) ?: return
                CommunicationInfo.updateClanRank(pkt.player, pkt.username, rank)
            }

            is Packet.KickFromClan -> {
                val clan = pkt.player.communication.clan ?: return
                val target = Repository.getPlayerByName(pkt.username) ?: return
                clan.kick(pkt.player, target)
            }

            is Packet.NativeQuickChat -> {
                if (pkt.player.details.isMuted) return
                val payload = QuickChat.encode(pkt.player, pkt.phrase, pkt.parameters)
                if (payload == null || payload.size > 255) {
                    pkt.player.sendMessage("This Quick Chat phrase is not yet supported.")
                    return
                }
                when (pkt.channel) {
                    0 -> {
                        val context = ChatMessage(pkt.player, "", 0, 0)
                        context.nativeQuickChat = payload
                        pkt.player.updateMasks.register(EntityFlag.Chat, context)
                    }
                    1 -> QuickChatDelivery.clan(pkt.player, payload)
                    2 -> QuickChatDelivery.privateMessage(pkt.player, pkt.recipient, payload)
                }
            }

            is Packet.InputPromptResponse -> {
                val script = pkt.player.getAttribute<((Any) -> Unit)?>("runscript", null) ?: return
                if (pkt.player.locks.isInteractionLocked()) return
                RunScript.processInput(pkt.player, pkt, script)
            }

            is Packet.ReportAbuse -> {
                if (pkt.target.isNullOrEmpty()) {
                    sendMessage(pkt.player, "Invalid player name.")
                    return
                }
                if (!GameWorld.accountStorage.checkUsernameTaken(pkt.target.lowercase())) {
                    sendMessage(pkt.player, "Invalid player name.")
                    return
                }
                if (pkt.target.equals(pkt.player.username, true)) {
                    pkt.player.sendMessage("You can't report yourself!")
                    return
                }
                // Revision 578 uses a different offence table. Preserve its wire ID.
                val offence = pkt.rule + 1
                if (offence !in setOf(5, 6, 7, 8, 10, 12, 14, 16, 17, 18, 19, 20, 21, 22)) return
                val comment = pkt.comment.replace(Regex("[\\r\\n]"), " ").take(80)
                val muteRequested = pkt.modMute && pkt.player.details.rights != Rights.REGULAR_PLAYER
                PlayerMonitor.log(pkt.player, LogType.COMMAND,
                    "${pkt.player.name}-${pkt.target}-Abuse Report offence=$offence muteRequested=$muteRequested comment=$comment")
                sendMessage(pkt.player, "Thank you, your abuse report has been received.")
            }

            is Packet.TrackFinished -> pkt.player.musicPlayer.onTrackFinished(pkt.trackId)

            is Packet.ObjDialogResponse -> ItemDialogue.resume(pkt.player, pkt.itemId)

            is Packet.Command -> {
                PlayerMonitor.log(pkt.player, LogType.COMMAND, pkt.commandLine)
                CommandSystem.commandSystem.parse(pkt.player, pkt.commandLine)
            }

            is Packet.ChatMessage -> {
                if (rejectChatPassword(pkt.player, pkt.message)) return
                if (pkt.player.details.isMuted)
                    pkt.player.sendMessage("You have been muted due to breaking a rule.")
                else {
                    if (!pkt.clan && ServerConstants.ENABLE_GLOBALCHAT && pkt.message.startsWith("//")) {
                        if (getAttribute(pkt.player, GlobalChat.ATTR_GLOBAL_MUTE, false))
                            return

                        val messages = splitChatMessage(ProfanityFilter.filter(pkt.message.substring(2)), pkt.player.name.length + 3, false)
                        for (message in messages) {
                            if (message.isNotBlank())
                                GlobalChat.process(pkt.player.username, message, Rights.getChatIcon(pkt.player))
                        }
                        return
                    } else if (pkt.clan || (pkt.message.startsWith("/") && pkt.player.communication.clan != null)) {
                        if (pkt.player.communication.clan == null) return
                        val messages = splitChatMessage(
                            ProfanityFilter.filter(if (pkt.clan) pkt.message else pkt.message.substring(1)),
                            pkt.player.communication.clan.name.length + pkt.player.name.length,
                            pkt.player.details.rights.ordinal != 0
                        )
                        for (message in messages) {
                            if (message.isBlank()) continue
                            val builder = ClanMessage.newBuilder()
                            builder.sender = pkt.player.name
                            builder.clanName = pkt.player.communication.clan.owner.lowercase().replace(" ", "_")
                            builder.message = message
                            builder.rank = Rights.getChatIcon(pkt.player)
                            ManagementEvents.publish(builder.build())
                        }
                        return
                    }
                    PlayerMonitor.logChat(pkt.player, "public", pkt.message)
                    val filtered = ProfanityFilter.filter(pkt.message)
                    val ctx = ChatMessage(pkt.player, filtered, pkt.effects, filtered.length)
                    pkt.player.updateMasks.register(EntityFlag.Chat, ctx)
                }
            }

            is Packet.ChatSetting -> {
                MSPacketRepository.sendChatSetting(pkt.player, pkt.public, pkt.private, pkt.trade)
                pkt.player.settings.updateChatSettings(pkt.public, pkt.private, pkt.trade)
            }

            is Packet.PrivateMessage -> {
                if (rejectChatPassword(pkt.player, pkt.message)) return
                if (pkt.player.details.isMuted)
                    pkt.player.sendMessage("You have been muted due to breaking a rule.")
                else
                    CommunicationInfo.sendMessage(pkt.player, pkt.username, ProfanityFilter.filter(pkt.message))
                PlayerMonitor.logPrivateChat(pkt.player, pkt.username, pkt.message)
            }

            is Packet.ContinueOption -> {
                val player = pkt.player
                if (BookInterface.supports(pkt.iface)) {
                    val book = player.interfaceManager.opened ?: return
                    if (book.id != pkt.iface || book.isHidden || pkt.slot != -1 || player.locks.isComponentLocked()) return
                    if (!allowsWidgetOperation(player, pkt.iface, pkt.child, pkt.slot, 0)) return
                    InterfaceListeners.runNative(player, book, InterfaceOperation.CONTINUE_INDEX, pkt.child, pkt.slot, -1)
                    return
                }
                val component = player.interfaceManager.chatbox ?: return
                if (component.id != pkt.iface || component.isHidden) return
                if (!allowsWidgetOperation(player, pkt.iface, pkt.child, pkt.slot, 0)) return
                // Continue is deliberately independent of the ordinary component lock:
                // dialogue and tutorial progression can use it while other buttons are locked.
                player.debug("[CONTINUE OPT]----------")
                player.debug("Iface: ${pkt.iface}")
                player.debug("Child: ${pkt.child}")
                player.debug("Slot: ${pkt.slot}")
                player.debug("------------------------")
                if (player.dialogueInterpreter.dialogue == null) {
                    // The owning chatbox must close successfully before its action can run.
                    val action = player.dialogueInterpreter.actions.firstOrNull()
                    player.interfaceManager.closeChatbox()
                    if (player.interfaceManager.hasChatbox() || player.dialogueInterpreter.dialogue != null) return
                    if (action != null) {
                        action.handle(player, pkt.child)
                        return
                    }
                    if (!InterfaceListeners.runNative(player, component, InterfaceOperation.CONTINUE_INDEX, pkt.child, pkt.slot, -1))
                        component.plugin?.handle(player, component, InterfaceOperation.CONTINUE, pkt.child, pkt.slot, -1)
                    return
                }
                player.dialogueInterpreter.handle(pkt.iface, pkt.child)
            }

            //if (!getAttribute(GameAttributes.TUTORIAL_COMPLETE, false)) {
            //    packetDispatch.sendRunScript(102, "s", messages[0]);
            is Packet.ItemExamine -> {
                val def = ItemDefinition.forId(pkt.id) ?: return
                pkt.player.debug("[ITEM] ID: ${pkt.id} Value: ${def.cost} Model: ${def.interfaceModelId}")
                if (!pkt.player.getAttribute(GameAttributes.TUTORIAL_COMPLETE, false))
                    pkt.player.packetDispatch.sendRunScript(102, "s", def.examine)
                  else
                    pkt.player.sendMessage(def.examine)

            }

            is Packet.SceneryExamine -> {
                val def = SceneryDefinition.forId(pkt.id) ?: return
                pkt.player.debug("[SCENERY]---------------------")
                pkt.player.debug("ID: ${pkt.id}")
                def.configFile?.let { pkt.player.debug("Varbit: ${it.id}") }
                pkt.player.debug("------------------------------")
                if (!pkt.player.getAttribute(GameAttributes.TUTORIAL_COMPLETE, false))
                    pkt.player.packetDispatch.sendRunScript(102, "s", def.examine)
                else
                    pkt.player.sendMessage(def.examine)
            }

            is Packet.NpcExamine -> {
                val def = NPCDefinition.forId(pkt.id)
                pkt.player.debug("[NPC]-------------------------")
                pkt.player.debug("ID: ${pkt.id}")
                if (def.configFileId != -1)
                    pkt.player.debug("Varbit: ${def.configFileId}")
                pkt.player.debug("------------------------------")
                if (!pkt.player.getAttribute(GameAttributes.TUTORIAL_COMPLETE, false))
                    pkt.player.packetDispatch.sendRunScript(102, "s", def.examine)
                else
                    pkt.player.sendMessage(def.examine)
            }


            else -> log(this::class.java, Log.WARN, "Unprocessed Packet: ${pkt::class.java.simpleName}")
        }
    }

    private fun processTrackingPacket(pkt: Packet) {
        when (pkt) {
            is Packet.TrackingFocus -> pkt.player.session.clientInfo.reports.focused = pkt.isFocused
            is Packet.TrackingDisplayUpdate -> {
                pkt.player.session.clientInfo.screenWidth = pkt.screenWidth
                pkt.player.session.clientInfo.screenHeight = pkt.screenHeight
                pkt.player.session.clientInfo.displayMode = pkt.displayMode
                pkt.player.interfaceManager.switchWindowMode(pkt.windowMode)
            }

            is Packet.TrackingAfkTimeout -> {
               // pkt.player.packetDispatch.sendLogout()
            }

            is Packet.TrackingCameraPos -> with(pkt.player.session.clientInfo.reports) {
                cameraYaw = pkt.x
                cameraPitch = pkt.y
            }

            is Packet.TrackingMouseClick -> with(pkt.player.session.clientInfo.reports) {
                val button = if (pkt.isRightClick) "right" else "left"
                lastClick = "$button (${pkt.x}, ${pkt.y}), ${pkt.delay * 50} ms"
            }

            else -> {}
        }
    }

    // Native OPNPC/OPPLAYER and IF_ON_* carry an index, not the entity type.
    // Reject slots that were not in the observer's last transmitted list or have since been recycled.
    private fun resolveNpc(player: Player, index: Int): NPC? {
        if (index !in 1..minOf(32766, ServerConstants.MAX_NPCS)) return null
        val npc = player.renderInfo.localNpcIndices[index] ?: return null
        return npc.takeIf { it.index == index && Repository.npcs[index] === it && it.isActive &&
            it.location.z == player.location.z && !it.isHidden(player) &&
            it.definition.getVisibleMorphId(player) != -1 }
    }

    private fun resolvePlayer(player: Player, index: Int, allowSelf: Boolean = false): Player? {
        if (index !in 1..minOf(2047, ServerConstants.MAX_PLAYERS)) return null
        if (index == player.index) return player.takeIf { allowSelf && it.isActive }
        val other = player.renderInfo.localPlayerIndices[index] ?: return null
        return other.takeIf { it.index == index && Repository.players[index] === it && it.isActive &&
            it.location.z == player.location.z && !it.isInvisible }
    }

    // Client Protocol.method4427 sends absolute X/Z from the current 104x104 scene.
    // Reject invalid coordinates before RegionManager can load or index a remote region.
    private fun sceneLocation(player: Player, x: Int, z: Int): Location? {
        if (x !in 0..16383 || z !in 0..16383 || player.location.z !in 0..3) return null
        val scene = player.playerFlags.lastSceneGraph ?: return null
        val location = Location.create(x, z, player.location.z)
        return location.takeIf { it.getSceneX(scene) in 0..103 && it.getSceneY(scene) in 0..103 }
    }

    private fun resolveGroundItem(player: Player, id: Int, x: Int, z: Int): GroundItem? {
        val location = sceneLocation(player, x, z) ?: return null
        return GroundItemManager.get(id, location, player)?.takeIf { it.isActive && !it.isRemoved }
    }

    private fun resolveScenery(player: Player, id: Int, x: Int, z: Int): Scenery? {
        val location = sceneLocation(player, x, z) ?: return null
        val scenery = RegionManager.getObject(location.z, location.x, location.y, id) ?: return null
        return scenery.takeIf { it.id == id && it.isActive && it.isRenderable && it.location == location &&
            it.definition.getVisibleMorphId(player) != -1 }
    }

    private fun activeWidget(player: Player, hash: Int): Boolean =
        player.interfaceManager.getComponent(hash ushr 16)?.isHidden == false

    // The client filters NPC, ground-item and scenery targets using targetParam's
    // integer default. Player and component target menus do not apply this filter.
    private fun allowsTargetParam(player: Player, param: Int, target: Node): Boolean {
        if (param == -1 || (target !is NPC && target !is Scenery && target !is GroundItem)) return true
        val defaultValue = ParamDefinition.forId(param)?.defaultInt ?: 0
        return when (target) {
            is NPC -> {
                val id = target.definition.getVisibleMorphId(player)
                id != -1 && NPCDefinition.forId(id).getParam(param, defaultValue) != defaultValue
            }
            is Scenery -> {
                val id = target.definition.getVisibleMorphId(player)
                id != -1 && SceneryDefinition.forId(id).getParam(param, defaultValue) != defaultValue
            }
            is GroundItem -> target.definition.getParam(param, defaultValue) != defaultValue
            else -> true
        }
    }

    // Static spellbook components use cache properties unless the server overrides them.
    private fun allowsSpellTarget(selection: Packet.NativeSelection, iface: Int, child: Int, type: Int,
                                  player: Player, target: Node): Boolean {
        if (selection.source != ((iface shl 16) or child) || selection.sourceSlot != 65535) return false
        val component = IfaceDefinition.forId(iface, child) ?: return false
        if (component.version != 3 || component.type == null) return false
        val mask = when (type) {
            SpellListener.GROUND_ITEM -> 0x1
            SpellListener.NPC -> 0x2
            SpellListener.OBJECT -> 0x4
            SpellListener.PLAYER -> if (target === player) 0x10 else 0x8
            SpellListener.ITEM -> 0x20
            else -> return false
        }
        // Component.method4106 / ServerActiveProperties.getTargetMask; menu builders
        // Static327, Static241, Static184 and Static6 distinguish these target types.
        val properties = player.interfaceManager.activeProperties(selection.source, -1)
        return ((properties.events ushr 11) and mask) != 0 &&
            allowsTargetParam(player, properties.targetParam, target)
    }

    // Cache 578: inventory_init / script1448 (inv_93), script1450 (inv_95), script787 (inv_94).
    private fun nativeContainer(player: Player, hash: Int): Container? {
        if (!activeWidget(player, hash)) return null
        return when (hash) {
            (Components.INVENTORY_149 shl 16) -> player.inventory
            (Components.BANK_V2_SIDE_763 shl 16) -> if (player.bank.isOpen) player.inventory else null
            ((Components.BANK_V2_MAIN_762 shl 16) or 87) -> if (player.bank.isOpen) player.bank else null
            ((Components.EQUIP_SCREEN2_667 shl 16) or 14) -> player.equipment
            else -> null
        }
    }

    private fun processNativeDrag(pkt: Packet.NativeDrag) {
        val player = pkt.player
        if (player.locks.isInteractionLocked() || player.locks.isComponentLocked() ||
            !activeWidget(player, pkt.target)) return
        if (NotesInterface.acceptsDrop(pkt.source, pkt.target)) {
            // interface_34 declares static candrop targets; notes_build creates text rows.
            if (pkt.sourceItem == 65535 && pkt.targetItem == 65535 && pkt.targetSlot == 65535 &&
                (player.interfaceManager.activeProperties(pkt.target, -1).events and (1 shl 21)) != 0) {
                NotesInterface.handleDrop(player, pkt.sourceSlot, pkt.target)
            }
            return
        }
        val trawlerInterface = FishingTrawlerContainer.INTERFACE_ID
        if (pkt.source == ((trawlerInterface shl 16) or FishingTrawlerContainer.CONTAINER_CHILD)) {
            if (!activeWidget(player, pkt.source)) return
            val container = player.getAttribute<FishingTrawlerContainer>("ft-container") ?: return
            if (pkt.target ushr 16 == trawlerInterface &&
                (pkt.target and 65535) in FishingTrawlerContainer.BANK_MODEL_CHILD..FishingTrawlerContainer.BANK_TEXT_CHILD &&
                pkt.targetSlot == 65535 && pkt.targetItem == 65535 &&
                pkt.sourceSlot in 0 until container.capacity() &&
                (player.interfaceManager.activeProperties(pkt.source, pkt.sourceSlot).events ushr 18 and 7) == 1 &&
                (player.interfaceManager.activeProperties(pkt.target, -1).events and (1 shl 21)) != 0) {
                container.depositToBank(pkt.sourceSlot, pkt.sourceItem)
            }
            return
        }
        val container = nativeContainer(player, pkt.source) ?: return
        if (pkt.sourceSlot !in 0 until container.capacity()) return
        val item = container[pkt.sourceSlot] ?: return
        if (item.id != pkt.sourceItem) return
        if (pkt.source == pkt.target) {
            if (container !== player.inventory && container !== player.bank) return
            // Static45: the actual drop child must allow drag targeting (bit 21).
            if ((player.interfaceManager.activeProperties(pkt.target, pkt.targetSlot).events and (1 shl 21)) == 0) return
            // inventory_init creates graphic children 0..27 and rectangle children 28..55.
            // inventory_drag maps the latter back to inv_93 slots; rectangles have no objId.
            val rectangleTarget = pkt.source == (Components.INVENTORY_149 shl 16) && pkt.targetSlot in 28..55
            val targetSlot = if (rectangleTarget) pkt.targetSlot - 28 else pkt.targetSlot
            if (targetSlot !in 0 until container.capacity() || pkt.sourceSlot == targetSlot) return
            val target = container[targetSlot]
            if (rectangleTarget) {
                if (pkt.targetItem != 65535) return
            } else if ((target?.id ?: 65535) != pkt.targetItem) return
            if (container === player.bank) {
                // Empty cells are hidden by script1456. Cross-tab inserts need boundary updates.
                if (target == null) return
                if (player.bank.isInsertItems && player.bank.getTabByItemSlot(pkt.sourceSlot) != player.bank.getTabByItemSlot(targetSlot)) {
                    player.bank.moveToTab(pkt.sourceSlot, player.bank.getTabByItemSlot(targetSlot), targetSlot)
                } else {
                    switchItem(pkt.sourceSlot, targetSlot, container, player.bank.isInsertItems, player)
                }
            } else if (pkt.source == (Components.INVENTORY_149 shl 16) || pkt.source == (Components.BANK_V2_SIDE_763 shl 16)) {
                switchItem(pkt.sourceSlot, targetSlot, container, false, player)
            }
            return
        }
        // Static bank tab headers: enum_1613; the target is not an inventory slot.
        if (pkt.source != ((Components.BANK_V2_MAIN_762 shl 16) or 87) || (pkt.target ushr 16) != Components.BANK_V2_MAIN_762 ||
            pkt.targetSlot != 65535 || pkt.targetItem != 65535) return
        val tab = BankContainer.tabIndexForButton(pkt.target and 65535)
        if (tab < 0) return
        // View all moves to the ungrouped bank section.
        player.bank.moveToTab(pkt.sourceSlot, if (tab == 0) BankContainer.TAB_SIZE - 1 else tab, -1)
    }

    // Historical implementation kept for reference until deletion is authorized.
    @Deprecated("Inactive 530 slot switch; use processNativeDrag for IF_DRAG.")
    @Suppress("unused")
    private fun processSlotSwitch(pkt: Packet) {
        //TODO refactor this to function as callbacks to InterfaceListeners, e.g. onSlotSwitch
        //TODO See above TODO, I hate Arios. This was hardcoded in the packet decoder.
        if (pkt is Packet.SlotSwitchMultiComponent) {
            if (pkt.destIface == Components.BANK_V2_MAIN_762) {
                if (pkt.destChild == 73) {
                    val container = pkt.player.bank
                    switchItem(pkt.sourceSlot, pkt.destSlot, container, pkt.player.bank.isInsertItems, pkt.player)
                } else {
                    val tabIndex = BankContainer.getArrayIndex(pkt.destChild)
                    if (tabIndex > -1) {
                        val secondSlot =
                            if (tabIndex == 10) pkt.player.bank.freeSlot() else pkt.player.bank.tabStartSlot[tabIndex] + pkt.player.bank.getItemsInTab(
                                tabIndex
                            )
                        val inSlot: Item = pkt.player.bank.get(pkt.sourceSlot)
                        if (secondSlot == -1 && pkt.player.bank.remove(inSlot)) {
                            pkt.player.bank.add(inSlot)
                            return
                        }
                        val childId = pkt.player.bank.getTabByItemSlot(pkt.sourceSlot)
                        if (secondSlot > pkt.sourceSlot) {
                            pkt.player.bank.insert(pkt.sourceSlot, secondSlot - 1)
                        } else if (pkt.sourceSlot > secondSlot) {
                            pkt.player.bank.insert(pkt.sourceSlot, secondSlot)
                        }
                        pkt.player.bank.increaseTabStartSlots(tabIndex)
                        pkt.player.bank.decreaseTabStartSlots(childId)
                        pkt.player.bank.setTabConfigurations()
                        return
                    }
                }
                return
            } else {
                switchItem(pkt.sourceSlot, pkt.destSlot, pkt.player.inventory, false, pkt.player)
            }
        } else if (pkt is Packet.SlotSwitchSingleComponent) {
            val container = if (pkt.iface == Components.BANK_V2_MAIN_762) pkt.player.bank else pkt.player.inventory
            switchItem(pkt.sourceSlot, pkt.destSlot, container, pkt.isInsert, pkt.player)
        }
    }

    private fun processComponentUseWith(pkt: Packet) {
        val iface: Int
        val child: Int
        val target: Node
        val targetId: Int
        val player: Player
        val type: Int
        if (pkt is Packet.ComponentGroundItemAction) {
            player = pkt.player
            child = pkt.child
            iface = pkt.iface
            target = resolveGroundItem(player, pkt.itemId, pkt.x, pkt.y)
                ?: return sendClearMinimap(player).also { sendMessage(player, "Too late!") }
            targetId = pkt.itemId
            type = SpellListener.GROUND_ITEM
        } else if (pkt is Packet.ComponentPlayerAction) {
            player = pkt.player
            child = pkt.child
            iface = pkt.iface
            target = resolvePlayer(player, pkt.otherIndex, allowSelf = true) ?: return sendClearMinimap(player)
            targetId = target.id
            type = SpellListener.PLAYER
        } else if (pkt is Packet.ComponentSceneryAction) {
            player = pkt.player
            child = pkt.child
            iface = pkt.iface
            target = resolveScenery(player, pkt.sceneryId, pkt.x, pkt.y) ?: return sendClearMinimap(player)
            targetId = pkt.sceneryId
            type = SpellListener.OBJECT
        } else if (pkt is Packet.ComponentNpcAction) {
            player = pkt.player
            child = pkt.child
            iface = pkt.iface
            target = resolveNpc(player, pkt.npcIndex) ?: return sendClearMinimap(player)
            targetId = target.id
            type = SpellListener.NPC
        } else {
            if (pkt !is Packet.ComponentItemAction) return
            player = pkt.player
            child = pkt.child
            iface = pkt.iface
            val container = pkt.nativeSelection?.target?.let { nativeContainer(player, it) }
                ?: if (pkt.nativeSelection == null) player.inventory else return
            // Item-target spell listeners operate on inventory slots; do not cast on bank/equipment.
            if (container !== player.inventory) return
            // The current native inventory is the only configured component target (bit 22).
            if (pkt.nativeSelection != null) {
                val hash = pkt.nativeSelection?.target ?: return
                if (hash != (Components.INVENTORY_149 shl 16) ||
                    (player.interfaceManager.activeProperties(hash, pkt.slot).events and (1 shl 22)) == 0) return
            }
            target = container[pkt.slot] ?: return
            targetId = pkt.itemId
            type = SpellListener.ITEM
        }

        val selection = pkt.nativeSelection
        if (selection != null && (!activeWidget(player, selection.source) ||
                (selection.target != null && !activeWidget(player, selection.target)))) return
        if (player.locks.isInteractionLocked() || player.locks.isComponentLocked()) return
        if (target !is Item && !target.isActive) return
        if (targetId != target.id)
            return
        if (player.getAttribute("magic:delay", -1) > GameWorld.ticks)
            return
        val book = SpellUtils.getBookNameFromInterface(iface)
        if (book != "none" && player.spellBookManager.spellBook != iface) return
        if (book != "none" && selection != null && !allowsSpellTarget(selection, iface, child, type, player, target)) return
        if (book != "none") {
            player.settings.interruptRest()
            player.scripts.interruptQueuedActions()
            SpellListeners.run(child, type, book, player, target)
        }
        when (iface) {
            Components.MAGIC_LUNAR_430, Components.MAGIC_192, Components.MAGIC_ZAROS_193 -> SpellBookManager.SpellBook.forInterface(iface)
                ?.let { MagicSpell.castSpell(player, it, child, target) }

            Components.LORE_STATS_SIDE_662, Components.TOPSTAT_LORE_747 -> {
                if (selection == null || !allowsSpellTarget(selection, iface, child, type, player, target)) return
                val familiar = player.familiarManager.familiar ?: run {
                    player.sendMessage("You don't have a familiar.")
                    return
                }
                val component = IfaceDefinition.forId(iface, child) ?: return
                when (component.targetVerb) {
                    "Cast" -> {
                        if (!SummoningTabInterface.matchesSpecialMove(player, iface, child)) return
                        if (target is Player && target !== player && target.prayer.curses[core.game.node.entity.player.link.prayer.CurseType.DEFLECT_SUMMONING]) {
                            player.sendMessage("Your target is protected against familiar special attacks.")
                            return
                        }
                        player.settings.interruptRest()
                        familiar.executeSpecialMove(FamiliarSpecial(target, iface, child, target as? Item))
                    }
                    "Attack" -> {
                        if (!(iface == Components.LORE_STATS_SIDE_662 && child == 65 || iface == Components.TOPSTAT_LORE_747 && child in intArrayOf(14, 21))) return
                        if (target !is Entity || target === player || target === familiar || familiar.isInvisible ||
                            !familiar.location.withinDistance(player.location, 15) ||
                            !familiar.canAttack(target) || !familiar.isOwnerAttackable()) return
                        player.settings.interruptRest()
                        familiar.properties.combatPulse.attack(target)
                    }
                }
            }
        }
    }

    private fun processWalkPacket(pkt: Packet) {
        val player: Player
        val x: Int
        val y: Int
        val isRunning: Boolean
        if (pkt is Packet.WorldspaceWalk) {
            player = pkt.player
            x = pkt.destX
            y = pkt.destY
            isRunning = pkt.isRun
        } else if (pkt is Packet.InteractWalk) {
            player = pkt.player
            x = pkt.destX
            y = pkt.destY
            isRunning = pkt.isRun
        } else {
            if (pkt !is Packet.MinimapWalk) return
            player = pkt.player
            x = pkt.destX
            y = pkt.destY
            isRunning = pkt.isRun
            //there's more data in this packet, we're just not using it
        }

        val requested = Location.create(x, y, player.location.z)
        val loc = truncatedLocationOrNull(player, requested) ?: requested
        var canWalk = !player.locks.isMovementLocked()

        if (canWalk && player.interfaceManager.isOpened() && !player.interfaceManager.opened!!.definition!!.isWalkable)
            canWalk = canWalk && player.interfaceManager.close()
        if (!canWalk) {
            player.debug("[WALK ACTION]-- Action canceled: player locked or interfaces open.")
            return sendClearMinimap(player)
        }

        if (pkt is Packet.InteractWalk) {
            // The interaction packet supplies the actual destination and movement.
            player.walkingQueue.isRunning = isRunning
            return
        }

        val manager = player.interfaceManager
        val canInterrupt = when {
            manager.hasMovementInterruptibleChatbox() -> manager.interruptChatbox()
            !manager.hasChatbox() -> player.dialogueInterpreter.close()
            else -> true
        }
        if (!canInterrupt) return sendClearMinimap(player)

        player.face(null)
        player.faceLocation(null)
        player.scripts.interruptAction(preserveRestAnimation = true)

        player.pulseManager.run(object : MovementPulse(player, loc, isRunning) {
            override fun pulse(): Boolean {
                if (isRunning)
                    player.walkingQueue.isRunning = false
                return true
            }
        })
    }

    private fun processCloseIface(pkt: Packet.CloseIface) {
        val player = pkt.player
        if (player.getAttribute("logging_in", false)) {
            if (player.session.isActive && !player.isPlaying) LoginConfiguration.configureGameWorld(player)
            return
        }
        if (player.interfaceManager.isOpened()) player.scripts.removeWeakScripts()
        player.interfaceManager.close()
        if (player.getAttribute<Any?>("worldMap:viewing") != null) {
            player.removeAttribute("worldMap:viewing")
            player.packetDispatch.sendWindowsPane(if (player.interfaceManager.isResizable) Components.TOPLEVEL_FULLSCREEN_746 else Components.TOPLEVEL_548, 2)
            player.unlock()
        }
    }

    // Protocol.method4681 checks isButtonEnabled(op - 1) even when onOp exists.
    // Static6.method142 exposes Continue only for events bit 0. Both are keyed by
    // (component hash, activeComponentId), not by the parent widget alone.
    private fun allowsWidgetOperation(player: Player, iface: Int, child: Int, slot: Int, bit: Int): Boolean {
        if (iface !in 0..65535 || child !in 0..65535 || slot !in -1..65534 || bit !in 0..10) return false
        val definition = IfaceDefinition.forId(iface, child) ?: return false
        if (definition.type == null || definition.version != 3) return false
        val hash = (iface shl 16) or child
        return (player.interfaceManager.activeProperties(hash, slot).events and (1 shl bit)) != 0
    }

    // Only apply server-container identity checks to cache/CS2-confirmed item widgets.
    // Other dynamic widgets may display catalogue items, prices or non-item children.
    private fun validButtonItem(pkt: Packet.IfAction): Boolean {
        val hash = (pkt.iface shl 16) or pkt.child
        if (hash != (Components.INVENTORY_149 shl 16) && hash != (Components.BANK_V2_SIDE_763 shl 16) &&
            hash != ((Components.BANK_V2_MAIN_762 shl 16) or 87) && hash != ((Components.EQUIP_SCREEN2_667 shl 16) or 14)) return true
        val container = nativeContainer(pkt.player, hash) ?: return false
        if (pkt.slot !in 0 until container.capacity()) return false
        return container[pkt.slot]?.id == pkt.itemId
    }

    private fun processIfAction(pkt: Packet.IfAction) {
        if (pkt.optIndex !in 0..9) return
        val listenerOperation = InterfaceOperation.listenerId(pkt.optIndex)
        val player = pkt.player
        if (player.getAttribute("logging_in", false)) return
        player.debug("[IF ACTION]--------------------------")
        player.debug("Iface: ${pkt.iface}, Button: ${pkt.child}")
        player.debug("Slot: ${pkt.slot}, ItemID: ${pkt.itemId}")
        player.debug("RCM Index: ${pkt.optIndex}, Op: ${ClientProt.name(pkt.wireOpcode)}")
        player.debug("-------------------------------------")
        if (player.locks.isComponentLocked()) return
        val initial = player.interfaceManager.getComponent(pkt.iface) ?: return
        if (initial.isHidden || !allowsWidgetOperation(player, pkt.iface, pkt.child, pkt.slot, pkt.optIndex + 1) ||
            !validButtonItem(pkt)) return
        if (pkt.iface != 900 && player.dialogueInterpreter.dialogue != null && pkt.iface != Components.CHAT1_64 && pkt.iface != Components.TOPLEVEL_FULLSCREEN_746 && pkt.iface != Components.TOPLEVEL_548)
            player.dialogueInterpreter.close()
        // Closing a dialogue may replace the active interface or its access masks.
        val c = player.interfaceManager.getComponent(pkt.iface) ?: return
        if (c.isHidden || player.locks.isComponentLocked() ||
            !allowsWidgetOperation(player, pkt.iface, pkt.child, pkt.slot, pkt.optIndex + 1) || !validButtonItem(pkt)) return
        if (player.zoneMonitor.clickButton(pkt.iface, pkt.child, pkt.slot, pkt.itemId, listenerOperation)) return
        // Inventory 149:0 uses dynamic IF_BUTTON children in revision 578.
        // inventory_init maps item options 1,2,3,4,5 to widget operations 1,2,3,7,8.
        if (pkt.iface == Components.INVENTORY_149 && pkt.child == 0) {
            if (pkt.slot !in 0 until player.inventory.capacity()) return
            val item = player.inventory.get(pkt.slot) ?: return
            if (pkt.itemId != item.id) return
            if (pkt.optIndex == 9) {
                sendMessage(player, item.definition.examine)
                return
            }
            val itemOption = when (pkt.optIndex) {
                0, 1, 2 -> pkt.optIndex
                6 -> 3
                7 -> 4
                else -> return
            }
            if (itemOption !in item.interaction.options.indices) return
            processItemAction(Packet.ItemAction(player, itemOption, item.id, pkt.slot, pkt.iface, pkt.child))
            return
        }
        val plugin = c.plugin
        if (pkt.iface == content.region.other.tutorial_island.plugin.CharacterDesign.INTERFACE_ID) {
            if (pkt.optIndex == 0 && content.region.other.tutorial_island.plugin.CharacterDesign.handleButtons(player, pkt.child, pkt.slot)) {
                player.dispatch(ButtonClickEvent(c.id, pkt.child))
            }
            return
        }
        player.dispatch(ButtonClickEvent(c.id, pkt.child))
        if (core.game.node.entity.player.link.AutocastManager.handle(player, pkt.iface, pkt.child, pkt.optIndex)) return
        if (!InterfaceListeners.runNative(player, c, pkt.optIndex, pkt.child, pkt.slot, pkt.itemId))
            plugin?.handle(player, c, listenerOperation, pkt.child, pkt.slot, pkt.itemId)
    }

    private fun selectedContainer(pkt: Packet, player: Player, iface: Int, target: Boolean = false): Container? {
        val native = pkt.nativeSelection ?: return getLikelyContainerForIface(player, iface)
        val hash = if (target) native.target ?: return null else native.source
        // 763:0 has bank transfer operations, not the inventory Use/target permissions.
        if (hash != (Components.INVENTORY_149 shl 16)) return null
        val container = nativeContainer(player, hash) ?: return null
        // Native use-with content consumes inventory items; bank/equipment targets require explicit listeners.
        return container.takeIf { it === player.inventory }
    }

    private fun processUseWith(pkt: Packet) {
        val node: Node
        var childNode: Node? = null
        val item: Item
        val itemId: Int
        val nodeId: Int
        val type: IntType
        val player: Player
        if (pkt is Packet.UseWithNpc) {
            val container = selectedContainer(pkt, pkt.player, pkt.iface) ?: return sendClearMinimap(pkt.player)
            itemId = pkt.itemId
            val itemSlot = pkt.slot
            item = container[itemSlot] ?: return sendClearMinimap(pkt.player)
            node = resolveNpc(pkt.player, pkt.npcIndex) ?: return sendClearMinimap(pkt.player)
            childNode = node.getShownNPC(pkt.player)
            nodeId = node.id
            type = IntType.NPC
            player = pkt.player
        } else if (pkt is Packet.UseWithScenery) {
            val source = pkt.nativeSelection?.source
            val container = if (source == null) pkt.player.inventory else selectedContainer(pkt, pkt.player, source ushr 16) ?: return
            if (container !== pkt.player.inventory) return
            item = container[pkt.slot] ?: return sendClearMinimap(pkt.player)
            node = resolveScenery(pkt.player, pkt.sceneryId, pkt.x, pkt.y) ?: return sendClearMinimap(pkt.player)
            childNode = node.asScenery().getChild(pkt.player)
            itemId = pkt.itemId
            nodeId = node.id
            type = IntType.SCENERY
            player = pkt.player
        } else if (pkt is Packet.UseWithItem) {
            val containerUsed = selectedContainer(pkt, pkt.player, pkt.usedIface) ?: return
            val containerWith = selectedContainer(pkt, pkt.player, pkt.usedWithIface, true) ?: return
            item = containerUsed[pkt.usedSlot] ?: return
            node = containerWith[pkt.usedWithSlot] ?: return
            itemId = pkt.usedId
            nodeId = pkt.usedWithId
            type = IntType.ITEM
            player = pkt.player
        } else if (pkt is Packet.UseWithGroundItem) {
            val container = selectedContainer(pkt, pkt.player, pkt.iface) ?: return
            item = container[pkt.slot] ?: return
            itemId = pkt.usedId
            node = resolveGroundItem(pkt.player, pkt.withId, pkt.x, pkt.y)
                ?: return
            nodeId = pkt.withId
            type = IntType.GROUND_ITEM
            player = pkt.player
        } else {
            if (pkt !is Packet.UseWithPlayer) return
            val container = selectedContainer(pkt, pkt.player, pkt.iface) ?: return sendClearMinimap(pkt.player)
            item = container[pkt.slot] ?: return sendClearMinimap(pkt.player)
            itemId = pkt.itemId
            node = resolvePlayer(pkt.player, pkt.otherIndex, allowSelf = true) ?: return sendClearMinimap(pkt.player)
            type = IntType.PLAYER
            nodeId = node.id
            player = pkt.player
        }

        if (node !is Item && !node.isActive) return sendClearMinimap(player)
        // Native inventory selections carry the created source slot, not static slot -1.
        // Check the actual per-slot target settings before running any content listener.
        pkt.nativeSelection?.let { selection ->
            val properties = player.interfaceManager.activeProperties(selection.source, selection.sourceSlot)
            val mask = when (type) {
                IntType.GROUND_ITEM -> 0x1
                IntType.NPC -> 0x2
                IntType.SCENERY -> 0x4
                IntType.PLAYER -> if (node === player) 0x10 else 0x8
                IntType.ITEM -> 0x20
            }
            if (((properties.events ushr 11) and mask) == 0 ||
                !allowsTargetParam(player, properties.targetParam, node)) return sendClearMinimap(player)
            if (pkt is Packet.UseWithItem) {
                val hash = selection.target ?: return
                if ((player.interfaceManager.activeProperties(hash, pkt.usedWithSlot).events and (1 shl 22)) == 0) return
            }
        }
        if (item.id != itemId)
            return sendClearMinimap(player)
        if (node.id != nodeId)
            return sendClearMinimap(player)

        if (player.locks.isInteractionLocked() || player.locks.isMovementLocked() || player.locks.isComponentLocked())
            return sendClearMinimap(player)

        if (type != IntType.ITEM && !interruptWorldDialogue(player)) return sendClearMinimap(player)
        player.settings.interruptRest()
        player.scripts.interruptAction()
        if (player.zoneMonitor.useWith(item, node))
            return
        if (InteractionListeners.run(item, node, type, player))
            return
        if (childNode != null && childNode.id != node.id) {
            if (InteractionListeners.run(item, childNode, type, player))
                return
        }
        val flipped = type == IntType.ITEM && item.id < node.id
        val event = if (flipped)
            NodeUsageEvent(player, 0, node, item)
        else
            NodeUsageEvent(player, 0, item, childNode ?: node)
        if (PluginInteractionManager.handle(player, event))
            return
        UseWithHandler.run(event)
    }

    private fun processGroundItemAction(pkt: Packet.GroundItemAction) {
        val player = pkt.player
        if (player.locks.isInteractionLocked()) return sendClearMinimap(player)
        val item = resolveGroundItem(player, pkt.id, pkt.x, pkt.y) ?: return sendClearMinimap(player)
        val option = item.interaction[pkt.optIndex]
        if (option == null) {
            InteractPlugin.handleInvalidInteraction(player, item, Option.NULL)
            return sendClearMinimap(player)
        }
        if (!interruptWorldDialogue(player)) return sendClearMinimap(player)
        player.settings.interruptRest()
        player.scripts.interruptAction()
        if (PluginInteractionManager.handle(player, item, option))
            return
        if (InteractionListeners.run(item.id, IntType.GROUND_ITEM, option.name, player, item))
            return
        if (InteractionListeners.run(item.id, IntType.ITEM, option.name, player, item))
            return
        item.interaction.handle(player, option)
    }

    private fun processPlayerAction(pkt: Packet.PlayerAction) {
        val player = pkt.player
        if (player.locks.isInteractionLocked()) return sendClearMinimap(player)
        val other = resolvePlayer(player, pkt.otherIndex) ?: return sendClearMinimap(player)
        // SET_INTERACTION populates the observing client's own menu (Static243.options).
        val option = player.interaction[pkt.optIndex] ?: return sendClearMinimap(player)
        if (!interruptWorldDialogue(player)) return sendClearMinimap(player)
        player.settings.interruptRest()
        player.scripts.interruptAction()
        if (!InteractionListeners.run(-1, IntType.PLAYER, option.name.lowercase(), player, other)) {
            other.interaction.handle(player, option)
        }
    }

    private fun processSceneryAction(pkt: Packet.SceneryAction) {
        val player = pkt.player
        if (player.locks.isInteractionLocked()) return sendClearMinimap(player)
        val location = sceneLocation(player, pkt.x, pkt.y) ?: return sendClearMinimap(player)
        var scenery = resolveScenery(player, pkt.id, pkt.x, pkt.y)
        var objId = pkt.id

        // Retain the historical cellar compatibility only at its original tiles.
        if (scenery == null && location.z == 0 && location.y == 9618 &&
            ((pkt.id == 6898 && location.x == 3219) || (pkt.id == 6899 && location.x == 3221))) {
            scenery = Scenery(pkt.id, location)
        }

        // Random Event Maze chests are overridden by the walls, which needs to be hacked in.
        // if ((scenery?.id == 3626 || scenery?.id == 3635) && (objId in 3635..3636)) {
        //     scenery = MazeInterface.overrideScenery(scenery, objId)
        // }

        // Family crest levers don't have varps associated with them, so their state is validated with attributes
        // instead, and they always appear as their down/odd variant in the server's map
        if (scenery == null && objId in 2421..2426 && objId % 2 == 0 &&
            player.getAttribute("family-crest:witchaven-lever:${objId - 1}", false)) {
            // Accept the historical alternate visual ID only if the corresponding base exists.
            scenery = resolveScenery(player, objId - 1, pkt.x, pkt.y)
            if (scenery != null) objId -= 1
        }

        if (scenery == null || scenery.id != objId || !scenery.isActive) {
            player.debug("[SCENERY INTERACT] NULL OR MISMATCH OR INACTIVE")
            InteractPlugin.handleInvalidInteraction(player, scenery, Option.NULL)
            return sendClearMinimap(player)
        }

        val wrapperChild = scenery.getChild(player)
        val option = wrapperChild.interaction[pkt.optIndex]

        if (option == null) {
            player.debug("[SCENERY INTERACT] NULL OPTION")
            InteractPlugin.handleInvalidInteraction(player, scenery, Option.NULL)
            return sendClearMinimap(player)
        }

        val hasWrapper = wrapperChild.id != scenery.id

        player.debug("[SCENERY INTERACT]------------------------------")
        player.debug("ID: ${wrapperChild.id}, Option: ${option.name}[${option.index}]")
        player.debug("Loc: ${scenery.location}, Dir: ${scenery.direction}")
        if (hasWrapper) {
            player.debug("WrapperID: ${scenery.id}, ${scenery.definition.configFile?.let { "Varbit: ${it.id}" } ?: "Varp: ${scenery.definition.configId}"}")
        }
        player.debug("------------------------------------------------")

        if (!interruptWorldDialogue(player)) return sendClearMinimap(player)
        player.settings.interruptRest()
        player.scripts.interruptAction()
        if (InteractionListeners.run(wrapperChild.id, IntType.SCENERY, option.name, player, wrapperChild))
            return
        if (PluginInteractionManager.handle(player, wrapperChild))
            return
        wrapperChild.interaction.handle(player, option)
    }

    private fun processNpcAction(pkt: Packet.NpcAction) {
        if (pkt.player.locks.isInteractionLocked()) return sendClearMinimap(pkt.player)
        val npc = resolveNpc(pkt.player, pkt.npcIndex) ?: return sendClearMinimap(pkt.player)

        val wrapperChild = npc.getShownNPC(pkt.player)
        val option = wrapperChild.interaction[pkt.optIndex]

        if (option == null) {
            InteractPlugin.handleInvalidInteraction(pkt.player, npc, Option.NULL)
            return sendClearMinimap(pkt.player)
        }

        val hasWrapper = wrapperChild.id != npc.id

        pkt.player.debug("[NPC INTERACT]-------------------")
        pkt.player.debug("ID: ${wrapperChild.id}, Index: ${pkt.npcIndex}")
        pkt.player.debug("Option: ${option.name}[${option.index}]")
        pkt.player.debug("SpawnLoc: ${npc.properties.spawnLocation}")
        if (hasWrapper) {
            pkt.player.debug("WrapperID: ${npc.id}, Varbit: ${npc.definition.configFileId}")
        }
        pkt.player.debug("---------------------------------")

        if (!interruptWorldDialogue(pkt.player)) return sendClearMinimap(pkt.player)
        val preserveRest = option.name.equals("talk-to", true) || option.name.equals("listen-to", true)
        if (!preserveRest) pkt.player.settings.interruptRest()
        pkt.player.scripts.interruptAction(preserveRestAnimation = preserveRest)
        if (InteractionListeners.run(wrapperChild.id, IntType.NPC, option.name, pkt.player, npc))
            return
        if (PluginInteractionManager.handle(pkt.player, wrapperChild, option))
            return
        npc.interaction.handle(pkt.player, option)
    }

    private fun processItemAction(pkt: Packet.ItemAction) {
        val container = getLikelyContainerForIface(pkt.player, pkt.iface) ?: return
        if (pkt.slot !in 0 until container.capacity())
            return
        val item = container.get(pkt.slot) ?: return
        if (item.id != pkt.itemId)
            return
        val option = item.interaction[pkt.optIndex] ?: return
        if (pkt.player.locks.isInteractionLocked())
            return
        pkt.player.settings.interruptRest()
        pkt.player.scripts.interruptAction()
        item.interaction.handleItemOption(pkt.player, option, container)
        pkt.player.debug("[ITEM INTERACT] ID: ${item.id}, Slot: ${pkt.slot}, Opt: ${option.name}")
    }

    private fun getLikelyContainerForIface(player: Player, iface: Int): Container? {
        return when (iface) {
            Components.INVENTORY_149 -> player.inventory
            Components.BANK_V2_MAIN_762 -> player.bank
            Components.EQUIP_SCREEN2_667 -> player.equipment
            else -> null
        }
    }

    /**
     * Interrupts ordinary chatbox dialogues before a new world interaction.
     * Tutorial instructions and walkable informational panels remain visible.
     */
    private fun interruptWorldDialogue(player: Player): Boolean {
        val manager = player.interfaceManager
        return !manager.hasMovementInterruptibleChatbox() || manager.interruptChatbox()
    }

    private fun sendClearMinimap(player: Player) {
        PacketRepository.send(Encoders578.CLEAR_MINIMAP_FLAG, PlayerContext(player))
    }

    fun switchItem(slot: Int, secondSlot: Int, container: Container?, insert: Boolean, player: Player) {
        if (container == null || slot < 0 || slot >= container.toArray().size || secondSlot < 0 || secondSlot >= container.toArray().size) {
            return
        }
        if (player.interfaceManager.hasChatbox() && !getAttribute(player, "close_c_", false)) {
            if (!player.interfaceManager.interruptChatbox()) return
        }
        val item = container[slot]
        val second = container[secondSlot]
        if (item == null) {
            return
        }
        player.settings.interruptRest()
        if (slot != secondSlot && container === player.inventory) player.scripts.interruptQueuedActions()
        if (!insert) {
            container.replace(second, slot, false)
            container.replace(item, secondSlot, false)
            item.index = secondSlot
            if (second != null) {
                second.index = slot
            }
        } else {
            container.insert(slot, secondSlot, false)
        }
        container.refresh()
    }

    private fun rejectChatPassword(player: Player, message: String): Boolean {
        if (player.session?.chatPasswordGuard?.matches(message) != true) return false
        player.sendMessage("You appear to be telling someone your password - please don't! If you are not, please change your password to something more obscure!")
        return true
    }

    fun splitChatMessage(message: String, clanLength: Int, rankPresent: Boolean): ArrayList<String> {
        val messages = ArrayList<String>()

        val effectiveCutoff = BASE_CHAT_CUTOFF - (clanLength + if (rankPresent) 9 else 0)
        var counter = 0
        for (token in message.split(" ")) {
            if (counter + token.length > effectiveCutoff)
                break
            counter += token.length + 1
        }
        messages.add(message.substring(0, min(counter, message.length)))
        if (counter < message.length)
            messages.add(message.substring(counter, message.length))

        return messages
    }

    const val BASE_CHAT_CUTOFF = 81
}
