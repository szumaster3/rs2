package content.region.asgarnia.burthorpe.warriors_guild.dialogue

import core.api.openDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Ref dialogue.
 * @author 'Vexia (original ReffDialogue)
 */
@Initializable
class RefDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc("Greetings " + (if (player.isMale) "Sir" else "Madam") + ".")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> showTopics(
                Topic("Tell me about the Shot Put area.",10),
                Topic("May I claim my tokens please?", 26, true),
                Topic("Do you have any tips for me?",30),
                Topic("Bye!", 40)
            )
            10 -> npc("Of course " + (if (player.isMale) "Sir" else "Madam") + ". There are two different weights of", "shot...").also { stage++ }
            11 -> player("Shot?").also { stage++ }
            12 -> npc("Yes ${if (player.isMale) "Sir" else "Madam"}. Shot. The iron spheres that are propelled", "by chemical energy stored in your body.").also { stage++ }
            13 -> player("The... what?").also { stage++ }
            14 -> npc("Your strength " + (if (player.isMale) "Sir" else "Madam") + ". The stronger you are, the", "further you can throw the shot, but there are other", "factors of course, like your technique.").also { stage++ }
            15 -> player("What's that then?").also { stage++ }
            16 -> npc("The style of the shot " + (if (player.isMale) "Sir" else "Madam") + ".").also { stage++ }
            17 -> player("Iron has style??").also { stage++ }
            18 -> core.api.sendDialogue(player, "The Referee sighs, rolls his eyes and continues....").also { stage++ }
            19 -> npc((if (player.isMale) "Sir" else "Madam") + ", the style in which you throw the shot, not the", "style of iron.").also { stage++ }
            20 -> player("OH! You mean the spinny round thing or the chuck it", "straight?").also { stage = 23 }
            23 -> npc("Crudely put " + (if (player.isMale) "Sir" else "Madam") + ", but yes. Some are more difficult", "than others. Experiment and see which you prefer.").also { stage++ }
            24 -> player("Thanks for the help!").also { stage++ }
            25 -> npc("You are welcome " + (if (player.isMale) "Sir" else "Madam") + ".").also { stage = END_DIALOGUE }
            26 -> {
                end()
                openDialogue(player, ClaimTokenDialogue(npc))
            }
            30 -> npc("Tips " + (if (player.isMale) "Sir" else "Madam") + "?").also { stage++ }
            31 -> player("Yes, like how can I do better than everyone else.").also { stage++ }
            32 -> npc((if (player.isMale) "Sir" else "Madam") + " may find that a fine powder applied to the", "hands may give one an advantage when putting the", "shot.").also { stage++ }
            33 -> player("You mean if I grind something up and put dust on my", "hands I'll chuck the ball further?").also { stage++ }
            34 -> npc("Yes " + (if (player.isMale) "Sir" else "Madam") + ".").also { stage++ }
            35 -> player("Thanks!").also { stage = 25 }
            40 -> npc("Good luck " + (if (player.isMale) "Sir" else "Madam") + ".").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.STRENGTH_REFERREE1_4299, NPCs.STRENGTH_REFERREE2_4300)
}
