package content.minigame.fishing_trawler.plugin

import core.api.MapArea
import core.api.clearLogoutListener
import core.api.registerLogoutListener
import core.game.activity.ActivityManager
import core.game.activity.ActivityPlugin
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.build.DynamicRegion
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneRestriction
import core.plugin.Initializable
import core.tools.colorize
import core.tools.ticksToSeconds

private val WAIT_TIME = if (GameWorld.settings?.isDevMode == true) 10 else 203
private val waitingPlayers = ArrayList<Player>()
private val sessions = ArrayList<FishingTrawlerSession>()
private var activity: FishingTrawlerActivity? = null
private var nextStart = GameWorld.ticks + WAIT_TIME
private val ftWaitingArea = arrayOf(ZoneBorders(2668, 3165, 2675, 3184))

// You're too far from shore to teleport!
/**
 * @author Ceikry
 */
@Initializable
class FishingTrawlerActivity :
    ActivityPlugin(
        "fishing trawler",
        false,
        false,
        true,
        ZoneRestriction.CANNON,
        ZoneRestriction.FIRES,
        ZoneRestriction.FOLLOWERS,
        ZoneRestriction.RANDOM_EVENTS,
    ),
    MapArea {
    init {
        activity = this
    }

    override fun configure() {
        GameWorld.Pulser.submit(
            object : Pulse(1) {
                override fun pulse(): Boolean {
                    if (waitingPlayers.isNotEmpty() && nextStart >= GameWorld.ticks && (nextStart - GameWorld.ticks) % 100 == 0) {
                        for (player in waitingPlayers) {
                            player.sendMessage(
                                colorize(
                                    "%R${ticksToSeconds(nextStart - GameWorld.ticks) / 60} minutes until next game.",
                                ),
                            )
                        }
                    }

                    if (GameWorld.ticks >= nextStart && waitingPlayers.isNotEmpty() && !isAtSea()) {
                        waitingPlayers.removeIf { player ->
                            val loc = player.location
                            val outside = !player.isPlaying || loc.z != 1 || loc.x !in 2668..2675 || loc.y !in 3165..3184
                            if (outside) clearLogoutListener(player, "ft-waiting-logout")
                            outside
                        }
                    }
                    if (GameWorld.ticks >= nextStart && waitingPlayers.isNotEmpty() && !isAtSea()) {
                        val session = FishingTrawlerSession(DynamicRegion.create(8011), activity!!)
                        for (player in waitingPlayers) {
                            clearLogoutListener(player, "ft-waiting-logout")
                        }
                        session.start(waitingPlayers)
                        sessions.add(session)
                        waitingPlayers.clear()
                        nextStart = GameWorld.ticks + WAIT_TIME
                    }

                    sessions.removeIf { session ->
                        if (!session.isActive && session.players.isEmpty() && session.inactiveTicks >= 100) {
                            session.clearNPCs()
                            true
                        } else {
                            if (!session.isActive && session.players.isEmpty()) {
                                session.inactiveTicks++
                            }
                            false
                        }
                    }
                    return false
                }
            },
        )
    }

    override fun start(
        player: Player?,
        login: Boolean,
        vararg args: Any?,
    ): Boolean {
        player ?: return false
        if (isAtSea() || TrawlerLoot.hasPendingCatch(player)) return false
        addPlayer(player)
        return true
    }

    fun isAtSea(): Boolean = sessions.any { it.isActive }

    fun addPlayer(player: Player) {
        if (isAtSea() || player in waitingPlayers) return
        if (waitingPlayers.isEmpty()) {
            nextStart = GameWorld.ticks + WAIT_TIME
            player.dialogueInterpreter.sendDialogue(
                "Trawler will leave in 2 minutes.",
                "If you have a team get them on board now!",
            )
        }
        waitingPlayers.add(player)
        registerLogoutListener(player, "ft-waiting-logout") {
            waitingPlayers.remove(it)
            it.location = Location.create(2676, 3170, 0)
        }
    }

    fun removePlayer(player: Player) {
        waitingPlayers.remove(player)
        clearLogoutListener(player, "ft-waiting-logout")
    }

    override fun newInstance(p: Player?): ActivityPlugin {
        ActivityManager.register(this)
        return this
    }

    override fun getSpawnLocation(): Location = Location.create(2667, 3161, 0)

    override fun defineAreaBorders(): Array<ZoneBorders> = ftWaitingArea

    override fun getRestrictions(): Array<ZoneRestriction> = arrayOf(ZoneRestriction.RANDOM_EVENTS, ZoneRestriction.TELEPORT)
}
