package core.game.bots

import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.tools.RandomFunction
import content.global.bots.Idler
import core.api.*
import core.game.interaction.MovementPulse
import core.game.interaction.QueueStrength

class GBCTick : TickListener {
    override fun tick() {
        GeneralBotCreator.botPulsesTriggeredThisTick = 0
    }
}

class GeneralBotCreator {
    constructor(botScript: Script, loc: Location?) {
        requireNotNull(loc)
        val bot = AIPBuilder.create(loc)
        botScript.bot = bot
        register(botScript, bot)
    }

    constructor(botScript: Script, bot: AIPlayer?) {
        requireNotNull(bot)
        botScript.bot = bot
        register(botScript, bot)
    }

    private fun register(script: Script, bot: AIPlayer) {
        try {
            val pulse = BotScriptPulse(script)
            AIRepository.PulseRepository[bot.username.lowercase()] = pulse
            GameWorld.Pulser.submit(pulse)
        } catch (e: Exception) {
            AIPlayer.deregister(bot.uid)
            throw e
        }
    }

    constructor(botScript: Script, player: Player, isPlayer: Boolean){
        player.getAttribute<BotScriptPulse?>("botting:script", null)?.stop()
        botScript.bot = player
        val pulse = BotScriptPulse(botScript,isPlayer)
        GameWorld.Pulser.submit(pulse)
        player.setAttribute("/save:not_on_highscores",true)
        player.setAttribute("botting:script",pulse)
    }

    companion object {
        var botPulsesTriggeredThisTick = 0
    }

    class BotScriptPulse(val botScript: Script, val isPlayer: Boolean = false) : Pulse(1) {
        init {
            botScript.init(isPlayer)
        }
        var randomDelay = 0
        var lastBotLocation: Location = botScript.bot.location.transform(0,0,0)
        var lastBotMoveTicks = getWorldTicks()
        private var trackedMovement: MovementPulse? = null

        override fun pulse(): Boolean {
            val bot = botScript.bot
            if (!botScript.running || !bot.isActive || (isPlayer && !bot.isPlaying)) {
                stop()
                return true
            }
            // if the bot is a priority bot that shouldn't be delayed
            val isPriority = (bot as? AIPlayer)?.isHighPriority == true

            if(randomDelay > 0){
                randomDelay -= 1
                return false
            }
            val pulseManager = bot.pulseManager
            val current = pulseManager.current
            val movement = (current as? MovementPulse)?.takeIf { it.isRunning }
            if (movement == null) {
                trackedMovement = null
            } else {
                val location = bot.location
                val now = getWorldTicks()
                if (movement !== trackedMovement || location != lastBotLocation) {
                    trackedMovement = movement
                    lastBotLocation.x = location.x
                    lastBotLocation.y = location.y
                    lastBotLocation.z = location.z
                    // Location equality also distinguishes non-normalized planes.
                    if (lastBotLocation != location) {
                        lastBotLocation = location.transform(0, 0, 0)
                    }
                    lastBotMoveTicks = now
                } else if (now - lastBotMoveTicks > 5) {
                    movement.stop()
                    trackedMovement = null
                }
            }

            /*
             * Chatboxes and interfaces will cause the authentic interaction subsystem
             * to pause any currently running authentically-implemented interactions.
             *
             * When this happens, if the interfaces are not handled by the script and closed,
             * execution will remain paused as the game believes the bot is still doing something
             * (because they still have an authentic interaction in the queue, that is not advancing
             * because it is paused) and so the script does not execute, but the pulse is waiting on botscript input.
             *
             * This deadlock can be worked around by just closing these.
             *
             * Set endDialogue to FALSE if you want
             * to avoid automatic dialogue termination (useful for, for example, boat travel)
             */
            val scripts = bot.scripts
            if (scripts.getActiveScript() != null && bot.hasModalOpen() && botScript.endDialogue) {
                val interfaces = bot.interfaceManager
                interfaces.closeChatbox()
                interfaces.openChatbox(core.game.node.entity.player.link.InterfaceManager.DEFAULT_CHATBOX)
                interfaces.close()
                bot.dialogueInterpreter.close()
            }

            if (pulseManager.current?.isRunning != true && scripts.getActiveScript() == null &&
                !scripts.hasTypeInQueue(QueueStrength.WEAK)) {

                // only 75 bots are allowed to trigger each tick.
                if (botPulsesTriggeredThisTick++ >= 75) {
                    return false
                }

                // if the bot is flagged as priority, skip idle roll
                if (!isPriority) {
                    if (RandomFunction.roll(10) && botScript !is Idler) {
                        randomDelay += RandomFunction.random(20, 50)
                        return false
                    }
                }

                botScript.tick()
            }
            return false
        }

        override fun stop() {
            super.stop()
            botScript.running = false
            if (isPlayer) {
                if (botScript.bot.getAttribute<BotScriptPulse?>("botting:script", null) === this) {
                    botScript.bot.removeAttribute("botting:script")
                }
            } else {
                if (AIRepository.PulseRepository.remove(botScript.bot.username.lowercase(), this)) {
                    (botScript.bot as? AIPlayer)?.let { AIPlayer.deregister(it.uid) }
                }
            }
        }
    }
}
