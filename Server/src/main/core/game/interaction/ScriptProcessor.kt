package core.game.interaction

import core.api.*
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.GameWorld
import core.tools.Log
import java.io.PrintWriter
import java.io.StringWriter
import java.lang.Integer.max

/**
 * Handles movement-based interaction scripts for an entity.
 *
 * Reference (OSRS): [Entity Interactions](https://osrs-docs.com/docs/mechanics/entity-interactions/).
 *
 * @property entity The controlled entity.
 */
class ScriptProcessor(val entity: Entity) {
    private var apScript: Script<*>? = null
    private var opScript: Script<*>? = null
    private var interactTarget: Node? = null
    private var currentScript: Script<*>? = null
    private val queue = ArrayList<Script<*>>()

    var delay = 0
    var interacted = false
    var apRangeCalled = false
        private set
    var apRange = 10
        private set
    private var interactionMovement: MovementPulse? = null
    var persistent = false

    /**
     * Called before movement to handle interaction range checks and processing.
     */
    fun preMovement() {
        var allSkipped = false
        while (!allSkipped) {
            allSkipped = processQueue()
        }

        interacted = false
        apRangeCalled = false
        processInteraction(beforeMovement = true, didMove = false)
    }

    /**
     * Called after movement to process interactions and reset state if needed.
     */
    fun postMovement(didMove: Boolean) {
        if (didMove)
            entity.clocks[Clocks.MOVEMENT] = GameWorld.ticks + if (entity.walkingQueue.isRunning) 0 else 1
        if (interacted && !apRangeCalled && !persistent) {
            reset()
            return
        }
        if (interactTarget?.isActive == false) {
            reset()
            return
        }
        if (!canProcessInteraction()) return
        if (!interacted || apRangeCalled) processInteraction(beforeMovement = false, didMove = didMove)
        if (getActiveInteraction() == null) return
        if (!interacted && !didMove && !entity.walkingQueue.hasSteps() &&
            interactionMovement?.isRunning != true && !isInteractionReady()) {
            if (entity is Player) sendMessage(entity, "I can't reach that!")
            reset()
        } else if (interacted && !apRangeCalled && !persistent) {
            reset()
        }
    }

    private fun canProcessInteraction(): Boolean {
        val active = getActiveInteraction() ?: return false
        if (isStunned(entity) || entity.delayed() || entity.updateMasks.isForceMoveActive()) return false
        return when (entity) {
            is Player -> !entity.hasModalOpen()
            is NPC -> active is NpcInteraction && !entity.locks.isInteractionLocked()
            else -> false
        }
    }

    private fun processInteraction(beforeMovement: Boolean, didMove: Boolean) {
        val target = interactTarget ?: return
        if (entity is NPC && (!entity.isActive || DeathTask.isDead(entity) || interactionMovement?.isRunning != true)) {
            reset()
            return
        }
        if (!canProcessInteraction()) return
        if (!target.isActive || (entity is Player &&
                ((apScript as? UseWithInteraction)?.hasSource(entity) == false ||
                    (opScript as? UseWithInteraction)?.hasSource(entity) == false))) {
            reset()
            return
        }
        val operable = operableScript()
        val approach = apScript
        val script = when {
            operable != null && inOperableDistance() && (target is Entity || (!beforeMovement && !didMove)) -> operable
            approach != null && inApproachDistance(approach) -> approach
            else -> null
        } ?: return
        if (script.nextExecution >= GameWorld.ticks) return
        apRangeCalled = false
        persistent = script.persist
        face(entity, target.getFaceLocation(entity.location))
        processInteractScript(script)
        if (isActiveInteraction(script) && (!apRangeCalled || isInteractionReady())) {
            interactionMovement?.pauseInteractionRoute()
        }
    }

    /**
     * Updates the active interaction's approach distance. -1 requires operable reach.
     */
    fun updateApproachRange(range: Int) {
        require(range in -1..10) { "Approach range must be between -1 and 10." }
        if (getActiveInteraction() == null) return
        if (currentScript != null && !isActiveInteraction(currentScript)) return
        apRange = range
        apRangeCalled = true
    }

    fun bindInteractionMovement(movement: MovementPulse) {
        interactionMovement = movement
    }

    fun ownsInteractionMovement(movement: MovementPulse): Boolean = interactionMovement === movement

    fun isInteractionReady(): Boolean {
        if (operableScript() != null && inOperableDistance()) return true
        val script = apScript ?: return false
        return inApproachDistance(script)
    }

    /**
     * Executes any ready scripts in the queue.
     * Normal scripts wait while a player has a modal interface open.
     *
     * @return `true` if all scripts were skipped.
     */
    fun processQueue() : Boolean {
        var anyExecuted = false
        val strongInQueue = hasTypeInQueue(QueueStrength.STRONG)

        if (strongInQueue) {
            if (entity is Player) {
                closeAllInterfaces(entity)
            }
        }

        if (strongInQueue) {
            removeWeakScripts()
        }

        val toRemove = ArrayList<Script<*>>()

        for (i in 0 until queue.size) {
            when (val script = queue[i]) {
                is QueuedScript -> {
                    if (entity.delayed() && script.strength != QueueStrength.SOFT)
                        continue
                    if (script.nextExecution > GameWorld.ticks)
                        continue
                    if (script.strength == QueueStrength.NORMAL && entity is Player && entity.hasModalOpen())
                        continue
                    if ((script.strength == QueueStrength.STRONG) && entity is Player) {
                        closeAllInterfaces(entity)
                    }
                    script.nextExecution = GameWorld.ticks + 1
                    val finished = executeScript(script)
                    script.state++
                    if (finished && !script.persist)
                        toRemove.add(script)
                    else if (finished)
                        script.state = 0
                    anyExecuted = true
                }

                is QueuedUseWith -> {
                    if (entity.delayed() && script.strength != QueueStrength.SOFT)
                        continue
                    if (entity !is Player) {
                        toRemove.add(script)
                        log(this::class.java, Log.ERR, "Tried to queue an item UseWith interaction for a non-player!")
                        continue
                    }
                    if (script.nextExecution > GameWorld.ticks)
                        continue
                    if (script.strength == QueueStrength.NORMAL && entity.hasModalOpen())
                        continue
                    if ((script.strength == QueueStrength.STRONG)) {
                        closeAllInterfaces(entity)
                    }
                    script.nextExecution = GameWorld.ticks + 1
                    val finished = executeScript(script)
                    script.state++
                    if (finished && !script.persist)
                        toRemove.add(script)
                    else if (finished)
                        script.state = 0
                    anyExecuted = true
                }
            }
        }

        queue.removeAll(toRemove.toSet())
        return !anyExecuted
    }

    /**
     * Whether a script is persistent (runs across multiple ticks).
     */
    fun isPersist(script: Script<*>): Boolean {
        return script.persist
    }

    /**
     * Executes an interaction script.
     */
    fun processInteractScript(script: Script<*>) {
        if (interactTarget?.isActive != true) {
            reset()
            return
        }
        if (script.nextExecution < GameWorld.ticks) {
            val finished = executeScript(script)
            if (!isActiveInteraction(script)) return
            script.state++
            if (finished && isPersist(script)) script.state = 0
            interacted = true
        }
    }

    /**
     * Executes the given script.
     *
     * @return `true` if the script completed.
     */
    fun executeScript(script: Script<*>): Boolean {
        val previousScript = currentScript
        currentScript = script
        try {
            when (script) {
                is Interaction -> return script.execution.invoke(
                    entity as? Player ?: return true,
                    interactTarget ?: return true,
                    script.state
                )

                is NpcInteraction -> return script.execution.invoke(
                    entity as? NPC ?: return true,
                    interactTarget ?: return true,
                    script.state
                )

                is UseWithInteraction -> return script.execution.invoke(
                    entity as? Player ?: return true,
                    script.used,
                    script.with,
                    script.state
                )

                is QueuedScript -> return script.execution.invoke(script.state)
                is QueuedUseWith -> return script.execution.invoke(
                    entity as? Player ?: return true,
                    script.used,
                    script.with,
                    script.state
                )
            }
        } catch (e: Exception) {
            val sw = StringWriter()
            val pw = PrintWriter(sw)
            e.printStackTrace(pw)
            log(
                this::class.java,
                Log.ERR,
                "Error processing ${script::class.java.simpleName} - stopping the script. Exception follows: $sw"
            )
            reset()
        } finally {
            if (currentScript === script) currentScript = previousScript
        }
        return true
    }

    /**
     * Removes weak scripts from the queue.
     */
    fun removeWeakScripts() {
        queue.removeAll(queue.filter { it is QueuedScript && it.strength == QueueStrength.WEAK || it is QueuedUseWith && it.strength == QueueStrength.WEAK }
            .toSet())
    }

    /**
     * Removes normal priority scripts from the queue.
     */
    fun removeNormalScripts() {
        queue.removeAll(queue.filter { it is QueuedScript && it.strength == QueueStrength.NORMAL || it is QueuedUseWith && it.strength == QueueStrength.NORMAL }
            .toSet())
    }

    /**
     * Checks if the entity is in approach range of the target.
     */
    fun inApproachDistance(script: Script<*>): Boolean {
        if (script !== apScript || apRange < 0) return false
        return interactTarget?.let { InteractionReach.approachable(entity, it, apRange) } ?: false
    }

    /**
     * Checks operable reach using the same target geometry as BFS.
     */
    fun inOperableDistance(): Boolean = interactTarget?.let { InteractionReach.operable(entity, it) } ?: false

    /**
     * Resets the state of the script processor, clearing active scripts and interactions.
     */
    @JvmOverloads
    fun reset(preserveRestAnimation: Boolean = false) {
        val movement = interactionMovement
        interactionMovement = null
        movement?.cancelInteractionRoute()
        apScript = null
        opScript = null
        currentScript = null
        apRangeCalled = false
        interacted = false
        apRange = 10
        interactTarget = null
        persistent = false
        val player = entity as? Player ?: return
        if (!player.updateMasks.isForceMoveActive() &&
            (!preserveRestAnimation || (!player.settings.isResting && !player.settings.isStandingUpFromRest))) {
            resetAnimator(player)
        }
    }

    /**
     * Sets the interaction script for the given target node.
     */
    fun setInteractionScript(target: Node, script: Script<*>?) {
        setInteractionScripts(target, script, null)
    }

    /**
     * Sets independent approach and operate scripts for the same target.
     * The operate script takes priority when the target is reachable.
     */
    fun setInteractionScripts(target: Node, approach: Script<*>?, operate: Script<*>?) {
        reset()
        if (approach == null && operate == null) return
        interactTarget = target
        apRange = approachDistance(approach)
        require(apRange in -1..10) { "Approach range must be between -1 and 10." }
        apScript = approach
        opScript = operate
        persistent = (approach ?: operate)?.persist == true
    }

    private fun approachDistance(script: Script<*>?): Int = when (script) {
        is Interaction -> script.distance
        is NpcInteraction -> script.distance
        is UseWithInteraction -> script.distance
        null -> -1
        else -> 10
    }

    /**
     * Starts a movement-backed approach or operate interaction.
     */
    internal fun startInteraction(target: Node, approach: Script<*>?, operate: Script<*>?, flag: DestinationFlag? = null): Boolean {
        if ((approach == null && operate == null) || !entity.isActive || !target.isActive || entity.locks.isInteractionLocked()) return false
        if (entity is NPC && DeathTask.isDead(entity)) return false
        val source = entity.location ?: return false
        val destination = target.location ?: return false
        if (source.z != destination.z) return false
        val range = approachDistance(approach)
        require(range in -1..10) { "Approach range must be between -1 and 10." }
        if (entity.locks.isMovementLocked() &&
            !(approach != null && InteractionReach.approachable(entity, target, range)) &&
            !(operate != null && InteractionReach.operable(entity, target))) return false
        setInteractionScripts(target, approach, operate)
        val movement = object : MovementPulse(entity, target, flag) {
            override fun pulse(): Boolean = true
        }
        bindInteractionMovement(movement)
        entity.pulseManager.run(movement)
        if (entity.pulseManager.current !== movement) {
            reset()
            return false
        }
        return true
    }

    /**
     * Adds a script to the queue with the specified strength.
     */
    fun addToQueue(script: Script<*>, strength: QueueStrength) {
        if (script !is QueuedScript && script !is QueuedUseWith) {
            log(
                this::class.java,
                Log.ERR,
                "Tried to queue ${script::class.java.simpleName} as a queueable script but it's not!"
            )
            return
        }
        if (strength == QueueStrength.STRONG && entity is Player) {
            closeAllInterfaces(entity)
        }
        script.nextExecution = max(GameWorld.ticks + 1, script.nextExecution)
        queue.add(script)
    }

    /**
     * Gets the currently executing or active interaction script.
     */
    fun getActiveScript(): Script<*>? {
        return currentScript ?: getActiveInteraction()
    }

    private fun getActiveInteraction(): Script<*>? {
        return if (apRange == -1) operableScript() else apScript ?: opScript
    }

    private fun operableScript(): Script<*>? = opScript ?: if (apRange == -1) apScript else null

    private fun isActiveInteraction(script: Script<*>?): Boolean =
        script != null && (script === apScript || script === opScript)

    /**
     * Checks if a script of the given strength exists in the queue.
     */
    fun hasTypeInQueue(type: QueueStrength): Boolean {
        for (script in queue) {
            if (script is QueuedScript && script.strength == type)
                return true
            else if (script is QueuedUseWith && script.strength == type)
                return true
        }
        return false
    }
}
