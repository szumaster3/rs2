package content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.npc

import content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.DesertTreasure
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.MultiSwingHandler
import core.game.node.entity.combat.equipment.SwitchAttack
import core.game.node.entity.impl.Projectile
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.prayer.PrayerType
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.tools.END_DIALOGUE
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

class DessousMeleeBehavior : NPCBehavior(NPCs.DESSOUS_1914, NPCs.DESSOUS_1915) {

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
                if (player.isActive) sendMessage(player, "Dessous returns to his grave, bored of toying with you.")
                if (getAttribute<NPC?>(player, DesertTreasure.attributeDessousInstance, null) === self) {
                    removeAttribute(player, DesertTreasure.attributeDessousInstance)
                }
            }
            poofClear(self)
            return false
        }

        // Dessous just continually hisses independently of projectile fires.
        if (self.id == NPCs.DESSOUS_1915 && self.properties.combatPulse.isInCombat) {
            animate(self, Animation(Animations.VAMPIRE_SUMMONBATS_1914))
        }
        // This is probably the prayer flicking nonsense.
        if (self.id == NPCs.DESSOUS_1914 && player != null && player.prayer.get(PrayerType.PROTECT_FROM_MELEE)) {
            val lifepoints = self.skills.lifepoints
            self.transform(NPCs.DESSOUS_1915)
            self.skills.lifepoints = lifepoints.coerceAtMost(self.skills.maximumLifepoints)
            Graphics.send(Graphics(Gfx.SMOKEPUFF_2_86), self.location)
        } else if (self.id == NPCs.DESSOUS_1915 && player != null && (player.prayer.get(PrayerType.PROTECT_FROM_MAGIC) || player.prayer.get(
                PrayerType.PROTECT_FROM_MISSILES
            ))
        ) {
            val lifepoints = self.skills.lifepoints
            self.transform(NPCs.DESSOUS_1914)
            self.skills.lifepoints = lifepoints.coerceAtMost(self.skills.maximumLifepoints)
            Graphics.send(Graphics(Gfx.SMOKEPUFF_2_86), self.location)
        }
        return true
    }

    override fun getSwingHandlerOverride(self: NPC, original: CombatSwingHandler): CombatSwingHandler {
        if (self.id == NPCs.DESSOUS_1915) {
            // 2 x 5HP (One Magic, One Ranged)
            return CombatHandler()
        } else {
            // Fast melee attack 3 ticks up to 19HP
            return original
        }
    }

    override fun beforeAttackFinalized(self: NPC, victim: Entity, state: BattleState) {
        // Teleport nearer, if too far.
        if (victim is Player) {
            if (victim.location.getDistance(self.location) >= 5) {
                Graphics.send(Graphics(Gfx.SMOKEPUFF_2_86), self.location)
                self.properties.teleportLocation = victim.location
                Graphics.send(Graphics(Gfx.SMOKEPUFF_2_86), self.location)
            }
        }
    }

    override fun onRemoval(self: NPC) {
        val player = getAttribute<Player?>(self, "target", null) ?: return
        if (getAttribute<NPC?>(player, DesertTreasure.attributeDessousInstance, null) === self) {
            removeAttribute(player, DesertTreasure.attributeDessousInstance)
        }
    }

    override fun onDeathFinished(self: NPC, killer: Entity) {
        if (killer is Player && killer === getAttribute<Player?>(self, "target", null)) {
            val player = killer
            if (DesertTreasure.getSubStage(player, DesertTreasure.attributeBloodStage) == 2) {
                DesertTreasure.setSubStage(player, DesertTreasure.attributeBloodStage, 3)
            } else {
                return
            }
            openDialogue(player, object : DialogueFile() {
                override fun handle(componentID: Int, buttonID: Int) {
                    when (stage) {
                        0 -> player(
                            Chathead.ANGRY,
                            "Well that's Dessous dead, but where is the Diamond he",
                            "was supposed to have?"
                        ).also { stage++ }

                        1 -> playerl(Chathead.ANGRY, "If Malak lied to me about it, he is going to pay!").also {
                            stage = END_DIALOGUE
                        }
                    }
                }
            })
        }
    }

    /** Handler for ranged. */
    class CombatHandler : MultiSwingHandler(
        SwitchAttack(CombatStyle.MAGIC.swingHandler, null),
        SwitchAttack(CombatStyle.RANGE.swingHandler, null)
    ) {
        override fun swing(entity: Entity?, victim: Entity?, state: BattleState?): Int {
            val ticks = super.swing(entity, victim, state)
            if (entity is NPC && victim is Player && state != null) {
                val projectile = Projectile.create(
                    victim.location.transform(Location(intArrayOf(3, -3).random(), intArrayOf(3, -3).random())),
                    victim.location,
                    350,
                    0,
                    0,
                    0,
                    60,
                    0,
                    255
                )
                // 2 x 5HP (One Magic, One Ranged)
                state.estimatedHit = 5
                state.secondaryHit = 5
                queueScript(entity, 0, QueueStrength.STRONG) { stage: Int ->
                    when (stage) {
                        0 -> {
                            sendChat(entity, "Hssssssssssss")
                            projectile.send()
                            return@queueScript delayScript(entity, entity.location.getDistance(victim.location).toInt())
                        }

                        1 -> {
                            return@queueScript stopExecuting(entity)
                        }

                        else -> return@queueScript stopExecuting(entity)
                    }
                }

            }
            return ticks
        }
    }
}