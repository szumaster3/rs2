package content.global.bots

import content.global.activity.eviltree.EvilTreeEvent
import content.global.activity.eviltree.EvilTreeTask
import core.api.clockReady
import core.api.isStunned
import core.game.bots.GeneralBotCreator
import core.game.bots.Script
import core.game.interaction.Clocks
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import shared.consts.Items

internal class EvilTreeBot(private val event: EvilTreeEvent, val position: Location) : Script() {

    private var task: EvilTreeTask? = null

    init {
        skills[Skills.WOODCUTTING] = 99
        skills[Skills.HITPOINTS] = 99
        skills[Skills.DEFENCE] = 99
        inventory.add(Item(Items.RUNE_HATCHET_1359))
    }

    override fun newInstance(): Script = EvilTreeBot(event, position)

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
        fun helpersNeeded(players: Int): Int = if (players > 0) (3 - players).coerceAtLeast(0) else 0

        fun spawn(event: EvilTreeEvent, position: Location): EvilTreeBot {
            val script = EvilTreeBot(event, position)
            GeneralBotCreator(script, position.transform(0, 0, 0))
            return script
        }
    }
}
