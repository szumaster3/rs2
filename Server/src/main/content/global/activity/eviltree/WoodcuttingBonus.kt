package content.global.activity.eviltree

import content.global.skill.gather.woodcutting.WoodcuttingNode
import core.api.*
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.RegionManager
import shared.consts.Graphics
import kotlin.random.Random

internal object WoodcuttingBonus {
    const val UNTIL = "evil-tree:bonus-until"
    private const val SWING = "evil-tree:last-swing"
    private const val TARGET = "evil-tree:target"

    fun grant(player: Player, seconds: Int) {
        val start = maxOf(System.currentTimeMillis(), getAttribute(player, UNTIL, 0L))
        setAttribute(player, UNTIL, start + seconds * 1000L)
    }

    fun active(player: Player, resource: WoodcuttingNode): Boolean {
        if (resource.isFarming || getAttribute(player, UNTIL, 0L) <= System.currentTimeMillis()) return false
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
