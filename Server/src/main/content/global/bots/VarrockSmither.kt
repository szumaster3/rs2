package content.global.bots

import content.global.skill.smithing.SmithingTask
import content.global.skill.smithing.bar.BarItemProduct
import core.api.amountInInventory
import core.api.clockReady
import core.game.bots.Script
import core.game.bots.SkillingBotAssembler
import core.game.interaction.Clocks
import core.game.interaction.QueueStrength
import core.game.interaction.DestinationFlag
import core.game.interaction.MovementPulse
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.tools.RandomFunction
import shared.consts.Items

class VarrockSmither : Script() {
    var state = State.SMITHING
    override fun tick() {
        if (bot.scripts.hasTypeInQueue(QueueStrength.NORMAL) || !clockReady(bot, Clocks.SKILLING)) return

        when (state) {
            State.SMITHING -> {
                val amount = amountInInventory(bot, Items.STEEL_BAR_2353)
                if (amount == 0) {
                    state = State.BANKING
                    return
                }
                val anvil = scriptAPI.getNearestNode("anvil", true) ?: return
                bot.pulseManager.run(object : MovementPulse(bot, anvil, DestinationFlag.OBJECT) {
                    override fun pulse(): Boolean {
                        bot.faceLocation(anvil.location)
                        SmithingTask(bot, Item(Items.STEEL_ARROWTIPS_41), BarItemProduct.STEEL_ARROW_TIPS, amount).start()
                        state = State.WAITING
                        return true
                    }
                })
            }

            State.WAITING -> {
                state = if (amountInInventory(bot, Items.STEEL_BAR_2353) > 0) State.SMITHING else State.BANKING
            }

            State.BANKING -> {
                val bank = scriptAPI.getNearestNode("Bank booth", true) ?: return
                bot.pulseManager.run(object : MovementPulse(bot, bank, DestinationFlag.OBJECT) {
                    override fun pulse(): Boolean {
                        bot.faceLocation(bank.location)
                        bot.inventory.clear()
                        for (item in inventory) {
                            bot.inventory.add(item)
                        }
                        state = State.SMITHING
                        return true
                    }
                })
            }
        }
    }

    override fun newInstance(): Script {
        val script = VarrockSmither()
        script.bot = SkillingBotAssembler().produce(SkillingBotAssembler.Wealth.RICH, Location.create(3189, 3436, 0))
        return script
    }

    init {
        skills[Skills.SMITHING] = RandomFunction.random(BarItemProduct.STEEL_ARROW_TIPS.level, 99)
        inventory.add(Item(Items.HAMMER_2347))
        inventory.add(Item(Items.STEEL_BAR_2353,27))
    }

    enum class State {
        SMITHING,
        WAITING,
        BANKING
    }
}