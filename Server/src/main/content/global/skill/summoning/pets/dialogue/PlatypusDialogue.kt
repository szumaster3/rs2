package content.global.skill.summoning.pets.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.RandomFunction
import shared.consts.NPCs

/**
 * Represents the PlatypusDialogue.
 * Source: https://runescape.wiki/index.php?oldid=36578162
 */
@Initializable
class PlatypusDialogue(player: Player? = null) : Dialogue(player) {

    private var branch = -1

    private val babyIds = intArrayOf(
        NPCs.AFR_LORE_PLATYPUS_BABY1_7018,
        NPCs.AFR_LORE_PLATYPUS_BABY2_7019,
        NPCs.AFR_LORE_PLATYPUS_BABY3_7020
    )

    private val adultIds = intArrayOf(
        NPCs.AFR_LORE_PLATYPUS1_7015,
        NPCs.AFR_LORE_PLATYPUS2_7016,
        NPCs.AFR_LORE_PLATYPUS3_7017
    )

    private val adultResidentIds = intArrayOf(
        NPCs.POH_LORE_PLATYPUS1_9304,
        NPCs.POH_LORE_PLATYPUS2_9305,
        NPCs.POH_LORE_PLATYPUS3_9306
    )

    override fun newInstance(player: Player?): Dialogue = PlatypusDialogue(player)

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
            0 -> { npc(FaceAnim.CHILD_NORMAL, "Chirrup-chirrup snuffle honk squeeeee?", "(What are we doing today? Huh? Huh?)") }
            1 -> { playerl(FaceAnim.FRIENDLY, "So what would you like to do today?") }
            2 -> { npc(FaceAnim.CHILD_NORMAL, "Sniffle snuffle churrup-sneeze?", "(So, it occurred to me... Might I suggest that we hunt for a nice, hollow log inside which we could take a little snooze?)") }
            3 -> { npc(FaceAnim.CHILD_NORMAL, "Chirrup-chirrup snuffle BARK!", "(Nice day for a stroll, isn't it?)") }
            4 -> { npc(FaceAnim.CHILD_NORMAL, "Chirrup sniffle-snuff?", "(So, have you read anything interesting lately? A good novel? A historical tome? Winsome love letters?)") }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Well, what do you want to do?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Honk!", "(Oo, can we do some trigonometry together? Or maybe we could discuss the philosophical implications of postmodernism?)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "Um, you're a platypus. A *baby* platypus. Don't you want to burrow in soft earth and splash about in big, muddy puddles?"); stage++ }
                3 -> { npc(FaceAnim.CHILD_NORMAL, "Chirrup-honk!", "(That sounds good too! What a perfect environment in which to discuss the viscosity and other physical principles that describe the world around us! Where's the mud?)"); stage++ }
                4 -> { playerl(FaceAnim.FRIENDLY, "Uh...right over here. Mud galore. Just follow me..."); stage = END_DIALOGUE }
            }
            1 -> when (stage) {
                0 -> { npc(FaceAnim.CHILD_NORMAL, "Snoofle-snort sniff.", "(Not knowing, and having no adequate means of ascertaining for a certainty...)"); stage++ }
                1 -> { playerl(FaceAnim.FRIENDLY, "Yeah?"); stage++ }
                2 -> { npc(FaceAnim.CHILD_NORMAL, "Chirrup-chirrup-chee...", "(...and for fear of prevaricating, or in some form deviating from the paths of rectitude, which have always characterised the generalities of my remarks...)"); stage++ }
                3 -> { playerl(FaceAnim.FRIENDLY, "Uh-huh..."); stage++ }
                4 -> { npc(FaceAnim.CHILD_NORMAL, "Woof.", "(...I'd hesitate to say.)"); stage++ }
                5 -> { playerl(FaceAnim.FRIENDLY, "You mean, you don't know?"); stage++ }
                6 -> { npc(FaceAnim.CHILD_NORMAL, "*Cough*.", "(Correct.)"); stage++ }
                7 -> { playerl(FaceAnim.FRIENDLY, "You know, you could've just said so in the first place!"); stage = END_DIALOGUE }
            }
            2 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Um...that doesn't sound like the most comfy spot for a rest to me."); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Chirrup-snuff? Sniff?", "(Well, how about a nice, irriguous burrow? Or a large aggregation of frowsty vegetation?)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "You want to nap in a pile of rotting leaves?"); stage++ }
                3 -> { npc(FaceAnim.CHILD_NORMAL, "Brrrip-chirrup! Chirrup!", "('Frowsty'! I said 'frowsty'!)"); stage++ }
                4 -> { playerl(FaceAnim.FRIENDLY, "Sorry, you're still not selling it to me."); stage = END_DIALOGUE }
            }
            3 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Um, excuse me, did you just...bark?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Chim chim chiree.", "(I may have done. Is it really necessary to make personal comments?)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "Oh, no, it's not necessary; it's just fun."); stage++ }
                3 -> { npc(FaceAnim.CHILD_NORMAL, "Chirp!", "(Maybe I'd get more respect around here if I wore my monocle more often!)"); stage++ }
                4 -> { playerl(FaceAnim.FRIENDLY, "Oh, I'm sure you'd get more of *something*!"); stage++ }
                5 -> { npc(FaceAnim.CHILD_NORMAL, "Grr..", "(Hmph. Philistine.)"); stage = END_DIALOGUE }
            }
            4 -> when (stage) {
                0 -> { playerl(FaceAnim.FRIENDLY, "Oh, and what business is that of yours, nosy?"); stage++ }
                1 -> { npc(FaceAnim.CHILD_NORMAL, "Chirrup-chirrup sniff!", "(I think you'll find that I have a beak, not a nose, sir!)"); stage++ }
                2 -> { playerl(FaceAnim.FRIENDLY, "Oo, looks like somebody has their pedantic hat on today!"); stage++ }
                3 -> { npc(FaceAnim.CHILD_NORMAL, "Brrip-squee?", "(Do you mean 'pedantic' in the pejorative sense or 'pedantic' in the Shakespearean sense?)"); stage++ }
                4 -> { playerl(FaceAnim.FRIENDLY, "Whichever makes you most happy, beaky."); stage++ }
                5 -> { npc(FaceAnim.CHILD_NORMAL, "Brup.", "(Well, it makes a difference. And don't call me 'beaky'.)"); stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(*babyIds, *adultIds)
}
