package content.global.plugins.iface

import content.global.skill.construction.items.PlankType
import content.region.misthalin.varrock.diary.VarrockAchievementDiary
import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items

/**
 * Represents the sawmill interface.
 * @author Vexia (original java version), Oct 8, 2013
 * @author 'Vexia (original SawmillPlankInterface)
 * @author 'Vexia (original SawmillPlankInterface.Plank)
 */
class SawmillInterface : InterfaceListener
{

    override fun defineInterfaceListeners()
    {

        onNative(Components.POH_SAWMILL_403) { player, _, operation, buttonID, slot, _ ->
            if (slot != -1) return@onNative false
            // 578 interface_403 names the four plank buttons in opbase.
            val plank = when (buttonID) {
                12 -> PlankType.WOOD
                13 -> PlankType.OAK
                14 -> PlankType.TEAK
                15 -> PlankType.MAHOGANY
                else -> return@onNative false
            }

            if (operation == InterfaceOperation.OP4) {
                sendInputDialogue(player, true, "Enter the amount:") { value ->
                    val input = (value as? Int) ?: return@sendInputDialogue
                    if (input <= 0) return@sendInputDialogue
                    createPlank(player, plank, input)
                }
                return@onNative true
            }

            val amount = when (operation) {
                InterfaceOperation.OP1 -> 1
                InterfaceOperation.OP2 -> 5
                InterfaceOperation.OP3 -> 10
                InterfaceOperation.OP5 -> amountInInventory(player, plank.log)
                else -> return@onNative false
            }
            createPlank(player, plank, amount)
            true
        }
    }

    private fun createPlank(player: Player, plank: PlankType, requested: Int) {
        closeInterface(player)

        var amount = requested
        val availableLogs = amountInInventory(player, plank.log)

        if (availableLogs <= 0) {
            sendMessage(player, "You are not carrying any logs to cut into planks.")
            return
        }

        if (amount > availableLogs) {
            amount = availableLogs
        }

        val cost = plank.price * amount

        if (!inInventory(player, Items.COINS_995, cost))
        {
            sendDialogue(player, "Sorry, I don't have enough coins to pay for that.")
            return
        }

        if (!removeItem(player, Item(Items.COINS_995, cost))) return
        val logRemoved = removeItem(player, Item(plank.log, amount))
        if (!logRemoved) return

        addItem(player, plank.plank, amount)

        // Diaries.
        when {
            plank == PlankType.WOOD -> {
                finishDiaryTask(
                    player,
                    DiaryType.VARROCK,
                    0,
                    VarrockAchievementDiary.Companion.EasyTasks.MAKE_PLANK_SAWMILL
                )
            }

            plank == PlankType.MAHOGANY && amount >= 20 -> {
                finishDiaryTask(
                    player,
                    DiaryType.VARROCK,
                    1,
                    VarrockAchievementDiary.Companion.MediumTasks.SAWMILL_BUY_20_MAHOGANY_PLANKS
                )
            }
        }
    }

}
