package content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.npc

import content.global.skill.magic.spells.modern.ElementalSpellDefinition
import content.global.skill.magic.spells.modern.ModernElementalSpell
import content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.DesertTreasure
import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.global.action.EquipHandler
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import shared.consts.Items
import shared.consts.NPCs

class FareedBehavior : NPCBehavior(NPCs.FAREED_1977) {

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
                if (player.isActive) sendMessage(player, "Fareed has lost interest in you, and returned to his flames.")
                if (getAttribute<NPC?>(player, DesertTreasure.attributeFareedInstance, null) === self) {
                    removeAttribute(player, DesertTreasure.attributeFareedInstance)
                }
            }
            poofClear(self)
            return false
        }
        return true
    }

    override fun beforeDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        val spell = state.spell
        if (state.style == CombatStyle.MAGIC && spell is ModernElementalSpell) {
            if (spell.def.element != ElementalSpellDefinition.Element.WATER) {
                state.neutralizeHits()
            }
        }
    }

    override fun beforeAttackFinalized(self: NPC, victim: Entity, state: BattleState) {
        if (victim is Player) {
            if (!inEquipment(victim, Items.ICE_GLOVES_1580)) {
                val weapon = getItemFromEquipment(victim, EquipmentSlot.WEAPON)
                if (weapon != null) {
                    EquipHandler.unequip(victim, EquipmentContainer.SLOT_WEAPON, weapon.id)
                    if (getItemFromEquipment(victim, EquipmentSlot.WEAPON) == null) {
                        sendMessage(victim, "The heat from the warrior causes you to drop your weapon.")
                    }
                }
//                val weapon = getItemFromEquipment(victim, EquipmentSlot.WEAPON)
//                if(weapon != null && removeItem(victim, weapon.id, Container.EQUIPMENT)) {
//                    addItemOrDrop(victim, weapon.id)
//                }
            }
        }
    }

    override fun onRemoval(self: NPC) {
        val player = getAttribute<Player?>(self, "target", null) ?: return
        if (getAttribute<NPC?>(player, DesertTreasure.attributeFareedInstance, null) === self) {
            removeAttribute(player, DesertTreasure.attributeFareedInstance)
        }
    }

    override fun onDeathFinished(self: NPC, killer: Entity) {
        if (killer is Player && killer === getAttribute<Player?>(self, "target", null) &&
            DesertTreasure.getSubStage(killer, DesertTreasure.attributeSmokeStage) == 1
        ) {
            addItemOrDrop(killer, Items.SMOKE_DIAMOND_4672)
            DesertTreasure.setSubStage(killer, DesertTreasure.attributeSmokeStage, 100)
            sendMessage(killer, "You take the Diamond of Smoke from the ashes of the warrior.")
        }
    }
}