package content.global.skill.fletching.stringing

import content.region.kandarin.west_ardougne.diary.ArdougneAchievementDiary
import core.api.*
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.world.map.zone.ZoneBorders
import core.game.world.update.flag.context.Animation
import kotlin.math.min
import shared.consts.*

/**
 * @author Ceikry (original StringItemScript)
 */
class StringingListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles attaching a string to an unstrung bow.
         */

        onUseWith(IntType.ITEM, STRING_IDS, *UNF_BOW_IDS) { player, used, with ->
            if (!clockReady(player, Clocks.SKILLING)) {
                return@onUseWith true
            }

            val enum =
                Strings.product[with.id]
                    ?: return@onUseWith false

            if (enum.string != used.id) {
                sendMessage(player, "That's not the right kind of string for this.")
                return@onUseWith true
            }

            sendSkillDialogue(player) {
                withItems(enum.bowId)

                create { _, amount ->

                    if (amount <= 0) {
                        return@create
                    }

                    var remaining = amount

                    queueScript(player, 0, QueueStrength.WEAK) {
                        if (remaining <= 0) {
                            return@queueScript stopExecuting(player)
                        }
                        if (getStatLevel(player, Skills.FLETCHING) < enum.level) {
                            sendDialogue(player, "You need a Fletching level of ${enum.level} to string this bow.")
                            return@queueScript stopExecuting(player)
                        }

                        if (!inInventory(player, enum.unfinished, 1)) {
                            sendDialogue(player, "You have run out of bows to string.")
                            return@queueScript stopExecuting(player)
                        }

                        if (!inInventory(player, enum.string, 1)) {
                            sendDialogue(
                                player,
                                "You seem to have run out of bow strings."
                            )
                            return@queueScript stopExecuting(player)
                        }

                        player.animate(Animation.create(enum.animation))
                        playAudio(player, Sounds.STRING_BOW_2606)

                        if (!removeItem(player, enum.unfinished)) {
                            return@queueScript stopExecuting(player)
                        }

                        if (!removeItem(player, enum.string)) {
                            return@queueScript stopExecuting(player)
                        }

                        val produced = addItem(player, enum.bowId)
                        if (produced && enum.bowId == Items.RUNE_CROSSBOW_9185) {
                            ArdougneAchievementDiary.makeRuneCrossbowFromScratch(player, enum.bowId)
                        }
                        rewardXP(player, Skills.FLETCHING, enum.xp)
                        sendMessage(player, "You add a string to the bow.")

                        /*
                         * Seers' Village diary.
                         */
                        if (
                            enum == Strings.MAGIC_SHORTBOW &&
                            (
                                    ZoneBorders(2721, 3489, 2724, 3493, 0).insideBorder(player) ||
                                            ZoneBorders(2727, 3487, 2730, 3490, 0).insideBorder(player)
                                    )
                        ) {
                            finishDiaryTask(player, DiaryType.SEERS_VILLAGE, 2, 2)

                        }

                        remaining--
                        return@queueScript delayClock(player, Clocks.SKILLING, 2, true)
                    }
                }

                calculateMaxAmount {
                    min(
                        amountInInventory(player, enum.unfinished),
                        amountInInventory(player, enum.string)
                    )
                }
            }

            return@onUseWith true
        }
    }
}
