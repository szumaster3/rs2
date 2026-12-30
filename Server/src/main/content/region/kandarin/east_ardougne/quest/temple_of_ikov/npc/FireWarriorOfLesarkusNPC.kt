package content.region.kandarin.east_ardougne.quest.temple_of_ikov.npc

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.dialogue.Chathead
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import shared.consts.NPCs

class FireWarriorOfLesarkusNPC(id: Int = 0, val player: Player?, location: Location? = null) : AbstractNPC(id, location) {
    var clearTime = 0

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = FireWarriorOfLesarkusNPC(id, null, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.IKOV_FIREWARRIOR_277)

    override fun handleTickActions() {
        super.handleTickActions()

        if (clearTime++ == 241) {
            player?.let { removeAttribute(it, GameAttributes.QUEST_IKOV_WARRIOR_INST) }
            poofClear(this)
        }
    }

    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean {
        return entity is Player && super.isAttackable(entity, style, message)
    }

    override fun checkImpact(state: BattleState) {
        super.checkImpact(state)
        val player = state.attacker as? Player
        val opponent = this
        if (state.ammunition == null || state.ammunition.itemId != 78) {
            player?.properties?.combatPulse?.stop()
            if (state.estimatedHit > -1) {
                state.estimatedHit = 0
            }
            if (state.secondaryHit > -1) {
                state.secondaryHit = 0
            }
            if (player != null) {
                runTask(player, 0) {
                    sendNPCDialogue(player, opponent.id, "Your puny weapons do nothing against me human! Come back when you can give me a real fight!", Chathead.ANGRY)
                }
            }
        }
    }

    override fun finalizeDeath(entity: Entity) {
        if (entity is Player) {
            val player = entity.asPlayer()
            this.player?.let { removeAttribute(it, GameAttributes.QUEST_IKOV_WARRIOR_INST) }
            if (getQuestStage(player, Quests.TEMPLE_OF_IKOV.questName) == 3) {
                setQuestStage(player, Quests.TEMPLE_OF_IKOV.questName, 4)
            }
        }
        super.finalizeDeath(entity)
    }
}
