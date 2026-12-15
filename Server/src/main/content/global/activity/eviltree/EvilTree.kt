package content.global.activity.eviltree

import com.google.gson.JsonObject
import core.ServerConstants
import core.ServerStore
import core.game.world.repository.Repository
import core.tools.Log
import core.ServerStore.Companion.getInt
import core.ServerStore.Companion.getLong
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
import shared.consts.Animations
import shared.consts.Graphics
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds
import shared.consts.Scenery as Objects

internal object EvilTree {
    const val REMAINS_MS = 300_000L
    const val INTERVAL = 7_200_000L
    private val store get() = ServerStore.getArchive("evil-tree")
    private var current: EvilTreeEvent? = null

    fun tick() {
        if (GameWorld.settings?.isMembers == false) return
        val now = System.currentTimeMillis()
        if (current == null) {
            if (!store.has("active") && now < store.getLong("next")) return
            val data = store.getAsJsonObject("active") ?: spawn(now) ?: return
            current = EvilTreeEvent(data)
        }
        if (current?.update(now) == true) {
            store.remove("active")
            current = null
        }
    }

    private fun spawn(now: Long): JsonObject? {
        val planned = plannedSite()
        val forecast = planned?.hints?.firstOrNull { it.text == store.getString("next-hint") }
        val sites = if (planned == null || forecast == null) {
            EvilTreeSite.values().toList().shuffled()
        } else {
            // If the reserved clearing is occupied, other sites with the same hint remain valid.
            listOf(planned) + EvilTreeSite.values().filter { it != planned && forecast in it.hints }.shuffled()
        }
        for (site in sites) {
            val tile = site.clearing() ?: continue
            val data = store.section("active")
            data.addProperty("site", site.name)
            data.addProperty("hint", (forecast ?: site.hints.random()).text)
            data.addProperty("type", EvilTreeType.values().random().typeId)
            EvilTreeGrowth(data).start(now)
            data.addProperty("x", tile.x)
            data.addProperty("y", tile.y)
            store.remove("next-site")
            store.remove("next-hint")
            for (p in RegionManager.getLocalPlayers(tile, 24)) {
                sendGraphics(Graphics.EVILTREE_ROOTS_UP_FROM_GROUND_GRAB_314, p.location)
                sendMessage(p, "Strange roots burst from the ground nearby!")
            }
            return data
        }
        store.addProperty("next", now + 60_000)
        return null
    }

    private fun plannedSite() = EvilTreeSite.values().firstOrNull { it.name == store.getString("next-site") }

    // Reserve the site once a forecast is requested so the hint matches the next event.
    fun upcomingHint(): String? {
        val site = plannedSite() ?: EvilTreeSite.values().toList().shuffled().firstOrNull { it.clearing() != null } ?: return null
        val hint = site.hints.firstOrNull { it.text == store.getString("next-hint") } ?: site.hints.random()
        store.addProperty("next-site", site.name)
        store.addProperty("next-hint", hint.text)
        return hint.text
    }

    fun target(node: Scenery) = current?.takeIf { it.owns(node) }

    fun report(): String {
        val event = current
        if (event != null && event.stage < 5) return "A sapling has sprouted. It can be found ${event.hint}."
        if (event?.stage == 5) return "An evil tree is fully grown ${event.hint}."
        val minutes = (timeUntilSpawn() + 59_999) / 60_000
        return "I sense another evil tree in about ${minutes.coerceAtLeast(1)} minutes."
    }

    fun hasSapling() = current?.growth?.isSapling == true

    fun saplingHint() = current?.takeIf { it.stage < 5 }?.hint

    fun matureId() = current?.takeIf { it.stage == 5 }?.id

    fun matureHint(id: Long) = current?.takeIf { it.id == id && it.stage == 5 }?.hint

    fun recentlyKilled() = current?.stage == 6

    fun timeUntilSpawn() = (store.getLong("next") - System.currentTimeMillis()).coerceAtLeast(0L)

    fun arrival(player: Player, id: Long): Location? =
        current?.takeIf { it.id == id && it.stage == 5 && it.site.accessible(player) }?.landing()

    fun adminLocation() = current?.landing()
}

internal class EvilTreeEvent(private val data: JsonObject) {
    val id = data.getLong("id")
    val type = EvilTreeType.read(data)
    val site = EvilTreeSite.valueOf(data.getString("site"))
    val hint = data.getString("hint")
    val growth = EvilTreeGrowth(data)
    val stage get() = growth.stage
    private val centre = Location(data.getInt("x"), data.getInt("y"), 0)
    private val participants = data.section("players")
    private val fires = data.section("fires")
    private val roots = data.section("roots")
    val hp get() = data.getInt("hp", 10000)
    private val offsets = listOf(0 to 2, 2 to 0, 0 to -2, -2 to 0)
    private val shatterEffects = intArrayOf(
        Graphics.EVILTREE_ROOTS_SHATTERED_315,
        Graphics.EVILTREE_ROOTS_SHATTERED_EAST_318,
        Graphics.EVILTREE_ROOTS_SHATTERED_SOUTH_317,
        Graphics.EVILTREE_ROOTS_SHATTERED_WEST_316,
    )
    // Two flames per side, flanking each root. Keep the saved slot order clockwise.
    private val spots = listOf(-1 to 2, 1 to 2, 2 to 1, 2 to -1, 1 to -2, -1 to -2, -2 to -1, -2 to 1).map { tile(it) }
    private var tree: Scenery? = null
    private val rootObjects = mutableMapOf<Int, Scenery>()
    private val fireObjects = mutableMapOf<Int, Scenery>()
    private var guide: EvilTreeLeprechaunNPC? = null
    private var attackAt = 0L
    private val helpers = mutableListOf<EvilTreeBot>()
    private var nextHelperAt = 0L
    private val approaches = spots.filterIndexed { i, _ -> i % 2 == 0 }

    private fun tile(offset: Pair<Int, Int>) = centre.transform(offset.first, offset.second, 0)
    fun landing(): Location? {
        EvilTreeSite.arrivalTile(centre)?.let { return it }
        return offsets.map { (x, y) -> centre.transform(x * 2, y * 2, 0) }.firstOrNull { EvilTreeSite.free(it) }
    }
    fun owns(node: Scenery) = tree === node || isRoot(node)
    fun isRoot(node: Scenery) = rootObjects.values.any { it === node }

    fun update(now: Long): Boolean {
        growth.update(now) { nurturers ->
            for (p in RegionManager.getLocalPlayers(centre, 10)) {
                if (nurturers.has(p.username.lowercase())) rewardXP(p, Skills.FARMING, type.nurtureXp)
            }
        }
        if (stage == 5) advanceDamage(now)
        if (stage == 6 && now >= data.getLong("died") + EvilTree.REMAINS_MS) {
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

    // Replay at most 300 six-second intervals, including missed lightning during downtime.
    // Once the tree falls no later fire pulses can grant credit or extend the claim window.
    private fun advanceDamage(now: Long) {
        val mature = data.getLong("mature")
        var at = data.getLong("burn", mature)
        if (at + 6000 > now) return
        val owners = fires.entrySet().map { it.value.asString }
        while (at + 6000 <= now && at < mature + 1_800_000L) {
            at += 6000
            for (owner in owners) credit(owner, 1)
            var remaining = hp - owners.size * 12
            val elapsed = at - mature
            if (elapsed % 600_000L == 0L) {
                val cap = when (elapsed) {
                    600_000L -> 5000
                    1_200_000L -> 2500
                    else -> 0
                }
                if (remaining > cap && now - at < 6000) {
                    sendGraphics(Graphics.EVILTREE_LIGHTNING_STRIKE_313, centre)
                    for (p in RegionManager.getLocalPlayers(centre, 12)) playAudio(p, Sounds.LIGHTNING_1471)
                }
                remaining = minOf(remaining, cap)
            }
            data.addProperty("hp", remaining.coerceAtLeast(0))
            if (remaining <= 0) {
                die(at)
                return
            }
        }
        data.addProperty("burn", at)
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
        if (p.updateMasks.isForceMoveActive() || p.locks.isMovementLocked()) return false
        val directions = listOf(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)
        for (dir in directions) {
            val dest = p.location.transform(dir.stepX, dir.stepY, 0)
            if (expanding && dest.withinMaxnormDistance(centre, 1)) continue
            if (!canStep(p, dir) || !EvilTreeSite.free(dest) || occupants(dest).isNotEmpty()) continue
            forceMove(p, dest)
            return true
        }
        return false
    }

    private fun renderFire(slot: Int) {
        val loc = spots[slot]
        if (slot in fireObjects || !EvilTreeSite.free(loc)) return
        val rotation = (slot / 2 + 3) % 4
        val fire = SceneryBuilder.add(Scenery(Objects.FIRE_11425, loc, 4, rotation))
        fireObjects[slot] = fire
        animateScenery(fire, Animations.EVILTREE_FIRE_1713)
    }

    private fun surroundings(now: Long) {
        for (i in offsets.indices) {
            if (i in rootObjects || now < roots.getLong("return$i")) continue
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
        for (i in spots.indices) {
            if (fires.has("$i")) renderFire(i)
        }
        if (attackAt == 0L) attackAt = now + 12_000
        if (now >= attackAt) {
            attackAt = now + 12_000
            val root = rootObjects.values.randomOrNull() ?: return
            for (p in RegionManager.getLocalPlayers(root.location, 1)) {
                if (p.updateMasks.isForceMoveActive()) continue
                sendGraphics(Graphics.EVILTREE_ROOTS_UP_FROM_GROUND_GRAB_314, p.location)
                sendMessage(p, "The evil root sweeps you out of the way.")
                stun(p, 3, false)
            }
        }
    }

    fun startCutting(player: Player) {
        if (!player.isArtificial && stage == 5) data.addProperty("assisted", true)
    }

    val helperCount get() = if (stage == 5 && data.get("assisted")?.asBoolean == true) 3 else 0

    // Once summoned the crew belongs to this tree, including across interruptions and reloads.
    private fun updateHelpers(now: Long) {
        helpers.removeAll { !it.running || !it.bot.isActive }
        if (GameWorld.settings?.enable_bots != true) {
            dismissHelpers()
            return
        }
        if (helpers.size >= helperCount || now < nextHelperAt) return
        nextHelperAt = now + 3000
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
            nextHelperAt = now + 60_000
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

    private fun die(now: Long) {
        data.addProperty("stage", 6)
        guide?.apply {
            transform(NPCs.EVILTREE_LEPRECHAUN_418)
            isWalks = false
            walkingQueue.reset()
        }
        dismissHelpers()
        data.addProperty("died", now)
        ServerStore.getArchive("evil-tree").addProperty("next", now + EvilTree.INTERVAL)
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
        val nurturers = data.section("helpers")
        if (nurturers.has(key)) {
            sendMessage(p, "You've already tended this stage of the sapling.")
            return
        }
        if (!EvilTreeRewards.join(p, participants)) return
        nurturers.addProperty(key, true)
        animate(p, Animations.EVILTREE_HUMAN_NURTURING_SAPLING_1132)
        growth.nurture(System.currentTimeMillis())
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
        renderFire(slot)
        animate(p, Animations.HUMAN_CREATEFIRE_733)
        rewardXP(p, Skills.FIREMAKING, type.fireXp)
    }

    fun join(p: Player) = if (p.isArtificial) helperTarget(p) != null else EvilTreeRewards.join(p, participants)

    fun chop(p: Player, node: Scenery, multiplier: Double): Boolean {
        if (stage != 5 || !owns(node)) return true
        val root = rootObjects.entries.firstOrNull { it.value === node }?.key
        if (p.isArtificial && node !== helperTarget(p)) return true
        if (root == null) {
            if (!p.isArtificial) {
                credit(p.username.lowercase(), 2)
                rewardXP(p, Skills.WOODCUTTING, type.chopXp * multiplier)
            }
            data.addProperty("hp", hp - (if (p.isArtificial) 18 else 35))
            if (hp <= 0) die(System.currentTimeMillis())
            return stage == 6
        }
        rewardXP(p, Skills.WOODCUTTING, type.rootXp * multiplier)
        val hits = roots.getInt("hits$root") + 1
        roots.addProperty("hits$root", hits % 3)
        if (hits < 3) return false
        sendGraphics(shatterEffects[root], node.location)
        SceneryBuilder.remove(node)
        rootObjects.remove(root)
        roots.addProperty("return$root", System.currentTimeMillis() + 18_000)
        addItemOrDrop(p, Items.EVIL_TREE_KINDLING_14666, 1)
        return true
    }
}
