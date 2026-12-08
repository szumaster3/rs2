package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import content.global.skill.summoning.familiar.Forager
import core.api.applyPoison
import core.game.node.entity.impl.Projectile
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Aero
 */
@Initializable
class StrangerPlantNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_STRANGER_PLANT_6827) :
    Forager(owner, id, 4900, Items.STRANGER_PLANT_POUCH_12045, 6, Item(Items.STRANGE_FRUIT_464)) {
    override fun construct(owner: Player, id: Int): Familiar {
        return StrangerPlantNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) return false
        if (RandomFunction.random(2) == 1) {
            applyPoison(target, owner, 20)
        }
        animate(Animation.create(Animations.LORE_STRANGER_PLANT_FARMING_8211))
        Projectile.ranged(this, target, 1508, 50, 40, 1, 45).send()
        target.graphics(Graphics.create(Gfx.LORE_TOAD_BARK_IMPACT_2_1511))
        sendFamiliarHit(target, 2)
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_STRANGER_PLANT_6827, NPCs.LORE_STRANGER_PLANT_COMBAT_6828)
    }
}
