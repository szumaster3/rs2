package content.region.fremennik.waterbirth_island.waterbirth_dungeon

import content.region.fremennik.waterbirth_island.waterbirth_dungeon.npc.DagannothKingNPC
import content.region.fremennik.waterbirth_island.waterbirth_dungeon.npc.DagannothSpawnEggNPC
import content.region.fremennik.waterbirth_island.waterbirth_dungeon.npc.SpinolypNPC
import core.api.playAudio
import core.api.sendMessage
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.npc.NpcCollision
import core.game.node.entity.skill.Skills
import core.game.node.entity.player.Player
import core.game.node.scenery.SceneryBuilder
import core.game.world.GameWorld.ticks
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Animation
import core.plugin.ClassScanner.definePlugin
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.minutesToTicks
import shared.consts.NPCs

/**
 * @author Vexia (original WaterBirthDungeonZone)
 * @author Vexia (original WaterBirthDungeonZone.DungeonOptionHandler)
 */
@Initializable
class WaterbirthDungeon : Plugin<Any?> {

    init {
        definePlugin(DoorSupportNPC())
        definePlugin(SpinolypNPC())
        definePlugin(DagannothKingNPC())
        definePlugin(DagannothSpawnEggNPC())
    }

    override fun newInstance(arg: Any?): Plugin<Any?> {
        DoorSupportLocation.ALL.forEach { location ->
            RegionManager.getObject(location)?.let { SceneryBuilder.remove(it) }
        }
        return this
    }

    override fun fireEvent(identifier: String, vararg args: Any): Any? = null

    /**
     * Handles door support NPC logic.
     * @author Vexia
     */
    class DoorSupportNPC : AbstractNPC {

        private var respawnTick: Long? = null

        val isDestroyed: Boolean
            get() = respawnTick != null

        constructor() : super(-1, null, false)
        constructor(id: Int, location: Location?) : super(id, location, false)

        override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC =
            DoorSupportNPC(id, location)

        override fun init() {
            super.init()
            configureDoor()
            collisionMode = NpcCollision.NORMAL
        }

        private fun configureDoor() {
            setWalks(false)
            setNeverWalks(true)
            setAggressive(false)
            setCombatRange(0)
            properties.deathAnimation = Animation(-1)
            skills.setStaticLevel(Skills.HITPOINTS, 1)
            skills.setLevel(Skills.HITPOINTS, 1)
            walkingQueue.reset()
        }

        override fun handleTickActions() {
            respawnTick?.takeIf { it <= ticks }?.let {
                transform(originalId)
                configureDoor()
                collisionMode = NpcCollision.NORMAL
                respawnTick = null
            }
        }

        override fun face(entity: Entity?): Boolean = false
        override fun faceLocation(location: Location?): Boolean = false
        override fun canStartCombat(victim: Entity): Boolean = false

        override fun checkImpact(state: BattleState) {
            state.estimatedHit = if (isDestroyed) 0 else 1
            walkingQueue.reset()
        }

        override fun finalizeDeath(killer: Entity) {
            if (isDestroyed) return
            respawnTick = ticks + minutesToTicks(1).toLong()
            animator.reset()
            walkingQueue.reset()
            transform(originalId + 1)
            collisionMode = NpcCollision.NONE
            if (killer is Player) playAudio(killer, 1071)
        }

        override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean {
            if (isDestroyed || id != originalId) return false

            if (entity.location.getDistance(location) <= 3) {
                if (message && entity is Player) {
                    sendMessage(entity, "This door does not seem to be openable from this side...")
                }
                return false
            }
            return style != CombatStyle.MELEE
        }

        override fun getIds(): IntArray = IDS

        companion object {
            val IDS = intArrayOf(
                NPCs.DAGANNOTH_WEAK_DOOR_SOUTH_2440,
                NPCs.DAGANNOTH_WEAK_DOOR_WEST_2443,
                NPCs.DAGANNOTH_WEAK_DOOR_NORTH_2446
            )
        }
    }

    /**
     * Represents the door support locations.
     */
    object DoorSupportLocation {
        val NORTH: Location  = Location.create(2545, 10145, 0)
        val WEST:  Location  = Location.create(2542, 10143, 0)
        val SOUTH: Location  = Location.create(2545, 10141, 0)

        val ALL = setOf(NORTH, WEST, SOUTH)
    }
}