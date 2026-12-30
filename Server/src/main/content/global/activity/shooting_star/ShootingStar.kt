package content.global.activity.shooting_star

import content.global.bots.ShootingStarBot
import core.ServerConstants
import core.ServerStore.Companion.getBoolean
import core.ServerStore.Companion.getInt
import core.ServerStore.Companion.getString
import core.api.log
import core.api.sendDialogueLines
import core.api.sendNews
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.repository.Repository
import core.tools.Log
import shared.consts.NPCs

/**
 * Represents a shooting star object.
 * @author Ceikry
 */
class ShootingStar(var level: ShootingStarType = starTypes.random()) {
    val crashLocations = mapOf(
        "East of Dark Wizards' Tower" to Location.create(2925, 3339, 0),
        "Crafting Guild" to Location.create(2940, 3280, 0),
        "Falador East Bank" to Location.create(3030, 3349, 0),
        "Rimmington mining site" to Location.create(2974, 3240, 0),
        "Karamja northwestern mining site" to Location.create(2737, 3223, 0),
        "Brimhaven mining site" to Location.create(2743, 3143, 0),
        "South Crandor mining site" to Location.create(2822, 3239, 0),
        "Karamja mining site" to Location.create(2854, 3032, 0),
        "Shilo Village mining site" to Location.create(2826, 2997, 0),
        "Relleka mining site" to Location.create(2682, 3700, 0),
        "Jatizso mine" to Location.create(2393, 3815, 0),
        "Lunar Isle mine" to Location.create(2140, 3939, 0),
        "Miscellania coal mine" to Location.create(2529, 3887, 0),
        "Neitiznot runite mine" to Location.create(2376, 3835, 0),
        "Ardougne mining site" to Location.create(2600, 3232, 0),
        "Ardougne eastern mine" to Location.create(2706, 3334, 0),
        "Kandarin Coal trucks" to Location.create(2589, 3485, 0),
        "Yanille Bank" to Location.create(2602, 3086, 0),
        "Port Khazard mine" to Location.create(2626, 3140, 0),
        "Al Kharid bank" to Location.create(3276, 3176, 0),
        "Al Kharid mining site" to Location.create(3296, 3297, 0),
        "Duel Arena bank chest" to Location.create(3342, 3267, 0),
        "Kharidian Desert clay mine" to Location.create(3426, 3159, 0),
        "Nardah mining site" to Location.create(3320, 2872, 0),
        "Nardah bank" to Location.create(3434, 2888, 0),
        "Granite and sandstone quarry" to Location.create(3170, 2913, 0),
        "South-east Varrock mine" to Location.create(3292, 3353, 0),
        "South-west Varrock mine" to Location.create(3176, 3362, 0),
        "Varrock east bank" to Location.create(3259, 3407, 0),
        "Lumbridge Swamp south-east mine" to Location.create(3227, 3150, 0),
        "Burgh de Rott bank" to Location.create(3500, 3219, 0),
        "Canifis Bank" to Location.create(3504, 3487, 0),
        "Mos Le'Harmless bank" to Location.create(3687, 2969, 0),
        "Gnome stronghold Bank" to Location.create(2460, 3432, 0),
        "Lletya bank" to Location.create(2329, 3163, 0),
        "Piscatoris mining site" to Location.create(2336, 3636, 0),
        "North Edgeville mining site" to Location.create(3101, 3569, 0),
        "Southern wilderness mine" to Location.create(3025, 3591, 0),
        "Wilderness Volcano bank" to Location.create(3188, 3695, 0),
        "Wilderness hobgoblin mine" to Location.create(3020, 3809, 0),
        "Pirates' Hideout mine" to Location.create(3059, 3940, 0),
        "Lava Maze mining site" to Location.create(3062, 3885, 0),
        "Mage Arena bank" to Location.create(3093, 3962, 0),
    )

    private val starSprite = NPC(NPCs.STAR_SPRITE_8091)
    var location = "Canifis Bank"
    var maxDust = level.totalStardust
    var dustLeft = level.totalStardust
    var starScenery = Scenery(level.objectId, crashLocations[location])
    var isDiscovered = false
    var ticks = 0
    var isSpawned = false
    var spriteSpawned = false
    var firstStar = true
    private val activePlayers = HashSet<Player>()
    private val helpers = mutableListOf<ShootingStarBot>()
    private var initialLevel = level
    private var retryAt = 0

    // Eligibility belongs to the crash, not the current layer.
    internal fun helpersNeeded(): Int =
        if (initialLevel >= ShootingStarType.LEVEL_6) (3 - activePlayers.size).coerceAtLeast(0) else 0

    internal fun updateHelpers() {
        if (!isSpawned || GameWorld.settings?.enable_bots != true) {
            clearHelpers()
            return
        }
        activePlayers.removeAll { !it.isActive }
        helpers.removeAll { !it.running || !it.bot.isActive }
        val count = helpersNeeded()
        for ((index, helper) in helpers.withIndex()) {
            if (index >= count && helper.isAssigned()) helper.sleep()
            if (index < count && helper.isIdle()) helper.activate(true)
        }
        if (ticks < retryAt) return
        while (helpers.size < count) {
            if (Repository.players.size >= ServerConstants.MAX_PLAYERS - 1) {
                retryAt = ticks + 50
                return
            }
            val spot = miningSpot()
            if (spot == null) {
                retryAt = ticks + 50
                return
            }
            try {
                val helper = ShootingStarBot.new(this, spot)
                helpers.add(helper)
                helper.activate(true)
            } catch (e: IllegalStateException) {
                retryAt = ticks + 100
                log(this::class.java, Log.ERR, "Cannot start a shooting star bot: ${e.message}")
                return
            }
        }
    }

    private fun miningSpot(): Location? {
        val origin = starScenery.location
        val width = starScenery.sizeX
        val height = starScenery.sizeY
        val spots = mutableListOf<Location>()
        for (x in 0 until width) {
            spots.add(origin.transform(x, -1, 0))
            spots.add(origin.transform(x, height, 0))
        }
        for (y in 0 until height) {
            spots.add(origin.transform(-1, y, 0))
            spots.add(origin.transform(width, y, 0))
        }
        return spots.firstOrNull { loc ->
            helpers.none { it.spot == loc } && !RegionManager.isClipped(loc) &&
                RegionManager.getLocalPlayers(loc, 1).none { it.location == loc }
        }
    }

    private fun clearHelpers() {
        for (helper in helpers) helper.dismiss()
        helpers.clear()
    }

    private fun endCrash() {
        isSpawned = false
        activePlayers.clear()
        clearHelpers()
        retryAt = 0
    }

    fun degrade() {
        if (level.ordinal == 0) {
            SceneryBuilder.remove(starScenery)
            endCrash()
            starSprite.location = starScenery.location
            starSprite.init()
            spriteSpawned = true
            val store = ShootingStarPlugin.getStoreFile()
            val keys = store.keySet().toList()
            for (key in keys) {
                store.remove(key)
            }
            return
        }

        level = getNextType()
        maxDust = level.totalStardust
        dustLeft = level.totalStardust

        val store = ShootingStarPlugin.getStoreFile()
        store.addProperty("level", level.ordinal)
        store.addProperty("dustLeft", dustLeft)
        store.addProperty("isDiscovered", isDiscovered)

        val newStar = Scenery(level.objectId, starScenery.location).asConstructed()
        SceneryBuilder.replace(starScenery, newStar)
        starScenery = newStar
    }

    private fun getNextType(): ShootingStarType = starTypes[level.ordinal - 1]

    fun fire() {
        endCrash()
        SceneryBuilder.remove(starScenery)
        rebuildVars()
        clearSprite()
        starScenery = SceneryBuilder.add(starScenery)
        isSpawned = true
        updateHelpers()
        sendNews("A shooting star level ${level.ordinal + 1} just crashed near $location!")
    }

    fun rebuildVars() {
        val store = ShootingStarPlugin.getStoreFile()
        val restoring = firstStar && store.size() > 0
        if (restoring) {
            level = starTypes[store.getInt("level")]
            location = store.getString("location")
            isDiscovered = store.getBoolean("isDiscovered")
        } else {
            level = starTypes.random()
            location = crashLocations.entries.random().key
            isDiscovered = false
        }

        initialLevel = if (restoring) {
            starTypes.getOrNull(store.getInt("initialLevel", level.ordinal)) ?: level
        } else level
        store.addProperty("initialLevel", initialLevel.ordinal)
        maxDust = level.totalStardust
        dustLeft = if (restoring) store.getInt("dustLeft", maxDust).coerceIn(1, maxDust) else maxDust
        starScenery = Scenery(level.objectId, crashLocations[location])

        store.addProperty("level", level.ordinal)
        store.addProperty("location", location)
        store.addProperty("dustLeft", dustLeft)
        store.addProperty("isDiscovered", isDiscovered)

        ticks = 0
        firstStar = false
    }

    fun clearSprite() {
        starSprite.clear()
        spriteSpawned = false
    }

    fun decDust() {
        if (--dustLeft <= 0) {
            degrade()
        } else {
            ShootingStarPlugin.getStoreFile().addProperty("dustLeft", dustLeft)
        }
    }

    fun mine(player: Player, node: Scenery = starScenery): ShootingStarMiningTask? {
        if (!isSpawned || node.wrapper !== starScenery.wrapper) return null
        return ShootingStarMiningTask(player, starScenery, this).also { it.start() }
    }

    fun prospect(player: Player) {
        sendDialogueLines(
            player,
            "This is a size ${level.ordinal + 1} star. A Mining level of at least $miningLevel is",
            "required to mine this layer. There is $dustLeft stardust remaining",
            "until the next layer."
        )
    }

    fun notifyNewPlayer(player: Player) {
        if (!player.isArtificial) activePlayers.add(player)
    }

    fun notifyPlayerLeave(player: Player) {
        activePlayers.remove(player)
    }

    val miningLevel: Int
        get() = (level.ordinal + 1) * 10

    companion object {
        private val starTypes = ShootingStarType.values()
    }
}
