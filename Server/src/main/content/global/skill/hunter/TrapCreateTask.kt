package content.global.skill.hunter

import core.api.lock
import core.api.playAudio
import core.api.sendMessage
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItem
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.node.scenery.SceneryBuilder
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.game.world.map.RegionManager.getObject
import shared.consts.Sounds

/**
 * @author Vexia
 */
class TrapCreateTask(player: Player, node: Node, val trap: Traps) : SkillingTask<Node>(
    player, node,
    cycleTicks = trap.settings.setupAnimation.definition.durationTicks.coerceAtLeast(1),
    processDelay = (trap.settings.setupAnimation.definition.durationTicks - 1).coerceAtLeast(0),
    resetAnimation = true,
    interactionRange = null,
) {
    private val startLocation: Location = if (node is GroundItem) node.getLocation() else player.location
    private var groundItem: GroundItem? = null
    private var prepared = false
    private val instance: HunterManager = HunterManager.getInstance(player)

    override fun onStart() {
        if (!setUp()) {
            stopTask()
            return
        }
        prepared = true
        when (trap) {
            Traps.BIRD_SNARE -> playAudio(player, Sounds.HUNTING_SETNOOSE_2646, 40)
            Traps.BOX_TRAP -> playAudio(player, Sounds.HUNTING_LAYBOXTRAP_2636, 20)
            Traps.NET_TRAP -> playAudio(player, Sounds.HUNTING_SET_TWITCHNET_2644).also { lock(player, 3) }
            Traps.RABBIT_SNARE -> playAudio(player, Sounds.HUNTING_SETSNARE_2647)
            Traps.DEAD_FALL -> playAudio(player, Sounds.HUNTING_SETDEADFALL_2645, 130).also { lock(player, 6) }
            Traps.IMP_BOX -> playAudio(player, Sounds.HUNTING_BOXTRAP_2627)
        }
        player.packetDispatch.sendMessage("You begin setting up the trap.")
    }

    override fun canContinue(): Boolean {
        if (player.skills.getStaticLevel(Skills.HUNTER) < trap.settings.level) {
            sendMessage(
                player,
                "You need a Hunter level of at least " + trap.settings.level + " in order to setup a " + node!!.name.lowercase() + ".",
            )
            return false
        }
        if (instance.exceedsTrapLimit(trap)) {
            sendMessage(player, trap.settings.getLimitMessage(player))
            return false
        }
        if (getObject(player.location) != null) {
            sendMessage(player, "You can't lay a trap here.")
            return false
        }
        if (player.location != startLocation) {
            return false
        }
        if (trap.settings.isObjectTrap) return trap.settings.hasItems(player)
        if (prepared) return groundItem?.let {
            it.isActive && !it.isRemoved && RegionManager.getRegionChunk(it.location).items.any { item -> item === it }
        } == true
        return if (isGroundSetup) node!!.isActive else player.inventory.containsItem(node as Item)
    }

    override fun canStart(): Boolean = true

    override fun playAnimation() {
        player.animator.forceAnimation(trap.settings.setupAnimation)
    }

    override fun process(): Boolean {
        var `object` = trap.settings.buildObject(player, node)
        if (isGroundSetup || groundItem != null) {
            GroundItemManager.destroy(groundItem)
        }
        if (!trap.settings.isObjectTrap) {
            player.moveStep()
        } else {
            SceneryBuilder.remove(node!!.asScenery())
        }
        `object` = SceneryBuilder.add(`object`)
        instance.register(trap, node, `object`)
        return true
    }

    private fun setUp(): Boolean {
        player.lock(1)
        player.walkingQueue.reset()
        if (trap.settings.isObjectTrap) return true
        if (isGroundSetup) {
            groundItem = node as GroundItem
            return groundItem?.isActive == true
        }
        val item = node as? Item ?: return false
        if (!player.inventory.remove(item)) return false
        groundItem = GroundItem(item, player.location, player)
        GroundItemManager.create(groundItem!!)
        return true
    }

    val isGroundSetup: Boolean
        get() = node is GroundItem
}
