package content.global.skill.fletching.limb

import content.region.kandarin.west_ardougne.diary.ArdougneAchievementDiary
import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import core.game.world.update.flag.context.Animation
import kotlin.math.min
import shared.consts.*

/**
 * @author Ceikry (original LimbingScript)
 */
class LimbListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles attaching a crossbow limb to a stock to create an unstrung crossbow.
         */

        onUseWith(IntType.ITEM, LIMB_IDS, *STOCK_IDS) { player, used, with ->

            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            val limbEnum =
                Limb.product[with.id]
                    ?: return@onUseWith true

            if (limbEnum.limb != used.id) {
                sendMessage(player, "That's not the right limb to attach to that stock.")
                return@onUseWith true
            }

            sendSkillDialogue(player) {
                withItems(limbEnum.cbowId)

                create { _, amount ->

                    if (amount <= 0) return@create

                    var remaining = amount

                    queueScript(player, 0, QueueStrength.WEAK) {
                        if (remaining <= 0) {
                            return@queueScript stopExecuting(player)
                        }

                        if (getStatLevel(player, Skills.FLETCHING) < limbEnum.level) {
                            sendDialogue(player, "You need a Fletching level of ${limbEnum.level} to attach these limbs.")
                            return@queueScript stopExecuting(player)
                        }

                        if (!inInventory(player, limbEnum.limb, 1)) {
                            sendMessage(player, "You have run out of ${getItemName(limbEnum.limb).lowercase()}.")
                            return@queueScript stopExecuting(player)
                        }

                        if (!inInventory(player, limbEnum.stock, 1)) {
                            sendMessage(player, "You have run out of ${getItemName(limbEnum.stock).lowercase()}.")
                            return@queueScript stopExecuting(player)
                        }

                        playAudio(player, Sounds.STRING_CROSSBOW_2924)
                        player.animate(Animation.create(limbEnum.animation))

                        if (!removeItem(player, limbEnum.limb)) {
                            return@queueScript stopExecuting(player)
                        }

                        if (!removeItem(player, limbEnum.stock)) {
                            return@queueScript stopExecuting(player)
                        }

                        val produced = addItem(player, limbEnum.cbowId)
                        if (produced && limbEnum.cbowId == Items.RUNITE_CBOW_U_9465) {
                            ArdougneAchievementDiary.makeRuneCrossbowFromScratch(player, limbEnum.cbowId)
                        }
                        rewardXP(player, Skills.FLETCHING, limbEnum.xp)
                        sendMessage(player, "You attach the metal limbs to the stock.")

                        remaining--

                        return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
                    }
                }

                calculateMaxAmount {
                    min(
                        amountInInventory(player, limbEnum.limb),
                        amountInInventory(player, limbEnum.stock)
                    )
                }
            }

            return@onUseWith true
        }
    }
}
