package content.global.activity.evil_tree

import content.global.activity.evil_tree.timer.EvilTreeBonusTimer
import content.global.skill.gather.woodcutting.WoodcuttingNode
import core.api.*
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.tools.secondsToTicks
import shared.consts.Graphics
import kotlin.random.Random

internal object WoodcuttingBonus {
    private const val SWING = "evil-tree:last-swing"
    private const val TARGET = "evil-tree:target"

    fun grant(player: Player, seconds: Int) {
        if (seconds <= 0) return
        getOrStartTimer<EvilTreeBonusTimer>(player).ticksLeft += secondsToTicks(seconds)
    }

    fun active(player: Player, resource: WoodcuttingNode): Boolean {
        if (resource.isFarming || !hasTimerActive<EvilTreeBonusTimer>(player)) return false
        return when (resource.identifier.toInt()) {
            1, 7, 8, 10, 15, 16 -> true
            else -> false
        }
    }

    fun bank(player: Player, reward: Int, amount: Int): Boolean {
        if (!addItem(player, reward, amount, Container.BANK)) {
            sendMessage(player, "Your bank is too full to hold any more logs.")
            return false
        }
        sendGraphics(player, Graphics.EVILTREE_LEPRECHAUN_BANKING_312)
        sendMessage(player, "The logs are magically escorted to your bank.")
        return true
    }

    fun swing(player: Player, location: Location) {
        setAttribute(player, SWING, getWorldTicks())
        setAttribute(player, TARGET, location)
    }

    fun preserve(player: Player, resource: WoodcuttingNode, location: Location): Boolean {
        if (!active(player, resource) || Random.nextInt(4) == 0) return false
        return RegionManager.getLocalPlayers(location, 6).none {
            it !== player && getAttribute(it, SWING, -10) >= getWorldTicks() - 5 &&
                getAttribute(it, TARGET, location) == location
        }
    }
}
