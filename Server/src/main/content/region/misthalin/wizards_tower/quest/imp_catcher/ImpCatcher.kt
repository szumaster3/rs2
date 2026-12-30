package content.region.misthalin.wizards_tower.quest.imp_catcher

import content.data.Quests

import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars

/**
 * @author Vexia
 */
@Initializable
class ImpCatcher : Quest(Quests.IMP_CATCHER) {

    override fun drawJournal(player: Player, stage: Int) {
        super.drawJournal(player, stage)
        var line = 11
        if (stage == 0) {
            line(player, "I can start this quest by speaking to !!Wizard Mizgog?? who is", line++)
            line(player, "in the !!Wizard's Tower??.", line++)
            line(player, "There are no requirements for this quest.", line++)
        }

        if (stage == 1) {
            line(player, "I have spoken to Wizard Mizgog.", line++, true)
            line++

            line(player, "I need to collect some items by killing !!Imps??.", line++, allInInventory(player, *beads))
            if (beads.all { inInventory(player, it) }) {
                line++
                line(player, "I have collected all the missing beads and need to return", line++)
                line(player, "them to !!Wizard Mizgog??.", line++)
            } else {
                beads.forEach { itemId ->
                    val item = getItemName(itemId)
                    line(player, "!!1 $item??", line++, inInventory(player, itemId))
                }
            }
        }

        if(stage == 100) {
            line(player, "I have spoken to Wizard Mizgog.", line++, true)
            line++
            line(player, "I have collected all the beads.", line++, true)
            line++
            line(player, "Wizard Mizgog thanked me for finding his beads and", line++, true)
            line(player, "gave me an Amulet of Accuracy.", line++, true)
            line++
            line(player, "<col=FF0000>QUEST COMPLETE!</col>", line, false)
        }
    }

    override fun finish(player: Player) {
        super.finish(player)
        var ln = 10

        sendItemOnInterface(player, Components.QUESTSCROLL_VER3_277, 5, Items.AMULET_OF_ACCURACY_1478)
        drawReward(player, "1 Quest Point", ln++)
        drawReward(player, "875 Magic XP", ln++)
        drawReward(player, "Amulet of Accuracy", ln)
        rewardXP(player, Skills.MAGIC, 875.0)
        addItemOrDrop(player, Items.AMULET_OF_ACCURACY_1478)
    }

    override fun newInstance(`object`: Any?): Quest = this

    companion object {
        val beads = intArrayOf(Items.WHITE_BEAD_1476, Items.RED_BEAD_1470, Items.YELLOW_BEAD_1472, Items.BLACK_BEAD_1474)
    }
}
