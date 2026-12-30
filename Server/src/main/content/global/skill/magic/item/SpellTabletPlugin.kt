package content.global.skill.magic.item

import content.global.skill.magic.SpellListener
import content.global.skill.magic.SpellListeners
import content.global.skill.magic.spells.ModernSpells
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items

class SpellTabletPlugin : InteractionListener {
    override fun defineListeners() {
        on(B2B_TABLET, IntType.ITEM, "break") { player, node ->
            breakTablet(player, node.asItem(), ModernSpells.BONES_TO_BANANAS)
            return@on true
        }

        on(B2P_TABLET, IntType.ITEM, "break") { player, node ->
            breakTablet(player, node.asItem(), ModernSpells.BONES_TO_PEACHES)
            return@on true
        }
    }

    private fun breakTablet(player: Player, tablet: Item, spell: Int) {
        player.setAttribute("tablet-spell", true)
        player.setAttribute("spell:tablet-item", tablet)
        try {
            SpellListeners.run(spell, SpellListener.NONE, "modern", player)
        } finally {
            player.removeAttribute("spell:tablet-item")
            player.removeAttribute("tablet-spell")
        }
    }

    companion object{
        private const val B2B_TABLET = Items.BONES_TO_BANANAS_8014
        private const val B2P_TABLET = Items.BONES_TO_PEACHES_8015
        private const val TGS_TABLET = Items.TELEKINETIC_GRAB_8022
    }
}
