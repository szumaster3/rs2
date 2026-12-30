package content.region.kandarin.seers_village.quest.elemental_workshop_2

import content.data.GameAttributes
import content.data.Quests
import content.region.kandarin.seers_village.quest.elemental_workshop_2.plugin.JunctionBoxInterface
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import shared.consts.Items

@Initializable
class EW2 : Quest(Quests.ELEMENTAL_WORKSHOP_II) {

    companion object {
        const val EW2_VARP1 = 896
        const val EW2_STAGE = 2639
        const val EW2_MACHINERY = 2640
        const val EW2_HATCH = 2641
        const val EW2_CART_LEVER = 2642
        const val EW2_JIG_CART = 2643
        const val EW2_CRANE_STATE = 2644
        const val EW2_CRANE_POSN = 2645
        const val EW2_JCTBOX1 = 2646
        const val EW2_JCTBOX2 = 2647
        const val EW2_JCTBOX3 = 2648
        const val EW2_PIPE = 2650
        const val EW2_WEST_VALVE = 2651
        const val EW2_EAST_VALVE = 2652

        const val EW2_VARP2 = 897
        const val EW2_TANK_RACK = 2653
        const val EW2_TANK_DOOR = 2654
        const val EW2_COG_PIN1 = 2655
        const val EW2_COG_PIN2 = 2656
        const val EW2_COG_PIN3 = 2657
        const val EW2_ALL_COGS = 2658
        const val EW2_FAN_LEVER = 2659
        const val EW2_FAN_STATE = 2660
        const val EW2_EXTRACTOR_GUN = 2662
    }
    override fun drawJournal(player: Player, stage: Int) {
        super.drawJournal(player, stage)
        var line = 12
        if (stage == 0) {
            line(player, "I can start this quest by reading a", line++)
            line(player, "!!book?? found at the !!Dig Site??.", line++)
            line++
            line(player,"To start this quest I will need:", line++)
            line(player, "Level 20 Magic", line++, hasLevelStat(player, Skills.MAGIC, 20))
            line(player, "Level 30 Smithing", line++, hasLevelStat(player, Skills.SMITHING, 30))
            line(player,"I must have completed the following quests:", line++)
            line(player, "Elemental Workshop I", line++, isQuestComplete(player, Quests.ELEMENTAL_WORKSHOP_I.questName))
        }

        if (stage >= 1) {
            line(player, "I have found a book at the Dig Site.", line++, true)
            if(stage == 1) line(player, "I should read the book.", line++)
            line++
        }

        if (stage >= 2) {
            line(player, "The book tells of a way to !!make elemental items??", line++, true)
            line(player, "even more !!powerful?? than before.", line++, true)
            if(stage == 2) line(player, "I should read the scroll.", line++)
            line++
        }

        if (stage >= 3) {
            line(player, "The note found with the book has a !!strange code?? written on it.", line++, stage > 3)
            if(stage == 3) line(player, "I wonder what it means.", line++)
            line++
        }

        if (stage >= 4) {
            line(player, "By following the code on the !!note?? I was able to !!find a key??.", line++, stage > 4)
            if(stage == 4) line(player, "Now I just have to find what it opens.", line++)
            line++
        }

        if (stage >= 5) {
            line(player, "Climbing down through the hatch I found a new area in the", line++, (getVarbit(player, EW2_CRANE_STATE) != 0 && JunctionBoxInterface.isSolutionCorrect(player) && getVarbit(player, EW2_PIPE) != 0 && getVarbit(player, EW2_ALL_COGS) == 57))
            line(player, "workshop; there are 4 machines on this level to !!fix??:", line++, (getVarbit(player, EW2_CRANE_STATE) != 0 && JunctionBoxInterface.isSolutionCorrect(player) && getVarbit(player, EW2_PIPE) != 0 && getVarbit(player, EW2_ALL_COGS) == 57))

            if(getVarbit(player, EW2_CRANE_STATE) == 0) line(player, "The crane - this looks in a state of disrepair.", line++)
            if(getVarbit(player, EW2_CRANE_STATE) != 0) line(player, "The crane - now the claw has been replaced the crane", line++, true)
            if(getVarbit(player, EW2_CRANE_STATE) != 0) line(player, "looks like it's in good working order.", line++, true)
            line++

            if(!JunctionBoxInterface.isSolutionCorrect(player))line(player, "The press - I should see if this needs fixing.", line++)
            if(JunctionBoxInterface.isSolutionCorrect(player)) line(player, "The press - the pipes have now been fitted and ", line++, true)
            if(JunctionBoxInterface.isSolutionCorrect(player)) line(player, "it should work as long as it's powered.", line++, true)
            line++

            if(getVarbit(player, EW2_PIPE) == 0) line(player, "The tank - I'll need to fix this before I can use it.", line++)
            if(getVarbit(player, EW2_PIPE) != 0) line(player, "The tank - this should work fine now I have replaced the pipe.", line++, true)
            line++

            if(getVarbit(player, EW2_ALL_COGS) != 57) line(player, "A wind tunnel - it looks like a few bits are missing from it.", line++)
            if(getVarbit(player, EW2_ALL_COGS) == 57) line(player, "A wind tunnel - I have fitted all the cogs on to the pins.", line++, true)
            if(getVarbit(player, EW2_ALL_COGS) == 57) line(player, "The wind tunnel should now work as long as it's powered.", line++, true)
            line++
        }

        if (stage >= 6 && getAttribute(player, GameAttributes.EW2_QUEST_JIGGED, false)) {
            line(player, "I have found a track-mounted jig", line++, stage > 6)
            line(player, "on which I was able to clamp an elemental bar.", line++, stage > 6)
            line++
        }

        if (stage >= 6 && getAttribute(player, GameAttributes.EW2_QUEST_DIPPED, false)) {
            line(player, "I was able to operate the crane and dip the elemental bar", line++, stage > 6)
            line(player, "into the lava. The bar is now very hot.", line++, stage > 6)
            line++
        }

        if (stage >= 6 && getAttribute(player, GameAttributes.EW2_QUEST_FLATTENED, false)) {
            line(player, "I used the press to flatten the hot elemental bar.", line++, stage > 6)
            line++
        }

        if (stage >= 6 && getAttribute(player, GameAttributes.EW2_QUEST_WATERED, false)) {
            line(player, "The water tank was used to cool the elemental bar down.", line++, stage > 6)
            line++
        }

        if (stage >= 6 && getAttribute(player, GameAttributes.EW2_QUEST_WINDED, false)) {
            line(player, "The wind tunnel proved a great way to dry off the wet bar.", line++, stage > 6)
            line++
        }

        if (stage >= 7) {
            line(player, "I have primed a bar of elemental ore, I wonder what to do", line++, stage > 7)
            line(player, "with it.", line++, stage > 7)
            line++
        }

        if (stage >= 9) {
            line(player, "I placed the primed bar on the device", line++, stage > 9)
            line(player, "found in the room with the mind symbols on the door.", line++, stage > 9)
            line++
        }

        if (stage >= 10) {
            line(player, "Operating the device charged the", line++, stage > 10)
            line(player, "primed bar with some of my own mind power.", line++, stage > 10)
            line++
            line(player, "I have made an elemental mind bar,", line++, stage > 10)
            line(player, "now I just have to make one of the helms from it.", line++, stage > 10)
            line++
        }

        if (stage >= 11) {
            line(player, "Creating the elemental mind helm", line++, stage > 11)
            line(player, "was easy with the book for instruction.", line++, stage > 11)
        }

        if (stage >= 100) {
            line++
            line(player,"<col=FF0000>QUEST COMPLETE!</col>", line)
        }
    }

    override fun reset(player: Player) {
        setVarp(player, EW2_VARP1, 0, true)
        setVarp(player, EW2_VARP2, 0, true)

        removeAttribute(player, "/save:quest:ew2-water-level")
        removeAttribute(player, GameAttributes.EW2_QUEST_JIGGED)
        removeAttribute(player, GameAttributes.EW2_QUEST_DIPPED)
        removeAttribute(player, GameAttributes.EW2_QUEST_FLATTENED)
        removeAttribute(player, GameAttributes.EW2_QUEST_WATERED)
        removeAttribute(player, GameAttributes.EW2_QUEST_WINDED)

        player.questRepository.syncronizeTab(player)
        super.reset(player)
    }

    override fun setStage(player: Player, stage: Int) {
        super.setStage(player, stage)
        this.updateVarps(player)
    }

    override fun getConfig(player: Player, stage: Int): IntArray =
        intArrayOf(0, EW2_STAGE, if (stage >= 100) 11 else stage.coerceIn(0, 10))

    override fun updateVarps(player: Player) {
        if (getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName) >= 11) {
            setVarbit(player, EW2_STAGE, 11, true)
        } else {
            setVarbit(player, EW2_STAGE, getQuestStage(player, Quests.ELEMENTAL_WORKSHOP_II.questName), true)
        }
    }

    override fun finish(player: Player) {
        var ln = 10
        super.finish(player)
        setVarbit(player, EW2_STAGE, 11, true)
        drawReward(player, Items.MIND_HELMET_9733)

        drawReward(player, "1 Quest Point", ln++)
        drawReward(player, "7500 Smithing XP,", ln++)
        drawReward(player, "7500 Crafting XP,", ln++)
        drawReward(player, "Ability to make and equip", ln++)
        drawReward(player, "elemental mind equipment", ln)

        rewardXP(player, Skills.SMITHING, 7500.0)
        rewardXP(player, Skills.CRAFTING, 7500.0)

        removeAttribute(player, GameAttributes.EW2_QUEST_JIGGED)
        removeAttribute(player, GameAttributes.EW2_QUEST_DIPPED)
        removeAttribute(player, GameAttributes.EW2_QUEST_FLATTENED)
        removeAttribute(player, GameAttributes.EW2_QUEST_WATERED)
        removeAttribute(player, GameAttributes.EW2_QUEST_WINDED)
    }

    override fun hasRequirements(player: Player): Boolean =
        isQuestComplete(player, Quests.ELEMENTAL_WORKSHOP_I.questName) &&
                hasLevelStat(player, Skills.MAGIC, 20) && hasLevelStat(player, Skills.SMITHING, 30)

    override fun newInstance(`object`: Any?): Quest {
        return this
    }
}