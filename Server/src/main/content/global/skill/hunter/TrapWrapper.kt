package content.global.skill.hunter

import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.GameWorld
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations

/**
 * Tracks a placed trap, its scenery, bait, expiry and pending rewards.
 * @author Vexia
 */
class TrapWrapper(val player: Player, val type: Traps, scenery: Scenery) {
    val items = mutableListOf<Item>()
    val originalId = scenery.id
    var scenery = scenery
        private set
    var secondary: Scenery? = null
        set(value) {
            value?.attributes?.setAttribute("trap-uid", manager.uid)
            field = value
        }
    lateinit var netType: NetTrapSetting.NetTrap
    lateinit var hook: TrapHook
    var reward: TrapNode? = null
        private set
    var isSmoked = false
        private set
    var baitId: Int? = null
        private set
    var isFailed = false
    var ticks = GameWorld.ticks + 100
    var busyTicks = 0
        set(duration) { field = GameWorld.ticks + duration }
    val isCaught get() = reward != null
    val isBusy get() = busyTicks > GameWorld.ticks
    val manager = HunterManager.getInstance(player)
    val chanceRate: Double
        get() = HunterGear.getChanceRate(player) + (if (baitId != null) 1.0 else 0.0) + (if (isSmoked) 1.0 else 0.0)

    init {
        scenery.attributes.setAttribute("trap-uid", manager.uid)
    }

    fun cycle(): Boolean {
        if (ticks >= GameWorld.ticks || isBusy || !type.settings.clear(this, 0)) return false
        if (!isCaught) player.sendMessage(type.settings.getTimeUpMessage())
        return true
    }

    fun setObject(id: Int) {
        val next = scenery.transform(id)
        SceneryBuilder.remove(scenery)
        scenery = SceneryBuilder.add(next)
        scenery.attributes.setAttribute("trap-uid", manager.uid)
    }

    fun smoke() {
        when {
            isSmoked -> player.sendMessage("This trap has already been smoked.")
            player.skills.getStaticLevel(Skills.HUNTER) < 39 ->
                player.sendMessage("You need a Hunter level of at least 39 to be able to smoke traps.")
            else -> {
                isSmoked = true
                player.lock(4)
                player.visualize(Animation(Animations.HUMAN_LAYTRAP_5208), Graphics(shared.consts.Graphics.SMALL_SMOKECLOUD_931))
                player.sendMessage("You use the smoke from the torch to remove your scent from the trap.")
            }
        }
    }

    fun bait(item: Item) {
        when {
            baitId != null -> player.sendMessage("This trap has already been baited.")
            item.id !in type.settings.baitIds || (type == Traps.NET_TRAP &&
                (netType == NetTrapSetting.NetTrap.SQUIRREL) != (item.id == shared.consts.Items.NUTS_12130)) -> player.sendMessage("You can't use that on this trap.")
            player.inventory.remove(Item(item.id)) -> {
                baitId = item.id
                player.sendMessage("You bait the trap.")
            }
        }
    }

    fun addItem(vararg rewards: Item) {
        rewards.forEach { items.add(Item(it.id, it.amount, it.charge)) }
    }

    fun capture(node: TrapNode) {
        reward = node
        addItem(*node.rollRewards())
    }
}
