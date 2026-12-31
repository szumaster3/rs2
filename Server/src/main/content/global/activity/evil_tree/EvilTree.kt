package content.global.activity.evil_tree

import com.google.gson.JsonObject
import core.ServerConstants
import core.ServerStore
import core.game.world.repository.Repository
import core.tools.Log
import core.tools.minutesToTicks
import core.tools.secondsToTicks
import core.ServerStore.Companion.getInt
import core.ServerStore.Companion.getString
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.GameWorld
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations
import shared.consts.Graphics
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds

/**
 * Represents the Evil Tree Distraction and Diversion.
 * Helper bots are enabled by setting `enable_bots = true` in worldprops.
 */
internal object EvilTree {
    val REMAINS_TICKS = minutesToTicks(5)
    private val INTERVAL = minutesToTicks(120)
    private val store get() = ServerStore.getArchive("evil-tree")
    private var current: EvilTreeEvent? = null
    private var nextSpawnAt = 0
    private var nextSite: EvilTreeSite? = null
    private var nextHint: String? = null

    fun scheduleNextSpawn(now: Int) {
        nextSpawnAt = now + INTERVAL
    }

    fun tick() {
        if (GameWorld.settings?.isMembers == false) return
        val now = GameWorld.ticks
        if (current == null) {
            if (!store.has("location") && now < nextSpawnAt) return
            current = if (store.has("location")) {
                val site = EvilTreeSite.values().firstOrNull { it.displayName == store.getString("location") }
                val tile = site?.clearing()
                if (site != null && tile != null) {
                    EvilTreeEvent(store, site, tile, site.hints.random().text, now.toLong())
                } else {
                    store.keySet().toList().forEach { store.remove(it) }
                    spawn(now)
                }
            } else spawn(now)
            if (current == null) return
            if (current?.stage == 6) scheduleNextSpawn(now)
        }
        if (current?.update(now) == true) {
            store.keySet().toList().forEach { store.remove(it) }
            current = null
        }
    }

    private fun spawn(now: Int): EvilTreeEvent? {
        val planned = plannedSite()
        val forecast = planned?.hints?.firstOrNull { it.text == nextHint }
        val sites = if (planned == null || forecast == null) {
            EvilTreeSite.values().toList().shuffled()
        } else {
            // If the reserved clearing is occupied, other sites with the same hint remain valid.
            listOf(planned) + EvilTreeSite.values().filter { it != planned && forecast in it.hints }.shuffled()
        }
        for (site in sites) {
            val tile = site.clearing() ?: continue
            val data = store
            data.addProperty("location", site.displayName)
            data.addProperty("type", EvilTreeType.values().random().typeId)
            data.addProperty("stage", 0)
            data.addProperty("health", 10000)
            nextSite = null
            nextHint = null
            for (p in RegionManager.getLocalPlayers(tile, 24)) {
                sendGraphics(Graphics.EVILTREE_ROOTS_UP_FROM_GROUND_GRAB_314, p.location)
                sendMessage(p, "Strange roots burst from the ground nearby!")
            }
            return EvilTreeEvent(data, site, tile, (forecast ?: site.hints.random()).text, now.toLong())
        }
        nextSpawnAt = now + minutesToTicks(1)
        return null
    }

    private fun plannedSite() = nextSite

    // Reserve the site once a forecast is requested so the hint matches the next event.
    fun upcomingHint(): String? {
        val site = plannedSite() ?: EvilTreeSite.values().toList().shuffled().firstOrNull { it.clearing() != null } ?: return null
        val hint = site.hints.firstOrNull { it.text == nextHint } ?: site.hints.random()
        nextSite = site
        nextHint = hint.text
        return hint.text
    }

    fun target(node: Scenery) = current?.takeIf { it.owns(node) }

    fun report(): String {
        val event = current
        if (event != null && event.stage < 5) return "A sapling has sprouted. It can be found ${event.hint}."
        if (event?.stage == 5) return "An evil tree is fully grown ${event.hint}."
        val minutes = minutesUntilSpawn()
        return "I sense another evil tree in about ${minutes.coerceAtLeast(1)} minutes."
    }

    fun hasSapling() = current?.growth?.isSapling == true

    fun saplingHint() = current?.takeIf { it.stage < 5 }?.hint

    fun matureId() = current?.takeIf { it.stage == 5 }?.id

    fun matureHint(id: Long) = current?.takeIf { it.id == id && it.stage == 5 }?.hint

    fun recentlyKilled() = current?.stage == 6

    fun minutesUntilSpawn(): Int {
        val remaining = (nextSpawnAt - GameWorld.ticks).coerceAtLeast(0)
        val minute = minutesToTicks(1)
        return (remaining + minute - 1) / minute
    }

    fun arrival(player: Player, id: Long): Location? =
        current?.takeIf { it.id == id && it.stage == 5 && it.site.accessible(player) }?.landing()

    fun adminLocation() = current?.landing()
}

internal class EvilTreeEvent(
    private val data: JsonObject,
    val site: EvilTreeSite,
    private val centre: Location,
    val hint: String,
    val id: Long,
) {
    val type = EvilTreeType.read(data)
    val growth = EvilTreeGrowth(data)
    val stage get() = growth.stage
    private val participants = JsonObject()
    private val fires = JsonObject()
    private var hasHelpers = false
    private val roots = JsonObject()
    private var diedAt = GameWorld.ticks
    private var lastDamageAt = growth.maturedAt
    val hp get() = data.getInt("health", 10000)
    private val offsets = listOf(0 to 2, 2 to 0, 0 to -2, -2 to 0)
    private val shatterEffects = intArrayOf(
        Graphics.EVILTREE_ROOTS_SHATTERED_315,
        Graphics.EVILTREE_ROOTS_SHATTERED_EAST_318,
        Graphics.EVILTREE_ROOTS_SHATTERED_SOUTH_317,
        Graphics.EVILTREE_ROOTS_SHATTERED_WEST_316,
    )
    // Two flames per side, flanking each root. Keep the slot order clockwise.
    private val spots = listOf(-1 to 2, 1 to 2, 2 to 1, 2 to -1, 1 to -2, -1 to -2, -2 to -1, -2 to 1).map { tile(it) }
    private var tree: Scenery? = null
    private val rootObjects = mutableMapOf<Int, Scenery>()
    private val fireObjects = mutableMapOf<Int, Scenery>()
    private var guide: EvilTreeLeprechaunNPC? = null
    private var attackAt = 0
    private val helpers = mutableListOf<EvilTreeBot>()
    private var nextHelperAt = 0
    private val approaches = spots.filterIndexed { i, _ -> i % 2 == 0 }

    private fun tile(offset: Pair<Int, Int>) = centre.transform(offset.first, offset.second, 0)
    fun landing(): Location? {
        EvilTreeSite.arrivalTile(centre)?.let { return it }
        return offsets.map { (x, y) -> centre.transform(x * 2, y * 2, 0) }.firstOrNull { EvilTreeSite.free(it) }
    }
    fun owns(node: Scenery) = tree === node || isRoot(node)
    fun isRoot(node: Scenery) = rootObjects.values.any { it === node }

    fun update(now: Int): Boolean {
        growth.update(now) { nurturers ->
            for (p in RegionManager.getLocalPlayers(centre, 10)) {
                if (nurturers.has(p.username.lowercase())) rewardXP(p, Skills.FARMING, type.nurtureXp)
            }
        }
        if (stage == 5) advanceDamage(now)
        if (stage == 6 && now >= diedAt + EvilTree.REMAINS_TICKS) {
            tree?.let { SceneryBuilder.remove(it) }
            tree = null
            guide?.clear()
            return true
        }
        if (guide == null) {
            val spawn = EvilTreeSite.guideTile(centre)
            val alive = stage < 6
            if (spawn != null) guide = EvilTreeLeprechaunNPC(this).apply {
                location = spawn
                init()
                isRespawn = false
                setWalkRadius(3)
                isWalks = alive
            }
        }
        display()
        if (stage == 5) {
            surroundings(now)
            updateHelpers(now)
            guide?.encourage(now)
        }
        return false
    }

    // Process damage every ten game ticks.
    // Once the tree falls no later fire pulses can grant credit or extend the claim window.
    private fun advanceDamage(now: Int) {
        val mature = growth.maturedAt
        var at = maxOf(lastDamageAt, mature)
        if (at + secondsToTicks(6) > now) return
        val owners = fires.entrySet().map { it.value.asString }
        while (at + secondsToTicks(6) <= now && at < mature + minutesToTicks(30)) {
            at += secondsToTicks(6)
            for (owner in owners) credit(owner, 1)
            var remaining = hp - owners.size * 12
            val elapsed = at - mature
            if (elapsed % minutesToTicks(10) == 0) {
                val cap = when (elapsed) {
                    minutesToTicks(10) -> 5000
                    minutesToTicks(20) -> 2500
                    else -> 0
                }
                if (remaining > cap && now - at < secondsToTicks(6)) {
                    sendGraphics(Graphics.EVILTREE_LIGHTNING_STRIKE_313, centre)
                    for (p in RegionManager.getLocalPlayers(centre, 12)) playAudio(p, Sounds.LIGHTNING_1471)
                }
                remaining = minOf(remaining, cap)
            }
            data.addProperty("health", remaining.coerceAtLeast(0))
            if (remaining <= 0) {
                die(at)
                return
            }
        }
        lastDamageAt = at
    }

    private fun display() {
        val model = when (stage) {
            6 -> type.fallen
            5 -> type.models[if (hp > 5000) 0 else if (hp > 2500) 1 else 2]
            else -> EvilTreeType.growth[stage]
        }
        if (tree?.id == model) return
        // Only the transition from a sapling to a 3x3 tree expands the footprint.
        if (stage >= 3 && tree?.sizeX == 1) {
            for (p in RegionManager.getLocalPlayersMaxNorm(centre, 1)) {
                stepAside(p, expanding = true)
            }
        }
        tree?.let { SceneryBuilder.remove(it) }
        tree = SceneryBuilder.add(Scenery(model, if (stage < 3) centre else centre.transform(-1, -1, 0)))
    }

    private fun occupants(loc: Location) = RegionManager.getLocalPlayers(loc, 1).filter { it.location == loc }

    private fun stepAside(p: Player, expanding: Boolean): Boolean {
        if (p.locks.isMovementLocked()) return false
        val directions = listOf(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)
        for (dir in directions) {
            val dest = p.location.transform(dir.stepX, dir.stepY, 0)
            if (expanding && dest.withinMaxnormDistance(centre, 1)) continue
            if (!canStep(p, dir) || !EvilTreeSite.free(dest) || occupants(dest).isNotEmpty()) continue
            forceMove(p, p.location, dest, 0, ticksToCycles(ceil(p.location.getDistance(dest)).toInt()))
            return true
        }
        return false
    }

    private fun surroundings(now: Int) {
        for (i in offsets.indices) {
            if (i in rootObjects || now < roots.getInt("return$i")) continue
            val loc = tile(offsets[i])
            if (!EvilTreeSite.free(loc)) continue
            val standing = occupants(loc)
            if (standing.isNotEmpty()) {
                for (p in standing) {
                    if (stepAside(p, expanding = false)) {
                        sendMessage(p, "You dive out of the way as new root bursts from the ground.")
                    }
                }
                continue
            }
            sendGraphics(Graphics.EVILTREE_ROOTS_UP_FROM_GROUND_GRAB_314, loc)
            rootObjects[i] = SceneryBuilder.add(Scenery(EvilTreeType.roots[i], loc))
        }

        if (attackAt == 0) attackAt = now + secondsToTicks(12)
        if (now >= attackAt) {
            attackAt = now + secondsToTicks(12)
            val root = rootObjects.values.randomOrNull() ?: return
            for (p in RegionManager.getLocalPlayers(root.location, 1)) {
                if (p.locks.isMovementLocked()) continue
                sendGraphics(Graphics.EVILTREE_ROOTS_UP_FROM_GROUND_GRAB_314, p.location)
                sendMessage(p, "The evil root sweeps you out of the way.")
                stun(p, 3, false)
            }
        }
    }

    fun startCutting(player: Player) {
        if (!player.isArtificial && stage == 5) hasHelpers = true
    }

    val helperCount get() = if (stage == 5 && hasHelpers) 3 else 0

    // Once summoned the crew belongs to this tree, for the duration of this runtime event.
    private fun updateHelpers(now: Int) {
        helpers.removeAll { !it.running || !it.bot.isActive }
        if (GameWorld.settings?.enable_bots != true) {
            dismissHelpers()
            return
        }
        if (helpers.size >= helperCount || now < nextHelperAt) return
        nextHelperAt = now + secondsToTicks(3)
        if (Repository.players.size >= ServerConstants.MAX_PLAYERS - 1) return
        val position = approaches.firstOrNull { loc ->
            helpers.none { it.position == loc } &&
                (EvilTreeSite.free(loc) || fireObjects.values.any { it.location == loc }) &&
                RegionManager.getLocalPlayers(loc, 1).none { it.location == loc } &&
                RegionManager.getLocalNpcs(loc, 1).none { it.location == loc }
        } ?: return
        try {
            helpers.add(EvilTreeBot.spawn(this, position, helpers.size))
        } catch (e: IllegalStateException) {
            nextHelperAt = now + minutesToTicks(1)
            log(this::class.java, Log.ERR, "Cannot spawn an evil tree helper: ${e.message}")
        }
    }

    fun helperTarget(p: Player): Scenery? {
        if (stage != 5 || !p.isArtificial || helpers.none { it.running && it.bot === p }) return null
        return tree
    }

    private fun dismissHelpers() {
        for (helper in helpers) helper.dismiss()
        helpers.clear()
    }

    private fun die(now: Int) {
        data.addProperty("stage", 6)
        guide?.apply {
            transform(NPCs.EVILTREE_LEPRECHAUN_418)
            isWalks = false
            walkingQueue.reset()
        }
        dismissHelpers()
        diedAt = now
        EvilTree.scheduleNextSpawn(now)
        EvilTreeRewards.finish(id, type, participants, now)
        for (obj in rootObjects.values + fireObjects.values) SceneryBuilder.remove(obj)
        rootObjects.clear()
        fireObjects.clear()
        if (tree != null) display()
    }

    private fun credit(key: String, points: Int) {
        participants.addProperty(key, (participants.getInt(key) + points).coerceAtMost(100))
    }

    fun inspect(p: Player) {
        clearScripts(p)
        // https://youtu.be/Bvi8Cr17MRM?si=_q714j-U7XIM5X2P&t=78
        val name = when (type) {
            EvilTreeType.NORMAL -> "an evil tree"
            EvilTreeType.OAK -> "an Oak evil tree"
            EvilTreeType.ELDER -> "an Elder evil tree"
            else -> "a ${type.name.lowercase().replaceFirstChar { it.uppercase() }} evil tree"
        }
        p.dialogueInterpreter.sendDialogue(
            "This is $name. A Woodcutting / Firemaking level of at",
            "least ${type.level} is required to interact with this tree and the surrounding",
            "roots."
        )
        addDialogueAction(p) { player, _ ->
            val health = if (hp in 1..999) "less than 10%" else "${(hp + 99) / 100}%"
            val reward = participants.getInt(player.username.lowercase())
            player.dialogueInterpreter.sendDialogue(
                "The tree currently has $health of its health remaining. Your",
                "help has earned you $reward% of your available rewards."
            )
        }
    }

    fun nurture(p: Player) {
        val key = p.username.lowercase()
        val nurturers = growth.nurturers
        if (nurturers.has(key)) {
            sendMessage(p, "You've already tended this stage of the sapling.")
            return
        }
        if (!EvilTreeRewards.join(p, participants)) return
        nurturers.addProperty(key, true)
        animate(p, Animations.EVILTREE_HUMAN_NURTURING_SAPLING_1132)
        growth.nurture(GameWorld.ticks)
        sendMessage(p, "You tend the sapling. Stay nearby until it grows.")
    }

    fun light(p: Player) {
        if (stage != 5) return
        if (getDynLevel(p, Skills.FIREMAKING) < type.level) {
            sendMessage(p, "You need level ${type.level} Firemaking to light this tree.")
            return
        }
        if (!inInventory(p, Items.TINDERBOX_590) || !inInventory(p, Items.EVIL_TREE_KINDLING_14666)) {
            sendMessage(p, "You need a tinderbox and evil tree kindling.")
            return
        }
        val slot = spots.indices.filter { !fires.has("$it") && EvilTreeSite.free(spots[it]) }
            .minByOrNull { spots[it].getDistance(p.location) }
        if (slot == null) {
            sendMessage(p, if (fires.size() == spots.size) "There is nowhere left to light a fire."
                else "The remaining fire spots are blocked. Try moving to another side of the tree.")
            return
        }
        if (!EvilTreeRewards.join(p, participants) || !removeItem(p, Item(Items.EVIL_TREE_KINDLING_14666))) return
        sendMessage(p, "You crouch to light the kindling.")
        startCutting(p)
        fires.addProperty("$slot", p.username.lowercase())

        animate(p, Animations.HUMAN_CREATEFIRE_733)
        rewardXP(p, Skills.FIREMAKING, type.fireXp)
    }

    fun join(p: Player): Boolean {
        if (p.isArtificial) return helperTarget(p) != null
        if (!EvilTreeRewards.join(p, participants)) return false
        return true
    }

    fun chop(p: Player, node: Scenery, multiplier: Double): Boolean {
        if (stage != 5 || !owns(node)) return true
        val root = rootObjects.entries.firstOrNull { it.value === node }?.key
        if (p.isArtificial && node !== helperTarget(p)) return true
        if (root == null) {
            if (!p.isArtificial) {
                credit(p.username.lowercase(), 2)
                rewardXP(p, Skills.WOODCUTTING, type.chopXp * multiplier)
            }
            data.addProperty("health", hp - (if (p.isArtificial) 18 else 35))
            if (hp <= 0) die(GameWorld.ticks)
            return stage == 6
        }
        rewardXP(p, Skills.WOODCUTTING, type.rootXp * multiplier)
        val hits = roots.getInt("hits$root") + 1
        roots.addProperty("hits$root", hits % 3)
        if (hits < 3) return false
        sendGraphics(shatterEffects[root], node.location)
        SceneryBuilder.remove(node)
        rootObjects.remove(root)
        roots.addProperty("return$root", GameWorld.ticks + secondsToTicks(18))
        addItemOrDrop(p, Items.EVIL_TREE_KINDLING_14666, 1)
        return true
    }
}
