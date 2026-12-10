package content.global.skill.crafting.battlestaff

import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import shared.consts.Items
import shared.consts.Sounds
import kotlin.math.min

class BattlestaffCraftingListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles crafting the battlestaves.
         */

        onUseWith(IntType.ITEM, Battlestaff.ORB_ID, Battlestaff.BATTLESTAFF_ID) { player, used, with ->

            val product =
                Battlestaff.forId(used.id)
                    ?: return@onUseWith true

            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            if (!hasLevelDyn(player, Skills.CRAFTING, product.requiredLevel)) {
                sendMessage(player, "You need a Crafting level of ${product.requiredLevel} to make this.")
                return@onUseWith true
            }

            val maxAmount = min(
                amountInInventory(player, product.required),
                amountInInventory(player, Battlestaff.BATTLESTAFF_ID)
            )

            if (maxAmount <= 0) {
                sendMessage(player, "You don't have the required materials.")
                return@onUseWith true
            }

            if (maxAmount == 1) {
                if (
                    removeItem(player, product.required) &&
                    removeItem(player, Battlestaff.BATTLESTAFF_ID)
                ) {
                    playAudio(player, Sounds.ATTACH_ORB_2585)
                    addItem(player, product.productId, product.amount)
                    rewardXP(player, Skills.CRAFTING, product.experience)
                    handleBattlestaffDiary(player, product)
                    delayClock(player, Clocks.SKILLING, 1)
                }

                return@onUseWith true
            }

            sendSkillDialogue(player) {
                withItems(product.productId)

                create { _, amount ->
                    var remaining = amount

                    queueScript(player, 0, QueueStrength.WEAK) {
                        if (remaining <= 0) {
                            return@queueScript stopExecuting(player)
                        }

                        if (!clockReady(player, Clocks.SKILLING)) {
                            return@queueScript stopExecuting(player)
                        }

                        val available = min(
                            amountInInventory(player, product.required),
                            amountInInventory(
                                player,
                                Battlestaff.BATTLESTAFF_ID
                            )
                        )

                        if (available <= 0) {
                            sendMessage(
                                player,
                                "You have run out of battlestaves or orbs."
                            )
                            return@queueScript stopExecuting(player)
                        }

                        if (
                            removeItem(player, product.required) &&
                            removeItem(player, Battlestaff.BATTLESTAFF_ID)
                        ) {
                            playAudio(player, Sounds.ATTACH_ORB_2585)
                            addItem(player, product.productId, product.amount)
                            rewardXP(player, Skills.CRAFTING, product.experience)
                            handleBattlestaffDiary(player, product)
                            remaining--
                        }

                        return@queueScript delayClock(player, Clocks.SKILLING, 1, true)
                    }
                }

                calculateMaxAmount {
                    min(
                        amountInInventory(player, product.required),
                        amountInInventory(
                            player,
                            Battlestaff.BATTLESTAFF_ID
                        )
                    )
                }
            }

            return@onUseWith true
        }
    }

    private fun handleBattlestaffDiary(player: Player, product: Battlestaff) {
        if (product.productId == Items.AIR_BATTLESTAFF_1397) {
            finishDiaryTask(player, DiaryType.VARROCK, 2, 6)
        }
    }
}
