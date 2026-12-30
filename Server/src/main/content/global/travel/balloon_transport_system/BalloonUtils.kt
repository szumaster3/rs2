package content.global.travel.balloon_transport_system

import content.data.GameAttributes
import content.data.Quests
import core.api.*
import core.cache.def.impl.ItemDefinition
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import core.tools.colorize
import shared.consts.*
import java.util.BitSet

/**
 * Utility responsible for rendering and updating balloon flight interface state.
 *
 * # Handles
 * - balloon init
 * - movement rendering per input
 * - stage progression
 * - interface reset and cleanup
 * - destination unlocking
 * - flight validation
 * - teleport sequence handling
 * - route payment and access control
 * - log consumption
 * - charge storage (varbit-based)
 * - bulk log conversion into charges
 *
 * # Relations
 * - [BalloonFlightInterface]
 * - [BalloonFlightHandler]
 * - [AssistantDialogue]
 */
object BalloonUtils {

    private const val LOGS_VARBIT = 2881
    private const val MODEL_SLOTS_ATTRIBUTE = "zep_model_slots"
    private val stageModelSlots = 78..237

    internal const val ROUTE_ATTRIBUTE = "zep_current_route"
    internal fun stepAttribute(routeId: Int) = "zep_current_step_$routeId"
    internal fun progressAttribute(routeId: Int, step: Int) = "zep_sequence_progress_${routeId}_$step"

    /**
     * Draws the initial balloon position for a given route stage.
     *
     * @param player target player
     * @param routeId route identifier
     * @param step current stage index (1-based)
     */
    fun drawBaseBalloon(player: Player, routeId: Int, step: Int) {
        val stage = BalloonRouteConfiguration.ROUTES[routeId]!!.stages[step - 1]
        val base = stage.position

        setAttribute(player, keyTop(routeId, step), base.top)
        setAttribute(player, keyBottom(routeId, step), base.bottom)

        drawFlightModel(player, Components.ZEP_INTERFACE_470, base.top, 19517)
        drawFlightModel(player, Components.ZEP_INTERFACE_470, base.bottom, 19518)
    }

    /**
     * Applies movement input and redraw balloon position.
     *
     * @param player target player
     * @param move movement type
     * @param routeId route identifier
     * @param step current stage index
     */
    fun drawBalloon(player: Player, move: BalloonMove, routeId: Int, step: Int) {
        val stage = BalloonRouteConfiguration.ROUTES[routeId]!!.stages[step - 1]
        val base = stage.position

        var top = getAttribute(player, keyTop(routeId, step), base.top)
        var bottom = getAttribute(player, keyBottom(routeId, step), base.bottom)
        drawFlightModel(player, Components.ZEP_INTERFACE_470, top, -1)
        drawFlightModel(player, Components.ZEP_INTERFACE_470, bottom, -1)

        if (bottom == 98) bottom += 2

        repeat(move.dx) {
            top = moveEast(top)
            bottom = moveEast(bottom)
        }

        repeat(kotlin.math.abs(move.dy)) {
            if (move.dy < 0) {
                top = moveNorth(top)
                bottom = moveNorth(bottom)
            } else {
                top = moveSouth(top)
                bottom = moveSouth(bottom)
            }
        }

        drawFlightModel(player, Components.ZEP_INTERFACE_470, top, 19517)
        drawFlightModel(player, Components.ZEP_INTERFACE_470, bottom, 19518)

        setAttribute(player, keyTop(routeId, step), top)
        setAttribute(player, keyBottom(routeId, step), bottom)
    }

    /**
     * Advances the balloon interface to the next stage or completes the route.
     *
     * @param player target player
     * @param routeId route identifier
     * @param step current stage index
     * @param routeData route configuration
     */
    fun updateScreen(player: Player, routeId: Int, step: Int, routeData: RouteData) {
        val nextStep = step + 1

        if (nextStep <= routeData.stages.size) {
            setAttribute(player, stepAttribute(routeId), nextStep)

            val nextStage = routeData.stages[nextStep - 1]

            nextStage.overlay(player, Components.ZEP_INTERFACE_470)
            drawBaseBalloon(player, routeId, nextStep)
            debugNextMove(player, nextStage.sequence, nextStep, 0)
            return
        }

        val balloonDestination = BalloonRouteConfiguration.destinationForRoute(routeId)

        removeAttribute(player, stepAttribute(routeId))
        teleport(player, balloonDestination.destination)
        unlockDestination(player, balloonDestination)

        closeOverlay(player)
        closeInterface(player)

        if (!isQuestComplete(player, Quests.ENLIGHTENED_JOURNEY.questName))
            setVarbit(player, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_TAVERLEY_BALLOON_2868, 1, true)
    }

    /**
     * Moves model one tile east in interface grid space.
     */
    private fun moveEast(child: Int) = child + 1

    /**
     * Moves model north with row-wrap correction.
     */
    private fun moveNorth(child: Int) = child + if (child >= 111) 20 else 19

    /**
     * Moves model one tile south in interface grid space.
     */
    private fun moveSouth(child: Int) = child - 20

    /**
     * Represents available balloon movement actions.
     */
    enum class BalloonMove(
        val sideButton: Int,
        val sequenceCode: Int,
        val sound: Int?,
        val debugName: String,
        val dx: Int,
        val dy: Int
    ) {
        SANDBAG(9, 4, Sounds.ZEP_DROP_BALLAST_3249, "Sandbag", 1, -2),
        LOGS(5, 9, Sounds.ZEP_USE_LOGS_3251, "Logs", 1, -1),
        RELAX(25, 5, Sounds.ZEP_BREEZE_3247, "Relax", 1, 0),
        TUG(27, 6, Sounds.ZEP_HAMMERING_1_3250, "Rope", 1, 1),
        EMERGENCY_TUG(19, 10, Sounds.ZEP_CONSTRUCT_3248, "Red rope", 1, 2),
        BAIL(16, 8, null, "unknown [8]", 0, 0);

        companion object {
            private val bySideButton = values().associateBy { it.sideButton }
            private val bySequenceCode = values().associateBy { it.sequenceCode }

            internal fun fromSideButton(button: Int): BalloonMove? = bySideButton[button]
            internal fun debugNameFor(code: Int): String = bySequenceCode[code]?.debugName ?: "unknown [$code]"
        }
    }

    /**
     * Prints next expected move in current sequence (debug only).
     */
    fun debugNextMove(player: Player, sequence: List<Int>, stage: Int, index: Int) {
        if (sequence.isEmpty()) {
            player.debug("Stage $stage sequence not implemented.")
            return
        }

        val next = sequence.getOrNull(index)
        if (next == null) {
            player.debug("Stage $stage completed")
            return
        }
        player.debug("Stage $stage | Step ${index + 1}/${sequence.size} -> Next: ${BalloonMove.debugNameFor(next)}")
    }

    /**
     * Clears all balloon-related attributes for current stage.
     */
    fun clearBalloonState(player: Player, routeId: Int, step: Int) {
        removeAttributes(
            player,
            ROUTE_ATTRIBUTE,
            stepAttribute(routeId),
            progressAttribute(routeId, step),
            keyTop(routeId, step),
            keyBottom(routeId, step)
        )
    }

    private fun keyTop(routeId: Int, step: Int) = "zep_balloon_top_${routeId}_$step"
    private fun keyBottom(routeId: Int, step: Int) = "zep_balloon_bottom_${routeId}_$step"

    internal fun drawFlightModel(player: Player, component: Int, slot: Int, model: Int) {
        sendModelOnInterface(player, component, slot, model)
        if (component != Components.ZEP_INTERFACE_470 || slot !in stageModelSlots) return

        val slots = player.getAttribute<BitSet>(MODEL_SLOTS_ATTRIBUTE)
        if (model == -1) {
            slots?.clear(slot)
            return
        }
        val occupiedSlots = slots ?: BitSet().also { setAttribute(player, MODEL_SLOTS_ATTRIBUTE, it) }
        occupiedSlots.set(slot)
    }

    internal fun clearStageModels(player: Player) {
        val slots = player.getAttribute<BitSet>(MODEL_SLOTS_ATTRIBUTE) ?: return
        slots.stream().forEach { slot -> sendModelOnInterface(player, Components.ZEP_INTERFACE_470, slot, -1) }
        discardStageModelState(player)
    }

    internal fun discardStageModelState(player: Player) {
        removeAttribute(player, MODEL_SLOTS_ATTRIBUTE)
    }
    /**
     * Checks whether destination is unlocked via varbit.
     */
    private fun isUnlocked(player: Player, destination: BalloonTravelDefinition): Boolean {
        return getVarbit(player, destination.varbitId) == 1
    }

    /**
     * Opens balloon world map interface and sets origin context.
     */
    fun openFlightOverlay(player: Player, location: BalloonTravelDefinition) {
        player.setAttribute(GameAttributes.BALLOON_ORIGIN, location)
        openInterface(player, Components.ZEP_BALLOON_MAP_469)
        setComponentVisibility(player, Components.ZEP_BALLOON_MAP_469, location.componentId, false)
    }

    /**
     * Handles payment validation for balloon travel.
     * Supports both charge-based and log-based payment systems.
     */
    fun payForFlight(
        player: Player,
        destination: BalloonTravelDefinition,
        onSuccess: () -> Unit
    ) {
        val unlocked = isUnlocked(player, destination)

        if ((unlocked && consumeCharges(player, destination)) || consumeLogs(player, destination)) {
            onSuccess()
            return
        }

        val message = if (unlocked) {
            "You don't have enough charges or logs."
        } else {
            "You don't have the required logs."
        }
        sendMessage(player, message)
    }

    /**
     * Starts balloon flight sequence, handles animation, teleport and cleanup.
     */
    fun startFlight(player: Player, destination: BalloonTravelDefinition) {
        val origin = player.getAttribute<BalloonTravelDefinition>(GameAttributes.BALLOON_ORIGIN)
        if (origin == null) {
            player.debug("null location.")
            return
        }

        val animationId = BalloonTravelDefinition.getAnimationId(origin, destination)
        val anim = Animation(animationId)
        val animationDelay = animationDuration(anim)

        registerLogoutListener(player, "balloon-flight") { p -> p.location = player.location }

        lock(player, animationDelay)
        hideMinimap(player)
        playJingle(player, 118)
        openOverlay(player, Components.TOTAL_BLACKNESS_333)
        openInterface(player, Components.ZEP_BALLOON_MAP_469)
        setComponentVisibility(player, Components.ZEP_BALLOON_MAP_469, 12, false)
        animateInterface(player, Components.ZEP_BALLOON_MAP_469, 12, animationId)
        sendMessage(player, "You board the balloon and fly to ${destination.destName}.")
        teleport(player, destination.destination, TeleportManager.TeleportType.INSTANT)

        queueScript(player, animationDelay, QueueStrength.SOFT) {
            unlock(player)
            closeInterface(player)
            showMinimap(player)
            openOverlay(player, Components.FADE_FROM_BLACK_170)
            removeAttribute(player, GameAttributes.BALLOON_ORIGIN)
            sendDialogue(player, "You arrive safely ${destination.destName}.")
            when (destination) {
                BalloonTravelDefinition.VARROCK -> {
                    finishDiaryTask(player, DiaryType.VARROCK, 1, 17)
                }
                BalloonTravelDefinition.CASTLE_WARS -> {
                    if (player.location == destination.destination) finishDiaryTask(player, DiaryType.ARDOUGNE, 1, 7)
                }
                else -> {}
            }
            return@queueScript stopExecuting(player)
        }
    }

    /**
     * Unlocks destination for player and grants reward XP if applicable.
     */
    private fun unlockDestination(player: Player, destination: BalloonTravelDefinition) {
        if (getVarbit(player, destination.varbitId) != 1) {
            setVarbit(player, destination.varbitId, 1, true)

            val xp = 2000.0
            if (isQuestComplete(player, Quests.ENLIGHTENED_JOURNEY.questName)) {
                rewardXP(player, Skills.FIREMAKING, xp)
            }

            sendMessage(
                player,
                colorize("%RYou have unlocked the balloon route to ${destination.destName}!")
            )
        } else {
            sendDialogue(player, "You can open new locations from Entrana.")
        }
    }

    /**
     * Validates whether player is allowed to start flight.
     */
    fun checkRequirements(
        player: Player,
        origin: BalloonTravelDefinition?,
        destination: BalloonTravelDefinition
    ): Boolean {

        if (!hasLevelStat(player, Skills.FIREMAKING, destination.requiredLevel)) {
            sendDialogue(
                player,
                "You require a Firemaking level of ${destination.requiredLevel} to travel to ${destination.destName}."
            )
            return false
        }

        if (origin == destination) {
            sendDialogue(player, "You can't fly to the same location.")
            return false
        }

        if (player.familiarManager.hasFamiliar() || player.familiarManager.hasPet()) {
            sendMessage(player, "You can't take a follower or pet on a ride.")
            return false
        }

        if (player.settings.weight > 40.0) {
            sendDialogue(player, "You're carrying too much weight to fly. Try reducing your weight below 40 kg.")
            return false
        }

        if (destination == BalloonTravelDefinition.ENTRANA) {
            if (!ItemDefinition.canEnterEntrana(player)) {
                sendDialogue(player, "You can't take flight with weapons and armour to Entrana.")
                return false
            }
            sendMessage(player, "You are quickly searched.")
        }

        return true
    }

    /**
     * Handles unlocking new location.
     */
    fun unlockNewLocation(
        player: Player,
        destination: BalloonTravelDefinition
    ): Boolean {
        if (isUnlocked(player, destination) ||
            destination == BalloonTravelDefinition.ENTRANA ||
            destination == BalloonTravelDefinition.TAVERLEY
        ) {
            return false
        }

        if (!inBorders(player, getRegionBorders(11060))) {//ENTRANA
            sendDialogue(player, "You can open new locations from Entrana.")
            return true
        }

        if (!consumeLogs(player, destination)) {
            val logName = getItemName(destination.logId)
                .lowercase()
                .removeSuffix("s")
                .trim()

            sendDialogue(
                player,
                "You need ${destination.logAmount} $logName to start."
            )
            return true
        }

        closeInterface(player)
        val routeId = destination.ordinal + 1
        setAttribute(player, ROUTE_ATTRIBUTE, routeId)
        setAttribute(player, stepAttribute(routeId), 1)
        openInterface(player, Components.ZEP_INTERFACE_470)

        return true
    }

    /**
     * Consumes required logs from player inventory for destination travel.
     */
    private fun consumeLogs(
        player: Player,
        destination: BalloonTravelDefinition
    ): Boolean {
        return removeItem(
            player,
            Item(destination.logId, destination.logAmount)
        )
    }

    /**
     * Consumes balloon charges stored in varbit.
     */
    private fun consumeCharges(
        player: Player,
        destination: BalloonTravelDefinition
    ): Boolean {
        val cost = destination.chargeCost
        val current = getCharges(player)

        if (current < cost) return false

        setVarbit(player, LOGS_VARBIT, current - cost, true)
        return true
    }

    /**
     * Returns current stored balloon charges.
     */
    fun getCharges(player: Player): Int =
        getVarbit(player, LOGS_VARBIT)

    /**
     * Adds charges to player storage.
     */
    private fun addCharges(player: Player, amount: Int) {
        if (amount <= 0) return
        setVarbit(player, LOGS_VARBIT, getCharges(player) + amount, true)
    }

    /**
     * Removes all balloon logs from inventory.
     * Returns total amount removed.
     */
    private fun removeAllLogs(player: Player): Int {
        var total = 0

        for (def in BalloonTravelDefinition.values()) {
            val amount = amountInInventory(player, def.logId)
            if (amount <= 0) continue
            removeItem(player, Item(def.logId, amount))
            total += amount
        }

        return total
    }

    /**
     * Converts all inventory logs into stored balloon charges.
     */
    fun handOverLogs(player: Player): Int {
        val removed = removeAllLogs(player)

        addCharges(player, removed)
        return removed
    }
}
