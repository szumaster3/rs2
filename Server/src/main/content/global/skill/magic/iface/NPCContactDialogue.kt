package content.global.skill.magic.iface

import content.data.Quests
import content.region.kandarin.yanille.dialogue.BertDialogue
import content.region.kandarin.yanille.quest.hand_in_the_sand.TheHandintheSand.Companion.getStoreFile
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.GameWorld
import core.game.world.update.flag.context.Graphics
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Vars

/**
 * Represents the NPC Contact conversations with independent state for each cast.
 * @author szu
 */
internal class NPCContactDialogue(private val contact: Contact) : DialogueFile() {

    enum class Contact(val npcId: Int, val variants: Int = 1) {
        BLURBERRY(NPCs.BLURBERRY_848),
        CAMEL(NPCs.AL_THE_CAMEL_2809),
        CAPTAIN_CAIN(NPCs.BARBASSAULT_BARBARIAN_CAPTAIN_5030),
        BERT(NPCs.HANDSAND_BERT_3108, 2),
        CYRISUS(NPCs.LUC2_CYRISUS_MELEE_8279, 6),
        DRUNKEN_DWARF(NPCs.MACRO_DWARF_956),
        EVIL_BOB(NPCs.MACRO_EVIL_BOB_OUTSIDE_2478),
        EVIL_DAVE(NPCs.AGRITH_DAVE_SIGIL_2909),
        FATHER_URHNEY(NPCs.FATHER_URHNEY_458),
        GENERAL_WARTFACE(NPCs.NPC_100_GENERAL_WARTFACE_3391),
        GYPSY_ARIS(NPCs.GYPSY_ARIS_882),
        HANS(NPCs.HANS_0),
        HOMUNCULUS(NPCs.HOMUNCULUS_5581),
        KGP_AGENT(NPCs.PENG_KGP_5441, 2),
        LUMBRIDGE_COW(NPCs.FAIRY_COW_3309),
        LUMBRIDGE_GUIDE(NPCs.LUMBRIDGE_GUIDE_2244),
        LUMBRIDGE_SHEEP(NPCs.CASTLEWARS_SHEEP_1529),
        MAN(NPCs.MAN_1),
        MY_ARM(NPCs.MYARM_4947),
        OSMAN(NPCs.OSMAN_924),
        PARTY_PETE(NPCs.PARTYROOM_PETE_659),
        ROMEO(NPCs.ROMEO_639),
        WISE_OLD_MAN(NPCs.WISE_OLD_MAN_2253);
    }

    private val variant = if (contact.variants == 1) 0 else (0 until contact.variants).random()

    override fun handle(componentID: Int, buttonID: Int) {
        when (contact) {
            Contact.BLURBERRY -> blurberry()
            Contact.CAMEL -> camel()
            Contact.CAPTAIN_CAIN -> captainCain()
            Contact.BERT -> bert()
            Contact.CYRISUS -> cyrisus()
            Contact.DRUNKEN_DWARF -> drunkenDwarf()
            Contact.EVIL_BOB -> evilBob()
            Contact.EVIL_DAVE -> evilDave()
            Contact.FATHER_URHNEY -> fatherUrhney()
            Contact.GENERAL_WARTFACE -> generalWartface()
            Contact.GYPSY_ARIS -> gypsyAris()
            Contact.HANS -> hans()
            Contact.HOMUNCULUS -> homunculus()
            Contact.KGP_AGENT -> kgpAgent()
            Contact.LUMBRIDGE_COW -> lumbridgeCow()
            Contact.LUMBRIDGE_GUIDE -> lumbridgeGuide()
            Contact.LUMBRIDGE_SHEEP -> lumbridgeSheep()
            Contact.MAN -> man()
            Contact.MY_ARM -> myArm()
            Contact.OSMAN -> osman()
            Contact.PARTY_PETE -> partyPete()
            Contact.ROMEO -> romeo()
            Contact.WISE_OLD_MAN -> wiseOldMan()
        }
    }

    private fun blurberry() {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING, "Hello?").also { stage++ }
            1 -> npcl(Chathead.OLD_NORMAL, "Blurberry here! Can I help?").also { stage++ }
            2 -> player(Chathead.FRIENDLY, "He He. Yes you can. I'm looking for", "a Gnome. Gnome Mates.").also { stage++ }
            3 -> npcl(Chathead.OLD_NORMAL, "Okay, I'll ask. Everybody shush! Is there a Gnome Mates here? Did anyone come in with Gnome Mates?").also { stage++ }
            4 -> sendDialogue(player!!, "You hear laughter in the background.").also { stage++ }
            5 -> npcl(Chathead.OLD_NORMAL, "Ooooh, who is this? I'll get you!").also { stage++ }
            6 -> player(Chathead.LAUGH, "Hahaha.").also { stage = END_DIALOGUE }
        }
    }

    private fun camel() {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Hi there!").also { stage++ }
            1 -> npcl(Chathead.CHILD_NORMAL, "Why, helloooo!").also { stage++ }
            2 -> player(Chathead.HALF_ASKING, "A camel?").also { stage++ }
            3 -> npcl(Chathead.CHILD_NORMAL, "Well this is grand darling. How nice it is to make your acquaintance!").also { stage++ }
            4 -> player(Chathead.FRIENDLY, "Thank you. Nice to meet you too.").also { stage++ }
            5 -> player(Chathead.HALF_THINKING, "Wait a minute. How am I talking to you without", "a Camulet?").also { stage++ }
            6 -> npcl(Chathead.CHILD_NORMAL, "My dear, I'm a camel, how should I know?").also { stage++ }
            7 -> player(Chathead.THINKING, "Hmmm. I suppose this spell must tap directly into", "your mind. So, there's no need for language to get", "in the way.").also { stage++ }
            8 -> npcl(Chathead.CHILD_NORMAL, "I think I am somewhat confused.").also { stage++ }
            9 -> npcl(Chathead.CHILD_NORMAL, "May one ask how you contacted me?").also { stage++ }
            10 -> player(Chathead.NEUTRAL, "I'm just using one of the Lunar spells.").also { stage++ }
            11 -> npcl(Chathead.CHILD_NORMAL, "Oh my, oh my. These youngsters today and their new-fangled gadgets!").also { stage = END_DIALOGUE }
        }
    }

    private fun captainCain() {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING, "Who's that?").also { stage++ }
            1 -> npcl(Chathead.ASKING, "What? Such insolence! How dare you speak like that, you poor excuse for goblin-dribble!").also { stage++ }
            2 -> player(Chathead.HALF_ASKING, "What?").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "Drop and give me twenty!").also { stage++ }
            4 -> player("Okay, okay. I'm doing them now.").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "...").also { stage++ }
            6 -> npcl(Chathead.FRIENDLY, "Liar!").also { stage++ }
            7 -> player("Wait a minute, I don't have to put up with this. You", "do twenty!").also { stage++ }
            8 -> npcl(Chathead.FRIENDLY, "Why I oughtta!").also { stage++ }
            9 -> player("Erm, yeah. Bye!").also { stage = END_DIALOGUE }
        }
    }

    private fun bert() {
        when (variant) {
            0 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hi there, Bert.").also { stage++ }
                1 -> npcl(Chathead.HALF_ASKING, "Huh? What tha' doin' in marn 'ed?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "This is the voice of your conscience. Hand all your money to Player! Wooo wooo!").also { stage++ }
                3 -> npcl(Chathead.HALF_ASKING, "Be away wit' ya!").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Just kidding, I'm using magic to talk to you. I'm totally 'armless.").also { stage++ }
                5 -> if (inBorders(player!!, getRegionBorders(10032))) {
                    npcl(Chathead.HALF_ASKING, "Oh ar. Hey, then why ya standon' so close? Speak in person please!").also { stage = END_DIALOGUE }
                } else {
                    end()
                }
            }

            1 -> when (stage) {
                0  -> npcl(Chathead.HALF_ASKING, "Oh ar. So wha' do thee want?").also { stage++ }
                1  -> playerl(Chathead.FRIENDLY, "Could you hand some sand into my bank?").also { stage++ }
                2 -> if (getStoreFile()[player!!.username.lowercase()]?.asBoolean == true) {
                    npcl(Chathead.HALF_ASKING, "I be a wee bi' busy to 'elp wit' yon sand, come back tomorra.").also { stage++ }
                } else {
                    npcl(Chathead.HALF_ASKING, "Ah, keep yer 'air on, I'll leg I' to tha bank wit' some sand fer ya.").also { stage = 4 }
                }
                3 -> playerl(Chathead.FRIENDLY, "Okay, Bert, I'll come back for my sand a bit later on.").also { stage = END_DIALOGUE }
                4 -> {
                    end()
                    if (getVarbit(player!!, Vars.VARBIT_QUEST_THE_HAND_IN_THE_SAND_PROGRESS_1527) >= 160 && getStoreFile()[player!!.username.lowercase()]?.asBoolean != true) {
                        if (player!!.bank.hasSpaceFor(Item(Items.BUCKET_OF_SAND_1783, 84))) {
                            BertDialogue.rewardSand(player!!, 84)
                        } else {
                            sendMessage(player!!, "You do not have enough bank space for the sand.")
                        }
                    }
                    stage = END_DIALOGUE
                }
            }
        }
    }

    private fun cyrisus() {
        when (variant) {
            0 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hi, Cyrisus. I'm contacting you using magic.").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "I'm quite familiar with it. Can I help with something?").also { stage = END_DIALOGUE }
            }

            1 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Oh, hi.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "What adventure are you now on?").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Well, I just dispatched TzTok-Jad. Pretty tough! I'm now on my way to the desert. I'm going to see if I can hunt down this Kalphite Queen everyone's been telling me about.").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "I should warn you, you'll need a team to take that beast on.").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "I've already thought of that. I've arranged for a couple of the slayer masters to join me.").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "Wow! I wish I could witness that!").also { stage = END_DIALOGUE }
            }

            2 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello again!").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "That's funny, I was just talking about you.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "You were?").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Yes, I've been arranging various leaders of ${GameWorld.settings?.name} to discuss some political issues. It seems you've certainly been around a bit!").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "I suppose I have. What issues are you suppose to discuss in this meeting? Who will be there?").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "Sorry, that's top secret information.").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "That's fine, I understand.").also { stage = END_DIALOGUE }
            }

            3 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hi there, where are you now?").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "I am in the clan wars free for all arena: the one with the pretty red portal. I'm meeting lots of interesting people.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Oh? That's a funny place to meet people.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Well, I thought that too, but this guy told me to bring all my most valuable items and follow him in there to meet his friends").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Um, Cyrisus, aren't you afraid that they might kill you so that you lose all your stuff?").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "Oh yes, they did try that. So I killed all of them instead. But it was very nice to meet them anyway.").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "I guess you're fine.").also { stage = END_DIALOGUE }
            }

            4 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hey. How's it going?").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Summoning, summoning and more summoning!").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Really? Nice one. SO what's your choice of a pet at the moment?").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Dragon!").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "No way! I'm so jealous.").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "It's certainly taken a lot of hard work, but it's very much worthwhile!").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "I'll bet!").also { stage = END_DIALOGUE }
            }

            5 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello mate. What are you up to now?").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Erm, I'm a bit busy at the moment.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Oooh, I bet you're travelling the seas. Or maybe you're visiting world leaders?").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "Well, I'm trying to fight TzTok-Jad at the moment.").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "He must be really tough!").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "Yes, he's got a combat level of 702.").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "Enjoy!").also { stage++ }
                7 -> npcl(Chathead.FRIENDLY, "Thanks. Arghhhh, death to you, foul beast!").also { stage = END_DIALOGUE }
            }
        }
    }

    private fun drunkenDwarf() {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "Howdy.").also { stage++ }
            1 -> npcl(Chathead.OLD_DRUNK_LEFT, "Waaahaaay! It's ${player!!.username}! *hic* Maate!").also { stage++ }
            2 -> player(Chathead.HALF_ASKING,"How's things?").also { stage++ }
            3 -> npcl(Chathead.OLD_DRUNK_LEFT, "I tink oiv drunk a bit toooo much.").also { stage++ }
            4 -> player(Chathead.FRIENDLY, "So, same as always.").also { stage++ }
            5 -> npcl(Chathead.OLD_DRUNK_LEFT, "Wont a kebab?").also { stage++ }
            6 -> player(Chathead.FRIENDLY, "Uh, no, I'm good thanks.").also { stage++ }
            7 -> npcl(Chathead.OLD_DRUNK_LEFT, "Well, oym goona pass owt now. Have one on me!").also { stage++ }
            8 -> player(Chathead.NEUTRAL, "Oh, okay.").also { stage++ }
            9 -> npcl(Chathead.OLD_DRUNK_LEFT, ".....*").also { stage++ }
            10 -> player(Chathead.THINKING, "Erm, bye.").also { stage = END_DIALOGUE }
        }
    }

    private fun evilBob() {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING, "Hello?").also { stage++ }
            1 -> npcl(Chathead.CHILD_NORMAL, "Hello.").also { stage++ }
            2 -> player(Chathead.HAPPY, "Ah, Bob! I've been meaning to ask you some questions").also { stage++ }
            3 -> npcl(Chathead.CHILD_NORMAL, "Okay, but be quick.").also { stage++ }
            4 -> player(Chathead.HALF_ASKING, "Well, where did you come from? Why do you wander", "around ${GameWorld.settings!!.name}? I've heard lots of rumours", "about your past!").also { stage++ }
            5 -> npcl(Chathead.CHILD_NORMAL, "It's simple really...").also { stage++ }
            6 -> npcl(Chathead.CHILD_NORMAL, "cough* *cough*.").also { stage++ }
            7 -> player(Chathead.AFRAID, "Are you okay?").also { stage++ }
            8 -> npcl(Chathead.CHILD_NORMAL, "cough* I'm *cough* just...").also { stage++ }
            9 -> player(Chathead.AFRAID, "Bob?").also { stage++ }
            10 -> player(Chathead.EXTREMELY_SHOCKED, "Bob! Don't die! Noooooo!").also { stage++ }
            11 -> npcl(Chathead.CHILD_NORMAL, "...").also { stage++ }
            12 -> npcl(Chathead.CHILD_NORMAL, "Sorry, I had a hairball.").also { stage++ }
            13 -> player(Chathead.DISGUSTED, "Euw! That's nasty.").also { stage++ }
            14 -> npcl(Chathead.CHILD_NORMAL, "Hey, it's normal. I'm off now!").also { stage++ }
            15 -> player(Chathead.AFRAID, "Bob?").also { stage++ }
            16 -> player(Chathead.SAD, "Oh no, Bob, please don't go.").also { stage++ }
            17 -> npcl(Chathead.CHILD_NORMAL, "Good bye.").also { stage = END_DIALOGUE }
        }
    }

    private fun evilDave() {
        when (stage) {
            0 -> player(Chathead.FRIENDLY,"Hallo!").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Whoa! A voice in my head! What do you want?").also { stage++ }
            2 -> player(Chathead.FRIENDLY,"I am your evil master!").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "You're using dark magic to contact me! That is SO evil! What is thy bidding, O Master?").also { stage++ }
            4 -> player(Chathead.FRIENDLY,"Build me an army worthy of Zamorak!").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "Yes, O master! As soon as I get this summoning thing to work").also { stage++ }
            6 -> npcl(Chathead.EVIL_LAUGH, "my army of evil").also { stage++ }
            7 -> npc(Chathead.EVIL_LAUGH, "UNDEAD CHAOS ZOMBIE DEMON ASSASSINS", "OF DARKNESS will overrun the world!", " *Mwuhahahahaaa!").also { stage = END_DIALOGUE }
        }
    }

    private fun fatherUrhney() {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING, "Hello?").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "At last! The voice of Saradomin! My years of meditation have paid off!").also { stage++ }
            2 -> player(Chathead.STRUGGLE, "Um...").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "O mighty Saradomin! What is your message to me?").also { stage++ }
            4 -> player(Chathead.ANNOYED,"Stop sitting around in a house in a swamp", "and go and do something useful!").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "Oh, thank you Saradomin! I will meditate on what this message means!").also { stage = END_DIALOGUE }
        }
    }

    private fun generalWartface() {
        when (stage) {
            0 -> player(Chathead.FRIENDLY,"Hello!").also { stage++ }
            1 -> npcl(Chathead.CHILD_NORMAL, "What you want Bentnoze?").also { stage++ }
            2 -> npcl(Chathead.CHILD_NORMAL, "....").also { stage++ }
            3 -> npcl(Chathead.CHILD_NORMAL, "Then who did say something? Who that?").also { stage++ }
            4 -> player(Chathead.FRIENDLY,"It's ${player!!.username}! I'm talking to you", "by magic!").also { stage++ }
            5 -> npcl(Chathead.CHILD_NORMAL, "Hello, ${player!!.username}!").also { stage++ }
            6 -> npcl(Chathead.CHILD_NORMAL, "...").also { stage++ }
            7 -> npcl(Chathead.CHILD_NORMAL, "Bentnoze, " + (if (player!!.isMale) "he" else "she") + " is here! I hear " + (if (player!!.isMale) "him" else "her") + " in head!").also { stage++ }
            8 -> npcl(Chathead.CHILD_NORMAL, "Me not crazy, Bentnose! " + (if (player!!.isMale) "he" else "she") + "talk to me by magic!").also { stage++ }
            9 -> npcl(Chathead.CHILD_NORMAL, "...").also { stage++ }
            10 -> npcl(Chathead.CHILD_NORMAL, "You shut up Bentnoze! You stupid! You just jealous ${player!!.username} talk to me not you!").also { stage++ }
            11 -> npcl(Chathead.CHILD_NORMAL, "......").also { stage++ }
            12 -> npcl(Chathead.CHILD_NORMAL, "Shut up Bentnoze! You stupid!").also { stage++ }
            13 -> npcl(Chathead.CHILD_NORMAL, ".....").also { stage++ }
            14 -> npcl(Chathead.CHILD_NORMAL, "SHUT UP!").also { stage = END_DIALOGUE }
        }
    }

    private fun gypsyAris() {
        when (stage) {
            0 -> player(Chathead.FRIENDLY,"Hello.").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Because I can tell the future.").also { stage++ }
            2 -> player(Chathead.HALF_ASKING, "Um?").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "That is the answer to your next question.").also { stage++ }
            4 -> player(Chathead.HALF_ASKING, "But how did you know what I would ask?").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "Because I can tell the future.").also { stage++ }
            6 -> player(Chathead.NEUTRAL, "Ah, that's very clever.").also { stage++ }
            7 -> npcl(Chathead.FRIENDLY, "Thanks. Oh and be careful in the Wilderness. Tonight is not your night.").also { stage++ }
            8 -> player(Chathead.FRIENDLY, "Cheers!").also { stage = END_DIALOGUE }
        }
    }

    private fun hans() {
        when (stage) {
            0 -> player("Hiya.").also { stage++ }
            1 -> npcl(Chathead.STRUGGLE, "Oooh! Who are you?").also { stage++ }
            2 -> player(Chathead.JOLLY, "I'm a brave knight! I am coming to kill anyone", "in the vicinity of Lumbridge Castle!").also { stage++ }
            3 -> npcl(Chathead.PANICKED, "Aaaaargh! Run away, run away!").also { stage++ }
            4 -> player(Chathead.LAUGH, "Hehe. Fool!").also { stage = END_DIALOGUE }
        }
    }

    private fun homunculus() {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING, "Hello?").also { stage++ }
            1 -> npcl(Chathead.CHILD_NORMAL, "It's ${player!!.username}. How are you?").also { stage++ }
            2 -> player(Chathead.HALF_ASKING, "Fine, thanks. How about you?").also { stage++ }
            3 -> npcl(Chathead.CHILD_NORMAL, "Alchemists return the other day. Me turn them into animals.").also { stage++ }
            4 -> player(Chathead.HALF_ASKING, "No! Really?").also { stage++ }
            5 -> npcl(Chathead.CHILD_NORMAL, "Yeah, me made a uniman and a chickalchemist!").also { stage++ }
            6 -> player(Chathead.FRIENDLY, "Nice work!").also { stage = END_DIALOGUE }
        }
    }

    private fun kgpAgent() {
        when (variant) {
            0 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Anyone there?").also { stage++ }
                1 -> npcl(Chathead.CHILD_NORMAL, "INTRUDER! Red alert! Batten down the hatches! DIVE, DIVE, DIVE!").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Err, maybe I'll call back later.").also { stage = END_DIALOGUE }
            }

            1 -> when (stage) {
                0 -> player("Hello.").also { stage++ }
                1 -> npcl(Chathead.CHILD_NORMAL, "The fish cannot ride the gravy train.").also { stage++ }
                2 -> player("Sorry?").also { stage++ }
                3 -> npcl(Chathead.CHILD_NORMAL, "The cyclops cannot see his inner walrus?").also { stage++ }
                4 -> player("Is this code?").also { stage++ }
                5 -> npcl(Chathead.CHILD_NORMAL, "Waddle into a sunset of flaking mackerel?").also { stage++ }
                6 -> player("I'm going now.").also { stage++ }
                7 -> npcl(Chathead.CHILD_NORMAL, "The sardine is leaving the tin?").also { stage = END_DIALOGUE }
            }
        }
    }

    private fun lumbridgeCow() {
        when (stage) {
            0 -> player(Chathead.ASKING,"Hello?").also { stage++ }
            1 -> npcl(Chathead.OLD_DEFAULT, "Moooooo.").also { stage++ }
            2 -> player("Hey, I know you can talk!").also { stage++ }
            3 -> npcl(Chathead.OLD_DEFAULT, "Moooo.").also { stage++ }
            4 -> player(Chathead.ANNOYED, "Stop ignoring me!").also { stage++ }
            5 -> npcl(Chathead.OLD_DEFAULT, "Look, mate. Leave me alone!").also { stage++ }
            6 -> playerl(Chathead.FRIENDLY, "You talked! You talked!").also { stage++ }
            7 -> npcl(Chathead.OLD_DEFAULT, "Moooo.").also { stage++ }
            8 -> player(Chathead.THINKING, "I think I'll have some beef tonight.").also { stage = END_DIALOGUE }
        }
    }

    private fun lumbridgeGuide() {
        when (stage) {
            0 -> player("Hello!").also { stage++ }
            1 -> npcl(Chathead.HALF_ASKING, "What, who's that?").also { stage++ }
            2 -> player(Chathead.NEUTRAL, "Hehe... ahem...").also { stage++ }
            3 -> player(Chathead.FRIENDLY, "This is the voice of your conscience! You've", "been a very naughty boy haven't you?").also { stage++ }
            4 -> npcl(Chathead.THINKING, "What? No I haven't!").also { stage++ }
            5 -> player(Chathead.NEUTRAL,"You know what I'm talking about! Don't lie!").also { stage++ }
            6 -> npcl(Chathead.GUILTY, "Okay, okay! I'm sorry, I'll never do it again!").also { stage++ }
            7 -> player(Chathead.NEUTRAL,"If you do it again, you'll be in deep", "trouble.").also { stage = END_DIALOGUE }
        }
    }

    private fun lumbridgeSheep() {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING, "Hello?").also { stage++ }
            1 -> npcl(Chathead.OLD_DEFAULT, "Baaaa.").also { stage++ }
            2 -> player(Chathead.STRUGGLE,"Huh? Okay.").also { stage++ }
            3 -> player(Chathead.HALF_ASKING, "Baa, baaa. BAA!").also { stage++ }
            4 -> npcl(Chathead.OLD_DEFAULT, "Baaa?").also { stage = END_DIALOGUE }
        }
    }

    private fun man() {
        when (stage) {
            0 -> player(Chathead.NEUTRAL,"Hello.").also { stage++ }
            1 -> npcl(Chathead.ANGRY, "Excuse me!").also { stage++ }
            2 -> player(Chathead.THINKING, "Oh sorry, what did I do?").also { stage++ }
            3 -> npcl(Chathead.ANGRY_WITH_SMILE, "Can't you see I'm on the toilet?").also { stage++ }
            4 -> player(Chathead.HALF_THINKING,"Wait a minute... a toilet?").also { stage++ }
            5 -> npcl(Chathead.ANNOYED, "Yeah. A toilet.").also { stage++ }
            6 -> player("Riiiight. Oh, man, you didn't wipe your hands?").also { stage++ }
            7 -> npcl(Chathead.ANNOYED, "Get over it.").also { stage = END_DIALOGUE }
        }
    }

    private fun myArm() {
        when (stage) {
            0 -> player("Hi there.").also { stage++ }
            1 -> {
                if (!isQuestComplete(player!!, Quests.MY_ARMS_BIG_ADVENTURE.questName)) {
                    npcl(Chathead.CHILD_FRIENDLY, "Is dat you, ${player!!.username}? My Arm can hear you but you not here.").also { stage++ }
                } else {
                    npcl(Chathead.CHILD_THINKING, "Voice in my head?").also { stage = 3 }
                }
            }
            2 -> player("I'm using magic to talk to you.", "How's the goutweed?").also { stage = END_DIALOGUE }
            3 -> player("Huh?").also { stage++ }
            4 -> npcl(Chathead.CHILD_SUSPICIOUS, "Go away voice, leave My Arm.").also { stage++ }
            5 -> player("Now that's the most weird conversation I've", "had in a long time.").also { stage = END_DIALOGUE }
        }
    }

    private fun osman() {
        when (stage) {
            0 -> player("Hello.").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Reveal yourself!").also { stage++ }
            2 -> player("Ha, call yourself a spymaster! You", "can't see me!").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "Ahh, I'm hallucinating! Must cut back on sq'irks!").also { stage = END_DIALOGUE }
        }
    }

    private fun partyPete() {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING,"Hello?").also { stage++ }
            1 -> npcl(Chathead.HAPPY, "Yo! Party, party, party!").also { stage++ }
            2 -> player(Chathead.HALF_ASKING,"Um, Party Pete?").also { stage++ }
            3 -> npcl(Chathead.HAPPY, "Yeah! Party's the name, and partying is the game! Actually it's a full-time profession. You can't stop the party.").also { stage++ }
            4 -> player(Chathead.HALF_ASKING,"Party Pete. Do you ever want to just", "relax?").also { stage++ }
            5 -> npcl(Chathead.HAPPY, "Relax, don't do it! Yeah! Party mania! Yeah!").also { stage++ }
            6 -> player(Chathead.NEUTRAL,"Bye, Party.").also { stage++ }
            7 -> npcl(Chathead.HAPPY, "You may leave the party, but the party never leaves you! Party!").also { stage = END_DIALOGUE }
        }
    }

    private fun romeo() {
        when (stage) {
            0 -> player(Chathead.HALF_ASKING,"Hello?").also { stage++ }
            1 -> npcl(Chathead.FRIENDLY, "Oh, hello. You sound lovely.").also { stage++ }
            2 -> player(Chathead.HALF_ASKING,"Sorry?").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "You sound lovely. You have a beautiful...twang to your voice.").also { stage++ }
            4 -> player(Chathead.HALF_ASKING,"Twang? It's Romeo, isn't it?").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "May I compare thee to some pineapple chunks?").also { stage++ }
            6 -> player(Chathead.NEUTRAL,"No, Romeo. Goodbye.").also { stage = END_DIALOGUE }
        }
    }

    private fun wiseOldMan() {
        when (stage) {
            0 -> {
                player("Hello!")
                visualize(player!!, -1, Graphics(shared.consts.Graphics.WAVE_IMPACT_2_157, 50))
                stage++
            }

            1 -> player(Chathead.SCARED, "Ow!").also { stage++ }
            2 -> npcl(Chathead.GUILTY, "Keep your foreign magicks out of my head!").also { stage = END_DIALOGUE }
        }
    }

    companion object {
        private val allContacts = Contact.values()

        /**
         * Selects an eligible conversation before creating its dialogue instance.
         */
        fun randomContact(player: Player): Contact {
            var contact: Contact
            do {
                contact = allContacts.random()
            } while (contact == Contact.BERT && getVarbit(player, Vars.VARBIT_QUEST_THE_HAND_IN_THE_SAND_PROGRESS_1527) < 160)
            return contact
        }

        fun open(player: Player, contact: Contact) {
            openDialogue(player, NPCContactDialogue(contact), NPC(contact.npcId))
        }
    }
}
