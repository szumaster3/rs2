package content.region.asgarnia.goblin_village.quest.goblin_diplomacy.plugin

import core.api.addItemOrDrop
import core.api.sendItemDialogue
import core.api.sendMessage
import core.api.setAttribute
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.world.GameWorld.ticks
import shared.consts.Items
import shared.consts.Scenery

/**
 * @author Vexia
 * @author 'Vexia (original GoblinDiplomacyPlugin.GoblinMailPlugin)
 * @author 'Vexia (original GoblinDiplomacyPlugin.GoblinMail)
 * @author 'Vexia (original GoblinDiplomacyPlugin.Dyes)
 */
class GoblinDiplomacyPlugin : InteractionListener {

    companion object {
        private const val GOBLIN_MAIL = Items.GOBLIN_MAIL_288
        private val CRATES = intArrayOf(Scenery.CRATE_16561, Scenery.CRATE_16560, Scenery.CRATE_16559)
    }

    override fun defineListeners() {
        for (crateId in CRATES) {
            on(crateId, IntType.SCENERY, "search") { player, _ ->
                if (player.getAttribute("crate:$crateId", 0) <= ticks) {
                    setAttribute(player, "crate:$crateId", ticks + 500)
                    addItemOrDrop(player, GOBLIN_MAIL)
                    sendItemDialogue(player, GOBLIN_MAIL, "You find some goblin armour.")
                } else {
                    sendMessage(player, "You search the crate but find nothing.")
                }
                return@on true
            }
        }
    }
}
