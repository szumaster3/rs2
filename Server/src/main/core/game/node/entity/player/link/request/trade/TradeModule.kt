package core.game.node.entity.player.link.request.trade

import core.api.sendString
import core.api.setVarp
import core.game.component.Component
import core.game.container.Container
import core.game.container.ContainerType
import core.game.node.entity.player.Player
import core.game.bots.AIRepository
import content.global.bots.DoublingMoney
import core.game.node.entity.player.info.PlayerMonitor
import core.game.node.entity.player.link.request.RequestModule
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Vars
import java.text.DecimalFormat
import java.util.*

/**
 * @author Vexia
 * @author dginovker
 */
class TradeModule(
    player: Player?,
    target: Player?,
) : RequestModule {
    var isRetained = false

    var player: Player? = player
        private set

    var target: Player? = target
        private set

    var container: TradeContainer? = null
        private set

    var isAccepted = false
        private set

    var isModified = false

    var stage = 0
        private set

    override fun open(
        player: Player?,
        target: Player?,
    ) {
        extend(player, target)
        if (getExtension(target) == null || getExtension(player) == null) {
            return
        }
        getExtension(player)!!.openInterface(getInterface(stage)).display(stage)
        if (getExtension(target) == null || getExtension(player) == null) {
            return
        }
        getExtension(target)!!.openInterface(getInterface(stage)).display(stage)
        player!!.dialogueInterpreter.close()
        target!!.dialogueInterpreter.close()
    }

    fun update() {
        display(stage)
        getExtension(target)?.display(stage)
    }

    /** Identity, reciprocal partner and stage must still match when processing a delayed action. */
    fun isActive(expectedStage: Int): Boolean {
        val owner = player ?: return false
        val other = target ?: return false
        val otherModule = getExtension(other) ?: return false
        val interfaceId = if (expectedStage == 0) 335 else 334
        return getExtension(owner) === this && otherModule.target === owner &&
            stage == expectedStage && otherModule.stage == expectedStage &&
            owner.interfaceManager.hasMainComponent(interfaceId) &&
            other.interfaceManager.hasMainComponent(interfaceId)
    }

    private fun openInterface(component: Component): TradeModule =
        if (component ===
            MAIN_INTERFACE
        ) {
            openMain()
        } else {
            openSecond()
        }

    private val acceptMessage: String
        get() {
            val otherAccept = getExtension(target)!!.isAccepted
            return if (!otherAccept &&
                !isAccepted
            ) {
                ""
            } else if (otherAccept) {
                "Other player has accepted."
            } else {
                "Waiting for other player..."
            }
        }

    private fun display(stage: Int): TradeModule {
        when (stage) {
            0 -> {
                for (i in HIDDEN_CHILDS) {
                    player!!.packetDispatch.sendString("", MAIN_INTERFACE.id, i)
                }
                player!!.packetDispatch.sendString("Trading With: " + target!!.username, Components.TRADEMAIN_335, 15)
                player!!.packetDispatch.sendVarcString(203, target!!.username)
                player!!.packetDispatch.sendString(
                    "has " +
                        (if (target!!.inventory.freeSlots() == 0) "no" else target!!.inventory.freeSlots()) +
                        " free inventory slots.",
                    Components.TRADEMAIN_335,
                    21,
                )
                player!!.packetDispatch.sendString(acceptMessage, Components.TRADEMAIN_335, 38)
            }

            1 -> {
                player!!.packetDispatch.sendVarcString(203, target!!.username)
                val message = acceptMessage
                sendString(player!!, message.ifEmpty { "Are you sure you want to make this trade?" }, Components.TRADECONFIRM_334, 33)
                player!!.interfaceManager.restoreTabs()
            }
        }
        displayModified(stage)
        container!!.update(true)
        return this
    }

    fun getInterface(stage: Int = this.stage): Component = if (stage == 0) MAIN_INTERFACE else ACCEPT_INTERFACE

    fun getInterface(): Component = getInterface(stage)

    private fun displayModified(stage: Int) {
        val otherModified = getExtension(target)!!.isModified
        if (stage == 0) {
            // Main interface
            if (otherModified) {
                setVarp(player!!, Vars.VARP_TRADE_OTHER_OFFER_MODIFIED_1043, 1)
            }
            if (isModified) {
                setVarp(player!!, Vars.VARP_TRADE_OWN_OFFER_MODIFIED_1042, 1)
            }
        } else {
            // Confirm
            // 45/46 are the trading partner label/name, not warning widgets.
            player!!.packetDispatch.sendInterfaceConfig(Components.TRADECONFIRM_334, 47, !(isModified || otherModified))
        }
    }

    fun alert(slot: Int) {
        if (!isActive(0)) return
        player!!.packetDispatch.sendRunScript(143, "Iiii", slot, 7, 4, 335 shl 16 or OWN_FLASH_CHILD)
        target!!.packetDispatch.sendRunScript(143, "Iiii", slot, 7, 4, 335 shl 16 or OTHER_FLASH_CHILD)
    }

    fun decline() {
        player!!.interfaceManager.close()
        target!!.packetDispatch.sendMessage("<col=FF0000>Other player has declined trade!</col>")
    }

    private fun nextStage() {
        if (isAccepted && getExtension(target)!!.isAccepted) {
            if (stage == 0) {
                if (!hasSpace()) {
                    return
                }
                incrementStage()
                openInterface(getInterface(stage))
                getExtension(target)!!.incrementStage()
                getExtension(target)!!.openInterface(getInterface(stage))
                getExtension(target)!!.setAccepted(false, false)
                setAccepted(false, false)
            } else {
                giveContainers(this)
                incrementStage()
                getExtension(target)!!.incrementStage()
                getExtension(target)!!.setAccepted(false, false)
                setAccepted(false, false)
                player!!.interfaceManager.close()
                return
            }
        }
        update()
    }

    private fun openMain(): TradeModule {
        if (player!!.interfaceManager.open(MAIN_INTERFACE) == null) return this
        player!!.interfaceManager.removeAllTabs()
        player!!.interfaceManager.openSingleTab(OVERLAY_INTERFACE)
        player!!.inventory.refresh()
        val offerOptions = core.api.IfaceSettingsBuilder().enableOptions(0..4).enableOption(9).build()
        player!!.packetDispatch.sendIfaceSettings(offerOptions, OWN_OFFER_CHILD, Components.TRADEMAIN_335, 0, 27)
        player!!.packetDispatch.sendIfaceSettings(1 shl 10, OTHER_OFFER_CHILD, Components.TRADEMAIN_335, 0, 27)
        player!!.packetDispatch.sendIfaceSettings(offerOptions, 0, Components.TRADESIDE_336, 0, 27)
        player!!.packetDispatch.sendRunScript(150, "IviiiIsssssssss", *INVENTORY_PARAMS)
        player!!.packetDispatch.sendRunScript(150, "IviiiIsssssssss", *TRADE_PARAMS)
        player!!.packetDispatch.sendRunScript(695, "IviiiIsssssssss", *PARTENER_PARAMS)
        return this
    }

    private fun openSecond(): TradeModule {
        player!!.interfaceManager.open(ACCEPT_INTERFACE)
        player!!.interfaceManager.closeSingleTab()
        displayOffer(container, 37)
        displayOffer(getExtension(target)!!.container, 41)
        return this
    }

    fun setAccepted(
        accept: Boolean,
        update: Boolean,
    ) {
        isAccepted = accept
        if (update) {
            nextStage()
        }
    }

    private fun displayOffer(
        container: Container?,
        child: Int,
    ) {
        val split = container!!.itemCount() > 14
        for (id in child..child + 2) player!!.packetDispatch.sendInterfaceConfig(Components.TRADECONFIRM_334, id, true)
        if (split) {
            player!!.packetDispatch.sendInterfaceConfig(Components.TRADECONFIRM_334, child + 1, false)
            player!!.packetDispatch.sendInterfaceConfig(Components.TRADECONFIRM_334, child + 2, false)
            val messages =
                arrayOf(
                    getDisplayMessage(splitList(container.toArray(), 0, 14)),
                    getDisplayMessage(
                        splitList(
                            container.toArray(),
                            14,
                            container.toArray().size,
                        ),
                    ),
                )
            player!!.packetDispatch.sendString(messages[0], Components.TRADECONFIRM_334, child + 1)
            player!!.packetDispatch.sendString(messages[1], Components.TRADECONFIRM_334, child + 2)
        } else {
            player!!.packetDispatch.sendInterfaceConfig(Components.TRADECONFIRM_334, child, false)
            player!!.packetDispatch.sendString(
                getDisplayMessage(container.toArray()),
                Components.TRADECONFIRM_334,
                child,
            )
        }
    }

    private fun getDisplayMessage(items: Array<Item?>): String {
        var message = "Absolutely nothing!"
        if (items.any { it != null }) {
            message = ""
            for (i in items.indices) {
                if (items[i] == null) {
                    continue
                }
                message = message + "<col=FF9040>" + items[i]!!.name
                if (items[i]!!.amount > 1) {
                    message = "$message<col=FFFFFF> x "
                    message = message + "<col=FFFF00>" + getFormattedNumber(items[i]!!.amount) + "<br>"
                } else {
                    message = "$message<br>"
                }
            }
        }
        return message
    }

    private fun hasSpace(): Boolean {
        var hasSpace = true
        if (!player!!.inventory.hasSpaceFor(getExtension(target)!!.container)) {
            target!!.packetDispatch.sendMessage(
                "Other player doesn't have enough space in their inventory for this trade.",
            )
            player!!.packetDispatch.sendMessage("You don't have enough space in your inventory for this trade.")
            hasSpace = false
        } else if (!target!!.inventory.hasSpaceFor(container)) {
            player!!.packetDispatch.sendMessage(
                "Other player doesn't have enough space in their inventory for this trade.",
            )
            target!!.packetDispatch.sendMessage("You don't have enough space in your inventory for this trade.")
            hasSpace = false
        }
        if (!hasSpace) {
            setAccepted(false, true)
            getExtension(target)!!.setAccepted(false, true)
        }
        return hasSpace
    }

    private fun getFormattedNumber(amount: Int): String = DecimalFormat("#,###,##0").format(amount.toLong()).toString()

    private fun giveContainers(module: TradeModule) {
        val pContainer: Container = module.container ?: return
        val oContainer: Container = getExtension(module.target)!!.container ?: return

        PlayerMonitor.logTrade(module.player!!, module.target!!, pContainer, oContainer)

        addContainer(module.player, oContainer)
        addContainer(module.target, pContainer)
        (AIRepository.PulseRepository[module.player!!.username.lowercase()]?.botScript as? DoublingMoney)?.itemsReceived(module.target!!, oContainer)
        (AIRepository.PulseRepository[module.target!!.username.lowercase()]?.botScript as? DoublingMoney)?.itemsReceived(module.player!!, pContainer)
        module.target!!.packetDispatch.sendMessage("Accepted trade.")
        module.player!!.packetDispatch.sendMessage("Accepted trade.")
    }

    private fun addContainer(
        player: Player?,
        container: Container?,
    ) {
        val c = Container(container!!.itemCount(), ContainerType.ALWAYS_STACK)
        c.addAll(container)
        for (i in container.toArray()) {
            if (i == null) {
                continue
            }
            if (i.amount > player!!.inventory.getMaximumAdd(i)) {
                i.amount = player.inventory.getMaximumAdd(i)
            }
            if (!player.inventory.add(i)) {
                GroundItemManager.create(i, player)
            }
        }
    }

    private fun splitList(
        items: Array<Item?>,
        min: Int,
        max: Int,
    ): Array<Item?> {
        val list: MutableList<Item?> = ArrayList(20)
        for (i in min until max) {
            if (items[i] == null) {
                continue
            }
            list.add(items[i])
        }
        val array = arrayOfNulls<Item>(list.size)
        for (i in list.indices) {
            if (list[i] == null) {
                continue
            }
            array[i] = list[i]
        }
        return array
    }

    fun incrementStage() {
        stage++
    }

    companion object {
        // 335:30 is the full-window initialisation layer. The paired 31/32 and 34/35
        // layers occupy the left/right offer grids; keep flash graphics above item graphics.
        const val OWN_OFFER_CHILD = 31
        const val OWN_FLASH_CHILD = 32
        const val OTHER_OFFER_CHILD = 34
        const val OTHER_FLASH_CHILD = 35
        const val OFFER_KEY = 90
        val OVERLAY_INTERFACE = Component(Components.TRADESIDE_336)

        val MAIN_INTERFACE: Component = Component(Components.TRADEMAIN_335).setUncloseEvent(TradeCloseEvent())

        val ACCEPT_INTERFACE: Component = Component(Components.TRADECONFIRM_334).setUncloseEvent(TradeCloseEvent())

        val INVENTORY_PARAMS =
            arrayOf<Any>(
                "",
                "",
                "",
                "", // lending is not implemented by this trade listener
                "Offer-X",
                "Offer-All",
                "Offer-10",
                "Offer-5",
                "Offer",
                -1,
                0,
                7,
                4,
                93,
                336 shl 16,
            )

        val TRADE_PARAMS =
            arrayOf<Any>(
                "",
                "",
                "",
                "",
                "Remove-X",
                "Remove-All",
                "Remove-10",
                "Remove-5",
                "Remove",
                -1,
                0,
                7,
                4,
                OFFER_KEY,
                335 shl 16 or OWN_OFFER_CHILD,
            )

        val PARTENER_PARAMS = arrayOf<Any>("", "", "", "", "", "", "", "", "", -1, 0, 7, 4, OFFER_KEY, 335 shl 16 or OTHER_OFFER_CHILD)

        val HIDDEN_CHILDS = intArrayOf(42, 43, 44)

        fun extend(
            player: Player?,
            target: Player?,
        ) {
            player!!.addExtension(TradeModule::class.java, TradeModule(player, target))
            target!!.addExtension(TradeModule::class.java, TradeModule(target, player))
        }

        @JvmStatic
        fun getExtension(player: Player?): TradeModule? = player?.getExtension(TradeModule::class.java)
    }

    init {
        container = TradeContainer(player)
    }
}
