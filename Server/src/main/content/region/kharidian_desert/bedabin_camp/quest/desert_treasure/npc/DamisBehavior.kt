package content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.npc

import content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.DesertTreasure
import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs

class DamisBehavior : NPCBehavior(NPCs.FD_DAMIS_NORMAL_1974, NPCs.FD_DAMIS_TOUGHER_1975) {

    override fun tick(self: NPC): Boolean {
        if (getAttribute(self, "deserttreasure:disappearing", false) || DeathTask.isDead(self)) {
            return false
        }
        val player: Player? = getAttribute<Player?>(self, "target", null)
        if (player == null || !player.isActive || DeathTask.isDead(player) || !self.location.withinDistance(self.properties.spawnLocation, self.walkRadius)) {
            setAttribute(self, "deserttreasure:disappearing", true)
            self.properties.combatPulse.stop()
            stopWalk(self)
            if (player != null) {
                if (player.isActive) sendMessage(player, "Damis has vanished once more into the shadows...")
                if (getAttribute<NPC?>(player, DesertTreasure.attributeDamisInstance, null) === self) {
                    removeAttribute(player, DesertTreasure.attributeDamisInstance)
                }
            }
            poofClear(self)
            return false
        }
        return true
    }

    override fun canBeAttackedBy(self: NPC, attacker: Entity, style: CombatStyle, shouldSendMessage: Boolean): Boolean {
        if (getAttribute(self, "deserttreasure:disappearing", false)) return false
        if (attacker is Player) {
            if (attacker == getAttribute<Player?>(self, "target", null)) {
                return true
            }
            if (shouldSendMessage) sendMessage(attacker, "It's not after you...")
        }
        return false
    }

    override fun beforeDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        if (DeathTask.isDead(self) || getAttribute(self, "deserttreasure:disappearing", false)) {
            state.neutralizeHits()
            return
        }
        if (attacker is Player && attacker === getAttribute<Player?>(self, "target", null)) {
            if (self.skills.lifepoints > 0 && state.estimatedHit + Integer.max(
                    state.secondaryHit,
                    0
                ) >= self.skills.lifepoints && self.id == NPCs.FD_DAMIS_NORMAL_1974
            ) {
                state.neutralizeHits()
                state.secondaryHit = -1

                self.transform(NPCs.FD_DAMIS_TOUGHER_1975)
                self.skills.lifepoints = self.skills.maximumLifepoints
                sendChat(self, "Armour... is for restraint, not... protection...")
                queueScript(self, 2, QueueStrength.NORMAL) {
                    sendChat(self, "Now I show... you... my true power!")
                    self.properties.attackSpeed = 3
                    return@queueScript stopExecuting(self)
                }
            }
        }
    }

    override fun beforeAttackFinalized(self: NPC, victim: Entity, state: BattleState) {
        // In second form, drain prayer by 5.
        if (self.id == NPCs.FD_DAMIS_TOUGHER_1975) {
            victim.skills.decrementPrayerPoints(5.0)
        }
    }

    override fun onRemoval(self: NPC) {
        val player = getAttribute<Player?>(self, "target", null) ?: return
        if (getAttribute<NPC?>(player, DesertTreasure.attributeDamisInstance, null) === self) {
            removeAttribute(player, DesertTreasure.attributeDamisInstance)
        }
    }

    override fun onDeathFinished(self: NPC, killer: Entity) {
        if (killer is Player && killer === getAttribute<Player?>(self, "target", null)) {
            if (self.id == NPCs.FD_DAMIS_TOUGHER_1975) {
                if (DesertTreasure.getSubStage(killer, DesertTreasure.attributeShadowStage) == 3) {
                    GroundItemManager.create(Item(Items.SHADOW_DIAMOND_4673), self.location, killer)
                    DesertTreasure.setSubStage(killer, DesertTreasure.attributeShadowStage, 100)
                }
            }
        }
    }
}