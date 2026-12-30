package content.global.bots

import content.global.activity.shooting_star.ShootingStar
import content.global.activity.shooting_star.ShootingStarPlugin
import content.global.activity.shooting_star.ShootingStarMiningTask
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

class ShootingStarBot(
    private val star: ShootingStar = ShootingStarPlugin.getStar(),
    val spot: Location = star.starScenery.location.transform(0, -1, 0),
) : Script() {
    private var state = State.FULL_IDLE
    private var timerCountdown = 0
    private var miningTask: ShootingStarMiningTask? = null

    override fun tick() {
        if (isIdle()) return
        bot.fullRestore()

        if (timerCountdown > 0) {
            --timerCountdown
            return
        }

        when (state) {
            State.FULL_IDLE -> {}

            State.TELEPORT_TO -> {
                if (!star.isSpawned || !scriptAPI.teleport(spot.transform(0, 0, 0))) return
                state = State.MINING
                timerCountdown = 15
            }

            State.MINING -> {
                if (!star.isSpawned || bot.scripts.hasTypeInQueue(QueueStrength.NORMAL) ||
                    !clockReady(bot, Clocks.SKILLING)) return
                if (bot.location != spot) {
                    scriptAPI.walkTo(spot)
                    return
                }
                bot.faceLocation(star.starScenery.location)
                miningTask = star.mine(bot)
            }

            State.TELEPORT_BACK -> {
                if (scriptAPI.teleport(spawnLoc.transform(0, 0, 0))) {
                    state = State.FULL_IDLE
                    timerCountdown = 5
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
        return ShootingStarBot(star, spot)
    }

    fun activate(instant: Boolean) {
        if (!isIdle()) return
        state = State.TELEPORT_TO
        if (!instant) timerCountdown = RandomFunction.random(500)
    }

    fun sleep() {
        miningTask?.stopTask()
        miningTask = null
        state = if (state == State.TELEPORT_TO) State.FULL_IDLE else State.TELEPORT_BACK
    }

    fun dismiss() {
        // The script pulse deregisters its AI on its next tick, even during a teleport.
        running = false
        miningTask?.stopTask()
        miningTask = null
    }

    fun isAssigned() = state == State.TELEPORT_TO || state == State.MINING

    fun isIdle() = state == State.FULL_IDLE

    internal enum class State {
        FULL_IDLE,
        TELEPORT_TO,
        MINING,
        TELEPORT_BACK
    }

    companion object {
        val spawnLoc = Location.create(2230, 3339, 0)
        fun new(star: ShootingStar, spot: Location): ShootingStarBot {
            val script = ShootingStarBot(star, spot)
            GeneralBotCreator(script, spawnLoc.transform(0, 0, 0))
            return script
        }
    }
}
