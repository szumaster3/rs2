package content.global.skill.summoning.familiar.dialogue.titan

import core.api.inInventory
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs
import kotlin.random.Random

/**
 * Represents the Swamp Titan familiar dialogue.
 */
@Initializable
class SwampTitanDialogue : Dialogue {

    private var branch: Int = -1

    override fun newInstance(player: Player?) = SwampTitanDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        branch = if (inInventory(player, Items.SWAMP_TAR_1939, 1)) 0 else Random.nextInt(1, 4)
        stage = 0

        when (branch) {
            0 -> npcl(Chathead.CHILD_NEUTRAL, "Do you smell that? Swamp tar, master. I LOVE the smell of swamp tar in the morning. Smells like...victorin.")
            1 -> npcl(Chathead.CHILD_NEUTRAL, "I'm alone, all alone I say.")
            2 -> playerl(Chathead.FRIENDLY, "Oh, not again. Look, I'll be your friend.")
            3 -> playerl(Chathead.FRIENDLY, "Cheer up, it might never happen!")
        }

        stage++
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> {
                when (stage) {
                    1 -> { playerl(Chathead.FRIENDLY, "You actually LIKE the smell of this stuff? It's gross."); stage++ }
                    2 -> { npcl(Chathead.CHILD_NEUTRAL, "Of course! I am made of swamp, after all."); stage++ }
                    3 -> { playerl(Chathead.FRIENDLY, "Oh, I'm sorry. I didn't mean...I meant the swamp tar itself smells gross, not you. You smell like lavender. Yes, lavender."); stage++ }
                    4 -> { npcl(Chathead.CHILD_NEUTRAL, "*sob* Lavender? Lavender! Why would you be so mean? I'm supposed to smell bad."); stage = END_DIALOGUE }
                }
            }

            1 -> {
                when (stage) {
                    1 -> {playerl(Chathead.FRIENDLY, "Oh, stop being so melodramatic."); stage++ }
                    2 -> {npcl(Chathead.CHILD_NEUTRAL, "It's not easy being greenery...well, decomposing greenery."); stage++ }
                    3 -> {playerl(Chathead.HALF_ASKING, "Surely, you're not the only swamp...thing in the world? What about the other swamp titans?"); stage++ }
                    4 -> {npcl(Chathead.CHILD_NEUTRAL, "They're not my friends...they pick on me...they're so mean..."); stage++ }
                    5 -> {playerl(Chathead.ASKING, "Why would they do that?"); stage++ }
                    6 -> {npcl(Chathead.CHILD_NEUTRAL, "They think I DON'T smell."); stage++ }
                    7 -> {playerl(Chathead.FRIENDLY, "Oh, yes. That is, er, mean..."); stage = END_DIALOGUE }
                }
            }

            2 -> {
                when (stage) {
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "You'll be my friend, master?"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "Yeah, sure, why not."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "Really?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Really really..."); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "Oh, I'm so happy!"); stage++ }
                    6 -> { playerl(Chathead.FRIENDLY, "...even if you do smell like a bog of eternal stench."); stage++ }
                    7 -> { npcl(Chathead.CHILD_NEUTRAL, "Wait...you think I smell bad?"); stage++ }
                    8 -> { playerl(Chathead.FRIENDLY, "Erm, yes, but I didn't me"); stage++ }
                    9 -> { npcl(Chathead.CHILD_NEUTRAL, "Oh, that's the nicest thing anyone's ever said to me! Thank you, master, thank you so much."); stage++ }
                    10 -> { npcl(Chathead.CHILD_NEUTRAL, "You're my friend AND you think I smell. I'm so very happy!"); stage++ }
                    11 -> { playerl(Chathead.FRIENDLY, "I guess I did mean it like that."); stage = END_DIALOGUE }
                }
            }

            3 -> {
                when (stage) {
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "Oh, why did you have to go and say something like that?"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "Like what? I'm trying to cheer you up."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "There's no hope for me, oh woe, oh woe."); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "I'll leave you alone, then."); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "NO! Don't leave me, master!"); stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_SWAMP_TITAN_7329, NPCs.LORE_SWAMP_TITAN_COMBAT_7330)
}
