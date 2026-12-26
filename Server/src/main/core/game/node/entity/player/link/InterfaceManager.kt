package core.game.node.entity.player.link

import content.data.GameAttributes
import content.data.Quests
import content.global.plugins.iface.tab.NotesInterface
import content.global.plugins.iface.tab.ObjectiveInterface
import content.region.other.tutorial_island.plugin.TutorialStage
import core.api.getQuestStage
import core.api.log
import core.cache.Cache
import core.cache.def.impl.IfaceDefinition
import core.game.component.Component
import core.game.component.InterfaceType
import core.game.dialogue.ItemDialogue
import core.game.event.InterfaceCloseEvent
import core.game.event.InterfaceOpenEvent
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.combat.graves.GraveController
import core.game.node.entity.player.Player
import core.game.world.GameWorld.settings
import core.net.IoSession
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.AccessMaskContext
import core.net.packet.out.PacketContext.InterfaceContext
import core.net.packet.out.PacketContext.WindowsPaneContext
import core.tools.Log
import shared.consts.Components
import shared.consts.Vars

/**
 * Manages player interface lifecycles, gameframe attachments and widget state for revision 578.
 *
 * @author Emperor
 */
class InterfaceManager(val player: Player) {
    private var packetCount = 0
    private var modalPane: Int? = null
    private var attachmentSession: IoSession? = null
    private var logoutButtonHidden = false
    private val removedTabSlots = BooleanArray(DEFAULT_TABS.size)
    private var followerTabRemoved = false
    private var gravestoneTimerSent = false

    fun openModalPane(component: Component): Component? = openMain(component, modal = true)

    private fun openMain(component: Component, modal: Boolean): Component? {
        checkSession()
        if (!close()) return null
        if (modal) {
            modalPane = component.id
            opened = component
            PacketRepository.send(Encoders578.IF_OPENTOP, WindowsPaneContext(player, component.id, 0))
            component.openModal(player)
        } else {
            if (component.id == 775 || component.id == 795) component.definition!!.type = InterfaceType.VIEWPORT
            component.open(player)
            if (opened != null && opened !== component) return null
            opened = component
        }
        if (opened !== component) return null
        if (player.hasModalOpen()) player.scripts.removeWeakScripts()
        if (opened !== component) return null
        val afterOpen = component.afterOpen
        component.afterOpen = null
        afterOpen?.invoke()
        if (opened !== component) return null
        player.dispatch(InterfaceOpenEvent(component))
        return component.takeIf { opened === it }
    }

    val isModalPaneOpen: Boolean
        get() = modalPane != null

    fun acceptsModalInput(id: Int): Boolean {
        val root = modalPane ?: return true
        val visited = mutableSetOf<Int>()
        fun belongs(group: Int): Boolean {
            if (group == root) return true
            if (!visited.add(group)) return false
            return attachments.any { (key, attachment) -> attachment.id == group && belongs(key ushr 16) }
        }
        return belongs(id)
    }

    var windowsPane: Component? = null
        private set

    var opened: Component? = null

    @JvmField
    var tabs: Array<Component?> = arrayOfNulls(DEFAULT_TABS.size)

    @JvmField
    var chatbox: Component? = null

    var singleTab: Component? = null
        private set

    @JvmField
    var overlay: Component? = null

    @JvmField
    var currentTabIndex: Int = 3

    fun openWindowsPane(windowsPane: Component) {
        checkSession()
        this.windowsPane = windowsPane
        if (windowsPane.definition!!.type != InterfaceType.WINDOW_PANE) {
            log(this.javaClass, Log.WARN, "Set interface type to WINDOW_PANE for component " + windowsPane.id + ", definition requires updating!")
            windowsPane.definition.type = InterfaceType.WINDOW_PANE
        }

        PacketRepository.send(Encoders578.IF_OPENTOP, WindowsPaneContext(player, windowsPane.id, 0))
        windowsPane.open(player)
        refreshGravestoneTimer()

        player.dispatch(InterfaceOpenEvent(windowsPane))
    }

    fun openComponent(componentId: Int): Component? = open(Component(componentId))

    fun open(component: Component): Component? = openMain(component, modal = false)

    fun isOpened(): Boolean = opened != null

    fun hasChatbox(): Boolean = chatbox?.let { it.id != DEFAULT_CHATBOX } == true

    /**
     * Runs close callbacks and restores the gameframe when a temporary root closes.
     * */
    fun close(): Boolean {
        val closing = opened
        if (overlay?.id == Components.TOTAL_BLACKNESS_333) closeOverlay()
        if (closing == null || opened !== closing) return opened == null
        if (!closing.close(player) || opened !== closing) return opened == null

        opened = null
        if (modalPane == closing.id) {
            closeModalChildren(closing.id)
            modalPane = null
            val newRoot = Gameframe.root(player.session?.clientInfo?.isResizable == true)
            val restoreType = if (closing.id == Components.WORLDMAP_755) 2 else 0
            moveGameframe(windowPaneId, newRoot, restoreType)
        } else {
            closeSubInterface(closing)
        }
        val afterClose = closing.afterClose
        closing.afterClose = null
        player.dispatch(InterfaceCloseEvent(closing))
        afterClose?.invoke()
        if (opened == null) restoreInput(closing)
        return opened == null
    }

    private fun restoreInput(closing: Component) {
        val stage = player.getAttribute(GameAttributes.TUTORIAL_STAGE, -1)
        if (!player.getAttribute(GameAttributes.TUTORIAL_COMPLETE, false) && stage in 0..72) {
            val acceptedDesign = stage == 0 && closing.id == 900 && player.getAttribute("char-design:accepted", false)
            if (!acceptedDesign && !player.isArtificial && !hasChatbox() && player.dialogueInterpreter.dialogue == null) {
                TutorialStage.load(player, stage, false)
            }
            return
        }
        if (player.getAttribute<Any?>("runscript", null) == null) return
        player.removeAttribute("runscript")
        player.removeAttribute("input-type")
        player.removeAttribute("parseamount")
        player.packetDispatch.sendRunScript(101, "")
    }

    val isWalkable: Boolean
        get() {
            val component = opened ?: return true
            return modalPane == null && component.id != 389 && component.definition?.isWalkable == true
        }

    fun close(component: Component): Boolean {
        if (opened === component) return close()
        if (!component.close(player)) return false
        if (component.id != DEFAULT_CHATBOX) closeSubInterface(component)
        return true
    }

    fun closeChatbox() {
        val closing = chatbox ?: return
        if (closing.id == DEFAULT_CHATBOX || !closing.close(player) || chatbox !== closing) return
        openChatbox(DEFAULT_CHATBOX)
        player.packetDispatch.sendRunScript(101, "")
    }

    /**
     * Locked tutorial instructions do not react to ordinary interaction or movement.
     */
    fun isLockedTutorialChatbox(): Boolean {
        val component = chatbox ?: return false
        return (component.id == Components.TUTORIAL_TEXT_372 || component.id == Components.TUTORIAL_TEXT2_421 ||
            component.id in Components.MESSAGE1_210..Components.MESSAGE5_214) &&
            component.closeEvent != null && player.getAttribute("close_c_", false) &&
            !player.getAttribute(GameAttributes.TUTORIAL_COMPLETE, false) &&
            player.getAttribute(GameAttributes.TUTORIAL_STAGE, -1) in 1..72
    }

    fun shouldInterruptChatbox(): Boolean {
        if (isLockedTutorialChatbox()) return false
        val interpreter = player.dialogueInterpreter
        if (interpreter.dialogue != null || interpreter.actions.isNotEmpty() || interpreter.activeTopics.isNotEmpty()) return true
        val component = chatbox ?: return false
        if (component.id == DEFAULT_CHATBOX || component.id == Components.TUTORIAL_TEXT_372 ||
            component.id == Components.TUTORIAL_TEXT2_421) return false
        return component.id == 389 || component.definition?.isWalkable != true
    }

    /**
     * Interrupts the active dialogue without closing a replacement opened by its callbacks.
     */
    fun interruptChatbox(): Boolean {
        if (isLockedTutorialChatbox() || chatbox?.id == Components.GAME_INTERFACE_740) return true
        val interpreter = player.dialogueInterpreter
        val dialogue = interpreter.dialogue
        closeChatbox()
        if (hasChatbox()) return false
        if (interpreter.dialogue !== dialogue) return interpreter.dialogue == null
        if ((dialogue != null || interpreter.actions.isNotEmpty() || interpreter.activeTopics.isNotEmpty()) &&
            !interpreter.close()) return false
        return !hasChatbox() && interpreter.dialogue == null
    }

    fun openSingleTab(component: Component): Component {
        if (component.definition!!.type != InterfaceType.SINGLE_TAB) {
            log(this.javaClass, Log.WARN, "Set interface type to SINGLE_TAB for component " + component.id + ", definition requires updating!")
            component.definition.type = InterfaceType.SINGLE_TAB
        }
        component.open(player)
        return component.also { singleTab = it }
    }

    fun closeSingleTab(): Boolean {
        val tab = singleTab ?: return true
        if (!close(tab)) return false
        if (singleTab === tab) singleTab = null
        return true
    }

    @JvmOverloads
    fun removeAllTabs(includeLogout: Boolean = false) {
        val count = if (includeLogout) tabs.size else tabs.lastIndex
        removeTabs(*IntArray(count) { it })
    }

    fun isTabRemoved(slot: Int): Boolean {
        checkSession()
        return removedTabSlots[slot]
    }

    fun removeTabs(vararg tabs: Int) {
        checkSession()
        require(tabs.all { it in this.tabs.indices })
        // The legacy quest slot also covers the new journal-related tabs.
        val slots = if (2 in tabs && 7 !in tabs) tabs + 7 else tabs
        var changeViewedTab = false
        for (slot in slots.distinct()) {
            val tab = this.tabs[slot]
            if (tab != null && !close(tab)) continue
            // Direct attachments can outlive a logical component reference.
            closeGameframeTab(if (slot == 14) LOGOUT_TAB else protocolTabIndex(slot))
            this.tabs[slot] = null
            removedTabSlots[slot] = true
            if (slot == currentTabIndex) changeViewedTab = true
        }
        if (2 in tabs && removedTabSlots[2]) {
            closeGameframeTab(AREA_TASKS_TAB)
            closeGameframeTab(NOTES_TAB)
        }
        // Legacy slot 7 was Follower Details, now a separate native slot.
        if (7 in tabs) {
            followerTabRemoved = true
            closeGameframeTab(FOLLOWER_TAB)
        }
        val gameplayTabsRemoved = (0 until this.tabs.lastIndex).all { this.tabs[it] == null } &&
            removedTabSlots[2] && followerTabRemoved
        if (gameplayTabsRemoved) {
            // script115(-1) only clears the graphics in large mode. The native
            // tab-click script resets the selection in both gameframes.
            currentTabIndex = -1
            player.packetDispatch.sendRunScript(1303, "i", -1)
        } else if (changeViewedTab) {
            val currentIndex = if (this.tabs[3] != null) 3 else
                (0 until this.tabs.lastIndex).firstOrNull { this.tabs[it] != null } ?: -1
            if (currentIndex >= 0) setViewedTab(currentIndex)
        }
        if (logoutButtonHidden || removedTabSlots[14]) applyLogoutButtonVisibility()
    }

    fun restoreTabs() {
        rebuildTabs(restore = true)
        if (currentTabIndex == -1) setViewedTab(3)
    }

    @JvmOverloads
    fun openDefaultTabs(restoreSelection: Boolean = false) {
        rebuildTabs(restore = false)
        if (restoreSelection && currentTabIndex == -1) setViewedTab(3)
        if (player.properties.autocastSpell != null) AutocastManager.restore(player)
    }

    private fun defaultTab(slot: Int): Component = when (slot) {
        0 -> player.getExtension<WeaponInterface>(WeaponInterface::class.java)
            ?: WeaponInterface(player).also { player.addExtension(WeaponInterface::class.java, it) }
        6 -> Component(player.spellBookManager.spellBook)
        else -> Component(DEFAULT_TABS[slot])
    }

    private fun rebuildTabs(restore: Boolean) {
        checkSession()
        val restoreLogout = removedTabSlots[14]
        removedTabSlots.fill(false)
        followerTabRemoved = false
        val checkAttachments = player.session?.isActive == true && !player.isArtificial && Gameframe.isGameframe(windowPaneId)
        for (slot in tabs.indices) {
            val tab = if (restore) tabs[slot] else null
            val index = if (slot == 14) LOGOUT_TAB else protocolTabIndex(slot)
            if (tab == null) {
                openTab(slot, defaultTab(slot))
            } else if (tab.isHidden || (checkAttachments && !isAttached(windowPaneId, Gameframe.tabChild(windowPaneId, index), tab.id))) {
                openTab(slot, tab)
                tab.isHidden = false
            }
            if (slot == 7) {
                for ((extra, id) in listOf(AREA_TASKS_TAB to Components.AREA_TASK_259, NOTES_TAB to NotesInterface.ID)) {
                    if (!restore || !isAttached(windowPaneId, Gameframe.tabChild(windowPaneId, extra), id)) {
                        openExtraTab(extra, id)
                    }
                }
            }
        }
        restoreFollowerDetails()
        if (restoreLogout || logoutButtonHidden) applyLogoutButtonVisibility()
    }

    @JvmOverloads
    fun openInfoBars(refresh: Boolean = false) {
        checkSession()
        val root = windowPaneId
        openWalkableInterface(root, if (isResizable) 169 else 134, Components.TOPSTAT_HITPOINTS_748, refresh)
        openWalkableInterface(root, if (isResizable) 170 else 136, Components.TOPSTAT_PRAYER_749, refresh)
        openWalkableInterface(root, if (isResizable) 171 else 137, Components.TOPSTAT_RUN_750, refresh)
        if (hasSummoningAccess()) {
            // subchanged and script810 read varbit 4280 when attaching the orb.
            if (core.api.getVarbit(player, Vars.VARBIT_SUMMONING_ORB_ENABLED_4280) != 1) core.api.setVarbit(player, Vars.VARBIT_SUMMONING_ORB_ENABLED_4280, 1)
            openWalkableInterface(root, if (isResizable) 172 else 139, Components.TOPSTAT_LORE_747)
            restoreFollowerDetails()
            if (!player.familiarManager.hasFamiliar()) closeFollowerDetails()
        }
        setMultiwayIndicator(player.properties.isMultiZone)
        if (logoutButtonHidden || removedTabSlots[14]) applyLogoutButtonVisibility()
    }

    fun showFollowerDetails() {
        checkSession()
        if (!Gameframe.isGameframe(windowPaneId)) return
        if (!player.familiarManager.hasFamiliar()) return
        if (isAttached(windowPaneId, Gameframe.tabChild(windowPaneId, FOLLOWER_TAB), Components.LORE_STATS_SIDE_662)) {
            player.packetDispatch.sendRunScript(115, "i", FOLLOWER_TAB)
        }
    }

    fun closeFollowerDetails() {
        checkSession()
        if (!Gameframe.isGameframe(windowPaneId)) return
        val child = Gameframe.tabChild(windowPaneId, FOLLOWER_TAB)
        val attached = isAttached(windowPaneId, child, Components.LORE_STATS_SIDE_662)
        if (!attached && !(followerTabRemoved && player.familiarManager.hasFamiliar())) return
        if (isAttached(windowPaneId, if (isResizable) 172 else 139, Components.TOPSTAT_LORE_747)) {
            // script2471 uses the old NPC varp to clear the previous special-move icon.
            player.packetDispatch.sendRunScript(2471, "")
        }
        if (attached) closeGameframeTab(FOLLOWER_TAB)
    }

    private fun closeGameframeTab(index: Int) {
        if (!Gameframe.isGameframe(windowPaneId)) return
        closeSubInterface(getComponentHash(windowPaneId, Gameframe.tabChild(windowPaneId, index)))
    }

    private fun restoreFollowerDetails() {
        if (followerTabRemoved || !Gameframe.isGameframe(windowPaneId)) return
        if (!hasSummoningAccess()) return
        if (!player.familiarManager.hasFamiliar()) return
        if (!isAttached(windowPaneId, if (isResizable) 172 else 139, Components.TOPSTAT_LORE_747)) return
        openWalkableInterface(windowPaneId, Gameframe.tabChild(windowPaneId, FOLLOWER_TAB), Components.LORE_STATS_SIDE_662)
    }

    fun openTab(slot: Int, component: Component?) {
        checkSession()
        check(!(component!!.id == 884 && component !is WeaponInterface)) { "Attack tab can only be instanced as " + WeaponInterface::class.java.canonicalName + "!" }
        if (component.definition!!.tabIndex != slot) {
            log(this.javaClass, Log.WARN, "Set tab index to " + slot + " for component " + component.id + ", definition requires updating!")
            component.definition.tabIndex = slot
        }
        if (component.definition.type != InterfaceType.TAB) {
            log(this.javaClass, Log.WARN, "Set interface type to TAB for component " + component.id + ", definition requires updating!")
            component.definition.type = InterfaceType.TAB
        }
        if (component.id == Components.PRAYER_271) {
            player.prayer.curses.restoreBook()
            // The client defaults varcs to -1. prayer_load_buttons installs Activate only in mode 0.
            core.api.setVarc(player, Vars.VARC_PRAYER_QUICK_EDIT_MODE_181, 0)
            player.removeAttribute("quick-prayer-edit")
        }
        removedTabSlots[slot] = false
        val spellBook = if (slot == 6) SpellBookManager.SpellBook.forInterface(component.id) else null
        if (spellBook != null) core.api.setVarbit(player, Vars.VARBIT_MAGIC_SPELLBOOK_357, spellBook.ordinal)
        component.open(player)
        tabs[slot] = component
        if (spellBook != null) {
            // script2057 listens to varp 1376 and sorts using the active spellbook (varbit 357).
            player.packetDispatch.sendVarp(1376, core.api.getVarp(player, 1376))
        }
        if (component.id == Components.EMOTES_464) player.packetDispatch.sendRunScript(EMOTE_REFRESH_SCRIPT, "")
        if (component.id == Components.MUSIC_V3_187) {
            // Play is transmitted; Unlock hint is handled locally by script833.
            core.api.sendIfaceSettings(player, 2, 1, component.id, 0, 767)
        }
        if (component.id == 190) ObjectiveInterface.enableQuestOptions(player)
        if (component.id == ObjectiveInterface.ID) ObjectiveInterface.sync(player)
        if (component.id == Components.PRAYER_271) {
            // prayer_load_buttons creates the normal prayer children from enum_2279.
            core.api.sendIfaceSettings(player, 2, 8, component.id, 0, 26)
            core.api.sendIfaceSettings(player, 2, 42, component.id, 0, 26)
        }
        if (component.id == 149) {
            val mask = core.api.IfaceSettingsBuilder().enableOptions(0, 1, 2, 6, 7, 9)
                .setUseOnSettings(true, true, true, true, false, true)
                .enableSlotSwitch().enableNullSlotSwitch().enableUseOnSelf().setInterfaceEventsDepth(1).build()
            core.api.sendIfaceSettings(player, mask, 0, 149, 0, 27)
            // inventory_init creates a second layer of 28 rectangle drop targets.
            // ServerActiveProperties.method1853 checks bit 21 on the actual destination child.
            core.api.sendIfaceSettings(player, core.api.IfaceSettingsBuilder().enableSlotSwitch().build(), 0, 149, 28, 55)
        }
        val button = Gameframe.tabButton(windowPaneId, if (slot == 14) LOGOUT_TAB else protocolTabIndex(slot))
        if (button != null) core.api.sendIfaceSettings(player, 2, button, windowPaneId, -1, -1)
        if (slot == 14) core.api.sendIfaceSettings(player, 2, 6, Components.LOGOUT_182, -1, -1)
    }

    fun openTab(component: Component) {
        if (component.definition!!.tabIndex < 0) {
            log(this.javaClass, Log.WARN, "No component definitions found for tab " + component.id + "!")
            return
        }
        openTab(component.definition.tabIndex, component)
    }

    fun openChatbox(componentId: Int) {
        openChatbox(Component(componentId))
    }

    fun openChatbox(component: Component) {
        val previous = chatbox
        if (previous !== component) {
            // Continuations belong to the chatbox that registered them.
            player.dialogueInterpreter.actions.clear()
            player.dialogueInterpreter.activeTopics.clear()
            previous?.let { ItemDialogue.cancel(player, it) }
        }
        if (previous != null && previous.id != DEFAULT_CHATBOX && previous.id != component.id) {
            closeSubInterface(previous)
        }
        if (component.id == DEFAULT_CHATBOX) {
            openDefaultChatFrame()
            chatbox = component
        } else {
            chatbox = component
            val definition = component.definition!!
            when {
                // These IF3 layouts scale their rows to the chatbox height.
                // subchanged displays the full-size dialogue on 752:13.
                component.id in Components.CHAT1_64..Components.CHAT_NP4_71 || component.id in Components.MULTI2_228..Components.MULTI5_CHAT_235 || component.id in Components.NPCCHAT1_241..Components.NPCCHAT_NP4_248 ||
                    component.id in Components.MESSAGE1_210..Components.MESSAGE5_214 || component.id == Components.TUTORIAL_TEXT_372 || component.id == Components.TUTORIAL_TEXT2_421 || component.id == 513 ->
                    definition.type = InterfaceType.FULL_CHATBOX
                definition.type !in CHATBOX_TYPES -> {
                    log(this.javaClass, Log.WARN, "Set interface type to CHATBOX for component ${component.id}, definition requires updating!")
                    definition.type = InterfaceType.DIALOGUE
                }
            }
            component.open(player)
            if (chatbox === component && player.hasModalOpen()) player.scripts.removeWeakScripts()
        }
    }

    // Keep identity equality so that a replacement is distinct from the attachment it displaced.
    private class Attachment(val id: Int, val walkable: Boolean)

    // Includes attachments from direct packet callers and is reset when the session changes.
    private val attachments = linkedMapOf<Int, Attachment>()

    data class ActiveProperties(val events: Int, val targetParam: Int)
    private data class PropertyRange(val first: Int, val last: Int, val value: Int)
    private val eventOverrides = mutableMapOf<Int, List<PropertyRange>>()
    private val paramOverrides = mutableMapOf<Int, List<PropertyRange>>()

    // Replace only the covered interval, preserving the other ranges and the other field.
    // Static components use slot -1; created children use non-negative slot indices.
    @Synchronized
    fun setActiveProperties(hash: Int, first: Int, last: Int, value: Int, targetParam: Boolean) {
        checkSession()
        require(first in -1..65534 && last in first..65534)
        val overrides = if (targetParam) paramOverrides else eventOverrides
        val updated = mutableListOf<PropertyRange>()
        for (range in overrides[hash].orEmpty()) {
            if (range.last < first || range.first > last) {
                updated.add(range)
            } else {
                if (range.first < first) updated.add(range.copy(last = first - 1))
                if (range.last > last) updated.add(range.copy(first = last + 1))
            }
        }
        updated.add(PropertyRange(first, last, value))
        overrides[hash] = updated
    }

    @Synchronized
    fun getActiveProperties(hash: Int, slot: Int): ActiveProperties {
        checkSession()
        if (slot !in -1..65534) return ActiveProperties(0, -1)
        // Protocol SET_INTERFACE_SETTINGS / WIDGETSTRUCT_SETTING: a new created child
        // starts at (events=0, targetParam=-1); static components inherit cache defaults.
        val definition = if (slot == -1) IfaceDefinition.forId(hash ushr 16, hash and 65535) else null
        val events = eventOverrides[hash]?.firstOrNull { slot in it.first..it.last }?.value
            ?: definition?.events ?: 0
        val param = paramOverrides[hash]?.firstOrNull { slot in it.first..it.last }?.value
            ?: definition?.targetParam ?: -1
        return ActiveProperties(events, param)
    }

    private fun clearActiveProperties(group: Int) {
        eventOverrides.keys.removeAll { it ushr 16 == group }
        paramOverrides.keys.removeAll { it ushr 16 == group }
    }

    @Synchronized
    private fun checkSession() {
        val session = player.session
        if (attachmentSession !== session) {
            attachments.clear()
            eventOverrides.clear()
            paramOverrides.clear()
            attachmentSession = session
            gravestoneTimerSent = false
            modalPane = null
            logoutButtonHidden = false
            removedTabSlots.fill(false)
            followerTabRemoved = false
        }
    }

    private fun getComponentHash(parent: Int, child: Int): Int = (parent shl 16) or child

    /** Reopens an attachment and replays its widget settings if no nested panels would be lost. */
    @Synchronized
    fun resetInterfaceAnimations(id: Int): Boolean {
        if (id !in 0..65535 || player.session?.isActive != true || player.isArtificial) return false
        checkSession()
        if (id == (modalPane ?: windowsPane?.id)) {
            PacketRepository.send(Encoders578.IF_OPENTOP, WindowsPaneContext(player, id, 0))
            refreshGravestoneTimer()
            return true
        }

        val (key, attachment) = attachments.entries.firstOrNull { it.value.id == id } ?: return false
        val parent = key ushr 16
        val child = key and 65535
        val index = Cache.getIndexes()[3] ?: return false
        if (index.getFileData(parent, child) == null) return false
        // Reopening a subinterface closes its nested type-3 attachments on the client.
        if (attachments.any { (hash, nested) -> hash ushr 16 == id && nested.walkable }) return false

        val eventRanges = eventOverrides.filterKeys { it ushr 16 == id }
        val paramRanges = paramOverrides.filterKeys { it ushr 16 == id }
        PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player, parent, child, id, attachment.walkable))
        sendActiveProperties(eventRanges, paramRanges)
        return true
    }

    private fun sendActiveProperties(events: Map<Int, List<PropertyRange>>, params: Map<Int, List<PropertyRange>>) {
        for ((encoder, properties) in listOf(
            Encoders578.SET_INTERFACE_SETTINGS to events,
            Encoders578.WIDGETSTRUCT_SETTING to params,
        )) {
            for ((hash, ranges) in properties) {
                for (range in ranges) {
                    PacketRepository.send(encoder, AccessMaskContext(player, range.value,
                        hash and 65535, hash ushr 16, range.first, range.last))
                }
            }
        }
    }

    @Synchronized
    fun addSubInterface(parent: Int, child: Int, id: Int, walkable: Boolean) {
        checkSession()
        val key = getComponentHash(parent, child)
        removeSubInterface(key)
        attachments[key] = Attachment(id, walkable)
    }

    @Synchronized
    fun removeSubInterface(parent: Int, child: Int) {
        checkSession()
        removeSubInterface(getComponentHash(parent, child))
    }

    private fun removeSubInterface(key: Int) {
        val old = attachments.remove(key) ?: return
        // Static276.method4655 -> Static138.method2580 removes group property overrides,
        // even when IF_OPENSUB replaces a subinterface with the same group id.
        clearActiveProperties(old.id)
        // Static276.method4655 closes nested type-3 subinterfaces of the removed group.
        attachments.filter { (hash, value) -> hash ushr 16 == old.id && value.walkable }
            .keys.toList().forEach { removeSubInterface(it) }
    }

    @Synchronized
    fun moveSubInterface(source: Int, destination: Int) {
        checkSession()
        if (source == destination) return
        val moving = attachments[source]
        removeSubInterface(destination)
        if (moving != null) {
            attachments.remove(source)
            attachments[destination] = moving
        }
    }

    private fun closeModalChildren(root: Int) {
        val visited = mutableSetOf<Int>()
        fun closeChildren(parent: Int) {
            if (!visited.add(parent)) return
            for ((key, attachment) in attachments.filterKeys { it ushr 16 == parent }) {
                closeChildren(attachment.id)
                closeSubInterface(key)
            }
        }
        closeChildren(root)
    }

    fun closeModal(): Boolean {
        checkSession()
        val dismissed = getModalInterfaces()
        val previous = getOpenComponents()
        val accepted = close()
        val finished = accepted && closeModalComponents(previous, dismissed)
        restoreModalInterfaces(dismissed, accepted)
        return finished
    }

    private fun getOpenComponents() =
        listOfNotNull(opened, chatbox, singleTab, overlay) + tabs.filterNotNull()

    private fun getModalInterfaces(): Set<Attachment> {
        val dismissed = mutableSetOf<Attachment>()
        fun collect(parent: Attachment) {
            if (!dismissed.add(parent)) return
            for ((key, child) in attachments) {
                if (key ushr 16 == parent.id && child.walkable) collect(child)
            }
        }
        attachments.values.filterNot { it.walkable }.forEach(::collect)
        return dismissed
    }

    private fun closeModalComponents(previous: List<Component>, dismissed: Set<Attachment>): Boolean {
        // A close callback can replace a component or attach its group elsewhere.
        fun needsClose(component: Component?): Boolean = component != null &&
            previous.any { it === component } && dismissed.any { it.id == component.id } &&
            attachments.values.none { it.id == component.id && it !in dismissed }

        var finished = true
        if (needsClose(chatbox) && !interruptChatbox()) finished = false
        if (needsClose(singleTab) && !closeSingleTab()) finished = false
        val closingOverlay = overlay
        if (needsClose(closingOverlay)) {
            closeOverlay()
            if (overlay === closingOverlay) finished = false
        }
        for (slot in tabs.indices) {
            val tab = tabs[slot] ?: continue
            if (!needsClose(tab)) continue
            if (!close(tab)) finished = false
            else if (tabs[slot] === tab) tabs[slot] = null
        }
        return finished
    }

    private fun restoreModalInterfaces(dismissed: Set<Attachment>, accepted: Boolean) {
        val survivors = attachments.filterValues { it in dismissed }
        if (survivors.isEmpty()) return

        // Restore a retained component with its dismissed ancestors and nested panels.
        val managedIds = getOpenComponents().map { it.id }.toSet()
        val replay = linkedMapOf<Int, Attachment>()
        fun retain(key: Int, panel: Attachment) {
            if (key in replay) return
            replay[key] = panel
            for ((parentKey, parent) in survivors) {
                if (parent.id == key ushr 16) retain(parentKey, parent)
            }
            for ((childKey, child) in attachments) {
                if (childKey ushr 16 == panel.id && (child.walkable || child in dismissed)) {
                    retain(childKey, child)
                }
            }
        }
        for ((key, panel) in survivors) {
            if (!accepted || panel.id in managedIds) retain(key, panel)
        }
        val groups = replay.values.map { it.id }.toSet()
        val events = eventOverrides.filterKeys { it ushr 16 in groups }
        val params = paramOverrides.filterKeys { it ushr 16 in groups }
        survivors.keys.forEach(::removeSubInterface)

        // IF_OPENSUB clears nested type-3 panels, so send parents first and masks last.
        while (replay.isNotEmpty()) {
            val key = replay.keys.firstOrNull { key -> replay.values.none { it.id == key ushr 16 } }
                ?: replay.keys.first()
            val panel = replay.remove(key) ?: continue
            PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player,
                key ushr 16, key and 65535, panel.id, panel.walkable))
        }
        sendActiveProperties(events, params)
    }

    private fun isAttached(parent: Int, child: Int, id: Int): Boolean =
        attachments[getComponentHash(parent, child)]?.id == id

    private fun openWalkableInterface(parent: Int, child: Int, id: Int, refresh: Boolean = false) {
        val current = attachments[getComponentHash(parent, child)]
        if (refresh || current == null || current.id != id || !current.walkable) {
            PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player, parent, child, id, true))
        }
    }

    private fun closeSubInterface(key: Int) {
        val attachment = attachments[key] ?: return
        PacketRepository.send(Encoders578.IF_CLOSESUB, InterfaceContext(player,
            key ushr 16, key and 65535, attachment.id, attachment.walkable))
    }

    private fun closeSubInterface(component: Component) {
        checkSession()
        val definition = component.definition ?: return
        val parent = definition.getWindowPaneId(isResizable)
        val child = definition.getChildId(isResizable) +
            if (definition.type == InterfaceType.TAB) protocolTabIndex(definition.tabIndex) else 0
        val preferred = getComponentHash(parent, child)
        // Close the actual parent, not a stale definition or another interface that
        // has since replaced this one. This also handles an unmapped parked attachment.
        val key = if (attachments[preferred]?.id == component.id) preferred else
            attachments.entries.firstOrNull { it.value.id == component.id }?.key ?: return
        closeSubInterface(key)
    }

    fun switchWindowMode(windowMode: Int) {
        if (windowMode !in 1..3) return
        val info = player.session.clientInfo ?: return
        info.windowMode = windowMode
        if (player.getAttribute("logging_in", false) || !player.isPlaying || modalPane != null) return
        val oldRoot = windowPaneId
        val newRoot = Gameframe.root(info.isResizable)
        // Resizable and fullscreen use the same root; changes in canvas size are
        // handled by the client's onresize hook, not by reopening the gameframe.
        if (oldRoot != newRoot && Gameframe.isGameframe(oldRoot)) moveGameframe(oldRoot, newRoot)
    }

    private fun moveGameframe(oldRoot: Int, newRoot: Int, restoreType: Int = 0) {
        checkSession()
        val moves = if (oldRoot == newRoot) emptyList() else attachments.keys
            .filter { it ushr 16 == oldRoot }.map { source ->
                source to Gameframe.destination(oldRoot, source and 65535)
            }
        windowsPane = Component(newRoot).also { it.definition!!.type = InterfaceType.WINDOW_PANE }
        // IF_OPENTOP loads the destination group; IF_MOVESUB keeps the existing
        // SubInterface and nested children instead of invoking server open/close hooks.
        PacketRepository.send(Encoders578.IF_OPENTOP, WindowsPaneContext(player, newRoot, restoreType))
        for ((source, child) in moves) {
            if (child == null) {
                log(javaClass, Log.WARN, "Unmapped window attachment ${source ushr 16}:${source and 65535}")
                continue
            }
            PacketRepository.send(Encoders578.IF_MOVESUB, core.net.packet.out.PacketContext.MoveInterfaceContext(
                player, source, getComponentHash(newRoot, child)))
        }
        // Include extra tabs (diaries and notes), not just the historical 15 server slots.
        for (index in (0..15).toList() + 99) {
            if (!attachments.containsKey(getComponentHash(newRoot, Gameframe.tabChild(newRoot, index)))) continue
            val button = Gameframe.tabButton(newRoot, index) ?: continue
            core.api.sendIfaceSettings(player, 2, button, newRoot, -1, -1)
        }
        // subchanged/script71 restores the client-selected Varc 168, including collapsed tabs.
        if (currentTabIndex == -1) player.packetDispatch.sendRunScript(1303, "i", -1)
        if (logoutButtonHidden || removedTabSlots[14]) applyLogoutButtonVisibility()
        player.packetDispatch.sendRunEnergy()
        refreshGravestoneTimer()
    }

    fun refreshGravestoneTimer() {
        if (player.isArtificial || player.session?.isActive != true || modalPane != null) return
        val root = windowsPane?.id ?: return
        if (!Gameframe.isGameframe(root)) return

        val ticks = GraveController.activeGraves[player.details.uid]?.ticksRemaining?.coerceAtLeast(0) ?: 0
        if (ticks == 0 && !gravestoneTimerSent) return

        player.packetDispatch.sendRunScript(GRAVESTONE_TIMER_SCRIPT, "i", ticks)
        gravestoneTimerSent = ticks > 0
    }

    fun setLogoutButtonHidden(hidden: Boolean) {
        logoutButtonHidden = hidden
        applyLogoutButtonVisibility()
    }

    private fun applyLogoutButtonVisibility() {
        if (!Gameframe.isGameframe(windowPaneId)) return
        val button = Gameframe.tabButton(windowPaneId, LOGOUT_TAB) ?: return
        player.packetDispatch.sendInterfaceConfig(windowPaneId, button, logoutButtonHidden || removedTabSlots[14])
    }

    fun setMultiwayIndicator(active: Boolean) {
        if (!Gameframe.isGameframe(windowPaneId)) return
        val child = Gameframe.statusIcons(windowPaneId)
        openWalkableInterface(windowPaneId, child, 745)
        // CS2 script1951 reads Varc 616 on load and on varc transmit.
        player.packetDispatch.sendVarcUpdate(616, if (active) 1 else 0)
    }

    fun getComponent(componentId: Int): Component? {
        checkSession()
        opened?.takeIf { it.id == componentId }?.let { return it }
        chatbox?.takeIf { it.id == componentId }?.let { return it }
        singleTab?.takeIf { it.id == componentId }?.let { return it }
        overlay?.takeIf { it.id == componentId }?.let { return it }
        if (modalPane == null && windowsPane?.id == componentId) return windowsPane
        tabs.firstOrNull { it?.id == componentId }?.let { return it }
        val extraTab = when (componentId) {
            Components.AREA_TASK_259 -> AREA_TASKS_TAB
            NotesInterface.ID -> NOTES_TAB
            else -> null
        }
        if (extraTab != null && isAttached(windowPaneId, Gameframe.tabChild(windowPaneId, extraTab), componentId)) {
            return Component(componentId)
        }
        // These directly attached widgets do not have a persistent gameplay Component.
        // Do not synthesize one for a closed/absent orb (notably pre-Wolf Whistle).
        val directChild = when (componentId) {
            Components.FILTERBUTTONS_751 -> if (isResizable) 15 else 20
            Components.TOPSTAT_RUN_750 -> if (isResizable) 171 else 137
            Components.TOPSTAT_PRAYER_749 -> if (isResizable) 170 else 136
            Components.TOPSTAT_LORE_747 -> if (isResizable) 172 else 139
            Components.LORE_STATS_SIDE_662 -> Gameframe.tabChild(windowPaneId, FOLLOWER_TAB)
            else -> return null
        }
        if (isAttached(windowPaneId, directChild, componentId)) return Component(componentId)
        return null
    }

    fun setViewedTab(tabIndex: Int) {
        if (tabIndex !in tabs.indices || tabs[tabIndex] == null) return
        currentTabIndex = tabIndex
        player.packetDispatch.sendRunScript(115, "i", if (tabIndex == 14) LOGOUT_TAB else protocolTabIndex(tabIndex))
    }

    fun hasMainComponent(id: Int): Boolean = opened?.id == id

    fun openOverlay(component: Component) {
        if (component.id == Components.TUTORIAL_PROGRESS_371 &&
            (modalPane == 900 || (!player.getAttribute(GameAttributes.TUTORIAL_COMPLETE, false) &&
                player.getAttribute(GameAttributes.TUTORIAL_STAGE, 0) == 0))) return
        if (overlay != null && !overlay!!.close(player)) {
            return
        }
        overlay = component
        if (overlay!!.definition!!.type != InterfaceType.OVERLAY && overlay!!.definition!!.type != InterfaceType.OVERLAY_B) {
            log(
                this.javaClass,
                Log.WARN,
                "Set interface type to OVERLAY for component " + component.id + ", definition requires updating!"
            )
            overlay!!.definition!!.type = InterfaceType.OVERLAY
            overlay!!.definition!!.isWalkable = true
        }
        overlay!!.open(player)
    }

    fun closeOverlay() {
        val closing = overlay ?: return
        if (close(closing) && overlay === closing) overlay = null
    }

    val weaponTab: WeaponInterface
        get() = player.getExtension(WeaponInterface::class.java)

    val windowPaneId: Int
        get() = windowsPane?.id ?: Gameframe.root(player.session?.clientInfo?.isResizable == true)

    val defaultChildId: Int
        get() = InterfaceType.DEFAULT.let { if (isResizable) it.resizableChildId else it.fixedChildId }

    val isResizable: Boolean
        get() {
            val info = player.session?.clientInfo ?: return false
            // Use the attached gameframe until a deferred temporary-root switch is applied.
            val root = windowsPane?.id
            return if (root != null && Gameframe.isGameframe(root)) root == Gameframe.LARGE
                else info.isResizable
        }

    /** Returns the current interface verify ID and advances the counter. */
    fun getPacketCount(increment: Int): Int {
        val count = packetCount
        packetCount += increment
        return count
    }

    fun openDiaryTab() {
        checkSession()
        if (removedTabSlots[2]) return
        openExtraTab(AREA_TASKS_TAB, Components.AREA_TASK_259)
    }

    fun refreshAreaTasksLayout() {
        checkSession()
        if (isAttached(windowPaneId, Gameframe.tabChild(windowPaneId, AREA_TASKS_TAB), Components.AREA_TASK_259)) {
            player.packetDispatch.sendRunScript(1393, "")
        }
    }

    private fun openExtraTab(index: Int, id: Int) {
        PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player, windowPaneId,
            Gameframe.tabChild(windowPaneId, index), id, true))
        Gameframe.tabButton(windowPaneId, index)?.let {
            core.api.sendIfaceSettings(player, 2, it, windowPaneId, -1, -1)
        }
        if (id == Components.AREA_TASK_259) {
            for (diary in player.achievementDiaryManager.diaries) {
                for (child in diary.type.childIds) {
                    core.api.sendIfaceSettings(player, 2, child, Components.AREA_TASK_259, -1, -1)
                }
                diary.drawStatus(player)
            }
            refreshAreaTasksLayout()
        }
        if (id == NotesInterface.ID) {
            NotesInterface.sync(player)
        }
    }

    private fun openDefaultChatFrame() {
        checkSession()
        val root = windowPaneId
        openWalkableInterface(root, if (isResizable) 15 else 20, Components.FILTERBUTTONS_751)
        openWalkableInterface(root, if (isResizable) 18 else 142, 752)
        openWalkableInterface(752, 9, DEFAULT_CHATBOX)
    }

    private fun hasSummoningAccess(): Boolean {
        return settings?.isMembers == true &&
                getQuestStage(player, Quests.WOLF_WHISTLE.questName) >= 40
    }

    companion object {
        private const val GRAVESTONE_TIMER_SCRIPT = 2434
        private const val EMOTE_REFRESH_SCRIPT = 1750

        private const val AREA_TASKS_TAB = 3
        private const val NOTES_TAB = 15
        private const val FOLLOWER_TAB = 95
        private const val LOGOUT_TAB = 99

        private val CHATBOX_TYPES = setOf(InterfaceType.DIALOGUE, InterfaceType.CHATBOX,
            InterfaceType.CS_CHATBOX, InterfaceType.FULL_CHATBOX)

        // Preserve logical server slots used by existing content.
        @JvmStatic
        fun protocolTabIndex(slot: Int): Int = when (slot) {
            in 0..2 -> slot
            in 3..13 -> slot + 1
            14 -> 18
            else -> slot
        }

        @JvmField
        val DEFAULT_CHATBOX: Int = Components.CHATDEFAULT_137

        val DEFAULT_TABS: IntArray = intArrayOf(
            884,
            Components.STATS_320,
            Components.QUESTLIST_V4_190,
            Components.INVENTORY_149,
            Components.WORNITEMS_387,
            Components.PRAYER_271,
            Components.MAGIC_192,
            891,
            Components.FRIENDS2_550,
            Components.IGNORE2_551,
            Components.CLANJOIN_589,
            Components.OPTIONS_261,
            Components.EMOTES_464,
            Components.MUSIC_V3_187,
            Components.LOGOUT_182
        )
    }
}
