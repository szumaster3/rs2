package content.region.kandarin.east_ardougne.quest.sheep_herder.npc

import core.game.interaction.MovementPulse
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.path.Pathfinder

/**
 * Represents the HerderSheepNPC.
 */
class HerderSheepNPC(id: Int, val spawnLocation: Location) : NPC(id, spawnLocation) {
    var ticksTilReturn = 0

    init {
        isNeverWalks = false
        unlock()
        isRespawn = true
    }

    override fun handleTickActions() {
        if (getAttribute("sheep-herder:poisoning", false)) return
        if (getAttribute("recently-prodded", false)) {
            if (location.withinDistance(Location.create(2593, 3362, 0), 2)) {
                properties.teleportLocation = Location.create(2599, 3360, 0)
            }
            if (ticksTilReturn < GameWorld.ticks) {
                sendChat("Baa")
                moveTo(spawnLocation)
                removeAttribute("recently-prodded")
            }
        } else if (nextWalk < GameWorld.ticks && !pulseManager.hasPulseRunning()) {
            setNextWalk()
            val to = getMovementDestination()
            if (canMove(to)) Pathfinder.find(this, to, true, Pathfinder.DIRECT).walkValidated(this)
        }
    }

    fun moveTo(destination: Location) {
        pulseManager.run(object : MovementPulse(this, destination) {
            override fun pulse(): Boolean = true
        })
    }

    override fun finalizeDeath(killer: Entity) {
        super.finalizeDeath(killer)
        respawnTick = GameWorld.ticks + 100
    }
}
