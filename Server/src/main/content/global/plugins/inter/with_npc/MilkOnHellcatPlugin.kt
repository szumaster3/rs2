package content.global.plugins.inter.with_npc

import content.global.skill.summoning.pets.Pet
import content.global.skill.summoning.pets.Pets
import core.api.animate
import core.api.isInInventorySlot
import core.api.replaceSlot
import core.api.sendChat
import core.api.sendMessage
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs

class MilkOnHellcatPlugin : InteractionListener {

    private val HELL_CATS = intArrayOf(
        NPCs.KITTENPET_HELL_3505,
        NPCs.HELLCAT_3504,
        NPCs.OVERGROWNCAT_HELL_3503,
        NPCs.LAZYCAT_HELL_3506,
        NPCs.WILY_HELLCAT_3507
    )
    private val MILK = Items.BUCKET_OF_MILK_1927
    private val FEED_ANIMATION = Animations.HUMAN_PICKUPFLOOR_827

    override fun defineListeners() {

        onUseWith(IntType.NPC, MILK, *HELL_CATS) { player, used, with ->
            val pet = with as? Pet ?: return@onUseWith true
            if (pet !== player.familiarManager.familiar || pet.owner !== player || !pet.isActive) return@onUseWith true
            val milk = used.asItem()
            if (!isInInventorySlot(player, milk)) return@onUseWith true

            val key = "hellcat:original:${pet.details.individual}"
            val original = Pets.forId(player.getAttribute(key, -1))
            if (original == null || original == Pets.HELLCAT || !original.isKitten(original.babyItemId)) {
                sendMessage(player, "The cat doesn't want that.")
                return@onUseWith true
            }
            val catId = when (pet.itemId) {
                Pets.HELLCAT.babyItemId -> original.babyItemId
                Pets.HELLCAT.grownItemId -> original.grownItemId
                Pets.HELLCAT.overgrownItemId -> original.overgrownItemId
                else -> return@onUseWith true
            }

            animate(player, FEED_ANIMATION)
            sendChat(pet, "Meeow!")
            player.familiarManager.morphPet(Item(catId), false, pet.location)
            if ((player.familiarManager.familiar as? Pet)?.itemId == catId) {
                replaceSlot(player, milk.slot, Item(Items.BUCKET_1925))
                player.removeAttribute(key)
                player.setAttribute("/save:hellcat", false)
                sendMessage(player, "Your hell-cat transforms into an ordinary cat.")
            }
            return@onUseWith true
        }
    }
}
