package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityHandler.extinguishLightOnWater
import content.global.skill.agility.AgilityShortcut
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations
import shared.consts.Scenery
import shared.consts.Sounds
import kotlin.random.Random

/**
 * Represents the Log balance shortcut near Sinclair Mansion.
 */
@Initializable
class SinclairMansionLogShortcut :
    AgilityShortcut(intArrayOf(Scenery.LOG_BALANCE_9322, Scenery.LOG_BALANCE_9324), 48, 0.0, "walk-across") {

    override fun run(
        player: Player,
        scenery: core.game.node.scenery.Scenery,
        option: String,
        failed: Boolean,
    ) {
        val fromSouth = scenery.id == Scenery.LOG_BALANCE_9324
        val start = player.location
        val end = start.transform(0, if (fromSouth) 4 else -4, 0)

        val failLocation = Location(if (fromSouth) 2723 else 2721, 3594)
        val failLand = Location(if (fromSouth) 2726 else 2718, 3596)

        face(player, scenery)
        playAudio(player, Sounds.LOG_BALANCE_2470)

        if (failed) {
            handleFailure(player, start, failLocation, failLand)
        } else {
            forceMove(player, start, end, 0, 120, null, logBalanceAnimation.id) {
                resetAnimator(player)
                if (!player.achievementDiaryManager.getDiary(DiaryType.SEERS_VILLAGE)!!.isComplete(1, 0)) {
                    player.achievementDiaryManager.getDiary(DiaryType.SEERS_VILLAGE)!!.updateTask(player, 1, 0, true)
                }
            }
        }
    }

    private fun handleFailure(player: Player, start: Location, failLocation: Location, failLand: Location) {
        forceMove(player, start, failLocation, 0, animationCycles(failAnimation.id), null, failAnimation.id) {
            visualize(player, -1, splashGraphics)
            playAudio(player, Sounds.WATERSPLASH_2496)
            extinguishLightOnWater(player)
            val cycles = ticksToCycles(ceil(failLocation.getDistance(failLand) / 1.5).toInt())
            forceMove(player, failLocation, failLand, 0, cycles, null, swimmingLoopAnimation.id) {
                animate(player, swimmingAnimation, true)
                player.lock((swimmingAnimation.definition?.fullDurationTicks ?: swimmingAnimation.duration) + 1)
                player.impactHandler.disabledTicks = 0
                impact(player, Random.nextInt(1, 7))
            }
        }
    }

    companion object {
        private val logBalanceAnimation = Animation(Animations.HUMAN_WALK_LOGBALANCE_LOOP_9908)
        private val swimmingAnimation = Animation(Animations.GODWARS_HUMAN_SWIM_DOUBLE_6988)
        private val swimmingLoopAnimation = Animation(Animations.ZAROS_BLAST_AWAY_DUST_SPOTANIM_6989)
        private val failAnimation = Animation(Animations.HUMAN_WOBBLEANDFALL_SHORT_R_2582)
        private val splashGraphics = Graphics(shared.consts.Graphics.WATERSPLASH_1_68)
    }
}
