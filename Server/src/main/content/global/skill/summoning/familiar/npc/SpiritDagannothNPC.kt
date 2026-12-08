package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import core.game.node.entity.combat.CombatStyle
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Graphics as Gfx
import core.api.stun
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.api.playGlobalAudio
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds

/**
 * @author Aero
 */
@Initializable
class SpiritDagannothNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.SPIRIT_DAGANNOTH_6804) :
    Familiar(owner, id, 5700, Items.SPIRIT_DAGANNOTH_POUCH_12017, 6, WeaponInterface.STYLE_CONTROLLED) {
    override fun construct(owner: Player, id: Int): Familiar {
        return SpiritDagannothNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) {
            return false
        }
        playGlobalAudio(this.location, Sounds.DAGGANOTH_ATTACK_SPECIAL_4300)
        faceTemporary(target, 2)
        animate(Animation.create(Animations.LORE_DAGGANOTH_SPIKE_SHOT_7787))
        projectile(target, Gfx.LORE_DAGGANOTH_SPIKE_SHOT_PROJ_1426)
        sendFamiliarHit(target, 18, Graphics.create(Gfx.LORE_DAGGANOTH_SPIKE_SHOT_IMPACT_1428), CombatStyle.RANGE) { stun(target, 4) }
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.SPIRIT_DAGANNOTH_6804, NPCs.SPIRIT_DAGANNOTH_6805)
    }
}
