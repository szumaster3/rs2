package content.global.activity.eviltree

import com.google.gson.JsonObject
import content.global.bots.EvilTreeBot
import core.ServerConstants
import core.ServerStore
import core.game.world.repository.Repository
import core.tools.Log
import core.ServerStore.Companion.getInt
import core.ServerStore.Companion.getLong
import core.ServerStore.Companion.getString
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.GameWorld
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
        for (site in EvilTreeSite.values().toList().shuffled()) {
            val tile = site.clearing() ?: continue
            val data = store.section("active")
            data.addProperty("site", site.name)
            data.addProperty("hint", site.hints.random().text)
            data.addProperty("type", EvilTreeType.values().random().name)
            EvilTreeGrowth(data).start(now)
            data.addProperty("x", tile.x)
            data.addProperty("y", tile.y)
            for (p in RegionManager.getLocalPlayers(tile, 24)) {
                sendGraphics(Graphics.EVILTREE_ROOTS_UP_FROM_GROUND_GRAB_314, p.location)
                sendMessage(p, "Strange roots burst from the ground nearby!")
            }
            return data
        }
        store.addProperty("next", now + 60_000)
        return null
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

    fun timeUntilSpawn() = (store.getLong("next") - System.currentTimeMillis()).coerceAtLeast(0L)

    fun arrival(player: Player, id: Long): Location? =
        current?.takeIf { it.id == id && it.stage == 5 && it.site.accessible(player) }?.landing()

    fun adminLocation() = current?.landing()
}

internal class EvilTreeEvent(private val data: JsonObject) {
    val id = data.getLong("id")
    val type = EvilTreeType.valueOf(data.getString("type"))
    val site = EvilTreeSite.valueOf(data.getString("site"))
    val hint = data.getString("hint")
    val growth = EvilTreeGrowth(data)
    val stage get() = growth.stage
    private val centre = Location(data.getInt("x"), data.getInt("y"), 0)
    private val participants = data.section("players")
    private val fires = data.section("fires")
    private val roots = data.section("roots")
    private val hp get() = data.getInt("hp", 10000)
    private val offsets = listOf(0 to 2, 2 to 0, 0 to -2, -2 to 0)
    private val shatterEffects = intArrayOf(
        Graphics.EVILTREE_ROOTS_SHATTERED_315,
        Graphics.EVILTREE_ROOTS_SHATTERED_EAST_318,
        Graphics.EVILTREE_ROOTS_SHATTERED_SOUTH_317,
        Graphics.EVILTREE_ROOTS_SHATTERED_WEST_316,
    )
    // Fire scenery blocks movement. Leave one approach open on every side of the trunk.
    private val spots = listOf(-2 to 2, 1 to 2, 2 to 2, 2 to -1, 2 to -2, -1 to -2, -2 to -2, -2 to 1)
    private var tree: Scenery? = null
    private val rootObjects = mutableMapOf<Int, Scenery>()
    private val fireObjects = mutableMapOf<Int, Scenery>()
    private var guide: NPC? = null
    private var attackAt = 0L
    private val helpers = mutableListOf<EvilTreeBot>()
    private val cutters = mutableSetOf<Player>()
    private val fireLighters = mutableMapOf<Player, Long>()
    private var nextHelperAt = 0L
    // These are the four approaches left open even with all roots and fires present.
    private val approaches = listOf(-1 to 2, 2 to 1, 1 to -2, -2 to -1).map { tile(it) }

    private fun tile(offset: Pair<Int, Int>) = centre.transform(offset.first, offset.second, 0)
    fun landing(): Location? {
        val north = centre.transform(0, 3, 0)
        if (EvilTreeSite.free(north)) return north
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
            guide = NPC(NPCs.EVILTREE_LEPRECHAUN_418).apply {
                location = centre.transform(0, -3, 0)
                isRespawn = false
                isWalks = false
                init()
            }
        }
        display()
        if (stage == 5) {
            surroundings(now)
            updateHelpers(now)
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
        tree?.let { SceneryBuilder.remove(it) }
        if (stage >= 3) {
            for (p in RegionManager.getLocalPlayersMaxNorm(centre, 1)) landing()?.let { teleport(p, it) }
        }
        tree = SceneryBuilder.add(Scenery(model, if (stage < 3) centre else centre.transform(-1, -1, 0)))
    }

    private fun surroundings(now: Long) {
        for (i in offsets.indices) {
            if (i in rootObjects || now < roots.getLong("return$i")) continue
            val loc = tile(offsets[i])
            if (!EvilTreeSite.free(loc)) continue
            for (p in RegionManager.getLocalPlayers(loc, 1)) {
                if (p.location == loc) landing()?.let { teleport(p, it) }
            }
            sendGraphics(Graphics.EVILTREE_ROOTS_UP_FROM_GROUND_GRAB_314, loc)
            rootObjects[i] = SceneryBuilder.add(Scenery(EvilTreeType.roots[i], loc))
        }
        for (i in spots.indices) {
            if (fires.has("$i") && i !in fireObjects) {
                val loc = tile(spots[i])
                if (!EvilTreeSite.free(loc)) continue
                for (p in RegionManager.getLocalPlayers(loc, 1)) {
                    if (p.location == loc) landing()?.let { teleport(p, it) }
                }
                val fire = SceneryBuilder.add(Scenery(Objects.FIRE_11424, loc))
                fireObjects[i] = fire
                animateScenery(fire, Animations.EVILTREE_FIRE_1713)
            }
        }
        if (attackAt == 0L) attackAt = now + 12_000
        if (now >= attackAt) {
            attackAt = now + 12_000
            val root = rootObjects.values.randomOrNull() ?: return
            for (p in RegionManager.getLocalPlayers(root.location, 1)) {
                sendGraphics(Graphics.EVILTREE_ROOTS_UP_FROM_GROUND_GRAB_314, p.location)
                stun(p, 3, false)
            }
        }
    }

    fun startCutting(player: Player) {
        if (!player.isArtificial) cutters.add(player)
    }

    fun stopCutting(player: Player) {
        cutters.remove(player)
    }

    // As in the original shooting star, real workers take priority over AI.
    // Firemaking is a single click, so count the lighter for a short time as well.
    private fun updateHelpers(now: Long) {
        helpers.removeAll { !it.running || !it.bot.isActive }
        cutters.removeAll { !it.isActive }
        fireLighters.entries.removeAll { !it.key.isActive || now >= it.value }
        val players = if (GameWorld.settings?.enable_bots == true &&
            (cutters.isNotEmpty() || fireLighters.isNotEmpty())) {
            RegionManager.getLocalPlayers(centre, 8).count { it in cutters || it in fireLighters }
        } else 0
        val desired = EvilTreeBot.helpersNeeded(players)
        while (helpers.size > desired) helpers.removeAt(helpers.lastIndex).dismiss()
        if (desired == 0) {
            nextHelperAt = now + 1800
            return
        }
        if (helpers.size >= desired || now < nextHelperAt) return
        nextHelperAt = now + 3000
        if (Repository.players.size >= ServerConstants.MAX_PLAYERS - 1) return
        val position = approaches.firstOrNull { loc ->
            helpers.none { it.position == loc } && EvilTreeSite.free(loc) &&
                RegionManager.getLocalPlayers(loc, 1).none { it.location == loc } &&
                RegionManager.getLocalNpcs(loc, 1).none { it.location == loc }
        } ?: return
        try {
            helpers.add(EvilTreeBot.spawn(this, position))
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
        dismissHelpers()
        cutters.clear()
        fireLighters.clear()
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
        sendMessage(p, "Tree health: ${(hp + 99) / 100}%. Your reward: ${participants.getInt(p.username.lowercase())}%.")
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
        if (getDynLevel(p, Skills.FIREMAKING) < type.level) {
            sendMessage(p, "You need level ${type.level} Firemaking to light this tree.")
            return
        }
        if (!inInventory(p, Items.TINDERBOX_590) || !inInventory(p, Items.EVIL_TREE_KINDLING_14666)) {
            sendMessage(p, "You need a tinderbox and evil tree kindling.")
            return
        }
        val slot = spots.indices.filter { !fires.has("$it") && EvilTreeSite.free(tile(spots[it])) }
            .minByOrNull { tile(spots[it]).getDistance(p.location) }
        if (slot == null) {
            sendMessage(p, "There is nowhere left to light a fire.")
            return
        }
        if (!EvilTreeRewards.join(p, participants) || !removeItem(p, Item(Items.EVIL_TREE_KINDLING_14666))) return
        fireLighters[p] = System.currentTimeMillis() + 30_000
        fires.addProperty("$slot", p.username.lowercase())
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
