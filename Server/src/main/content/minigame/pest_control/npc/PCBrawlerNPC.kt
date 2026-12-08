package content.minigame.pest_control.npc

import content.minigame.pest_control.PestControlSession
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.world.map.Location
import shared.consts.NPCs

/**
 * Handles the pest control brawler NPCs.
 *
 * @author Emperor
 */
class PCBrawlerNPC @JvmOverloads constructor(id: Int = NPCs.PEST_BRAWLER_1_3772, location: Location? = null) : AbstractNPC(id, location) {
    private var session: PestControlSession? = null

    override fun init() {
        isAggressive = true
        super.init()
        definition.combatDistance = 1
        walkRadius = 64
        combatRange = 0
        properties.combatPulse.style = CombatStyle.MELEE
        session = getExtension(PestControlSession::class.java)
    }

    override fun onImpact(entity: Entity?, state: BattleState?) {
        super.onImpact(entity, state)
        if (entity is Player && state != null) {
            session?.addZealGained(entity, maxOf(0, state.estimatedHit) + maxOf(0, state.secondaryHit))
        }
    }

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = PCBrawlerNPC(id, location)

    override fun getIds(): IntArray = IDS.copyOf()

    companion object {
        internal val IDS = intArrayOf(NPCs.PEST_BRAWLER_1_3772, NPCs.PEST_BRAWLER_2_3773, NPCs.PEST_BRAWLER_3_3774, NPCs.PEST_BRAWLER_4_3775, NPCs.PEST_BRAWLER_5_3776)
    }
}

/**
 * Prevents entities from stacking with a Brawler in multiway combat.
 */
class BrawlerBehavior : NPCBehavior(*PCBrawlerNPC.IDS) {
    override fun blocksStacking(self: NPC, mover: Entity): Boolean = self is PCBrawlerNPC
}
