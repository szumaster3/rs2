package content.global.activity.shooting_star

import com.google.gson.JsonObject
import core.ServerStore
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.system.command.Privilege
import core.game.world.GameWorld
import core.tools.Log
import core.tools.ticksToMinutes
import shared.consts.Components
import shared.consts.Items
import shared.consts.Scenery

class ShootingStarPlugin :
    LoginListener,
    InteractionListener,
    TickListener,
    Commands,
    StartupListener {
    override fun login(player: Player) {
        if (star.isSpawned && !star.spriteSpawned) {
            sendMessages(player, "<col=CC6600>News: A shooting star (Level ${star.level.ordinal + 1}) has just crashed near the ${star.location}!",)
        }
    }

    override fun tick() {
        ++star.ticks

        val maxDelay = tickDelay + (tickDelay / 3)
        if (star.ticks > maxDelay && star.spriteSpawned) {
            star.clearSprite()
        }

        if ((star.ticks >= tickDelay && !star.spriteSpawned) || (!star.isSpawned && !star.spriteSpawned)) {
            star.fire()
        } else if (star.isSpawned) {
            star.updateHelpers()
        }
    }

    override fun defineListeners() {
        on(Scenery.SHOOTING_STAR_NOTICEBOARD_38669, IntType.SCENERY, "read") { player, _ ->
            openInterface(player, scoreboardIface)
            if (!player.interfaceManager.hasMainComponent(scoreboardIface)) return@on true
            for (index in 0 until 5) {
                val entry = scoreboardEntries.getOrNull(index)
                val landingTime = entry?.let { "${ticksToMinutes(GameWorld.ticks - it.time)} minutes ago" }.orEmpty()
                sendString(player, landingTime, scoreboardIface, index + 6)
                sendString(player, entry?.player.orEmpty(), scoreboardIface, index + 11)
            }
            return@on true
        }

        on(SHOOTING_STARS, IntType.SCENERY, "mine") { player, node ->
            star.mine(player, node.asScenery())
            return@on true
        }

        on(SHOOTING_STARS, IntType.SCENERY, "prospect") { player, _ ->
            star.prospect(player)
            return@on true
        }
    }

    override fun defineCommands() {
        /*
         * Command to teleport to the current shooting star.
         */

        define("tostar", Privilege.ADMIN, "::tostar", "Teleports to the current shooting star.") { player, _ ->
            teleport(player, star.starScenery.location.transform(1, 1, 0))
        }

        /*
         * Command to trigger the shooting star event.
         */

        define(
            name = "submit",
            privilege = Privilege.ADMIN,
            usage = "::submit",
            description = "Triggers the shooting star event."
        ) { _, _ ->
            star.fire()
        }

        /*
         * Command to reset the Star Sprite reward cooldown.
         */

        define(
            name = "resetsprite",
            privilege = Privilege.ADMIN,
            usage = "::resetsprite",
            description = "Resets the Star Sprite reward cooldown."
        ) { player, _ ->
            player.savedData.globalData.starSpriteDelay = 0L
        }
    }

    override fun startup() {
        log(this::class.java, Log.FINE, "Shooting Stars initialized.")
    }

    private data class ScoreboardEntry(
        val player: String,
        val time: Int,
    )

    companion object {
        private val star = ShootingStar()
        private val tickDelay = if (GameWorld.settings?.isDevMode == true) core.tools.minutesToTicks(5) else core.tools.minutesToTicks(120)
        private val scoreboardEntries = ArrayList<ScoreboardEntry>()
        private val scoreboardIface = Components.STAR_NOTICEBOARD_787
        val SHOOTING_STARS = ShootingStarType.values().map(ShootingStarType::objectId).toIntArray()
        val STAR_DUST = Items.STARDUST_13727

        @JvmStatic
        fun submitScoreBoard(player: Player) {
            if (scoreboardEntries.size == 5) {
                scoreboardEntries.removeAt(0)
            }
            scoreboardEntries.add(ScoreboardEntry(player.username, GameWorld.ticks))
        }

        @JvmStatic
        fun getStar(): ShootingStar = star

        @JvmStatic
        fun getStoreFile(): JsonObject = ServerStore.getArchive("shooting-star")

        fun getStarDust(player: Player): Int = player.inventory.getAmount(STAR_DUST) + player.bank.getAmount(STAR_DUST)
    }
}
