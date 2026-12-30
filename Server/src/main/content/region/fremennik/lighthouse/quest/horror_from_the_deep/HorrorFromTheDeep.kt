package content.region.fremennik.lighthouse.quest.horror_from_the_deep

import content.data.Quests

import content.data.GameAttributes
import content.region.fremennik.lighthouse.quest.horror_from_the_deep.dialogue.JossikLighthouseDialogue
import core.api.*
import core.game.component.Component
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars

@Initializable
class HorrorFromTheDeep : Quest(Quests.HORROR_FROM_THE_DEEP) {

    override fun drawJournal(player: Player, stage: Int) {
        super.drawJournal(player, stage)
        val progress = getVarbit(player, Vars.VARBIT_QUEST_HORROR_FROM_THE_DEEP_PROGRESS_34)
        var line = 11

        if (stage == 0 && progress == 0) {
            line(player, "I can start this quest by speaking to !!Larrissa?? at the", line++)
            line(player, "!!Lighthouse?? to the !!North?? of the !!Barbarian Outpost??.", line++)
            line(player, "To complete this quest I need:", line++)
            line(player, "!!Level 35 agility??", line++, hasLevelStat(player, Skills.AGILITY, 35))
            line(player, "!!Level 13 or higher magic will be an advantage??", line++, hasLevelStat(player, Skills.MAGIC, 13))
            line(player, "!!I must also be able to defeat strong level 100 enemies??", line++)
        } else if (stage < 30) {
            val bridgeRepaired = getAttribute(player, GameAttributes.QUEST_HFTD_UNLOCK_BRIDGE, 0) >= 2
            val hasKey = hasAnItem(player, Items.LIGHTHOUSE_KEY_3848).exists()

            line(player, "Larrissa is very worried about her boyfriend Jossik.", line++)
            line(player, "I need to !!repair the bridge?? leading to Rellekka.", line++, bridgeRepaired)

            if (hasKey) {
                line(player, "I also need to use the key I got from Gunnjorn", line++)
                line(player, "to enter the lighthouse.", line++)
            } else {
                line(player, "I also need to get the !!lighthouse key?? from her cousin", line++)
                line(player, "!!Gunnjorn??.", line++)
            }
        } else {
            val tarred = getVarbit(player, Vars.VARBIT_HORROR_FROM_THE_DEEP_SWAMP_TAR_LIGHTING_MECHANISM_46) == 1
            val lensRepaired = getVarbit(player, Vars.VARBIT_HORROR_FROM_THE_DEEP_LIGHTING_MECHANISM_LENS_REPAIRED_47) == 1
            val lit = getVarbit(player, Vars.VARBIT_HORROR_FROM_THE_DEEP_LIT_LIGHTING_MECHANISM_48) == 1
            val lampRepaired = tarred && lensRepaired && lit

            line(player, "I repaired the bridge leading to Rellekka and got a key", line++, true)
            line(player, "from Gunnjorn so I could enter the lighthouse.", line++, true)

            if (lampRepaired || stage >= 55) {
                line(player, "I managed to repair the lighthouse light with some molten", line++, true)
                line(player, "glass, some swamp tar and a tinderbox.", line++, true)

                if (stage >= 55) {
                    line(player, "I found Jossik in an underground cavern, behind a strange", line++, true)
                    line(player, "wall where he had been attacked by some sea creatures.", line++, true)

                    if (stage >= 100) {
                        line(player, "After I entered the lighthouse, and repaired the lighting", line++, true)
                        line(player, "mechanism, I discovered a strange wall that blocked the", line++, true)
                        line(player, "entrance to an underground cavern, where Jossik was.", line++, true)
                        line(player, "After I killed some strange sea monsters, I managed to get", line++, true)
                        line(player, "Jossik out of the cavern and back to the lighthouse.", line++, true)
                        line(player, "I found a strange casket on the dead body of a sea monster,", line++, true)
                        line(player, "which Jossik said he could tell me about.", line++, true)
                        line++
                        line(player, "<col=FF0000>QUEST COMPLETE!</col>", line++)
                    } else {
                        line(player, "I must defeat these sea monsters to save him!", line++)
                    }
                } else {
                    line(player, "I must !!search this place?? and find out what has happened to", line++)
                    line(player, "Larrissa's Boyfriend !!Jossik??!", line++)
                }
            } else {
                if (tarred) {
                    line(player, "I have re-tarred the lighthouse torch.", line++, true)
                }
                if (lit) {
                    line(player, "I have relit the lighthouse torch.", line++, true)
                } else {
                    line(player, "Now I need to find some way of !!fixing?? the !!lighthouse lamp??.", line++)
                }
            }
        }

        limitScrolling(player, line, stage < 100)
    }

    override fun finish(player: Player) {
        super.finish(player)
        var ln = 10
        /*
         * Trivia: The only one interface that has different text in journal.
         */
        sendString(player, "You have survived the ${Quests.HORROR_FROM_THE_DEEP.questName}!", Components.QUESTSCROLL_VER3_277, 4)
        drawReward(player, Items.RUSTY_CASKET_3849)
        drawReward(player, "2 Quest Points", ln++)
        drawReward(player, "4662 XP in each of: Ranged,", ln++)
        drawReward(player, "Magic, Strength", ln)
        setVarbit(player, Vars.VARBIT_QUEST_HORROR_FROM_THE_DEEP_PROGRESS_34, 10, true)
        rewardXP(player, Skills.RANGE, 4662.0)
        rewardXP(player, Skills.MAGIC, 4662.0)
        rewardXP(player, Skills.STRENGTH, 4662.0)
    }

    override fun questCloseEvent(player: Player, component: Component) {
        queueScript(player, 1, QueueStrength.SOFT) {
            openDialogue(player, JossikLighthouseDialogue())
            return@queueScript stopExecuting(player)
        }
    }

    override fun newInstance(`object`: Any?): Quest = this
}
