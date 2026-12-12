package content.global.skill.smithing.smelt

import content.data.Quests
import content.global.skill.smithing.bar.BarItem
import core.api.*
import core.game.dialogue.InputType
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.skill.Skills
import shared.consts.Components

/**
 * @author 'Vexia
 * @author 'Vexia (original SmeltingInterface.BarButton)
 */
class SmeltingInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onOpen(Components.SMELTING_311) { player, component ->
            // The nine models in interface_311 line up with the nine labelled button groups.
            bars.forEachIndexed { index, bar ->
                sendItemZoomOnInterface(player, component.id, FIRST_MODEL + index, bar.product.id, 160)
            }
            val blurite = BarItem.BLURITE
            val canSmeltBlurite = isQuestComplete(player, Quests.THE_KNIGHTS_SWORD.questName) &&
                getStatLevel(player, Skills.SMITHING) >= blurite.level &&
                blurite.ores.all { player.inventory.contains(it.id, it.amount) }
            val color = if (canSmeltBlurite) "000000" else "a00000"
            sendString(player, "<br><br><br><br><col=$color>Blurite", component.id, BLURITE_LABEL)
            true
        }

        onNative(Components.SMELTING_311) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            // IF3 lists X, 10, 5 and 1 on consecutive static components for each bar.
            val index = button - FIRST_ACTION
            if (index !in 0 until bars.size * amounts.size) return@onNative false
            val bar = bars[index / amounts.size]
            val amount = amounts[index % amounts.size]
            if (amount == CUSTOM_AMOUNT) {
                player.interfaceManager.closeChatbox()
                sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                    val requested = value as? Int ?: return@sendInputDialogue
                    if (requested > 0) {
                        SmeltingTask(player, null, bar, requested).start()
                    }
                }
            } else {
                SmeltingTask(player, null, bar, amount).start()
            }
            true
        }
    }

    private companion object {
        const val FIRST_MODEL = 3
        const val FIRST_ACTION = 12
        const val BLURITE_LABEL = 19
        const val CUSTOM_AMOUNT = -1
        val amounts = intArrayOf(CUSTOM_AMOUNT, 10, 5, 1)
        val bars = listOf(
            BarItem.BRONZE, BarItem.BLURITE, BarItem.IRON, BarItem.SILVER, BarItem.STEEL,
            BarItem.GOLD, BarItem.MITHRIL, BarItem.ADAMANT, BarItem.RUNITE,
        )
    }
}
