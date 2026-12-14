package content.region.fremennik.rellekka.npc

import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.npc.agg.AggressiveBehavior
import core.game.node.entity.npc.agg.AggressiveHandler
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.NPCs

/**
 * Handles the Rock Crab NPC.
 * @author Vexia
 */
@Initializable
class RockCrabNPC(id: Int = -1, location: Location? = null) : AbstractNPC(id, location, false) {

    init {
        if (id != -1 && location != null) {
            aggressiveHandler = AggressiveHandler(this, AGGRO_BEHAVIOR)
            isAggressive = true
            isWalks = false
        }
    }

    override fun onAttack(target: Entity) {
        if (target is Player && id == originalId) awaken()
    }

    private fun awaken() {
        val activeId = when (originalId) {
            NPCs.ROCKS_1266 -> NPCs.HORROR_ROCKCRAB_1265
            NPCs.ROCKS_1268 -> NPCs.HORROR_ROCKCRAB_SMALL_1267
            NPCs.BOULDER_2453 -> NPCs.GIANT_ROCKCRAB_2452
            NPCs.DAGANNOTH_ROCK_LOBSTER_2X2_LOC_2890 -> NPCs.DAGANNOTH_ROCK_LOBSTER_2X2_2889
            else -> return
        }
        transform(activeId)
    }

    override fun handleTickActions() {
        super.handleTickActions()
        if (inCombat()) return

        if (id == originalId) {
            if (!isInvisible && RegionManager.getLocalPlayers(this, 3).isNotEmpty()) awaken()
        } else if (isInvisible || RegionManager.getLocalPlayers(this, 12).none { it.location.getDistance(location) <= 12.0 }) {
            reTransform()
            walkingQueue.reset()
            isWalks = false
        }
    }

    override fun sendImpact(state: BattleState) {
        val hit = state.estimatedHit
        if ((hit >= 3 && RandomFunction.random(30) != 5) || (hit == 2 && RandomFunction.random(30) != 5)) {
            state.estimatedHit = 0
        }
    }

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC {
        return RockCrabNPC(id, location)
    }

    override fun getIds(): IntArray = intArrayOf(
        NPCs.ROCKS_1266,
        NPCs.ROCKS_1268,
        NPCs.BOULDER_2453,
        NPCs.DAGANNOTH_ROCK_LOBSTER_2X2_LOC_2890
    )

    companion object {
        private val AGGRO_BEHAVIOR = object : AggressiveBehavior() {
            override fun ignoreCombatLevelDifference(): Boolean = true

            override fun canSelectTarget(entity: Entity, target: Entity): Boolean {
                return target is Player &&
                        super.canSelectTarget(entity, target) &&
                        entity.location.withinDistance(target.location, 3)
            }
        }
    }
}
