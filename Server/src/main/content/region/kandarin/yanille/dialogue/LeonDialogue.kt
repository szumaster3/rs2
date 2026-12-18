package content.region.kandarin.yanille.dialogue

import core.api.Container
import core.api.addItem
import core.api.openNpcShop
import core.api.removeItem
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class LeonDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        options("What is this place?", "Can I have a go with your crossbow?", "What are you holding there?").also { stage = 1 }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            1 -> when (buttonId) {
                1 -> {
                    player(Chathead.ASKING, "What is this place?")
                    stage = 10
                }

                2 -> {
                    player(Chathead.FRIENDLY, "Can I have a go with your crossbow?")
                    stage = 20
                }

                3 -> {
                    player(Chathead.ASKING, "What are you holding there?")
                    stage = 30
                }
            }

            10 -> {
                npc(Chathead.HAPPY, "This is Aleck's Hunter Emporium. Basically, it's just a", "shop with fancy name; you can buy various weapons", "and traps here.")
                stage = 54
            }

            20 -> {
                npc(Chathead.HALF_GUILTY, "I'm afraid with it being a prototype, I've only got a few", "for my own testing purposes.")
                stage = 21
            }

            21 -> {
                npc(Chathead.HALF_GUILTY, "Of course, for the right price, it might be worth my while", "to make another prototype.")
                stage = 22
            }

            22 -> {
                player(Chathead.HALF_GUILTY, "How much?")
                stage = 23
            }

            23 -> {
                npc(Chathead.HALF_GUILTY, "To you, 1300 gold pieces.")
                stage = 24
            }

            24 -> {
                options("Ok, here you go.", "I'll give it a miss, thanks.", "Does it use normal crossbow bolts?")
                stage = 25
            }

            25 -> when (buttonId) {
                1 -> {
                    player(Chathead.HALF_GUILTY, "Ok, here you go.")
                    stage = 40
                }

                2 -> {
                    player(Chathead.HALF_GUILTY, "I'll give it a miss, thanks.")
                    stage = 41
                }

                3 -> {
                    player(Chathead.HALF_GUILTY, "Does it use normal crossbow bolts?")
                    stage = 42
                }
            }

            30 -> {
                npc(Chathead.HAPPY, "This? This is a prototype for a new type of crossbow", "I've been designing.")
                stage = 54
            }

            40 -> if (!removeItem<Item>(player, Item(Items.COINS_995, 1300), Container.INVENTORY)) {
                player(Chathead.HALF_GUILTY, "Oh, actually I don't have enough money with me.")
                stage = 54
            } else if (player.inventory.freeSlots() == 0) {
                npc(
                    Chathead.HALF_GUILTY,
                    "Well, you look a little overburdened there at the moment.",
                    "Maybe you should free up some space to carry it in first.",
                )
                stage = 54
            } else {
                npc(Chathead.HALF_GUILTY, "Here, you might as well take this one.", "Aleck over there doesn't seem interested and it'll save you", "a wait.")
                addItem(player, Items.HUNTERS_CROSSBOW_10156, 1, Container.INVENTORY)
                stage = 54
            }

            41 -> {
                npc(
                    Chathead.HALF_GUILTY,
                    "Your loss; they'll",
                    "probably become highly valuable and sought after once",
                    "I convince someone to market the things.",
                )
                stage = 54
            }

            42 -> {
                npc(
                    Chathead.HALF_GUILTY,
                    "Ah, I admit as a result of its er...unique construction, it",
                    "won't take just any old bolts",
                )
                stage = 43
            }

            43 -> {
                npc(
                    Chathead.HALF_GUILTY,
                    "If you can supply the materials and a token fee, I'd",
                    "be happy to make some for you.",
                )
                stage = 44
            }

            44 -> {
                player(Chathead.HALF_ASKING, "What materials do you need?")
                stage = 45
            }

            45 -> {
                npc(
                    Chathead.HALF_GUILTY,
                    "Kebbit spikes. Lots of 'em. Not all kebbits have spikes, mind",
                    "you. You'll be needing to look for prickly kebbits or, even better,",
                    "razor-backed kebbits to get material hard enough.",
                )
                stage = 46
            }

            46 -> {
                options(
                    "Let's see what you can make then.",
                    "I'll give it a miss, thanks.",
                    "Can't I just make my own?",
                )
                stage = 47
            }

            47 -> when (buttonId) {
                1 -> {
                    player(Chathead.HALF_GUILTY, "Let's see what you can make then.")
                    stage = 48
                }

                2 -> {
                    player(Chathead.HALF_GUILTY, "I'll give it a miss, thanks.")
                    stage = 49
                }

                3 -> {
                    player(Chathead.HALF_GUILTY, "Can't I just make my own?")
                    stage = 52
                }
            }

            48 -> {
                end()
                openNpcShop(player, NPCs.LEON_5111)
            }

            49 -> {
                npc(
                    Chathead.HALF_GUILTY,
                    "Well, if you ever find yourself in need of that innovative",
                    "edge, you know who to contact.",
                )
                stage = 50
            }

            50 -> {
                player(Chathead.HALF_GUILTY, "Er, yes, of course.")
                stage = 54
            }

            51 -> {
                npc(
                    Chathead.HALF_GUILTY,
                    "Yes, I suppose you could, although you'll need a steady hand with",
                    "a knife and chisel.",
                )
                stage = 52
            }

            52 -> {
                npc(
                    Chathead.HALF_GUILTY,
                    "The bolts have an unusual diameter, but basically you'll",
                    "just need to be able to carve kebbit spikes into",
                    "straight shafts.",
                )
                stage = 53
            }

            53 -> {
                player(Chathead.HALF_GUILTY, "Great; thanks.")
                stage = 54
            }
            54 -> end()
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = LeonDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.LEON_5111)
}
