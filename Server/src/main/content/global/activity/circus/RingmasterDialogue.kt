package content.global.activity.circus

import core.api.getAttribute
import core.api.setAttribute
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.dialogue.Topic
import core.game.node.entity.player.Player

/**
 * Represents the Ringmaster Balthazar Beauregard dialogue.
 */
class RingmasterDialogue(private val rewards: Boolean = false) : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            0 -> when {
                rewards -> go(100)
                getAttribute(p, INTRODUCED, false) -> go(10)
                else -> npcl(Chathead.FRIENDLY, "Ah, a new face. Could you be our new performer?").also { stage = 1 }
            }
            1 -> options("Yes, I am.", "Err, no. I was just having a look around.").also { stage = 2 }
            2 -> when (buttonID) {
                1 -> {
                    setAttribute(p, INTRODUCED, true); go(3)
                }
                2 -> go(7)
            }
            3 -> npc(Chathead.FRIENDLY, "WONDERFUL! Wonderful.", "But you're human? Well, beggars can't be choosers.").also { stage = 4 }
            4 -> playerl(Chathead.FRIENDLY, "What's wrong with-").also { stage = 5 }
            5 -> npcl(Chathead.FRIENDLY, "Now, we have several acts that need a performer. What act would you like to perform in?").also { stage = 6 }
            6 -> showTopics(
                Topic("Agility", 30, false),
                Topic("Magic", 34, false),
                Topic("Ranged", 35, false)
            )
            7  -> npcl(Chathead.FRIENDLY, "Ah, very well. I suppose not all are meant for the spotlight.").also { stage = 99 }
            10 -> npcl(Chathead.FRIENDLY, "Ah, my little performer. What can I do for you?").also { stage = 11 }
            11 -> showTopics(
                Topic("The performances", 20, true),
                Topic("Improving my performance", 40, true),
                Topic("The rewards", 46, true),
                Topic("The circus", 70, true),
                Topic("Never mind.", 98, true)
            )
            20 -> showTopics(
                Topic("What performances have I done?", 22, false),
                Topic("Agility.", 30, false),
                Topic("Magic.", 34, false),
                Topic("Ranged.", 35, false)
            )
            30  -> npcl(Chathead.FRIENDLY, "Ah, this is a truly fearsome act! You must walk the tightrope and perform daring feats of agility. Flips, twirls, juggling chinchompas; it is truly only for the brave.").also { stage = 31 }
            31  -> playerl(Chathead.FRIENDLY, "Chinchompas? Juggling?").also { stage = 32 }
            32  -> npcl(Chathead.FRIENDLY, "We shall provide you with a costume; simply go to the changing tent by the ladder. You will change there and be taken to the platform. You can either get started straight away, or speak to").also { stage = 200 }
            200 -> npcl(Chathead.FRIENDLY, "the assistant on the platform at the top of the ladder who will explain the details to you.").also { stage = 37 }
            34  -> npcl(Chathead.FRIENDLY, "Ah, an ancient practice, ideal for the spotlight. Dazzle the audience with your displays of impossible feats. You won't need any runes. Speak to the fairy in the wizard's outfit and she'll").also { stage = 201 }
            201 -> npcl(Chathead.FRIENDLY, "explain the details to you, or if you feel you're already ready you can just get stuck in!").also { stage = 37 }
            35  -> npcl(Chathead.FRIENDLY, "A perfect place to put your shooting ability to the test. You must successfully hit 10 targets from a distance of your choice. Don't kill your assistant, though, as fairies are expensive to").also { stage = 202 }
            202 -> npcl(Chathead.FRIENDLY, "import. We shall provide you with equipment, so there is no cost to you. Either speak to the fairy in the green outfit near the bullseye to get more information, or get started straight").also { stage = 203 }
            203 -> npcl(Chathead.FRIENDLY, "away.").also { stage = 37 }
            37  -> showTopics(
                Topic("What's in it for me?", 46, false),
                Topic("How do I leave the circus?", 80, true)
            )
            40  -> npcl(Chathead.FRIENDLY, "Ah, there is so much that goes into being a true virtuoso! The audience is key to any great performance. You must listen to what they want and appease them. They love seeing their requests").also { stage = 204 }
            204 -> npcl(Chathead.FRIENDLY, "performed. They also hate repetition, so don't keep doing the same safe move. Be dangerous! Try more difficult moves and who knows, you might succeed. Everything you can do here is rated by").also { stage = 205 }
            205 -> npcl(Chathead.FRIENDLY, "difficulty in relation to your skill levels, but they're only recommended levels. You're welcome to attempt anything you like, you're just more likely to succeed if you have the relevant").also { stage = 206 }
            206 -> npcl(Chathead.FRIENDLY, "skill level.").also { stage = 41 }
            41  -> playerl(Chathead.FRIENDLY, "What if I can't do more difficult moves? I can't help repeating!").also { stage = 42 }
            42  -> npcl(Chathead.FRIENDLY, "Then perform an emote in between moves! That will make the audience happy; however, don't repeat them. Our audiences are very fickle and HATE repetition. Also, we only give you a point bonus").also { stage = 207 }
            207 -> npcl(Chathead.FRIENDLY, "for the first 10 that you perform.").also { stage = 43 }
            43  -> playerl(Chathead.FRIENDLY, "Isn't there an easier way to improve my performance? The audience can be so demanding.").also { stage = 44 }
            44  -> npcl(Chathead.FRIENDLY, "Certainly. Wear crazy costumes - the crazier the better! I will not tell you which clothes to wear, as it is to the taste of the performer, but do experiment. See what works best for you.").also { stage = 208 }
            208 -> npcl(Chathead.FRIENDLY, "For safety reasons, you can only wear the costume we provide for the Agility performance. Also, keep an eye on where the ticket vendor moves to, and who populates our audience. Different").also { stage = 209 }
            209 -> npcl(Chathead.FRIENDLY, "locations have different preferences, and that will give you a bonus.").also { stage = 45 }
            45  -> playerl(Chathead.FRIENDLY, "Thanks for the advice!").also { stage = 90 }
            46  -> showTopics(
                Topic("I want to retrieve a costume.", 95, false),
                Topic("I want to know more about the rewards.", 52, true),
                Topic("Never mind.", 98, true),
            )
            52  -> playerl(Chathead.FRIENDLY, "Not that performing isn't great in itself, but what do I get for doing it? You can't expect me to work for free.").also { stage = 53 }
            53  -> npcl(Chathead.FRIENDLY, "What happened to the days when the thrill of performing was enough? Of course I reward my performers, but I work on a performance-related pay method. The better you do, the better I reward").also { stage = 210 }
            210 -> npcl(Chathead.FRIENDLY, "you. Your performance itself is a reward, because you gain more experience than you normally would in the skill you perform in. At the end of your performance, I review how well you did and").also { stage = 211 }
            211 -> npcl(Chathead.FRIENDLY, "I will reward you with extra experience and a part of a costume.").also { stage = 54 }
            54  -> playerl(Chathead.FRIENDLY, "What costume?").also { stage = 55 }
            55  -> npcl(Chathead.FRIENDLY, "Not just one, but several! For those that simply...put in the minimum effort, I reward them with peasant costume pieces and the occasional giant hand. For those that increasingly put in").also { stage = 212 }
            212 -> npcl(Chathead.FRIENDLY, "effort, they get performance costumes. I give out pieces for an acrobat costume, a clown costume and, for those that are truly amazing (like myself), I give out a ringmaster costume!").also { stage = 56 }
            56  -> playerl(Chathead.FRIENDLY, "That's not too bad, I suppose. I hope mine fits better than yours does.").also { stage = 57 }
            57  -> npcl(Chathead.FRIENDLY, "I'd like to see you find a tailor who can make size 115 trousers!").also { stage = 90 }
            70  -> playerl(Chathead.FRIENDLY, "Tell me about the circus. It's a little odd.").also { stage = 71 }
            71  -> npcl(Chathead.FRIENDLY, "It's a circus. It's *supposed* to be odd. What would you like to know?").also { stage = 72 }
            72 -> showTopics(
                Topic("Why are there so few people here?", 74, true),
                Topic("Where are we?", 76, false),
                Topic("How do I leave the circus?", 80, true),
            )
            74  -> playerl(Chathead.FRIENDLY, "Why is there hardly any one here? And why am I your only performer?").also { stage = 75 }
            75  -> npcl(Chathead.FRIENDLY, "We are but a new business, and haven't attracted many customers yet. That is why there are so few people in the stands. But with a performer as good as you, we hope to attract more customers and more performers.").also { stage = 11 }
            76  -> npcl(Chathead.FRIENDLY, "Ah, we exist within the ticket vendor. We fold space in on itself to fit in something smaller than the space we take up. It's all very complex, but the fairies tell me it's quite easy.").also { stage = 77 }
            77  -> playerl(Chathead.FRIENDLY, "So, I'm currently folded in space? Is it going to hurt to unfold?").also { stage = 78 }
            78  -> npcl(Chathead.FRIENDLY, "No, of course not. It's no different to teleporting normally.").also { stage = 90 }
            80  -> playerl(Chathead.FRIENDLY, "How do I leave the circus? All of the exits are roped off.").also { stage = 81 }
            81  -> npcl(Chathead.FRIENDLY, "Silly little performer, you were given a golden ticket when you entered Balthazar Beauregard's Big Top Bonanza, yes?").also { stage = 82 }
            82  -> playerl(Chathead.FRIENDLY, "Yes, I did.").also { stage = 83 }
            83  -> npcl(Chathead.FRIENDLY, "Well, read it! It says you just need to tear it to leave the circus. Tear the ticket and 'POOF', you are gone. Simple as that.").also { stage = 84 }
            84  -> playerl(Chathead.FRIENDLY, "Thanks.").also { stage = 99 }
            90  -> npcl(Chathead.FRIENDLY, "Would you like to know about anything else?").also { stage = 11 }
            98  -> playerl(Chathead.FRIENDLY, "Never mind.").also { stage = 99 }
            100 -> npcl(Chathead.FRIENDLY, "Ah, little performer. Have you lost one of your rewards?").also { stage = 101 }
            101 -> showTopics(
                Topic("Yes", 103, false),
                Topic("No", 104, true)
            )
            103 -> npcl(Chathead.FRIENDLY, "Very well, let's get you some replacements.").also { stage = 95 }
            104 -> playerl(Chathead.FRIENDLY, "No.").also { stage = 99 }
            22  -> npcl(Chathead.FRIENDLY, performanceStatus(p)).also { stage = 90 }
            95  -> {
                end()
                CircusActivityPlugin.showRewards(p)
            }
            99 -> end()
        }
    }

    private fun go(next: Int) {
        stage = next
        handle(0, 0)
    }

    private fun performanceStatus(player: Player): String {
        val acts = listOf(CircusActivityPlugin.Act.AGILITY, CircusActivityPlugin.Act.MAGIC, CircusActivityPlugin.Act.RANGED)
        val completed = acts.filter { CircusActivityPlugin.hasPerformed(player, it) }
        val names = completed.map { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } }
        return when (names.size) {
            0 -> "You have not done any performances this week."
            1 -> "You have done your ${names.first()} performance."
            acts.size -> "You have done all your performances for this week. What dedication you have."
            else -> "You have done your ${names.joinToString(" and ")} performances."
        }
    }

    private companion object {
        const val INTRODUCED = "/save:circus:ringmaster-introduced"
    }
}
