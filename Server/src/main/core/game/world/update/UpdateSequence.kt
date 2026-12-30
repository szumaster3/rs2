package core.game.world.update

import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.world.map.RegionManager
import core.game.world.repository.InitializingNodeList
import core.game.world.repository.Repository
import core.integration.grafana.Grafana
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.PlayerContext

/**
 * The entity update sequence.
 * @author Emperor
 */
class UpdateSequence {
    var lobbyList: List<Player>? = null
    var playersList: List<Player>? = null
    var npcList: List<NPC>? = null

    /**
     * Starts the update sequence.
     * @return `True` if we should continue.
     */
    fun start() {
        lobbyList = Repository.lobbyPlayers
        playersList = renderablePlayers
        npcList = Repository.npcs.snapshot()
        // Welcome screen has no active scene UI; reset inbound throttling without ticking gameplay.
        lobbyList!!.forEach { java.util.Arrays.fill(it.opCounts, 0.toByte()) }

        var npcTickStart = System.currentTimeMillis()
        npcList!!.forEach { if (it.isActive) it.tick() }
        Grafana.npcTickTime = (System.currentTimeMillis() - npcTickStart).toInt()

        var playerTickStart = System.currentTimeMillis()
        renderablePlayers.forEach(Player::tick)
        Grafana.playerTickTime = (System.currentTimeMillis() - playerTickStart).toInt()
    }

    /**
     * Runs the updating part of the sequence.
     */
    fun run() {
        var playerRenderStart = System.currentTimeMillis()
        renderablePlayers.forEach(Player::update)
        Grafana.playerRenderTime = (System.currentTimeMillis() - playerRenderStart).toInt()
    }

    /**
     * Ends the sequence, calls the [Entity.reset] method.
     */
    fun end() {
        playersList!!.forEach(Player::reset)
        npcList!!.forEach { if (it.isActive) it.reset() }
        renderablePlayers.sync()
        RegionManager.pulse()
        GroundItemManager.pulse()
    }

    /**
     * Terminates the update sequence.
     */
    fun terminate() {
    }

    companion object {
        /**
         * The list of active players.
         */
        @JvmStatic
        val renderablePlayers = InitializingNodeList<Player>()

    }
}
