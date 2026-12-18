package content.global.skill.summoning.familiar.dialogue

import content.global.skill.summoning.familiar.Forager
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Compost Mound familiar dialogue.
 */
@Initializable
class CompostMoundDialogue : Dialogue {

    override fun newInstance(player: Player?): Dialogue = CompostMoundDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        options("Chat", "Withdraw", "Farming boost")
        stage = 0
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> when (buttonId) {
                1 -> {
                    stage = (0..5).random()
                    when (stage) {
                        0 -> {
                            npc(Chathead.CHILD_NEUTRAL, "Schlorp, splort, splort, splutter shclorp?", "(What we be doin' 'ere, zur?)")
                            stage = 124
                        }
                        1 -> {
                            npcl(Chathead.CHILD_NEUTRAL, "Oi've gotta braand new comboine 'aarvester!")
                            stage = 100
                        }
                        2 -> {
                            npcl(Chathead.CHILD_NEUTRAL, "What we be doin' 'ere, zur?")
                            stage = 104
                        }
                        3 -> {
                            npcl(Chathead.CHILD_NEUTRAL, "Errr...are ye gonna eat that?")
                            stage = 106
                        }
                        4 -> {
                            npcl(Chathead.CHILD_NEUTRAL, "Sigh...")
                            stage = 113
                        }
                        5 -> {
                            npcl(Chathead.CHILD_NEUTRAL, "Oi wus just a-wonderin'...")
                            stage = 117
                        }
                    }
                }

                2 -> {
                    end()
                    (player.familiarManager.familiar as? Forager)?.openInterface()
                }

                3 -> {
                    player("Can you boost my Farming stat, please?")
                    stage = 30
                }
            }

            30 -> {
                npc("Schlup glorp sputter!", "(Oi do believe oi can!)")
                stage = 31
            }

            31 -> {
                player.familiarManager.boostFarming(npc)
                end()
            }

            100 -> playerl(Chathead.HALF_ASKING, "A what?").also { stage++ }
            101 -> npcl(Chathead.CHILD_NEUTRAL, "Well, it's a flat bit a metal wi' a 'andle that I can use ta 'aarvest all combintions o' plaants.").also { stage++ }
            102 -> playerl(Chathead.HALF_ASKING, "You mean a spade?").also { stage++ }
            103 -> npcl(Chathead.CHILD_NEUTRAL, "Aye, 'aat'll be it.").also { stage = END_DIALOGUE }
            104 -> playerl(Chathead.FRIENDLY, "Oh, I have a few things to take care of here, is all.").also { stage++ }
            105 -> npcl(Chathead.CHILD_NEUTRAL, "Aye, right ye are, zur. Oi'll be roight there.").also { stage = END_DIALOGUE }
            106 -> playerl(Chathead.HALF_ASKING, "Eat what?").also { stage++ }
            107 -> npcl(Chathead.CHILD_NEUTRAL, "Y've got summat on yer, goin' wastin'.").also { stage++ }
            108 -> playerl(Chathead.DISGUSTED, "Ewwww!").also { stage++ }
            109 -> npcl(Chathead.CHILD_NEUTRAL, "So ye don' want it then?").also { stage++ }
            110 -> playerl(Chathead.FRIENDLY, "No I do not want it! Nor do I want to put my boot in your mouth for you to clean it off.").also { stage++ }
            111 -> npcl(Chathead.CHILD_NEUTRAL, "An' why not?").also { stage++ }
            112 -> playerl(Chathead.FRIENDLY, "It'll likely come out dirtier than when I put it in!").also { stage = END_DIALOGUE }
            113 -> playerl(Chathead.HALF_ASKING, "What's the matter?").also { stage++ }
            114 -> npcl(Chathead.CHILD_NEUTRAL, "Oi'm not 'appy carryin' round these young'uns where we're going.").also { stage++ }
            115 -> playerl(Chathead.HALF_ASKING, "Young'uns? Oh, the buckets of compost! Well, those wooden containers will keep them safe.").also { stage++ }
            116 -> npcl(Chathead.CHILD_NEUTRAL, "'Aah, that be a mighty good point, zur.").also { stage = END_DIALOGUE }
            117 -> playerl(Chathead.HALF_ASKING, "Oh! What have you been eating! Your breath is making my eyes water!").also { stage++ }
            118 -> npcl(Chathead.CHILD_NEUTRAL, "Oi! Oi'm 'urt by thaat.").also { stage++ }
            119 -> playerl(Chathead.SAD, "Sorry.").also { stage++ }
            120 -> npcl(Chathead.CHILD_NEUTRAL, "Oi mean, oi even et some mints earlier.").also { stage++ }
            121 -> playerl(Chathead.HALF_ASKING, "You did?").also { stage++ }
            122 -> npcl(Chathead.CHILD_NEUTRAL, "'At's roight. Oi found some mint plaants in a big pile o' muck, and oi 'ad 'em fer me breakfast.").also { stage++ }
            123 -> playerl(Chathead.FRIENDLY, "The mystery resolves itself.").also { stage = END_DIALOGUE }
            124 -> player("Oh, I have a few things to take care of here, is all.").also { stage++ }
            125 -> npc(Chathead.CHILD_NEUTRAL, "Schorp, splutter, splutter. Schlup schorp.", "(Aye, right ye are, zur. Oi'll be roight there.)").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_COMPOST_MOUND_6871, NPCs.LORE_COMPOST_MOUND_COMBAT_6872)
}