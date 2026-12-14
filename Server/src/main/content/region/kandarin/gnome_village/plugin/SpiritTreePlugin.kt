package content.region.kandarin.gnome_village.plugin

import content.region.kandarin.gnome_village.dialogue.SpiritTreeDialogue
import core.api.getUsedOption
import core.api.openDialogue
import core.api.sendDialogue
import core.game.interaction.IntType
import core.game.interaction.InteractionListener

/**
 * Handles Gnome Spirit Tree transportation system.
 */
class SpiritTreePlugin : InteractionListener {

    override fun defineListeners() {
        on(SpiritTreeNetwork.interactionIds, IntType.SCENERY, "talk-to", "teleport") { player, node ->
            val tree = node.asScenery()
            val source = SpiritTreeNetwork.source(tree)
            if (source == null) {
                sendDialogue(player, "The spirit tree cannot take you anywhere at the moment.")
                return@on true
            }
            if (!SpiritTreeNetwork.canDepart(player, source)) {
                sendDialogue(player, "The spirit tree does not feel like talking.")
                return@on true
            }
            val showIntro = getUsedOption(player) == "talk-to"
            openDialogue(player, SpiritTreeDialogue(tree, source, showIntro))
            return@on true
        }
    }
}
