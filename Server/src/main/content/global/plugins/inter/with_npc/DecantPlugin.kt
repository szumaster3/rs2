package content.global.plugins.inter.with_npc

import content.data.consumables.Consumables
import content.global.skill.cooking.brewing.CalquatKegDecant
import core.api.Container
import core.api.addItem
import core.api.decantContainer
import core.api.playAudio
import core.api.removeItem
import core.api.replaceSlot
import core.api.sendMessage
import core.game.consumable.Potion
import core.game.dialogue.DialogueFile
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds

class DecantPlugin : InteractionListener {

    companion object {
        val potions = Consumables.potions.toIntArray()
        val decantableItems = potions + CalquatKegDecant.allKegIds

        /**
         * Combines inventory potions and calquat kegs into full containers where possible.
         * Returns whether at least one container could be consolidated.
         */
        fun decantInventory(player: Player): Boolean {
            val (potionRemove, potionAdd) = decantContainer(player.inventory)
            val (kegRemove, kegAdd) = CalquatKegDecant.decantCalquat(player.inventory)
            val remove = potionRemove + kegRemove
            val add = potionAdd + kegAdd
            val before = remove.groupingBy { it.id }.fold(0) { count, item -> count + item.amount }
            val after = add.groupingBy { it.id }.fold(0) { count, item -> count + item.amount }
            if (before == after) return false
            for (item in remove) if (!removeItem(player, item)) return false
            for (item in add) addItem(player, item.id, item.amount)
            return true
        }

    }

    override fun defineListeners() {
        on(IntType.NPC, "decant") { player, node ->
            if (node.id == NPCs.EXCHANGE_BOB_BARTER_6524) {
                return@on player.dialogueInterpreter.open(node.id, node.asNpc(), "decant")
            }
            decantInventory(player)

            player.dialogueInterpreter.open(DecantingDialogue(), node.asNpc())
            return@on true
        }

        onUseWith(IntType.ITEM, decantableItems, *decantableItems) { player, used, with ->
            if (used !is Item) return@onUseWith false
            if (with !is Item) return@onUseWith false
            if (used.slot == with.slot || player.inventory.get(used.slot)?.id != used.id ||
                player.inventory.get(with.slot)?.id != with.id) return@onUseWith false

            // Check if these are kegs - handle with CalquatDecant
            if (CalquatKegDecant.isKeg(used.id) || CalquatKegDecant.isKeg(with.id)) {
                return@onUseWith CalquatKegDecant.combineKegs(player, used, with)
            }

            // Otherwise handle as potions
            // Verify these are both the same potion types
            val potionUsed = Consumables.getConsumableById(used.id)?.consumable as? Potion ?: return@onUseWith false
            val potionWith = Consumables.getConsumableById(with.id)?.consumable as? Potion ?: return@onUseWith false

            if (potionUsed != potionWith) {
                return@onUseWith false
            }

            // Dosage math
            val usedDose = potionUsed.getDose(used)
            val withDose = potionWith.getDose(with)

            // Shouldn't be able to combine a 4 dose potion
            if (usedDose == 4 || withDose == 4) {
                return@onUseWith false
            }

            val totalDosage = usedDose + withDose
            val fullDoses = totalDosage / 4
            val leftoverDose = totalDosage % 4

            // Replace the targeted potion item with a (4) dose potion
            if (fullDoses != 0) {
                replaceSlot(player, with.slot, Item(potionWith.ids.first()), with, Container.INVENTORY)
            }

            // Replace the targeted potion item with the updated dosage amount
            if (leftoverDose != 0 && fullDoses == 0) {
                replaceSlot(
                    player,
                    with.slot,
                    Item(potionUsed.ids[potionUsed.ids.size - totalDosage]),
                    with,
                    Container.INVENTORY
                )

                // Replace the used with potion item with the updated dosage amount
            } else if (leftoverDose != 0) {
                replaceSlot(
                    player,
                    used.slot,
                    Item(potionUsed.ids[potionUsed.ids.size - leftoverDose]),
                    used,
                    Container.INVENTORY
                )
            }

            // Replace the used with potion item with an empty vial
            if (leftoverDose == 0 || fullDoses == 0) {
                replaceSlot(player, used.slot, Item(Items.VIAL_229), used, Container.INVENTORY)
            }

            // Send message/Play sound
            val amountString = when {
                totalDosage >= 4 -> "four"
                totalDosage == 3 -> "three"
                else -> "two"
            }

            sendMessage(player, "You have combined the liquid into $amountString doses.")
            playAudio(player, Sounds.LIQUID_2401)

            return@onUseWith true
        }

        // Decant keg into beer glass
        onUseWith(IntType.ITEM, Items.BEER_GLASS_1919, *CalquatKegDecant.allKegIds) { player, used, with ->
            if (used !is Item || with !is Item) return@onUseWith false

            // Determine which is the glass and which is the keg
            val (glass, keg) = if (used.id == Items.BEER_GLASS_1919) {
                used to with
            } else {
                with to used
            }

            return@onUseWith CalquatKegDecant.pourIntoGlass(player, glass, keg)
        }

        // Barbarian decanting: use a 4-dose potion and an empty vial together to make two 2-dose potions
        onUseWith(IntType.ITEM, potions, Items.VIAL_229) { player, used, with ->
            // Check if player has started barbarian herblore training
            if (!player.savedData.activityData.barbarianHerblore) {
                return@onUseWith false
            }

            if (used !is Item) return@onUseWith false
            if (with !is Item) return@onUseWith false

            // Determine which item is the potion and which is the vial
            val (potionItem) = if (used.id == Items.VIAL_229) {
                Pair(with, used)
            } else {
                Pair(used, with)
            }

            // Check if the potion is 4 doses
            val potion = Consumables.getConsumableById(potionItem.id)?.consumable as? Potion ?: return@onUseWith false
            val dose = potion.getDose(potionItem)

            if (dose != 4) {
                return@onUseWith false
            }

            // Get the 2-dose version of this potion by index
            val twoDoseId = potion.ids[2]

            // Replace ingredients with products
            replaceSlot(player, with.slot, Item(twoDoseId))
            replaceSlot(player, used.slot, Item(twoDoseId))

            playAudio(player, Sounds.LIQUID_2401)
            sendMessage(player, "You split the potion between the two vials.")

            return@onUseWith true
        }
    }

    internal class DecantingDialogue : DialogueFile() {
        override fun handle(componentID: Int, buttonID: Int) {
            when (stage++) {
                0 -> npc("There you go!")
                1 -> player("Thanks!").also { stage = END_DIALOGUE }
            }
        }
    }
}