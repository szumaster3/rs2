package content.region.misthalin.lumbridge.quest.restless_ghost.plugin

import content.data.Quests
import content.region.misthalin.lumbridge.quest.restless_ghost.RestlessGhost
import content.region.misthalin.lumbridge.quest.restless_ghost.cutscene.RestlessGhostCutscene
import content.region.misthalin.lumbridge.quest.restless_ghost.npc.RestlessGhostNPC
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery as WorldScenery
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.map.RegionManager
import shared.consts.*

/**
 * @author 'Vexia
 * @author 'Vexia (original RestlessGhostPlugin.RestlessGhostNPC)
 */
class RestlessGhostPlugin : InteractionListener {
    override fun defineListeners() {
        on(COFFIN_IDS, IntType.SCENERY, "open", "close", "search") { player, node ->
            val coffin = node.asScenery()
            when (getUsedOption(player)) {
                "open", "close" -> toggleCoffin(player, coffin)
                "search" -> searchCoffin(player, coffin)
            }
            return@on true
        }

        on(ROCK_IDS, IntType.SCENERY, "search") { player, node ->
            searchRocks(player, node.location)
            return@on true
        }

        onUseWith(IntType.NPC, Items.MUDDY_SKULL_553, NPCs.GHOSTX_457) { player, _, with ->
            sendMessage(player, "I can't give it to him. It goes right through him.")
            openDialogue(player, NPCs.GHOSTX_457, with.asNpc(), "skull")
            return@onUseWith true
        }

        onUseWith(IntType.NPC, Items.MUDDY_SKULL_553, NPCs.FATHER_AERECK_456) { player, _, with ->
            openDialogue(player, NPCs.FATHER_AERECK_456, with.asNpc(), "skull")
            return@onUseWith true
        }

        onUseWith(IntType.SCENERY, Items.MUDDY_SKULL_553, *COFFIN_IDS) { player, _, with ->
            if (with.id == Scenery.COFFIN_2145) {
                sendPlayerDialogue(player, "Maybe I should first open it.")
            } else {
                placeSkull(player)
            }
            return@onUseWith true
        }
    }

    /**
     * Opens or closes the coffin and summons the ghost when appropriate.
     */
    private fun toggleCoffin(player: Player, coffin: WorldScenery) {
        val closed = coffin.id == Scenery.COFFIN_2145
        lock(player, 2)
        animate(player, if (closed) Animations.HUMAN_OPENCHEST_536 else Animations.HUMAN_CLOSECHEST_535)
        playAudio(player, if (closed) Sounds.OPEN_HEAVY_54 else Sounds.COFFIN_CLOSE_53)
        replaceScenery(coffin, if (closed) Scenery.COFFIN_15061 else Scenery.COFFIN_2145, -1)
        val message = if (closed) "You open the coffin." else "You close the coffin."
        sendMessage(player, message)
        if (closed) sendDialogue(player, message)

        if (closed && !isQuestComplete(player, Quests.THE_RESTLESS_GHOST.questName)) {
            playAudio(player, Sounds.RG_GHOST_APPROACH_1743, 1)
            val ghost = GHOST ?: RestlessGhostNPC(NPCs.GHOSTX_457, Location.create(3250, 3195, 0)).also {
                it.init()
                it.isInvisible = true
                GHOST = it
            }
            if (ghost.isInvisible) {
                val destination = Location.create(3250, 3192, 0)
                spawnProjectile(
                    source = destination,
                    dest = destination.transform(0, 3, 0),
                    projectile = Graphics.RESTLESS_GHOST_TRAVEL_668,
                    startHeight = 30,
                    endHeight = 42,
                    delay = 0,
                    speed = 30,
                    angle = 0,
                )
                sendGhost(ghost)
            }
        }
    }

    /**
     * Searches the coffin and offers to return the skull if available.
     */
    private fun searchCoffin(player: Player, coffin: WorldScenery) {
        val stage = getQuestStage(player, Quests.THE_RESTLESS_GHOST.questName)
        if (stage < 20 || stage >= 100 || coffin.id == Scenery.COFFIN_2145) {
            val message = "You search the coffin and find some human remains. There's no point in disturbing them."
            sendMessage(player, message)
            if (stage >= 100) sendDialogue(player, message)
            return
        }
        if (stage == 40 && inInventory(player, Items.MUDDY_SKULL_553)) {
            sendDialogue(player, "There's a skeleton without a skull in here.")
            addDialogueAction(player) { p, _ ->
                sendOptions(p, "Select an Option", "Put the skull in the coffin.", "Cancel.")
                addDialogueAction(p) { who, button ->
                    closeDialogue(who)
                    if (button == 2 && who.location.withinDistance(coffin.location, 4)) {
                        val current = getScenery(coffin.location)
                        if (current != null && current.id in COFFIN_IDS && current.id != Scenery.COFFIN_2145) {
                            placeSkull(who)
                        }
                    }
                }
            }
        } else {
            val message = "There's a skeleton without a skull in here. There's no point in disturbing it."
            sendMessage(player, message)
            sendDialogue(player, message)
        }
    }

    /**
     * Returns the skull and starts the original quest cutscene.
     */
    private fun placeSkull(player: Player) {
        if (getQuestStage(player, Quests.THE_RESTLESS_GHOST.questName) != 40 ||
            getAttribute(player, RestlessGhost.CUTSCENE_PENDING, false)
        ) return
        if (!removeItem(player, Item(Items.MUDDY_SKULL_553))) return
        setAttribute(player, RestlessGhost.CUTSCENE_PENDING, true)
        setVarbit(player, Vars.VARBIT_RESTLESS_GHOST_PUT_SKULL_2129, 1, true)
        animate(player, Animations.HUMAN_LOCKEDCHEST_537)
        playAudio(player, Sounds.RG_PLACE_SKULL_1744)
        sendMessage(player, "You put the skull in the coffin.")
        RestlessGhostCutscene(player).start(true)
    }

    /**
     * Retrieves the missing skull from the rocks in Lumbridge Swamp.
     */
    private fun searchRocks(player: Player, location: Location) {
        val stage = getQuestStage(player, Quests.THE_RESTLESS_GHOST.questName)
        if (getAttribute(player, RestlessGhost.CUTSCENE_PENDING, false)) {
            if (player.getCutscene() is RestlessGhostCutscene) return
            removeAttribute(player, RestlessGhost.CUTSCENE_PENDING)
        }
        if (stage !in 30..40) {
            val message = "There's nothing there of any interest."
            sendMessage(player, message)
            sendDialogue(player, message)
            return
        }
        if (inInventory(player, Items.MUDDY_SKULL_553) || inBank(player, Items.MUDDY_SKULL_553)) {
            sendMessage(player, "You already have the ghost's skull.")
            return
        }
        if (freeSlots(player) == 0 || !addItem(player, Items.MUDDY_SKULL_553)) {
            sendMessage(player, "You don't have enough inventory space to take the skull.")
            return
        }
        setVarbit(player, Vars.VARBIT_RESTLESS_GHOST_PUT_SKULL_2129, 0, true)
        setVarbit(player, ROCKS_SEARCHED_VARBIT, 1, true)
        sendMessage(player, "You take the skull from the pile of rocks.")
        if (stage == 30) {
            setQuestStage(player, Quests.THE_RESTLESS_GHOST.questName, 40)
        }
        val message = "A skeleton warlock has appeared!"
        sendMessage(player, message)
        sendDialogue(player, message)
        spawnSkeleton(player, location)
    }

    /**
     * Makes the ghost visible temporarily.
     */
    private fun sendGhost(ghost: RestlessGhostNPC) {
        ghost.isInvisible = false
        Pulser.submit(object : Pulse(100, ghost) {
            override fun pulse(): Boolean {
                ghost.isInvisible = true
                return true
            }
        })
    }

    /**
     * Spawns the skeleton warlock near the searched rocks.
     */
    private fun spawnSkeleton(player: Player, location: Location) {
        val spawn = listOf(
            location.transform(1, 0, 0), location.transform(-1, 0, 0),
            location.transform(0, 1, 0), location.transform(0, -1, 0),
        ).firstOrNull { it != player.location && !RegionManager.isClipped(it) } ?: player.location
        val skeleton = core.game.node.entity.npc.NPC.create(NPCs.SKULL_SKELETON_459, spawn)
        skeleton.init()
        playAudio(player, Sounds.RG_SKELETON_AWAKE_1746)
        skeleton.attack(player)
    }

    companion object {
        val COFFIN_IDS = intArrayOf(
            Scenery.COFFIN_2145,
            Scenery.COFFIN_15052,
            Scenery.COFFIN_15053,
            Scenery.COFFIN_15061,
        )
        private val ROCK_IDS = intArrayOf(47713, 47714, 47715)
        private const val ROCKS_SEARCHED_VARBIT = 2130
        var GHOST: RestlessGhostNPC? = null
    }
}
