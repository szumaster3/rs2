package content.minigame.great_orb_project

import content.minigame.great_orb_project.timer.AbandonPenaltyTimer.Companion.GOP_ABANDON
import content.minigame.great_orb_project.GOPBot.Companion.newBot
import content.minigame.great_orb_project.GOPOverlay.GOP_OVERLAY
import core.api.*
import content.data.Quests
import core.game.bots.AIPlayer
import core.game.dialogue.Chathead
import core.game.node.entity.skill.Skills
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.ticksToSeconds
import core.tools.Log
import shared.consts.*

/**
 * Manages team enrolment, equipment and the countdown before the portal opens.
 * Artificial participants fill the lobby for single-player games.
 */
object GOPWaitingArea {

    var greenLobby = mutableListOf<Player>()
    var yellowLobby = mutableListOf<Player>()

    private const val MAX_TEAM_SIZE = 5

    // there is a 100 tick (60 second) lobby timer once there are enough players to start
    const val LOBBY_TIME = 100
    var lobbyTimer = LOBBY_TIME
    private val guildStartRegion = GOPUtils.guildStartLoc.regionId

    /**
     * Returns whether the lobby has enough players and balanced teams.
     */
    private fun canStart(): Boolean = greenLobby.size >= 2 && yellowLobby.size >= 2 && kotlin.math.abs(greenLobby.size - yellowLobby.size) <= 1

    /**
     * Checks whether a player is enrolled in either team.
     */
    fun contains(player: Player): Boolean = player in greenLobby || player in yellowLobby

    /**
     * Enrols an eligible player and supplies the selected team equipment.
     */
    fun joinLobby(player: Player, team: Team): Boolean {

        if (team == Team.NONE || player.location.regionId != guildStartRegion || player.location.z != GOPUtils.guildStartLoc.z) return false
        if (!player.isArtificial && getStatLevel(player, Skills.RUNECRAFTING) < 50) {
            sendMessage(player, "You need level 50 Runecrafting to join.")
            return false
        }

        if (!player.isArtificial && !isQuestComplete(player, Quests.RUNE_MYSTERIES.questName)) {
            sendMessage(player, "You need to complete Rune Mysteries to join.")
            return false
        }

        // only one game can be active at a time. Source: RuneHQ
        if (GOPSession.active != null) {
            // this needs an authentic source
            val round = GOPSession.active!!.currentAltarIndex
            val maxRounds = GOPSession.active!!.altars.size - 1
            sendDialogue(player, "There is an active game running. Try joining again once that game is finished. Current round: $round of $maxRounds.")
            return false
        }

        // you get a penalty timer if you abandon a game
        if (hasTimerActive(player, GOP_ABANDON)) {
            sendMessage(player, "You recently abandoned a game and must wait before joining a team.") // text is made up

            // debug info
            val timer = getTimer(player, GOP_ABANDON)
            if (timer != null) {
                val next = timer.nextExecution.minus(getWorldTicks().coerceAtLeast(0))
                val seconds = ticksToSeconds(next)
                player.debug("DEBUG: Penalty time left: $seconds seconds.")
            }

            return false
        }

        // check team size limit (5v5)
        val currentTeamSize = if (team == Team.GREEN) greenLobby.size else yellowLobby.size
        if (currentTeamSize >= MAX_TEAM_SIZE) {
            sendMessage(player, "That team is currently full.")
            return false
        }

        val otherTeamSize = if (team == Team.GREEN) yellowLobby.size else greenLobby.size
        if (currentTeamSize > otherTeamSize) {
            sendMessage(player, "That team already has more players than the other team.")
            return false
        }

        // check player is not currently on a team, and join team
        if (!contains(player)) {
            if (freeSlots(player) >= 2
                && getItemFromEquipment(player, EquipmentSlot.HEAD) == null
                && getItemFromEquipment(player, EquipmentSlot.WEAPON) == null) {
                // add team items and assign team
                if (team == Team.GREEN) {
                    greenLobby.add(player)
                    addItem(player, GOPDefinition.GREEN_REPELLER_13646)
                    addItem(player, GOPDefinition.GREEN_BARRIER_GENERATOR_13647)
                    replaceSlot(player, EquipmentSlot.HEAD.ordinal, Item(GOPDefinition.RUNECRAFTER_HAT_13613), container = Container.EQUIPMENT)
                    replaceSlot(player, EquipmentSlot.WEAPON.ordinal, Item(GOPDefinition.GREEN_ATTRACTOR_13645), container = Container.EQUIPMENT)
                    if (!player.isArtificial) sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_ACANTHA_8031, "Welcome to the green team, the place for intelligent individuals.")
                } else {
                    yellowLobby.add(player)
                    addItem(player, GOPDefinition.YELLOW_REPELLER_13644)
                    addItem(player, GOPDefinition.YELLOW_BARRIER_GENERATOR_13648)
                    replaceSlot(player, EquipmentSlot.HEAD.ordinal, Item(GOPDefinition.RUNECRAFTER_HAT_13612), container = Container.EQUIPMENT)
                    replaceSlot(player, EquipmentSlot.WEAPON.ordinal, Item(GOPDefinition.YELLOW_ATTRACTOR_13643), container = Container.EQUIPMENT)
                    if (!player.isArtificial) sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_VIEF_8030, "Excellent! You are now part of my team.")
                }

                setAttribute(player, GOPUtils.ATTR_GOP_TEAM, team)
                setVarbit(player, GOPDefinition.TEAM_VARBIT, if (team == Team.GREEN) 2 else 1)
                setVarbit(player, GOPDefinition.ACTIVITY_VARBIT, 0)
                GOPUtils.syncWand(player)

                // Fill both teams when the first human player joins the lobby.
                if (greenLobby.size + yellowLobby.size == 1 && !player.isArtificial) {
                    repeat(MAX_TEAM_SIZE * 2 - 1) {
                        val botTeam = if (greenLobby.size < yellowLobby.size) Team.GREEN else Team.YELLOW
                        try {
                            newBot(botTeam)
                        } catch (e: Exception) {
                            log(GOPWaitingArea::class.java, Log.WARN, "Could not spawn Great Orb Project bot: ${e.message}")
                        }
                    }
                    GOPBot.gameTerminated = false
                }

                // open overlay
                if (!player.isArtificial) openOverlay(player, GOP_OVERLAY)
                updateOverlay(player, team)

                return true
            } else {
                if (team == Team.GREEN) sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_ACANTHA_8031, "You need your head, right hand, and two free inventory slots, or I can't give you the necessary equipment.", Chathead.ANGRY)
                else sendNPCDialogue(player, NPCs.RCGUILD_WIZARD_VIEF_8030, "All that junk you're carrying will interfere with the magic. I'll need to give you a hat, put something in your hand, and two things in your inventory.")

                return false
            }
        } else {
            sendMessage(player, "You are already assigned to a team.")
            return false
        }
    }

    /**
     * Displays the current lobby state and countdown.
     */
    fun updateOverlay(player: Player, team: Team) {
        val emptyWinners = Array(8) { Team.NONE }

        // update text. either the lobby needs more players, or the lobby has enough players and is counting down to start the round.
        val isCountingDown = canStart()
        val stateText = if (isCountingDown) "Waiting for portal to open" else "Waiting for players to join"

        // update the actual interface
        GOPOverlay.updateInterface(
            player = player,
            team = team,
            portalOpen = false,
            greenScore = 0,
            yellowScore = 0,
            stateText = stateText,
            currentAltarIndex = -1,
            roundWinners = emptyWinners
        )

        // Show the lobby timer
        GOPOverlay.updateRoundTimer(player, team, lobbyTimer, LOBBY_TIME)
    }

    /**
     * Advances or resets the countdown according to team balance.
     */
    fun processLobby() {
        // check for players that have left the area
        checkLobbyOutOfBounds()

        (greenLobby + yellowLobby).forEach { GOPUtils.syncWand(it) }

        // check lobby size
        val total = greenLobby.size + yellowLobby.size
        if (total == 0) {
            lobbyTimer = LOBBY_TIME
            return
        }

        // check that there is at least one human
        val nonClankersGreen = greenLobby.any { !it.isArtificial }
        val nonClankersYellow = yellowLobby.any { !it.isArtificial }

        // if there are only bots left, clear them from the lobby
        if (!nonClankersGreen && !nonClankersYellow) {
            val participants = greenLobby + yellowLobby
            participants.forEach { leaveLobby(it) }
            greenLobby.clear()
            yellowLobby.clear()

            // flag back to the bot script to stop
            GOPBot.gameTerminated = true

            // reset timer
            lobbyTimer = LOBBY_TIME

            return
        }

        // need at least 2 on each team to play
        if (canStart()) {
            lobbyTimer--
            yellowLobby.forEach { player -> updateOverlay(player, Team.YELLOW) }
            greenLobby.forEach { player -> updateOverlay(player, Team.GREEN) }
            if (lobbyTimer <= 0 && GOPSession.active == null) {
                startGame()
                lobbyTimer = LOBBY_TIME
            }
        } else {
            lobbyTimer = LOBBY_TIME
            yellowLobby.forEach { updateOverlay(it, Team.YELLOW) }
            greenLobby.forEach { updateOverlay(it, Team.GREEN) }
        }
    }

    // checks if a player has left the lobby area
    private fun checkLobbyOutOfBounds() {
        val lobbyPlayers = greenLobby + yellowLobby
        lobbyPlayers.toList().forEach { player ->
            // if player isn't anywhere inside the GOP instances (guild or any altar), instantly desert them
            if (!player.isActive || player.location.regionId != guildStartRegion || player.location.z != GOPUtils.guildStartLoc.z) {
                leaveLobby(player, returnToGuild = !player.isActive)
            }
        }
    }

    // does what it says
    private fun startGame() {
        // create the list of participants in the lobby
        val allParticipants = mutableListOf<Player>()

        // add green team players
        greenLobby.forEach { player ->
            setAttribute(player, GOPUtils.ATTR_GOP_TEAM, Team.GREEN)
            allParticipants.add(player)
        }

        // add yellow team players
        yellowLobby.forEach { player ->
            setAttribute(player, GOPUtils.ATTR_GOP_TEAM, Team.YELLOW)
            allParticipants.add(player)
        }

        if (allParticipants.isEmpty()) return

        // start a new session with the combined list
        val session = GOPSession(allParticipants)
        GOPSession.active = session

        // clear lobbies
        greenLobby.clear()
        yellowLobby.clear()

        // start
        session.start()
    }

    /**
     * Removes a player from the lobby without applying an abandonment penalty.
     */
    fun leaveLobby(player: Player, returnToGuild: Boolean = true) {
        if (greenLobby.remove(player) || yellowLobby.remove(player)) {
            // remove from team
            GOPUtils.removeFromTeamAndTeleportGuild(player, returnToGuild)

            if (player is AIPlayer) AIPlayer.deregister(player.uid)
        }
    }
}
