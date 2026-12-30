package content.region.kharidian_desert.al_kharid.dialogue

import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE

/**
 * Represents the Captain Ninto dialogue.
 */
class CaptainNintoDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> playerl(Chathead.HALF_ASKING, "Hello, what are you doing here, so far from home?").also { stage++ }
            1 -> npcl(Chathead.OLD_DEFAULT, "I'm enjoyn' the local hoschpitalieee. hee hee.").also { stage++ }
            2 -> playerl(Chathead.HALF_ASKING, "Looks like you've enjoyed more than your fair share of hospitality.").also { stage++ }
            3 -> npcl(Chathead.OLD_DEFAULT, "tee hee, I probblie schoodn' 'av anuva drinkie right now. But dis dwarven beer ish kind of moreish after the fiff pint.").also { stage++ }
            4 -> playerl(Chathead.HALF_ASKING, "I'd go easy on the dwarven stout if I were you.").also { stage++ }
            5 -> npcl(Chathead.OLD_DEFAULT, "I yousht to be a tesht pilot yoo know. I reeel hero.").also { stage++ }
            6 -> npcl(Chathead.OLD_DEFAULT, "But I loscht my bottle. Scho I now ffind scholiss in the bottle.").also { stage++ }
            7 -> playerl(Chathead.HALF_ASKING, "What happened? Did you have a glider crash or get attacked by huge flying birds or something?").also { stage++ }
            8 -> npcl(Chathead.OLD_DEFAULT, "Naaah, I realished I woz scared ov heightsh.").also { stage++ }
            9 -> playerl(Chathead.HALF_ASKING, "Ah, I can see that would be a problem ... You should keep an eye on your drinking, though.").also { stage++ }
            10 -> npcl(Chathead.OLD_DEFAULT, "I'll try. Bofe eyez...").also { stage = END_DIALOGUE }
        }
    }
}
