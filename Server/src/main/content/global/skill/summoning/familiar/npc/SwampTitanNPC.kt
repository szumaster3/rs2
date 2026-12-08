package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Graphics as Gfx
import core.api.applyPoison
import core.game.node.entity.combat.DeathTask
import core.game.world.map.RegionManager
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
class SwampTitanNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_SWAMP_TITAN_7329) :
    Familiar(owner, id, 5600, Items.SWAMP_TITAN_POUCH_12776, 6, WeaponInterface.STYLE_ACCURATE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return SwampTitanNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) return false
        val nearby = if (properties.isMultiZone && target.properties.isMultiZone) {
            RegionManager.getLocalEntitys(target, 2).filter {
                it !== target && it.properties.isMultiZone && canCombatSpecial(it, false)
            }
        } else emptyList()
        faceTemporary(target, 2)
        animate(Animation.create(Animations.LORE_SWAMP_TITAN_RANGE_ATTACK_8223))
        projectile(target, Gfx.LORE_SWAMP_PLAGUE_PROJ_1462)
        sendFamiliarHit(target, 2, Graphics.create(Gfx.LORE_SWAMP_PLAGUE_IMPACT_1_1460), CombatStyle.MAGIC) {
            applyPoison(target, owner, 30)
            for (victim in nearby) {
                if (victim.location.withinDistance(target.location, 2) && victim.isActive && !DeathTask.isDead(victim) && victim.isAttackable(owner, CombatStyle.MAGIC, false)) {
                    applyPoison(victim, owner, 30)
                    victim.graphics(Graphics.create(Gfx.LORE_SWAMP_PLAGUE_IMPACT_2_1461))
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_SWAMP_TITAN_7329, NPCs.LORE_SWAMP_TITAN_COMBAT_7330)
    }
}
