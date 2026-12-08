package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Aero
 */
@Initializable
class IceTitanNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_ICE_TITAN_7359) :
    ElementalTitanNPC(owner, id, 6400, Items.ICE_TITAN_POUCH_12806, 20, WeaponInterface.STYLE_ACCURATE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return IceTitanNPC(owner, id)
    }

    override fun visualizeSpecialMove() {
        owner.visualize(Animation(Animations.LORE_HUMAN_ANIMAL_SPECIAL_7660), Graphics(Gfx.LORE_BOOST_RECEIVE_12_1306))
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_ICE_TITAN_7359, NPCs.LORE_ICE_TITAN_COMBAT_7360)
    }
}
