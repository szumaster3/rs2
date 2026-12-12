package content.minigame.barrows

import content.global.skill.summoning.familiar.Familiar
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.npc.NpcCollision
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the creatures of the Barrows catacombs.
 */
@Initializable
class BarrowsTunnelNPC(id: Int = -1, location: Location? = null) : AbstractNPC(id, location) {
    private var ticks = 0

    override fun construct(id: Int, location: Location, vararg objects: Any?): AbstractNPC =
        BarrowsTunnelNPC(id, location)

    override fun getIds(): IntArray = BarrowsEncounters.creatureIds.toList().toIntArray()

    override fun init() {
        super.init()
        if (id == NPCs.BARROWS_RAT_2032 || id == NPCs.BARROWS_SPIDER_2034) {
            setCollisionMode(NpcCollision.NONE)
        }
    }

    override fun setDefaultBehavior() {
        isAggressive = false
    }

    override fun tick() {
        ticks++
        if (ticks >= SEARCH_INTERVAL) {
            ticks = 0
            check()
        }
        super.tick()
    }

    private fun check() {
        if (!isActive || DeathTask.isDead(this) || inCombat()) return
        for (player in RegionManager.getLocalPlayers(this, AGGRO_RANGE)) {
            if (!BarrowsEncounters.isAlerted(player) || BarrowsEncounters.nearestCreature(player) !== this) continue
            BarrowsEncounters.consumeAlert(player)
            properties.combatPulse.attack(player)
            return
        }
    }

    override fun finalizeDeath(killer: Entity?) {
        super.finalizeDeath(killer)
        val player = when (killer) {
            is Player -> killer
            is Familiar -> killer.owner
            else -> return
        }
        if (location.z == 0 && BarrowsSession.isInside(location)) {
            BarrowsSession.recordCreatureKill(player, definition.combatLevel)
        }
    }

    private companion object {
        const val AGGRO_RANGE = 10
        const val SEARCH_INTERVAL = 1
    }
}
