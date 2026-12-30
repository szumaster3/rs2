package content.region.morytania.mort_myre.plugin

import content.data.Quests

import content.region.morytania.mort_myre.quest.nature_spirit.plugin.NSUtils.castBloom
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items

/**
 * @author Splinter
 */
class SilverSicklePlugin : InteractionListener {

    private val sickleIDs = intArrayOf(Items.SILVER_SICKLE_B_2963, Items.ENCHANTED_SICKLE_EMERALD_B_13156, Items.SILVER_SICKLE_EMERALD_B_13155)

    override fun defineListeners() {
        on(sickleIDs, IntType.ITEM, "operate", "cast bloom") { player, node ->
            val questStage = getQuestStage(player, Quests.NATURE_SPIRIT.questName)
            if (questStage < 75) {
                sendDialogue(player, "You need to start the Nature Spirit to use this.")
                return@on true
            }

            if (!inBorders(player, getRegionBorders(13620)) && !inBorders(player, getRegionBorders(13621))) {
                sendMessage(player, "You can only cast the spell in the Mort Myre Swamp.")
                return@on true
            }

            if (inEquipment(player, Items.ENCHANTED_SICKLE_EMERALD_B_13156)) {
                return@on true
            }

            if (node.name.contains("emerald", ignoreCase = true)) {
                animate(player, Animations.DRUIDICSPIRIT_HUMAN_BLOOM_EMERALD_SICKLE_9021)
            } else {
                animate(player, Animations.DRUIDICSPIRIT_HUMAN_BLOOM_1100)
            }

            castBloom(player)
            return@on true
        }

        onEquip(Items.ENCHANTED_SICKLE_EMERALD_B_13156) { _, _ ->
            // emerald upsets the balance of the sickle.
            return@onEquip false
        }

        onUseWith(IntType.ITEM, Items.EMERALD_1605, Items.SILVER_SICKLE_B_2963) { player, used, with ->
            val itemSlot = with.asItem().slot

            if (!inInventory(player, Items.CHISEL_1755)) {
                sendMessage(player, "You'll need a chisel to work these items into something useful.")
                return@onUseWith true
            }

            val sickle = with.asItem()
            if (!inInventory(player, sickle, itemSlot)) return@onUseWith true
            val success = inventoryTransaction(player) {
                removeFromSlot(used.asItem())
                replaceItem(sickle, Item(Items.SILVER_SICKLE_EMERALD_B_13155))
            }
            if (!success) return@onUseWith true

            player.dialogueInterpreter.sendItemMessage(
                Items.SILVER_SICKLE_EMERALD_B_13155,
                "You carefully and skilfully construct an emerald-",
                "adorned blessed silver sickle .",
            )

            rewardXP(player, Skills.CRAFTING, 20.0)

            return@onUseWith true
        }

        /*
         * Handles make a Ivandis flail.
         */

        onUseWith(IntType.ITEM, Items.ENCHANTED_SICKLE_EMERALD_B_13156, Items.SILVTHRIL_CHAIN_13154) { player, used, with ->

            if (!inInventory(player, Items.CHISEL_1755)) {
                sendMessage(player, "You'll need a chisel to work these items into something useful.")
                return@onUseWith true
            }

            if (!hasRequirement(player, Quests.LEGACY_OF_SEERGAZE.questName)) {
                return@onUseWith true
            }

            val rods = intArrayOf(
                Items.ROD_OF_IVANDIS_10_7639,
                Items.ROD_OF_IVANDIS_9_7640,
                Items.ROD_OF_IVANDIS_8_7641,
                Items.ROD_OF_IVANDIS_7_7642,
                Items.ROD_OF_IVANDIS_6_7643,
                Items.ROD_OF_IVANDIS_5_7644,
                Items.ROD_OF_IVANDIS_4_7645,
                Items.ROD_OF_IVANDIS_3_7646,
                Items.ROD_OF_IVANDIS_2_7647,
                Items.ROD_OF_IVANDIS_1_7648
            )

            val rod = rods.firstOrNull { inInventory(player, it) }
            if (rod == null) {
                sendMessage(player, "You'll need a rod to work these items into something useful.")
                return@onUseWith true
            }

            val parts = arrayOf(Item(used.id), Item(with.id), Item(rod))
            if (!player.inventory.containsItems(*parts) || !player.inventory.remove(*parts)) return@onUseWith true

            // TODO: correct animation.

            animate(player, Animations.HUMAN_PICKUPFLOOR_827)
            addItemOrDrop(player, Items.IVANDIS_FLAIL_30_13117)

            player.dialogueInterpreter.sendItemMessage(
                Items.IVANDIS_FLAIL_30_13117,
                "You construct a wonderfully attractive Ivandis Flail."
            )

            rewardXP(player, Skills.CRAFTING, 20.0)

            return@onUseWith true
        }
    }
}
