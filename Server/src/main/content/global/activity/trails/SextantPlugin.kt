package content.global.activity.trails

import content.global.activity.trails.plugin.CoordinateScroll
import core.api.*
import core.game.component.Component
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.world.map.zone.ZoneBorders
import shared.consts.Components
import shared.consts.Items
import kotlin.math.abs
import kotlin.random.Random

/**
 * Handles the Treasure Trails sextant and its coordinate measurement.
 */
class SextantPlugin : InterfaceListener, InteractionListener {

    override fun defineListeners() {
        /*
         * Handles interaction with sextant.
         */

        on(Items.SEXTANT_2574, IntType.ITEM, "look through") { player, _ ->
            if (!canUseSextant(player)) {
                sendMessage(player, "The sextant doesn't seem to work here.")
                return@on true
            }
            if (player.interfaceManager.open(Component(INTERFACE)) == null) return@on true

            val state = randomState()
            setAttribute(player, ATTR_STATE, state)
            updateInterface(player, state)
            return@on true
        }
    }

    override fun defineInterfaceListeners() {
        onClose(INTERFACE) { player, _ ->
            removeAttribute(player, ATTR_STATE)
            true
        }

        /*
         * Handles sextant interface interaction.
         */

        onNative(INTERFACE) { player, _, operation, buttonID, _, _ ->
            if (operation != InterfaceOperation.OP1 || player.interfaceManager.opened?.id != INTERFACE) return@onNative false
            if (buttonID == CLOSE) {
                closeInterface(player)
                return@onNative true
            }
            val state = getAttribute<SextantState?>(player, ATTR_STATE, null) ?: return@onNative true
            if (!inInventory(player, Items.SEXTANT_2574) || !canUseSextant(player)) {
                closeInterface(player)
                sendMessage(player, "The sextant doesn't seem to work here.")
                return@onNative true
            }

            val moved = when (buttonID) {
                FRAME_DOWN -> state.moveFrame(1)
                FRAME_UP -> state.moveFrame(-1)
                ARM_LEFT -> state.moveArm(1)
                ARM_RIGHT -> state.moveArm(-1)
                GET_LOCATION -> {
                    measureLocation(player, state)
                    return@onNative true
                }
                else -> return@onNative false
            }
            if (moved) updateInterface(player, state)
            return@onNative true
        }
    }

    /**
     * Restricts measurements to the overworld and excludes player-owned houses.
     */
    private fun canUseSextant(player: Player): Boolean =
        !player.houseManager.isInHouse(player) && inBorders(player, RS_SURFACE)

    /**
     * Measures coordinates once both the horizon and the sun are centred.
     */
    private fun measureLocation(player: Player, state: SextantState) {
        when {
            !inInventory(player, Items.WATCH_2575) || !inInventory(player, Items.CHART_2576) -> {
                closeInterface(player)
                sendDialogue(player, "You need a watch and navigator's chart to work out your location.")
            }
            !state.horizonCentered -> sendMessage(player, "You need to get the horizon in the middle of the eye piece.")
            !state.sunCentered -> sendMessage(player, "You need to get the sun in the middle of the eye piece.")
            else -> {
                // The existing coordinate-clue origin is the Observatory (2440, 3161).
                val origin = CoordinateScroll.CLOCK_TOWER
                val latitude = formatAngle(player.location.y - origin.y, "north", "south")
                val longitude = formatAngle(player.location.x - origin.x, "east", "west")
                closeInterface(player)
                sendDialogueLines(player, latitude, longitude)
            }
        }
    }

    /**
     * Creates a starting configuration that can always be calibrated.
     */
    private fun randomState(): SextantState {
        val frame = CENTER_FRAME + Random.nextInt(-3, 4)
        val sun = Random.nextInt(-15, 16) * SUN_STEP
        val solvedArm = Random.nextInt(20, 26)
        val arm = solvedArm + sun / SUN_STEP + frame - CENTER_FRAME
        return SextantState(frame, arm, sun)
    }

    /**
     * Updates the sextant models and the position of the horizon and sun.
     */
    private fun updateInterface(player: Player, state: SextantState) {
        val backAnimation = BACK_ANIM_BASE + state.frame
        val armAnimation = ARM_ANIM_BASE + (state.frame + state.arm).coerceAtMost(ARM_ANIM_COUNT - 1)
        animateInterface(player, INTERFACE, FRAME, backAnimation)
        animateInterface(player, INTERFACE, SCOPE, backAnimation)
        animateInterface(player, INTERFACE, ARM, armAnimation)
        sendRepositionOnInterface(player, INTERFACE, HORIZON, HORIZON_X, HORIZON_BASE_Y + state.horizonOffset)
        sendRepositionOnInterface(player, INTERFACE, SUN, SUN_X, SUN_BASE_Y + state.sun)
    }

    /**
     * Converts a tile offset into degrees and minutes at 1.875 minutes per tile.
     */
    private fun formatAngle(tileOffset: Int, positiveDirection: String, negativeDirection: String): String {
        val totalMinutes = abs(tileOffset) * 15 / 8
        val direction = if (tileOffset >= 0) positiveDirection else negativeDirection
        return String.format("%02d degrees, %02d minutes %s", totalMinutes / 60, totalMinutes % 60, direction)
    }

    /**
     * Tracks the frame tilt, arm position and sun offset for one open sextant.
     */
    private class SextantState(var frame: Int, var arm: Int, var sun: Int) {
        val horizonOffset get() = (frame - CENTER_FRAME) * HORIZON_STEP
        val horizonCentered get() = frame == CENTER_FRAME
        val sunCentered get() = sun == 0

        fun moveFrame(delta: Int): Boolean {
            if (frame + delta !in 0 until FRAME_COUNT) return false
            frame += delta
            sun -= delta * SUN_STEP
            return true
        }

        fun moveArm(delta: Int): Boolean {
            if (arm + delta !in 0..ARM_RANGE) return false
            arm += delta
            sun += delta * SUN_STEP
            return true
        }
    }

    companion object {
        private val RS_SURFACE = ZoneBorders(2048, 2496, 3903, 4159)
        private const val INTERFACE = Components.TRAIL_SEXTANT_365
        private const val ATTR_STATE = "sextant_state"

        private const val HORIZON = 2
        private const val SUN = 5
        private const val FRAME = 9
        private const val ARM = 10
        private const val SCOPE = 11

        private const val FRAME_DOWN = 3
        private const val FRAME_UP = 4
        private const val ARM_RIGHT = 7
        private const val ARM_LEFT = 8
        private const val GET_LOCATION = 12
        private const val CLOSE = 13

        private const val SUN_X = 409
        private const val SUN_BASE_Y = 131
        private const val HORIZON_X = 370
        private const val HORIZON_BASE_Y = 33

        private const val BACK_ANIM_BASE = 934
        private const val ARM_ANIM_BASE = 949
        private const val ARM_ANIM_COUNT = 58
        private const val FRAME_COUNT = 15
        private const val CENTER_FRAME = 8
        private const val HORIZON_STEP = 7
        private const val ARM_RANGE = 45
        private const val SUN_STEP = 2
    }
}
