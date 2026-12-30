package content.region.kandarin.east_ardougne.quest.plague_city

import content.data.Quests

import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.Vars

@Initializable
class PlagueCity : Quest(Quests.PLAGUE_CITY) {

    override fun drawJournal(player: Player, stage: Int) {
        super.drawJournal(player, stage)
        var line = 11
        if (stage == 0) {
            line++
            line(player, "I can start this quest by speaking to !!Edmond?? who is in !!East??", line++, false)
            line(player, "!!Ardougne??", line++, false)
            line++
            line(player, "There aren't any requirements for this quest.", line++, false)
            line++
        }

        if (stage >= 1) {
            line(player, "I've spoken to Edmond, he's asked me to", line++, stage >= 2)
            line(player, "help find his daughter Elena.", line++, stage >= 2)
            line++
        }

        if (stage >= 2) {
            line(player, "!!Alrena?? has given me a !!Gasmask?? to protect me", line++, stage >= 3)
            line(player, "from the plague while in !!West Ardougne??.", line++, stage >= 3)
            line++
            line(player, "She's making a spare which will be in the wardrobe.", line++, stage >= 3)
            line++
        }

        if (stage >= 3) {
            line(player, "I've spoken to !!Edmond?? about getting into !!West Ardougne??.", line++, stage >= 4)
            line++
        }

        if (stage >= 4) {
            line(player, "I've softened the ground in Edmond's garden !!enough to dig??.", line++, stage >= 5)
            line++
        }

        if (stage >= 5) {
            line(player, "I've dug a tunnel into the sewers.", line++, stage >= 6)
            line++
        }

        if (stage >= 6) {
            line(player, "I've managed to !!clear the way?? into West Ardougne.", line++, stage >= 7)
            line++
        }

        if (stage >= 9) {
            line(player, "I've spoken to !!Jethick??, he thinks !!Elena?? was staying with the", line++, stage >= 11)
            line(player, "!!Rehnison Family??, in a timber house to the north of the city.", line++, stage >= 11)
            line++
        }

        if (stage >= 11) {
            line(player, "I've spoken to !!Milli?? about !!Elena??,", line++, stage >= 12)
            line(player, "she says !!Elena?? was taken into one of the !!plague houses??.", line++, stage >= 12)
            line++
        }

        if (stage >= 15) {
            line(player, "!!Bravek?? might give me clearance if I make his !!hangover cure??.", line++, stage >= 16)
            line++
        }

        if (stage >= 16) {
            line(player, "I've given !!Bravek?? the !!hangover cure?? and he has", line++, stage >= 17)
            line(player, "given me !!a warrant?? to enter the plague house.", line++, stage >= 17)
            line++
        }

        if (stage >= 99) {
            line(player, "I've !!freed Elena?? from the Plague house.", line++, stage == 100)
            line++
        }

        if (stage == 100) {
            line(player, "I've spoken to !!Edmond?? and he thanked me", line++, true)
            line(player, "for rescuing his !!daughter Elena??.", line++, true)
            line++
            line(player, "<col=FF0000>QUEST COMPLETE!", line, false)
        }
    }

    override fun finish(player: Player) {
        super.finish(player)
        var ln = 10
        sendItemZoomOnInterface(player, 277, 5, Items.GAS_MASK_1506)
        drawReward(player, "1 Quest Point", ln++)
        drawReward(player, "2,425 Mining XP", ln++)
        drawReward(player, "An Ardougne Teleport Scroll", ln)
        rewardXP(player, Skills.MINING, 2425.0)
        addItemOrDrop(player, Items.A_MAGIC_SCROLL_1505)
        setVarbit(player, Vars.VARBIT_QUEST_PLAGUE_CITY_TELEPORT_UNLOCKED_1784, 1, save = true)
        removeAttributes(player, "elena:bucket", "elena:cure")
    }

    override fun newInstance(`object`: Any?): Quest = this
}
