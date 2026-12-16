package content.region.kandarin.port_khazard.quest.arena.npc

import content.data.Quests

import content.region.kandarin.port_khazard.quest.arena.dialogue.GeneralKhazardDialogue
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

@Initializable
class BouncerNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = BouncerNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.ARENA_BOUNCER_269)

    companion object {
        @JvmStatic
        fun spawnBouncer(player: Player) {
            val bouncer = BouncerNPC(NPCs.ARENA_BOUNCER_269)
            bouncer.location = location(2604, 3160, 0)
            bouncer.isWalks = true
            bouncer.isAggressive = true
            bouncer.isActive = false

            if (bouncer.asNpc() != null && bouncer.isActive && getAttribute(player, "spawn-bouncer", false)) {
                bouncer.properties.teleportLocation = bouncer.properties.spawnLocation
            }
            bouncer.isActive = true
            GameWorld.Pulser.submit(
                object : Pulse(2, bouncer) {
                    override fun pulse(): Boolean {
                        bouncer.init()
                        bouncer.attack(player)
                        return true
                    }
                },
            )
        }
    }

    override fun finalizeDeath(killer: Entity?) {
        if (killer is Player) {
            if (getQuestStage(killer, Quests.FIGHT_ARENA.questName) == 89) {
                setQuestStage(killer, Quests.FIGHT_ARENA.questName, 91)
                removeAttribute(killer, "spawn-bouncer")
                openDialogue(killer, GeneralKhazardDialogue())
            }
        }
        clear()
        super.finalizeDeath(killer)
    }
}
