package content.global.plugins.inter.with_scenery

import content.region.kandarin.seers_village.diary.SeersAchievementDiary
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.entity.player.link.diary.DiaryType
import core.game.world.map.zone.ZoneBorders
import shared.consts.Items
import shared.consts.Scenery

/**
 * @author ceik (original CoalTruckListener)
 * @author vddCore (original CoalTruckListener)
 */
class CoalTruckPlugin : InteractionListener, LoginListener {

    companion object {
        private const val ATTRIBUTE_COAL_TRUCK_INVENTORY = "/save:coal-truck-inventory"
        private const val TRUCK_VARP = 74
        private const val TRANSPORTED_COAL = "/save:coal-truck-transported"
        private const val DIARY_FULL_LOAD = 120
        private val SEERS_COAL_TRUCK_AREA = ZoneBorders(2690, 3502, 2699, 3508, 0, true)
    }

    private fun maxCoalCapacity(player: Player) = when {
        inEquipment(player, Items.SEERS_HEADBAND_3_14663) -> 196
        inEquipment(player, Items.SEERS_HEADBAND_2_14662) -> 168
        inEquipment(player, Items.SEERS_HEADBAND_1_14631) -> 140
        else -> 120
    }

    private fun availableSpace(player: Player, coalInTruck: Int) = (maxCoalCapacity(player) - coalInTruck).coerceAtLeast(0)

    override fun login(player: Player) {
        setVarp(player, TRUCK_VARP, getAttribute(player, ATTRIBUTE_COAL_TRUCK_INVENTORY, 0))
    }

    override fun defineListeners() {

        onUseWith(IntType.SCENERY, Items.COAL_453, Scenery.COAL_TRUCK_2114) { player, _, truck ->
            val coalInTruck = getAttribute(player, ATTRIBUTE_COAL_TRUCK_INVENTORY, 0)
            val coalInInventory = amountInInventory(player, Items.COAL_453)
            val maxCapacity = maxCoalCapacity(player)
            val toDeposit = (coalInInventory).coerceAtMost(maxCapacity - coalInTruck)

            if (toDeposit > 0 && removeItem(player, Item(Items.COAL_453, toDeposit))) {
                setAttribute(player, ATTRIBUTE_COAL_TRUCK_INVENTORY, coalInTruck + toDeposit)
                setVarp(player, TRUCK_VARP, coalInTruck + toDeposit)
                if (coalInTruck + toDeposit == maxCapacity) sendMessage(player, "You have filled up the coal truck.")
                if (!SEERS_COAL_TRUCK_AREA.insideBorder(truck)) {
                    val transported = getAttribute(player, TRANSPORTED_COAL, 0)
                    setAttribute(player, TRANSPORTED_COAL, transported + toDeposit)
                }
            }
            return@onUseWith true
        }

        val loadedTrucks = intArrayOf(
            Scenery.COAL_TRUCK_46539, Scenery.COAL_TRUCK_46389, Scenery.COAL_TRUCK_46390,
            Scenery.COAL_TRUCK_46391, Scenery.COAL_TRUCK_46392, Scenery.COAL_TRUCK_46393
        )
        on(loadedTrucks, IntType.SCENERY, "remove-coal") { player, truck ->
            var coalInTruck = getAttribute(player, ATTRIBUTE_COAL_TRUCK_INVENTORY, 0)
            if (coalInTruck == 0) {
                sendDialogue(player, "The coal truck is empty.")
            } else {
                val toRemove = freeSlots(player).coerceAtMost(coalInTruck)
                if (toRemove > 0 && addItem(player, Items.COAL_453, toRemove)) {
                    val transported = getAttribute(player, TRANSPORTED_COAL, 0)
                    val fullLoad = transported >= DIARY_FULL_LOAD
                    coalInTruck -= toRemove
                    setAttribute(player, ATTRIBUTE_COAL_TRUCK_INVENTORY, coalInTruck)
                    setVarp(player, TRUCK_VARP, coalInTruck)
                    setAttribute(player, TRANSPORTED_COAL, (transported - toRemove).coerceAtLeast(0))
                    if (fullLoad && SEERS_COAL_TRUCK_AREA.insideBorder(truck)) {
                        finishDiaryTask(player, DiaryType.SEERS_VILLAGE, 1, SeersAchievementDiary.Companion.MediumTasks.TRANSPORT_FULL_LOAD_OF_COAL)
                    }
                }
            }
            return@on true
        }

        on(loadedTrucks + Scenery.COAL_TRUCK_46388, IntType.SCENERY, "investigate") { player, _ ->
            val coalInTruck = getAttribute(player, ATTRIBUTE_COAL_TRUCK_INVENTORY, 0)
            sendDialogue(player, "There is currently $coalInTruck coal in the truck. " +
                    "The truck has space for ${availableSpace(player, coalInTruck)} more coal.")
            return@on true
        }

        /*
         * Handles chest in Galahad house.
         */

        on(Scenery.CLOSED_CHEST_375, IntType.SCENERY, "open") { player, _ ->
            sendMessage(player, "The chest is locked.")
            return@on true
        }
    }
}
