package content.region.kharidian_desert.al_kharid.npc

import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the AlKharidWarriorNPC.
 * @author Ceikry
 */
@Initializable
class AlKharidWarriorNPC(id: Int = NPCs.AL_KHARID_WARRIOR_18, location: Location? = null) : AbstractNPC(id, location, true) {
    private var target: Player? = null
    private val supportRange: Int = 5

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = AlKharidWarriorNPC(id, location)

    override fun tick() {
        target?.let { player ->
            if (!player.isActive || player.isInvisible || DeathTask.isDead(player) || !canPursue(player)) {
                target = null
            } else if (isActive && !isInvisible && !DeathTask.isDead(this) &&
                !locks.isInteractionLocked() && !inCombat() && !properties.combatPulse.isAttacking) {
                attack(player)
            }
        }
        super.tick()
    }

    override fun finalizeDeath(killer: Entity?) {
        target = null
        super.finalizeDeath(killer)
    }

    override fun attack(node: Node?) {
        if (node is Player) {
            target = node
        }
        super.attack(node)
    }

    override fun onImpact(entity: Entity?, state: BattleState?) {
        if (entity is Player && entity.isActive && !DeathTask.isDead(entity)) {
            if (target == null) {
                target = entity
                val localNPC = RegionManager.getLocalNpcs(this, supportRange)
                localNPC.forEach { npc ->
                    if (npc.id == NPCs.AL_KHARID_WARRIOR_18 && npc != this && npc.isActive &&
                        !npc.isInvisible && !DeathTask.isDead(npc) && !npc.locks.isInteractionLocked() &&
                        !npc.properties.combatPulse.isAttacking && npc.canPursue(entity)) {
                        npc.sendChat("Brother, I will help thee with this infidel!")
                        npc.attack(entity)
                    }
                }
            }
        }
        super.onImpact(entity, state)
    }

    override fun getIds(): IntArray = ID

    companion object {
        private val ID = intArrayOf(NPCs.AL_KHARID_WARRIOR_18)
    }
}
