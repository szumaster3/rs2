package content.global.skill.slayer.dungeon.ancient_cavern

import core.game.node.entity.player.link.SpellBookManager.SpellBook
import content.global.skill.magic.spells.ModernSpells
import core.api.location
import core.api.sendMessage
import core.api.transformNpc
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import shared.consts.NPCs

class DragonHeadNPC : NPCBehavior(*DRAGON_HEAD) {
    override fun canBeAttackedBy(self: NPC, attacker: Entity, style: CombatStyle, shouldSendMessage: Boolean): Boolean {
        if (attacker !is Player) return false

        if (style != CombatStyle.MAGIC) {
            if (shouldSendMessage) sendMessage(attacker, "You can't do that.")
            return false
        }

        if (attacker.properties.spell!!.book != SpellBook.MODERN || attacker.properties.spell!!.spellId != ModernSpells.FIRE_WAVE) {
            if (shouldSendMessage) sendMessage(attacker, "You can't do that.")
            return false
        }
        self.impactHandler.disabledTicks = 10
        return true
    }

    override fun afterDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        transformNpc(self, NPCs.LUC2_DRAGONKIN_DRAGON_FIRE_LOW_8426, 100)
    }

    override fun onDeathStarted(self: NPC, killer: Entity) {
        self.configureMovementPath(location(1820, 5279, 0))
    }

    companion object {
        private val DRAGON_HEAD = intArrayOf(NPCs.LUC2_DRAGONKIN_DRAGON_8425, NPCs.LUC2_DRAGONKIN_DRAGON_FIRE_LOW_8426, NPCs.LUC2_DRAGONKIN_DRAGON_FIRE_HIGH_8427)
    }
}
