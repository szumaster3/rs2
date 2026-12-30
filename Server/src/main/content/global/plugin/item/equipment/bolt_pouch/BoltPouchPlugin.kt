package content.global.plugin.item.equipment.bolt_pouch

import core.api.*
import core.cache.def.impl.ItemDefinition
import core.game.container.impl.EquipmentContainer
import core.game.event.EventHook
import core.game.event.ItemEquipEvent
import core.game.event.ItemUnequipEvent
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.system.config.ItemConfigParser
import core.tools.colorize
import shared.consts.Components
import shared.consts.Items

private const val BOLT_POUCH = Items.BOLT_POUCH_9433
private const val MAX_SLOTS = BoltPouchManager.SLOTS
private const val ARROWS_SLOT = EquipmentContainer.SLOT_ARROWS
// interface_433 has one two-operation control per pouch slot.
private val POUCH_BUTTONS = intArrayOf(1, 3, 5, 7)
private const val UNWIELD_BOLT_SLOT = 9

private val boltQtyVarbits = intArrayOf(2469, 2470, 2471, 2472)
private val boltNameTextIds = intArrayOf(16, 17, 18, 19)
private val modelComponentIds = intArrayOf(2, 4, 6, 8)

class BoltPouchPlugin : InterfaceListener, InteractionListener {

    private val equipHook = object : EventHook<ItemEquipEvent> {
        override fun process(entity: Entity, event: ItemEquipEvent) {
            val player = entity as? Player ?: return
            if (event.slotId == ARROWS_SLOT) {
                updateBoltPouchDisplay(player)
            }
        }
    }

    private val unequipHook = object : EventHook<ItemUnequipEvent> {
        override fun process(entity: Entity, event: ItemUnequipEvent) {
            val player = entity as? Player ?: return
            if (event.slotId == ARROWS_SLOT) {
                updateBoltPouchDisplay(player)
            }
        }
    }

    override fun defineListeners() {
        on(BOLT_POUCH, IntType.ITEM, "open") { player, node ->
            if (!inInventory(player, node.asItem())) return@on false

            if (player.interfaceManager.openComponent(Components.XBOWS_POUCH_433) == null) {
                return@on true
            }

            updateBoltPouchDisplay(player)

            player.unhook(equipHook)
            player.unhook(unequipHook)

            player.hook(ItemEquipEvent::class.java, equipHook)
            player.hook(ItemUnequipEvent::class.java, unequipHook)

            return@on true
        }

        /*
         * Handles destroy of bolt pouch.
         */

        on(BOLT_POUCH, IntType.ITEM, "destroy") { player, node ->
            val pouch = node.asItem()
            if (!inInventory(player, pouch)) return@on false

            val itemDef = ItemDefinition.forId(pouch.id)

            sendDestroyItemDialogue(
                player,
                itemDef.id,
                itemDef.getConfiguration(ItemConfigParser.DESTROY_MESSAGE)
            )

            addDialogueAction(player) { p, button ->
                if (button != 3) return@addDialogueAction

                closeDialogue(p)

                if (!inventoryTransaction(p) {
                        removeFromSlot(pouch)
                    }
                ) {
                    return@addDialogueAction
                }

                val manager = p.boltPouchManager

                for (slot in 0 until MAX_SLOTS) {
                    val id = manager.getBolt(slot)
                    val amount = manager.getAmount(slot)

                    if (id > 0 && amount > 0) {
                        GroundItemManager.create(
                            Item(id, amount),
                            p.location,
                            p
                        )
                    }
                }

                manager.clearAll()
                updateBoltPouchDisplay(p)
            }

            return@on true
        }

        /*
         * Handles add the bolts to bolt pouch.
         */

        onUseWith(IntType.ITEM, BoltPouchManager.ALLOWED_BOLT_IDS, BOLT_POUCH) { player, used, with ->
            val bolts = used.asItem()
            val pouch = with.asItem()

            if (!inInventory(player, bolts)) return@onUseWith false
            if (!inInventory(player, pouch)) return@onUseWith false

            val manager = player.boltPouchManager
            val added = manager.addBolts(bolts.id, bolts.amount)

            if (added > 0) {
                sendMessage(player, "You add some bolts into the bolt pouch.")
            } else {
                sendMessage(player, "You can't hold any more of those bolts.")
            }

            updateBoltPouchDisplay(player)
            return@onUseWith true
        }
    }

    override fun defineInterfaceListeners() {
        onNative(Components.XBOWS_POUCH_433) { player, _, operation, buttonID, slot, _ ->
            if (slot != -1 || !inInventory(player, BOLT_POUCH)) {
                return@onNative false
            }

            if (!player.interfaceManager.hasMainComponent(Components.XBOWS_POUCH_433)) {
                return@onNative false
            }

            val manager = player.boltPouchManager
            val pouchSlot = POUCH_BUTTONS.indexOf(buttonID)

            when {
                pouchSlot >= 0 && operation == InterfaceOperation.OP2 -> {
                    when {
                        !manager.hasBolts(pouchSlot) ->
                            sendMessage(player, "You don't have any bolts in this slot.")

                        manager.wieldBolts(pouchSlot) ->
                            sendMessage(player, "You wield some bolts from your bolt pouch.")
                    }
                }

                pouchSlot >= 0 && operation == InterfaceOperation.OP1 -> {
                    when {
                        !manager.hasBolts(pouchSlot) ->
                            sendMessage(player, "There's nothing to remove in this slot.")

                        manager.removeBolts(pouchSlot) -> {
                            val ordinal = arrayOf("first", "second", "third", "fourth")[pouchSlot]

                            sendMessage(
                                player,
                                "You remove all the bolts from the $ordinal slot of your bolt pouch."
                            )
                        }

                        else ->
                            sendMessage(player, "You don't have enough space in your inventory.")
                    }
                }

                buttonID == UNWIELD_BOLT_SLOT && operation == InterfaceOperation.OP1 -> {
                    val ammo = player.equipment.get(ARROWS_SLOT)

                    when {
                        ammo == null || ammo.amount <= 0 ->
                            sendMessage(player, "You're not wielding any bolts.")

                        !hasSpaceFor(player, ammo) ->
                            sendMessage(player, "You don't have enough space in your inventory.")

                        else -> {
                            val item = Item(ammo.id, ammo.amount)

                            if (player.equipment.remove(ammo)) {
                                val added = inventoryTransaction(player) {
                                    addItem(item.id, item.amount)
                                }

                                if (!added) {
                                    if (!player.equipment.add(item, true, ARROWS_SLOT)) {
                                        GroundItemManager.create(item, player.location, player)
                                    }

                                    sendMessage(player, "You don't have enough space in your inventory.")
                                }
                            }
                        }
                    }
                }

                else -> return@onNative false
            }

            updateBoltPouchDisplay(player)
            return@onNative true
        }

        onClose(Components.XBOWS_POUCH_433) { player, _ ->
            player.unhook(equipHook)
            player.unhook(unequipHook)
            return@onClose true
        }
    }

    fun updateBoltPouchDisplay(player: Player) {
        val manager = player.boltPouchManager
        val ammo = player.equipment.get(ARROWS_SLOT)
        val iface = Components.XBOWS_POUCH_433
        val isOpen = player.interfaceManager.hasMainComponent(iface)

        if (isOpen) {
            val amount = ammo?.amount ?: 0

            sendItemOnInterface(player, iface, 10, ammo?.id ?: -1, amount)
            sendString(player, ammo?.name ?: "Nothing", iface, 20)
            sendString(player, if (amount == 0) "0" else colorize("%G$amount"), iface, 15)
        }

        for (slot in 0 until MAX_SLOTS) {
            val boltId = manager.getBolt(slot)
            val amount = manager.getAmount(slot)
            // xbows_pouch_num reads these varbits and draws the four counters.
            setVarbit(player, boltQtyVarbits[slot], amount, true)

            if (!isOpen) continue

            sendString(
                player,
                if (boltId > 0) getItemName(boltId) else "Nothing",
                iface,
                boltNameTextIds[slot]
            )

            sendItemOnInterface(
                player,
                iface,
                modelComponentIds[slot],
                if (boltId > 0) boltId else -1,
                amount
            )
        }
    }
}