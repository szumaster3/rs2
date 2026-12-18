package content.region.misthalin.varrock.dialogue

import content.global.skill.crafting.tanning.Tan
import core.api.inInventory
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * The Tanner (Varrock) dialogue.
 * @author bushtail
 */
@Initializable
class TannerDialogue : Dialogue {

    constructor()

    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.NEUTRAL, "Greetings friend. I am a manufacturer of leather.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                var hasHides = false
                for (tanningProduct in Tan.entries) {
                    if (inInventory(player, tanningProduct.item, 1)) {
                        hasHides = true
                        break
                    }
                }

                if (hasHides) {
                    npcl(
                        Chathead.FRIENDLY,
                        "I see you have brought me some hides. Would you like me to tan them for you?"
                    )
                    stage = 10
                } else {
                    options("Can I buy some leather then?", "Leather is rather weak stuff.")
                    stage = 20
                }
            }

            10 -> {
                options("Yes please.", "No thanks.")
                stage++
            }

            11 -> if (buttonId == 1) {
                playerl(Chathead.HAPPY, "Yes please.")
                stage = 12
            } else {
                playerl(Chathead.NEUTRAL, "No thanks.")
                stage = 13
            }

            12 -> {
                end()
                Tan.open(player, NPCs.TANNER_804)
            }

            13 -> {
                npcl(Chathead.FRIENDLY, "Very well, @g[sir,madam], as you wish.")
                stage = END_DIALOGUE
            }

            20 -> if (buttonId == 1) {
                playerl(Chathead.ASKING, "Can I buy some leather?")
                stage = 21
            } else {
                playerl(Chathead.SUSPICIOUS, "Leather is rather weak stuff.")
                stage = 22
            }

            21 -> {
                npcl(
                    Chathead.FRIENDLY,
                    "I make leather from animal hides. Bring me some cowhides and one gold coin per hide, and I'll tan them into soft leather for you."
                )
                stage = END_DIALOGUE
            }

            22 -> {
                npc(
                    Chathead.NOD_YES,
                    "Normal leather may be quite weak, but it's very cheap -",
                    "I make it from cowhides for only 1 gp per hide - and",
                    "it's so easy to craft that anyone can work with it."
                )
                stage++
            }

            23 -> {
                npc(
                    Chathead.HALF_THINKING,
                    "Alternatively you could try hard leather. It's not so",
                    "easy to craft, but I only charge 3gp per cowhide to",
                    "prepare it, and it makes much studier armour."
                )
                stage++
            }

            24 -> {
                npc(
                    Chathead.HAPPY,
                    "I can also tan snake hides and dragonhides, suitable for",
                    "crafting into the highest quality armour for rangers."
                )
                stage++
            }

            25 -> {
                player(Chathead.HALF_GUILTY, "Thanks, I'll bear it in mind.")
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun newInstance(player: Player): Dialogue {
        return TannerDialogue(player)
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.TANNER_804)
    }
}
