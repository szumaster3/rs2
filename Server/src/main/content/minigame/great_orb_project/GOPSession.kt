package content.minigame.great_orb_project

import content.minigame.great_orb_project.GOPOverlay.updateRoundTimer
import content.minigame.great_orb_project.GOPUtils.ATTR_GOP_TEAM
import content.minigame.great_orb_project.GOPUtils.removeBarriers
import content.minigame.great_orb_project.GOPUtils.removeFromTeamAndTeleportGuild
import content.minigame.great_orb_project.timer.AbandonPenaltyTimer
import core.api.*
import core.game.bots.AIPlayer
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import shared.consts.*
import shared.consts.Graphics as Gfx

/**
 * Manages a Great Orb Project match from the guild portal to the final altar.
 * Tracks participants, round transitions, activity, rewards and abandonment penalties.
 */
class GOPSession(val participants: MutableList<Player>) {

    companion object {
        // The session owned by the single-player world.
        var active: GOPSession? = null
        private const val ACTIVITY_MAX = 1000
        // Server-side tuning; the original decay and replenishment rates are not documented.
        private const val ACTIVITY_DECAY = 10
        private const val ACTIVITY_GAIN = 250
    }

    // watchdog session timeout: 3000 ticks (30 minutes)
    // a normal game takes about 20 minutes
    private var absoluteTimeoutTicks = 3000

    // round time is 200 ticks (2 minutes)
    val roundTime = 200

    // Late participants are transferred after 50 active round ticks.
    private val gracePeriod = 50

    // 5 ticks (~3 seconds) delay before orbs spawn
    private val spawnDelay = 5

    // Session timers.
    var ticksRemaining = roundTime
    private var forceStartTicks = 0
    private var lateArrivalTicks = 0
    private var delayTicks = 0

    // Current altar index.
    var currentAltarIndex = 0

    private val membersWorld = GameWorld.settings?.isMembers ?: true
    private val roundCount = if (membersWorld) 8 else 6
    private val roundWinners = Array(8) { Team.NONE }
    private val participation = mutableMapOf<Player, MutableSet<Int>>()
    private val activity = mutableMapOf<Player, Int>()

    /**
     * Records a successful interaction. Only orb manipulation qualifies for altar tokens.
     */
    fun recordActivity(player: Player, orbInteraction: Boolean) {
        if (!canPlay(player) || player.isArtificial) return
        if (orbInteraction) participation.getOrPut(player) { mutableSetOf() }.add(currentAltarIndex - 1)
        val value = ((activity[player] ?: ACTIVITY_MAX) + ACTIVITY_GAIN).coerceAtMost(ACTIVITY_MAX)
        activity[player] = value
        setVarbit(player, GOPDefinition.ACTIVITY_VARBIT, value)
    }

    /**
     * Drains activity during active rounds and removes inactive human participants.
     */
    private fun tickActivity() {
        for (player in participants.toList()) {
            if (active !== this) return
            if (player.isArtificial || !canPlay(player)) continue
            val value = ((activity[player] ?: ACTIVITY_MAX) - ACTIVITY_DECAY).coerceAtLeast(0)
            activity[player] = value
            setVarbit(player, GOPDefinition.ACTIVITY_VARBIT, value)
            if (value == 0) {
                sendMessage(player, "You have been removed from the game for inactivity.")
                removePlayer(player)
            }
        }
    }

    private fun resetActivity() {
        participants.filterNot { it.isArtificial }.forEach { player ->
            activity[player] = ACTIVITY_MAX
            setVarbit(player, GOPDefinition.ACTIVITY_VARBIT, ACTIVITY_MAX)
        }
    }

    // the round score
    var greenScore = 0
    var yellowScore = 0

    // the currently running round
    var currentRound: GOPRound? = null

    // tracks which players are at the altar
    private val playersAtAltar = mutableSetOf<Player>()
    private var activePortal: NPC? = null

    // various game state trackers
    var isWaitingForNextRound = false
    private var isDelayingStart = false
    var isGameOver = false
        private set
    private var terminating = false

    /**
     * Checks whether a participant can interact with the current round.
     */
    fun canPlay(player: Player): Boolean = !isGameOver && currentRound != null && player in participants && player.location.regionId == altars[currentAltarIndex].regionId && player.location.z == altars[currentAltarIndex].z

    /**
     * Checks whether the player has reached the next altar.
     */
    fun isAtNextAltar(player: Player): Boolean = player in playersAtAltar

    /**
     * Checks whether Runecrafting at the specified altar qualifies for the match bonus.
     */
    fun isCurrentAltar(player: Player, altar: content.global.skill.runecrafting.Altar): Boolean =
        player in participants && currentAltarIndex > 0 && GOPUtils.orbProjAltars[currentAltarIndex - 1] == altar && player.location.regionId == altars[currentAltarIndex].regionId && player.location.z == altars[currentAltarIndex].z

    // the entry and exit points for each altar
    val altars = listOf(
        Location(1696, 5473, 2), // guild start
        Location(2844, 4839, 0), // air
        Location(2786, 4846, 0), // mind
        Location(3484, 4842, 0), // water
        Location(2658, 4846, 0), // earth
        Location(2585, 4844, 0), // fire
        Location(2523, 4845, 0), // body
        Location(2271, 4848, 0), // chaos
        Location(2400, 4846, 0), // nature
    ).take(roundCount + 1)

    // the 5x5 area around each altar you try and get the orb to
    val altarScoreZones = listOf(
        null, // rc guild (none)
        ZoneBorders(Location(2842, 4836, 0), Location(2846, 4832, 0)), // air
        ZoneBorders(Location(2784, 4843, 0), Location(2788, 4839, 0)), // mind
        ZoneBorders(Location(3482, 4838, 0), Location(3486, 4834, 0)), // water
        ZoneBorders(Location(2656, 4843, 0), Location(2660, 4839, 0)), // earth
        ZoneBorders(Location(2583, 4840, 0), Location(2587, 4836, 0)), // fire
        ZoneBorders(Location(2521, 4842, 0), Location(2525, 4838, 0)), // body
        ZoneBorders(Location(2269, 4844, 0), Location(2273, 4840, 0)), // chaos
        ZoneBorders(Location(2398, 4843, 0), Location(2402, 4839, 0)), // nature
    ).take(roundCount + 1)

    /**
     * Opens the first portal in the guild.
     */
    fun start() {
        participants.forEach { player ->
            if (player.isArtificial) return@forEach
            val team = getAttribute(player, ATTR_GOP_TEAM, Team.NONE)

            if (team == Team.YELLOW) {
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_VIEF_8030, "What are you waiting for? The portal is open!")
            } else {
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_ACANTHA_8031, "Stop dawdling and enter the portal to the Air Altar.")
            }
        }
        currentAltarIndex = 0
        isWaitingForNextRound = true
        forceStartTicks = gracePeriod
        spawnPortal() // portal at rc guild
        updateAllOverlays()
    }

    /**
     * Advances the match by one world tick.
     */
    fun tick() {
        // decrement watchdog
        absoluteTimeoutTicks--

        if (absoluteTimeoutTicks <= 0  // each session has a 30min watchdog
            || !sessionContainsHumans  // if the last human leaves, kill the session
            || (!isGameOver && !hasBothTeams())
        ) {
            terminateSession()
            return
        }

        // check all players to make sure they are still here
        checkOutOfBounds()
        if (active !== this || isGameOver) return
        participants.forEach { GOPUtils.syncWand(it) }

        // Wait for arrivals or the end of the inter-round countdown.
        if (isWaitingForNextRound) {
            forceStartTicks--
            updateAllOverlays()
            startRound()
            return
        }

        // Allow a short delay before spawning orbs.
        if (isDelayingStart) {
            delayTicks--
            if (delayTicks <= 0) {
                isDelayingStart = false
                startNextRound()
            }
            return
        }

        // process the active round: orb movement and scoring
        processLateArrivals()
        currentRound?.tick()
        tickActivity()
        if (active !== this || isGameOver) return

        // round timer
        ticksRemaining--
        if (ticksRemaining <= 0) {
            prepareNextAltar()
        }

        // update overlay
        updateAllOverlays()
    }

    /* * * * * * * * * * * * * * * * * * * *
     *
     * HELPER FUNCTIONS FOR THE SESSION LOGIC
     *
     * * * * * * * * * * * * * * * * * * * */

    /**
     * Advances to the next altar after the inter-round countdown or all arrivals.
     */
    private fun startRound() {
        if (!isWaitingForNextRound) return
        if (playersAtAltar.size < participants.size && forceStartTicks > 0) return

        isWaitingForNextRound = false
        isDelayingStart = true
        delayTicks = spawnDelay
        currentAltarIndex++
        if (playersAtAltar.size == participants.size) clearPortal()
        updateAllOverlays()
    }

    private fun hasBothTeams(): Boolean = participants.any { getAttribute(it, ATTR_GOP_TEAM, Team.NONE) == Team.GREEN } &&
        participants.any { getAttribute(it, ATTR_GOP_TEAM, Team.NONE) == Team.YELLOW }

    // Checks whether the session still has a human participant.
    private val sessionContainsHumans: Boolean
        get() = participants.any { !it.isArtificial }

    /**
     * Awards essence using both teams' scores, with a minimum of one essence.
     */
    private fun awardEss() {
        participants.forEach { player ->
            val team = getAttribute(player, ATTR_GOP_TEAM, Team.NONE)

            val ess = if (team == Team.GREEN) {
                (greenScore - (yellowScore / 2) + 1).coerceAtLeast(1)
            } else {
                (yellowScore - (greenScore / 2) + 1).coerceAtLeast(1)
            }

            // Give essence to human participants, dropping any excess.
            if (!player.isArtificial) {
                addItemOrDrop(player, if (membersWorld) Items.PURE_ESSENCE_7936 else Items.RUNE_ESSENCE_1436, ess)
            }
        }
    }

    /**
     * Awards tokens for completed altars in which the player manipulated an orb.
     * The overall team bonus depends on the number of altars won.
     */
    private fun awardTokens() {
        val results = roundWinners.take(roundCount)
        val greenWins = results.count { it == Team.GREEN }
        val yellowWins = results.count { it == Team.YELLOW }
        val bonus = if (membersWorld) 200 else 150
        participants.filterNot { it.isArtificial }.forEach { player ->
            val team = getAttribute(player, ATTR_GOP_TEAM, Team.NONE)
            val played = participation[player].orEmpty()
            if (team == Team.NONE || played.isEmpty()) return@forEach
            val altarTokens = played.map { index ->
                when (results[index]) {
                    team -> 100
                    Team.NONE -> 25
                    else -> 10
                }
            }.sum()
            val majority = when {
                greenWins == yellowWins -> bonus / 2
                team == Team.GREEN && greenWins > yellowWins -> bonus
                team == Team.YELLOW && yellowWins > greenWins -> bonus
                else -> 0
            }
            val amount = altarTokens + majority
            addItemOrDrop(player, Items.RUNECRAFTING_GUILD_TOKEN_13650, amount)
            if (team == Team.GREEN) sendMessage(player, "Wizard Acantha gives you $amount tokens.")
            if (team == Team.YELLOW) sendMessage(player, "Wizard Vief gives you $amount tokens.")
            sendMessage(player, "Wizard Elriss will exchange these for rewards.")
        }
    }

    /**
     * Updates the overlay for every participant.
     */
    fun updateAllOverlays() {
        // determine the team for each player, then update interface
        participants.forEach { player ->
            val hasUsedPortal = playersAtAltar.contains(player)
            val team = getAttribute(player, ATTR_GOP_TEAM, Team.NONE)

            // determine if the portal is currently open or if the player has gone through
            val isPortalOpen = isGameOver || (activePortal != null && !hasUsedPortal)

            val stateText = when {
                isPortalOpen -> null
                isWaitingForNextRound -> "Waiting for other players"
                isDelayingStart -> "Waiting for orbs to appear"
                else -> null
            }

            // overlay graphic. the -1 fixes an issue where graphic jumped a round ahead
            val overlayGraphicIndex = currentAltarIndex - 1

            // update the actual interface
            GOPOverlay.updateInterface(
                player = player,
                team = team,
                portalOpen = isPortalOpen,
                greenScore = greenScore,
                yellowScore = yellowScore,
                stateText = stateText,
                currentAltarIndex = overlayGraphicIndex,
                roundWinners = roundWinners,
                showActivity = currentAltarIndex > 0 && !isGameOver
            )

            // update the timer
            when {
                isWaitingForNextRound -> {
                    // show the inter-round timer
                    updateRoundTimer(player, team, forceStartTicks, gracePeriod)
                }

                isDelayingStart -> {
                    // show a frozen timer
                    updateRoundTimer(player, team, 0, 1)
                }

                !isGameOver -> {
                    // show the regular timer
                    updateRoundTimer(player, team, ticksRemaining, roundTime)
                }

                else -> updateRoundTimer(player, team, 0, roundTime)
            }
        }
    }

    // handle the transfer to the next altar.
    private fun prepareNextAltar() {
        // clear the current round's orbs, and any player-made barriers
        currentRound?.end()
        currentRound = null
        clearBarriers()

        // Award essence for the completed altar.
        awardEss()
        resetActivity()

        // evaluate and save the winner.
        // note: currentAltarIndex is 1 for Air, 8 for Nature, so subtract 1 for the array index
        if (currentAltarIndex > 0) {
            val roundIndex = currentAltarIndex - 1
            if (greenScore > yellowScore) roundWinners[roundIndex] = Team.GREEN
            else if (yellowScore > greenScore) roundWinners[roundIndex] = Team.YELLOW
            else roundWinners[roundIndex] = Team.NONE

            // reset scores for the next round
            greenScore = 0
            yellowScore = 0
        }

        // Finish after Body on free worlds or Nature on members worlds.
        if (currentAltarIndex == altars.size - 1) {
            endGame()
            return
        }

        // otherwise, spawn the portal at the altar we just finished
        spawnPortal()

        // put the game into the waiting state
        isWaitingForNextRound = true
        forceStartTicks = gracePeriod
        playersAtAltar.clear()

        updateAllOverlays()
    }

    /**
     * Starts the altar timer and the grace period for players at the previous altar.
     */
    private fun startNextRound() {
        ticksRemaining = roundTime
        resetActivity()
        currentRound = GOPRound(this).also { it.start() }

        lateArrivalTicks = gracePeriod
        if (playersAtAltar.size == participants.size) clearPortal()
        updateAllOverlays()
    }

    /**
     * Transfers remaining participants thirty seconds after the round begins.
     */
    private fun processLateArrivals() {
        if (activePortal == null) return
        if (playersAtAltar.size < participants.size && --lateArrivalTicks > 0) return
        participants.filterNot { it in playersAtAltar }.forEach { player ->
            teleport(player, altars[currentAltarIndex])
            clearHintIcon(player)
            playersAtAltar.add(player)
        }
        clearPortal()
    }

    private fun clearPortal() {
        activePortal?.clear()
        activePortal = null
    }

    // clears all player-made barriers from the current round
    private fun clearBarriers() {
        participants.forEach { player ->
            removeBarriers(player)
        }
    }

    // the portal spawns at current location, and leads to the next location
    private fun spawnPortal() {
        // clear the previous portal if it exists
        activePortal?.clear()

        // spawn a new portal
        val portal = NPC.create(GOPDefinition.PORTAL_8019, altars[currentAltarIndex])
        portal.init()
        activePortal = portal

        // register hint
        participants.forEach { player ->
            registerHintIcon(player, portal)
        }
    }

    /**
     * Transfers a participant through the active session portal.
     */
    fun handlePortal(player: Player, portal: NPC) {
        // only allow players who are part of this session to use the portal
        if (!participants.contains(player)) {
            sendMessage(player, "You are not part of this game.")
            return
        }

        if (portal !== activePortal || (!isGameOver && player in playersAtAltar) ||
            player.location.regionId != portal.location.regionId || player.location.z != portal.location.z ||
            !player.location.withinDistance(portal.location, 1)) return
        clearHintIcon(player)

        // The final portal returns participants to the guild.
        if (isGameOver) {
            visualize(player, Animations.RCGUILD_PLAYER_APPEAR_10182, Gfx.PLAYER_APPEAR_SPOT_1772)
            sendMessage(player, "You enter the portal.")
            finishPlayer(player)
            return
        }

        // otherwise, the portal leads to the next altar in the sequence
        val destinationIndex = if (isWaitingForNextRound) currentAltarIndex + 1 else currentAltarIndex
        teleport(player, altars[destinationIndex])
        visualize(player, Animations.RCGUILD_PLAYER_APPEAR_10182, Gfx.PLAYER_APPEAR_SPOT_1772)
        sendMessage(player, "You enter the portal.")

        // register that this player has made it to the new altar
        playersAtAltar.add(player)
        if (!isWaitingForNextRound && playersAtAltar.size == participants.size) clearPortal()
        updateAllOverlays()
    }

    /**
     * Completes the match, awards tokens and opens the return portal.
     */
    private fun endGame() {
        isGameOver = true
        playersAtAltar.clear()
        currentRound?.end()
        currentRound = null
        clearBarriers()
        awardTokens()
        spawnPortal()
        updateAllOverlays()
    }

    // handles finishing the game for each player. procs on the portal back to rc guild.
    private fun finishPlayer(player: Player) {
        val team = getAttribute(player, ATTR_GOP_TEAM, Team.NONE)

        // Count completed altar results.
        var greenRoundsWon = 0
        var yellowRoundsWon = 0
        var tieRounds = 0
        roundWinners.take(roundCount).forEach { winner ->
            when (winner) {
                Team.GREEN -> greenRoundsWon++
                Team.YELLOW -> yellowRoundsWon++
                else -> tieRounds++
            }
        }

        // some ending dialogue sources. The HUGE FAILURE one is from the wiki. They are from various eras but the best I can find. I have had to fill in some with my best guess based on tone of voice.
        // https://www.youtube.com/watch?v=lReO-E1XuOs, https://www.youtube.com/watch?v=4eCh2QsZlcY&t=47s, https://www.youtube.com/watch?v=A0l-SWStRDA, https://www.youtube.com/watch?v=t-yK3-TXQHw, https://www.youtube.com/watch?v=8LYS5Cc7PnA
        if (team == Team.GREEN) {
            if (greenRoundsWon == roundCount) {
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_ACANTHA_8031, "Victory! You saved every single altar from those horrid yellow orbs. If you can keep this up, I'll prove Vief wrong in no time.")
            } else if (greenRoundsWon == 0) {
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_ACANTHA_8031, "You FAILED! $greenRoundsWon altars? That's it? I'm making a note here: HUGE FAILURE.") // Portal meme from wiki trivia.
            } else if (greenRoundsWon == yellowRoundsWon) { // tie
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_ACANTHA_8031, "A stalemate! You and Vief's followers both claimed $greenRoundsWon altars. You'll have to do better next time.")
            } else if (greenRoundsWon > yellowRoundsWon) { // win
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_ACANTHA_8031, "Well done. We control $greenRoundsWon altars, although you did let Vief's followers get $yellowRoundsWon.")
            } else { // else greenRoundsWon < yellowRoundsWon, lose
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_ACANTHA_8031, "A poor performance. We control $greenRoundsWon altars, and you let Vief's followers get $yellowRoundsWon.")
            }
        } else {
            if (yellowRoundsWon == roundCount) {
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_VIEF_8030, "Perfect! We captured every single altar! At this rate, I'm well on track to be the next head of the guild.")
            } else if (yellowRoundsWon == 0) {
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_VIEF_8030, "This was a disaster! I'm making a note here: HUGE FAILURE.")
            } else if (yellowRoundsWon == greenRoundsWon) { // tie
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_VIEF_8030, "A stalemate! You and Acantha's followers both claimed $yellowRoundsWon altars. You'll have to do better next time.")
            } else if (yellowRoundsWon > greenRoundsWon) { // win
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_VIEF_8030, "Well done. We control $yellowRoundsWon altars, although you did let Acantha's followers get $greenRoundsWon.")
            } else { // else yellowRoundsWon < greenRoundsWon, lose
                sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_VIEF_8030, "Better luck next time. We only control $yellowRoundsWon altars, and Acantha's followers got $greenRoundsWon.")
            }
        }

        participants.remove(player)
        participation.remove(player)
        activity.remove(player)
        playersAtAltar.remove(player)
        removeFromTeamAndTeleportGuild(player)
        if (player is AIPlayer) AIPlayer.deregister(player.uid)

        // if this was the very last player to leave, or if there are only bots left, destroy the session
        if (!sessionContainsHumans) {
            terminateSession()
        }
    }

    /**
     * Removes a participant and applies the remaining abandonment cooldown.
     * Teleporting out of the arena preserves the player's chosen destination.
     */
    fun removePlayer(player: Player, returnToGuild: Boolean = true) {
        if (participants.remove(player)) {
            removeBarriers(player)
            playersAtAltar.remove(player) // remove from arrival tracking
            removeFromTeamAndTeleportGuild(player, returnToGuild) // remove game items
            if (player is AIPlayer) AIPlayer.deregister(player.uid)

            // apply a penalty timer for abandoning (ignore bots)
            if (!player.isArtificial && !isGameOver) {
                val penalty = if (currentAltarIndex == roundCount) 100 else (10 - currentAltarIndex).coerceAtLeast(1) * 100
                registerTimer(player, AbandonPenaltyTimer(penalty))
            }

            participation.remove(player)
            activity.remove(player)

            // if we were waiting on this specific player, check if we can start now
            if (!isGameOver && sessionContainsHumans && hasBothTeams()) startRound()

            // Terminate if the remaining teams cannot continue.
            if (!sessionContainsHumans || (!isGameOver && !hasBothTeams())) {
                terminateSession()
            }
        }
    }

    // checks if a player has left the game area
    private fun checkOutOfBounds() {
        participants.toList().forEach { player ->
            if (active !== this) return
            val index = when {
                isWaitingForNextRound && player in playersAtAltar -> currentAltarIndex + 1
                !isWaitingForNextRound && !isGameOver && activePortal != null && player !in playersAtAltar -> currentAltarIndex - 1
                else -> currentAltarIndex
            }
            val expected = altars[index]
            val location = player.properties.teleportLocation ?: player.location
            if (!player.isActive || location.regionId != expected.regionId || location.z != expected.z) {
                removePlayer(player, returnToGuild = !player.isActive)
            }
        }
    }

    // destroys a session if the watchdog timer is ever hit. normally this should not happen as each game should get over faster.
    private fun terminateSession() {
        if (terminating) return
        terminating = true
        val players = participants.toList()
        participants.clear()

        // Clean up participants.
        players.forEach { player ->
            removeFromTeamAndTeleportGuild(player)

            // kill bots
            if (player is AIPlayer) {
                AIPlayer.deregister(player.uid)
            }

        }

        // Clean up session state.
        participants.clear()
        activity.clear()
        participation.clear()
        playersAtAltar.clear()
        currentRound?.end()
        currentRound = null
        activePortal?.clear()
        activePortal = null
        GOPBot.gameTerminated = true
        active = null
    }
}
