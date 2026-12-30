package content.region.asgarnia.burthorpe.warriors_guild.plugin

import core.api.addItemOrBank
import core.api.clearLogoutListener
import core.api.registerLogoutListener
import core.api.removeAttribute
import core.api.sendMessage
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.HintIconManager
import core.game.node.item.GroundItem
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items

/**
 * @author Emperor (original AnimatedArmour)
 */
class AnimatedArmourNPC internal constructor(private val player: Player, location: Location?, private val set: AnimatedRoomPlugin.ArmourSet) : NPC(set.npcId, location) {

    private class ArmourDrop(id: Int, tile: Location, owner: Player) : GroundItem(Item(id), tile, owner)

    private var clearTime = 0

    override fun init() {
        super.init()
        isRespawn = false
        animate(Animation.create(Animations.WARGUILD_ANIMATE_4166))
        sendChat("I'M ALIVE!")
        properties.combatPulse.attack(player)
        HintIconManager.registerHintIcon(player, this)
    }

    override fun clear() {
        super.clear()
        player.hintIconManager.clear()
    }

    override fun handleTickActions() {
        if (properties.combatPulse.isAttacking || walkingQueue.isMoving) {
            clearTime = 0
        } else if (++clearTime >= 50) {
            finalizeDeath(null)
            return
        } else if (clearTime == 1) {
            properties.combatPulse.attack(player)
        }
        super.handleTickActions()
    }

    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean {
        if (entity !== player) {
            if (entity is Player) {
                sendMessage(entity, "This isn't your armour to attack.")
            }
            return false
        }
        return super.isAttackable(entity, style, message)
    }

    override fun finalizeDeath(killer: Entity?) {
        if (player.getAttribute<AnimatedArmourNPC>("animated_set") !== this) return
        removeAttribute(player, "animated_set")
        clearLogoutListener(player, "animation-room")
        val reserved = player.getAttribute<AnimatedRoomPlugin.ArmourSet>("wg:reserved")
        removeAttribute(player, "wg:reserved")
        clear()
        if (reserved != set) return
        if (killer == null) {
            set.pieces.forEach { addItemOrBank(player, it) }
            return
        }

        // Retain the old bronze risk and reduce it for stronger sets. Legs break most often.
        val broken = if (RandomFunction.randomize(180 * (set.ordinal + 1)) == 0) {
            if (RandomFunction.randomize(10) == 0) RandomFunction.randomize(2) else 2
        } else -1
        set.pieces.forEachIndexed { index, piece ->
            if (index == broken) {
                sendMessage(player, "A piece of your armour was destroyed in the fight.")
            } else {
                GroundItemManager.create(ArmourDrop(piece, location, player))
            }
        }

        registerLogoutListener(player, "wg:armour-drops") { owner ->
            GroundItemManager.getItems().filter { it is ArmourDrop && it.dropper === owner }
                .forEach { GroundItemManager.destroy(it) }
        }
        GroundItemManager.create(Item(Items.WARRIOR_GUILD_TOKEN_8851, set.tokenAmount), location, player)
    }
}
