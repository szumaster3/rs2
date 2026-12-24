package content.global.skill.smithing

import content.data.Quests

import content.global.skill.smithing.bar.BarItem
import content.global.skill.smithing.bar.BarType
import content.global.skill.smithing.bar.BarItemProduct
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.*

/**
 * @author 'Vexia
 */
class SmithingPlugin : InteractionListener {

    companion object {

        private val ANVIL = intArrayOf(
            Scenery.ANVIL_2782,
            Scenery.ANVIL_2783,
            Scenery.ANVIL_4306,
            Scenery.ANVIL_6150,
            Scenery.ANVIL_17073,
            Scenery.ANVIL_22725,
            Scenery.LATHE_26817,
            Scenery.ANVIL_26822,
            Scenery.ANVIL_37622,
            Scenery.ANVIL_43048
        )

        private val BARS = intArrayOf(
            Items.BRONZE_BAR_2349,
            Items.IRON_BAR_2351,
            Items.STEEL_BAR_2353,
            Items.MITHRIL_BAR_2359,
            Items.ADAMANTITE_BAR_2361,
            Items.RUNITE_BAR_2363,
            Items.BLURITE_BAR_9467
        )

        private val DRAGON = intArrayOf(
            Items.SHIELD_LEFT_HALF_2366,
            Items.SHIELD_RIGHT_HALF_2368
        )

        private val DRACONIC = intArrayOf(
            Items.DRACONIC_VISAGE_11286,
            Items.ANTI_DRAGON_SHIELD_1540
        )

        private val GODSWORD = intArrayOf(
            Items.GODSWORD_SHARDS_11692,
            Items.GODSWORD_SHARD_1_11710,
            Items.GODSWORD_SHARDS_11688,
            Items.GODSWORD_SHARD_2_11712,
            Items.GODSWORD_SHARDS_11686,
            Items.GODSWORD_SHARD_3_11714
        )

        private val HILT = intArrayOf(
            Items.BANDOS_HILT_11704,
            Items.ARMADYL_HILT_11702,
            Items.ZAMORAK_HILT_11708,
            Items.SARADOMIN_HILT_11706
        )

        /**
         * Build smithing interface components.
         */
        fun buildComponents(player: Player, item: Item) {

            val type = BarType.getBarTypeForId(item.id)
                ?: return

            val interfaceId = Components.SMITHING_NEW_300
            openInterface(player, interfaceId)
            if (player.interfaceManager.opened?.id != interfaceId) return
            setAttribute(player, "smith-type", type)

            val isBlurite = type == BarType.BLURITE
            val bars = BarItemProduct.getBars(type)
            val visibleRows = bars.map { it.smithingType.child - 1 }.toSet()

            sendInterfaceConfig(player, interfaceId, 15, isBlurite)
            sendInterfaceConfig(player, interfaceId, 16, isBlurite)
            sendInterfaceConfig(player, interfaceId, 249, !isBlurite)
            SmithingType.values().map { it.child - 1 }.distinct().forEach { row ->
                sendInterfaceConfig(player, interfaceId, row, row !in visibleRows)
            }

            for (bar in bars) {
                val smithingType = bar.smithingType
                val hasLevel = player.getSkills().getLevel(Skills.SMITHING) >= bar.level
                val hasItems = player.inventory.contains(bar.barType.barType, smithingType.required)
                val name = smithingType.displayText
                val color = if (hasLevel) "<col=FFFFFF>" else ""
                val reqColor = if (hasItems) "<col=2DE120>" else ""
                val suffix = if (smithingType.required > 1) "s" else ""

                sendString(player, color + name, interfaceId, smithingType.displayName)
                sendString(player, reqColor + smithingType.required + " Bar" + suffix, interfaceId, smithingType.displayName + 1)
                sendItemOnInterface(player, interfaceId, smithingType.child, bar.product, smithingType.productAmount)
            }

            sendString(player, type.barName, interfaceId, 14)
        }
    }

    override fun defineListeners() {

        /*
         * Handles creating dragon square shield.
         */

        onUseWith(IntType.SCENERY, DRAGON, *ANVIL) { player, _, _ ->
            if (getDynLevel(player, Skills.SMITHING) < 60) {
                sendDialogue(player, "You need to have a Smithing level of at least 60 to do this.")
                return@onUseWith false
            }
            if (!inInventory(player, Items.HAMMER_2347, 1)) {
                sendDialogue(player, "You need a hammer to work the metal with.")
                return@onUseWith false
            }

            sendPlainDialogue(
                player,
                false,
                "You set to work trying to fix the ancient shield. It's seen some",
                "heavy reward and needs some serious work doing to it.",
            )

            addDialogueAction(player) { _, _ ->
                closeDialogue(player)
                player.dialogueInterpreter.open(82127843, 1)
                return@addDialogueAction
            }

            return@onUseWith true
        }

        /*
         * Handles creating draconic visage shield.
         */

        onUseWith(IntType.SCENERY, DRACONIC, *ANVIL) { player, _, _ ->
            if (!inInventory(player, Items.ANTI_DRAGON_SHIELD_1540)) {
                sendDialogue(player, "You need to have an anti-dragon-shield to attach the visage onto.")
                return@onUseWith false
            }
            if (!inInventory(player, Items.DRACONIC_VISAGE_11286)) {
                sendDialogue(player, "You need to have a draconic visage so it can be attached on a shield.")
                return@onUseWith false
            }
            if (getDynLevel(player, Skills.SMITHING) < 90) {
                sendDialogue(player, "You need to have a Smithing level of at least 90 to do this.")
                return@onUseWith false
            }
            if (!inInventory(player, Items.HAMMER_2347, 1)) {
                sendDialogue(player, "You need a hammer to work the metal with.")
                return@onUseWith false
            }
            sendPlainDialogue(
                player,
                false,
                "You set to work trying to fix the ancient shield. It's seen some",
                "heavy reward and needs some serious work doing to it.",
            )

            addDialogueAction(player) { _, _ ->
                closeDialogue(player)
                player.dialogueInterpreter.open(82127843, 2)
                return@addDialogueAction
            }

            return@onUseWith true
        }

        /*
         * Handles fuse godsword shards at an anvil to get godsword blade.
         */

        onUseWith(IntType.SCENERY, GODSWORD, *ANVIL) { player, used, _ ->
            if (!inInventory(player, Items.HAMMER_2347, 1)) {
                sendDialogue(player, "You need a hammer to work the metal with.")
                return@onUseWith false
            }
            if (getDynLevel(player, Skills.SMITHING) < 80) {
                sendDialogue(player, "You need to have a Smithing level of at least 80 to do this.")
                return@onUseWith false
            }
            player.dialogueInterpreter.open(62362, used.id)
            return@onUseWith true
        }

        onUseWith(IntType.ITEM, HILT, *GODSWORD) { player, _, _ ->
            sendMessage(player, "The hilt of the godsword can only be connected to a completely reforged blade.")
            return@onUseWith true
        }

        onUseWith(IntType.ITEM, GODSWORD, *GODSWORD) { player, _, _ ->
            sendMessage(player, "Those pieces of the godsword can't be joined together like that - try forging them.")
            return@onUseWith true
        }

        /*
         * Handles using the bars on anvil.
         */

        onUseWith(IntType.SCENERY, BARS, *ANVIL) { player, used, with ->
            if (!inInventory(player, Items.HAMMER_2347, 1)) {
                sendDialogue(player, "You need a hammer to work the metal with.")
                return@onUseWith false
            }
            if (!isQuestComplete(player, Quests.DORICS_QUEST.questName) && with.asScenery().id == Scenery.ANVIL_2782) {
                sendDialogue(player, "Property of Doric the Dwarf.")
                return@onUseWith false
            }
            if (!isQuestComplete(player, Quests.THE_KNIGHTS_SWORD.questName) && used.id == Items.BLURITE_BAR_9467) {
                sendDialogue(player, "You need complete the Knights' Sword to work the metal with.")
                return@onUseWith false
            }

            val barItem = BarItem.forId(used.asItem().id)
            var item = used.asItem()

            if (used.asItem().id == Items.HAMMER_2347) {
                for (i in player.inventory.toArray()) {
                    if (i == null) {
                        continue
                    }
                    val barItem = BarItem.forId(i.id)
                    if (barItem != null) {
                        item = i
                        break
                    }
                }
            }
            if (barItem == null) {
                return@onUseWith false
            }
            if (getStatLevel(player, Skills.SMITHING) < barItem.level) {
                sendDialogue(player, "You need a Smithing level of at least " + barItem.level + " to work " + getItemName(barItem.product.id).lowercase() + "s.")
                return@onUseWith false
            }

            buildComponents(player, item!!)
            return@onUseWith true
        }
    }
}
