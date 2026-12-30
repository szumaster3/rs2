package content.global.skill.hunter

import core.api.getPathableRandomLocalCoordinate
import core.api.sendGraphics
import core.api.teleport
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.world.GameWorld
import core.game.world.map.Location
import core.tools.RandomFunction

/**
 * Represents a Hunter NPC used in the Hunter skill.
 * Handles imp behaviour including periodic teleporting.
 * @author Vexia
 */
class HunterNPC(
    id: Int = 0,
    location: Location? = null,
    private val trap: Traps? = null,
    private val target: TrapNode? = null,
) : AbstractNPC(id, location) {
    init {
        isWalks = true
    }

    override fun construct(id: Int, location: Location, vararg objects: Any?): AbstractNPC {
        val type = Traps.values().first { it.forNpc(id) != null }
        return HunterNPC(id, location, type, type.forNpc(id))
    }

    override fun getIds(): IntArray =
        Traps.values().flatMap { it.nodes.flatMap { node -> node.npcIds.toList() } }.distinct().toIntArray()

    override fun updateLocation(last: Location?) {
        val type = trap ?: return
        val wrapper = type.getByHook(location) ?: return
        type.catchNpc(wrapper, this)
    }

    override fun getMovementDestination(): Location? {
        val type = trap ?: return super.getMovementDestination()
        val hooks = type.getHooks()
        if (hooks.isEmpty() || RandomFunction.random(170) > 5) return super.getMovementDestination()
        val hook = hooks.filter {
            it.wrapper.scenery.location.withinDistance(location, 24) && target?.canCatch(it.wrapper, this) == true &&
                (type != Traps.NET_TRAP || type.settings.canCatch(it.wrapper, this))
        }.randomOrNull()
        return hook?.chanceLocation ?: super.getMovementDestination()
    }

    override fun handleDrops(p: Player?, killer: Entity?) {
        if (getAttribute("hunter", 0) < GameWorld.ticks) super.handleDrops(p, killer)
    }

    override fun tick() {
        super.tick()
        if (trap != Traps.IMP_BOX) return
        val now = GameWorld.ticks.toLong()
        if (now < getAttribute("imp:next_teleport", 0L)) return
        setAttribute("imp:next_teleport", now + RandomFunction.random(30, 120) * 1000L / 600L)
        if (RandomFunction.random(100) >= 25) return
        val spawn = properties.spawnLocation ?: return
        val dest = getPathableRandomLocalCoordinate(this, walkRadius, spawn, 3)
        if (dest == location) return
        sendGraphics(1119, location)
        teleport(this, dest, TeleportManager.TeleportType.INSTANT)
        properties.combatPulse.stop()
        removeAttribute("combat-time")
        walkingQueue.reset()
        face(null)
        setAttribute("no_combat", GameWorld.ticks + 5)
    }
}
