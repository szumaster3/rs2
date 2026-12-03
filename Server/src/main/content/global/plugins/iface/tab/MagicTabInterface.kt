package content.global.plugins.iface.tab

import content.global.skill.magic.SpellListener
import content.global.skill.magic.SpellListeners
import core.api.getAttribute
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
            onNative(book.interfaceId) { player, _, operation, buttonID, slot, _ ->
                if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
                val label = InterfaceComponent.forId(book.interfaceId, buttonID)?.ops?.getOrNull(0)?.substringBefore('<')
                if (label != "Cast") return@onNative false
                if (GameWorld.ticks < getAttribute(player, "magic:delay", -1)) return@onNative true
                val spellId = SpellButtonMapping.getSpellId(book.interfaceId, buttonID) ?: return@onNative false
                SpellListeners.run(spellId, SpellListener.NONE, book.name.lowercase(), player)
                MagicSpell.castSpell(player, book, spellId, player)
            }
        }
    }
}
