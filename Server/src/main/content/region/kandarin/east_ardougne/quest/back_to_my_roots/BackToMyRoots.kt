package content.region.kandarin.east_ardougne.quest.back_to_my_roots

import content.data.Quests

import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.Vars

@Initializable
class BackToMyRoots : Quest(Quests.BACK_TO_MY_ROOTS) {

    private val requirements = BooleanArray(8)

    override fun drawJournal(player: Player, stage: Int) {
        super.drawJournal(player, stage)

        var ln = 12

        if (stage == 0) {
            line(player, "I can start this quest by speaking to !!Horacio?? in !!East??", ln++)
            line(player, "!!Ardougne?? in the !!Handelmort Mansion?? garden.", ln++)
            line(player, "Before I begin I will need to:", ln++)
            line(player, if (hasLevelStat(player, Skills.WOODCUTTING, 72)) "---Have at least level 72 Woodcutting./--" else "!!Have at least level 72 Woodcutting.??", ln++)
            line(player, if (hasLevelStat(player, Skills.FIREMAKING, 53)) "---Have at least level 53 Firemaking./--" else "!!Have at least level 53 Firemaking.??", ln++)
            line(player, if (hasLevelStat(player, Skills.SLAYER, 59)) "---Have at least level 59 Slayer./--" else "!!Have at least level 59 Slayer.??", ln++)
            line(player, if (hasLevelStat(player, Skills.AGILITY, 55)) "---Have at least 55 Agility./--" else "!!Have at least 55 Agility.??", ln++)
            ln++

            line(player, "I also need to have completed:", ln++)
            line(player, "!!${Quests.ONE_SMALL_FAVOUR.questName}??.", ln++, hasRequirement(player, Quests.ONE_SMALL_FAVOUR.questName, false))
            line(player, "!!${Quests.TRIBAL_TOTEM.questName}??.", ln++, isQuestComplete(player, Quests.TRIBAL_TOTEM.questName))
            line(player, "!!${Quests.THE_HAND_IN_THE_SAND.questName}??.", ln++, isQuestComplete(player, Quests.THE_HAND_IN_THE_SAND.questName))
            line(player, "!!${Quests.FAIRYTALE_I_GROWING_PAINS.questName}??.", ln++, hasRequirement(player, Quests.FAIRYTALE_I_GROWING_PAINS.questName, false))
            ln++
        }

        if (stage >= 2) {
            line(player, "I have spoken to Wizard Cromperty and found out about", ln++, true)
            line(player, "his missing parcel.", ln++, true)
            ln++
        }

        if (stage >= 3) {
            line(player, "I have spoken to an R.P.D.T. worker.", ln++, true)
            ln++
        }

        if (stage >= 4) {
            line(player, "I have returned the R.P.D.T. to normal - parcels will now be delivered", ln++, true)
            line(player, "I also acquired a severed wizards hand.", ln++, true)
            ln++

            line(player, "I found out about Wizard Cromperty's special", ln++, true)
            line(player, "preservation magic - !!a sealed pot??.", ln++, true)
            ln++
        }

        if (stage >= 6) {
            line(player, "I have spoken to Garth the farmer about root", ln++, true)
            line(player, "cuttings and getting to the roots of the !!Jade Vine??", ln++, true)
            line(player, "which is located east of !!Shilo Village??.", ln++, true)
            ln++
        }

        if (stage >= 7) {
            line(player, "My potted cutting took successfully and I", ln++, true)
            line(player, "sealed it in the airtight pot.", ln++, true)
            ln++
        }

        if (stage >= 8) {
            line(player, "I returned the cutting to Horacio.", ln++, true)
            line(player, "I agreed to grow the cutting for Horacio in the prepared patch", ln++, true)
            line(player, "at Handelmort Mansion.", ln++, true)
            ln++

            line(player, "Horacio asked me to kill the wild vine.", ln++, true)
            line(player, "I have found out how to care for my own Jade Vine.", ln++, true)
        }

        if (stage >= 100) {
            ln++
            line(player, "<col=FF0000>QUEST COMPLETE!</col>", ln++, false)
            ln++
            line(player, "I can now grow my own !!Jade Vine?? in the patch", ln++, false)
            line(player, "outside !!Handelmort Mansion?? in !!East Ardougne??.", ln++, false)
            line(player, "If I ever lose the seed or need help with it, !!Horacio?? will help.", ln, false)
        }
    }

    override fun finish(player: Player) {
        super.finish(player)
        var ln = 10
        // 16.01.2009
        drawReward(player, 11779)
        drawReward(player, "1 Quest Point", ln++)
        drawReward(player, "24K Farming XP", ln++)
        drawReward(player, "40K Woodcutting XP", ln++)
        drawReward(player, "23K Slayer XP", ln++)
        drawReward(player, "15K Agility XP", ln++)
        drawReward(player, "New vine Farming patch", ln++)
        drawReward(player, "Jade vine seed", ln)
        rewardXP(player, Skills.FIREMAKING, 24000.0)
        rewardXP(player, Skills.WOODCUTTING, 40000.0)
        rewardXP(player, Skills.SLAYER, 23000.0)
        rewardXP(player, Skills.AGILITY, 15000.0)
        setVarbit(player, Vars.VARBIT_QUEST_BACK_TO_MY_ROOTS_PROGRESS_4055, 65, true)
        addItemOrBank(player, Items.JADE_VINE_SEED_11778, 1)
        updateQuestTab(player)
    }

    override fun hasRequirements(player: Player): Boolean {
        requirements[0] = hasRequirement(player, Quests.ONE_SMALL_FAVOUR.questName, false)
        requirements[1] = isQuestComplete(player, Quests.TRIBAL_TOTEM.questName)
        requirements[2] = isQuestComplete(player, Quests.THE_HAND_IN_THE_SAND.questName)
        requirements[3] = hasRequirement(player, Quests.FAIRYTALE_I_GROWING_PAINS.questName, false)
        requirements[4] = getStatLevel(player, Skills.WOODCUTTING) >= 72
        requirements[5] = getStatLevel(player, Skills.FIREMAKING) >= 53
        requirements[6] = getStatLevel(player, Skills.SLAYER) >= 59
        requirements[7] = getStatLevel(player, Skills.AGILITY) >= 55
        for (bool in requirements) {
            if (!bool) {
                return false
            }
        }
        return true
    }

    override fun newInstance(`object`: Any?): Quest {
        return this
    }

}
//1 quest point
//24,000 Farming experience
//40,000 Woodcutting experience
//23,000 Slayer experience
//15,000 Agility experience
//Vine Farming Patch in East Ardougne
//Jade vine seed
//Access to jade vine maze and ability to kill giant ant soldiers, giant ant workers, tenacious toucans, giant wasps, frogs and pernicious parrots within it.
//Transportation between Eagles' Peak and Karamja using the Karamjan Jungle eagle.
//Ability to slay the wild jade vine for extra Slayer and Farming experience once every 15 hours.
//2 Treasure Hunter keys (Ironman accounts will not receive these)