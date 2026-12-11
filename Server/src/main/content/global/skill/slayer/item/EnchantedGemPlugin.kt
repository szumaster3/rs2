package content.global.skill.slayer.item

import content.global.skill.slayer.SlayerManager
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items

class EnchantedGemPlugin : InteractionListener {

    override fun defineListeners() {
        /*
         * Handles interaction with enchanted gem.
         */

        on(Items.ENCHANTED_GEM_4155, IntType.ITEM, "activate") { player, _ ->
            val s = getSlayerMaster(player)
            if (!SlayerManager.getInstance(player).hasStarted())
                sendMessage(player, "You try to activate the gem...")
            else
                openDialogue(player, EnchantedGemDialogue(), s)

            return@on true
        }

        on(Items.ENCHANTED_GEM_4155, IntType.ITEM, "kills-left") { player, _ ->
            if (hasSlayerTask(player)) {
                sendMessage(
                    player,
                    "Slayer task: ${getSlayerTaskName(player)}. Kills left: ${getSlayerTaskKillsRemaining(player)}."
                )
            } else {
                sendMessage(player, "You don't have an active Slayer task.")
            }
            return@on true
        }
    }
}