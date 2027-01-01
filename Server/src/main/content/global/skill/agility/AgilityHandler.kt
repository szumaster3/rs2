package content.global.skill.agility

import content.data.LightSources
import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.interaction.MovementPulse
import core.game.interaction.QueueStrength
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.equipment.RangeWeapon
import core.game.node.entity.combat.ImpactHandler.HitsplatType
import core.game.node.entity.impl.PulseType
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.RED
import core.tools.RandomFunction
import core.tools.ticksToCycles
import kotlin.math.ceil
import kotlin.random.Random
import shared.consts.Items

/**
 * Holds agility-related utility methods.
 *
 * @author Emperor
 */
object AgilityHandler {
    private val ropeDelays = mutableMapOf<Location, Int>()

    fun useRope(location: Location): Boolean {
        if ((ropeDelays[location] ?: 0) > GameWorld.ticks) return false
        ropeDelays[location] = GameWorld.ticks + 2
        return true
    }

    internal fun canGrapple(player: Player, level: Int): Boolean {
        when {
            getDynLevel(player, Skills.RANGE) < level || getDynLevel(player, Skills.STRENGTH) < level ->
                sendMessage(player, "You need level $level Ranged and Strength to grapple here.")
            player.equipment.getAsId(EquipmentContainer.SLOT_ARROWS) != Items.MITH_GRAPPLE_9419 ||
                RangeWeapon.get(player.equipment.getAsId(EquipmentContainer.SLOT_WEAPON))?.type != 1 ->
                sendMessage(player, "You need to equip a crossbow and a mithril grapple.")
            else -> return true
        }
        return false
    }

    internal fun alive(player: Player) = player.isActive && player.skills.lifepoints > 0 && !DeathTask.isDead(player)

    internal fun move(
        player: Player, start: Location, end: Location, cycles: Int, animation: Int,
        approach: Int = 0, direction: Direction? = null, recovery: Location? = null, arrived: () -> Unit,
    ) {
        if (!alive(player)) return
        if (recovery != null) {
            val until = GameWorld.ticks + core.tools.cyclesToTicks(approach) + core.tools.cyclesToTicks(cycles) + 2
            registerLogoutListener(player, "agility-phase") { p ->
                if (GameWorld.ticks <= until && !DeathTask.isDead(p) && (p.location == start || p.location == end)) p.location = recovery
            }
        }
        forceMove(player, start, end, approach, cycles, direction, animation) {
            if (!alive(player)) return@forceMove
            resetAnimator(player)
            // ForceMove schedules the destination before invoking its callback.
            queueScript(player, 1, QueueStrength.SOFT) {
                if (recovery != null) clearLogoutListener(player, "agility-phase")
                if (alive(player) && player.location == end && player.properties.teleportLocation == null) arrived()
                stopExecuting(player)
            }
        }
    }

    /**
     * Determines if the player fails an agility obstacle.
     */
    @JvmStatic
    fun hasFailed(player: Player, level: Int, failChance: Double): Boolean {
        val levelDiff = player.skills.getLevel(Skills.AGILITY) - level
        if (levelDiff > 69) return false
        val chance = (1 + levelDiff) * 0.01 * Random.nextDouble()
        return chance <= (Random.nextDouble() * failChance)
    }

    /**
     * Executes a failing force movement and hits/damages the player after.
     */
    @JvmStatic
    @JvmOverloads
    fun failWalk(
        player: Player,
        delay: Int,
        start: Location,
        end: Location,
        destination: Location,
        anim: Animation,
        speed: Int,
        hit: Int,
        message: String?,
        direction: Direction? = null,
        endAnimation: Animation? = null,
    ) {
        val approach = ticksToCycles(ceil(player.location.getDistance(start)).toInt())
        val travel = if (delay > 0) ticksToCycles(delay) else ticksToCycles(ceil(start.getDistance(end) / (speed * 0.1)).toInt())
        forceMove(player, start, end, approach, travel, direction, anim.id) {
            if (!alive(player)) return@forceMove
            player.properties.teleportLocation = destination
            if (endAnimation == Animation.RESET) resetAnimator(player)
            else if (endAnimation != null) animate(player, endAnimation, true)
            if (hit > 0) {
                player.impactHandler.disabledTicks = 0
                player.impactHandler.manualHit(player, hit, HitsplatType.NORMAL)
            }
            message?.let { sendMessage(player, it) }
        }
    }

    /**
     * Teleports player and deals damage after a delay on failure.
     */
    @JvmStatic
    fun fail(player: Player, delay: Int, destination: Location, anim: Animation?, hit: Int, message: String?) {
        val start = player.location
        fun land() {
            if (!alive(player) || player.location != start || player.properties.teleportLocation != null) return
            player.properties.teleportLocation = destination
            resetAnimator(player)
            if (hit > 0) {
                player.impactHandler.disabledTicks = 0
                impact(player, hit, HitsplatType.NORMAL)
            }
            if (!message.isNullOrEmpty()) sendMessage(player, message)
        }
        if (!alive(player)) return
        if (anim == null) return land()
        animate(player, anim, true)
        val duration = if (delay > 0) delay else animationDuration(anim)
        lock(player, duration + 1)
        submitWorldPulse(object : Pulse(duration, player) {
            override fun pulse(): Boolean {
                land()
                return true
            }
        })
    }

    /**
     * Forces player to walk with animation and gain XP.
     */
    @JvmStatic
    @JvmOverloads
    fun forceWalk(
        player: Player, courseIndex: Int, start: Location, end: Location, anim: Animation,
        speed: Int, experience: Double, message: String?, delay: Int = 0, direction: Direction? = null,
    ) {
        if (delay > 0) {
            val origin = player.location
            lock(player, delay + 1)
            queueScript(player, delay, QueueStrength.SOFT) {
                if (alive(player) && (player.location == origin || player.location == start)) forceWalk(player, courseIndex, start, end, anim, speed, experience, message, 0, direction)
                stopExecuting(player)
            }
            return
        }
        val approach = ticksToCycles(ceil(player.location.getDistance(start)).toInt())
        val travel = ticksToCycles(ceil(start.getDistance(end) / (speed * 0.1)).toInt())
        forceMove(player, start, end, approach, travel, direction, anim.id) {
            if (!alive(player)) return@forceMove
            message?.let { sendMessage(player, it) }
            if (experience > 0.0) player.skills.addExperience(Skills.AGILITY, experience, true)
            setObstacleFlag(player, courseIndex)
        }
    }

    @JvmStatic
    fun forceWalk(player: Player, courseIndex: Int, start: Location, end: Location, anim: Animation, speed: Int, experience: Double, message: String?, direction: Direction?) =
        forceWalk(player, courseIndex, start, end, anim, speed, experience, message, 0, direction)

    /**
     * Performs climbing movement.
     */
    @JvmStatic
    fun climb(player: Player, courseIndex: Int, animation: Animation, destination: Location, experience: Double, message: String?, delay: Int = 2) {
        lock(player, delay + 1)
        val origin = player.location
        animate(player, animation)
        queueScript(player, delay, QueueStrength.SOFT) {
            if (!alive(player) || player.location != origin || player.properties.teleportLocation != null) return@queueScript stopExecuting(player)
            message?.let { sendMessage(player, it) }
            if (experience > 0.0) rewardXP(player, Skills.AGILITY, experience)
            teleport(player, destination)
            setObstacleFlag(player, courseIndex)
            return@queueScript stopExecuting(player)
        }
    }

    /**
     * Performs walking animation over obstacle.
     */
    @JvmStatic
    fun walk(player: Player, courseIndex: Int, start: Location, end: Location, animation: Animation?, experience: Double, message: String?, infiniteRun: Boolean = false) {
        if (player.location != start) {
            player.pulseManager.run(object : MovementPulse(player, start) {
                override fun pulse(): Boolean {
                    walk(player, courseIndex, start, end, animation, experience, message, infiniteRun)
                    return true
                }
            }, PulseType.STANDARD)
            return
        }

        player.walkingQueue.reset()
        player.walkingQueue.addPath(end.x, end.y, !infiniteRun)

        val ticks = player.walkingQueue.queuedCount
        player.impactHandler.disabledTicks = ticks
        lock(player, 1 + ticks)

        registerLogoutListener(player, "agility") { p ->
            if (animation != null) p.appearance.setAnimations()
            if (!DeathTask.isDead(p) && p.location != end) p.location = start
        }

        animation?.let { player.appearance.setAnimations(it) }

        GameWorld.Pulser.submit(object : Pulse(ticks, player) {
            override fun pulse(): Boolean {
                animation?.let {
                    player.appearance.setAnimations()
                    refreshAppearance(player)
                }
                clearLogoutListener(player, "agility")
                if (!alive(player) || player.location != end || player.properties.teleportLocation != null) return true
                message?.let { sendMessage(player, it) }
                if (experience > 0.0) rewardXP(player, Skills.AGILITY, experience)
                setObstacleFlag(player, courseIndex)
                return true
            }
        })
    }

    /**
     * Flags obstacle as completed.
     */
    @JvmStatic
    fun setObstacleFlag(player: Player, courseIndex: Int) {
        if (courseIndex < 0) return
        if (alive(player)) player.getExtension<AgilityCourse>(AgilityCourse::class.java)?.flag(courseIndex)
    }

    /**
     * Handles the potential break of a mithril grapple after use.
     */
    @JvmStatic
    fun checkGrappleBreak(player: Player) {
        val ammo = player.equipment.get(EquipmentContainer.SLOT_ARROWS) ?: return
        if (ammo.id != Items.MITH_GRAPPLE_9419) return

        if (RandomFunction.random(25) == 0) {
            player.equipment.replace(null, EquipmentContainer.SLOT_ARROWS)

            val broken = Item(Items.MITH_GRAPPLE_9418)
            if (player.inventory.hasSpaceFor(broken)) {
                player.inventory.add(broken)
            } else {
                GroundItemManager.create(broken, player.location, player)
            }

            sendMessage(player, "${RED}After untying the rope, you find that your grapple is broken and useless.")
        }
    }

    /**
     * Called when a player falls into water after failing an Agility shortcut.
     * Extinguishes any temporary light source the player has.
     */
    @JvmStatic
    fun extinguishLightOnWater(player: Player) {
        val source = LightSources.getActiveLightSource(player) ?: return
        val lit = Item(source.litId)
        if (!player.inventory.remove(lit) && !player.equipment.remove(lit)) return
        if (source.emptyId > 0) player.inventory.add(Item(source.emptyId), player)
        sendMessage(player, "${RED}You fall into the water and your ${source.name.lowercase()} goes out!")
        // checkDarkArea(player)
    }
}
