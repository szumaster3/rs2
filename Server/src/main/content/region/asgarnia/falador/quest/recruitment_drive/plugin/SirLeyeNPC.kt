package content.region.asgarnia.falador.quest.recruitment_drive.plugin

import content.region.asgarnia.falador.quest.recruitment_drive.RDUtils
import content.region.asgarnia.falador.quest.recruitment_drive.RecruitmentDrive
import content.region.asgarnia.falador.quest.recruitment_drive.dialogue.SirKuamFerentseDialogue
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import shared.consts.NPCs

class SirLeyeNPC : NPCBehavior(NPCs.SIR_LEYE_2285) {
    override fun tick(self: NPC): Boolean {
        val owner = getAttribute<Player?>(self, OWNER, null) ?: return true
        if (!owner.isActive || owner.location.regionId != self.location.regionId) {
            if (getAttribute<NPC?>(owner, RDUtils.ATTRIBUTE_NPC_SPAWN, null) === self) {
                RDUtils.clearSirLeye(owner)
            } else {
                self.clear()
            }
            return false
        }
        if (getAttribute(self, EXPIRES, Int.MAX_VALUE) <= GameWorld.ticks &&
            getAttribute<NPC?>(owner, RDUtils.ATTRIBUTE_NPC_SPAWN, null) === self
        ) {
            removeAttribute(owner, RDUtils.ATTRIBUTE_NPC_SPAWN)
            clearHintIcon(owner)
            poofClear(self)
        }
        return true
    }

    override fun canBeAttackedBy(self: NPC, attacker: Entity, style: CombatStyle, shouldSendMessage: Boolean): Boolean {
        val owner = getAttribute<Player?>(self, OWNER, null) ?: return false
        return attacker === owner && getAttribute<NPC?>(owner, RDUtils.ATTRIBUTE_NPC_SPAWN, null) === self
    }

    override fun beforeDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        if (attacker is Player && attacker.isMale &&
            state.estimatedHit.coerceAtLeast(0) + state.secondaryHit.coerceAtLeast(0) >= self.skills.lifepoints
        ) {
            self.skills.lifepoints = self.skills.getStaticLevel(Skills.HITPOINTS)
            val maximumDamage = (self.skills.lifepoints - 1).coerceAtLeast(0)
            if (state.estimatedHit > maximumDamage) state.estimatedHit = maximumDamage
            if (state.secondaryHit > 0) {
                state.secondaryHit = state.secondaryHit.coerceAtMost(maximumDamage - state.estimatedHit.coerceAtLeast(0))
            }
        }
    }

    override fun onDeathFinished(self: NPC, killer: Entity) {
        val owner = getAttribute<Player?>(self, OWNER, null) ?: return
        if (getAttribute<NPC?>(owner, RDUtils.ATTRIBUTE_NPC_SPAWN, null) !== self) return
        removeAttribute(owner, RDUtils.ATTRIBUTE_NPC_SPAWN)
        clearHintIcon(owner)
        if (killer === owner && !owner.isMale && !getAttribute(owner, RecruitmentDrive.stageFail, false)) {
            setAttribute(owner, RecruitmentDrive.stagePass, true)
            openDialogue(owner, SirKuamFerentseDialogue(1), NPC(NPCs.SIR_KUAM_FERENTSE_2284))
        }
    }

    override fun getXpMultiplier(self: NPC, attacker: Entity): Double = 0.0

    companion object {
        private const val OWNER = "rd:sirleye-owner"
        private const val EXPIRES = "rd:sirleye-expires"

        @JvmStatic
        fun init(player: Player) {
            if (getAttribute<NPC?>(player, RDUtils.ATTRIBUTE_NPC_SPAWN, null) != null ||
                getAttribute(player, RecruitmentDrive.stagePass, false) ||
                getAttribute(player, RecruitmentDrive.stageFail, false)
            ) return
            val boss = NPC.create(NPCs.SIR_LEYE_2285, Location.create(2457, 4966, 0))
            boss.isActive = false
            setAttribute(player, RDUtils.ATTRIBUTE_NPC_SPAWN, boss)
            setAttribute(boss, OWNER, player)
            GameWorld.Pulser.submit(
                object : Pulse(0, player) {
                    override fun pulse(): Boolean {
                        if (!player.isActive || player.location.regionId != boss.location.regionId ||
                            getAttribute<NPC?>(player, RDUtils.ATTRIBUTE_NPC_SPAWN, null) !== boss
                        ) {
                            if (getAttribute<NPC?>(player, RDUtils.ATTRIBUTE_NPC_SPAWN, null) === boss) {
                                removeAttribute(player, RDUtils.ATTRIBUTE_NPC_SPAWN)
                            }
                            return true
                        }
                        boss.init()
                        boss.isWalks = true
                        boss.isAggressive = true
                        boss.isRespawn = false
                        setAttribute(boss, EXPIRES, GameWorld.ticks + 288)
                        sendChat(boss, "No man may defeat me!")
                        registerHintIcon(player, boss)
                        boss.attack(player)
                        return true
                    }
                },
            )
        }
    }
}