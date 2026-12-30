package content.global.skill.hunter

import core.api.Event
import core.api.LoginListener
import core.api.LogoutListener
import core.api.setVarbit
import core.game.event.EventHook
import core.game.event.TickEvent
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.map.Location

/**
 * Tracks active traps and pits for one player and clears them on logout.
 * @author Vexia
 */
class HunterManager : LoginListener, LogoutListener, EventHook<TickEvent> {
    private lateinit var player: Player
    val traps = mutableListOf<TrapWrapper>()

    /**
     * Identifies one placement so an old timeout cannot clear a newly armed pit.
     */
    class PitReservation(val location: Location)

    val pits = mutableMapOf<Int, PitReservation>()
    val uid: Int get() = player.name.hashCode()
    val maximumTraps: Int get() = 1 + player.skills.getStaticLevel(Skills.HUNTER).coerceIn(0, 80) / 20

    override fun login(player: Player) {
        val manager = HunterManager()
        manager.player = player
        player.hook(Event.Tick, manager)
        player.setAttribute(KEY, manager)
    }

    override fun logout(player: Player) {
        val manager = player.getAttribute<HunterManager>(KEY) ?: return
        manager.traps.removeAll { it.type.settings.clear(it, 0) }
        manager.pits.keys.forEach { setVarbit(player, it, 0) }
        manager.pits.clear()
        player.removeAttribute(KEY)
    }

    override fun process(entity: Entity, event: TickEvent) {
        traps.removeAll { it.cycle() }
    }

    fun register(trap: Traps, node: Node, scenery: Scenery) {
        val wrapper = TrapWrapper(player, trap, scenery)
        trap.settings.reward(player, node, wrapper)
        wrapper.hook = trap.addHook(wrapper)
        traps.add(wrapper)
    }

    fun deregister(wrapper: TrapWrapper) = traps.remove(wrapper)

    fun isOwner(scenery: Scenery?) = getWrapper(scenery) != null

    fun getWrapper(scenery: Scenery?): TrapWrapper? =
        if (scenery == null) null else traps.firstOrNull { it.scenery === scenery || it.secondary === scenery }

    fun exceedsTrapLimit(trap: Traps): Boolean =
        trap.settings.exceedsLimit(player) || traps.size + pits.size >= maximumTraps

    companion object {
        private const val KEY = "hunter-manager"

        fun getInstance(player: Player): HunterManager = player.getAttribute(KEY)
    }
}
