package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.api.playGlobalAudio
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds
import shared.consts.Graphics as Gfx

/**
 * @author Aero
 */
@Initializable
class BarkerToadNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_BARKER_TOAD_6889) :
    Familiar(owner, id, 800, Items.BARKER_TOAD_POUCH_12123, 6, WeaponInterface.STYLE_AGGRESSIVE) {

    override fun construct(owner: Player, id: Int): Familiar {
        return BarkerToadNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val target = special.node as? Entity ?: return false
        if (!canCombatSpecial(target)) {
            return false
        }
        playGlobalAudio(this.location, Sounds.BARKER_TOAD_SPECIAL_ATTACK_4310)
        animate(properties.attackAnimation)
        graphics(Graphics.create(Gfx.LORE_TOAD_BARK_1403))
        sendFamiliarHit(target, 8, Graphics.create(Gfx.LORE_TOAD_BARK_IMPACT_1_1404))
        return true
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_BARKER_TOAD_6889, NPCs.LORE_BARKER_TOAD_COMBAT_6890)
    }
}
