package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Graphics as Gfx
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Aero
 */
@Initializable
class KaramthulhuOverlordNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_KARAMTHULHU_6809) :
    Familiar(owner, id, 4400, Items.KARAM_OVERLORD_POUCH_12023, 3, WeaponInterface.STYLE_RANGE_ACCURATE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return KaramthulhuOverlordNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) return false
        faceTemporary(target, 2)
        visualize(Animation.create(Animations.LORE_KARAMTHULU_WATER_BLAST_7970), Graphics.create(Gfx.LORE_KARAMTHULU_WATER_BLAST_SPOT_1474))
        projectile(target, Gfx.LORE_KARAMTHULU_WATER_BLAST_PROJ_1475)
        sendFamiliarHit(target, 16, Graphics.create(Gfx.LORE_KARAMTHULHU_IMPACT_SPOT_1_1480), CombatStyle.MAGIC, null)
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_KARAMTHULHU_6809, NPCs.LORE_KARAMTHULHU_COMBAT_6810)
    }
}
