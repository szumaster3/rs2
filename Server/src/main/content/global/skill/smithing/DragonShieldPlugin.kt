package content.global.skill.smithing

import content.global.skill.smithing.SmithingPlugin.Companion.ANVIL
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Items

class DragonShieldPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles trying to combine the dragon sq shield halves directly in the inventory.
         */

        onUseWith(IntType.ITEM, DRAGON[0], DRAGON[1]) { player, _, _ ->
            sendMessage(player,   "You cannot combine these halves by hand - try using them on an anvil.")
            return@onUseWith true
        }

        /*
         * Handles creating dragon square shield.
         */

        onUseWith(IntType.SCENERY, DRAGON, *ANVIL) { player, _, _ ->
            if (!hasLevelDyn(player, Skills.SMITHING, 60)) {
                sendDialogue(player, "You need to have a Smithing level of at least 60 to do this.")
                return@onUseWith true
            }

            if (!inInventory(player, Items.HAMMER_2347)) {
                sendDialogue(player, "You need a hammer to work the metal with.")
                return@onUseWith true
            }

            if (!allInInventory(player, *DRAGON)) {
                sendDialogue(player, "You need the other half of the shield.")
                return@onUseWith true
            }

            sendDialogueLines(
                player,
                "You set to work trying to fix the ancient shield. It's seen some",
                "heavy action and needs some serious work doing to it."
            )

            smithShield(
                player,
                DRAGON,
                Items.DRAGON_SQ_SHIELD_1187,
                60,
                75.0,
                "Even for an experienced armourer it is not an easy task, but",
                "eventually it is ready. You have restored the dragon square shield to",
                "its former glory."
            )

            return@onUseWith true
        }

        /*
         * Handles creating dragonfire shield.
         */

        onUseWith(IntType.SCENERY, DRACONIC, *ANVIL) { player, _, _ ->
            if (!inInventory(player, Items.ANTI_DRAGON_SHIELD_1540)) {
                sendDialogue(player, "You need to have an anti-dragon-shield to attach the visage onto.")
                return@onUseWith true
            }

            if (!inInventory(player, Items.DRACONIC_VISAGE_11286)) {
                sendDialogue(player, "You need to have a draconic visage so it can be attached on a shield.")
                return@onUseWith true
            }

            if (!hasLevelDyn(player, Skills.SMITHING, 90)) {
                sendDialogue(player, "You need to have a Smithing level of at least 90 to do this.")
                return@onUseWith true
            }

            if (!inInventory(player, Items.HAMMER_2347)) {
                sendDialogue(player, "You need a hammer to work the metal with.")
                return@onUseWith true
            }

            sendDialogueLines(
                player,
                "You set to work, trying to attach the ancient draconic",
                "visage to your anti-dragonbreath shield. It's not easy to",
                "work with the ancient artifact and it takes all of your",
                "skills as a master smith."
            )

            smithShield(
                player,
                DRACONIC,
                Items.DRAGONFIRE_SHIELD_11284,
                90,
                2000.0,
                "Even for an experienced armourer it is not an easy task, but",
                "eventually it is ready. You have crafted the",
                "draconic visage and anti-dragonbreath shield into a",
                "dragonfire shield."
            )

            return@onUseWith true
        }
    }

    private fun smithShield(
        player: Player,
        materials: IntArray,
        product: Int,
        level: Int,
        experience: Double,
        vararg completion: String
    ) {
        val startLocation = player.location

        fun canSmith(): Boolean {
            return player.location == startLocation &&
                    hasLevelDyn(player, Skills.SMITHING, level) &&
                    inInventory(player, Items.HAMMER_2347) &&
                    allInInventory(player, *materials)
        }

        addDialogueAction(player) { _, _ ->
            closeDialogue(player)

            if (!canSmith()) return@addDialogueAction

            queueScript(player, 0, QueueStrength.WEAK) { stage ->
                if (!canSmith()) {
                    return@queueScript stopExecuting(player)
                }

                when (stage) {
                    0, 1 -> {
                        animate(player, Animations.HUMAN_SMITHING_898)
                        return@queueScript delayScript(player, 4)
                    }

                    2 -> {
                        sendDialogueLines(player, *completion)
                        addDialogueAction(player) finish@{ _, _ ->
                            closeDialogue(player)

                            if (!canSmith()) return@finish

                            val crafted = inventoryTransaction(player) {
                                materials.all { removeItem(it) } &&
                                        addItem(product)
                            }

                            if (crafted) {
                                rewardXP(player, Skills.SMITHING, experience)
                            }
                        }
                    }
                }

                return@queueScript stopExecuting(player)
            }
        }
    }

    private companion object {
        private val DRAGON = intArrayOf(
            Items.SHIELD_LEFT_HALF_2366,
            Items.SHIELD_RIGHT_HALF_2368
        )

        private val DRACONIC = intArrayOf(
            Items.ANTI_DRAGON_SHIELD_1540,
            Items.DRACONIC_VISAGE_11286
        )
    }
}