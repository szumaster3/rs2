package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.api.playGlobalAudio
import core.api.sendMessage
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Animator.Priority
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
 * @author Vexia
 */
@Initializable
class HoneyBadgerNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_HONEY_BADGER_6845) :
    Familiar(owner, id, 2500, Items.HONEY_BADGER_POUCH_12065, 4, WeaponInterface.STYLE_AGGRESSIVE) {
    override fun construct(owner: Player, id: Int): Familiar {
        return HoneyBadgerNPC(owner, id)
    }

    override fun visualizeSpecialMove() {
        owner.visualize(Animation.create(Animations.LORE_HUMAN_ANIMAL_SPECIAL_7660), Graphics.create(Gfx.LORE_INSANE_FEROCITY_IMPACT_1399))
    }

    public override fun getText(): String {
        return "Raaaar!"
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        if (isCharged) {
            return false
        }
        charge()
        playGlobalAudio(this.location, 4174)
        visualize(Animation(Animations.LORE_HONEY_BADGER_ATTACK_7928, Priority.HIGH), Graphics.create(Gfx.LORE_INSANE_FEROCITY_SPOTANIM_1397))
        return true
    }

    override fun isCharged(): Boolean {
        if (charged) {
            sendMessage(owner, "Your honey badger is already enraged!")
            return true
        }
        return false
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_HONEY_BADGER_6845, NPCs.LORE_HONEY_BADGER_COMBAT_6846)
    }
}
