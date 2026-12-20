package content.region.morytania.canifis.npc

import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.world.update.flag.context.Animation
import shared.consts.Items
import shared.consts.Animations

private val HUMAN_NPCS = (6026..6045).toIntArray()
private val WEREWOLF_NPCS = (6006..6025).toIntArray()
private val HUMAN_OUT_ANIMATION = Animation(Animations.WEREWOLF_UPDATE_TRANSFORM_HUMAN_6554)
private val WEREWOLF_IN_ANIMATION = Animation(Animations.WEREWOLF_UPDATE_TRANSFORM_WEREWOLF_6543)
private val WEREWOLF_IN_GFXS = (1079..1098).toIntArray()

class WerewolfNPC : NPCBehavior(*HUMAN_NPCS) {

    override fun afterDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        if (DeathTask.isDead(self)) {
            return
        }

        if (attacker is Player) {
            if (!inEquipment(attacker, Items.WOLFBANE_2952, 1) && self.id in HUMAN_NPCS) {
                delayAttack(self, 3)
                delayAttack(attacker, 3)
                lock(self, 3)

                queueScript(self, 0, QueueStrength.SOFT) { stage: Int ->
                    when (stage) {
                        0 -> {
                            if (self.id !in HUMAN_NPCS || DeathTask.isDead(self)) return@queueScript stopExecuting(self)
                            visualize(self, HUMAN_OUT_ANIMATION, WEREWOLF_IN_GFXS[self.id - 6026])
                            return@queueScript delayScript(self, WEREWOLF_IN_ANIMATION.duration)
                        }

                        1 -> {
                            if (self.id !in HUMAN_NPCS || DeathTask.isDead(self)) return@queueScript stopExecuting(self)
                            transformNpc(self, WEREWOLF_NPCS[self.id - 6026], 200)
                            return@queueScript delayScript(self, 1)
                        }

                        2 -> {
                            if (DeathTask.isDead(self)) return@queueScript stopExecuting(self)
                            self.properties.combatPulse.attack(attacker)
                            return@queueScript stopExecuting(self)
                        }

                        else -> return@queueScript stopExecuting(self)
                    }
                }
            }
        }
    }

    override fun onRespawn(self: NPC) {
        if (self.id in WEREWOLF_NPCS) {
            self.reTransform()
        }
        super.onRespawn(self)
    }
}
