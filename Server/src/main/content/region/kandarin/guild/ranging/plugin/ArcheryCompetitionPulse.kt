package content.region.kandarin.guild.ranging.plugin

import core.api.openInterface
import core.api.sendString
import core.api.setVarp
import core.game.node.entity.combat.equipment.Ammunition
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars
import kotlin.math.floor
import kotlin.math.max

/**
 * Represents a pulse for an archery competition event.
 *
 *  - The dark bow should fire 1 arrow in the Archery Competition, but sound of 2 arrows firing.
 */
class ArcheryCompetitionPulse(
    private val player: Player,
    private val sceneryId: Scenery,
) : Pulse(1, player, sceneryId) {
    private fun showInterface(
        points: Int,
        arrowsLeft: Int,
        target: Int,
        msg: String,
    ) {
        openInterface(player, Components.TARGET_325)
        setVarp(player, Vars.VARP_ARCHERY_COMPETITION_ARROWS_USED_156, 11 - arrowsLeft)
        setVarp(player, Vars.VARP_ARCHERY_COMPETITION_SCORE_157, points)
        setVarp(player, Vars.VARP_ARCHERY_COMPETITION_TARGET_158, target)
        sendString(player, msg, Components.TARGET_325, 32)
    }

    override fun pulse(): Boolean {
        if (player.archeryTargets <= 0) {
            return true
        }

        if (delay == 1) {
            delay = player.properties.attackSpeed
        }
        if (player.equipment.remove(Item(Items.BRONZE_ARROW_882, 1))) {
            val p = Ammunition.get(Items.BRONZE_ARROW_882)?.projectile?.copyToLocation(player, sceneryId.location)
            p?.endHeight = 25
            p?.send()
            player.animate(Animation(Animations.HUMAN_BOW_426))
            player.lock(delay)

            val level = player.getSkills().getLevel(Skills.RANGE)
            val bonus = player.properties.bonuses[14]
            var prayer = 1.0
            prayer += player.prayer.getSkillBonus(Skills.RANGE)
            var cumulativeStr = floor(level * prayer)

            cumulativeStr *= 1.0
            var hit = (14 + cumulativeStr + (bonus / 8) + ((cumulativeStr * bonus) * 0.016865)).toInt() / 10 + 1
            hit += RandomFunction.randomSign(RandomFunction.random(3))

            val target = max(0.0, (13 - hit).toDouble()).toInt()
            var points = 0
            var msg = ""
            when (target) {
                0 -> {
                    points = 100
                    msg = "Bulls-Eye!"
                }

                1 -> {
                    points = 50
                    msg = "Hit Yellow!"
                }

                2, 3, 4 -> {
                    points = 30
                    msg = "Hit Red!"
                }

                5, 6, 7, 8 -> {
                    points = 20
                    msg = "Hit Blue!"
                }

                9, 10 -> {
                    points = 10
                    msg = "Hit Black!"
                }

                11, 12, 13 -> {
                    points = 0
                    msg = "Missed!"
                }
            }
            val xp = points / 2

            player.getSkills().addExperience(Skills.RANGE, xp.toDouble(), true)
            player.archeryTotal += points
            player.archeryTargets -= 1
            player.debug("Hit: $hit")
            player.debug("You have " + player.archeryTargets + " targets left.")
            player.debug("You have " + player.archeryTotal + " score.")

            showInterface(player.archeryTotal, player.archeryTargets, target, msg)
            // player.getArcheryTargets() <= 0;
            return true
        } else {
            return true
        }
    }
}
