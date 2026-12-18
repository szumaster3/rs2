package content.global.skill.summoning.familiar.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Forge Regent familiar dialogue.
 */
@Initializable
class ForgeRegentDialogue : Dialogue {
    private var branch: Int = -1

    override fun newInstance(player: Player?) = ForgeRegentDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        branch = (0..3).random()
        stage = 0
        when (branch) {
            0 -> npc(Chathead.CHILD_NEUTRAL, "Crackley spit crack sizzle?", "(Can we go Smithing?)")
            1 -> npc(Chathead.CHILD_NEUTRAL, "Hiss.", "(I'm happy.)")
            2 -> npc(Chathead.CHILD_NEUTRAL, "Sizzle!", "(I like logs.)")
            3 -> npc(Chathead.CHILD_NEUTRAL, "Sizzle...", "(I'm bored.)")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Maybe."); stage++ }
                1 -> { npc(Chathead.CHILD_NEUTRAL, "Hiss?", "(Can we go smelt something?)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "Maybe."); stage++ }
                3 -> { npc(Chathead.CHILD_NEUTRAL, "Flicker crackle sizzle?", "(Can we go mine something to smelt?)"); stage++ }
                4 -> { playerl(Chathead.FRIENDLY, "Maybe."); stage++ }
                5 -> { npc(Chathead.CHILD_NEUTRAL, "Sizzle flicker!", "(Yay! I like doing that!)"); stage = END_DIALOGUE }
            }

            1 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Good."); stage++ }
                1 -> { npc(Chathead.CHILD_NEUTRAL, "Crackle.", "(Now I'm sad.)"); stage++ }
                2 -> { playerl(Chathead.HALF_ASKING, "Oh dear, why?"); stage++ }
                3 -> { npc(Chathead.CHILD_NEUTRAL, "Hiss-hiss.", "(Happy again.)"); stage++ }
                4 -> { playerl(Chathead.FRIENDLY, "Glad to hear it."); stage++ }
                5 -> { npc(Chathead.CHILD_NEUTRAL, "Crackley-crick.", "(Sad now.)"); stage++ }
                6 -> { playerl(Chathead.FRIENDLY, "Um."); stage++ }
                7 -> { npc(Chathead.CHILD_NEUTRAL, "Hiss.", "(Happy.)"); stage++ }
                8 -> { playerl(Chathead.FRIENDLY, "Right..."); stage++ }
                9 -> { npc(Chathead.CHILD_NEUTRAL, "Crackle.", "(Sad.)"); stage++ }
                10 -> { playerl(Chathead.FRIENDLY, "You're very strange."); stage++ }
                11 -> { npc(Chathead.CHILD_NEUTRAL, "Sizzle hiss?", "(What makes you say that?)"); stage++ }
                12 -> { playerl(Chathead.FRIENDLY, "Oh...nothing in particular."); stage = END_DIALOGUE }
            }

            2 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "They are useful for making planks."); stage++ }
                1 -> { npc(Chathead.CHILD_NEUTRAL, "Sizzley crack hiss spit.", "(No, I just like walking on them. They burst into flames.)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "It's a good job I can use you as a firelighter really!"); stage = END_DIALOGUE }
            }

            3 -> when (stage) {
                0 -> { playerl(Chathead.HALF_ASKING, "Are you not enjoying what we're doing?"); stage++ }
                1 -> { npc(Chathead.CHILD_NEUTRAL, "Crackley crickle sizzle.", "(Oh yes, but I'm still bored.)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "Oh, I see."); stage++ }
                3 -> { npc(Chathead.CHILD_NEUTRAL, "Sizzle hiss?", "(What's that over there?)"); stage++ }
                4 -> { playerl(Chathead.HALF_ASKING, "I don't know. Should we go and look?"); stage++ }
                5 -> { npc(Chathead.CHILD_NEUTRAL, "Hiss crackle spit sizzle crack?", "(Nah, that's old news - I'm bored of it now.)"); stage++ }
                6 -> { npc(Chathead.CHILD_NEUTRAL, "Crackle crickle spit hiss?", "(Oooooh ooooh oooooh, what's that over there?)"); stage++ }
                7 -> { playerl(Chathead.HALF_ASKING, "But...wha...where now?"); stage++ }
                8 -> { npc(Chathead.CHILD_NEUTRAL, "Sizzle crack crickle.", "(Oh no matter, it no longer interests me.)"); stage++ }
                9 -> { playerl(Chathead.FRIENDLY, "You're hard work."); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.FORGE_REGENT_7335, NPCs.FORGE_REGENT_7336)
}