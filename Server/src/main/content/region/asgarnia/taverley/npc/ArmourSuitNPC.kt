package content.region.asgarnia.taverley.npc

import core.api.addScenery
import core.api.sendMessage
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.map.Location
import core.game.world.map.RegionManager.getObject
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Suit of Armour NPC used in Taverley Dungeon.
 * @author Emperor
 */
@Initializable
class ArmourSuitNPC(
    id: Int = NPCs.SUIT_OF_ARMOUR_453,
    location: Location? = null
) : AbstractNPC(id, location) {

    /**
     * Counter used to determine how long the suit has been active.
     */
    private var clearTime = 0
    private var originalScenery: Scenery? = null

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC =
        ArmourSuitNPC(id, location)

    override fun handleTickActions() {
        super.handleTickActions()
        if (++clearTime >= 100 || (!properties.combatPulse.isAttacking && !inCombat())) {
            clear()
        }
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.SUIT_OF_ARMOUR_453)

    override fun clear() {
        super.clear()
        unregister()
        originalScenery?.let { addScenery(it) }
        originalScenery = null
    }

    /**
     * Registers this suit in the active/used locations sets.
     */
    private fun register() {
        activeSuits.add(this)
        originalScenery?.let { spawnedLocations.add(it.location) }
    }

    /**
     * Removes this suit from tracking sets.
     */
    private fun unregister() {
        activeSuits.remove(this)
        originalScenery?.let { spawnedLocations.remove(it.location) }
    }

    companion object {
        private const val MAX_SPAWNED = 2

        /**
         * Fixed locations where armour suits may spawn.
         */
        private val spawnLocations = arrayOf(
            Location.create(2887, 9829, 0),
            Location.create(2887, 9832, 0)
        )

        /**
         * Currently active armour suits.
         */
        val activeSuits = mutableSetOf<ArmourSuitNPC>()

        /**
         * Locations already occupied by spawned suits.
         */
        private val spawnedLocations = mutableSetOf<Location>()

        /**
         * Spawns a suit near the player and attacks them.
         */
        @JvmStatic
        fun spawnArmourSuit(player: Player) {
            if (activeSuits.size >= MAX_SPAWNED) return

            val scenery = spawnLocations.asSequence()
                .filter { it !in spawnedLocations }
                .mapNotNull { getObject(it.z, it.x, it.y, shared.consts.Scenery.SUIT_OF_ARMOUR_32292) }
                .firstOrNull() ?: return
            val original = Scenery(scenery)
            if (!SceneryBuilder.remove(scenery)) return

            ArmourSuitNPC(NPCs.SUIT_OF_ARMOUR_453, original.location).apply {
                originalScenery = original
                setRespawn(false)
                init()
                register()
                properties.combatPulse.attack(player)
            }
            sendMessage(player, "Suddenly, the suit of armour comes to life!")
        }
    }
}
