package content.region.kandarin.combat_training_camp.npc

import content.region.kandarin.combat_training_camp.CombatTrainingCamp
import core.api.sendMessage
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.npc.NpcCollision
import core.game.node.entity.player.Player
import core.game.world.map.RegionManager
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.WorldClipMaskSupplier
import core.game.world.map.path.Pathfinder
import org.rsmod.game.pathfinder.flag.CollisionFlag
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the combat restrictions for the training ogres in the combat training camp cage.
 */
class CagedOgreBehavior : NPCBehavior(NPCs.LATHASTRAININGOGRE_2801) {
    private fun isCaged(self: NPC): Boolean = CombatTrainingCamp.isCagedOgre(self)

    override fun onCreation(self: NPC) {
        if (isCaged(self)) {
            self.setCollisionMode(NpcCollision.NPC_ONLY)
            self.isAggressive = false
        }
    }

    override fun onRespawn(self: NPC) {
        if (isCaged(self)) {
            self.setCollisionMode(NpcCollision.NPC_ONLY)
            self.isAggressive = false
        }
    }

    override fun tick(self: NPC): Boolean {
        if (!isCaged(self) || !self.isActive || DeathTask.isDead(self)) return true
        if (self.locks.isInteractionLocked() || self.locks.isMovementLocked()) return true
        val combat = self.properties.combatPulse
        val current = combat.getVictim()
        if (combat.isAttacking && current != null) {
            if (current is Player && !canRetaliate(self, current)) {
                combat.stop()
                self.walkingQueue.reset()
            } else return true
        }
        val target = RegionManager.getLocalPlayers(self.location, 12)
            .asSequence()
            .filter { it.isActive && !it.isInvisible && !DeathTask.isDead(it) }
            .filter { CombatTrainingCamp.CAGE_AREA.insideBorder(it) }
            .sortedBy { self.location.getDistance(it.location) }
            .firstOrNull { canRetaliate(self, it) }
        if (target != null) combat.attack(target)
        return true
    }

    private fun canRetaliate(self: NPC, player: Player): Boolean =
        CombatTrainingCamp.CAGE_AREA.insideBorder(player) && self.canPursue(player) &&
                Pathfinder.findAvoidingEntities(self, player, false, Pathfinder.SMART).isSuccessful

    override fun getClippingSupplier(self: NPC): ClipMaskSupplier {
        if (!isCaged(self)) return WorldClipMaskSupplier
        return ClipMaskSupplier { z, x, y ->
            val flag = WorldClipMaskSupplier.getClippingFlag(z, x, y)
            if (CombatTrainingCamp.CAGE_AREA.insideBorder(x, y, z)) flag
            else flag or CollisionFlag.OBJECT or CollisionFlag.OBJECT_ROUTE_BLOCKER
        }
    }

    override fun terrainMeleeReach(self: NPC, attacker: Entity): Int =
        if (isCaged(self) && usesHalberd(attacker)) 2 else 0

    override fun canBeAttackedBy(
        self: NPC, attacker: Entity, style: CombatStyle, shouldSendMessage: Boolean,
    ): Boolean {
        if (!super.canBeAttackedBy(self, attacker, style, shouldSendMessage)) return false
        if (!isCaged(self) || attacker !is Player) return true
        val allowedStyle = style != CombatStyle.MELEE || usesHalberd(attacker)
        val canRetaliate = canRetaliate(self, attacker)
        if (allowedStyle && !canRetaliate) return true
        if (shouldSendMessage) sendMessage(attacker, "These ogres are for ranged combat only.")
        return false
    }

    private fun usesHalberd(attacker: Entity): Boolean {
        if (attacker !is Player) return false
        val weapon = attacker.equipment[EquipmentContainer.SLOT_WEAPON] ?: return false
        return weapon.id in Items.BRONZE_HALBERD_3190..Items.DRAGON_HALBERD_3204 ||
                weapon.id == Items.WHITE_HALBERD_6599
    }
}
