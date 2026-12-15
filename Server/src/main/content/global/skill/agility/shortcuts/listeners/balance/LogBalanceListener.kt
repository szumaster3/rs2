package content.global.skill.agility.shortcuts.listeners.balance

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.AgilityHandler.extinguishLightOnWater
import content.global.skill.agility.shortcuts.data.BalanceLog
import content.global.skill.agility.shortcuts.finishShortcut
import content.global.skill.agility.shortcuts.forceMoveShortcut
import content.global.skill.agility.shortcuts.hasShortcutLevel
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.ForceMoveCtx
import core.game.world.update.flag.context.Graphics
import kotlin.random.Random
import shared.consts.Animations
import shared.consts.Scenery
import shared.consts.Sounds

/**
 * Handles log crossings including the Sinclair Mansion diary shortcut.
 * @author Vexia
 */
class LogBalanceListener : InteractionListener {
    override fun defineListeners() {
        for (log in BalanceLog.values()) {
            on(log.id, IntType.SCENERY, log.option) { player, _ ->
                if (!hasShortcutLevel(player, log.level)) return@on true

                val destination = log.destination(player.location)

                player.lock(3)

                GameWorld.Pulser.submit(object : Pulse(1, player) {
                    override fun pulse(): Boolean {
                        playAudio(player, Sounds.LOG_BALANCE_2470)
                        AgilityHandler.walk(
                            player,
                            -1,
                            player.location,
                            destination,
                            Animation.create(Animations.GOLEM_READY_155),
                            log.experience,
                            null
                        )
                        return true
                    }
                })
                true
            }
        }

        on(
            intArrayOf(Scenery.LOG_BALANCE_9322, Scenery.LOG_BALANCE_9324),
            IntType.SCENERY,
            "walk-across"
        ) { player, node ->
            if (!hasShortcutLevel(player, REQUIRED_AGILITY_LEVEL)) return@on true

            val fromSouth = node.id == Scenery.LOG_BALANCE_9324
            val start = player.location
            val end = start.transform(0, if (fromSouth) 4 else -4, 0)
            val failed = CAN_FAIL && AgilityHandler.hasFailed(player, REQUIRED_AGILITY_LEVEL, FAIL_CHANCE)

            face(player, node.asScenery())
            playAudio(player, Sounds.LOG_BALANCE_2470)

            if (failed) {
                val failLocation = Location(if (fromSouth) 2723 else 2721, 3594)
                val failLand = Location(if (fromSouth) 2726 else 2718, 3596)

                handleFailure(player, start, failLocation, failLand)
            } else {
                forceMoveShortcut(player, start, end, LOG_BALANCE_ANIMATION, cycles = 120) {
                    animate(player, Animation.RESET, true)

                    val diary = player.achievementDiaryManager.getDiary(DiaryType.SEERS_VILLAGE)
                    if (diary != null && !diary.isComplete(1, 0)) {
                        diary.updateTask(player, 1, 0, true)
                    }
                }
            }
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        for (log in BalanceLog.values()) {
            setDest(IntType.SCENERY, log.id) { entity, _ ->
                log.entrance(entity.location)
            }
        }
    }

    /**
     * Handles falling from the log and swimming ashore.
     */
    private fun handleFailure(
        player: Player,
        start: Location,
        failLocation: Location,
        failLand: Location
    ) {
        forceMoveShortcut(player, start, failLocation, FAIL_ANIMATION) {
            visualize(player, -1, SPLASH_GRAPHICS)
            playAudio(player, Sounds.WATERSPLASH_2496)
            extinguishLightOnWater(player)

            val cycles = ForceMoveCtx.cyclesForDistance(
                failLocation.getDistance(failLand), 15
            )

            forceMoveShortcut(player, failLocation, failLand, SWIMMING_LOOP_ANIMATION, cycles = cycles) {
                finishShortcut(player, SWIMMING_ANIMATION)
                player.impactHandler.disabledTicks = 0
                impact(player, Random.nextInt(1, 7))
            }
        }
    }

    private companion object {
        const val REQUIRED_AGILITY_LEVEL = 48
        const val CAN_FAIL = false
        const val FAIL_CHANCE = 0.0

        val LOG_BALANCE_ANIMATION = Animation(Animations.HUMAN_WALK_LOGBALANCE_LOOP_9908)
        val SWIMMING_ANIMATION = Animation(Animations.GODWARS_HUMAN_SWIM_DOUBLE_6988)
        val SWIMMING_LOOP_ANIMATION = Animation(Animations.ZAROS_BLAST_AWAY_DUST_SPOTANIM_6989)
        val FAIL_ANIMATION = Animation(Animations.HUMAN_WOBBLEANDFALL_SHORT_R_2582)
        val SPLASH_GRAPHICS = Graphics(shared.consts.Graphics.WATERSPLASH_1_68)
    }
}
