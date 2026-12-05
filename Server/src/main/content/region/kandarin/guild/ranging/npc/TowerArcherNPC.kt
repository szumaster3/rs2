package content.region.kandarin.guild.ranging.npc

import core.api.getItemName
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Tower archer NPC.
 */
@Initializable
class TowerArcherNPC(
    id: Int = 0,
    location: Location? = null,
) : AbstractNPC(id, location) {
    var killedWithLongbow = false
        private set

    override fun getIds(): IntArray = intArrayOf(NPCs.GUILD_TOWERARCHER1_688, NPCs.GUILD_TOWERARCHER2_689, NPCs.GUILD_TOWERARCHER3_690, NPCs.GUILD_TOWERARCHER4_691)

    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any?,
    ): AbstractNPC = TowerArcherNPC(id, location)

    override fun startDeath(killer: Entity?) {
        startDeath(killer, null)
    }

    override fun startDeath(killer: Entity?, killingBlow: BattleState?) {
        killedWithLongbow = killingBlow?.style == CombatStyle.RANGE &&
            killingBlow.weapon?.let { getItemName(it.id).contains("longbow", ignoreCase = true) } == true
        super.startDeath(killer)
    }
}
