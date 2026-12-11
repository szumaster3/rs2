package content.global.skill.summoning.familiar.npc

import content.global.skill.farming.patch.FarmingPatch
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Aero
 */
@Initializable
class HydraNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_HYDRA_6811) :
    Familiar(owner, id, 4900, Items.HYDRA_POUCH_12025, 6, WeaponInterface.STYLE_RANGE_ACCURATE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return HydraNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val node = special.node
        if (node is Scenery) {
            val farmingPatch = FarmingPatch.forObject(node)
            if (farmingPatch != null) {
                val patch = farmingPatch.getPatchFor(owner, true)
                return patch.regrowIfTreeStump()
            }
        }

        return false
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_HYDRA_6811, NPCs.LORE_HYDRA_COMBAT_6812)
    }
}
