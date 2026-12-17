package core.game.node.entity.player.link

import content.data.Quests

import content.data.GameAttributes
import content.global.plugins.iface.tab.NotesInterface
import content.global.plugins.iface.tab.ObjectiveInterface
import content.region.other.tutorial_island.plugin.TutorialStage
import core.api.isQuestComplete
import core.api.log
import core.cache.Cache
import core.cache.def.impl.IfaceDefinition
import core.game.component.CloseEvent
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
import core.net.packet.out.PacketContext.AccessMaskContext
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.InterfaceContext
import core.net.packet.out.PacketContext.WindowsPaneContext
import core.tools.Log
import shared.consts.Components
import shared.consts.Vars

/**
 * Manages player interface lifecycles, gameframe attachments and widget state for revision 578.
 *
 * @property player The interface owner.
 * @author Emperor
 */
class InterfaceManager(val player: Player) {
    /**
     * Running interface packet counter.
     */
    private var packetCount = 0
    /**
     * Group ID of the temporary full-canvas root, if active.
     */
    private var modalPane: Int? = null
    /**
     * Session owning the tracked interface tree.
     */
    private var attachmentSession: IoSession? = null
    /**
     * Explicit logout-button visibility override.
     */
    private var logoutButtonHidden = false
    /**
     * Logical tab slots explicitly removed from the gameframe.
     */
    private val removedTabSlots = BooleanArray(DEFAULT_TABS.size)
    /**
     * Whether the native follower tab has been explicitly removed.
     */
    private var followerTabRemoved = false
    /**
     * Whether a positive gravestone countdown was last sent.
     */
    private var gravestoneTimerSent = false

    /**
     * Opens a temporary full-canvas root while retaining the underlying gameframe.
     *
     * @param component The modal root component.
     * @return The modal if it remains active after open callbacks, or null.
     */
    fun openModalPane(component: Component): Component? {
        prepareAttachmentSession()
        if (!close()) return null
        modalPane = component.id
        opened = component
        PacketRepository.send(Encoders578.IF_OPENTOP, WindowsPaneContext(player, component.id, 0))
        component.openModal(player)
        if (opened !== component) return null
        val afterOpen = component.afterOpen
        component.afterOpen = null
        afterOpen?.invoke()
        if (opened !== component) return null
        player.dispatch(InterfaceOpenEvent(component))
        return component.takeIf { opened === it }
    }

    /**
     * Whether a temporary root opened through IF_OPENTOP is active.
     */
    val isModalPaneOpen: Boolean
        get() = modalPane != null

    /**
     * Checks whether a widget group may receive input under the active modal root.
     *
     * @param id The interface group id.
     * @return True if no modal is active or the group belongs to its attachment tree.
     */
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

    /**
     * Underlying window pane, retained while a temporary modal root is active.
     */
    var windowsPane: Component? = null
        private set

    /**
     * Currently managed main interface component, if any.
     */
    var opened: Component? = null

    /**
     * Managed components indexed by logical server tab slot.
     */
    @JvmField
    var tabs: Array<Component?> = arrayOfNulls(15)

    /**
     * Currently managed chatbox component, including the default chatbox.
     */
    @JvmField
    var chatbox: Component? = null


    /**
     * Currently managed single-tab interface.
     */
    var singleTab: Component? = null
        private set

    /**
     * Currently managed overlay component.
     */
    @JvmField
    var overlay: Component? = null

    /**
     * Unused wilderness overlay reference.
     */
    private val wildyOverlay: Component? = null

    /**
     * Selected logical tab slot, or -1 when no tab is selected.
     */
    @JvmField
    var currentTabIndex: Int = 3

    /**
     * Opens a window pane, initializes its component and refreshes the gravestone timer.
     *
     * @param windowsPane The root component.
     * @param overlap Whether to send IF_OPENTOP with mode 1 instead of 0.
     * @return The supplied root component.
     */
    @JvmOverloads
    fun openWindowsPane(windowsPane: Component, overlap: Boolean = false): Component {
        prepareAttachmentSession()
        this.windowsPane = windowsPane
        if (windowsPane.definition!!.type != InterfaceType.WINDOW_PANE) {
            log(
                this.javaClass,
                Log.WARN,
                "Set interface type to WINDOW_PANE for component " + windowsPane.id + ", definition requires updating!"
            )
            windowsPane.definition.type = InterfaceType.WINDOW_PANE
        }

        PacketRepository.send(
            Encoders578.IF_OPENTOP,
            WindowsPaneContext(player, windowsPane.id, if (overlap) 1 else 0)
        )
        windowsPane.open(player)
        refreshGravestoneTimer()

        if (opened != null) player.dispatch(InterfaceOpenEvent(opened!!))

        return windowsPane
    }

    /**
     * Opens a window pane using an explicit IF_OPENTOP mode.
     *
     * @param windowsPane The root component.
     * @param type The protocol mode for the root transition.
     */
    fun openWindowsPane(windowsPane: Component, type: Int) {
        prepareAttachmentSession()
        this.windowsPane = windowsPane
        if (windowsPane.definition!!.type != InterfaceType.WINDOW_PANE) {
            log(
                this.javaClass,
                Log.WARN,
                "Set interface type to WINDOW_PANE for component " + windowsPane.id + ", definition requires updating!"
            )
            windowsPane.definition.type = InterfaceType.WINDOW_PANE
        }

        PacketRepository.send(Encoders578.IF_OPENTOP, WindowsPaneContext(player, windowsPane.id, type))
        windowsPane.open(player)
        refreshGravestoneTimer()

        if (opened != null) player.dispatch(InterfaceOpenEvent(opened!!))
    }

    /**
     * Opens a main interface by group id.
     *
     * @param componentId The interface group id.
     * @return The active main component after opening, or null.
     */
    fun openComponent(componentId: Int): Component? {
        return open(Component(componentId))
    }

    /**
     * Replaces the main interface after closing the previous component and runs open callbacks.
     *
     * @param component The component to open.
     * @return The main component remaining after callbacks, or null.
     */
    fun open(component: Component): Component? {
        if (!close()) {
            return null
        }
        // These two interfaces use script709 via their own viewport sizing hooks.
        if (component.id == 775 || component.id == 795) component.definition!!.type = InterfaceType.VIEWPORT
        component.open(player)

        opened = component
        val afterOpen = component.afterOpen
        component.afterOpen = null
        afterOpen?.invoke()
        if (opened === component) player.dispatch(InterfaceOpenEvent(component))

        return opened
    }

    /**
     * Returns whether a main interface component is active.
     */
    fun isOpened(): Boolean {
        return opened != null
    }

    /**
     * Returns whether a non-default chatbox component is active.
     */
    fun hasChatbox(): Boolean {
        return chatbox != null && chatbox!!.id != DEFAULT_CHATBOX
    }

    /**
     * Closes the main interface, restores the gameframe after a modal and reconciles tutorial or input state.
     *
     * @return True if no main component was open or none remains; false otherwise.
     */
    fun close(): Boolean {
        val wasOpened = opened

        // Component 333 is an immediate(no-fading) full-screen HD-mode black screen which auto-clears when interrupted.
        if (overlay != null && overlay!!.id == Components.TOTAL_BLACKNESS_333) {
            closeOverlay()
        }

        if (wasOpened != null && wasOpened.close(player) && opened === wasOpened) {
            opened = null
            if (modalPane == wasOpened.id) {
                closeModalAttachments(wasOpened.id)
                modalPane = null
                val oldRoot = windowPaneId
                val newRoot = Gameframe.root(player.session?.clientInfo?.isResizable == true)
                // WorldMap switches the client renderer. IF_OPENTOP type 2 invokes
                // the native world-map cleanup and restores the previous renderer.
                val restoreType = if (wasOpened.id == Components.WORLDMAP_755) 2 else 0
                relocateGameframe(oldRoot, newRoot, restoreType)
            } else {
                closeAttachment(wasOpened)
            }
            val afterClose = wasOpened.afterClose
            wasOpened.afterClose = null
            player.dispatch(InterfaceCloseEvent(wasOpened))
            afterClose?.invoke()
        }

        if (wasOpened != null && opened == null) {
            val tutorialComplete = player.getAttribute(GameAttributes.TUTORIAL_COMPLETE, false)
            val tutorialStage = player.getAttribute(GameAttributes.TUTORIAL_STAGE, -1)
            if (!tutorialComplete && tutorialStage in 0..72) {
                // Closing an unrelated window must not replace an existing instruction
                // or restart a stage (which may schedule scripts and reset hints).
                if (!player.isArtificial && !hasChatbox() && player.dialogueInterpreter.dialogue == null &&
                    !(tutorialStage == 0 && wasOpened.id == 900 && player.getAttribute("char-design:accepted", false))) {
                    TutorialStage.load(player, tutorialStage, false)
                }
            } else {
                if (player.getAttribute<Any?>("runscript", null) != null) {
                    player.removeAttribute("runscript")
                    player.removeAttribute("input-type")
                    player.removeAttribute("parseamount")
                    player.packetDispatch.sendRunScript(101, "")
                }
            }
        }

        return wasOpened == null || opened == null
    }

    /**
     * Whether movement is permitted by the active main interface; defaults to true when none is open.
     */
    val isWalkable: Boolean
        get() {
            val component = opened ?: return true
            return modalPane == null && component.id != 389 && component.definition?.isWalkable == true
        }

    /**
     * Closes a component and detaches its client interface if closure is accepted.
     *
     * @param component The component to close.
     * @return True if the close succeeds; false if it is vetoed or a main interface remains.
     */
    fun close(component: Component): Boolean {
        if (opened === component) return close()
        if (component.close(player)) {
            if (component.id == DEFAULT_CHATBOX) {
                return true
            }
            closeAttachment(component)
            return true
        }
        return false
    }

    /**
     * Closes the active non-default chatbox if permitted, restores the default frame and dismisses meslayer input.
     */
    fun closeChatbox() {
        val closing = chatbox ?: return
        if (closing.id == DEFAULT_CHATBOX || !closing.close(player) || chatbox !== closing) return
        closeAttachment(closing)
        openChatbox(DEFAULT_CHATBOX)
        player.packetDispatch.sendRunScript(101, "")
    }

    /**
     * Returns whether the active chatbox is a locked standalone instruction during tutorial stages 1-72.
     */
    fun isProtectedTutorialInstruction(): Boolean {
        val component = chatbox ?: return false
        return (component.id == Components.TUTORIAL_TEXT_372 || component.id == Components.TUTORIAL_TEXT2_421 ||
            component.id in Components.MESSAGE1_210..Components.MESSAGE5_214) &&
            component.closeEvent != null && player.getAttribute("close_c_", false) &&
            !player.getAttribute(GameAttributes.TUTORIAL_COMPLETE, false) &&
            player.getAttribute(GameAttributes.TUTORIAL_STAGE, -1) in 1..72
    }

    /**
     * Returns whether movement should interrupt the current dialogue or non-walkable chatbox, excluding protected tutorial instructions.
     */
    fun hasMovementInterruptibleChatbox(): Boolean {
        if (isProtectedTutorialInstruction()) return false
        val interpreter = player.dialogueInterpreter
        if (interpreter.dialogue != null || interpreter.actions.isNotEmpty() || interpreter.activeTopics.isNotEmpty()) return true
        val component = chatbox ?: return false
        if (component.id == DEFAULT_CHATBOX || component.id == Components.TUTORIAL_TEXT_372 ||
            component.id == Components.TUTORIAL_TEXT2_421) return false
        return component.id == 389 || component.definition?.isWalkable != true
    }

    /**
     * Interrupts the active chatbox and dialogue without closing a replacement created during callbacks.
     *
     * @return True if interruption succeeds or the tutorial instruction is protected; false if a chatbox or dialogue prevents completion.
     */
    fun interruptChatbox(): Boolean {
        if (isProtectedTutorialInstruction()) return true
        val interpreter = player.dialogueInterpreter
        val dialogue = interpreter.dialogue
        closeChatbox()
        if (hasChatbox()) return false
        if (interpreter.dialogue !== dialogue) return interpreter.dialogue == null
        if ((dialogue != null || interpreter.actions.isNotEmpty() || interpreter.activeTopics.isNotEmpty()) &&
            !interpreter.close()) return false
        return !hasChatbox() && interpreter.dialogue == null
    }

    /**
     * Opens and tracks a single-tab interface, installing a default close event if absent.
     *
     * @param component The single-tab component.
     * @return The supplied component.
     */
    fun openSingleTab(component: Component): Component {
        if (component.definition!!.type != InterfaceType.SINGLE_TAB) {
            log(
                this.javaClass,
                Log.WARN,
                "Set interface type to SINGLE_TAB for component " + component.id + ", definition requires updating!"
            )
            component.definition.type = InterfaceType.SINGLE_TAB
        }
        component.open(player)
        if (component.closeEvent == null) {
            component.closeEvent = CloseEvent { player: Player?, c: Component? -> true }
        }
        return component.also { singleTab = it }
    }

    /**
     * Attempts to close the active single-tab interface and clears its reference on success.
     *
     * @return Always true, including when closure is vetoed.
     */
    fun closeSingleTab(): Boolean {
        if (singleTab != null && close(singleTab!!)) {
            singleTab = null
        }
        return true
    }

    /**
     * Removes logical gameplay tabs, preserving logout unless explicitly requested.
     *
     * @param includeLogout Whether to remove the logout tab as well.
     */
    @JvmOverloads
    fun removeAllTabs(includeLogout: Boolean = false) {
        val count = if (includeLogout) tabs.size else tabs.lastIndex
        removeTabs(*IntArray(count) { it })
    }

    /**
     * Removes gameplay tabs before the tutorial unlocks them individually.
     */
    fun removeTutorialTabs() = removeAllTabs()

    /**
     * Checks whether a logical tab slot has been explicitly removed in the current session.
     *
     * @param slot The logical tab index.
     * @return True if the slot is marked as removed.
     */
    fun isTabRemoved(slot: Int): Boolean {
        prepareAttachmentSession()
        return removedTabSlots[slot]
    }

    /**
     * Removes logical tabs and their client attachments, including dependent journal and follower tabs.
     *
     * @param tabs The logical tab indices to remove.
     * @throws IllegalArgumentException If a slot is outside the logical tab range.
     */
    fun removeTabs(vararg tabs: Int) {
        prepareAttachmentSession()
        require(tabs.all { it in this.tabs.indices })
        // The legacy quest slot also covers the new journal-related tabs.
        val slots = if (2 in tabs && 7 !in tabs) tabs + 7 else tabs
        var changeViewedTab = false
        for (slot in slots) {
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

    /**
     * Restores missing or hidden gameplay tabs, extra tabs and eligible follower details.
     */
    fun restoreTabs() {
        prepareAttachmentSession()
        val restoreLogout = removedTabSlots[14]
        removedTabSlots.fill(false)
        followerTabRemoved = false
        if (!isAttached(windowPaneId, Gameframe.tabChild(windowPaneId, AREA_TASKS_TAB), Components.AREA_TASK_259)) {
            openExtraTab(AREA_TASKS_TAB, Components.AREA_TASK_259)
        }
        if (!isAttached(windowPaneId, Gameframe.tabChild(windowPaneId, NOTES_TAB), NotesInterface.ID)) {
            openExtraTab(NOTES_TAB, NotesInterface.ID)
        }
        for (i in tabs.indices) {
            val tab = tabs[i]
            if (tab == null) {
                when (i) {
                    0 -> {
                        var inter = player.getExtension<WeaponInterface>(WeaponInterface::class.java)
                        if (inter == null) {
                            player.addExtension(
                                WeaponInterface::class.java,
                                WeaponInterface(player).also { inter = it })
                        }
                        openTab(0, inter)
                    }

                    6 -> openTab(6, Component(player.spellBookManager.spellBook)) // Magic
                    7 -> openTab(7, Component(891))

                    else -> openTab(i, Component(DEFAULT_TABS[i]))
                }
            } else if (tab.isHidden || (player.session?.isActive == true && !player.isArtificial &&
                    Gameframe.isGameframe(windowPaneId) && !isAttached(windowPaneId,
                        Gameframe.tabChild(windowPaneId, if (i == 14) LOGOUT_TAB else protocolTabIndex(i)), tab.id))) {
                openTab(i, tab)
                tab.isHidden = false
            }
        }
        restoreFollowerDetails()
        if (restoreLogout || logoutButtonHidden) applyLogoutButtonVisibility()
        if (currentTabIndex == -1) setViewedTab(3)
    }

    /**
     * Initializes default gameplay tabs, extra tabs, eligible follower details and saved autocast state.
     */
    fun openDefaultTabs() {
        prepareAttachmentSession()
        val restoreLogout = removedTabSlots[14]
        removedTabSlots.fill(false)
        followerTabRemoved = false
        var inter = player.getExtension<WeaponInterface>(WeaponInterface::class.java)
        if (inter == null) {
            player.addExtension(WeaponInterface::class.java, WeaponInterface(player).also { inter = it })
        }
        openTab(0, inter)
        openTab(1, Component(Components.STATS_320))
        openTab(2, Component(190))
        openTab(3, Component(Components.INVENTORY_149))
        openTab(4, Component(Components.WORNITEMS_387))
        openTab(5, Component(Components.PRAYER_271))
        openTab(6, Component(player.spellBookManager.spellBook))
        openTab(7, Component(891))
        openExtraTab(AREA_TASKS_TAB, Components.AREA_TASK_259)
        openExtraTab(NOTES_TAB, NotesInterface.ID)
        openTab(8, Component(Components.FRIENDS2_550))
        openTab(9, Component(Components.IGNORE2_551))
        openTab(10, Component(Components.CLANJOIN_589))
        openTab(11, Component(Components.OPTIONS_261))
        openTab(12, Component(Components.EMOTES_464))
        openTab(13, Component(Components.MUSIC_V3_187))
        openTab(14, Component(Components.LOGOUT_182))
        restoreFollowerDetails()
        if (restoreLogout || logoutButtonHidden) applyLogoutButtonVisibility()
        if (player.properties.autocastSpell != null) {
            AutocastManager.restore(player)
        }
    }

    /**
     * Attaches status orbs, enables eligible summoning UI and synchronizes gameframe indicators.
     */
    fun openInfoBars() {
        //Hp orb
        PacketRepository.send(
            Encoders578.IF_OPENSUB,
            InterfaceContext(player, windowPaneId, if (isResizable) 169 else 134, Components.TOPSTAT_HITPOINTS_748, true)
        )
        //Prayer orb
        PacketRepository.send(
            Encoders578.IF_OPENSUB,
            InterfaceContext(player, windowPaneId, if (isResizable) 170 else 136, Components.TOPSTAT_PRAYER_749, true)
        )
        //Energy orb
        PacketRepository.send(
            Encoders578.IF_OPENSUB,
            InterfaceContext(player, windowPaneId, if (isResizable) 171 else 137, Components.TOPSTAT_RUN_750, true)
        )
        //Summoning bar
        if (isQuestComplete(player, Quests.WOLF_WHISTLE.questName) && settings?.isMembers == true) {
            // subchanged and script810 read varbit 4280 when attaching the orb.
            if (core.api.getVarbit(player, Vars.VARBIT_SUMMONING_ORB_ENABLED_4280) != 1) core.api.setVarbit(player, Vars.VARBIT_SUMMONING_ORB_ENABLED_4280, 1)
            prepareAttachmentSession()
            val orbChild = if (isResizable) 172 else 139
            if (!isAttached(windowPaneId, orbChild, Components.TOPSTAT_LORE_747)) {
                PacketRepository.send(Encoders578.IF_OPENSUB,
                    InterfaceContext(player, windowPaneId, orbChild, Components.TOPSTAT_LORE_747, true))
            }
            restoreFollowerDetails()
            if (!player.familiarManager.hasFamiliar()) closeFollowerDetails()
        }
        setMultiwayIndicator(player.properties.isMultiZone)
        if (logoutButtonHidden || removedTabSlots[14]) applyLogoutButtonVisibility()
        // Split PM parent is not verified for revision 578.
    }

    /**
     * Selects the attached native follower tab when the player has an active familiar.
     */
    fun showFollowerDetails() {
        prepareAttachmentSession()
        if (!Gameframe.isGameframe(windowPaneId)) return
        if (!player.familiarManager.hasFamiliar()) return
        if (isAttached(windowPaneId, Gameframe.tabChild(windowPaneId, FOLLOWER_TAB), Components.LORE_STATS_SIDE_662)) {
            player.packetDispatch.sendRunScript(115, "i", FOLLOWER_TAB)
        }
    }

    /**
     * Detaches the follower tab and clears the summoning orb's follower state when applicable.
     */
    fun closeFollowerDetails() {
        prepareAttachmentSession()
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

    /**
     * Removes gameplay tabs while preserving the logout slot.
     */
    fun closeDefaultTabs() = removeAllTabs()

    /**
     * Closes the tracked attachment at a native gameframe tab slot.
     *
     * @param index The native tab index.
     */
    private fun closeGameframeTab(index: Int) {
        if (!Gameframe.isGameframe(windowPaneId)) return
        val child = Gameframe.tabChild(windowPaneId, index)
        val attachment = attachments[attachmentKey(windowPaneId, child)] ?: return
        PacketRepository.send(Encoders578.IF_CLOSESUB, InterfaceContext(player, windowPaneId,
            child, attachment.id, attachment.walkable))
    }

    /**
     * Reattaches the follower tab when summoning access, orb attachment and familiar state permit it.
     */
    private fun restoreFollowerDetails() {
        if (followerTabRemoved || !Gameframe.isGameframe(windowPaneId)) return
        if (!isQuestComplete(player, Quests.WOLF_WHISTLE.questName) || settings?.isMembers != true) return
        if (!player.familiarManager.hasFamiliar()) return
        if (!isAttached(windowPaneId, if (isResizable) 172 else 139, Components.TOPSTAT_LORE_747)) return
        val child = Gameframe.tabChild(windowPaneId, FOLLOWER_TAB)
        if (!isAttached(windowPaneId, child, Components.LORE_STATS_SIDE_662)) {
            PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player, windowPaneId,
                child, Components.LORE_STATS_SIDE_662, true))
        }
    }

    /**
     * Opens a logical tab and synchronizes its interface settings, scripts and client button.
     *
     * @param slot The logical server tab index.
     * @param component The tab component; must not be null.
     */
    fun openTab(slot: Int, component: Component?) {
        prepareAttachmentSession()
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

    /**
     * Opens a tab at the logical index defined by its component metadata.
     *
     * @param component The tab component with a configured tab index.
     */
    fun openTab(component: Component) {
        if (component.definition!!.tabIndex < 0) {
            log(this.javaClass, Log.WARN, "No component definitions found for tab " + component.id + "!")
            return
        }
        openTab(component.definition.tabIndex, component)
    }

    /**
     * Opens a chatbox interface by group id.
     *
     * @param componentId The interface group id.
     */
    fun openChatbox(componentId: Int) {
        openChatbox(Component(componentId))
    }

    /**
     * Replaces the chatbox, clears stale dialogue continuations and selects the required chatbox layout.
     *
     * @param component The chatbox component to open.
     */
    fun openChatbox(component: Component) {
        val previous = chatbox
        if (previous !== component) {
            // Continuations belong to the chatbox that registered them.
            player.dialogueInterpreter.actions.clear()
            player.dialogueInterpreter.activeTopics.clear()
            previous?.let { ItemDialogue.cancel(player, it) }
        }
        if (previous != null && previous.id != DEFAULT_CHATBOX && previous.id != component.id) {
            closeAttachment(previous)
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
        }
    }

    // Track queued server subinterfaces, including direct packet callers. A reconnect
    // creates a different client interface tree even when the Player object is reused.
    /**
     * Tracks an attached interface group and its protocol walkability flag.
     *
     * @property id The attached group id.
     * @property walkable Whether the attachment uses the walkable subinterface type.
     */
    private data class Attachment(val id: Int, val walkable: Boolean)
    /**
     * Subinterface attachments keyed by packed parent and child IDs.
     */
    private val attachments = linkedMapOf<Int, Attachment>()

    /**
     * Effective widget interaction settings for a static component or dynamic child.
     *
     * @property events The interface event bitmask.
     * @property targetParam The widget target parameter.
     */
    data class ActiveProperties(val events: Int, val targetParam: Int)
    /**
     * Inclusive child-slot range carrying a single widget property override.
     */
    private data class PropertyRange(val first: Int, val last: Int, val value: Int)
    /**
     * Event-mask overrides indexed by packed widget id.
     */
    private val eventOverrides = mutableMapOf<Int, List<PropertyRange>>()
    /**
     * Target-parameter overrides indexed by packed widget id.
     */
    private val paramOverrides = mutableMapOf<Int, List<PropertyRange>>()

    // Replace only the covered interval, preserving the other ranges and the other field.
    // Static components use slot -1; created children use non-negative slot indices.
    /**
     * Records a widget property override without discarding unaffected slot ranges.
     *
     * @param hash The packed interface and component IDs.
     * @param first The first child slot, or -1 for the static component.
     * @param last The last child slot, inclusive.
     * @param value The property value to record.
     * @param targetParam Whether to update target parameters instead of event masks.
     */
    @Synchronized
    fun recordActiveProperties(hash: Int, first: Int, last: Int, value: Int, targetParam: Boolean) {
        prepareAttachmentSession()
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

    /**
     * Resolves effective widget settings from session overrides and cache defaults.
     *
     * @param hash The packed interface and component IDs.
     * @param slot The child slot, or -1 for the static component.
     * @return Effective event mask and target parameter; invalid slots use empty defaults.
     */
    @Synchronized
    fun activeProperties(hash: Int, slot: Int): ActiveProperties {
        prepareAttachmentSession()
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

    /**
     * Removes all recorded widget property overrides belonging to an interface group.
     */
    private fun clearActiveProperties(group: Int) {
        eventOverrides.keys.removeAll { it ushr 16 == group }
        paramOverrides.keys.removeAll { it ushr 16 == group }
    }

    /**
     * Resets tracked attachments, widget overrides and session-specific UI flags when the session changes.
     */
    @Synchronized
    private fun prepareAttachmentSession() {
        val session = player.session
        if (attachmentSession !== session) {
            attachments.clear()
            eventOverrides.clear()
            paramOverrides.clear()
            attachmentSession = session
            modalPane = null
            logoutButtonHidden = false
            removedTabSlots.fill(false)
            followerTabRemoved = false
        }
    }

    /**
     * Packs a parent interface ID and child component ID into an attachment key.
     */
    private fun attachmentKey(parent: Int, child: Int): Int = (parent shl 16) or child

    /**
     * Reopens an active root or subinterface to reset client animations and replays subinterface property overrides.
     *
     * @param id The interface group id.
     * @return True if reopened; false if unavailable, invalid or reopening would discard nested walkable attachments.
     */
    @Synchronized
    fun resetInterfaceAnimations(id: Int): Boolean {
        if (id !in 0..65535 || player.session?.isActive != true || player.isArtificial) return false
        prepareAttachmentSession()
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
        for ((encoder, properties) in listOf(
            Encoders578.SET_INTERFACE_SETTINGS to eventRanges,
            Encoders578.WIDGETSTRUCT_SETTING to paramRanges,
        )) {
            for ((hash, ranges) in properties) {
                for (range in ranges) {
                    PacketRepository.send(encoder, AccessMaskContext(player, range.value, hash and 65535, id, range.first, range.last))
                }
            }
        }
        return true
    }

    /**
     * Records an IF_OPENSUB attachment, removing any previous attachment at the destination.
     *
     * @param parent The parent interface group id.
     * @param child The parent component id.
     * @param id The attached interface group id.
     * @param walkable The protocol walkability flag.
     */
    @Synchronized
    fun recordInterfaceAttachment(parent: Int, child: Int, id: Int, walkable: Boolean) {
        prepareAttachmentSession()
        val key = attachmentKey(parent, child)
        if (attachments.containsKey(key)) removeInterfaceAttachment(parent, child)
        attachments[key] = Attachment(id, walkable)
    }

    /**
     * Removes a tracked subinterface and its dependent state.
     *
     * @param parent The parent interface group id.
     * @param child The parent component id.
     */
    @Synchronized
    fun removeInterfaceAttachment(parent: Int, child: Int) {
        prepareAttachmentSession()
        removeAttachment(attachmentKey(parent, child))
    }

    /**
     * Removes an attachment, its group property overrides and nested walkable subinterfaces.
     */
    private fun removeAttachment(key: Int) {
        val old = attachments.remove(key) ?: return
        // Static276.method4655 -> Static138.method2580 removes group property overrides,
        // even when IF_OPENSUB replaces a subinterface with the same group id.
        clearActiveProperties(old.id)
        // Static276.method4655 closes nested type-3 subinterfaces of the removed group.
        attachments.filter { (hash, value) -> hash ushr 16 == old.id && value.walkable }
            .keys.toList().forEach { removeAttachment(it) }
    }

    /**
     * Mirrors an IF_MOVESUB relocation while preserving the moved attachment's state.
     *
     * @param source The packed source attachment key.
     * @param destination The packed destination attachment key.
     */
    @Synchronized
    fun recordInterfaceMove(source: Int, destination: Int) {
        prepareAttachmentSession()
        if (source == destination) return
        val moving = attachments[source]
        removeAttachment(destination)
        if (moving != null) {
            attachments.remove(source)
            attachments[destination] = moving
        }
    }

    /**
     * Recursively closes attachments under a departing full-canvas root, children before parents.
     */
    private fun closeModalAttachments(root: Int) {
        val visited = mutableSetOf<Int>()
        fun closeChildren(parent: Int) {
            if (!visited.add(parent)) return
            for ((key, attachment) in attachments.filterKeys { it ushr 16 == parent }.toList()) {
                closeChildren(attachment.id)
                PacketRepository.send(Encoders578.IF_CLOSESUB, InterfaceContext(player,
                    key ushr 16, key and 65535, attachment.id, attachment.walkable))
            }
        }
        closeChildren(root)
    }

    /**
     * Reconciles CLOSE_MODAL after the client removes type-0 attachments and their type-3 descendants.
     * Preserves callback-created replacements and restores surviving attachments and widget overrides.
     *
     * @return True if the main close succeeds and no managed close is vetoed.
     */
    fun closeFromClient(): Boolean {
        prepareAttachmentSession()
        val removed = mutableSetOf<Int>()
        fun collect(key: Int) {
            if (!removed.add(key)) return
            val group = attachments[key]?.id ?: return
            attachments.filter { (hash, value) -> hash ushr 16 == group && value.walkable }
                .keys.toList().forEach(::collect)
        }
        attachments.filterValues { !it.walkable }.keys.toList().forEach(::collect)
        val lost = removed.mapNotNull { attachments[it] }
        val previousComponents = listOfNotNull(opened, chatbox, singleTab, overlay) + tabs.filterNotNull()
        fun wasLost(attachment: Attachment) = lost.any { it === attachment }
        fun lostComponent(component: Component?) = component != null &&
            previousComponents.any { it === component } && lost.any { it.id == component.id } &&
            attachments.values.none { it.id == component.id && !wasLost(it) }

        val accepted = close()
        var vetoed = false
        if (accepted) {
            // Finish managed components that the client dismissed, without touching
            // protected instructions or replacement instances.
            if (lostComponent(chatbox) && !isProtectedTutorialInstruction() && !interruptChatbox()) vetoed = true
            val side = singleTab
            if (lostComponent(side)) {
                closeSingleTab()
                if (singleTab === side) vetoed = true
            }
            val previousOverlay = overlay
            if (lostComponent(previousOverlay)) {
                closeOverlay()
                if (overlay === previousOverlay) vetoed = true
            }
            for (slot in tabs.indices) {
                val tab = tabs[slot] ?: continue
                if (!lostComponent(tab)) continue
                if (close(tab)) {
                    if (tabs[slot] === tab) tabs[slot] = null
                } else vetoed = true
            }
        }

        // The accepted main close may have removed or relocated some attachments.
        // Keep surviving managed components (including close vetoes); discard raw
        // client-dismissed attachments with no remaining server owner.
        val survivors = attachments.filterValues(::wasLost).toList()
        val managedIds = (listOfNotNull(opened, chatbox, singleTab, overlay) + tabs.filterNotNull())
            .map { it.id }.toSet()
        val keep = mutableSetOf<Int>()
        fun keepTree(key: Int) {
            if (!keep.add(key)) return
            val group = attachments[key]?.id ?: return
            attachments.filter { (child, attachment) -> child ushr 16 == group &&
                (attachment.walkable || wasLost(attachment)) }.keys.toList().forEach(::keepTree)
        }
        for ((key, attachment) in survivors) {
            if (!accepted || attachment.id in managedIds) keepTree(key)
        }
        // A kept descendant also needs its client-dismissed parent.
        var added: Boolean
        do {
            added = false
            for ((key, attachment) in survivors) {
                if (key !in keep && keep.any { it ushr 16 == attachment.id }) {
                    keepTree(key)
                    added = true
                }
            }
        } while (added)

        val replay = attachments.filterKeys { it in keep }.toList()
        val groups = replay.map { it.second.id }.toSet()
        val events = eventOverrides.filterKeys { it ushr 16 in groups }
        val params = paramOverrides.filterKeys { it ushr 16 in groups }
        for ((key, attachment) in survivors) {
            if (attachments[key] === attachment) removeAttachment(key)
        }
        // Reattach parents before descendants, because IF_OPENSUB replaces the
        // group and clears its nested type-3 subinterfaces and access masks.
        val pending = replay.toMutableList()
        while (pending.isNotEmpty()) {
            val next = pending.firstOrNull { (key, _) -> pending.none { it.second.id == key ushr 16 } }
                ?: pending.first()
            pending.remove(next)
            val (key, attachment) = next
            PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player,
                key ushr 16, key and 65535, attachment.id, attachment.walkable))
        }
        for ((encoder, properties) in listOf(Encoders578.SET_INTERFACE_SETTINGS to events,
            Encoders578.WIDGETSTRUCT_SETTING to params)) {
            for ((hash, ranges) in properties) {
                for (range in ranges) PacketRepository.send(encoder, AccessMaskContext(player,
                    range.value, hash and 65535, hash ushr 16, range.first, range.last))
            }
        }
        return accepted && !vetoed
    }

    /**
     * Returns whether the specified interface group is attached at the given parent component.
     */
    private fun isAttached(parent: Int, child: Int, id: Int): Boolean =
        attachments[attachmentKey(parent, child)]?.id == id

    /**
     * Closes the actual tracked attachment for a component, falling back from stale placement metadata.
     */
    private fun closeAttachment(component: Component) {
        prepareAttachmentSession()
        val definition = component.definition ?: return
        val parent = definition.getWindowPaneId(isResizable)
        val child = definition.getChildId(isResizable) +
            if (definition.type == InterfaceType.TAB) protocolTabIndex(definition.tabIndex) else 0
        val preferred = attachmentKey(parent, child)
        // Close the actual parent, not a stale definition or another interface that
        // has since replaced this one. This also handles an unmapped parked attachment.
        val key = if (attachments[preferred]?.id == component.id) preferred else
            attachments.entries.firstOrNull { it.value.id == component.id }?.key ?: return
        val attachment = attachments[key] ?: return
        PacketRepository.send(Encoders578.IF_CLOSESUB, InterfaceContext(player,
            key ushr 16, key and 65535, attachment.id, attachment.walkable))
    }

    /**
     * Applies a client WINDOW_STATUS update and relocates the gameframe when its root changes.
     *
     * @param windowMode The client window mode (1-3).
     */
    fun switchWindowMode(windowMode: Int) {
        if (windowMode !in 1..3) return
        val info = player.session.clientInfo ?: return
        info.windowMode = windowMode
        if (player.getAttribute("logging_in", false) || !player.isPlaying || modalPane != null) return
        val oldRoot = windowPaneId
        val newRoot = Gameframe.root(info.isResizable)
        // Resizable and fullscreen use the same root; changes in canvas size are
        // handled by the client's onresize hook, not by reopening the gameframe.
        if (oldRoot != newRoot && Gameframe.isGameframe(oldRoot)) relocateGameframe(oldRoot, newRoot)
    }

    /**
     * Switches gameframe roots and migrates mapped subinterfaces through IF_MOVESUB without reopening their components.
     *
     * @param oldRoot The source gameframe group id.
     * @param newRoot The destination gameframe group id.
     * @param restoreType The IF_OPENTOP transition mode.
     */
    private fun relocateGameframe(oldRoot: Int, newRoot: Int, restoreType: Int = 0) {
        prepareAttachmentSession()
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
                player, source, attachmentKey(newRoot, child)))
        }
        // Include extra tabs (diaries and notes), not just the historical 15 server slots.
        for (index in (0..15).toList() + 99) {
            if (!attachments.containsKey(attachmentKey(newRoot, Gameframe.tabChild(newRoot, index)))) continue
            val button = Gameframe.tabButton(newRoot, index) ?: continue
            core.api.sendIfaceSettings(player, 2, button, newRoot, -1, -1)
        }
        // subchanged/script71 restores the client-selected Varc 168, including collapsed tabs.
        if (currentTabIndex == -1) player.packetDispatch.sendRunScript(1303, "i", -1)
        if (logoutButtonHidden || removedTabSlots[14]) applyLogoutButtonVisibility()
        player.packetDispatch.sendRunEnergy()
        refreshGravestoneTimer()
    }

    /**
     * Synchronizes the native gravestone countdown through CS2 2434 using remaining server ticks.
     */
    fun refreshGravestoneTimer() {
        if (player.isArtificial || player.session?.isActive != true || modalPane != null) return
        val root = windowsPane?.id ?: return
        if (!Gameframe.isGameframe(root)) return

        val ticks = GraveController.activeGraves[player.details.uid]?.ticksRemaining?.coerceAtLeast(0) ?: 0
        if (ticks == 0 && !gravestoneTimerSent) return

        player.packetDispatch.sendRunScript(GRAVESTONE_TIMER_SCRIPT, "i", ticks)
        gravestoneTimerSent = ticks > 0
    }

    /**
     * Updates the explicit logout-button visibility override and applies it to the active gameframe.
     *
     * @param hidden Whether to hide the logout button.
     */
    fun setLogoutButtonHidden(hidden: Boolean) {
        logoutButtonHidden = hidden
        applyLogoutButtonVisibility()
    }

    /**
     * Applies logout-button visibility from the explicit override and logical slot removal state.
     */
    private fun applyLogoutButtonVisibility() {
        if (!Gameframe.isGameframe(windowPaneId)) return
        val button = Gameframe.tabButton(windowPaneId, LOGOUT_TAB) ?: return
        player.packetDispatch.sendInterfaceConfig(windowPaneId, button, logoutButtonHidden || removedTabSlots[14])
    }

    /**
     * Ensures the status-icons interface is attached and updates the multiway-combat indicator.
     *
     * @param active Whether multiway combat is active.
     */
    fun setMultiwayIndicator(active: Boolean) {
        if (!Gameframe.isGameframe(windowPaneId)) return
        val child = Gameframe.statusIcons(windowPaneId)
        if (!isAttached(windowPaneId, child, 745)) {
            PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player, windowPaneId, child, 745, true))
        }
        // CS2 script1951 reads Varc 616 on load and on varc transmit.
        player.packetDispatch.sendVarcUpdate(616, if (active) 1 else 0)
    }

    /**
     * Resolves a managed component or synthesizes one for a supported, directly attached widget.
     *
     * @param componentId The interface group id.
     * @return The matching component, or null if unavailable.
     */
    fun getComponent(componentId: Int): Component? {
        if (opened != null && opened!!.id == componentId) {
            return opened
        }
        if (chatbox != null && chatbox!!.id == componentId) {
            return chatbox
        }
        if (singleTab != null && singleTab!!.id == componentId) {
            return singleTab
        }
        if (overlay != null && overlay!!.id == componentId) {
            return overlay
        }
        if ((modalPane ?: windowsPane?.id) == componentId && windowsPane?.id == componentId) {
            return windowsPane
        }
        for (c in tabs) {
            if (c != null && c.id == componentId) {
                return c
            }
        }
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
        prepareAttachmentSession()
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

    /**
     * Selects an available logical tab and sends its native index to the client.
     *
     * @param tabIndex The logical server tab index.
     */
    fun setViewedTab(tabIndex: Int) {
        if (tabIndex !in tabs.indices || tabs[tabIndex] == null) return
        currentTabIndex = tabIndex
        player.packetDispatch.sendRunScript(115, "i", if (tabIndex == 14) LOGOUT_TAB else protocolTabIndex(tabIndex))
    }

    /**
     * Checks whether the active main interface matches a group id.
     *
     * @param id The interface group id.
     * @return True if the active main component has the specified id.
     */
    fun hasMainComponent(id: Int): Boolean {
        return opened != null && opened!!.id == id
    }

    /**
     * Replaces the managed overlay if closure is accepted, excluding tutorial progress during character design.
     *
     * @param component The overlay component to open.
     */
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

    /**
     * Closes the managed overlay and clears its reference if closure is accepted.
     */
    fun closeOverlay() {
        if (overlay != null && close(overlay!!)) {
            overlay = null
        }
    }

    /**
     * Weapon interface stored in the player's extensions.
     */
    val weaponTab: WeaponInterface
        get() = player.getExtension(WeaponInterface::class.java)

    /**
     * Tracked window pane group ID, falling back to the gameframe for the client window mode.
     */
    val windowPaneId: Int
        get() {
            if (windowsPane == null) {
                return Gameframe.root(player.session?.clientInfo?.isResizable == true)
            }
            return windowsPane!!.id
        }


    /**
     * Default interface attachment child for the effective gameframe mode.
     */
    val defaultChildId: Int
        get() = InterfaceType.DEFAULT.let { if (isResizable) it.resizableChildId else it.fixedChildId }

    /**
     * Whether the effective gameframe is resizable, preferring the attached root over the requested client mode.
     */
    val isResizable: Boolean
        get() {
            val info = player.session?.clientInfo ?: return false
            // Use the attached gameframe until a deferred temporary-root switch is applied.
            val root = windowsPane?.id
            return if (root != null && Gameframe.isGameframe(root)) root == Gameframe.LARGE
                else info.isResizable
        }

    /**
     * Returns the current packet counter before advancing it.
     *
     * @param increment The amount to add to the counter.
     * @return The counter value before the increment.
     */
    fun getPacketCount(increment: Int): Int {
        val count = packetCount
        packetCount += increment
        return count
    }

    /**
     * Attaches the Area Tasks tab unless the logical journal slot has been removed.
     */
    fun openDiaryTab() {
        prepareAttachmentSession()
        if (removedTabSlots[2]) return
        openExtraTab(AREA_TASKS_TAB, Components.AREA_TASK_259)
    }

    /**
     * Runs the Area Tasks layout refresh script when its interface is attached.
     */
    fun refreshAreaTasksLayout() {
        prepareAttachmentSession()
        if (isAttached(windowPaneId, Gameframe.tabChild(windowPaneId, AREA_TASKS_TAB), Components.AREA_TASK_259)) {
            player.packetDispatch.sendRunScript(1393, "")
        }
    }

    /**
     * Attaches a native extra tab, enables its gameframe button and synchronizes supported tab content.
     *
     * @param index The native tab index.
     * @param id The interface group id.
     */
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

    /**
     * Restores missing chat filters, chatbox frame and default chatbox attachments.
     */
    private fun openDefaultChatFrame() {
        prepareAttachmentSession()
        val filtersChild = if (isResizable) 15 else 20
        val chatChild = if (isResizable) 18 else 142
        if (!isAttached(windowPaneId, filtersChild, 751))
            PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player, windowPaneId, filtersChild, 751, true))
        if (!isAttached(windowPaneId, chatChild, 752))
            PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player, windowPaneId, chatChild, 752, true))
        if (!isAttached(752, 9, 137))
            PacketRepository.send(Encoders578.IF_OPENSUB, InterfaceContext(player, 752, 9, 137, true))
    }

    companion object {
        /**
         * Client script that displays the gravestone countdown in server ticks.
         */
        private const val GRAVESTONE_TIMER_SCRIPT = 2434
        /**
         * Native Area Tasks tab index.
         */
        private const val AREA_TASKS_TAB = 3
        /**
         * Client script that refreshes emote availability.
         */
        private const val EMOTE_REFRESH_SCRIPT = 1750
        /**
         * Native Notes tab index.
         */
        private const val NOTES_TAB = 15
        /**
         * Native follower details tab index.
         */
        private const val FOLLOWER_TAB = 95
        /**
         * Native logout tab index.
         */
        private const val LOGOUT_TAB = 99

        /**
         * Supported interface types for chatbox placement.
         */
        private val CHATBOX_TYPES = setOf(InterfaceType.DIALOGUE, InterfaceType.CHATBOX,
            InterfaceType.CS_CHATBOX, InterfaceType.FULL_CHATBOX)

        // Preserve logical server slots used by existing content.
        /**
         * Maps a legacy logical server tab index to its protocol index.
         *
         * @param slot The logical server tab index.
         * @return The corresponding protocol index, or the unchanged slot if unmapped.
         */
        @JvmStatic
        fun protocolTabIndex(slot: Int): Int = when (slot) {
            in 0..2 -> slot
            in 3..13 -> slot + 1
            14 -> 18
            else -> slot
        }

        /**
         * Default fixed-mode gameframe group id.
         */
        val WINDOWS_PANE: Int = Components.TOPLEVEL_548

        /**
         * Default chatbox interface group id.
         */
        @JvmField
        val DEFAULT_CHATBOX: Int = Components.CHATDEFAULT_137

        /**
         * Default interface group IDs in logical server tab order.
         */
        val DEFAULT_TABS: IntArray = intArrayOf(
            884,
            Components.STATS_320,
            190,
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
