package content.region.misthalin.lumbridge.quest.restless_ghost.npc

import content.data.Quests
import core.api.isQuestComplete
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.GameWorld.ticks
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

@Initializable
class RestlessGhostNPC(
    id: Int = 0,
    location: Location? = null,
) : AbstractNPC(id, location) {
    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any,
    ): AbstractNPC = RestlessGhostNPC(id, location)

    override fun init() {
        super.init()
        isWalks = false
        isNeverWalks = true
    }

    override fun isAttackable(
        entity: Entity,
        style: CombatStyle,
        message: Boolean,
    ): Boolean = false

    override fun isHidden(player: Player): Boolean =
        respawnTick > ticks || isQuestComplete(player, Quests.THE_RESTLESS_GHOST.questName)

    override fun getIds(): IntArray = intArrayOf(NPCs.GHOSTX_457)
}
