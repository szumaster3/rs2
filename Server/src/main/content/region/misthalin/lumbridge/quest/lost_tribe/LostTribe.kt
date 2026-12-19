package content.region.misthalin.lumbridge.quest.lost_tribe

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars

/**
 * @author Ceikry (original LostTribe)
 */
@Initializable
class LostTribe : Quest(Quests.THE_LOST_TRIBE) {
    override fun drawJournal(
        player: Player,
        stage: Int,
    ) {
        super.drawJournal(player, stage)
        player ?: return
        var line = 11
        if (stage == 0) {
            line(player, "I can start this quest by speaking to !!Sigmund?? in !!Lumbridge??", line++)
            line(player, "!!Castle.??", line++)
            line(player, "I must have completed:", line++)
            line(player, "!!${Quests.RUNE_MYSTERIES.questName}??", line++, isQuestComplete(player, Quests.RUNE_MYSTERIES.questName))
            line(player, "!!${Quests.GOBLIN_DIPLOMACY.questName}??", line++, isQuestComplete(player, Quests.GOBLIN_DIPLOMACY.questName))
            line(player, "and have:", line++)
            line(player, "!!Level 17 mining??", line++, getStatLevel(player, Skills.MINING) >= 17)
            line(player, "!!Level 13 agility??", line++, getStatLevel(player, Skills.AGILITY) >= 13)
            line(player, "!!Level 13 thieving??", line, getStatLevel(player, Skills.THIEVING) >= 13)
        } else {
            if (stage >= 10) {
                line(player, "!!Sigmund?? said I should ask around town and see", line++, stage >= 20)
                line(player, "if anyone had seen what happened in the !!cellar??.", line++, stage >= 20)
            }
            if (stage >= 20) {
                line(
                    player,
                    "I found out that someone had seen a !!goblin-like?? creature in the cellar.",
                    line++,
                    stage >= 30,
                )
                line(player, "I should go speak to !!The Duke?? about this.", line++, stage >= 30)
            }
            if (stage >= 30) {
                line(player, "The Duke gave me permission to investigate !!the tunnel??.", line++, stage >= 40)
                line(
                    player,
                    "I should get down into the !!cellar?? and try to unblock the !!tunnel??.",
                    line++,
                    stage >= 40,
                )
                line++
            }
            if (stage >= 30 &&
                getVarbit(player, Vars.VARBIT_QUEST_LOST_TRIBE_CAVE_HOLE_STATUS_532) == 4 ||
                getAttribute(player, GameAttributes.QUEST_LOST_TRIBE_LUMBRIDGE_CELLAR, false)
            ) {
                line(player, "I found a !!brooch??. I should show it to the Duke.", line++, stage >= 43)
                line++
            }
            if (stage >= 40) {
                line(player, "The Duke asked me to speak with the !!librarian?? in !!Varrock??", line++, stage >= 43)
                line(player, "and see if he can identify the brooch.", line++, stage >= 43)
            }
            if (stage >= 43) {
                line(player, "I should go speak with some !!goblins?? who might be able", line++, stage >= 44)
                line(player, "to teach me more about the !!Dorgeshuun??. Perhaps the", line++, stage >= 44)
                line(player, "!!generals in Goblin Village?? can help.", line++, stage >= 44)
            }
            if (stage >= 44) {
                line(player, "I should return to !!Duke Horacio?? with my findings.", line++, stage >= 45)
            }
            if (stage >= 45) {
                line(player, "I should try to make contact with the !!Dorgeshuun??.", line++, stage >= 46)
            }
            if (stage >= 46) {
                line(player, "I need to return to !!Duke Horacio?? and ask him to stop", line++, stage >= 47)
                line(player, "the war!", line++, stage >= 47)
            }
            if (stage >= 47) {
                line(player, "Duke Horacio said the goblins stole some !!silverware??.", line++, stage >= 49)
                line(player, "I need to find it if I want to stop the war.", line++, stage >= 49)
            }
            if (stage >= 48) {
                line(player, "I found !!H.A.M. robes?? in !!Sigmund??'s chest. Perhaps", line++, stage >= 49)
                line(player, "I should check the !!H.A.M. hideout?? behind the castle", line++, stage >= 49)
                line(player, "for the missing !!silverware??.", line++, stage >= 49)
            }
            if (stage >= 49) {
                line(player, "I found the !!silverware?? in the !!H.A.M. hideout??.", line++, stage >= 50)
                line(player, "I should go inform !!Duke Horacio?? immediately!", line++, stage >= 50)
            }
            if (stage >= 50) {
                line(player, "!!The Duke?? gave me a !!peace treaty?? to take to", line++, stage >= 51)
                line(player, "the cave goblins. I should do so at once!", line++, stage >= 51)
            }
            if (stage >= 100) {
                line++
                line(player, "<col=FF0000>QUEST COMPLETE!</col>", line)
            }
        }
    }

    override fun newInstance(`object`: Any?): Quest = this

    override fun finish(player: Player) {
        super.finish(player)
        player ?: return
        var ln = 10
        sendItemOnInterface(player, Components.QUESTSCROLL_VER3_277, 5, Items.BROOCH_5008, 1)
        drawReward(player, "1 Quest Point", ln++)
        drawReward(player, "3000 Mining XP", ln++)
        drawReward(player, "A Ring of Life", ln++)
        drawReward(player, "Freedom of the", ln++)
        drawReward(player, "Dorgeshuun mines.", ln)
        rewardXP(player, Skills.MINING, 3000.0)
        addItemOrDrop(player, Items.RING_OF_LIFE_2570)
        setVarbit(player, Vars.VARBIT_QUEST_LOST_TRIBE_CAVE_HOLE_STATUS_532, 11)
    }

    override fun getConfig(player: Player, stage: Int): IntArray {
        if (stage in 50..99) {
            return intArrayOf(0, Vars.VARBIT_QUEST_LOST_TRIBE_CAVE_HOLE_STATUS_532, 9)
        }
        if (stage in 46..49) {
            return intArrayOf(0, Vars.VARBIT_QUEST_LOST_TRIBE_CAVE_HOLE_STATUS_532, 8)
        }
        if (stage in 44..45) {
            return intArrayOf(0, Vars.VARBIT_QUEST_LOST_TRIBE_CAVE_HOLE_STATUS_532, 7)
        }
        if (stage in 40..43 || (stage in 30..39 && getAttribute(player, GameAttributes.QUEST_LOST_TRIBE_LUMBRIDGE_CELLAR, false))) {
            return intArrayOf(0, Vars.VARBIT_QUEST_LOST_TRIBE_CAVE_HOLE_STATUS_532, 4)
        }
        if (stage >= 100) return intArrayOf(0, Vars.VARBIT_QUEST_LOST_TRIBE_CAVE_HOLE_STATUS_532, 11)
        if (stage > 0) return intArrayOf(0, Vars.VARBIT_QUEST_LOST_TRIBE_CAVE_HOLE_STATUS_532, 1)
        return intArrayOf(0, Vars.VARBIT_QUEST_LOST_TRIBE_CAVE_HOLE_STATUS_532, 0)
    }
}
