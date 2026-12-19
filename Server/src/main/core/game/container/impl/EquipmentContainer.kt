package core.game.container.impl

import core.api.ContainerListener
import core.api.sendMessage
import core.api.setVarp
import core.game.container.Container
import core.game.container.ContainerEvent
import core.game.interaction.InteractionListeners
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.config.ItemConfigParser
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.ContainerContext
import core.plugin.Plugin
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars

/**
 * Represents the equipment container.
 *
 * @author Emperor
 */
class EquipmentContainer(private val player: Player) : Container(14) {
    init {
        register(EquipmentListener(player))
    }

    override fun add(item: Item, fireListener: Boolean): Boolean = add(item, fireListener, true)

    fun add(item: Item, fire: Boolean, fromInventory: Boolean): Boolean =
        add(item, player.inventory.getSlot(item), fire, fromInventory)

    fun add(newItem: Item, inventorySlot: Int, fire: Boolean, fromInventory: Boolean): Boolean {
        val equipmentSlot = newItem.definition.getConfiguration(ItemConfigParser.EQUIP_SLOT, -1)
        if (equipmentSlot < 0 || !newItem.definition.hasRequirement(player, true, true)) return false
        val itemsToRemove = ArrayList<Item>(2)
        get(equipmentSlot)?.let(itemsToRemove::add)
        getSecondaryEquipIfApplicable(newItem, equipmentSlot)?.let(itemsToRemove::add)

        if (fromInventory && !player.inventory.remove(newItem, inventorySlot, true)) return false
        if (itemsToRemove.isNotEmpty()) {
            val iterator = itemsToRemove.iterator()
            while (iterator.hasNext()) {
                val current = iterator.next()
                if (current.id == newItem.id && current.definition.isStackable) {
                    addStackableItemToExistingStack(newItem, fromInventory, equipmentSlot, current)
                    iterator.remove()
                }
            }
            if (itemsToRemove.isEmpty()) return true
            if (!tryUnequipCurrent(itemsToRemove, newItem, inventorySlot)) {
                if (fromInventory) player.inventory.add(newItem)
                return false
            }
        }

        val costume = when {
            player.isMale && newItem.id in Items.PRINCESS_BLOUSE_6186..Items.PRINCESS_SKIRT_6187
                -> Item(newItem.id - 2, newItem.amount, newItem.charge)
            !player.isMale && newItem.id in Items.PRINCE_TUNIC_6184..Items.PRINCE_LEGGINGS_6185
                -> Item(newItem.id + 2, newItem.amount, newItem.charge)
            else -> newItem
        }
        replace(toWornVariant(costume), equipmentSlot, fire)
        return true
    }

    private fun tryUnequipCurrent(current: List<Item>, newItem: Item, preferredSlot: Int): Boolean {
        if (current.isEmpty()) return true
        val neededSlots = current.count { !it.definition.isStackable || player.inventory.getAmount(it.id) == 0 }
        if (player.inventory.freeSlots() < neededSlots) {
            sendMessage(player, "Not enough space in your inventory!")
            return false
        }
        val permitted = runUnequipHooks(current, newItem)
        val allRemoved = current.all { remove(it) }
        val allAdded = allRemoved && current.all { player.inventory.add(toBaseVariant(it), true, preferredSlot) }
        if (permitted && allRemoved && allAdded) return true
        for (item in current) if (!containsItem(item)) add(item)
        return false
    }

    private fun getSecondaryEquipIfApplicable(item: Item, slot: Int): Item? {
        if (item.definition.getConfiguration(ItemConfigParser.TWO_HANDED, false)) return get(SLOT_SHIELD)
        if (slot == SLOT_SHIELD) {
            val weapon = player.equipment.get(SLOT_WEAPON)
            if (weapon != null && weapon.definition.getConfiguration(ItemConfigParser.TWO_HANDED, false)) {
                return get(SLOT_WEAPON)
            }
        }
        return null
    }

    private fun runUnequipHooks(current: List<Item>, newItem: Item): Boolean {
        for (item in current) {
            val plugin = item.definition.getConfiguration<Plugin<Any>?>("equipment", null)
            val result = plugin?.fireEvent("unequip", player, item, newItem)
            if (result != null && !(result as Boolean)) return false
            if (!InteractionListeners.run(item.id, player, item, false)) return false
        }
        return true
    }

    private fun addStackableItemToExistingStack(item: Item, fromInventory: Boolean, slot: Int, current: Item) {
        val amount = current.amount + minOf(item.amount, getMaximumAdd(item))
        val transferred = Item(current.id, amount)
        if (fromInventory) player.inventory.remove(transferred)
        replace(transferred, slot)
    }

    private class EquipmentListener(private val player: Player) : ContainerListener {
        override fun update(container: Container?, event: ContainerEvent?) {
            val c = requireNotNull(container)
            val change = requireNotNull(event)
            if (change.isClear) {
                refresh(c)
                return
            }
            val slots = change.slots
            PacketRepository.send(Encoders578.CONTAINER_PACKET, ContainerContext(player, Components.WORNITEMS_387, 28, 94, change.items, false, *slots))
            update(c)
            var defenceChanged = false
            for (slot in slots) {
                when (slot) {
                    SLOT_WEAPON -> {
                        player.properties.attackSpeed = c.getNew(slot).definition.getConfiguration(ItemConfigParser.ATTACK_SPEED, 4)
                        val weapon = player.getExtension<WeaponInterface>(WeaponInterface::class.java) ?: break
                        weapon.updateInterface()
                        defenceChanged = true
                    }
                    SLOT_SHIELD -> defenceChanged = true
                }
            }
            if (defenceChanged) player.properties.updateDefenceAnimation()
        }

        override fun refresh(container: Container?) {
            val c = requireNotNull(container)
            player.properties.attackSpeed = c.getNew(SLOT_WEAPON).definition.getConfiguration(ItemConfigParser.ATTACK_SPEED, 4)
            player.getExtension<WeaponInterface>(WeaponInterface::class.java)?.updateInterface()
            PacketRepository.send(Encoders578.CONTAINER_PACKET, ContainerContext(player, Components.WORNITEMS_387, 28, 94, c.toArray(), 14, false))
            update(c)
            player.properties.updateDefenceAnimation()
        }

        private fun update(c: Container) {
            if (c.getAsId(SLOT_SHIELD) != Items.DRAGONFIRE_SHIELD_11283 && player.getAttribute("dfs_spec", false)) {
                player.removeAttribute("dfs_spec")
                player.properties.combatPulse.temporaryHandler = null
                if (!player.settings.isSpecialToggled) setVarp(player, Vars.VARP_COMBAT_SPECIAL_ATTACK_ACTIVE_301, 0)
            }
            player.appearance.setAnimations()
            player.updateAppearance()
            player.settings.updateWeight()
            updateBonuses(player)
        }
    }

    companion object {
        const val SLOT_HAT      = 0
        const val SLOT_CAPE     = 1
        const val SLOT_AMULET   = 2
        const val SLOT_WEAPON   = 3
        const val SLOT_CHEST    = 4
        const val SLOT_SHIELD   = 5
        const val SLOT_LEGS     = 7
        const val SLOT_HANDS    = 9
        const val SLOT_FEET     = 10
        const val SLOT_RING     = 12
        const val SLOT_ARROWS   = 13

        private val BONUS_NAMES = arrayOf("Stab: ", "Slash: ", "Crush: ", "Magic: ", "Ranged: ",
            "Stab: ", "Slash: ", "Crush: ", "Magic: ", "Ranged: ", "Summoning: ", "Strength: ", "Prayer: ")

        @JvmStatic
        fun updateBonuses(player: Player) {
            val bonuses = IntArray(15)
            for (item in player.equipment.toArray()) {
                if (item == null) continue
                val bonus = item.definition.getConfiguration(ItemConfigParser.BONUS, IntArray(15))
                for (index in bonus.indices) bonuses[index] += bonus[index]
            }
            val shield = player.equipment.get(SLOT_SHIELD)
            if (shield?.id == Items.DRAGONFIRE_SHIELD_11283) {
                val increase = shield.charge / 20
                for (index in intArrayOf(5, 6, 7, 9, 10)) bonuses[index] += increase
            }
            player.properties.bonuses = bonuses
            if (player.interfaceManager.hasMainComponent(Components.EQUIP_SCREEN2_667)) update(player)
        }

        @JvmStatic
        fun update(player: Player) {
            val bonuses = player.properties.bonuses
            for (index in 0 until 11) sendBonus(player, 36 + index, BONUS_NAMES[index], bonuses[index], "")
            sendBonus(player, 48, "Strength: ", bonuses[11], "")
            sendBonus(player, 49, "Ranged Str.: ", bonuses[14], "")
            sendBonus(player, 50, "Prayer: ", bonuses[12], "")
            sendBonus(player, 51, "Magic Damage: ", bonuses[13], "%")
            player.settings.updateWeight()
            player.packetDispatch.sendString("Attack bonus", Components.EQUIP_SCREEN2_667, 34)
        }

        private fun sendBonus(player: Player, child: Int, name: String, value: Int, suffix: String) {
            player.packetDispatch.sendString(name + (if (value >= 0) "+" else "") + value + suffix, Components.EQUIP_SCREEN2_667, child)
        }

        private val wornVariants = mapOf(
            Items.SPOTTED_CAPE_10069    to Items.SPOTTED_CAPE_10073,
            Items.SPOTTIER_CAPE_10071   to Items.SPOTTIER_CAPE_10074,
            Items.PENANCE_GLOVES_10553  to Items.PENANCE_GLOVES_10554,
            Items.AGILE_TOP_14936       to Items.AGILE_TOP_14937,
            Items.AGILE_LEGS_14938      to Items.AGILE_LEGS_14939,
            Items.BOOTS_OF_LIGHTNESS_88 to Items.BOOTS_OF_LIGHTNESS_89,
        )

        private val baseVariants = wornVariants.entries.associate { (base, worn) -> worn to base }

        private fun toWornVariant(item: Item): Item =
            wornVariants[item.id]?.let { Item(it, item.amount, item.charge) } ?: item

        @JvmStatic
        fun toBaseVariant(item: Item): Item =
            baseVariants[item.id]?.let { Item(it, item.amount, item.charge) } ?: item
    }
}
