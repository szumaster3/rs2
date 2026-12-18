package content.global.skill.summoning.pets.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.NPCs

/**
 * Represents the GreyhoundDialogue.
 * Source: https://runescape.wiki/index.php?oldid=36345976
 */
@Initializable
class GreyhoundDialogue(player: Player? = null) : Dialogue(player) {

    private var branch = -1

    private val babyIds = intArrayOf(
        NPCs.LORE_DOG_GREYHOUND_PUPPY_1_6960,
        NPCs.LORE_DOG_GREYHOUND_PUPPY_2_7241,
        NPCs.LORE_DOG_GREYHOUND_PUPPY_3_7243
    )

    private val adultIds = intArrayOf(
        NPCs.LORE_DOG_GREYHOUND_1_6961,
        NPCs.LORE_DOG_GREYHOUND_2_7242,
        NPCs.LORE_DOG_GREYHOUND_3_7244
    )

    private val adultResidentIds = intArrayOf(
        NPCs.POH_DOG_GREYHOUND_1_9193,
        NPCs.POH_DOG_GREYHOUND_2_9194,
        NPCs.POH_DOG_GREYHOUND_3_9195
    )

    override fun newInstance(player: Player?): Dialogue = GreyhoundDialogue(player)

    override fun open(vararg args: Any?): Boolean {
        val target = args.firstOrNull() as? NPC ?: return false
        npc = target
        val candidates = when {
            target.id in babyIds -> intArrayOf(0)
            target.id in adultIds || target.id in adultResidentIds -> intArrayOf(1, 2, 3, 4)
            else -> return false
        }
        if (candidates.isEmpty()) return false
        branch = candidates[RandomFunction.randomInclusive(0, candidates.lastIndex)]
        stage = 0
        when (branch) {
            0 -> { npc(Chathead.CHILD_NORMAL, "Yipyip yip yap?", "(Where to now?)") }
            1 -> { npc(Chathead.CHILD_NORMAL, "Whiiiiiiine.", "(Boring!)") }
            2 -> { npc(Chathead.CHILD_NORMAL, "Whinewhine.", "(Bored now.)") }
            3 -> { npc(Chathead.CHILD_NORMAL, "Woofwoof!", "(Hurry up, slowpoke!)") }
            4 -> { npc(Chathead.CHILD_NORMAL, "Woofwoof woof whine.", "(Any reason we are stood here idly?)") }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "I haven't decided yet!"); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Yipyip! Yipyip!", "(Race you! Race you!)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "Alright, first one there wins!"); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Well if you give me a moment we can move on."); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Woofwoof.", "(We'd better.)"); stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Want me to dance for your entertainment or something?"); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Woof!", "(That would help!)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "That's so not happening!"); stage++ }
                3 -> { npc(Chathead.CHILD_NORMAL, "Whiiiine.", "(Awwwww.)"); stage = END_DIALOGUE }
            }
            3 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "You're the one always behind me, why should I hurry up?"); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Woofwoof whine woof.", "(Because if I was running, I'd beat you.)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "Well, why don't you run ahead?"); stage++ }
                3 -> { npc(Chathead.CHILD_NORMAL, "Woofwoof woof!", "(Because you haven't told me where we are going!)"); stage = END_DIALOGUE }
            }
            4 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Well, I do have things to do here."); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Woofwoofwoof.", "(Well, chop-chop.)"); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(*babyIds, *adultIds)
}
