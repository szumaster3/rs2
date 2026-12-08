package content.global.skill.summoning.familiar.npc

import content.global.skill.gather.fishing.Fish
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import content.global.skill.summoning.familiar.Forager
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillBonus
import core.game.node.entity.skill.Skills
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Vexia
 * @author Aero
 */
@Initializable
class GraniteCrabNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_ROCK_CRAB_6796) :
    Forager(owner, id, 1800, Items.GRANITE_CRAB_POUCH_12009, 12, WeaponInterface.STYLE_DEFENSIVE) {

    init {
        boosts.add(SkillBonus(Skills.FISHING, 1.0))
    }

    override fun construct(owner: Player, id: Int): Familiar {
        return GraniteCrabNPC(owner, id)
    }

    override fun handlePassiveAction() {
        if (RandomFunction.random(4) == 1) {
            val item = FISH[RandomFunction.random(FISH.size)]
            animate(Animation.create(Animations.LUNARFARM_PAULINE_DEFEND_8107))
            if (produceItem(item) && (item.id == Fish.COD.item.id || item.id == Fish.PIKE.item.id)) {
                owner.getSkills().addExperience(Skills.FISHING, 5.5)
            }
        }
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        owner.getSkills().updateLevel(Skills.DEFENCE, 4)
        visualize(Animation.create(Animations.LORE_CRAB_SPECIAL_8109), Graphics.create(Gfx.LORE_CRAB_SPECIAL_SPOT_1326))
        return true
    }

    override fun visualizeSpecialMove() {
        owner.visualize(Animation(Animations.LORE_HUMAN_ANIMAL_SPECIAL_7660), Graphics(Gfx.LORE_BOOST_RECEIVE_2_1296))
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_ROCK_CRAB_6796, NPCs.LORE_ROCK_CRAB_COMBAT_6797)
    }

    companion object {
        private val FISH =
            arrayOf(Fish.COD.item, Fish.PIKE.item, Fish.SEAWEED.item, Fish.OYSTER.item)
    }
}
