package content.global.plugins.iface.tab

import content.global.skill.magic.SpellListener
import content.global.skill.magic.SpellListeners
import core.api.getAttribute
import core.api.getVarbit
import core.api.setVarbit
import core.cache.def.impl.InterfaceComponent
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.combat.spell.MagicSpell
import core.game.node.entity.player.link.SpellButtonMapping
import core.game.node.entity.player.link.SpellBookManager.SpellBook
import core.game.world.GameWorld

/**
 * Represents the magic book interface handling of non-combat spells.
 * @author Vexia
 */
class MagicTabInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        SpellBook.values().forEach { book ->
            val controls = when (book) {
                SpellBook.MODERN -> Controls(15, 5822, mapOf(7 to 6459, 9 to 6462, 11 to 6461, 13 to 6460))
                SpellBook.ANCIENT -> Controls(9, 5823, mapOf(5 to 6466, 7 to 6467))
                SpellBook.LUNAR -> Controls(11, 5824, mapOf(5 to 6463, 7 to 6465, 9 to 6464))
            }
            onNative(book.interfaceId) { player, _, operation, buttonID, slot, _ ->
                if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
                // script1118 maps filters. script2059 uses the sort varbits and enums 2168/2164/2172.
                val filter = controls.filters[buttonID]
                if (filter != null) {
                    setVarbit(player, filter, getVarbit(player, filter) xor 1, true)
                    return@onNative true
                }
                val sortOrder = buttonID - controls.firstSortButton
                if (sortOrder in 0..2) {
                    setVarbit(player, controls.sortVarbit, sortOrder, true)
                    return@onNative true
                }
                val label = InterfaceComponent.forId(book.interfaceId, buttonID)?.ops?.getOrNull(0)?.substringBefore('<')
                if (label != "Cast") return@onNative false
                if (GameWorld.ticks < getAttribute(player, "magic:delay", -1)) return@onNative true
                val spellId = SpellButtonMapping.getSpellId(book.interfaceId, buttonID) ?: return@onNative false
                SpellListeners.run(spellId, SpellListener.NONE, book.name.lowercase(), player)
                MagicSpell.castSpell(player, book, spellId, player)
            }
        }
    }

    private data class Controls(val firstSortButton: Int, val sortVarbit: Int, val filters: Map<Int, Int>)
}
