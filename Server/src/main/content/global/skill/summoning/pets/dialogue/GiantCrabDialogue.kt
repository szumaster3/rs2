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
 * Represents the GiantCrabDialogue.
 * Source: https://runescape.wiki/index.php?oldid=36567607
 */
@Initializable
class GiantCrabDialogue(player: Player? = null) : Dialogue(player) {

    private var branch = -1

    private val babyIds = intArrayOf(
        NPCs.LORE_BABY_CRAB_1_6947,
        NPCs.LORE_BABY_CRAB_2_7293,
        NPCs.LORE_BABY_CRAB_3_7295,
        NPCs.LORE_BABY_CRAB_4_7297,
        NPCs.LORE_BABY_CRAB_5_7299
    )

    private val adultIds = intArrayOf(
        NPCs.LORE_GIANT_CRAB_1_6948,
        NPCs.LORE_GIANT_CRAB_2_7294,
        NPCs.LORE_GIANT_CRAB_3_7296,
        NPCs.LORE_GIANT_CRAB_4_7298,
        NPCs.LORE_GIANT_CRAB_5_7300
    )

    private val adultResidentIds = intArrayOf(
        NPCs.POH_GIANT_CRAB_1_9218,
        NPCs.POH_GIANT_CRAB_2_9219,
        NPCs.POH_GIANT_CRAB_3_9220,
        NPCs.POH_GIANT_CRAB_4_9221,
        NPCs.POH_GIANT_CRAB_5_9222
    )

    override fun newInstance(player: Player?): Dialogue = GiantCrabDialogue(player)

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
            0 -> { npc(Chathead.CHILD_NORMAL, "Clickclick clackclatter clack click!", "(I are playin' \"Followin' der Yooman\"!)") }
            1 -> { npc(Chathead.CHILD_NORMAL, "Clatterclatterclatter!", "(Yooman, gimmie the fishies!)") }
            2 -> { npc(Chathead.CHILD_NORMAL, "Clatter clatter clatter click clatter!", "(I is going to eat you, little fishies!)") }
            3 -> { npc(Chathead.CHILD_NORMAL, "Clatterclatter...", "(Dis is too dry...)") }
            4 -> { npc(Chathead.CHILD_NORMAL, "Clackclackclack clatter click cliak.", "(Hey, yooman, I wanna go away.)") }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "That you are. You're good at this game."); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Clack clatter!", "(I are der bestest.)"); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "I don't think you need feeding that badly right now."); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Clatter clatter click click?", "(Please will the yooman gimme the fishies?)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "Not right now."); stage++ }
                3 -> { npc(Chathead.CHILD_NORMAL, "Claaack...", "(Awww...)"); stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Yeah, right after I catch them for you!"); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Clatter click click click clatter.", "(Yah, so long as the yooman isn't burnifying da fishies first.)"); stage = END_DIALOGUE }
            }
            3 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "Well, if I could take you diving easily, I would."); stage = END_DIALOGUE }
            }
            4 -> when (stage) {
                0 -> { playerl(Chathead.FRIENDLY, "What do you mean 'away'?"); stage++ }
                1 -> { npc(Chathead.CHILD_NORMAL, "Clackclack. Clackclackclick clatter.", "('Away' away. Dis place is stoo-pid.)"); stage++ }
                2 -> { playerl(Chathead.FRIENDLY, "Well, we'll set off in a bit, okay?"); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(*babyIds, *adultIds)
}
