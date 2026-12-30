package content.global.activity.evil_tree

import content.data.skill.SkillingTool
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.tools.END_DIALOGUE
import core.game.world.GameWorld
import shared.consts.Items
import shared.consts.NPCs

internal class EvilTreeDialogue : DialogueFile() {
    private val tree get() = (npc as? EvilTreeLeprechaunNPC)?.event
    private val phase get() = tree?.stage ?: if (npc?.id == NPCs.EVILTREE_LEPRECHAUN_418) 6 else 5
    private val address get() = if (player!!.isMale) "lad" else "lass"

    private fun say(text: String, next: Int = MENU) {
        npcl(Chathead.FRIENDLY, text)
        stage = next
    }

    private fun reply(text: String, next: Int) {
        playerl(Chathead.FRIENDLY, text)
        stage = next
    }

    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            0 -> say(when (phase) {
                6 -> "Blimey! You gone an' done it!"
                5 -> "Ain't you noticed the tree yet? Cut it down!"
                else -> "'Ello, 'ello, legs."
            })
            MENU -> menu(p)
            2 -> reply("Goodbye.", 3)
            3 -> say("See ya'!", END_DIALOGUE)
            4 -> say(EvilTreeRewards.sell(p))
            5 -> {
                val speaker = npc?.id ?: NPCs.EVILTREE_LEPRECHAUN_418
                end()
                EvilTreeRewards.claim(p, speaker = speaker)
            }

            // Who are you?
            10 -> say("Me? Oo's askin'? I ain't nobody but a leprechaun, innit.", 11)
            11 -> reply("You sound a bit different from other leprechauns...", 12)
            12 -> say("That's bein' on account a' the fact I was raised by imps, innit. Luvverly chaps, imps. Right geezers.", 13)
            13 -> if (phase < 5) say("Anyways, if ya gimme a 'and, $address, I can return a favour.", 14)
                else say("Anyways, I came across this 'ere root on me wanderin', so I got you geezers wif long legs to 'elp me out.", 16)
            14 -> say("I come across this wild root on me wanderin', so I reckoned I'd stick about and get you geezers wif long legs to help nurture it.", 15)
            15 -> say("The wee thing's growin' fast, but ya'd speed up the process if ya gave it some encouragement.")
            16 -> if (phase == 6) say("Turns out, I gots a wee bit a'bovver, though, on account of it has gnashin' teef and thrashin' roots!", 18)
                else say("Now look what I gots on me 'ands. Please, $address!", 17)
            17 -> say("If ya gimme a hand, I can return a favour.")
            18 -> say("So I gots you lot to 'elp me out by choppin' and burnin' the arboreal nightmare down!")

            // Strange sapling
            20 -> say("That? That's...thats a...it's a rare...uh...innit.", 21)
            21 -> reply("You don't know what it is do you?", 22)
            22 -> say("No, not rightly...", 23)
            23 -> say("But all a' Mother Gielinor's creations is worth looking after. Giz us a hand and encourage the wee thing, won't ya? It's growin' fast!")
            24 -> say("That's easy, just interact with it, like ya would any Farming crop. That'll 'elp it to grow big and strong. Ya might even get yaself some Farming experience.", 25)
            25 -> reply("How long does it take to nurture it?", 26)
            26 -> {
                val minutes = tree?.growth?.minutesUntilMature(GameWorld.ticks) ?: 0
                val intro = "Not long at all. My experienced eye reckons e'll be fully grown in about"
                if (minutes == 0) say("$intro...", 27)
                else {
                    val time = if (minutes == 1) "1 minute" else "$minutes minutes"
                    say("$intro $time. A' course, if you get some mates to help, the wee thing'll grow faster.")
                }
            }
            27 -> say("Crickey! What's that!", END_DIALOGUE)
            28 -> say("There's 'uge rewards tendin' nature, 'elping weak things become strong. Ya might learn about Farming by helping this wee sapling grow into a tree.")

            // The tree and its remains
            30 -> say("That there is an evil tree, innit. The cunnin' geezer starts off lookin' like an innocent sapling.", 33)
            31 -> say("That? That's an 'Evil Tree', matey.", 32)
            32 -> say("It's a cunnin' geezer, and starts out lookin' like an innocent sapling.", 33)
            33 -> say("Later on, though, ooh! It grows into a frightenin' beast, all lashin' roots and 'Look at me nasty teef!'", 34)
            34 -> say("Some of 'em, I heard from a mate of a mate, are easier to kill than others.", if (phase == 6) END_DIALOGUE else MENU)
            35 -> say("That's the funny thing. They seem to appear every coupla' hours all around the world. Strange, innit? The spirit trees know where they are; ask them if you're keen to help.", END_DIALOGUE)

            // How can I help?
            40 -> say("You can't get near the tree while those roots are thrashin' about, so you'll have to cut them with a hatchet. Once they're gone, you can attack the tree itself.", 41)
            41 -> say("'Cos it's a tree, it don't like hatchets or fire. Use any kindling you gets off the roots to set fires at the base of the tree.", 42)
            42 -> say("The fires will keep burning and doing damage to the tree while you whack it with a hatchet.", 43)
            43 -> say("Do ya need more information?", 44)
            44 -> showTopics(
                Topic("Yes", 45, true), Topic("No", 46, true),
                Topic("Can I borrow some tools?", 70), Topic("Why should I help you?", 50),
            )
            45 -> reply("Yes, I'd like some more information.", 48)
            46 -> reply("No, thanks.", 47)
            47 -> say("Suit yaself, $address.")
            48 -> showTopics(
                Topic("How do I cut the tree?", 60),
                Topic("How do I light fires on the tree?", 62),
                Topic("How do I deal with the roots?", 64),
                Topic("How do I know how much damage I'm doing to the tree?", 66),
                Topic("How long will this take?", 69),
                title = "What do you want to know more about?",
            )
            50 -> say("There's loads of loot in it for ya. Killing one of them will get ya logs, of course.", 51)
            51 -> say("But that ain't all! You might get seeds or nests, Treasure Trail clues, and maybe a few other surprises.", 52)
            52 -> say("Also, any logs ya get I'll teleport straight to ya bank. Honest, guv.", 53)
            53 -> say("I can also make you less likely to fell some trees while you're chopping them, but this'll only work on trees you haven't grown yourself.", 54)
            54 -> say("Do ya need more information?", 48)

            60 -> say("Ya can only cut the tree when the roots are gone and if ya have a hatchet. The better the hatchet, the faster ya cut the tree.", 61)
            61 -> say("Do ya want a hatchet? I reckon I gots one in me loot-bag somewhere...", 75)
            62 -> say("Ya can only burn the tree when the roots are gone. When they've been cut back, use the kindling from the roots on the tree. You got to have a tinderbox to light the fires.", 63)
            63 -> say("Do ya need a tinderbox?", 76)
            64 -> say("Ya have to cut them down to get to the tree. A hatchet or machete should do the trick. The more people cutting them, the faster they'll come down.", 65)
            65 -> say("Ya can get kindling from them, which ya want to keep to light fires on the tree.", 61)
            66 -> say("If ya 'inspect' the tree, ya can find out how much damage you've done, as well as a few other bits of useful info.", 67)
            67 -> say("Ya should also see bark fly off as you cut it, and the fires will flare up when they do damage. Ya should see the tree look weaker the more damage you do.", 68)
            68 -> say("I'll let ya know how ya doin' as often as I can.")
            69 -> {
                val hp = tree?.hp ?: 10000
                val estimate = when {
                    phase == 6 -> return say("Blimey! You gone an' done it!")
                    hp <= 2500 -> "It's gettin' weak. I don't reckon it can last more than ten minutes."
                    hp <= 5000 -> "It's gettin' weaker. I reckon it'll take less than twenty minutes."
                    else -> "It's still big. I reckon it could be around for half an hour."
                }
                say("$estimate If you get some mates to help, we can kill it faster!")
            }

            // Borrowing tools
            70 -> say("I reckon I can spare 'em for ya.", 71)
            71 -> showTopics(
                Topic("Hatchet", 72, true), Topic("Tinderbox", 73, true),
                Topic("Both", 74, true), Topic("Nothing", MENU, true),
                IfTopic("Sell kindling or claim rewards.", 82, hasKindling(p) || EvilTreeRewards.hasPending(p), true),
            )
            72, 74 -> offer(p, hatchet = true, both = stage == 74)
            73, 77 -> offer(p, hatchet = false, both = stage == 77)
            75, 76 -> showTopics(Topic("Yes", if (stage == 75) 72 else 73, true), Topic("No", 46, true))
            78, 79, 80 -> {
                val axe = stage != 80
                val item = if (axe) Items.BRONZE_HATCHET_1351 else Items.TINDERBOX_590
                val name = if (axe) "bronze hatchet" else "tinderbox"
                if (hasTool(p, axe)) {
                    offer(p, axe, stage == 79)
                } else if (freeSlots(p) == 0 || !addItem(p, item)) {
                    say("Make room in your pack for the tools, then ask me again.")
                } else {
                    sendItemDialogue(p, item, "He hands you a $name.")
                    stage = if (stage == 79) 77 else MENU
                }
            }
            82 -> showTopics(
                Topic("Sell all my kindling for 25 coins each.", 4, true),
                Topic("Claim an evil tree reward.", 5, true),
                Topic("Never mind.", MENU, true),
            )
            else -> end()
        }
    }

    private fun menu(p: Player) {
        val who = Topic("Who are you?", 10)
        val bye = Topic("Goodbye", 2, true)
        when (phase) {
            6 -> showTopics(
                who, Topic("What's that thing nearby?", 31),
                Topic("Will there be another Evil Tree?", 35, true),
                IfTopic("Claim an evil tree reward.", 5, EvilTreeRewards.hasPending(p), true),
                IfTopic("Sell all my kindling for 25 coins each.", 4, hasKindling(p), true),
            )
            5 -> showTopics(
                who, Topic("What is that thing?", 30), Topic("How can I help?", 40),
                Topic("Can I borrow some tools?", 70), bye,
            )
            else -> showTopics(
                who, Topic("What's that thing growing nearby?", 20),
                Topic("How do I nurture it?", 24), Topic("Why should I help?", 28), bye,
            )
        }
    }

    private fun hasKindling(p: Player) = inInventory(p, Items.EVIL_TREE_KINDLING_14666)

    private fun hasTool(p: Player, hatchet: Boolean) = if (hatchet) {
        SkillingTool.getAxe(p) != null || inEquipmentOrInventory(p, Items.SACRED_CLAY_HATCHET_14108)
    } else inInventory(p, Items.TINDERBOX_590)

    private fun offer(p: Player, hatchet: Boolean, both: Boolean) {
        val next = if (hatchet && both) 77 else MENU
        when {
            hasTool(p, hatchet) -> {
                val intro = if (!hatchet && both) "And it" else "It"
                val tool = if (hatchet) "hatchet" else "tinderbox"
                say("$intro looks like ya've already got a $tool!", next)
            }
            freeSlots(p) == 0 -> say("Make room in your pack for the tools, then ask me again.")
            hatchet -> say("Here ya go, $address. Mind ya fingers!", if (both) 79 else 78)
            else -> {
                val intro = if (both) "Ya also" else "Ya"
                say("$intro need a tinderbox? Here ya go, $address. Don't burn yaself!", 80)
            }
        }
    }

    private companion object {
        const val MENU = 1
    }
}
