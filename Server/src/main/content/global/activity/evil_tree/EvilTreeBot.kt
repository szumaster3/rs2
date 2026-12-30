package content.global.activity.evil_tree

import core.api.clockReady
import core.api.isStunned
import core.game.bots.GeneralBotCreator
import core.game.bots.Script
import core.game.interaction.Clocks
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.tools.RandomFunction
import shared.consts.Items

internal class EvilTreeBot(private val event: EvilTreeEvent, val position: Location, private val tool: Int) : Script() {

    private var task: EvilTreeTask? = null

    init {
        skills[Skills.WOODCUTTING] = RandomFunction.random(61, 99)
        skills[Skills.FIREMAKING] = 99
        skills[Skills.HITPOINTS] = RandomFunction.random(70, 99)
        skills[Skills.STRENGTH] = RandomFunction.random(50, 99)
        inventory.add(Item(tool))
    }

    override fun newInstance(): Script = EvilTreeBot(event, position, tool)

    override fun tick() {
        val trunk = event.helperTarget(bot) ?: return
        if (isStunned(bot) || bot.scripts.hasTypeInQueue(QueueStrength.NORMAL) ||
            !clockReady(bot, Clocks.SKILLING)) return
        if (bot.location != position) {
            scriptAPI.walkTo(position)
            return
        }
        bot.faceLocation(trunk.location.transform(1, 1, 0))
        task = EvilTreeTask(bot, trunk, event).also { it.start() }
    }

    fun dismiss() {
        running = false
        task?.stopTask()
        task = null
    }

    companion object {
        fun spawn(event: EvilTreeEvent, position: Location, index: Int): EvilTreeBot {
            val tool = if (index % 2 == 0) Items.DRAGON_HATCHET_6739 else Items.INFERNO_ADZE_13661
            val script = EvilTreeBot(event, position, tool)
            GeneralBotCreator(script, position.transform(0, 0, 0))
            return script
        }
    }
}
