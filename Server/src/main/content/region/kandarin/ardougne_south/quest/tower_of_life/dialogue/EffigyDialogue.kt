package content.region.kandarin.ardougne_south.quest.tower_of_life.dialogue

import content.data.Quests

import content.data.GameAttributes
import core.api.getAttribute
import core.api.getQuestStage
import core.api.setQuestStage
import core.api.setVarbit
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs
import shared.consts.Vars

/**
 * Represents the Effigy dialogue.
 */
@Initializable
class EffigyDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        if (player!!.questRepository.getQuest(Quests.TOWER_OF_LIFE.questName) == null) {
            end()
            return true
        }
        when (getQuestStage(player!!, Quests.TOWER_OF_LIFE.questName)) {
            0 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Hi. Interesting building you have here.").also { stage++ }
                1  -> playerl(Chathead.FRIENDLY, "What's it for?").also { stage++ }
                2  -> npcl(Chathead.FRIENDLY, "You like it? It's simply fabulous, isn't it? A real marvel of modern design made just for my fellow alchemists and I!").also { stage++ }
                3  -> playerl(Chathead.FRIENDLY, "I see some builders over there. So I assume it's not yet finished.").also { stage++ }
                4  -> npcl(Chathead.FRIENDLY, "What a keen eye this " + (if (player.isMale) "LAD" else "LASS") + " has! But imagine this: a gargantuan cylinder of expert design, incorporating an inventive inner spiral walkway to multiple planes of wondrous inhabitance!").also { stage++ }
                5  -> playerl(Chathead.FRIENDLY, "So, it's a tower.").also { stage++ }
                6  -> npcl(Chathead.FRIENDLY, "Oh, no, no, no, no.").also { stage++ }
                7  -> npcl(Chathead.FRIENDLY, "It's going to have a use that will change this world!").also { stage++ }
                8  -> npcl(Chathead.FRIENDLY, "Or at least it would if we could ever get it finished.").also { stage++ }
                9  -> npcl(Chathead.FRIENDLY, "See those builders?").also { stage++ }
                10 -> playerl(Chathead.FRIENDLY, "They don't seem to be building much.").also { stage++ }
                11 -> npcl(Chathead.FRIENDLY, "Exactly").also { stage++ }
                12 -> npcl(Chathead.FRIENDLY, "They've gone on strike for some petty reason about the tower being too weird. I really can't understand those men.").also { stage++ }
                13 -> playerl(Chathead.FRIENDLY, "Shame.").also { stage++ }
                14 -> npcl(Chathead.FRIENDLY, "Hey! Maybe you could talk to them?").also { stage++ }
                15 -> npcl(Chathead.FRIENDLY, "You look like a sturdy " + (if (player.isMale) "LAD" else "LASS") + ".").also { stage++ }
                16 -> npcl(Chathead.FRIENDLY, "Maybe you could finish the work?").also { stage++ }
                17 -> playerl(Chathead.FRIENDLY, "Me?").also { stage++ }
                18 -> npcl(Chathead.FRIENDLY, "Come on! This is the chance of a lifetime!").also { stage++ }
                19 -> options("Sure, why not.", "Sorry, feeling a bit ill today.").also { stage++ }
                20 -> when (buttonID) {
                    1 -> playerl(Chathead.FRIENDLY, "Sure, why not.").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "Sorry, feeling a bit ill today.").also { stage = END_DIALOGUE }
                }
                21 -> npcl(Chathead.FRIENDLY, "That's fantastic! Oh, I'm so pleased.").also { stage++ }
                22 -> playerl(Chathead.FRIENDLY, "Calm down. I'm not making any promises.").also { stage++ }
                23 -> npcl(Chathead.FRIENDLY, "Oh, I have a good feeling about this.").also { stage++ }
                24 -> npcl(Chathead.FRIENDLY, "Right").also { stage++ }
                25 -> npcl(Chathead.FRIENDLY, "Go have a word with Bonafido the head builder. See if you can't get him off his backside to do some work. Oh, and I'm Effigy by the way.").also { stage++ }
                26 -> playerl(Chathead.FRIENDLY, "Nice to meet you Effigy, I'm ${player.username}. Hold on and I'll see what I can do!").also { stage++ }
                27 -> {
                    end()
                    setQuestStage(player, Quests.TOWER_OF_LIFE.questName, 1)
                    setVarbit(player, Vars.VARBIT_TOWER_OF_LIFE_PROGRESS_3337, 2, true)
                }
            }

            3 -> if (getAttribute(player, GameAttributes.TOL_TOWER_ACCESS, 0) == 1) {
                when (stage) {
                    START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Guess what!").also { stage++ }
                    1 -> npcl(Chathead.FRIENDLY, "What?").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "I'm a fully-fledged builder!").also { stage++ }
                    3 -> npcl(Chathead.FRIENDLY, "Marvelous! So you can bring this tower to life!").also { stage++ }
                    4 -> playerl(Chathead.FRIENDLY, "I'm not sure about that, but I'll take a look and see what I can do.").also { stage++ }
                    5 -> npcl(Chathead.FRIENDLY, "Oh, what a wondrous person you are!").also { stage = END_DIALOGUE }
                }
            }

            4 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "I've fixed all the machinery.").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Hurrah! Splendiferous!").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Now listen, what does it all do? Why are you-").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Years of devoted work; it's complete!").also { stage++ }
                4 -> npcl(Chathead.FRIENDLY, "Hey, guys! It's finished!").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "At last! Our work is complete!").also { stage++ }
                6 -> npcl(Chathead.FRIENDLY, "I can almost taste the riches!").also { stage++ }
                7 -> npcl(Chathead.FRIENDLY, "To the top of the tower, fellow alchemists!").also { stage++ }
                8 -> playerl(Chathead.FRIENDLY, "Wait! What about-").also { stage = END_DIALOGUE }
            }

            6 -> if (getAttribute(player, GameAttributes.TOL_CUTSCENE, false)) {
                when (stage) {
                    START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Effigy!").also { stage++ }
                    1  -> npcl(Chathead.FRIENDLY, "I know, I know. This is a truly dangerous creation, of all proportions.").also { stage++ }
                    2  -> playerl(Chathead.FRIENDLY, "I hope you learn from this.").also { stage++ }
                    3  -> npcl(Chathead.FRIENDLY, "I will, I will. Next time we'll use a stronger cage.").also { stage++ }
                    4  -> playerl(Chathead.FRIENDLY, "What?!").also { stage++ }
                    5  -> npcl(Chathead.FRIENDLY, "A bad joke.").also { stage++ }
                    6  -> playerl(Chathead.FRIENDLY, "I'll just ignore that.").also { stage++ }
                    7  -> playerl(Chathead.FRIENDLY, "So, what about that Homunculus up there? You can't just leave it.").also { stage++ }
                    8  -> npcl(Chathead.FRIENDLY, "Maybe you could go have a talk with it?").also { stage++ }
                    9  -> playerl(Chathead.FRIENDLY, "Why me? You created it!").also { stage++ }
                    10 -> npcl(Chathead.FRIENDLY, "Pleeeaaase.").also { stage++ }
                    11 -> playerl(Chathead.FRIENDLY, "No.").also { stage++ }
                    12 -> npcl(Chathead.FRIENDLY, "Pretty please with a cherry on top?").also { stage++ }
                    13 -> playerl(Chathead.FRIENDLY, "No way!").also { stage++ }
                    14 -> npcl(Chathead.FRIENDLY, "I'll make sure you're compensated. You won't be forgotten for this!").also { stage++ }
                    15 -> playerl(Chathead.FRIENDLY, "Why do I get the feeling I'm doomed to go face that creature on my own?").also { stage++ }
                    16 -> npcl(Chathead.FRIENDLY, "Good! I knew you would help us!").also { stage++ }
                    17 -> playerl(Chathead.FRIENDLY, "Oh well. My mum did always tell me that experience teaches fools.").also { stage = END_DIALOGUE }
                }
            }

            8 -> when (stage) {
                START_DIALOGUE -> playerl(Chathead.FRIENDLY, "Effigy, I need a word with you.").also { stage++ }
                1  -> npcl(Chathead.FRIENDLY, "You've killed it?").also { stage++ }
                2  -> playerl(Chathead.FRIENDLY, "Not quite...").also { stage++ }
                3  -> npcl(Chathead.FRIENDLY, "Boo.").also { stage++ }
                4  -> npcl(Chathead.FRIENDLY, "On no, look!").also { stage++ }
                5  -> npcl(Chathead.FRIENDLY, "Arrghhh! Have mercy!").also { stage++ }
                6  -> npcl(Chathead.FRIENDLY, "You set it free. Oh, please don't hurt me!").also { stage++ }
                7  -> npcl(Chathead.FRIENDLY, "Hahaha.").also { stage++ }
                8  -> npcl(Chathead.FRIENDLY, "Me not hurt. Now tell. What you plans? What you do with me?").also { stage++ }
                9  -> npcl(Chathead.FRIENDLY, "Please, we just wanted to experiment. We wanted to create life. There's a dungeon under the tower. Long ago, we found a strange source of energy that we believe was left behind by the great Guthix. He used to").also { stage++ }
                10 -> npcl(Chathead.FRIENDLY, "create life with such ease. We realised we should be able to use this powerful substance, but we needed to bring together our magic along with the logical construction of the builders. It seemed through our experiments that").also { stage++ }
                11 -> npcl(Chathead.FRIENDLY, "even magic needs a certain level of rules and laws to work.").also { stage++ }
                12 -> npcl(Chathead.FRIENDLY, "Bad play with. Naughty men. Go! Go, never return!").also { stage++ }
                13 -> npcl(Chathead.FRIENDLY, "Right away, right away!").also { stage++ }
                14 -> npcl(Chathead.FRIENDLY, "Go look dungeon, ${player.username}. Please meet there.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.EFFIGY_5578)
}
