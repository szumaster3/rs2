package content.region.fremennik.pirates_cove.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Lecherous Lee dialogue.
 * @author qmqz
 */
@Initializable
class LecherousLeeDialogue(player: Player? = null) : Dialogue(player) {

    private val conversations = arrayOf(0, 10, 13, 17, 21, 27, 31, 36, 43, 52)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        player(Chathead.FRIENDLY, "Hello.").also { stage = conversations.random() }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(Chathead.FRIENDLY, "So how's life as a pirate?").also { stage++ }
            1 -> npcl(Chathead.LAUGH, "What kind of question is that? How's life as a... I dunno. Whatever it is that you do for a living.").also { stage++ }
            2 -> player(Chathead.FRIENDLY, "I'm a freelance troubleshooter.").also { stage++ }
            3 -> npc(Chathead.FRIENDLY, "What does that entail then?").also { stage++ }
            4 -> playerl(Chathead.FRIENDLY, "Mostly killing things for money and delivering items around the planet for people.").also { stage++ }
            5 -> player(Chathead.FRIENDLY, "I collect stuff.").also { stage++ }
            6 -> npc(Chathead.FRIENDLY, "So how's that life?").also { stage++ }
            7 -> player(Chathead.FRIENDLY, "Can't complain, can't complain...").also { stage++ }
            8 -> npc(Chathead.FRIENDLY, "Well, there you go.").also { stage = END_DIALOGUE }
            10 -> player(Chathead.FRIENDLY, "Aren't you a little short for a pirate?").also { stage++ }
            11 -> npcl(Chathead.LAUGH, "My mother was a gnome. Apparently it was a very painful birth.").also { stage++ }
            12 -> player(Chathead.FRIENDLY, "More info than I wanted, thanks!").also { stage = END_DIALOGUE }
            13 -> npcl(Chathead.FRIENDLY, "Sorry, can't stop, the Captain will have my guts for garters if he catches me slacking off talking to the stowaway.").also { stage++ }
            14 -> player(Chathead.FRIENDLY, "I'm not a stowaway! I was invited aboard!").also { stage++ }
            15 -> npcl(Chathead.FRIENDLY, "Yeah, whatever guy, it doesn't really matter who you are I'll get in trouble!").also { stage = END_DIALOGUE }
            17 -> playerl(Chathead.FRIENDLY, "You know, I've always wondered what life as a pirate actually entails.").also { stage++ }
            18 -> npcl(Chathead.LAUGH, "Well, at the moment it mostly involves being asked random questions by a stowaway.").also { stage++ }
            19 -> playerl(Chathead.FRIENDLY, "I'm not a stowaway! I was invited aboard! By Lokar! Ask him!").also { stage++ }
            20 -> npcl(Chathead.FRIENDLY, "Hey, whatever pal. Just make sure the captain doesn't catch you, pirates don't like stowaways much.").also { stage = END_DIALOGUE }
            21 -> npcl(Chathead.LAUGH, "Ah, good day to you sirrah! Your face is unfamiliar, did you perhaps join us aboard the ship at Lunar Isle?").also { stage++ }
            22 -> playerl(Chathead.FRIENDLY, "No, Lokar offered me a lift in Rellekka actually.").also { stage++ }
            23 -> npcl(Chathead.FRIENDLY, "Oh, really? You don't look like a Fremennik to me!").also { stage++ }
            24 -> playerl(Chathead.FRIENDLY, "Well... I kind of am, and I kind of aren't. It's a long story.").also { stage++ }
            25 -> npcl(Chathead.FRIENDLY, "Sorry I don't have time to hear it then! See you around young fremennik-who-is-not-really-a- fremennik!").also { stage++ }
            26 -> playerl(Chathead.FRIENDLY, "'Bye.").also { stage = END_DIALOGUE }
            27 -> player(Chathead.FRIENDLY, "Brrrr! Its cold up here!").also { stage++ }
            28 -> npcl(Chathead.LAUGH, "You think this is cold? Up by Acheron it gets so cold that when you talk you see the words freeze in the air in front of you!").also { stage++ }
            29 -> player(Chathead.FRIENDLY, "REALLY?").also { stage++ }
            30 -> npcl(Chathead.FRIENDLY, "Nah, not really. I was exaggerating for humourous effect. It is very very cold though!").also { stage = END_DIALOGUE }
            31 -> npc(Chathead.LAUGH, "Hello to you too.").also { stage++ }
            32 -> playerl(Chathead.FRIENDLY, "Yar! We be pirates, yar! Avast, ye scurvy land-lubbing lychee!").also { stage++ }
            33 -> npcl(Chathead.FRIENDLY, "Please don't talk like that, it is extremely irritating.").also { stage++ }
            34 -> npcl(Chathead.FRIENDLY, "Also, please don't call me a lychee, whatever that may be.").also { stage++ }
            35 -> player(Chathead.FRIENDLY, "Oh. Okay. Sorry.").also { stage = END_DIALOGUE }
            36 -> npc(Chathead.LAUGH, "ARGH!", "SOUND THE ALARM!", "STOWAWAY ON BOARD!", "STOWAWAY ON BOARD!").also { stage++ }
            37 -> player(Chathead.FRIENDLY, "No! I'm not a stowaway! Honest! I was invited here!").also { stage++ }
            38 -> npc(Chathead.FRIENDLY, "Oh, sorry, my mistake then.").also { stage++ }
            39 -> npcl(Chathead.FRIENDLY, "You must admit you do look a lot like a stowaway though.").also { stage++ }
            40 -> player(Chathead.FRIENDLY, "Why, what do they usually look like?").also { stage++ }
            41 -> npc(Chathead.FRIENDLY, "Erm... I've never actually met one...").also { stage++ }
            42 -> player(Chathead.FRIENDLY, "Okay then...").also { stage = END_DIALOGUE }
            43 -> npc(Chathead.LAUGH, "Hello.").also { stage++ }
            44 -> player(Chathead.FRIENDLY, "So... You're a pirate, huh?").also { stage++ }
            45 -> npcl(Chathead.FRIENDLY, "It's what it says on my pay-packet at the end of the month.").also { stage++ }
            46 -> player(Chathead.FRIENDLY, "How's that working out for you?").also { stage++ }
            47 -> npcl(Chathead.FRIENDLY, "Pretty good so far. All the grog and loot that we can plunder, plus full medical including dental.").also { stage++ }
            48 -> player(Chathead.FRIENDLY, "You mean you have insurance?").also { stage++ }
            49 -> npcl(Chathead.FRIENDLY, "Not as such. If any of us get sick we kidnap a doctor and don't let him go until we're better.").also { stage++ }
            50 -> npcl(Chathead.FRIENDLY, "You'd be surprised what an incentive for expert health care that is.").also { stage++ }
            51 -> player(Chathead.FRIENDLY, "I can imagine.").also { stage = END_DIALOGUE }
            52 -> npc(Chathead.LAUGH, "Hello there. So what brings you aboard the Lady Zay?").also { stage++ }
            53 -> playerl(Chathead.FRIENDLY, "Well, I was planning on visiting the Moon Clan, but I have to say your ship is very impressive.").also { stage++ }
            54 -> npcl(Chathead.FRIENDLY, "Aye, she's a beauty alright! The Lady Zay has been my home for many hard months, through storm and sun, and she always gets us to here we were headed!").also { stage++ }
            55 -> playerl(Chathead.FRIENDLY, "Yes, she's certainly one of the finest boats I've seen on my travels!").also { stage++ }
            56 -> npc(Chathead.FRIENDLY, "That she is lad, that she is.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = LecherousLeeDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.LECHEROUS_LEE_4556)
}
