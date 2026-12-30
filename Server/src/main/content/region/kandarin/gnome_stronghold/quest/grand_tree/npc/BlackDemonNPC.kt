package content.region.kandarin.gnome_stronghold.quest.grand_tree.npc

import content.data.Quests

import core.api.getQuestStage
import core.api.location
import core.api.setQuestStage
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Black Demon NPC.
 *
 * # Relations
 * [The Grand Tree][content.region.kandarin.gnome_stronghold.quest.grand_tree.TheGrandTree]
 */
@Initializable
class BlackDemonNPC(
    id: Int = 0,
    location: Location? = null,
) : AbstractNPC(id, location) {
    override fun construct(
        id: Int,
        location: Location?,
        vararg objects: Any?,
    ): AbstractNPC = BlackDemonNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.BLACK_DEMON2_4702)

    companion object {
        fun spawnBlackDemon(player: Player) {
            val demon = BlackDemonNPC(NPCs.BLACK_DEMON2_4702)
            demon.location = location(2476, 9864, 0).transform(Direction.EAST, 0)
            demon.isWalks = false
            demon.isAggressive = true
            demon.isActive = false

            if (demon.asNpc() != null && demon.isActive) {
                demon.properties.teleportLocation = demon.properties.spawnLocation
            }
            demon.isActive = true
            GameWorld.Pulser.submit(
                object : Pulse(0, demon) {
                    override fun pulse(): Boolean {
                        demon.init()
                        demon.attack(player)
                        return true
                    }
                },
            )
        }
    }

    override fun finalizeDeath(killer: Entity?) {
        if (killer is Player && killer.location.getRegionId() == 9882 &&
            getQuestStage(killer, Quests.THE_GRAND_TREE.questName) == 70
        ) {
            setQuestStage(killer, Quests.THE_GRAND_TREE.questName, 98)
        }
        this.isRespawn = false
        clear()
        super.finalizeDeath(killer)
    }
}
