package content.global.bots

import content.global.skill.fletching.log.LogFletchingDefinition
import core.api.*
import core.game.bots.Script
import core.game.bots.SkillingBotAssembler
import core.game.interaction.Clocks
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items

class FletchingBankstander : Script(){
    var state = State.FLETCHING
    override fun tick() {
        val bank = scriptAPI.getNearestNode("Bank booth")
        bot.faceLocation(bank?.location)
        state = when(state){
            State.FLETCHING -> {
                bot.inventory.add(Item(Items.KNIFE_946))
                bot.inventory.add(Item(Items.LOGS_1511,27))
                val entry = LogFletchingDefinition.getEntries(Items.LOGS_1511)?.firstOrNull { it.id == Items.ARROW_SHAFT_52 }
                if (entry != null) {
                    var remaining = 27
                    queueScript(bot, 0, QueueStrength.WEAK) {
                        if (remaining <= 0 || !hasLevelDyn(bot, Skills.FLETCHING, entry.level) || !removeItem(bot, Items.LOGS_1511)) {
                            return@queueScript stopExecuting(bot)
                        }
                        animate(bot, 1248)
                        addItem(bot, entry.id, entry.amount)
                        rewardXP(bot, Skills.FLETCHING, entry.xp)
                        remaining--
                        return@queueScript delayClock(bot, Clocks.SKILLING, 3, true)
                    }
                }
                State.BANKING
            }

            State.BANKING -> {
                bot.inventory.clear()
                State.FLETCHING
            }
        }
    }

    init {
        skills[Skills.FLETCHING] = 99
    }

    override fun newInstance(): Script {
        val script = FletchingBankstander()
        script.bot = SkillingBotAssembler().produce(SkillingBotAssembler.Wealth.AVERAGE,bot.startLocation)
        return script
    }

    enum class State {
        FLETCHING,
        BANKING
    }
}