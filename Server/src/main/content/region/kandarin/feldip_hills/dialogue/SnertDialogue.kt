package content.region.kandarin.feldip_hills.dialogue

import content.data.Quests

import core.api.hasRequirement
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.NPCs

/**
 * Represents the Snert dialogue.
 */
@Initializable
class SnertDialogue(player: Player? = null) : Dialogue(player) {

    private var rand = 0

    override fun open(vararg args: Any?): Boolean {
        rand = RandomFunction.random(0, 9)
        npc = args[0] as NPC
        npcl(Chathead.CHILD_FRIENDLY, "Hi, human.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        if (hasRequirement(player, Quests.AS_A_FIRST_RESORT.questName)) {
            when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hi, ogre.").also { stage++ }
                1 -> options("How are you today?", "Can you tell me about this copper-coloured pool?").also { stage++ }
                2 -> when (buttonId) {
                    1 -> playerl(Chathead.HALF_ASKING, "How are you today, little ogre?").also { stage++ }
                    2 -> playerl(Chathead.HALF_ASKING, "Can you tell me about this copper-coloured pool?").also { stage = 7 }
                }
                3 -> npcl(Chathead.CHILD_NORMAL, "Me like pie!").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Doesn't everyone?").also { stage++ }
                5 -> npcl(Chathead.CHILD_NORMAL, "Pie! Pie! Pie! Pie! Pie!").also { stage++ }
                6 -> playerl(Chathead.FRIENDLY, "Yes, dear, pie.").also { stage = END_DIALOGUE }
                7 -> npcl(Chathead.CHILD_NORMAL, "Yeah, it red!").also { stage++ }
                8 -> playerl(Chathead.FRIENDLY, "Yes, I can see that.").also { stage++ }
                9 -> npcl(Chathead.CHILD_NORMAL, "Then why you ask, silly human?").also { stage++ }
                10 -> playerl(Chathead.FRIENDLY, "Well, it's hard to explain. I just sense a strange energy coming from this pool. Do you know anything about it?").also { stage++ }
                11 -> npcl(Chathead.CHILD_NORMAL, "Oh, well, it called de 'Bandos pool' round here. It s'pposed to be special-special. It hard to explain to human creature like you. Maybe you need talk to auntie Seegud. She explain good about these things").also { stage++ }
                12 -> end()
            }
        } else {
            when (rand) {
                0 -> when (stage) {
                    0 -> playerl(Chathead.HALF_ASKING, "Hi, ogre! How are you today, little ogre?").also { stage++ }
                    1 -> npcl(Chathead.CHILD_NORMAL, "Can I have some shiny pretties, human?").also { stage++ }
                    2 -> playerl(Chathead.HALF_ASKING, "What makes you think I'd give my shiny pretties to you?").also { stage++ }
                    3 -> npcl(Chathead.CHILD_NORMAL, "That skinny lady at de bank say visitors bring lots of shiny pretties with them when they come visit Oo'glog. Me want my share!").also { stage++ }
                    4 -> playerl(Chathead.HALF_ASKING, "Ah, you see, I've given your share to that skinny lady at the bank; you'll have to ask her for it yourself. Make sure you ask really loudly and growl at her every time she uses a word you don't understand, okay?").also { stage++ }
                    5 -> npcl(Chathead.CHILD_NORMAL, "Yay! Thanks human. I'm gonna get my shiny pretties, even if I have to growl all afternoon.").also { stage++ }
                    6 -> end()
                }

                1 -> when (stage) {
                    0 -> playerl(Chathead.HALF_ASKING, "Hi, ogre! How are you today, little ogre?").also { stage++ }
                    1 -> npcl(Chathead.CHILD_NORMAL, "Fine, please and thank you very much, madam sir!").also { stage++ }
                    2 -> playerl(Chathead.HALF_ASKING, "You're very...polite.").also { stage++ }
                    3 -> npcl(Chathead.CHILD_NORMAL, "Me know! Me practising! Balnea say I can have job in Customer Rations when I grow up if me polite enough.").also { stage++ }
                    4 -> playerl(Chathead.HALF_ASKING, "Don't you mean 'Customer Relations'?").also { stage++ }
                    5 -> npcl(Chathead.CHILD_NORMAL, "Blechh! Dat not sound near as tasty as 'Customer Rations'. Me not sure me want de job after all.").also { stage++ }
                    6 -> end()
                }

                2 -> when (stage) {
                    0 -> playerl(Chathead.HALF_ASKING, "Hi, ogre! How are you today, little ogre?").also { stage++ }
                    1 -> npcl(Chathead.CHILD_NORMAL, "Hey, human. What did you bring me?").also { stage++ }
                    2 -> playerl(Chathead.HALF_ASKING, "Hmm, let me think carefully about this. Oh, yes, I remember, now! Absolutely nothing.").also { stage++ }
                    3 -> npcl(Chathead.CHILD_NORMAL, "Aw, shucks.").also { stage++ }
                    4 -> end()
                }

                3 -> when (stage) {
                    0 -> playerl(Chathead.HALF_ASKING, "Hi, ogre! How are you today, little ogre?").also { stage++ }
                    1 -> npcl(Chathead.CHILD_NORMAL, "How does it feel to be so puny wee small, human?").also { stage++ }
                    2 -> playerl(Chathead.HALF_ASKING, "Oh, I dunno. How does it feel to be so incredibly dense?").also { stage++ }
                    3 -> npcl(Chathead.CHILD_NORMAL, "Uhh...what dat s'pposed to mean?").also { stage++ }
                    4 -> playerl(Chathead.HALF_ASKING, "Never mind.").also { stage++ }
                    5 -> end()
                }

                4 -> when (stage) {
                    0 -> playerl(Chathead.HALF_ASKING, "Hi, ogre! How are you today, little ogre?").also { stage++ }
                    1 -> npcl(Chathead.CHILD_NORMAL, "Me like pie!").also { stage++ }
                    2 -> playerl(Chathead.HALF_ASKING, "Doesn't everyone?").also { stage++ }
                    3 -> npcl(Chathead.CHILD_NORMAL, "Pie! Pie! Pie! Pie! Pie!").also { stage++ }
                    4 -> playerl(Chathead.HALF_ASKING, "Yes, dear, pie.").also { stage++ }
                    5 -> end()
                }

                5 -> when (stage) {
                    0 -> playerl(Chathead.HALF_ASKING, "Hi, ogre! How are you today, little ogre?").also { stage++ }
                    1 -> npcl(Chathead.CHILD_NORMAL, "Me wanna go visit Fycie 'n Bugs!").also { stage++ }
                    2 -> playerl(Chathead.HALF_ASKING, "Yes, they're both delightful individuals.").also { stage++ }
                    3 -> npcl(Chathead.CHILD_NORMAL, "Will you take me to see dem, human?").also { stage++ }
                    4 -> playerl(Chathead.HALF_ASKING, "Didn't your mother ever teach you not to talk to strangers?").also { stage++ }
                    5 -> end()
                }

                6 -> when (stage) {
                    0 -> playerl(Chathead.HALF_ASKING, "Hi, ogre! How are you today, little ogre?").also { stage++ }
                    1 -> npcl(Chathead.CHILD_NORMAL, "Me wants CHOMPY for dinner!").also { stage++ }
                    2 -> playerl(Chathead.HALF_ASKING, "Me hopes you GETS chompy for dinner!").also { stage++ }
                    3 -> npcl(Chathead.CHILD_NORMAL, "What you talk weird like dat for, human? You sound silly!").also { stage++ }
                    4 -> end()
                }

                7 -> when (stage) {
                    0 -> playerl(Chathead.HALF_ASKING, "Hi, ogre! How are you today, little ogre?").also { stage++ }
                    1 -> npcl(Chathead.CHILD_NORMAL, "Not so very good. Me just drop me lunch in de pool.").also { stage++ }
                    2 -> playerl(Chathead.HALF_ASKING, "Ew...I think I can see it floating over there.").also { stage++ }
                    3 -> npcl(Chathead.CHILD_NORMAL, "Oh, thank you human! I have it as a snack next time I go for swim!").also { stage++ }
                    4 -> end()
                }

                8 -> when (stage) {
                    0 -> playerl(Chathead.HALF_ASKING, "Hi, ogre! How are you today, little ogre?").also { stage++ }
                    1 -> npcl(Chathead.CHILD_NORMAL, "You very cute, little creature. Me want to have a human as a pet. What you doing, human? You busy? You want be my little pet human creature?").also { stage++ }
                    2 -> playerl(Chathead.HALF_ASKING, "Uh...I think I'm busy at the moment.").also { stage++ }
                    3 -> npcl(Chathead.CHILD_NORMAL, "Pwetty please?").also { stage++ }
                    4 -> playerl(Chathead.HALF_ASKING, "Look, sorry to disappoint, but this isn't going to happen.").also { stage++ }
                    5 -> npcl(Chathead.CHILD_NORMAL, "Aw, you no fun, human.").also { stage++ }
                    6 -> end()
                }
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SnertDialogue(player)

    override fun getIds(): IntArray = intArrayOf(
        NPCs.SNERT_7067,
        NPCs.THUDDLEY_7072,
        NPCs.SNARRK_7070,
        NPCs.GRUBB_7075,
        NPCs.GRUNTHER_7076,
        NPCs.AFR_OGRESS_CHILD5_7071,
    )
}
