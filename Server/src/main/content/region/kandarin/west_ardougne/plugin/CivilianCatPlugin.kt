package content.region.kandarin.west_ardougne.plugin

import content.region.kandarin.west_ardougne.dialogue.cats
import content.region.kandarin.west_ardougne.diary.plugin.ArdougneCloakPlugin
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import shared.consts.Items
import shared.consts.NPCs

class CivilianCatPlugin : InteractionListener {

    override fun defineListeners() {
        onUseWith(IntType.NPC, GROWN_CATS, *CIVILIANS) { player, used, _ ->
            val cat = used.asItem()
            if (!removeItem(player, cat)) return@onUseWith true
            player.familiarManager.removeDetails(cat.idHash)

            val amount = ArdougneCloakPlugin.catDeathRuneReward(player)
            addItemOrDrop(player, Items.DEATH_RUNE_560, amount)
            sendItemDialogue(
                player,
                Items.DEATH_RUNE_560,
                "You hand over the cat.<br>You are given $amount Death Runes."
            )
            return@onUseWith true
        }

        onUseWith(IntType.NPC, KITTENS, *CIVILIANS) { player, _, npc ->
            sendNPCDialogue(player, npc.id, "That kitten isn't big enough; come back when it's bigger.")
            return@onUseWith true
        }
    }

    companion object {
        /**
         * The civilians.
         */
        private val CIVILIANS = intArrayOf(NPCs.CIVILIAN_785, NPCs.CIVILIAN_786, NPCs.CIVILIAN_787)

        /**
         * The grown cats.
         */
        private val GROWN_CATS = cats

        /**
         * The kittens.
         */
        private val KITTENS = intArrayOf(
            Items.PET_KITTEN_1555, Items.PET_KITTEN_1556, Items.PET_KITTEN_1557,
            Items.PET_KITTEN_1558, Items.PET_KITTEN_1559, Items.PET_KITTEN_1560, Items.PET_KITTEN_14089
        )
    }
}
