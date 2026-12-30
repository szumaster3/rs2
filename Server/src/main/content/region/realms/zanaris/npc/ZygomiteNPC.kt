package content.region.realms.zanaris.npc

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds
import kotlin.math.max

class ZygomiteNPC : NPCBehavior(NPCs.FUNGI_3344, NPCs.FUNGI_3345, NPCs.SLAYER_MUTATED_ZYGOMITE_ADOLESCENT_3346, NPCs.SLAYER_MUTATED_ZYGOMITE_ADULT_3347),
    InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.FUNGI_3344, NPCs.FUNGI_3345), IntType.NPC, "pick") { player, node ->
            val fungi = node as NPC
            val fungiId = fungi.id
            if (getStatLevel(player, Skills.SLAYER) < 57) {
                sendMessage(player, "You need a higher slayer level to know how to wound this monster.")
                return@on true
            }
            lock(player, 3)
            animate(player, FIRST_ANIMATION)
            queueScript(player,1,QueueStrength.SOFT) { _ ->
                if (!fungi.isActive || fungi.id != fungiId) return@queueScript stopExecuting(player)
                animate(entity = fungi, anim = SECOND_ANIMATION)
                transformNpc(fungi, fungiId + 2, 500)
                fungi.impactHandler.disabledTicks = 1
                fungi.attack(player)
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        onUseWith(IntType.NPC, (7421..7431).toIntArray(), *ids, handler = ::handleFungicideSpray)
    }

    override fun beforeDamageReceived(
        self: NPC,
        attacker: Entity,
        state: BattleState,
    ) {
        val lifepoints = self.skills.lifepoints
        if (state.estimatedHit + max(state.secondaryHit, 0) > lifepoints - 1) {
            state.estimatedHit = lifepoints - 1
            state.secondaryHit = -1
            setAttribute(self, "lock-damage", true)
        }
    }

    override fun tick(self: NPC): Boolean {
        if (getAttribute(self, "lock-damage", false)) {
            self.properties.combatPulse.stop()
            removeAttribute(self, "lock-damage")
        }
        return true
    }

    override fun onDeathFinished(
        self: NPC,
        killer: Entity,
    ) {
        super.onDeathFinished(self, killer)
        self.reTransform()
    }

    override fun shouldIgnoreMultiRestrictions(
        self: NPC,
        victim: Entity,
    ): Boolean = true

    private fun handleFungicideSpray(
        player: Player,
        used: Node,
        with: Node,
    ): Boolean {
        if (with !is NPC) return false
        if (used.id == Items.FUNGICIDE_SPRAY_0_7431) return false
        if (!with.isActive || DeathTask.isDead(with) || with.id == NPCs.FUNGI_3344 || with.id == NPCs.FUNGI_3345) return false
        if (getStatLevel(player, Skills.SLAYER) < 57) {
            sendMessage(player, "You need a higher slayer level to know how to wound this monster.")
            return true
        }
        if (with.skills.lifepoints >= 3) {
            sendMessage(player, "The zygomite isn't weak enough to be affected by the fungicide.")
        } else {
            val slot = used.asItem().index
            if (player.inventory.get(slot)?.id != used.id) return true
            replaceSlot(player, slot, Item(used.id + 1))
            sendMessage(player, "The zygomite is covered in fungicide. It bubbles away to nothing!")
            playAudio(player, Sounds.ZYGO_SPRAY_1967)
            with.startDeath(player)
        }
        return true
    }

    companion object {
        private const val FIRST_ANIMATION = Animations.PLAYER_CLOSING_CHEST_3335
        private const val SECOND_ANIMATION = 3322
    }
}
