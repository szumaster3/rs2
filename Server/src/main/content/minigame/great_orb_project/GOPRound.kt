package content.minigame.great_orb_project

import content.minigame.great_orb_project.GOPUtils.GREEN_ATTRACT
import content.minigame.great_orb_project.GOPUtils.GREEN_PROJ
import content.minigame.great_orb_project.GOPUtils.GREEN_REPEL
import content.minigame.great_orb_project.GOPUtils.ORB_FADE_IN
import content.minigame.great_orb_project.GOPUtils.ORB_FADE_OUT
import content.minigame.great_orb_project.GOPUtils.USE_WAND
import content.minigame.great_orb_project.GOPUtils.YELLOW_ATTRACT
import content.minigame.great_orb_project.GOPUtils.YELLOW_PROJ
import content.minigame.great_orb_project.GOPUtils.YELLOW_REPEL
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager.isTeleportPermitted
import core.game.world.map.path.ProjectileClipping

/**
 * Controls the six morphing orb NPCs during a single altar round.
 * Handles spawning, wand interactions, movement, scoring and cleanup.
 */
class GOPRound(private val session: GOPSession) {

    // Active orbs and their controlling players.
    private val activeOrbs = mutableListOf<MinigameOrb>()

    // tracks the orb and the player interacting with it
    private data class OrbInteracterData(val player: Player, val isAttracting: Boolean, val startLocation: Location, val team: Team, var tickTimer: Int = 0)
    private val orbInteracters = mutableMapOf<MinigameOrb, OrbInteracterData>()

    // there are 3 orbs of each color at a time. this triggers at round start
    fun start() {
        // spawn Green Orbs
        repeat(3) { spawnReplacementOrb(Team.GREEN) }

        // spawn Yellow Orbs
        repeat(3) { spawnReplacementOrb(Team.YELLOW) }
    }

    /**
     * Moves controlled orbs, scores arrivals and replenishes missing orbs.
     */
    fun tick() {
        // process orb movement
        processOrbMovement()

        // check scoring based on orb position
        val iterator = activeOrbs.iterator()

        while (iterator.hasNext()) {
            val orb = iterator.next()
            orb.ticksAlive++

            if (checkScore(orb)) {
                iterator.remove()
            }
        }

        for (team in arrayOf(Team.GREEN, Team.YELLOW)) {
            repeat((3 - activeOrbs.count { it.team == team }).coerceAtLeast(0)) { spawnReplacementOrb(team) }
        }
    }

    /**
     * Releases orb control and removes the remaining NPCs.
     */
    fun end() {
        activeOrbs.forEach { activeOrb ->
            animate(activeOrb, ORB_FADE_OUT)
            runTask(activeOrb, 2) { activeOrb.clear() }
        }
        activeOrbs.clear()
        orbInteracters.clear()
    }

    /* * * * * * * * * * * * * * * * * * * *
     *
     * HELPER FUNCTIONS FOR THE ROUND LOGIC
     *
     * * * * * * * * * * * * * * * * * * * */

    // generates a random spawn loc for each orb
    private fun getRandomSpawnLocation(): Location? {
        val scoreZone = session.altarScoreZones[session.currentAltarIndex] ?: return null

        // calculate the center of the score zone.
        val centerX = (scoreZone.northEastX + scoreZone.southWestX) / 2
        val centerY = (scoreZone.southWestY + scoreZone.northEastY) / 2
        val center = Location(centerX, centerY, 0)

        var attempts = 0
        while (attempts < 100) {
            // generate a random offset between -7 and 7
            val dx = kotlin.random.Random.nextInt(-7, 8)
            val dy = kotlin.random.Random.nextInt(-7, 8)

            // check if the distance is between 4 and 7 tiles (using this as an initial test, I want a value that's outside the scoring zone but not too far away)
            val distance = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
            if (distance in 4..7) {
                val candidate = center.transform(dx, dy, 0)

                // check if walkable
                if (isTeleportPermitted(candidate)) {
                    return candidate
                }
            }
            attempts++
        }

        // No valid spawn was found; the next tick retries.
        return null
    }

    /**
     * Spawns one morphing NPC for each orb.
     */
    private fun spawnReplacementOrb(team: Team) {
        val spawnLoc = getRandomSpawnLocation() ?: return
        val id = if (team == Team.GREEN) GOPDefinition.GREEN_ORB_8025 else GOPDefinition.YELLOW_ORB_8021
        val orb = MinigameOrb(id, spawnLoc, team)
        orb.init()
        animate(orb, ORB_FADE_IN)
        activeOrbs.add(orb)
    }

    /**
     * Checks whether an orb is active and has completed its spawn delay.
     */
    fun isReady(orb: NPC): Boolean = orb is MinigameOrb && orb.isActive && orb in activeOrbs && orb.ticksAlive >= 5

    /**
     * Finds the nearest available orb of the requested team.
     */
    fun nearestOrb(player: Player, team: Team): NPC? = activeOrbs.filter { it.team == team && isReady(it) }.minByOrNull { it.location.getDistance(player.location) }

    /**
     * Reverses the direction of an existing wand interaction after a wand swap.
     */
    fun transformOrb(player: Player, orb: NPC) {
        if (orb !is MinigameOrb || !isReady(orb)) return
        val interacter = orbInteracters[orb]
        if (interacter != null && interacter.player == player) {
            orbInteracters[orb] = interacter.copy(isAttracting = !interacter.isAttracting)
        }
    }

    /**
     * Scores an orb that has reached the altar and schedules its removal.
     */
    private fun checkScore(activeOrb: MinigameOrb): Boolean {
        val zone = session.altarScoreZones[session.currentAltarIndex] ?: return false

        if (zone.insideBorder(activeOrb.location)) {
            if (activeOrb.team == Team.GREEN) session.greenScore++ else session.yellowScore++

            orbInteracters.remove(activeOrb)
            animate(activeOrb, ORB_FADE_OUT)
            queueScript(activeOrb, 2) { _ ->
                activeOrb.clear()
                return@queueScript stopExecuting(activeOrb)
            }
            return true
        }
        return false
    }

    // Play the wand and projectile effects.
    private fun playOrbVisuals(player: Player, orb: NPC, attract: Boolean, team: Team) {
        face(player, orb)
        if (attract && team == Team.GREEN) {
            visualize(player, USE_WAND, GREEN_ATTRACT)
            spawnProjectile(orb, player, GREEN_PROJ)
        } else if (!attract && team == Team.GREEN) {
            visualize(player, USE_WAND, GREEN_REPEL)
            spawnProjectile(player, orb, GREEN_PROJ)
        } else if (attract && team == Team.YELLOW) {
            visualize(player, USE_WAND, YELLOW_ATTRACT)
            spawnProjectile(orb, player, YELLOW_PROJ)
        } else {
            visualize(player, USE_WAND, YELLOW_REPEL)
            spawnProjectile(player, orb, YELLOW_PROJ)
        }
    }

    /**
     * Validates a wand interaction and assigns control of the selected orb.
     */
    fun orbTargetLock(orb: NPC, player: Player, attract: Boolean, team: Team) {
        val activeOrb = orb as? MinigameOrb ?: return
        if (!isReady(activeOrb)) return

        if (!session.canPlay(player) || orb.isHidden(player) || player.location.getDistance(orb.location) > 10 || !ProjectileClipping.hasLineOfSight(player, orb, false)) return
        if (getAttribute(player, GOPUtils.ATTR_GOP_TEAM, Team.NONE) != team || !hasWand(player, attract, team)) return
        if (session.ticksRemaining <= 50 && activeOrb.team != team) return
        val currentInteracter = orbInteracters[activeOrb]?.player
        if (currentInteracter != null && currentInteracter != player) {
            sendMessage(player, "Someone else is already interacting with this orb.")
            return
        }

        orbInteracters.entries.removeIf { it.value.player == player && it.key !== activeOrb }
        player.walkingQueue.reset()

        // save the player location data. this gets referenced in the orb movement. orb stops if player moves.
        orbInteracters[activeOrb] = OrbInteracterData(player, attract, Location.create(player.location), team, 0)

        session.recordActivity(player, orbInteraction = true)
        playOrbVisuals(player, activeOrb, attract, team)
    }

    // processes the movements for each orb
    private fun processOrbMovement() {
        val brokenLinks = mutableListOf<MinigameOrb>()

        orbInteracters.forEach { (activeOrb, data) ->
            val player = data.player
            val isAttracting = data.isAttracting
            val startLoc = data.startLocation
            val team = data.team

            // stop if player moves
            if (!session.canPlay(player) || player.location != startLoc || !hasWand(player, isAttracting, team) || (session.ticksRemaining <= 50 && activeOrb.team != team)) {
                brokenLinks.add(activeOrb)
                return@forEach
            }

            // stop if distance greater than 10 tiles
            if (player.location.getDistance(activeOrb.location) > 10) {
                brokenLinks.add(activeOrb)
                return@forEach
            }

            // stop if line of sight lost
            if (!ProjectileClipping.hasLineOfSight(player, activeOrb, false)) {
                brokenLinks.add(activeOrb)
                return@forEach
            }

            // Continue the wand and projectile effects.
            playOrbVisuals(player, activeOrb, isAttracting, team)

            // Calculate movement direction.
            var dx = 0
            var dy = 0

            if (isAttracting) {
                // orb moves towards player
                if (activeOrb.location.x < player.location.x) dx = 1
                else if (activeOrb.location.x > player.location.x) dx = -1

                if (activeOrb.location.y < player.location.y) dy = 1
                else if (activeOrb.location.y > player.location.y) dy = -1
            } else {
                // orb moves away from player
                if (activeOrb.location.x < player.location.x) dx = -1
                else if (activeOrb.location.x > player.location.x) dx = 1

                if (activeOrb.location.y < player.location.y) dy = -1
                else if (activeOrb.location.y > player.location.y) dy = 1
            }

            // do the movement. check for non-walkable tiles (isTeleportPermitted). stop if you hit a wall
            val nextTile = activeOrb.location.transform(dx, dy, 0)

            // stop 1 tile away from player
            if (isAttracting && nextTile == player.location) {
                return@forEach
            }

            if (isTeleportPermitted(nextTile)) {
                activeOrb.walkingQueue.reset()
                forceWalk(activeOrb, nextTile, "smart")
                if (nextTile != activeOrb.location) session.recordActivity(player, orbInteraction = true)
            } else {
                brokenLinks.add(activeOrb)
            }
        }

        // remove connections between player/orb that were broken by walls or distance
        brokenLinks.forEach { activeOrb ->
            orbInteracters.remove(activeOrb)
            activeOrb.walkingQueue.reset()
        }
    }

    private fun hasWand(player: Player, attract: Boolean, team: Team): Boolean {
        val expected = when (team) {
            Team.GREEN -> if (attract) GOPDefinition.GREEN_ATTRACTOR_13645 else GOPDefinition.GREEN_REPELLER_13646
            Team.YELLOW -> if (attract) GOPDefinition.YELLOW_ATTRACTOR_13643 else GOPDefinition.YELLOW_REPELLER_13644
            Team.NONE -> return false
        }
        return getItemFromEquipment(player, EquipmentSlot.WEAPON)?.id == expected
    }

    private class MinigameOrb(id: Int, loc: Location, val team: Team) : NPC(id, loc) {
        var ticksAlive = 0
    }
}
