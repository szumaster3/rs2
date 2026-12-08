package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Projectile
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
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
class GeyserTitanNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_GEYSER_TITAN_7339) :
    Familiar(owner, id, 6900, Items.GEYSER_TITAN_POUCH_12786, 6, WeaponInterface.STYLE_RANGE_ACCURATE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return GeyserTitanNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) return false
        visualize(Animation(Animations.LORE_GEYSER_TITAN_SPELL_7883), Graphics(Gfx.LORE_GEYSER_TITAN_BOIL_IMPACT_1375, 315))
        var maxHit = 30
        var defBonus = 0
        for (i in 5..10) {
            defBonus += target.properties.bonuses[i]
        }
        maxHit = defBonus / 40
        if (maxHit <= 1) {
            maxHit = RandomFunction.random(0, 3)
        }
        if (maxHit > 30) {
            maxHit = RandomFunction.random(20, 30)
        }
        Projectile.ranged(this, target, 1376, 300, 30, 0, 45).send()
        super.sendFamiliarHit(target, maxHit, Graphics.create(Gfx.LORE_GEYSER_TITAN_RANGE_IMPACT_1377))
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_GEYSER_TITAN_7339, NPCs.LORE_GEYSER_TITAN_COMBAT_7340)
    }
}
