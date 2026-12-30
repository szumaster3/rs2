package content.region.misthalin.lumbridge.quest.sheep_shearer.dialogue

import content.data.Quests
import content.global.plugin.iface.tab.QuestOverviewInterface

import content.region.misthalin.lumbridge.quest.sheep_shearer.SheepShearer
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Items

class FredTheFarmerDialogue(
    val questStage: Int,
) : DialogueFile() {
    companion object {
        const val STAGE_BEGIN_QUEST = 1000
        const val STAGE_PENGUIN_SHEEP_SHEARED = 3000
        const val STAGE_CANT_SPIN_WOOL = 20000
        const val STAGE_CAN_SPIN_WOOL = 20100
        const val STAGE_DELIVER_BALLS_OF_WOOL = 30000
        const val STAGE_FINISH_QUEST = 30301
    }

    override fun handle(
        componentID: Int,
        buttonID: Int,
    ) {
        when (stage) {
            START_DIALOGUE ->
                if (questStage == 10) {
                    if (getAttribute(player!!, SheepShearer.ATTR_IS_PENGUIN_SHEEP_SHEARED, false)) {
                        npc(Chathead.ANGRY, "What are you doing on my land?").also {
                            stage = STAGE_PENGUIN_SHEEP_SHEARED
                        }
                    } else {
                        npc(Chathead.NEUTRAL, "How are you doing getting those balls of wool?").also {
                            stage = STAGE_DELIVER_BALLS_OF_WOOL
                        }
                    }
                } else if (questStage == 90) {
                    npc(Chathead.SAD, "I guess I'd better pay you then.").also { stage = STAGE_FINISH_QUEST }
                } else {
                    npc(
                        Chathead.NEUTRAL,
                        "You're after a quest, you say? Actually I could do with",
                        "a bit of help.",
                    ).also {
                        stage =
                            STAGE_BEGIN_QUEST
                    }
                }
            STAGE_BEGIN_QUEST ->
                npc(
                    Chathead.NEUTRAL,
                    "My sheep are getting mighty woolly. I'd be much",
                    "obliged if you could shear them. And while you're at it",
                    "spin the wool for me too.",
                ).also {
                    stage++
                }
            1001 ->
                npc(
                    Chathead.HAPPY,
                    "Yes, that's it. Bring me 20 balls of wool. And I'm sure",
                    "I could sort out some sort of payment. Of course,",
                    "there's the small matter of The Thing.",
                ).also {
                    stage++
                }
            1002 ->
                options(
                    "Yes okay. I can do that.",
                    "That doesn't sound a very exciting quest.",
                    "What do you mean, The Thing?",
                ).also {
                    stage++
                }
            1003 ->
                when (buttonID) {
                    1 -> player(Chathead.HAPPY, "Yes okay. I can do that.").also { stage = 2000 }
                    2 -> player(Chathead.HALF_GUILTY, "That doesn't sound a very exciting quest.").also { stage = 1100 }
                    3 -> player(Chathead.ASKING, "What do you mean, The Thing?").also { stage = 1200 }
                }
            1100 ->
                npc(Chathead.HALF_GUILTY, "Well what do you expect if you ask a farmer for a", "quest?").also {
                    stage =
                        END_DIALOGUE
                }
            1200 ->
                npc(
                    Chathead.SUSPICIOUS,
                    "Well now, no one has ever seen The Thing.  That's",
                    "why we call it The Thing, 'cos we don't know what it is.",
                ).also {
                    stage++
                }
            1201 ->
                npc(
                    Chathead.SCARED,
                    "Some say it's a black hearted shapeshifter, hungering for",
                    "the souls of hard working decent folk like me.  Others",
                    "say it's just a sheep.",
                ).also {
                    stage++
                }
            1202 ->
                npc(
                    Chathead.ANGRY,
                    "Well I don't have all day to stand around and gossip.",
                    "Are you going to shear my sheep or what!",
                ).also {
                    stage++
                }
            1203 -> options("Yes okay. I can do that.", "Erm I'm a bit worried about this Thing.").also { stage++ }
            1204 ->
                when (buttonID) {
                    1 -> player(Chathead.HAPPY, "Yes okay. I can do that.").also { stage = 2000 }
                    2 -> player(Chathead.HALF_GUILTY, "Erm I'm a bit worried about this Thing.").also { stage = 1300 }
                }
            1300 ->
                npc(
                    Chathead.HALF_GUILTY,
                    "I'm sure it's nothing to worry about. Just because",
                    "my last shearer was seen bolting out of the field",
                    "screaming for his life doesn't mean anything.",
                ).also {
                    stage++
                }
            1301 -> player(Chathead.HALF_GUILTY, "I'm not convinced.").also { stage = END_DIALOGUE }
            2000 -> {
                val accept = {
                    startQuest(player!!, Quests.SHEEP_SHEARER.questName)
                    npc(Chathead.NEUTRAL, "Good! Now one more thing, do you actually know how", "to shear a sheep?")
                    stage = 2001
                }
                if (!QuestOverviewInterface.offer(player!!, Quests.SHEEP_SHEARER.id, accept, {
                        npc(Chathead.NEUTRAL, "Come back if you change your mind.")
                        stage = END_DIALOGUE
                    })) accept()
            }
            2001 -> options("Of course!", "Err. No, I don't know actually.").also { stage++ }
            2002 ->
                when (buttonID) {
                    1 -> player(Chathead.HAPPY, "Of course!").also { stage = 2100 }
                    2 -> player(Chathead.NEUTRAL, "Err. No, I don't know actually.").also { stage = 2200 }
                }
            2100 -> npc(Chathead.NEUTRAL, "And you know how to spin wool into balls?").also { stage++ }
            2101 ->
                options(
                    "I'm something of an expert actually!",
                    "I don't know how to spin wool, sorry.",
                ).also { stage++ }
            2102 ->
                when (buttonID) {
                    1 ->
                        player(Chathead.HAPPY, "I'm something of an expert actually!").also {
                            stage =
                                STAGE_CAN_SPIN_WOOL
                        }
                    2 ->
                        player(Chathead.NEUTRAL, "I don't know how to spin wool, sorry.").also {
                            stage =
                                STAGE_CANT_SPIN_WOOL
                        }
                }
            2200 -> {
                if (inInventory(player!!, Items.SHEARS_1735)) {
                    npc(
                        Chathead.HAPPY,
                        "Well, you're halfway there already! You have a set of",
                        "shears in your inventory. Just use those on a Sheep to",
                        "shear it.",
                    ).also {
                        stage =
                            2300
                    }
                } else {
                    npc(
                        Chathead.NEUTRAL,
                        "Well, first things first, you need a pair of shears, there's",
                        "a pair in the house on the table.",
                    ).also {
                        stage =
                            2400
                    }
                }
            }
            2300 -> player(Chathead.NEUTRAL, "That's all I have to do?").also { stage++ }
            2301 ->
                npc(
                    Chathead.NEUTRAL,
                    "Well once you've collected some wool you'll need to spin",
                    "it into balls.",
                ).also {
                    stage++
                }
            2302 -> npc(Chathead.ASKING, "Do you know how to spin wool?").also { stage++ }
            2303 ->
                options(
                    "I don't know how to spin wool, sorry.",
                    "I'm something of an expert actually!",
                ).also { stage++ }
            2304 ->
                when (buttonID) {
                    1 ->
                        player(Chathead.NEUTRAL, "I don't know how to spin wool, sorry.").also {
                            stage =
                                STAGE_CANT_SPIN_WOOL
                        }
                    2 ->
                        player(Chathead.HAPPY, "I'm something of an expert actually!").also {
                            stage =
                                STAGE_CAN_SPIN_WOOL
                        }
                }
            2400 ->
                npc(
                    Chathead.NEUTRAL,
                    "Or you could buy your own pair from the General",
                    "Store in Lumbridge.",
                ).also { stage++ }
            2401 -> npc(Chathead.NEUTRAL, "To get to Lumbridge travel east on the road outside.").also { stage++ }
            2402 ->
                npc(
                    Chathead.NEUTRAL,
                    "Once you get some shears use them on the sheep in",
                    "my field.",
                ).also { stage++ }
            2403 -> player(Chathead.HAPPY, "Sounds easy!").also { stage++ }
            2404 -> npc(Chathead.LAUGH, "That's what they all say!").also { stage++ }
            2405 ->
                npc(
                    Chathead.NEUTRAL,
                    "Some of the sheep don't like it and will run away from",
                    "you.  Persistence is the key.",
                ).also {
                    stage++
                }
            2406 ->
                npc(
                    Chathead.NEUTRAL,
                    "Once you've collected some wool you can spin it into",
                    "balls.",
                ).also { stage++ }
            2407 -> npc(Chathead.NEUTRAL, "Do you know how to spin wool?").also { stage++ }
            2408 ->
                options(
                    "I don't know how to spin wool, sorry.",
                    "I'm something of an expert actually!",
                ).also { stage++ }
            2409 ->
                when (buttonID) {
                    1 ->
                        player(Chathead.NEUTRAL, "I don't know how to spin wool, sorry.").also {
                            stage = STAGE_CANT_SPIN_WOOL
                        }

                    2 ->
                        player(Chathead.HAPPY, "I'm something of an expert actually!").also {
                            stage =
                                STAGE_CAN_SPIN_WOOL
                        }
                }
            STAGE_PENGUIN_SHEEP_SHEARED -> options("I'm back!", "Fred! Fred! I've seen The Thing!").also { stage++ }
            3001 ->
                when (buttonID) {
                    1 -> player(Chathead.HAPPY, "I'm back!").also { stage = 3100 }
                    2 -> player(Chathead.AMAZED, "Fred! Fred! I've seen The Thing!").also { stage = 3200 }
                }
            3100 ->
                npc(Chathead.NEUTRAL, "How are you doing getting those balls of wool?").also {
                    stage =
                        STAGE_DELIVER_BALLS_OF_WOOL
                }
            3200 -> npc(Chathead.SCARED, "You ... you actually saw it?").also { stage++ }
            3201 ->
                npc(
                    Chathead.SCARED,
                    "Run for the hills! ${player!!.username} grab as many chickens as",
                    "you can!  We have to ...",
                ).also {
                    stage++
                }
            3202 -> player(Chathead.AMAZED, "Fred!").also { stage++ }
            3203 ->
                npc(
                    Chathead.SCARED,
                    "... flee! Oh, woe is me! The shapeshifter is coming!",
                    "We're all ...",
                ).also { stage++ }
            3204 -> player(Chathead.ANGRY, "FRED!").also { stage++ }
            3205 -> npc(Chathead.HALF_CRYING, "... doomed. What!").also { stage++ }
            3206 -> player(Chathead.NEUTRAL, "It's not a shapeshifter or any other kind of monster!").also { stage++ }
            3207 -> npc(Chathead.ASKING, "Well then what is it boy?").also { stage++ }
            3208 ->
                player(
                    Chathead.THINKING,
                    "Well ... it's just two Penguins; Penguins disguised as a",
                    "sheep.",
                ).also { stage++ }
            3209 -> npc(Chathead.THINKING, "...").also { stage++ }
            3210 -> npc(Chathead.AMAZED, "Have you been out in the sun too long?").also { stage = END_DIALOGUE }
            STAGE_CANT_SPIN_WOOL -> npc(Chathead.NEUTRAL, "Don't worry, it's quite simple!").also { stage++ }
            20001 ->
                npc(
                    Chathead.NEUTRAL,
                    "The nearest Spinning Wheel can be found on the first",
                    "floor of Lumbridge Castle.",
                ).also {
                    stage++
                }
            20002 -> npc(Chathead.NEUTRAL, "To get to Lumbridge Castle just follow the road east.").also { stage++ }
            20003 -> player(Chathead.HAPPY, "Thank you!").also { stage = END_DIALOGUE }
            STAGE_CAN_SPIN_WOOL ->
                npc(
                    Chathead.NEUTRAL,
                    "Well you can stop grinning and get to work then.",
                ).also { stage++ }
            20101 -> npc(Chathead.ANGRY, "I'm not paying you by the hour!").also { stage = END_DIALOGUE }
            STAGE_DELIVER_BALLS_OF_WOOL -> {
                if (inInventory(player!!, Items.BALL_OF_WOOL_1759)) {
                    player(Chathead.HAPPY, "I have some.").also { stage = 30100 }
                } else {
                    player(Chathead.ASKING, "How many more do I need to give you?").also { stage = 31000 }
                }
            }
            30100 -> npc(Chathead.NEUTRAL, "Give 'em here then.").also { stage++ }
            30101 -> {
                val ballsOfWoolDelivered = SheepShearer.deliverBallsOfWool(player!!)
                if (SheepShearer.getBallsOfWoolRequired(player!!) == 0) {
                    setQuestStage(player!!, Quests.SHEEP_SHEARER.questName, 90)
                    player(Chathead.HAPPY, "That's the last of them.").also { stage = 30300 }
                } else {
                    sendDialogue(player!!, "You give Fred $ballsOfWoolDelivered balls of wool").also { stage = 30200 }
                }
            }
            30200 -> player(Chathead.NEUTRAL, "That's all I've got so far.").also { stage++ }
            30201 ->
                npc(
                    Chathead.NEUTRAL,
                    "I need ${SheepShearer.getBallsOfWoolRequired(player!!)} more before I can pay you.",
                ).also {
                    stage++
                }
            30202 -> player(Chathead.NEUTRAL, "Ok I'll work on it.").also { stage = END_DIALOGUE }
            30300 -> npc(Chathead.SAD, "I guess I'd better pay you then.").also { stage++ }
            STAGE_FINISH_QUEST -> finishQuest(player!!, Quests.SHEEP_SHEARER.questName).also { stage = END_DIALOGUE }
            31000 ->
                npc(
                    Chathead.NEUTRAL,
                    "You need to collect ${SheepShearer.getBallsOfWoolRequired(player!!)} more balls of wool.",
                ).also {
                    stage++
                }
            31001 -> {
                if (inInventory(player!!, Items.WOOL_1737)) {
                    player(
                        Chathead.NEUTRAL,
                        "Well I've got some wool. I've not managed to make it",
                        "into a ball though.",
                    ).also {
                        stage =
                            31100
                    }
                } else {
                    player(Chathead.HALF_GUILTY, "I haven't got any at the moment.").also { stage = 31200 }
                }
            }
            31100 ->
                npc(
                    Chathead.NEUTRAL,
                    "Well go find a spinning wheel then. You can find one",
                    "on the first floor of Lumbridge Castle, just walk east on",
                    "the road outside my house and you'll find Lumbridge.",
                ).also {
                    stage =
                        END_DIALOGUE
                }
            31200 -> npc(Chathead.HALF_GUILTY, "Ah well at least you haven't been eaten.").also { stage = END_DIALOGUE }
        }
    }
}
