package content.global.activity.phoenix_lair

import content.global.skill.summoning.familiar.Familiar
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

@Initializable
class PhoenixNPC(
    id: Int = 0,
    location: Location? = null,
    private val challenger: Player? = null,
) : AbstractNPC(id, location) {
    private val handler = PhoenixSwingHandler()

    override fun init() {
        super.init()
        isRespawn = false
        isWalks = false
        isAggressive = false
        properties.combatTimeOut = -1
    }

    private fun inChamber() = challenger?.let { PhoenixInstance.get(it)?.inChamber() } == true

    override fun handleTickActions() {
        val player = challenger
        if (player == null || !player.isActive || !inChamber() ||
            DeathTask.isDead(player) || !PhoenixActivity.canFight(player)) {
            clear()
            return
        }
        super.handleTickActions()
        if (isActive && !DeathTask.isDead(this) && !locks.isMovementLocked() &&
            !locks.isInteractionLocked() && !properties.combatPulse.isAttacking) {
            properties.combatPulse.attack(player)
        }
    }

    override fun getSwingHandler(swing: Boolean): CombatSwingHandler = handler

    override fun canAttack(victim: Entity): Boolean =
        victim === challenger && inChamber()

    private fun belongsToChallenger(entity: Entity): Boolean =
        challenger != null && (entity === challenger || (entity is Familiar && entity.owner === challenger))

    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean {
        val player = challenger ?: return false
        return belongsToChallenger(entity) && inChamber() &&
            PhoenixActivity.canFight(player) && super.isAttackable(entity, style, message)
    }

    override fun handleDrops(p: Player?, killer: Entity) {
        val player = challenger ?: return
        if (belongsToChallenger(killer) && player.isActive && inChamber() &&
            PhoenixActivity.complete(player)) {
            PhoenixActivity.restoreEncounter(player)
        }
    }

    override fun construct(id: Int, location: Location, vararg objects: Any?): AbstractNPC =
        PhoenixNPC(id, location, objects.filterIsInstance<Player>().firstOrNull())

    override fun getIds() = intArrayOf(NPCs.PHOENIX_BOSSPHOENIX_8549)
}
