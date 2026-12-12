package content.minigame.barrows

import core.api.getWorldTicks
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.Rights
import core.game.world.map.Location
import core.game.world.map.RegionManager.getLocalNpcs
import core.game.world.map.RegionManager.isTeleportPermitted
import shared.consts.NPCs

/**
 * Manages owned brothers and the targeting rules of catacomb creatures.
 * @author Emperor (original Barrows activity)
 */
internal object BarrowsEncounters {
    const val OWNER = "barrow:spawn-owner"
    const val BROTHER = "barrow:npc"
    private const val ALERT_FROM = "barrow:door-alert-from"
    private const val ALERT_UNTIL = "barrow:door-alert-until"
    private const val ALERT_COOLDOWN = "barrow:door-alert-cooldown"
    private const val SCAN_RADIUS = 8
    private const val REACTION_DELAY = 2
    private const val ALERT_DURATION = 10
    private const val COOLDOWN = 6
    val creatureIds = NPCs.BARROWS_BLOODWORM_2031..NPCs.BARROWS_SKELETON_ARMED_2037

    fun alert(player: Player) {
        val now = getWorldTicks()
        if (!canBeAttacked(player) || now < player.getAttribute(ALERT_COOLDOWN, -1)) return
        val from = now + REACTION_DELAY
        player.setAttribute(ALERT_FROM, from)
        player.setAttribute(ALERT_UNTIL, from + ALERT_DURATION)
        player.setAttribute(ALERT_COOLDOWN, now + COOLDOWN)
    }

    fun isAlerted(player: Player): Boolean {
        val now = getWorldTicks()
        return now >= player.getAttribute(ALERT_FROM, Int.MAX_VALUE) &&
            now <= player.getAttribute(ALERT_UNTIL, -1) && canBeAttacked(player)
    }

    fun consumeAlert(player: Player) {
        player.removeAttribute(ALERT_FROM)
        player.removeAttribute(ALERT_UNTIL)
    }

    fun nearestCreature(player: Player): NPC? =
        getLocalNpcs(player.location, SCAN_RADIUS)
            .filter { it.id in creatureIds && it.isActive && !it.isInvisible && !DeathTask.isDead(it) }
            .filter { it.location.z == player.location.z && BarrowsSession.isInside(it.location) }
            .filter { BarrowsNPCHandler.owner(it) == null && !it.inCombat() }
            .minByOrNull { it.location.getDistance(player.location) }

    fun canBeAttacked(player: Player): Boolean =
        player.isActive && BarrowsSession.isInside(player.location) && player.location.z == 0 &&
            !DeathTask.isDead(player) && !player.isInvisible && !player.getAttribute("ignore_aggression", false) &&
            !(player.rights == Rights.ADMINISTRATOR && !player.getAttribute("allow_admin_aggression", false))

    fun spawnBrother(player: Player, crypt: BarrowsCrypt, origin: Location, areaX: Int, areaY: Int): Boolean {
        if (BarrowsSession.isLooted(player) || DeathTask.isDead(player) ||
            player.savedData.activityData.barrowsBrothers[crypt.index] || player.getAttribute<NPC>(BROTHER) != null ||
            origin.z != player.location.z) return false
        val location = (0..areaX).flatMap { x ->
            (0..areaY).map { y -> origin.transform(x, y, 0) }
        }.shuffled().firstOrNull {
            it != player.location && BarrowsSession.isInside(it) && isTeleportPermitted(it)
        } ?: return false
        spawnOwned(player, crypt.npcId, location)
        return true
    }

    private fun spawnOwned(player: Player, id: Int, location: Location) {
        val npc = NPC.create(id, location)
        npc.setAttribute(OWNER, player)
        player.setAttribute(BROTHER, npc)
        npc.init()
    }

    fun clear(player: Player) {
        consumeAlert(player)
        player.removeAttribute(ALERT_COOLDOWN)
        val npc = player.getAttribute<NPC>(BROTHER) ?: return
        if (npc.isActive && !DeathTask.isDead(npc)) npc.clear()
        player.removeAttribute(BROTHER)
    }
}
