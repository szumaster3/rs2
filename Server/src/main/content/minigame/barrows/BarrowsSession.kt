package content.minigame.barrows

import core.api.*
import core.cache.def.impl.NPCDefinition
import core.game.component.Component
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import shared.consts.Components
import shared.consts.Vars

/**
 * Manages the saved state and chest interactions of a Barrows run.
 * @author Emperor
 */
internal object BarrowsSession {
    val BORDERS: ZoneBorders = ZoneBorders.forRegion(14231)
    private const val TOO_MANY_KILLS = 10000
    private const val CREATURE_POTENTIAL = "barrow:creature-potential"
    private const val MAX_COMBAT_POTENTIAL = 1000
    private const val LOOTED = "barrow:looted"
    private const val OPENED_CHEST = "barrow:opened_chest"

    fun isInside(location: Location): Boolean = location.z in 0..3 && BORDERS.insideBorder(location)

    fun isLooted(player: Player): Boolean = player.getAttribute(LOOTED, false)

    fun tunnelCrypt(player: Player): BarrowsCrypt =
        BarrowsCrypt.getCrypt(player.savedData.activityData.barrowsTunnelIndex)

    fun enter(player: Player) {
        val data = player.savedData.activityData
        if (data.barrowsTunnelIndex !in BarrowsCrypt.values().indices ||
            (getVarp(player, Vars.VARP_BARROWS_CATACOMBS_LAYOUT_452) == 0 &&
                data.barrowsBrothersKillCount == 0 && data.barrowsBrothers.none { it })) {
            data.barrowsTunnelIndex = BarrowsCrypt.values().random().index
        }
        BarrowsLayout.refresh(player)
        setMinimapState(player, 2)
        if (!isLooted(player)) {
            setVarc(player, Vars.VARC_BARROWS_BROTHER_HEAD_1043, -1)
            player.interfaceManager.openOverlay(Component(Components.BARROWS_OVERLAY_24))
        } else {
            BarrowsEffects.closeOverlay(player)
            BarrowsEffects.shakeCamera(player)
        }
        BarrowsEffects.resetTimer(player)
        sendConfiguration(player)
    }

    fun leave(player: Player, logout: Boolean) {
        val looted = isLooted(player)
        setMinimapState(player, 0)
        setVarp(player, Vars.VARP_BARROWS_TUNNEL_STATE_1270, 0)
        BarrowsEffects.leave(player, looted)
        BarrowsEncounters.clear(player)
        if (player.interfaceManager.hasMainComponent(Components.BARROWS_PUZZLE_25)) player.interfaceManager.close()
        BarrowsDoors.resetPuzzle(player)
        removeAttribute(player, OPENED_CHEST)
        if (!logout && looted) {
            val data = player.savedData.activityData
            data.barrowsBrothers.fill(false)
            data.barrowsBrothersKillCount = 0
            removeAttribute(player, CREATURE_POTENTIAL)
            data.barrowsTunnelIndex = BarrowsCrypt.values().random().index
            removeAttribute(player, LOOTED)
            BarrowsLayout.shuffle(player)
            sendConfiguration(player)
        }
    }

    fun recordCreatureKill(player: Player, combatLevel: Int) {
        if (!isInside(player.location) || player.location.z != 0 || isLooted(player)) return
        val data = player.savedData.activityData
        val potential = (player.getAttribute(CREATURE_POTENTIAL, 0) + combatLevel)
            .coerceIn(0, MAX_COMBAT_POTENTIAL)
        setAttribute(player, "/save:$CREATURE_POTENTIAL", potential)
        if (data.barrowsBrothersKillCount < TOO_MANY_KILLS + data.barrowsBrothers.count { it }) {
            data.barrowsBrothersKillCount++
            sendConfiguration(player)
        }
    }

    fun rewardPotential(player: Player): Int {
        val killed = player.savedData.activityData.barrowsBrothers
        val brotherLevels = BarrowsCrypt.values().filter { killed[it.index] }
            .sumOf { NPCDefinition.forId(it.npcId).combatLevel }
        return (brotherLevels + player.getAttribute(CREATURE_POTENTIAL, 0))
            .coerceIn(0, MAX_COMBAT_POTENTIAL) + 2 * killed.count { it }
    }

    fun recordBrotherKill(player: Player, index: Int) {
        val data = player.savedData.activityData
        if (isLooted(player) || data.barrowsBrothers[index]) return
        data.barrowsBrothers[index] = true
        data.barrowsBrothersKillCount++
        sendConfiguration(player)
    }

    fun openChest(player: Player, chest: Scenery) {
        if (isLooted(player)) return
        player.lock(1)
        val data = player.savedData.activityData
        val crypt = tunnelCrypt(player)
        if (!data.barrowsBrothers[crypt.index]) {
            BarrowsEncounters.spawnBrother(player, crypt, chest.centerLocation.transform(-2, -2, 0), 6, 6)
            // sendMessage(player, "You must defeat the brother before opening the chest.")
            return
        }
        setAttribute(player, OPENED_CHEST, true)
        sendConfiguration(player)
    }

    fun closeChest(player: Player) {
        if (isLooted(player)) return
        removeAttribute(player, OPENED_CHEST)
        sendConfiguration(player)
    }

    fun searchChest(player: Player) {
        if (isLooted(player)) return
        val data = player.savedData.activityData
        if (!data.barrowsBrothers[data.barrowsTunnelIndex]) {
            closeChest(player)
            // sendMessage(player, "You must defeat the brother before searching the chest.")
            return
        }
        if (!player.getAttribute(OPENED_CHEST, false)) return
        removeAttribute(player, OPENED_CHEST)
        setAttribute(player, "/save:$LOOTED", true)
        sendConfiguration(player)
        BarrowsEncounters.clear(player)
        playJingle(player, 77)
        BarrowsRewards.reward(player)
        val stats = player.savedData.globalData
        stats.setBarrowsLoots(stats.getBarrowsLoots() + 1)
        BarrowsEffects.closeOverlay(player)
        BarrowsEffects.shakeCamera(player)
        BarrowsEffects.resetTimer(player)
    }

    private fun sendConfiguration(player: Player) {
        val data = player.savedData.activityData
        val brothers = data.barrowsBrothers.count { it }
        val count = data.barrowsBrothersKillCount.coerceIn(brothers, TOO_MANY_KILLS + brothers)
        data.barrowsBrothersKillCount = count
        // Varp 453: brothers (0-5), reward potential (6-15), chest (16), kill count (17-31).
        var config = (count shl 17) or (rewardPotential(player) shl 6)
        for (i in data.barrowsBrothers.indices) {
            if (data.barrowsBrothers[i]) config = config or (1 shl i)
        }
        if (isLooted(player) || player.getAttribute(OPENED_CHEST, false)) config = config or (1 shl 16)
        setVarp(player, Vars.VARP_BARROWS_CHEST_AND_BROTHERS_STATE_453, config)
        BarrowsEffects.refreshKillCount(player, count - brothers >= TOO_MANY_KILLS)
    }
}
