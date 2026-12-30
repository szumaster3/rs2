package content.minigame.fishing_trawler.plugin

import content.minigame.fishing_trawler.dialogue.MurphyDialogue
import core.api.*
import core.game.bots.AIPlayer
import core.game.component.Component
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.Region
import core.game.world.map.RegionManager
import core.game.world.map.build.DynamicRegion
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction
import core.game.world.update.flag.context.Animation
import core.tools.Log
import core.tools.RandomFunction
import core.tools.secondsToTicks
import shared.consts.Components
import shared.consts.Items
import shared.consts.Music
import kotlin.math.ceil
import shared.consts.Animations
import shared.consts.NPCs

private const val OVERLAY_ID = FishingTrawlerOverlay.INTERFACE_ID
private const val TUTORIAL_ID = Components.TRAWLER_START_368
private val HOLE_X_COORDS = intArrayOf(29, 30, 31, 32, 33, 34, 35, 36)
private const val HOLE_NORTH_Y = 26
private const val HOLE_SOUTH_Y = 23
private const val LEAKING_ID = 2167
private const val PATCHED_ID = 2168
private const val HULL_ID = 2177

/**
 * @author Ceikry
 */
class FishingTrawlerSession(
    val activity: FishingTrawlerActivity? = null,
) : MapArea {
    constructor(region: DynamicRegion, activity: FishingTrawlerActivity) : this(activity) {
        this.region = region
        this.base = region.baseLocation
    }

    var players: ArrayList<Player> = ArrayList()
    var netRipped = false
    var fishAmount = 0
    var timeLeft = secondsToTicks(12 * 60)
    lateinit var region: DynamicRegion
    lateinit var base: Location
    var isActive = false
    var boatSank = false
    var hole_locations = ArrayList<Location>()
    var maxHoles = 0
    private val leakingLocations = HashSet<Location>()
    private val intactNets = ArrayList<Scenery>()
    private val botLeakTargets = HashMap<Player, Location>()
    private val shipLadders = ArrayList<Scenery>()
    var waterAmount = 0
    var murphy: NPC? = null
    val murphyLocations = ArrayList<Location>()
    val npcs = ArrayList<NPC>()
    var inactiveTicks = 0

    fun start(pl: ArrayList<Player>) {
        if (RandomFunction.roll(2)) {
            region.setMusicId(Music.TRAWLER_38)
        } else {
            region.setMusicId(Music.TRAWLER_MINOR_51)
        }
        this.players.addAll(pl)
        isActive = true
        fillCrew()
        initHoles()
        initNets()
        initMurphy(29, 25)
        initGulls()
        GameWorld.Pulser.submit(TrawlerPulse(this))
        for (player in pl) {
            setAttribute(player, MurphyDialogue.ATTR_PLAYED, true)
            player.interfaceManager.openOverlay(Component(OVERLAY_ID))
            player.interfaceManager.open(Component(TUTORIAL_ID))
            FishingTrawlerOverlay.initialize(player)
            updateOverlay(player)
            player.properties.teleportLocation = base.transform(36, 24, 0)
            setAttribute(player, "ft-session", this)
            registerLogoutListener(player, "ft-logout") {
                val session = player.getAttribute<FishingTrawlerSession?>("ft-session", null) ?: return@registerLogoutListener
                player.location = Location.create(2667, 3161, 0)
                session.removePlayer(player, logout = true)
            }
        }
        zone.register(getRegionBorders(region.id))
    }

    private fun fillCrew() {
        if (players.none { !it.isArtificial }) return
        repeat((FishingTrawlerBot.CREW_SIZE - players.size).coerceAtLeast(0)) {
            try {
                val bot = FishingTrawlerBot.spawn(base.transform(36, 24, 0))
                setAttribute(bot, "ft-session", this)
                players.add(bot)
            } catch (e: Exception) {
                log(this::class.java, Log.WARN, "Could not spawn Fishing Trawler bot: ${e.message}")
            }
        }
    }

    private fun removeCrew() {
        players.filterIsInstance<AIPlayer>().forEach { removePlayer(it) }
    }

    private fun pruneCrew() {
        players.filterIsInstance<AIPlayer>().filter {
            !it.isActive || it.location.regionId != region.id
        }.forEach { removePlayer(it) }
    }

    internal fun isNetWorker(player: Player): Boolean =
        players.firstOrNull {
            it is AIPlayer && it.isActive && it.inventory.contains(Items.ROPE_954, 1)
        } === player

    internal fun releaseLeakTarget(player: Player) {
        botLeakTargets.remove(player)
    }

    internal fun claimLeak(player: Player): Scenery? {
        val leak = leakingLocations.asSequence()
            .filter { it.z == player.location.z && it !in botLeakTargets.values }
            .mapNotNull { loc -> RegionManager.getObject(loc.z, loc.x, loc.y, LEAKING_ID) }
            .filter { it.id == LEAKING_ID && it.isActive }
            .minByOrNull { it.location.getDistance(player.location) } ?: return null
        botLeakTargets[player] = leak.location
        return leak
    }

    internal fun findNet(player: Player): Scenery? = intactNets.asSequence()
        .mapNotNull { original ->
            val loc = original.location
            val alternate = alternateNetId(original.id) ?: return@mapNotNull null
            val preferredId = if (netRipped) alternate else original.id
            val fallbackId = if (netRipped) original.id else alternate
            RegionManager.getObject(loc.z, loc.x, loc.y, preferredId)
                ?.takeIf { it.id == preferredId && it.isActive }
                ?: RegionManager.getObject(loc.z, loc.x, loc.y, fallbackId)
                    ?.takeIf { it.id == fallbackId && it.isActive }
        }
        .minWithOrNull(compareBy<Scenery> { kotlin.math.abs(it.location.z - player.location.z) }
            .thenBy { it.location.getDistance(player.location) })

    internal fun findLadder(player: Player, up: Boolean): Scenery? = shipLadders.asSequence()
        .filter { it.location.z == player.location.z && it.id == (if (up) 2174 else 2175) }
        .filter { it.isActive }
        .minByOrNull { it.location.getDistance(player.location) }

    fun swapBoatType(fromRegion: Int) {
        val newRegion = DynamicRegion.create(fromRegion)
        GameWorld.Pulser.submit(SwapBoatPulse(this, newRegion))
    }

    class SwapBoatPulse(
        val session: FishingTrawlerSession,
        val newRegion: DynamicRegion,
    ) : Pulse(3) {
        override fun pulse(): Boolean {
            if (session.players.isEmpty()) return true
            session.region = newRegion
            session.base = newRegion.baseLocation
            session.clearNPCs()
            session.initMurphy(26, 26)
            session.initGulls()
            for (player in session.players) {
                if (player.interfaceManager.overlay?.id == OVERLAY_ID) player.interfaceManager.closeOverlay()
                if (player.interfaceManager.hasMainComponent(TUTORIAL_ID)) player.interfaceManager.close()
                FishingTrawlerOverlay.reset(player)
                player.appearance.setAnimations(Animation(Animations.MAGICAXE_DEATH_188))
                player.properties.teleportLocation = session.base.transform(36, 24, 0)
            }
            return true
        }
    }

    class TrawlerPulse(
        val session: FishingTrawlerSession,
    ) : Pulse() {
        var ticks = 0

        override fun pulse(): Boolean {
            if (!session.isActive) return true
            session.pruneCrew()
            if (session.players.none { !it.isArtificial }) {
                session.isActive = false
                session.removeCrew()
                session.zone.unregister(getRegionBorders(session.region.id))
                return true
            }
            ticks++
            session.timeLeft--

            if (ticks % 15 == 0 && !session.netRipped) {
                if (RandomFunction.random(100) <= 10) {
                    session.ripNet()
                    session.players.filterNot { it.isArtificial }.forEach { sendMessage(it, "The net has ripped!") }
                    session.murphy?.sendChat("Arrh! Check that net!")
                } else {
                    session.fishAmount += 3
                }
            }

            session.waterAmount += (session.getLeakingHoles())
            if (session.waterAmount >= 500) {
                session.boatSank = true
                session.isActive = false
                session.removeCrew()
                session.swapBoatType(7755)
                session.zone.unregister(getRegionBorders(session.region.id))
                for (player in session.players) {
                    player.settings.interruptRest()
                    player.locks.lockTeleport(1000000)
                }
                session.tickMurphy()
                return true
            }

            if (RandomFunction.random(100) <= 9) {
                session.spawnHole()
            }

            if (session.timeLeft <= 0 && !session.boatSank) {
                session.isActive = false
                val rolls = ceil(session.fishAmount / session.players.size.toDouble()).toInt()
                for (player in session.players.filterNot { it.isArtificial }) {
                    player.properties.teleportLocation = Location.create(2666, 3162, 0)
                    TrawlerLoot.prepareCatch(
                        player,
                        rolls,
                        player.skills.getLevel(Skills.FISHING, true),
                        player.achievementDiaryManager.getDiary(DiaryType.ARDOUGNE)?.isStarted(3) == true,
                    )

                    session.removePlayer(player)
                }
                session.removeCrew()
                session.zone.unregister(getRegionBorders(session.region.id))
                return true
            }

            for (player in session.players) {
                if (!player.isArtificial) session.updateOverlay(player)
            }
            session.tickMurphy()
            return !session.isActive
        }
    }

    fun removePlayer(player: Player, logout: Boolean = false) {
        if (!players.remove(player)) return
        releaseLeakTarget(player)
        player.removeAttribute("ft-session")
        if (player is AIPlayer) {
            AIPlayer.deregister(player.uid)
            return
        }
        if (!logout) {
            clearLogoutListener(player, "ft-logout")
        }
        if (!logout) {
            if (player.interfaceManager.overlay?.id == OVERLAY_ID) {
                player.interfaceManager.closeOverlay()
            }
            if (player.interfaceManager.hasMainComponent(TUTORIAL_ID)) {
                player.interfaceManager.close()
            }
            FishingTrawlerOverlay.reset(player)
        }
        if (boatSank) {
            player.locks.unlockTeleport()
            player.appearance.setDefaultAnimations()
            refreshAppearance(player)
        }
        if (players.none { !it.isArtificial }) removeCrew()
    }

    fun initHoles() {
        val candidates = ArrayList<Location>()
        for (x in HOLE_X_COORDS) {
            for (y in intArrayOf(HOLE_NORTH_Y, HOLE_SOUTH_Y)) {
                val loc = base.transform(x, y, 0)
                if (findHull(loc) != null) candidates.add(loc)
            }
        }
        hole_locations.addAll(candidates.shuffled().take(players.size.coerceIn(5, 16)))
        maxHoles = hole_locations.size
    }

    private fun findHull(loc: Location): Scenery? =
        RegionManager.getObject(loc.z, loc.x, loc.y, PATCHED_ID)?.takeIf { it.id == PATCHED_ID }
            ?: RegionManager.getObject(loc.z, loc.x, loc.y, HULL_ID)?.takeIf { it.id == HULL_ID }

    fun initMurphy(
        localX: Int,
        localY: Int,
    ) {
        murphy = NPC(NPCs.MURPHY_463)
        murphy?.isWalks = false
        murphy?.isPathBoundMovement = true

        murphy?.location = base.transform(localX, localY, 0)
        murphy?.isRespawn = false
        for (i in 29..36) {
            murphyLocations.add(Location.create(base.transform(i, 25, 0)))
        }
        murphy?.init()
        npcs.add(murphy!!)
    }

    fun clearNPCs() {
        npcs.forEach {
            it.clear()
        }
        npcs.clear()
    }

    fun tickMurphy() {
        var phrase =
            if (boatSank) {
                arrayOf(
                    "No fishes for you today!",
                    "Keep your head above water, shipmate.",
                    "Arrrgh! We sunk!",
                    "You'll be joining Davy Jones!",
                ).random()
            } else if (waterAmount < 200) {
                arrayOf("Blistering barnacles!", "Let's get a net full of fishes!").random()
            } else {
                arrayOf(
                    "We'll all end up in a watery grave!",
                    "My mother could bail better than that!",
                    "It's a fierce sea today traveller.",
                ).random()
            }
        if (!boatSank && getLeakingHoles() > 0 && RandomFunction.random(100) <= 15) {
            phrase = "The water is coming in matey!"
        }
        if (RandomFunction.random(100) <= 10) {
            murphy?.sendChat(phrase)
        }
        if (RandomFunction.random(100) <= 6) {
            val dest = murphyLocations.random()
            murphy?.walkingQueue?.reset()
            murphy?.walkingQueue?.addPath(dest.x, dest.y, true)
        }
    }

    fun initGulls() {
        for (loc in arrayOf(
            base.transform(38, 17, 0),
            base.transform(33, 18, 0),
            base.transform(28, 16, 0),
            base.transform(28, 30, 0),
            base.transform(34, 32, 0),
        )) {
            val npc = NPC(NPCs.GULL_1179)
            npc.location = loc
            npcs.add(npc)
            npc.isRespawn = false
            npc.isWalks = true
            npc.walkRadius = 6
            npc.init()
        }
    }

    fun spawnHole() {
        if (hole_locations.isEmpty()) return
        val loc = hole_locations.random()
        val hull = findHull(loc) ?: return
        if (SceneryBuilder.replace(hull, Scenery(LEAKING_ID, loc, hull.type, hull.rotation))) {
            hole_locations.remove(loc)
            leakingLocations.add(loc)
        }
    }

    fun getLeakingHoles(): Int = leakingLocations.size

    fun repairHole(player: Player, obj: Scenery) {
        if (!isActive || player !in players || obj.location !in leakingLocations) return
        val leak = RegionManager.getObject(obj.location.z, obj.location.x, obj.location.y, LEAKING_ID)
            ?.takeIf { it.id == LEAKING_ID } ?: return
        val paste = Item(Items.SWAMP_PASTE_1941)
        if (!player.inventory.remove(paste)) {
            player.dialogueInterpreter.sendDialogue("You need swamp paste to repair this.")
            return
        }
        if (!SceneryBuilder.replace(leak, Scenery(PATCHED_ID, leak.location, leak.type, leak.rotation))) {
            player.inventory.add(paste)
            return
        }
        leakingLocations.remove(leak.location)
        botLeakTargets.values.removeIf { it == leak.location }
        hole_locations.add(leak.location)
        if (RandomFunction.random(100) <= 30) {
            murphy?.sendChat("That's the stuff! Fill those holes!")
        }
    }

    private fun initNets() {
        // Discover the net placements from the copied boat rather than using fixed coordinates.
        val source = RegionManager.forId(region.regionId)
        Region.load(source)
        for (plane in source.planes) {
            for (net in plane.objectList.filterNotNull()) {
                val ladder = net.id == 2174 || net.id == 2175
                if (!ladder && alternateNetId(net.id) == null) continue
                val loc = base.transform(net.location.x and 63, net.location.y and 63, net.location.z)
                val copied = RegionManager.getObject(loc.z, loc.x, loc.y, net.id) ?: continue
                if (copied.id != net.id) continue
                if (ladder) shipLadders.add(copied) else intactNets.add(copied)
            }
        }
    }

    private fun alternateNetId(id: Int): Int? = when (id) {
        2164 -> 2172
        2165 -> 2173
        2172 -> 2164
        2173 -> 2165
        else -> null
    }

    private fun updateNets(ripped: Boolean) {
        for (original in intactNets) {
            val alternate = alternateNetId(original.id) ?: continue
            val loc = original.location
            val currentId = if (ripped) original.id else alternate
            val targetId = if (ripped) alternate else original.id
            val current = RegionManager.getObject(loc.z, loc.x, loc.y, currentId) ?: continue
            if (current.id != currentId) continue
            SceneryBuilder.replace(current, Scenery(targetId, loc, original.type, original.rotation))
        }
    }

    fun ripNet() {
        if (netRipped) return
        netRipped = true
        updateNets(true)
    }

    fun repairNet(player: Player) {
        if (!isActive || player !in players || !netRipped) return
        if (player.inventory.remove(Item(Items.ROPE_954))) {
            netRipped = false
            updateNets(false)
            if (!player.isArtificial) player.dialogueInterpreter.sendDialogue("You repair the net.")
        } else {
            player.dialogueInterpreter.sendDialogue("You need rope to repair this net.")
        }
    }

    fun updateOverlay(player: Player) {
        if (player.interfaceManager.overlay?.id != OVERLAY_ID) return
        FishingTrawlerOverlay.sendUpdate(
            player,
            ((waterAmount / 500.0) * 100).toInt(),
            netRipped,
            fishAmount,
            ceil(timeLeft.coerceAtLeast(0) / secondsToTicks(60).toDouble()).toInt(),
        )
    }

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf()

    override fun getRestrictions(): Array<ZoneRestriction> =
        arrayOf(
            ZoneRestriction.CANNON,
            ZoneRestriction.FIRES,
            ZoneRestriction.RANDOM_EVENTS,
            ZoneRestriction.TELEPORT,
        )

    override fun areaEnter(entity: Entity) {
        super.areaEnter(entity)
        log(this::class.java, Log.FINE, "ENTERED FTZ")
    }

    override fun areaLeave(
        entity: Entity,
        logout: Boolean,
    ) {
        super.areaLeave(entity, logout)
        log(this::class.java, Log.FINE, "EXITED FTZ")
    }
}
