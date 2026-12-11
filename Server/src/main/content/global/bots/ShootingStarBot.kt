package content.global.bots

import content.global.activity.star.ShootingStarPlugin
import content.global.activity.star.ShootingStarMiningTask
import core.game.bots.GeneralBotCreator
import core.game.bots.Script
import core.api.clockReady
import core.game.interaction.Clocks
import core.game.interaction.QueueStrength
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.tools.RandomFunction
import shared.consts.Items

class ShootingStarBot : Script() {
    private var state = State.FULL_IDLE
    private var timerCountdown = 0
    private var miningTask: ShootingStarMiningTask? = null
    val star = ShootingStarPlugin.getStar()

    override fun tick() {
        bot.fullRestore()

        if(timerCountdown > 0) {
            --timerCountdown
            return
        }

        when(state) {
            State.FULL_IDLE -> {}

            State.TELEPORT_TO -> {
                scriptAPI.teleport(star.crashLocations[star.location]!!.transform(0, -1, 0))
                state = State.MINING
                timerCountdown = 15
            }

            State.MINING -> {
                if (!star.isSpawned || bot.scripts.hasTypeInQueue(QueueStrength.NORMAL) ||
                    !clockReady(bot, Clocks.SKILLING)) return
                miningTask = star.mine(bot)
            }

            State.TELEPORT_BACK -> {
                miningTask?.stopTask()
                miningTask = null
                if (scriptAPI.teleport(spawnLoc)) {
                    state = State.FULL_IDLE
                    timerCountdown = 15
                }
            }
        }
    }

    init {
        skills[Skills.ATTACK] = 41
        skills[Skills.RANGE] = RandomFunction.random(30,99)
        skills[Skills.MINING] = 99
        skills[Skills.HITPOINTS] = 99
        skills[Skills.DEFENCE] = 99
        skills[Skills.SUMMONING] = 99
        skills[Skills.PRAYER] = 99
        inventory.add(Item(Items.RUNE_PICKAXE_1275))
    }

    override fun newInstance(): Script {
        return ShootingStarBot()
    }

    fun activate(instant: Boolean) {
        state = State.TELEPORT_TO
        if(!instant)
            timerCountdown = RandomFunction.random(500)
    }

    fun sleep() {
        state = State.TELEPORT_BACK
    }

    fun isMining() : Boolean {
        return state == State.MINING
    }

    fun isIdle() : Boolean {
        return state == State.FULL_IDLE
    }

    internal enum class State {
        FULL_IDLE,
        TELEPORT_TO,
        MINING,
        TELEPORT_BACK
    }

    companion object {
        val spawnLoc = Location.create(2230, 3339, 0)
        fun new() : ShootingStarBot {
            val script = ShootingStarBot()
            GeneralBotCreator(script, spawnLoc)
            return script
        }
    }
}
