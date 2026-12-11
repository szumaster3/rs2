package content.global.random

import content.data.GameAttributes
import content.global.random.event.surprise_exam.PatternRecognitionNPC
import core.api.*
import core.api.utils.WeightBasedTable
import core.game.interaction.MovementPulse
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.impl.PulseType
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.agg.AggressiveBehavior
import core.game.node.entity.npc.agg.AggressiveHandler
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.path.Pathfinder
import core.game.world.update.flag.context.Graphics
import core.tools.colorize
import core.tools.secondsToTicks
import core.tools.ticksToCycles
import shared.consts.Sounds
import kotlin.math.ceil
import kotlin.math.min
import kotlin.random.Random
import kotlin.reflect.full.createInstance

/**
 * Handles random event NPC.
 * @author Ceikry
 */
abstract class RandomEventNPC(
    id: Int,
) : NPC(id) {

    /**
     * Enables movement blocking for both players and NPCs.
     */
    open val fullBlock: Boolean = false

    /**
     * Enables movement blocking for players that can see this NPC.
     */
    open val blockPlayers: Boolean get() = fullBlock

    /**
     * Enables movement blocking for other NPCs.
     */
    open val blockNpcs: Boolean get() = fullBlock

    /**
     * Enables projectile blocking independently of the movement rules.
     */
    open val blockLineOfSight: Boolean get() = fullBlock

    override fun blocksPlayers(): Boolean = (collisionMode == null && blockPlayers) || super.blocksPlayers()

    override fun blocksNpcs(): Boolean = (collisionMode == null && blockNpcs) || super.blocksNpcs()

    override fun blocksLineOfSight(): Boolean = (collisionMode == null && blockLineOfSight) || super.blocksLineOfSight()

    lateinit var player: Player
    abstract var loot: WeightBasedTable?
    var spawnLocation: Location? = null
    private val smokeGraphics = Graphics(shared.consts.Graphics.SMOKEPUFF_2_86)
    var initialized = false
    var finalized = false
    var timerPaused = false
    var ticksLeft = secondsToTicks(180)

    open fun create(
        player: Player,
        loot: WeightBasedTable? = null,
        type: String = "",
    ): RandomEventNPC {
        val event = this::class.createInstance()
        if (event is PatternRecognitionNPC) event.type = type
        event.loot = loot
        event.player = player
        event.spawnLocation = RegionManager.getSpawnLocation(player, this)
        return event
    }

    open fun terminate() {
        pulseManager.clear(PulseType.STANDARD)
        if (initialized && !finalized) {
            poofClear(this)
            playGlobalAudio(this.location, Sounds.SMOKEPUFF_1930, ticksToCycles(1))
        }
        finalized = true
    }

    open fun follow() {
        pulseManager.run(
            (object : MovementPulse(this, player, Pathfinder.DIRECT) {
                override fun pulse(): Boolean {
                    face(player)
                    return false
                }
            }),
            PulseType.STANDARD,
        )
    }

    override fun tick() {
        super.tick()
        if (player.getAttribute<RandomEventNPC?>("re-npc", null) != this) {
            terminate()
            return
        }
        if (!getAttribute(player, GameAttributes.RE_PAUSE, false)) {
            ticksLeft--
        }

        if (!pulseManager.hasPulseRunning() && !finalized) {
            follow()
        }
        if (!player.isActive || !withinDistance(player, location, 8)) {
            terminate()
        }
        if (ticksLeft <= 0 && initialized) {
            onTimeUp()
            initialized = false
        }
    }

    override fun init() {
        initialized = true
        finalized = false
        timerPaused = false
        spawnLocation ?: terminate()
        location = spawnLocation!!
        player.interfaceManager.close()
        player.setAttribute("re-npc", this)
        super.init()
        super.aggressiveHandler = AggressiveHandler(this, object : AggressiveBehavior() {
            override fun canSelectTarget(entity: Entity, target: Entity): Boolean {
                return target == player
            }
        })
    }

    open fun onTimeUp() {
        noteAndTeleport()
        terminate()
    }

    fun noteAndTeleport() {
        player.pulseManager.clear()
        for (item in player.inventory.toArray()) {
            if (item == null) continue
            if (item.definition.isUnnoted) {
                removeItem(player, item)
                addItem(player, item.noteChange, item.amount)
            }
        }
        if (Random.nextBoolean()) {
            teleport(player, Location.create(3197, 3223, 0))
        } else {
            teleport(player, Location.create(3212, 9620, 0))
        }
        player.graphics(smokeGraphics)
    }

    override fun clear() {
        super.clear()
        if (player.getAttribute<RandomEventNPC?>("re-npc", null) == this) player.removeAttribute("re-npc")
    }

    abstract fun talkTo(npc: NPC)

    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean {
        if (entity != player) {
            if (entity is Player) {
                sendMessage(entity, "It isn't interested in fighting you.") //TODO authentic message
            }
            return false
        }
        return super.isAttackable(entity, style, message)
    }
}
