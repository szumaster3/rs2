package content.region.realms.zanaris.quest.lost_city.npc

import content.data.Quests
import content.global.skill.summoning.familiar.Familiar

import core.api.getQuestStage
import core.api.sendDialogue
import core.api.setQuestStage
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

@Initializable
class TreeSpiritNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {
    var target: Player? = null

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = TreeSpiritNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.TREE_SPIRIT_655)

    init {
        isWalks = true
        isRespawn = false
    }

    override fun handleTickActions() {
        val owner = target
        if (owner == null || !owner.isActive || owner.location.getDistance(getLocation()) > 15) {
            clear()
            return
        }
        super.handleTickActions()
        if (!inCombat()) {
            attack(owner)
        }
    }

    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean {
        val attacker = if (entity is Familiar) entity.owner else entity
        return attacker != null && attacker == target && super.isAttackable(entity, style, message)
    }

    override fun clear() {
        target?.removeAttribute("treeSpawned")
        super.clear()
    }

    override fun finalizeDeath(killer: Entity) {
        super.finalizeDeath(killer)
        val owner = target ?: return
        val attacker = if (killer is Familiar) killer.owner else killer
        owner.removeAttribute("treeSpawned")
        if (attacker == owner && getQuestStage(owner, Quests.LOST_CITY.questName) == 20) {
            setQuestStage(owner, Quests.LOST_CITY.questName, 21)
            sendDialogue(owner, "With the Tree Spirit defeated you can now chop the tree.")
        }
    }
}
