package content.region.asgarnia.port_sarim.quest.pirates_treasure.npc

import content.region.asgarnia.port_sarim.quest.pirates_treasure.PiratesTreasure

import core.api.clearHintIcon
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

/**
 * Represents the Gardener NPC.
 * @author 'Vexia
 */
@Initializable
class GardenerNPC : AbstractNPC {
    constructor() : super(0, null, true)

    private constructor(id: Int, location: Location) : super(id, location, true)

    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any,
    ): AbstractNPC = GardenerNPC(id, location)

    override fun tick() {
        super.tick()
        if (!isActive()) return
        val target = getAttribute<Player?>("target", null) ?: return
        if (!target.isActive || target.location.getDistance(getLocation()) > 16) {
            target.setAttribute(PiratesTreasure.GARDENER_ATTACK, true)
            clear()
        } else if (!properties.combatPulse.isRunning) {
            properties.combatPulse.attack(target)
        }
    }

    override fun isAttackable(
        entity: Entity,
        style: CombatStyle,
        message: Boolean,
    ): Boolean {
        val target = getAttribute<Player>("target", null)
        if (target !== entity) {
            return false
        }
        return super.isAttackable(entity, style, message)
    }

    override fun finalizeDeath(killer: Entity) {
        val target = getAttribute<Player>("target", null)
        if (target != null && target == killer) {
            target.setAttribute(PiratesTreasure.GARDENER_ATTACK, true)
        }
        super.finalizeDeath(killer)
    }

    override fun clear() {
        val target = getAttribute<Player?>("target", null)
        if (target != null) {
            target.removeAttribute("gardener-dug")
            val slot = target.getAttribute("hinticon", -1)
            if (target.hintIconManager.getIcon(slot)?.let { it.targetType == 1 && it.index == index } == true) {
                clearHintIcon(target)
            }
            removeAttribute("target")
        }
        super.clear()
    }

    override fun getIds(): IntArray = ID

    companion object {
        private val ID = intArrayOf(NPCs.FALADOR_GARDENER_1217)
    }
}
