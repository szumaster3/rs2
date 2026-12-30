package content.region.kandarin.feldip_hills.dialogue

import core.api.addItemOrDrop
import core.api.getStatLevel
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Hunting Expert dialogue.
 * @author 'Vexia (original HuntingExpert)
 */
@Initializable
class HuntingExpertDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npc(Chathead.HALF_GUILTY, "Whoah there, stranger, careful where you're walking. I", "almost clobbered you there; thought you were a larupia", "or something.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> options(
                "What are you doing here?",
                "What's a larupia?",
                "What is that cool cape you're wearing?",
                "Ahh, leave me alone you crazy killing person.",
            ).also {
                stage++
            }

            1 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "What are you doing here?").also { stage = 10 }
                2 -> player(Chathead.HALF_GUILTY, "What's a larupia?").also { stage = 117 }
                3 -> player(Chathead.HALF_GUILTY, "What is that cool cape you're wearing?").also { stage = 121 }
                4 -> player(Chathead.HALF_GUILTY, "Ahh, leave me alone you crazy killing person.").also {
                    stage = 115
                }
            }
            10 -> npc(Chathead.HALF_GUILTY, "Me? Oh, I'm just having some fun, capturing wild", "animals, living on the edge, stuff like that.").also { stage++ }
            11 -> npc(Chathead.HALF_GUILTY, "Hey, want me to teach you how to catch the critters", "around here? Ain't come across anything yet that I", "couldn't capture.").also { stage++ }

            12 -> options(
                "Okay, where's a good place to start?",
                "What sort of things are there to catch around here?",
                "How can I improve my chances of making a capture?",
                "How can I get clothes and equipment like yours?",
                "I think I'll give it a miss right now.",
            ).also {
                stage++
            }

            13 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "Ok, where's a good place to start?").also { stage = 100 }
                2 -> player(Chathead.HALF_GUILTY, "What sort of things are there to catch around here?").also { stage = 110 }
                3 -> player(Chathead.HALF_GUILTY, "How can I improve my chances of making a capture?").also { stage = 111 }
                4 -> player(Chathead.HALF_GUILTY, "Where can I get clothes and equipment like yours?").also { stage = 112 }
                5 -> player(Chathead.HALF_GUILTY, "I think I'll give it a miss right now, thanks.").also { stage = 117 }
            }
            100 -> npc(Chathead.HALF_GUILTY, "Your easiest bet around here is probably to go for some", "of the birds. Go for crimson swifts; they're the", "bright red ones that hang around near the coast.", "They're as obliging as can be, or maybe they're just").also { stage++ }
            101 -> npc(Chathead.HALF_GUILTY, "plain dumb, but either way they just seem to throw", "themselves into traps half the time.").also { stage++ }
            102 -> player(Chathead.HALF_GUILTY, "What sort of trap should I use?").also { stage++ }
            103 -> npc(Chathead.HALF_GUILTY, "Just use a standard bird snare and you'll be fine. You", "can get them in any decent shop that sells Hunter", "gear.").also { stage++ }
            104 -> player(Chathead.HALF_GUILTY, "How do they work, then?").also { stage++ }
            105 -> npc(Chathead.HALF_GUILTY, "Well, they're kind of sneaky, really. You've got a tall", "post with what appears to be a little perch sticking out", "the side. Now, that the bird will see this as somewhere to sit", "but the perch is actually rigged such that when the bird").also { stage++ }
            106 -> npc(Chathead.HALF_GUILTY, "lands on it, it'll drop away.").also { stage++ }
            107 -> npc(Chathead.HALF_GUILTY, "Further, as the perch drops, it releases a noose that", "tightens around the bird's feet and captures it. Neat", "huh?").also { stage = 110 }
            110 -> npc(Chathead.HALF_GUILTY, "What're you interested in? You've got anything from", "birds for beginners up to larupias for the pros, not to", "mention weasels, butterflies, barb-tails and chinchompas.").also { stage = END_DIALOGUE }
            111 -> npc(Chathead.HALF_GUILTY, "There are four key factors that will affect your", "chances: what bait you use, how close to the trap you", "are, your appearance and your smell.").also { stage = END_DIALOGUE }
            112 -> npc(Chathead.HALF_GUILTY, "Well, the equipment isn't too hard to get hold of. You've", "got specialist shops like Aleck's in Yanille that'll see you", "right. He's a bit pricey, mind, but it's pretty decent kit.").also { stage++ }
            113 -> npc(Chathead.HALF_GUILTY, "The clothing is a tad trickier to get hold of, the", "materials required being rather difficult to separate from", "their reluctant owners.").also { stage++ }
            114 -> npc(Chathead.HALF_GUILTY, "But, if you can get the furs, there are shops like the", "tailor's in east Varrock that can help you.").also { stage = END_DIALOGUE }
            115 -> npc(Chathead.HALF_GUILTY, "Heh, well I guess it's not everyone's thing.").also { stage++ }
            116 -> npc(Chathead.HALF_GUILTY, "Suit yourself!").also { stage = END_DIALOGUE }
            117 -> npc(Chathead.HALF_GUILTY, "What's a larupia? You don't know? You mean you", "really don't recognise the significance of these clothes", "I'm wearing?").also { stage++ }
            118 -> player(Chathead.HALF_GUILTY, "Well, they're certainly decorative...what about them?").also { stage++ }
            119 -> npc(Chathead.HALF_GUILTY, "Well, these are the furs from a larupia. Caught the", "creature myself I did, and these make me blend in", "better, see?").also { stage++ }
            120 -> npc(Chathead.HALF_GUILTY, "If you want to be successful as a hunter you've got to", "be as stealthy as a kyatt, as quiet as a mouse and blend", "in like a, well like a larupia, I guess!").also { stage = END_DIALOGUE }
            121 -> if (getStatLevel(player, Skills.HUNTER) < 99) {
                npc(Chathead.HALF_GUILTY, "This? It's a Hunter's Skillcape. It shows that I am a", "true master of the art of Hunting. If you ever manage", "to train your Hunter skill to it maximum level then I", "could sell you one.")
                stage = 122
            } else {
                npc("An adventurer whom possesses the same level", "of Hunter as me, would you be interested in buying", "a skillcape of Hunter for 99,000 gold coins?")
                stage = 123
            }

            122 -> end()
            123 -> options("Yes, please.", "No, thank you.").also { stage++ }
            124 -> when (buttonId) {
                1 -> player("Yes, please.").also { stage++ }
                2 -> player("No, thank you.").also { stage = END_DIALOGUE }
            }

            125 -> {
                if (getStatLevel(player, Skills.HUNTER) < 99) {
                    end()
                    return true
                }
                if (!player.inventory.containsItem(COINS)) {
                    player("Sorry, I don't have that amount of money.")
                } else if (player.inventory.freeSlots() < 2) {
                    player("Sorry, I don't seem to have enough inventory space.")
                } else if (player.inventory.remove(COINS)) {
                    addItemOrDrop(player, if (player.getSkills().masteredSkills > 1) ITEMS[1].id else ITEMS[0].id)
                    addItemOrDrop(player, ITEMS[2].id)
                    npc("There you go! Enjoy adventurer.")
                } else {
                    end()
                    return true
                }
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = HuntingExpertDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.HUNTING_JUNGLE_INFORMATION_5113)

    companion object {
        private val ITEMS = arrayOf(Item(Items.HUNTER_CAPE_9948), Item(Items.HUNTER_CAPE_T_9949), Item(Items.HUNTER_HOOD_9950))
        private val COINS = Item(Items.COINS_995, 99000)
    }
}
