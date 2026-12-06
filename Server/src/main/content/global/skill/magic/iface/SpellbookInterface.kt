package content.global.skill.magic.iface

import core.api.setVarbit
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.link.SpellBookManager.SpellBook

/**
 * Handles spellbook sorting preferences.
 */
class SpellbookInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        registerSorting(SpellBook.MODERN, 15, 5822)
        registerSorting(SpellBook.ANCIENT, 9, 5823)
        registerSorting(SpellBook.LUNAR, 11, 5824)
    }

    private fun registerSorting(book: SpellBook, firstButton: Int, varbit: Int) {
        for (sort in 0..2) {
            onNative(book.interfaceId, firstButton + sort) { player, _, operation, _, slot, _ ->
                if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
                if (player.spellBookManager.spellBook != book.interfaceId) return@onNative false
                setVarbit(player, varbit, sort, true)
                true
            }
        }
    }
}
