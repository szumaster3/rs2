package content.minigame.barrows

import content.global.skill.summoning.familiar.Familiar
import core.api.clearHintIcon
import core.api.removeAttribute
import core.api.sendMessage
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatPulse
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.InteractionType
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.npc.NpcCollision
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.HintIconManager
import core.game.world.map.path.Pathfinder
import shared.consts.NPCs

/**
 * Handles the combat behavior of the Barrows brothers.
 * @author Emperor (original BarrowBrother)
 */
class BarrowsBrotherNPC : NPCBehavior(
    NPCs.BARROWS_AHRIM_2025,
    NPCs.BARROWS_DHAROK_2026,
    NPCs.BARROWS_GUTHAN_2027,
    NPCs.BARROWS_KARIL_2028,
    NPCs.BARROWS_TORAG_2029,
    NPCs.BARROWS_VERAC_2030,
) {
    override val collisionMode = NpcCollision.NONE

    override fun getPathfinderOverride(self: NPC): Pathfinder = Pathfinder.SMART

    override fun getSwingHandlerOverride(self: NPC, original: CombatSwingHandler): CombatSwingHandler {
        if (owner(self) == null) return original
        return when (self.id) {
            NPCs.BARROWS_AHRIM_2025 -> BarrowsCombat.magic
            NPCs.BARROWS_KARIL_2028 -> BarrowsCombat.ranged
            else -> BarrowsCombat.melee
        }
    }

    override fun onCreation(self: NPC) {
        val player = owner(self) ?: return
        val old = self.properties.combatPulse
        val style = when (self.id) {
            NPCs.BARROWS_AHRIM_2025 -> CombatStyle.MAGIC
            NPCs.BARROWS_KARIL_2028 -> CombatStyle.RANGE
            else -> CombatStyle.MELEE
        }
        old.stop()
        self.properties.combatPulse = CombatPulse(self).also {
            it.style = style
            it.handler = style.swingHandler
        }
        BarrowsNPCHandler.configure(self)
        self.sendChat(if (self.location.z == 3) "You dare disturb my rest!" else "You dare steal from us!")
        HintIconManager.registerHintIcon(player, self)
    }

    override fun tick(self: NPC): Boolean =
        BarrowsNPCHandler.tick(self) && owner(self) == null

    override fun canBeAttackedBy(self: NPC, attacker: Entity, style: CombatStyle, shouldSendMessage: Boolean): Boolean {
        val player = owner(self) ?: return super.canBeAttackedBy(self, attacker, style, shouldSendMessage)
        val actualAttacker = if (attacker is Familiar) attacker.owner else attacker
        if (actualAttacker !== player) {
            if (shouldSendMessage && actualAttacker is Player) {
                actualAttacker.packetDispatch.sendMessage("He's not after you.")
            }
            return false
        }
        return super.canBeAttackedBy(self, attacker, style, shouldSendMessage)
    }

    override fun afterDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        val player = owner(self) ?: return
        val actualAttacker = if (attacker is Familiar) attacker.owner else attacker
        if (actualAttacker !== player || maxOf(state.estimatedHit, state.secondaryHit) <= 0) return
        val combat = self.properties.combatPulse
        if (self.locks.isMovementLocked() || self.walkingQueue.hasPath() ||
            !combat.isAttacking || combat.canInteract() != InteractionType.NO_INTERACT) {
            self.removeAttribute("barrow:blocked-hits")
            return
        }
        val hits = self.getAttribute("barrow:blocked-hits", 0) + 1
        if (hits < 3) {
            self.setAttribute("barrow:blocked-hits", hits)
            return
        }
        self.removeAttribute("barrow:blocked-hits")
        self.currentMovement?.setDestination(player)
    }

    override fun onDeathStarted(self: NPC, killer: Entity) {
        self.setAttribute("barrow:dying", true)
    }

    override fun onDeathFinished(self: NPC, killer: Entity) {
        val player = owner(self) ?: return
        if (killer !== player && !(killer is Familiar && killer.owner === player)) return
        BarrowsSession.recordBrotherKill(player, brotherIndex(self))
    }

    override fun onRemoval(self: NPC) {
        val player = owner(self) ?: return
        if (player.getAttribute<NPC>(BarrowsEncounters.BROTHER) === self) {
            if (player.isActive) {
                clearHintIcon(player)
                if (!self.getAttribute("barrow:dying", false) && !BarrowsSession.isLooted(player)) {
                    sendMessage(player, "We'll finish this later...")
                }
            }
            removeAttribute(player, BarrowsEncounters.BROTHER)
            removeAttribute(player, "brother:${brotherIndex(self)}")
        }
    }

    private fun owner(self: NPC): Player? = BarrowsNPCHandler.owner(self)

    private fun brotherIndex(self: NPC): Int = self.id - NPCs.BARROWS_AHRIM_2025
}
