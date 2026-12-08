package content.global.skill.magic.items

import content.global.skill.magic.spells.ModernSpells
import content.global.skill.magic.iface.BoltEnchantInterface.Bolts
import core.game.component.Component
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.combat.spell.MagicSpell
import core.game.node.entity.combat.spell.SpellType
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.SpellBookManager.SpellBook
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Components

/**
 * @author 'Vexia.
 */
@Initializable
class EnchantCrossbowSpell : MagicSpell(SpellBook.MODERN, 4, 0.0, null, null, null, null) {
    init {
        SpellBook.MODERN.register(ModernSpells.ENCHANT_CROSSBOW_BOLT, this)
    }

    override fun cast(entity: Entity, target: Node): Boolean {
        val player = entity as Player
        player.interfaceManager.open(Component(Components.XBOWS_ENCHANT_BOLT_432))

        for (bolt in displayBolts) {
            player.packetDispatch.sendItemZoomOnInterface(bolt.bolt, 10, 270, Components.XBOWS_ENCHANT_BOLT_432, bolt.modelComponent)
        }

        return true
    }

    override fun newInstance(arg: SpellType?): Plugin<SpellType?> = this

    companion object {
        private val displayBolts by lazy { Bolts.values().sortedBy { it.modelComponent } }
    }
}
