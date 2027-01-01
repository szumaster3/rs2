package content.global.skill.agility.shortcuts

import content.global.skill.agility.AgilityHandler
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Vars

class DesertRockShortcut : InteractionListener {
    override fun defineListeners() {
        val rope = Vars.VARBIT_DESERT_ROCK_SHORTCUT_ROPE_4231
        onUseWith(IntType.SCENERY, Items.ROPE_954, Scenery.ROCK_28487) { player, _, _ ->
            if (getVarbit(player, rope) != 0 || !canClimb(player)) return@onUseWith true
            if (removeItem(player, Items.ROPE_954)) {
                animate(player, Animations.MYQ4_FIGHTERS_SEARCHING_COFFIN_9086)
                setVarbit(player, rope, 1)
            }
            true
        }

        on(intArrayOf(Scenery.ROPE_28488, Scenery.ROPE_28490), IntType.SCENERY, "climb down", "climb up") { player, node ->
            if (getVarbit(player, rope) != 1 || !canClimb(player)) return@on true
            val down = node.id == Scenery.ROPE_28488
            val end = if (down) Location(3382, 2826, 0) else Location(3382, 2823, 1)
            val animation = if (down) Animations.GLO3_PLAYER_CLIMB_DOWN_ROPE_7491 else Animations.GLO3_PLAYER_CLIMB_UP_ROPE_7493
            AgilityHandler.move(player, player.location, end, animationCycles(animation), animation, 30) {}
            true
        }
    }

    private fun canClimb(player: Player): Boolean {
        if (getDynLevel(player, Skills.AGILITY) >= 25) return true
        sendMessage(player, "You need an Agility level of 25 to use this shortcut.")
        return false
    }
}
