package content.global.skill.hunter

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Scenery

/**
 * @author Vexia (original ImpJarCreatePlugin)
 */
class ImplingJarCreationPlugin : InteractionListener {

    companion object {
        private const val OIL = 281
        private const val REPELLENT = 282
        private val FLOWERS = (Items.FLOWERS_2460..Items.FLOWERS_2477 step 2).toList().toIntArray()
        private val LANTERNS = intArrayOf(Items.OIL_LAMP_4525, Items.OIL_LANTERN_4535, Items.BULLSEYE_LANTERN_4546, Items.SAPPHIRE_LANTERN_4700)
    }

    override fun defineListeners() {

        onUseWith(
            IntType.SCENERY,
            LANTERNS + Items.SWAMP_TAR_1939 + Items.IMP_REPELLENT_11262 + Items.BUTTERFLY_JAR_10012,
            Scenery.LAMP_OIL_STILL_5909, 5910
        ) { player, used, _ ->
            fillOilStill(player, used.asItem())
            return@onUseWith true
        }

        onUseWith(IntType.ITEM, Items.ANCHOVY_PASTE_11266, Items.SIEVE_6097) { player, _, _ ->
            makeOil(player)
            return@onUseWith true
        }

        onUseWith(IntType.ITEM, Items.ANCHOVY_OIL_11264, *FLOWERS) { player, oil, flower ->
            makeRepellent(player, oil.asItem(), flower.asItem())
            return@onUseWith true
        }
    }

    private fun fillOilStill(player: Player, used: Item) {
        if (player.inventory[used.slot] !== used) return
        val hasOil = getVarbit(player, OIL) != 0
        val hasRepellent = getVarbit(player, REPELLENT) != 0
        when (used.id) {
            Items.IMP_REPELLENT_11262, Items.SWAMP_TAR_1939 -> {
                if (hasOil || hasRepellent) {
                    sendMessage(player, "There is already " + (if (hasOil) "lamp oil" else "imp repellent") + " in the still.")
                    return
                }
                if (used.id == Items.IMP_REPELLENT_11262) {
                    if (!inventoryTransaction(player) { replaceItem(used, Item(Items.VIAL_229)) }) return
                    setVarbit(player, REPELLENT, 1, true)
                    sendMessage(player, "You refine some imp repellent.")
                } else {
                    if (!inventoryTransaction(player) { removeFromSlot(used) }) return
                    setVarbit(player, OIL, 1, true)
                    sendMessage(player, "You refine some swamp tar into lamp oil.")
                }
                return
            }
            Items.BUTTERFLY_JAR_10012 -> {
                if (!hasRepellent) {
                    sendMessage(player, "There is no refined imp repellent in the still.")
                    return
                }
                if (!inventoryTransaction(player) { replaceItem(used, Item(Items.IMPLING_JAR_11260)) }) return
                setVarbit(player, REPELLENT, 0, true)
                sendMessage(player, "You turn the butterfly jar into an impling jar.")
                return
            }
        }

        if (!hasOil) {
            sendMessage(player, "There is no oil in the still.")
            return
        }

        val filled = when (used.id) {
            Items.OIL_LAMP_4525         -> Items.OIL_LAMP_4522
            Items.OIL_LANTERN_4535      -> Items.OIL_LANTERN_4537
            Items.BULLSEYE_LANTERN_4546 -> Items.BULLSEYE_LANTERN_4548
            Items.SAPPHIRE_LANTERN_4700 -> Items.SAPPHIRE_LANTERN_4701
            else -> null
        }

        if (filled != null) {
            player.inventory.replace(Item(filled), used.slot)
            setVarbit(player, OIL, 0, true)
            sendMessage(player, "You fill the item with oil.")
        }
    }

    private fun makeRepellent(player: Player, oil: Item, flower: Item) {
        val mixed = inventoryTransaction(player) {
            removeFromSlot(flower) && replaceItem(oil, Item(Items.IMP_REPELLENT_11262))
        }
        if (mixed) {
            sendMessage(player, "You mix the flower petals with the anchovy oil to make a strange-smelling concoction.")
        }
    }

    private fun makeOil(player: Player) {
        if (!inInventory(player, Items.VIAL_229)) {
            sendMessage(player, "You need an empty vial to put your anchovy oil into.")
            return
        }
        if (!inInventory(player, Items.ANCHOVY_PASTE_11266, 8)) {
            sendMessage(player, "You need 8 anchovy pastes to make anchovy oil.")
            return
        }

        inventoryTransaction(player) {
            removeItem(Items.ANCHOVY_PASTE_11266, 8) && removeItem(Items.VIAL_229) && addItem(Items.ANCHOVY_OIL_11264)
        }
    }
}
