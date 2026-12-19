package content.region.misthalin.lumbridge.quest.lost_tribe.book

import content.data.Quests

import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import shared.consts.Components

/**
 * @author Ceikry (original HistoryOfTheGoblinRace)
 */
class HistoryOfTheGoblinRace : InterfaceListener {
    private val pageComponents = intArrayOf(33, 38, 42, 46, 14, 15)

    override fun defineInterfaceListeners() {

        onOpen(Components.LOST_TRIBE_SYMBOL_BOOK_183) { player, component ->
            setIndex(player, 0)
            removeAttribute(player, "hgr-dorgeshuun-read")
            component.afterOpen = { update(player) }
            component.setUncloseEvent { p, _ ->
                val qstage = getQuestStage(p!!, Quests.THE_LOST_TRIBE.questName)
                if (qstage in 41..42 && getAttribute(p, "hgr-dorgeshuun-read", false)) {
                    sendPlayerDialogue(p, "Hey... The symbol of the 'Dorgeshuun' tribe looks just, like the symbol on the brooch I found.")
                    setQuestStage(p, Quests.THE_LOST_TRIBE.questName, 43)
                }
                removeAttribute(p, "hgr-index")
                removeAttribute(p, "hgr-dorgeshuun-read")
                return@setUncloseEvent true
            }
            return@onOpen true
        }

        onNative(Components.LOST_TRIBE_SYMBOL_BOOK_183) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val direction = when (button) {
                16 -> 1
                17 -> -1
                else -> return@onNative false
            }
            setIndex(player, (getIndex(player) + direction).coerceIn(0, pageComponents.lastIndex))
            update(player)
            return@onNative true
        }
    }

    fun update(player: Player) {
        val index = getIndex(player)
        if (pageComponents.getOrNull(index) == 14) {
            setAttribute(player, "hgr-dorgeshuun-read", true)
        }
        pageComponents.forEachIndexed { page, component ->
            sendInterfaceConfig(player, Components.LOST_TRIBE_SYMBOL_BOOK_183, component, index != page)
        }
        sendInterfaceConfig(player, Components.LOST_TRIBE_SYMBOL_BOOK_183, 16, index == pageComponents.lastIndex)
        sendInterfaceConfig(player, Components.LOST_TRIBE_SYMBOL_BOOK_183, 17, index == 0)
    }

    private fun setIndex(player: Player, index: Int) {
        setAttribute(player, "hgr-index", index)
    }

    fun getIndex(player: Player): Int = player.getAttribute("hgr-index", 0)
}
