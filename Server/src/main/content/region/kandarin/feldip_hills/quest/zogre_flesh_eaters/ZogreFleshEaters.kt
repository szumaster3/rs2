package content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters

import content.data.Quests

import content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.plugin.ZogreUtils
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.Vars

@Initializable
class ZogreFleshEaters : Quest(Quests.ZOGRE_FLESH_EATERS, 0, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487, 0, 1, 14) {

    override fun drawJournal(player: Player, stage: Int) {
        super.drawJournal(player, stage)
        var line = 11

        if (stage == 0) {
            line(player, "I can !!start?? this quest by talking to !!Grish?? at the Ogrish", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 1)
            line(player, "ceremonial dance place called !!Jiggig??.", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 1)
            line++
            line(player, "To start this !!quest?? I should complete these quests:-", line++,getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 1)
            line(player, if (isQuestComplete(player, Quests.JUNGLE_POTION.questName,)) { "---${Quests.JUNGLE_POTION.questName}./--" } else { "!!${Quests.JUNGLE_POTION.questName}.??" }, line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 1)
            line(player, if (isQuestComplete(player, Quests.BIG_CHOMPY_BIRD_HUNTING.questName,)) { "---${Quests.BIG_CHOMPY_BIRD_HUNTING.questName}./--" } else { "!!${Quests.BIG_CHOMPY_BIRD_HUNTING.questName}.??" }, line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 1)
            line(player, "It would help if I had the following skill levels:-", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 1)
            line(player, "!!Ranged level : 30??", line++, getStatLevel(player, Skills.RANGE) >= 30)
            line(player, "!!Fletching level : 30??", line++,getStatLevel(player, Skills.FLETCHING) >= 30)
            line(player, "!!Smithing level : 4??", line++, getStatLevel(player, Skills.SMITHING) >= 4)
            line(player, "!!Herblore level : 8??", line++,getStatLevel(player, Skills.HERBLORE,) >= 8)
            line(player, "Must be able to defeat a !!level 111?? foe.", line++,getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 1)
            line++
        }

        if (getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 1) {
            line(player, "I talked to !!Grish?? in the !!Jiggig?? area which is swarming with", line++, getVarbit(player, Vars.VARBIT_QUEST_ZOGRE_COFFIN_TRANSFORM_488) >= 3)
            line(player, "Zombie Ogres (Zogres) These disgusting creatures carry", line++, getVarbit(player, Vars.VARBIT_QUEST_ZOGRE_COFFIN_TRANSFORM_488) >= 3)
            line(player, "disease and are quite dangerous so the Ogres weren't", line++, getVarbit(player, Vars.VARBIT_QUEST_ZOGRE_COFFIN_TRANSFORM_488) >= 3)
            line(player, "too keen to try and sort them out", line++, getVarbit(player, Vars.VARBIT_QUEST_ZOGRE_COFFIN_TRANSFORM_488) >= 3)
            line++
        }

        if (getVarbit(player, Vars.VARBIT_QUEST_ZOGRE_COFFIN_TRANSFORM_488) == 3) {
            line(player, "I talked to an ogre called !!Grish?? who asked me to", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 6)
            line(player, "look into the problem. After !!some searching around in a??", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 6)
            line(player, "!!tomb??, I found some clues which pointed me to the !!human??", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 6)
            line(player, "!!habitation of Yannile??.", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 6)
            line++
        }

        if (getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 6) {
            line(player, "With the help of Zavistic Rarve, the grand secretary of the", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 8)
            line(player, "Wizards guild I was able to piece the clues together and", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 8)
            line(player, "discover that a Wizard named 'Sithik Ints' was responsible", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 8)
            line++
        }

        if (getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 8) {
            line(player, "Unfortunately I couldn't remove the curse from the area,", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 12)
            line(player, "however, I was able to return some important artefacts to", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 12)
            line(player, "Grish, who can now set up a new ceremonial dance area for", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 12)
            line(player, "the ogres of Gu' Tanoth.", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 12)
            line++
        }

        if (getAttribute(player, ZogreUtils.TALK_WITH_SITHIK_OGRE_DONE, false) || getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 12) {
            line(player, "Sithik Ints also told me how to make Brutal arrows which are", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 14)
            line(player, "more effective against Zogres, and he also told me how to", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 14)
            line(player, "make a disease balm", line++, getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 14)
            line++
        }

        if (getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) >= 14 || stage == 100) {
            line(player, "<col=FF0000>QUEST COMPLETE!", line, false)
        }
    }

    override fun finish(player: Player) {
        super.finish(player)
        var ln = 10
        drawReward(player, Items.OGRE_ARTEFACT_4818)
        drawReward(player, "1 Quest Point.", ln++)
        drawReward(player, "Can now make Brutal Arrows", ln++)
        drawReward(player, "and cure disease potions.", ln++)
        drawReward(player, "2000 Ranged, Fletching and", ln++)
        drawReward(player, "Herblore XP.", ln)
        rewardXP(player, Skills.FLETCHING, 2000.0)
        rewardXP(player, Skills.RANGE, 2000.0)
        rewardXP(player, Skills.HERBLORE, 2000.0)
        addItemOrDrop(player, Items.OURG_BONES_4835, 3)
        addItemOrDrop(player, Items.ZOGRE_BONES_4813, 2)
        setVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487, 14, true)
        removeAttributes(
            player,
            ZogreUtils.TORN_PAGE_ON_NECRO_BOOK,
            ZogreUtils.TALK_WITH_SITHIK_OGRE_DONE,
            ZogreUtils.TALK_WITH_ZAVISTIC_DONE,
            ZogreUtils.RECEIVED_KEY_FROM_GRISH,
            ZogreUtils.ASK_SITHIK_AGAIN,
        )
    }

    override fun newInstance(`object`: Any?): Quest = this
}
