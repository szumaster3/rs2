package content.region.kandarin.piscatoris.quest.in_pyre_need.plugin

import content.data.Quests
import content.data.GameAttributes
import content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction

/**
 * Shared quest area. Daily encounters run in PhoenixInstance.
 */
class PhoenixLair : MapArea {

    private val spawnedNPC = mutableListOf<NPC>()
    private val currentTreeLocations = mutableMapOf<Int, Location>()

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(ZoneBorders.forRegion(13905), ZoneBorders.forRegion(14161))
    override fun getRestrictions(): Array<ZoneRestriction> = arrayOf(ZoneRestriction.CANNON)

    init {
        respawnTreesGlobal()
    }

    private fun respawnAllTrees() {
        val locationsPool = InPyreNeed.TREE_LOCATION_MAP.toMutableSet()

        InPyreNeed.TREE_SCENERY_ID.forEach { treeId ->
            currentTreeLocations[treeId]?.let { oldLoc ->
                removeScenery(Scenery(treeId, oldLoc))
                locationsPool.add(oldLoc)
            }

            val newLoc = locationsPool.random()
            locationsPool.remove(newLoc)

            addScenery(treeId, newLoc, 0, 10)
            currentTreeLocations[treeId] = newLoc
        }
    }

    private fun respawnTreesGlobal() {
        respawnAllTrees()
    }

    override fun areaEnter(entity: Entity) {
        if (entity !is Player) return
        val player = entity.asPlayer()

        if (isQuestComplete(player, Quests.IN_PYRE_NEED.questName)) return
        if (!spawnedNPC.any { it.id == InPyreNeed.WOUNDED_PHOENIX_ID.id }) {
            val wounded = InPyreNeed.WOUNDED_PHOENIX_ID

            wounded.apply {
                isNeverWalks = true
                isWalks = false
                isAggressive = false
                isRespawn = false
            }

            wounded.init()
            registerLogoutListener(player, InPyreNeed.LOGOUT_LISTENER) {
                wounded.clear()
                spawnedNPC.remove(wounded)
            }

            spawnedNPC.add(wounded)
        }

        val npcIdsToSpawn = InPyreNeed.NON_HOSTILE_IDS
        if (spawnedNPC.none { it.id in npcIdsToSpawn }) InPyreNeed.NPC_RESPAWNS.forEach { location ->
            val npcId = npcIdsToSpawn.random()
            val npc = NPC.create(npcId, location)

            npc.apply {
                isNeverWalks = false
                isWalks = true
                isRespawn = true
                isAggressive = false
            }

            npc.init()

            spawnedNPC.add(npc)
        }

        player.setAttribute(GameAttributes.PHOENIX_LAIR_VISITED, true)
    }

    override fun areaLeave(entity: Entity, logout: Boolean) {
        super.areaLeave(entity, logout)

        if (entity !is Player) return
        if (RegionManager.getLocalPlayers(entity, 128).none { it !== entity && it.location.regionId in listOf(13905, 14161) }) {
            spawnedNPC.forEach { it.clear() }
            spawnedNPC.clear()
        }

        clearLogoutListener(entity, InPyreNeed.LOGOUT_LISTENER)
        if (!logout) clearLogoutListener(entity, "phoenix-lair-exit")
    }
}
