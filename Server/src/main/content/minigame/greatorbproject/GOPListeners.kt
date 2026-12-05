package content.minigame.greatorbproject

import content.minigame.greatorbproject.GOPUtils.ATTR_ACTIVE_BARRIER
import content.minigame.greatorbproject.GOPUtils.BARRIER_DOWN
import content.minigame.greatorbproject.GOPUtils.BARRIER_UP
import content.minigame.greatorbproject.GOPUtils.guildStartLoc
import core.api.*
import core.game.component.ComponentDefinition
import core.game.component.InterfaceType
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.scenery.Constructed
import core.game.node.scenery.SceneryBuilder
import core.game.world.map.RegionManager
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.MapZone
import core.game.world.map.zone.ZoneBuilder
import core.tools.RandomFunction
import shared.consts.*

/**
 * Registers Great Orb Project interactions, world ticks and participant cleanup.
 * Routes wand, portal and barrier operations to the active session.
 *
 * @author oftheshire
 */
class GOPListeners : InteractionListener, TickListener, LogoutListener, StartupListener {

    // TODO: there are currently no bonuses implemented for wearing the runecrafter robes during a game.
    //  I need to find better info on what the bonuses are.
    //  Wiki says orb speed is boosted and wand reach is extended.


    /*
     * Sources:
     * Wiki: https://runescape.wiki/w/The_Great_Orb_Project?oldid=899925, https://runescape.wiki/w/The_Great_Orb_Project
     * General: https://www.youtube.com/watch?v=-0JCJeHGF1Y
     * Two sources that show that the game is non-instanced (there are outside players): https://www.youtube.com/watch?v=qgK8Ek_zh38, https://www.youtube.com/watch?v=eNoLy1iBUZ0
     * Source of barrier anims and some acantha text at the end: https://www.youtube.com/watch?v=lReO-E1XuOs, https://www.youtube.com/watch?v=4eCh2QsZlcY&t=47s
     */

    companion object {
        private val joiningWizards = intArrayOf(
            NPCs.RCGUILD_WIZARD_VIEF_8030, NPCs.RCGUILD_WIZARD_ACANTHA_8031,
            NPCs.RCGUILD_WIZARD_MALE1_8033, NPCs.RCGUILD_WIZARD_MALE2_8034, NPCs.RCGUILD_WIZARD_MALE3_8035, NPCs.RCGUILD_WIZARD_MALE4_8036,
            NPCs.RCGUILD_WIZARD_FEMALE1_8037, NPCs.RCGUILD_WIZARD_FEMALE2_8038, NPCs.RCGUILD_WIZARD_FEMALE3_8039, NPCs.RCGUILD_WIZARD_FEMALE4_8040
        )

        /**
         * Offers team enrolment or a penalty-free departure from the lobby.
         */
        fun offerJoin(player: Player, wizardId: Int) {
            if (GOPWaitingArea.contains(player)) {
                sendOptions(player, "Leave your team?", "Yes.", "No.")
                addDialogueAction(player) { p, button ->
                    closeDialogue(p)
                    if (button == 2) GOPWaitingArea.leaveLobby(p)
                }
                return
            }
            sendOptions(player, "Are you sure you want to join?", "Yes.", "No.")
            addDialogueAction(player) { p, button ->
                closeDialogue(p)
                if (button != 2) return@addDialogueAction
                val team = when (wizardId) {
                    NPCs.RCGUILD_WIZARD_VIEF_8030 -> Team.YELLOW
                    NPCs.RCGUILD_WIZARD_ACANTHA_8031 -> Team.GREEN
                    else -> when {
                        GOPWaitingArea.greenLobby.size < GOPWaitingArea.yellowLobby.size -> Team.GREEN
                        GOPWaitingArea.yellowLobby.size < GOPWaitingArea.greenLobby.size -> Team.YELLOW
                        RandomFunction.nextBool() -> Team.YELLOW
                        else -> Team.GREEN
                    }
                }
                GOPWaitingArea.joinLobby(p, team)
            }
        }

        private val orbs = intArrayOf(
            GOPDefinition.GREEN_ORB_8027, GOPDefinition.GREEN_ORB_8028,
            GOPDefinition.YELLOW_ORB_8023, GOPDefinition.YELLOW_ORB_8024
        )
    }

    // register regions as special map area so death can be overridden (below)
    override fun startup() {
        ComponentDefinition.forId(GOPOverlay.GOP_OVERLAY).apply {
            type = InterfaceType.OVERLAY
            isWalkable = true
        }
        ZoneBuilder.configure(object : MapZone("Great Orb Project", true) {
            override fun configure() {
                GOPUtils.validRegions.forEach { register(ZoneBorders.forRegion(it)) }
            }

            override fun startDeath(e: Entity, killer: Entity): Boolean {
                if (e is Player && (GOPWaitingArea.contains(e) || GOPSession.active?.participants?.contains(e) == true)) {
                    e.fullRestore()
                    GOPWaitingArea.leaveLobby(e)
                    GOPSession.active?.removePlayer(e)
                    return false
                }
                return true
            }
        })
    }

    // the overall tick for the game
    override fun tick() {

        // lobby needs at least 2 players on each team (authentically), then counts down 60s (100 ticks) to start a game
        GOPWaitingArea.processLobby()

        // if a game is active, process the game logic
        GOPSession.active?.tick()

    }

    // handles logouts if the player is in a game or lobby
    override fun logout(player: Player) {
        val inLobby = GOPWaitingArea.contains(player)
        val inGame = GOPSession.active?.participants?.contains(player) == true
        if (inLobby || inGame) {
            GOPWaitingArea.leaveLobby(player)
            GOPSession.active?.removePlayer(player)
            player.location = guildStartLoc
        }
    }

    // interaction listeners used in the game. joining teams, interacting with orbs, portals, barriers, etc.
    override fun defineListeners() {

        // Join options on the guild wizards.
        on(joiningWizards, IntType.NPC, "join", "join-game") { player, npc ->
            offerJoin(player, npc.id)
            return@on true
        }

        // portal to next altar
        on(GOPDefinition.PORTAL_8019, IntType.NPC, "enter") { player, node ->
            GOPSession.active?.handlePortal(player, node.asNpc())
            return@on true
        }

        // barrier generators. Each player only gets one barrier
        on(intArrayOf(GOPDefinition.GREEN_BARRIER_GENERATOR_13647, GOPDefinition.YELLOW_BARRIER_GENERATOR_13648), IntType.ITEM, "make-barrier") { player, node ->

            // can't make a barrier if the game isn't running
            val session = GOPSession.active
            if (session?.canPlay(player) != true) {
                return@on false
            }

            val team = getAttribute(player, GOPUtils.ATTR_GOP_TEAM, Team.NONE)
            val expected = if (team == Team.GREEN) GOPDefinition.GREEN_BARRIER_GENERATOR_13647 else GOPDefinition.YELLOW_BARRIER_GENERATOR_13648
            if (node.id != expected || !inInventory(player, node.id)) return@on false

            val scoreZone = session.altarScoreZones[session.currentAltarIndex] ?: return@on false
            if (scoreZone.insideBorder(player.location) || player.location.withinDistance(session.altars[session.currentAltarIndex], 1)) return@on false

            // get and spawn barrier
            val barrierId = if (node.id == GOPDefinition.GREEN_BARRIER_GENERATOR_13647) {
                GOPDefinition.BARRIER_38377
            } else {
                GOPDefinition.BARRIER_38378
            }

            val existing = getScenery(player.location)
            if (existing != null && existing !== getAttribute<core.game.node.scenery.Scenery?>(player, ATTR_ACTIVE_BARRIER, null)) return@on false
            GOPUtils.removeBarriers(player)
            val newBarrier = SceneryBuilder.add(Constructed(barrierId, player.location, 10, 0))

            animate(player, BARRIER_UP)
            setAttribute(player, ATTR_ACTIVE_BARRIER, newBarrier)
            session.recordActivity(player, orbInteraction = false)

            return@on true
        }

        // destroy barriers. Immediately succeed if you are the team player, otherwise it's a % chance.
        on(intArrayOf(GOPDefinition.BARRIER_38377, GOPDefinition.BARRIER_38378), IntType.SCENERY, "destroy") { player, node ->
            if (GOPSession.active?.canPlay(player) != true) return@on false
            val scenery = node.asScenery()
            if (!GOPUtils.isPresent(scenery) || scenery.location.regionId != player.location.regionId || scenery.location.z != player.location.z) return@on false
            val team = getAttribute(player, GOPUtils.ATTR_GOP_TEAM, Team.NONE)
            val isGreenBarrier = scenery.id == GOPDefinition.BARRIER_38377
            val barrierTeam = if (isGreenBarrier) Team.GREEN else Team.YELLOW

            if (team == barrierTeam) {
                animate(player, BARRIER_DOWN)
                removeScenery(scenery)
                sendMessage(player, "You break the barrier.") // all the message text is a guess
            } else {
                // chance to destroy is a guess. I use 50%
                if (kotlin.random.Random.nextBoolean()) {
                    animate(player, BARRIER_DOWN)
                    removeScenery(scenery)
                    sendMessage(player, "You break the barrier.")
                } else {
                    sendMessage(player, "You fail to break the barrier.")
                }
            }
            return@on true
        }

        // pass through barriers
        on(intArrayOf(GOPDefinition.BARRIER_38377, GOPDefinition.BARRIER_38378), IntType.SCENERY, "pass-through") { player, node ->
            if (GOPSession.active?.canPlay(player) != true) return@on false
            // face barrier, then try to walk through
            queueScript(player, 1) { stage ->
                when (stage) {
                    0 -> {
                        face(player, node)
                        return@queueScript keepRunning(player)
                    }
                    1 -> {
                        if (GOPSession.active?.canPlay(player) != true || !GOPUtils.isPresent(node.asScenery()) || !player.location.withinDistance(node.location, 1) || player.location == node.location) return@queueScript stopExecuting(player)
                        // calc new loc
                        val dx = Integer.signum(node.location.x - player.location.x)
                        val dy = Integer.signum(node.location.y - player.location.y)
                        val destination = node.location.transform(dx, dy, 0)

                        // check if walkable
                        if (RegionManager.isTeleportPermitted(destination)) {
                            forceMove(player, player.location, destination, 0, 1)
                        } else {
                            sendMessage(player, "Something is blocking the other side.")
                        }
                        return@queueScript stopExecuting(player)
                    }
                }
                return@queueScript stopExecuting(player)
            }
            return@on stopExecuting(player)
        }

        // Prevent removal of the team hat during the game.
        onUnequip(intArrayOf(GOPDefinition.RUNECRAFTER_HAT_13613, GOPDefinition.RUNECRAFTER_HAT_13612)) { player, _ ->
            if (!GOPWaitingArea.contains(player) && GOPSession.active?.participants?.contains(player) != true) return@onUnequip true
            sendMessage(player, "You can't remove that hat during the game.")
            return@onUnequip false
        }

        // destroying the team items will kick you
        on(intArrayOf(
            GOPDefinition.GREEN_ATTRACTOR_13645, GOPDefinition.GREEN_REPELLER_13646, GOPDefinition.GREEN_BARRIER_GENERATOR_13647,
            GOPDefinition.YELLOW_ATTRACTOR_13643, GOPDefinition.YELLOW_REPELLER_13644, GOPDefinition.YELLOW_BARRIER_GENERATOR_13648
        ), IntType.ITEM, "destroy") { player, item ->
            if (!GOPWaitingArea.contains(player) && GOPSession.active?.participants?.contains(player) != true) return@on false
            // destroy items dialog taken from dropListener
            player.dialogueInterpreter.sendDestroyItem(item.id, item.name)
            addDialogueAction(player) { player, button ->
                // "yes"
                if (button == 3 && (GOPWaitingArea.contains(player) || GOPSession.active?.participants?.contains(player) == true) && inInventory(player, item.id)) {
                    playAudio(player, Sounds.DESTROY_OBJECT_2381)
                    GOPWaitingArea.leaveLobby(player)
                    GOPSession.active?.removePlayer(player)
                    closeDialogue(player)
                }
            }
            return@on true
        }

        // orb attract interact
        on(intArrayOf(GOPDefinition.GREEN_ORB_8027, GOPDefinition.YELLOW_ORB_8023), IntType.NPC, "attract") { player, npc ->
            // check if player is in the session
            val session = GOPSession.active
            if (session != null && session.canPlay(player)) {
                val wand = getItemFromEquipment(player, EquipmentSlot.WEAPON)
                when (wand?.id) {
                    // needs attractor wand (green team)
                    GOPDefinition.GREEN_ATTRACTOR_13645 -> {
                        if (session.ticksRemaining <= 50 && npc.id == GOPDefinition.YELLOW_ORB_8021) {
                            // in the last 30 seconds, you can only interact with team orbs.
                            sendMessage(player, "You can only interact with the green orbs in the last 30 seconds of the round.")
                        } else {
                            session.currentRound?.orbTargetLock(npc.asNpc(), player, attract = true, Team.GREEN)
                        }
                    }

                    // needs attractor wand (yellow team)
                    GOPDefinition.YELLOW_ATTRACTOR_13643 -> {
                        if (session.ticksRemaining <= 50 && npc.id == GOPDefinition.GREEN_ORB_8025) {
                            // in the last 30 seconds, you can only interact with team orbs
                            sendMessage(player, "You can only interact with the yellow orbs in the last 30 seconds of the round.")
                        } else {
                            session.currentRound?.orbTargetLock(npc.asNpc(), player, attract = true, Team.YELLOW)
                        }
                    }

                    else -> sendMessage(player, "You need to wield your attractor wand for this.")
                }
            }
            return@on true
        }

        // orb repel interact
        on(intArrayOf(GOPDefinition.GREEN_ORB_8028, GOPDefinition.YELLOW_ORB_8024), IntType.NPC, "repel") { player, npc ->
            // check if player is in the session
            val session = GOPSession.active
            if (session != null && session.canPlay(player)) {
                val wand = getItemFromEquipment(player, EquipmentSlot.WEAPON)
                when (wand?.id) {
                    // needs repeller wand (green team)
                    GOPDefinition.GREEN_REPELLER_13646 -> {
                        if (session.ticksRemaining <= 50 && npc.id == GOPDefinition.YELLOW_ORB_8021) {
                            // in the last 30 seconds, you can only interact with team orbs.
                            sendMessage(player, "You can only interact with the green orbs in the last 30 seconds of the round.")
                        } else {
                            session.currentRound?.orbTargetLock(npc.asNpc(), player, attract = false, Team.GREEN)
                        }
                    }

                    // needs repeller wand (yellow team)
                    GOPDefinition.YELLOW_REPELLER_13644 -> {
                        if (session.ticksRemaining <= 50 && npc.id == GOPDefinition.GREEN_ORB_8025) {
                            // in the last 30 seconds, you can only interact with team orbs.
                            sendMessage(player, "You can only interact with the yellow orbs in the last 30 seconds of the round.")
                        } else {
                            session.currentRound?.orbTargetLock(npc.asNpc(), player, attract = false, Team.YELLOW)
                        }
                    }

                    else -> sendMessage(player, "You need to wield your repeller wand for this.")
                }
            }
            return@on true
        }

        // change orb from attract to repel, and change wand
        on(orbs, IntType.NPC, "change-wand") { player, npc ->
            val session = GOPSession.active ?: return@on false
            if (!session.canPlay(player) || session.currentRound?.isReady(npc.asNpc()) != true || player.location.getDistance(npc.location) > 10 || !core.game.node.entity.combat.CombatSwingHandler.isProjectileClipped(player, npc, false)) return@on false

            // change wand
            val currentWand = getItemFromEquipment(player, EquipmentSlot.WEAPON) ?: return@on true
            val changed = when (currentWand.id) {
                GOPDefinition.GREEN_ATTRACTOR_13645 -> GOPUtils.swapWand(player, GOPDefinition.GREEN_REPELLER_13646)
                GOPDefinition.YELLOW_ATTRACTOR_13643 -> GOPUtils.swapWand(player, GOPDefinition.YELLOW_REPELLER_13644)
                GOPDefinition.GREEN_REPELLER_13646 -> GOPUtils.swapWand(player, GOPDefinition.GREEN_ATTRACTOR_13645)
                GOPDefinition.YELLOW_REPELLER_13644 -> GOPUtils.swapWand(player, GOPDefinition.YELLOW_ATTRACTOR_13643)
                else -> false
            }
            if (changed) session.currentRound?.transformOrb(player, npc.asNpc())
            return@on true
        }

    }

    override fun defineDestinationOverrides() {
        // Destroying a barrier does not require walking to it.
        setDest(IntType.SCENERY, intArrayOf(GOPDefinition.BARRIER_38377, GOPDefinition.BARRIER_38378), "destroy") { entity, _ -> entity.location }

        // override destination for orbs (you can interact up to 10 tiles away just like it is ranged or magic combat)
        setDest(IntType.NPC, orbs, "attract", "repel", "change-wand") { entity, node ->
            val dist = entity.location.getDistance(node.location)
            val hasLos = core.game.node.entity.combat.CombatSwingHandler.isProjectileClipped(entity, node.asNpc(), false)

            // check that player is within 10 tiles and has line of sight
            if (dist <= 10 && hasLos) {
                return@setDest entity.location
            }

            // otherwise continue
            return@setDest node.location
        }
    }
}
