package content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.npc

import content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.DesertTreasure
import content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.dialogue.ChatFatherAndMotherTrollDialogueFile
import core.api.*
import core.game.dialogue.Chathead
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import shared.consts.NPCs

class FatherTrollBehavior : NPCBehavior(
    NPCs.ICE_TROLL_1943
    /** WRONG NAME ITS ICE_BLOCK */
) {

    override fun canBeAttackedBy(self: NPC, attacker: Entity, style: CombatStyle, shouldSendMessage: Boolean): Boolean {
        return attacker is Player && getQuestStage(attacker, DesertTreasure.questName) == 9 &&
            DesertTreasure.getSubStage(attacker, DesertTreasure.attributeIceStage) == 3 &&
            getVarbit(attacker, DesertTreasure.varbitFrozenFather) == 0
    }

    override fun beforeDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        if (!canBeAttackedBy(self, attacker, state.style ?: CombatStyle.MELEE, false)) {
            state.neutralizeHits()
            return
        }
        if (attacker is Player) {
            self.properties.combatPulse.stop()
            attacker.properties.combatPulse.stop()
            if (state.estimatedHit + Integer.max(state.secondaryHit, 0) >= self.skills.lifepoints) {
                state.neutralizeHits()
                state.secondaryHit = -1
                self.skills.lifepoints = self.skills.maximumLifepoints // Reset life of ice block

                setAttribute(attacker, DesertTreasure.attributeFatherFreed, true)
                setVarbit(attacker, DesertTreasure.varbitFrozenFather, 1)
                if (getVarbit(attacker, DesertTreasure.varbitFrozenMother) == 1) {
                    setVarbit(attacker, DesertTreasure.varbitChildReunite, 4)
                    queueScript(self, 1, QueueStrength.NORMAL) { stage: Int ->
                        openDialogue(attacker, ChatFatherAndMotherTrollDialogueFile())
                        return@queueScript stopExecuting(self)
                    }
                } else {
                    queueScript(self, 1, QueueStrength.NORMAL) { stage: Int ->
                        sendNPCDialogue(
                            attacker,
                            NPCs.FD_TROLL_DAD_1948,
                            "Oh thank you! It was really cold in there! But please, you must free my wife as well! Our son is depending on us!",
                            Chathead.OLD_CALM_TALK2
                        )
                        return@queueScript stopExecuting(self)
                    }
                }
            }
        }
    }
}

class MotherTrollBehavior : NPCBehavior(NPCs.ICE_BLOCK_1945) {
    override fun canBeAttackedBy(self: NPC, attacker: Entity, style: CombatStyle, shouldSendMessage: Boolean): Boolean {
        return attacker is Player && getQuestStage(attacker, DesertTreasure.questName) == 9 &&
            DesertTreasure.getSubStage(attacker, DesertTreasure.attributeIceStage) == 3 &&
            getVarbit(attacker, DesertTreasure.varbitFrozenMother) == 0
    }

    override fun beforeDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        if (!canBeAttackedBy(self, attacker, state.style ?: CombatStyle.MELEE, false)) {
            state.neutralizeHits()
            return
        }
        if (attacker is Player) {
            self.properties.combatPulse.stop()
            attacker.properties.combatPulse.stop()
            if (state.estimatedHit + Integer.max(state.secondaryHit, 0) >= self.skills.lifepoints) {
                state.neutralizeHits()
                state.secondaryHit = -1
                self.skills.lifepoints = self.skills.maximumLifepoints // Reset life of ice block

                setAttribute(attacker, DesertTreasure.attributeMotherFreed, true)
                setVarbit(attacker, DesertTreasure.varbitFrozenMother, 1)
                if (getVarbit(attacker, DesertTreasure.varbitFrozenFather) == 1) {
                    setVarbit(attacker, DesertTreasure.varbitChildReunite, 4)
                    queueScript(self, 1, QueueStrength.NORMAL) { stage: Int ->
                        openDialogue(attacker, ChatFatherAndMotherTrollDialogueFile())
                        return@queueScript stopExecuting(self)
                    }
                } else {
                    queueScript(self, 1, QueueStrength.NORMAL) { stage: Int ->
                        sendNPCDialogue(
                            attacker,
                            NPCs.FD_TROLL_MUM_1950,
                            "Wow, thanks for breaking me out of that ice! But please, my husband is still trapped in there!",
                            Chathead.OLD_CALM_TALK2
                        )
                        return@queueScript stopExecuting(self)
                    }
                }
            }
        }
    }
}