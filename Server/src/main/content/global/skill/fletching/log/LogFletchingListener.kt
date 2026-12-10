package content.global.skill.fletching.log

import content.region.kandarin.west_ardougne.diary.ArdougneAchievementDiary
import core.api.*
import core.game.dialogue.SkillDialogueHandler
import core.game.dialogue.SkillDialogueHandler.SkillDialogue
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import core.tools.StringUtils
import shared.consts.*

/**
 * @author ceik (original CraftItemWithLogScript)
 */
class LogFletchingListener : InteractionListener {
    override fun defineListeners() {
        /*
         * Handles fletching logs using a knife.
         */

        onUseWith(IntType.ITEM, Items.KNIFE_946, *LogFletchingDefinition.FLETCH_LOGS) { player, used, with ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true

            val options = LogFletchingDefinition.getItems(with.id)
                ?: return@onUseWith true

            val dialogueType =
                when (options.size) {
                    1 -> SkillDialogue.ONE_OPTION
                    2 -> SkillDialogue.TWO_OPTION
                    3 -> SkillDialogue.THREE_OPTION
                    4 -> SkillDialogue.FOUR_OPTION
                    else -> SkillDialogue.ONE_OPTION
                }

            val handler =
                object : SkillDialogueHandler(player, dialogueType, *options) {
                    override fun create(amount: Int, index: Int) {
                        val entry =
                            LogFletchingDefinition.getEntries(with.id)?.get(index)
                                ?: return

                        if (amount <= 0) return

                        var remaining = amount

                        queueScript(player, 0, QueueStrength.WEAK) {
                            if (remaining <= 0) {
                                return@queueScript stopExecuting(player)
                            }

                            if (!inInventory(player, with.id, 1)) {
                                sendMessage(
                                    player,
                                    "You have run out of ${getItemName(with.id).lowercase()}."
                                )
                                return@queueScript stopExecuting(player)
                            }

                            if (
                                getStatLevel(
                                    player,
                                    Skills.FLETCHING
                                ) < entry.level
                            ) {
                                val name =
                                    getItemName(entry.id)
                                        .replace("(u)", "")
                                        .trim()

                                sendDialogue(player, "You need a Fletching level of ${entry.level} to make " +
                                            (if (StringUtils.isPlusN(name)) "an " else "a ") +
                                            "$name.")

                                return@queueScript stopExecuting(player)
                            }

                            /*
                             * Composite ogre bow requires wolf bones.
                             */

                            if (entry.id == Items.UNSTRUNG_COMP_BOW_4825) {
                                if (!inInventory(player, Items.WOLF_BONES_2859, 1)) {
                                    sendMessage(
                                        player,
                                        "You need wolf bones to craft this bow."
                                    )
                                    return@queueScript stopExecuting(player)
                                }
                            }

                            val anim =
                                if (with.id == Items.MAGIC_LOGS_1513) {
                                    Animation(Animations.HUMAN_MAGIC_FLETCHING_7211)
                                } else {
                                    Animation(Animations.HUMAN_FLETCHING_1248)
                                }

                            player.animate(anim)

                            /*
                             * Consume the logs.
                             */
                            if (!removeItem(player, with.id)) {
                                return@queueScript stopExecuting(player)
                            }

                            /*
                             * Composite ogre bow additionally consumes wolf bones.
                             */
                            if (entry.id == Items.UNSTRUNG_COMP_BOW_4825) {
                                if (!removeItem(player, Items.WOLF_BONES_2859)) {
                                    return@queueScript stopExecuting(player)
                                }
                            }

                            val product =
                                Item(entry.id, entry.amount)

                            when (entry.id) {

                                Items.ARROW_SHAFT_52 -> {
                                    sendMessage(
                                        player,
                                        "You carefully cut the logs into ${entry.amount} arrow shafts."
                                    )
                                }

                                Items.OGRE_ARROW_SHAFT_2864 -> {
                                    val amt = RandomFunction.random(2, 6)

                                    product.amount = amt

                                    sendMessage(
                                        player,
                                        "You carefully cut the logs into $amt arrow shafts."
                                    )
                                }

                                Items.UNSTRUNG_COMP_BOW_4825 -> {
                                    sendMessage(
                                        player,
                                        "You carefully craft a composite ogre bow."
                                    )
                                }

                                else -> {
                                    val name =
                                        getItemName(entry.id)
                                            .replace("(u)", "")
                                            .trim()

                                    sendMessage(
                                        player,
                                        "You carefully cut the logs into " +
                                                "${if (StringUtils.isPlusN(name)) "an" else "a"} $name."
                                    )
                                }
                            }

                            val produced = addItem(player, product.id, product.amount)
                            if (produced && product.id == Items.YEW_STOCK_9452) {
                                ArdougneAchievementDiary.makeRuneCrossbowFromScratch(player, product.id)
                            }
                            rewardXP(player, Skills.FLETCHING, entry.xp)

                            remaining--
                            return@queueScript delayClock(player, Clocks.SKILLING, 3, true)
                        }
                    }

                    override fun getAll(index: Int): Int {
                        return amountInInventory(player, with.id)
                    }
                }

            if (options.size == 1) {
                handler.create(handler.getAll(0), 0)
            } else {
                handler.open()
            }
            return@onUseWith true
        }
    }
}
