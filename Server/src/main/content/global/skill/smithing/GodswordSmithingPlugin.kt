package content.global.skill.smithing

import content.global.skill.smithing.SmithingPlugin.Companion.ANVIL
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import shared.consts.Animations
import shared.consts.Items

class GodswordSmithingPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles forging godsword shards at an anvil.
         */

        onUseWith(IntType.SCENERY, GODSWORD, *ANVIL) { player, used, _ ->
            if (!inInventory(player, Items.HAMMER_2347)) {
                sendDialogue(player, "You need a hammer to work the metal with.")
                return@onUseWith true
            }

            if (!hasLevelDyn(player, Skills.SMITHING, 80)) {
                sendDialogue(player, "You need to have a Smithing level of at least 80 to do this.")
                return@onUseWith true
            }

            val usedId = used.id

            sendDialogue(player, "You set to work, trying to fix the ancient sword.")

            addDialogueAction(player) { _, _ ->
                closeDialogue(player)

                if (!inInventory(player, Items.HAMMER_2347) ||
                    !hasLevelDyn(player, Skills.SMITHING, 80) ||
                    !inInventory(player, usedId)
                ) {
                    return@addDialogueAction
                }

                for ((pair, result) in COMBINATIONS) {
                    if (usedId !in pair) continue

                    val other = pair.first { it != usedId }
                    if (!inInventory(player, other)) continue

                    val crafted = inventoryTransaction(player) {
                        removeItem(usedId, 1) &&
                                removeItem(other, 1) &&
                                addItem(result, 1)
                    }

                    if (!crafted) return@addDialogueAction

                    lock(player, 5)
                    animate(player, Animations.HUMAN_SMITHING_898)
                    rewardXP(player, Skills.SMITHING, 100.0)

                    sendDialogueLines(
                        player,
                        "Even for an experienced smith it is not an easy task, but eventually",
                        "it is done."
                    )

                    return@addDialogueAction
                }

                sendMessage(player, "You didn't have all the required items.")
            }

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
    }

    private companion object {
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

        private val COMBINATIONS = mapOf(
            // Blades.
            setOf(Items.GODSWORD_SHARDS_11692, Items.GODSWORD_SHARD_1_11710) to Items.GODSWORD_BLADE_11690,
            setOf(Items.GODSWORD_SHARDS_11688, Items.GODSWORD_SHARD_2_11712) to Items.GODSWORD_BLADE_11690,
            setOf(Items.GODSWORD_SHARDS_11686, Items.GODSWORD_SHARD_3_11714) to Items.GODSWORD_BLADE_11690,

            // Shards.
            setOf(Items.GODSWORD_SHARD_1_11710, Items.GODSWORD_SHARD_2_11712) to Items.GODSWORD_SHARDS_11686,
            setOf(Items.GODSWORD_SHARD_1_11710, Items.GODSWORD_SHARD_3_11714) to Items.GODSWORD_SHARDS_11688,
            setOf(Items.GODSWORD_SHARD_2_11712, Items.GODSWORD_SHARD_3_11714) to Items.GODSWORD_SHARDS_11692
        )
    }
}