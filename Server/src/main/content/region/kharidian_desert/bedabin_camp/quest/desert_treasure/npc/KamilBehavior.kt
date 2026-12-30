package content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.npc

import content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.DesertTreasure
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.MultiSwingHandler
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.combat.equipment.SwitchAttack
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.NPCs
import shared.consts.Animations

// https://www.youtube.com/watch?v=xeu6Ncmt1fY

class KamilBehavior : NPCBehavior(NPCs.KAMIL_1913) {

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
        if (player == null || !player.isActive || DeathTask.isDead(player) || !self.location.withinDistance(
                self.properties.spawnLocation,
                (self.walkRadius * 1.5).toInt()
            )
        ) {
            setAttribute(self, "deserttreasure:disappearing", true)
            self.properties.combatPulse.stop()
            stopWalk(self)
            if (player != null) {
                if (player.isActive) sendMessage(player, "Kamil vanishes on an icy wind...")
                if (getAttribute<NPC?>(player, DesertTreasure.attributeKamilInstance, null) === self) {
                    removeAttribute(player, DesertTreasure.attributeKamilInstance)
                }
            }
            poofClear(self)
            return false
        }
        return true
    }

    override fun onRemoval(self: NPC) {
        val player = getAttribute<Player?>(self, "target", null) ?: return
        if (getAttribute<NPC?>(player, DesertTreasure.attributeKamilInstance, null) === self) {
            removeAttribute(player, DesertTreasure.attributeKamilInstance)
        }
    }

    override fun onDeathFinished(self: NPC, killer: Entity) {
        if (killer is Player && killer === getAttribute<Player?>(self, "target", null)) {
            if (DesertTreasure.getSubStage(killer, DesertTreasure.attributeIceStage) == 2) {
                DesertTreasure.setSubStage(killer, DesertTreasure.attributeIceStage, 3)
                sendPlayerDialogue(
                    killer,
                    "Well, that must have been the 'bad man' that the troll kid was on about... His parents must be up ahead somewhere."
                )
            }
        }
    }

    override fun getSwingHandlerOverride(self: NPC, original: CombatSwingHandler): CombatSwingHandler {
        return KamilCombatHandler()
    }
}

// All these combat shit is the most trash level thing to use or decipher.
class KamilCombatHandler : MultiSwingHandler(
    SwitchAttack(CombatStyle.MELEE.swingHandler, null),
) {
    override fun impact(entity: Entity?, victim: Entity?, state: BattleState?) {
        if (entity is NPC && victim is Player && state != null) {
            // This is following RevenantCombatHandler.java, no idea if this is good.
            // I can't be bothered to fix fucking frozen. The player can hit through frozen. What the fuck is frozen for then, to glue his fucking legs???
            if (RandomFunction.roll(3) && !hasTimerActive(victim, "frozen") && !hasTimerActive(
                    victim,
                    "frozen:immunity"
                )
            ) {
                sendChat(entity, "Sallamakar Ro!") // Salad maker roll.
                victim.impactHandler.manualHit(entity, 5, ImpactHandler.HitsplatType.NORMAL)
                victim.impactHandler.manualHit(entity, 5, ImpactHandler.HitsplatType.NORMAL)
                registerTimer(victim, spawnTimer("frozen", 7, true))
                sendMessage(victim, "You've been frozen!")
                // FIXME: before the below vfx hits, there should be another one that looks kinda like a wind wave exploding at the player's feet. Hope somebody finds the id.
                sendGraphics(539, victim.location)
                victim.properties.combatPulse.stop() // Force the victim to stop fighting. Whatever.
                // FIXME: sfx
            } else {
                animate(entity, Animation(Animations.HUMAN_SCYTHE_SWEEP_440))
            }
        }
        super.impact(entity, victim, state)
    }
}
