package content.global.activity.phoenix_lair

import content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.build.DynamicRegion
import core.game.world.map.zone.MapZone
import core.game.world.map.zone.RegionZone
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction
import shared.consts.Items

class PhoenixInstance private constructor(private val player: Player) {
    private val regions = DynamicRegion.create(ZoneBorders(3456, 5184, 3584, 5248))
    private val west = regions[0]
    val east = regions[1]
    private val originalPyre = getVarbit(player, PhoenixActivity.PYRE_STATE)
    private val trees = mutableListOf<Scenery>()

    fun local(tile: Location): Location = west.baseLocation.transform(tile.x - 3456, tile.y - 5184, tile.z)

    fun inChamber() = player.location.regionId == east.id &&
        player.location.x - east.baseLocation.x in 1..31 && player.location.y - east.baseLocation.y in 0..30

    private fun populate() {
        val sites = InPyreNeed.TREE_LOCATION_MAP.map(::local)
        val existing = sites.associateWith { RegionManager.getObject(it)?.id }
        val missing = InPyreNeed.TREE_SCENERY_ID.filterNot { it in existing.values }
        val available = sites.filterNot { existing[it] in InPyreNeed.TREE_SCENERY_ID }.shuffled()
        missing.zip(available).forEach { (id, tile) -> trees.add(addScenery(id, tile, 0, 10)) }
        val guards = InPyreNeed.REBORN_WARRIOR_ID.filter { it in 8557..8568 }
        for (tile in InPyreNeed.NPC_RESPAWNS) {
            NPC.create(guards.random(), local(tile)).apply {
                init()
                isRespawn = false
                isAggressive = true
                isWalks = true
            }
        }
    }

    private fun watch() {
        registerLogoutListener(player, KEY) {
            it.location = InPyreNeed.CAVE_EXIT_LOCATION
            close()
        }
        GameWorld.Pulser.submit(object : Pulse(1) {
            private var entered = false
            private var remaining = 30

            override fun pulse(): Boolean {
                if (get(player) !== this@PhoenixInstance) return true
                if (player.isActive && regions.any { it.id == player.location.regionId }) {
                    entered = true
                    return false
                }
                if (!entered && player.isActive && --remaining > 0) return false
                clearLogoutListener(player, KEY)
                close()
                return true
            }
        })
    }

    private fun close() {
        if (get(player) !== this) return
        player.removeAttribute(KEY)
        PhoenixActivity.leave(player)
        setVarbit(player, PhoenixActivity.PYRE_STATE, originalPyre)
        trees.forEach { removeScenery(it) }
        regions.forEach { it.isPermanent = false }
        // Wait for the player's scene graph to detach from both halves.
        GameWorld.Pulser.submit(object : Pulse(1) {
            override fun pulse() = west.flagInactive(false)
        })
    }

    companion object {
        private const val KEY = "phoenix:instance"
        fun get(player: Player): PhoenixInstance? = player.getAttribute(KEY)

        fun enter(player: Player, skip: Boolean = false) {
            if (get(player) != null || !PhoenixActivity.eligible(player)) return
            val pending = PhoenixActivity.pending(player)
            if (!pending && !PhoenixActivity.canStart(player)) return
            val instance = PhoenixInstance(player)
            player.setAttribute(KEY, instance)
            try {
                instance.west.link(instance.east)
                val zone = object : MapZone("Phoenix Lair", true, ZoneRestriction.CANNON) {}
                instance.regions.forEach {
                    it.isPermanent = true
                    it.toggleMulticombat()
                    it.regionZones.add(RegionZone(zone, it.borders))
                }
                instance.watch()
                setVarbit(player, PhoenixActivity.PYRE_STATE, 0)
                when {
                    pending -> {
                        PhoenixActivity.restoreEncounter(player)
                        player.properties.teleportLocation = instance.east.baseLocation.transform(13, 20, 0)
                    }
                    skip -> {
                        if (!removeItem(player, Item(Items.PHOENIX_QUILL_14616, PhoenixActivity.SKIP_COST))) {
                            clearLogoutListener(player, KEY)
                            instance.close()
                            return
                        }
                        PhoenixSpawnCutscene(player).start(true)
                    }
                    else -> {
                        instance.populate()
                        player.properties.teleportLocation = instance.west.baseLocation.transform(5, 34, 0)
                    }
                }
            } catch (error: Exception) {
                clearLogoutListener(player, KEY)
                instance.close()
                throw error
            }
        }
    }
}
