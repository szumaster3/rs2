package content.region.tirannwn.isafdar.lletya.dialogue

import core.api.addItemOrDrop
import core.api.sendDialogue
import core.api.sendItemDialogue
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.tools.END_DIALOGUE
import shared.consts.Items

/**
 * Represents the Ilfeen dialogue.
 * @author qmqz
 */
class IlfeenDialogue: DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl(Chathead.HALF_ASKING, "Good day, what are you doing all the way out here?").also { stage = 3 }
            1 -> playerl(Chathead.ASKING, "There is something I meant to ask you about. Do you remember Oaknock? He was a gnome inventor.").also { stage = 10 }
            2 -> player(Chathead.HALF_ASKING, "Hello again. Are you still offering to chant seeds?").also { stage = 20 }

            3 -> playerl(Chathead.FRIENDLY, "I'm just wandering, it's a lovely day for a walk in the woods.").also { stage++ }
            4 -> npc(Chathead.FRIENDLY, "It is that.").also { stage++ }
            5 -> player(Chathead.FRIENDLY, "Well I shouldn't keep you, see you later.").also { stage++ }
            6 -> npc(Chathead.FRIENDLY, "Bye.").also { stage = END_DIALOGUE }

            10 -> npcl(Chathead.HAPPY, "Of course! I remember him from when I was living in the eastern lands. He was just a budding engineer then. I rather liked the young gnome: he was rather loud, but he had a good soul.",).also { stage++ }
            11 -> npcl(Chathead.HAPPY, "He was very interested in elven magic. Last time we spoke, not too long ago, he was very interested in illusion magic and how to dispel it. I gave him some advice and a few pieces of equipment to help him.").also { stage++ }
            12 -> playerl(Chathead.THINKING, "I think Oaknock died of old age a few hundred years ago now.").also { stage++ }
            13 -> npcl(Chathead.HALF_GUILTY, "I keep forgetting, a hundred years is a long time for you.").also { stage++ }
            14 -> player(Chathead.ASKING, "Did you ever give him a seed?").also { stage++ }
            15 -> npcl(Chathead.FRIENDLY, "Of course. It grew into a saw. I hope he found it useful.").also { stage++ }
            16 -> player(Chathead.FRIENDLY, "I think he did! Thanks.").also { stage++ }
            17 -> sendDialogue(player!!,"Ilfeen smiles serenely.").also { stage = END_DIALOGUE }
            20 -> npcl(Chathead.ASKING, "I am, but you'll need your own seed. I can also chant your shield or bow back to full charges if you have it with you. Would you like me to enchant anything?").also { stage++ }
            21 -> npcl(Chathead.ASKING, "Or I could give you a book about crystal singing?").also { stage++ }
            22 -> options("Enchant something.", "Crystal singing book.", "Nothing, thanks.").also { stage++ }
            23 -> when (buttonID) {
                1 -> npc("Show me a crystal seed or crystal item, and I'll", "see what I can do with it.").also { stage = END_DIALOGUE }
                2 -> player(Chathead.ASKING, "Could I have the book, please?").also { stage++ }
                3 -> npc(Chathead.FRIENDLY, "Well, good luck.").also { stage = 27 }
            }
            24 -> {
                addItemOrDrop(player!!, Items.CRYSTAL_OF_SEREN_4313, 1)
                sendItemDialogue(player!!, Items.CRYSTAL_OF_SEREN_4313, "Ilfeen hands you a book.")
                stage++
            }
            25 -> player(Chathead.FRIENDLY, "Thanks, I'll read all about it.").also { stage++ }
            26 -> npc(Chathead.FRIENDLY, "Well, good luck.").also { stage++ }
            27 -> player(Chathead.FRIENDLY, "Goodbye, Ilfeen.").also { stage = END_DIALOGUE }
        }
    }
}