package content.region.islands.entrana.quest.enlightened_journey

import content.data.Quests

import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.Vars

@Initializable
class EnlightenedJourney : Quest(Quests.ENLIGHTENED_JOURNEY) {

    class SkillRequirement(val skill: Int?, val level: Int?)
    val requirements = arrayListOf<SkillRequirement>()

    override fun drawJournal(player: Player, stage: Int) {
        super.drawJournal(player, stage)
        var line = 11

        fun drawRequirements() {
            line(player, "I need to gather the materials Auguste required:", line++, true)
            line(player, "three sheets of papyrus", line++, amountInInventory(player, Items.PAPYRUS_970) >= 3)
            line(player, "a ball of wool", line++, inInventory(player, Items.BALL_OF_WOOL_1759))
            line(player, "a full sack of potatoes", line++, inInventory(player, Items.POTATOES_10_5438))
            line(player, "one unlit candle.", line++, inInventory(player, Items.CANDLE_36))
            line++
        }

        fun hasAllMaterials(): Boolean {
            return amountInInventory(player, Items.PAPYRUS_970) >= 3 &&
                    inInventory(player, Items.BALL_OF_WOOL_1759) &&
                    inInventory(player, Items.POTATOES_10_5438) &&
                    inInventory(player, Items.CANDLE_36)
        }

        when (stage) {

            0 -> {
                line(player, "I can start this quest by speaking to !!Auguste?? on", line++)
                line(player, "!!Entrana??.", line++)
                line(player, "Minimum Requirements:", line++)

                val requirements = listOf(
                    Triple(Skills.CRAFTING, 36, "Crafting"),
                    Triple(Skills.FARMING, 30, "Farming"),
                    Triple(Skills.FIREMAKING, 20, "Firemaking")
                )

                for ((skill, level, name) in requirements) {
                    val text = if (getStatLevel(player, skill) >= level) {
                        "---Level $level $name/--"
                    } else {
                        "!!Level $level $name??"
                    }
                    line(player, text, line++)
                }

                val qp = if (getQuestPoints(player) >= 20) {
                    "---20 Quest Points/--"
                } else {
                    "!!20 Quest Points??"
                }

                line(player, qp, line++)
                line++
            }

            1 -> {
                line(player, "I have agreed to help Auguste build an !!air balloon??.", line++, true)
                line(player, "I have no idea what he's talking about.", line++, true)
                line(player, "Auguste thinks if he pumps hot air into a sack it will rise and", line++, true)
                line(player, "take us along with it.", line++, true)
                line(player, "But we're going to run some tests first. Thank goodness.", line++, true)
                line++
            }

            2 -> {
                if (hasAllMaterials()) {
                    line(player, "I gathered all the materials Auguste required:", line++, true)
                    line(player, "three sheets of papyrus, a ball of wool,", line++, true)
                    line(player, "a full sack of potatoes and one unlit candle.", line++, true)
                    line++
                } else {
                    drawRequirements()
                }
            }

            3 -> {
                drawRequirements()

                val hasBalloon = inInventory(player, Items.ORIGAMI_BALLOON_9934)
                line(
                    player,
                    if (!hasBalloon) "I need to make an !!origami balloon??."
                    else "I made an !!origami balloon??.",
                    line++
                )

                line(player, "Auguste said I could make these any time I want if", line++, true)
                line(player, "I have the materials.", line++, true)
                line++
            }

            4 -> {
                drawRequirements()

                val hasBalloon = inInventory(player, Items.ORIGAMI_BALLOON_9934)
                line(
                    player,
                    if (!hasBalloon) "I need to make an !!origami balloon??."
                    else "I made an !!origami balloon??.",
                    line++, true
                )

                line(player, "Auguste said I could make these any time I want if", line++, true)
                line(player, "I have the materials.", line++, true)
                line++

                line(player, "Auguste conducted the first experiment.", line++)
                line(player, "There was an awful lot of fire.", line++)
                line++
            }

            5 -> {
                drawRequirements()

                val hasBalloon = inInventory(player, Items.ORIGAMI_BALLOON_9934)
                line(
                    player,
                    if (!hasBalloon) "I need to make an !!origami balloon??."
                    else "I made an !!origami balloon??.",
                    line++, true
                )

                line(player, "Auguste said I could make these any time I want if", line++, true)
                line(player, "I have the materials.", line++, true)
                line++

                line(player, "Auguste conducted the first experiment.", line++, true)
                line(player, "There was an awful lot of fire.", line++, true)
                line++

                line(player, "Auguste conducted the second experiment.", line++, true)
                line(player, "A flash mob appeared. They seem to have a grudge against science.", line++, true)
                line++
            }

            6 -> {
                line(player, "I need to bring Auguste the materials for the balloon:", line++)
                line(player, "Red dye", line++, getAttribute(player, "ej-dye-red", false))
                line(player, "Yellow dye", line++, getAttribute(player, "ej-dye-yellow", false))
                line(player, "Ten pieces of silk", line++, getAttribute(player, "ej-silk", false))
                line(player, "A clay-fired bowl", line++, getAttribute(player, "ej-bowl", false))
                line(player, "Eight sandbags", line++, getAttribute(player, "ej-sandbags", false))
                line(player, "I need to grow the willow sapling for the balloon basket.", line)
            }

            7 -> {
                line(player, "I have given Auguste all the materials for the balloon.", line++, true)
                line(player, "I need to cut twelve branches from a willow tree", line++)
                line(player, "and use them on the metal frame on Entrana.", line)
            }

            8 -> {
                line(player, "I gave Auguste all the supplies and made the basket for the balloon.", line++, true)
                line++

                line(player, "The balloon is all made and looks impressive!", line++, true)
                line(player, "Let's hope it doesn't end the way the experiments did.", line++, true)
                line++

                if (getVarbit(player, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_TAVERLEY_BALLOON_2868) > 0) {
                    line(player, "Whew! We survived our first balloon flight.", line++, true)
                    line(player, "I should speak to Auguste again.", line)
                } else {
                    line(player, "I need ten normal logs and a tinderbox for our first flight.", line++)
                    line(player, "I must carry no more than 40kg.", line)
                }
            }

            100 -> {
                line(player, "We successfully flew the first balloon to Taverley!", line++, true)
                line++

                line(player, "<col=FF0000>QUEST COMPLETE!</col>", line++)
                line++

                line(player, "I can now make !!Origami balloons??.", line++)
                line(player, "I can also use the !!balloon transport system??.", line++)
                line(player, "To go to new locations I should speak to !!Auguste?? on !!Entrana??.", line)
            }
        }
    }

    override fun hasRequirements(player: Player): Boolean =
        hasLevelStat(player, Skills.CRAFTING, 36) &&
            hasLevelStat(player, Skills.FARMING, 30) &&
            hasLevelStat(player, Skills.FIREMAKING, 20) && getQuestPoints(player) >= 20

    override fun finish(player: Player) {
        super.finish(player)
        var ln = 10
        drawReward(player, Items.BOMBER_CAP_9945)
        drawReward(player, "1 Quest Point, 2K Crafting, 3k", ln++)
        drawReward(player, "Farming, 1,5k Woodcutting, 4k", ln++)
        drawReward(player, "Firemaking,", ln++)
        drawReward(player, "Balloon Transport System,", ln++)
        drawReward(player, "Origami Balloons", ln)

        rewardXP(player, Skills.CRAFTING, 2000.0)
        rewardXP(player, Skills.FARMING, 3000.0)
        rewardXP(player, Skills.WOODCUTTING, 1500.0)
        rewardXP(player, Skills.FIREMAKING, 4000.0)

        addItemOrDrop(player, Items.BOMBER_JACKET_9944)
        addItemOrDrop(player, Items.BOMBER_CAP_9945)

        // Varbits found by .css
        // Source: https://rune-server.org/threads/balloon-traveling-varbits.704722/#post-5791539
        setVarbit(player, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_PROGRESS_2866, 200, true)
        setVarbit(player, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_ENTRANA_BALLOON_2867, 2, true)
        setVarbit(player, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_TAVERLEY_BALLOON_2868, 2, true)
        // setVarbit(player, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_CASTLE_WARS_BALLOON_2869, 1, true)
        // setVarbit(player, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_GRAND_TREE_BALLOON_2870, 1, true)
        // setVarbit(player, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_CRAFTING_GUILD_BALLOON_2871, 1, true)
        // setVarbit(player, Vars.VARBIT_QUEST_ENLIGHTENED_JOURNEY_VARROCK_BALLOON_2872, 1, true)
    }

    override fun newInstance(`object`: Any?): Quest {
        requirements.add(SkillRequirement(Skills.CRAFTING, 36))
        requirements.add(SkillRequirement(Skills.FARMING, 30))
        requirements.add(SkillRequirement(Skills.FIREMAKING, 20))
        return this
    }
}
