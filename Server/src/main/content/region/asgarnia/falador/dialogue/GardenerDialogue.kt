package content.region.asgarnia.falador.dialogue

import content.data.Quests

import content.global.skill.farming.farmer.FarmerPayOptionDialogue
import content.global.skill.farming.farmer.Farmers
import content.global.skill.farming.patch.FarmingPatch
import content.global.skill.farming.patch.PatchType
import content.region.kandarin.east_ardougne.quest.back_to_my_roots.dialogue.GarthDialogue
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Items

/**
 * Represents the Gardener (Falador) dialogue.
 */
@Initializable
class GardenerDialogue(player: Player? = null) : Dialogue(player) {

    data class ShopData(val itemId: Int, val price: Int, val message: String)

    private val offers = mapOf(
        100 to ShopData(Items.PLANT_CURE_6036, 25, "Plant cure, eh? I might have some put aside for myself."),
        200 to ShopData(Items.COMPOST_6032, 35, "A bucket of compost, eh? I might have one spare..."),
        300 to ShopData(Items.RAKE_5341, 15, "A rake, eh? I might have one spare..."),
        400 to ShopData(Items.WATERING_CAN_8_5340, 25, "A watering can, eh? I might have one spare..."),
        500 to ShopData(Items.GARDENING_TROWEL_5325, 15, "A gardening trowel, eh? I might have one spare..."),
        600 to ShopData(Items.SEED_DIBBER_5343, 15, "A seed dibber, eh? I might have one spare...")
    )

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        val patches = Farmers.forId(npc.id)!!.patches
        when (stage) {
            START_DIALOGUE -> {
                val patch = patches[0].getPatchFor(player)
                showTopics(
                    IfTopic("Talk about the Back o my Roots quest.", 3000, npc.id == 2330 && getQuestStage(player, Quests.BACK_TO_MY_ROOTS.questName) >= 5),
                    IfTopic(Chathead.ASKING, "Would you chop my tree down for me?", 1000, patch.patch.type == PatchType.TREE_PATCH && patch.plantable != null && patch.isGrown()),
                    IfTopic(Chathead.ASKING, "Would you look after my crops for me?", 10, !(patch.patch.type == PatchType.TREE_PATCH && patch.plantable != null && patch.isGrown())),
                    Topic(Chathead.ASKING, "Can you give me any farming advice?", 2000),
                    Topic(Chathead.ASKING, "Can you sell me something?", 30),
                    Topic(Chathead.NEUTRAL, "That's all, thanks.", END_DIALOGUE),
                )
            }

            10 -> {
                if (patches.size > 1) {
                    npc("I might. Which one were you thinking of?").also { stage = 20 }
                } else {
                    openPayGardenerDialogue(player, patches[0])
                }
            }

            20 -> when (npc.id) {
                Farmers.ELSTAN.id, Farmers.LYRA.id -> showTopics(
                    Topic(Chathead.NEUTRAL, "The north-western allotment.", 21),
                    Topic(Chathead.NEUTRAL, "The south-eastern allotment.", 22),
                )

                Farmers.DANTAERA.id, Farmers.KRAGEN.id -> showTopics(
                    Topic(Chathead.NEUTRAL, "The northern allotment.", 21),
                    Topic(Chathead.NEUTRAL, "The southern allotment.", 22),
                )
            }

            21 -> openPayGardenerDialogue(player, patches[0])
            22 -> openPayGardenerDialogue(player, patches[1])
            30 -> npc(Chathead.NEUTRAL, "That depends on whether I have it to sell. What is it", "that you're looking for?").also { stage++ }
            31 -> showTopics(
                Topic(Chathead.NEUTRAL, "Some plant cure.", 100),
                Topic(Chathead.NEUTRAL, "A bucket of compost.", 200),
                Topic(Chathead.NEUTRAL, "A rake.", 300),
                Topic("(See more items)", 32, true),
            )
            32 -> showTopics(
                Topic(Chathead.NEUTRAL, "A watering can.", 400),
                Topic(Chathead.NEUTRAL, "A gardening trowel.", 500),
                Topic(Chathead.NEUTRAL, "A seed dibber.", 600),
                Topic("(See previous items)", 31, true),
                Topic(Chathead.NEUTRAL, "Forget it.", 40, true),
            )
            40 -> player("Forget it, you don't have anything I need.").also { stage = END_DIALOGUE }

            in 100..102, in 200..202, in 300..302, in 400..402, in 500..502, in 600..602 ->
                handleOffer(player, stage / 100 * 100)

            3000 -> openDialogue(player, GarthDialogue(), npc)

            1000 -> npc(Chathead.THINKING, "Why? You look like you could chop it down yourself!").also { stage++ }
            1001 -> showTopics(
                Topic(Chathead.NEUTRAL, "Yes, you're right - I'll do it myself.", END_DIALOGUE),
                Topic(Chathead.NEUTRAL, "I can't be bothered - I'd rather pay you to do it.", 1020),
            )
            1020 -> npc(Chathead.NEUTRAL, "Well, it's a lot of hard work - if you pay me 200 GP", "I'll chop it down for you.").also { stage++ }
            1021 -> {
                if (inInventory(player, Items.COINS_995, 200)) {
                    showTopics(
                        Topic(Chathead.NEUTRAL, "Here's 200GP - chop my tree down please.", 1022),
                        Topic(Chathead.NEUTRAL, "I don't want to pay that much, sorry.", END_DIALOGUE),
                    )
                } else {
                    player("I don't have that much money on me.").also { stage = END_DIALOGUE }
                }
            }

            1022 -> {
                end()
                val patch = patches[0].getPatchFor(player)
                if (patch.patch.type == PatchType.TREE_PATCH && patch.plantable != null && patch.isGrown() &&
                    removeItem(player, Item(Items.COINS_995, 200))) {
                    patch.clear()
                }
            }

            2000 -> {
                val advice = arrayOf(
                    "There are four main Farming areas - Elstan looks after an area south of Falador, Dantaera has one to the north of Catherby, Kragen has one near Ardougne, and Lyra looks after a place in north Morytania.",
                    "If you want to grow fruit trees you could try a few places: Catherby and Brimhaven have a couple of fruit tree patches, and I hear that the gnomes are big on that sort of thing.",
                    "Bittercap mushrooms can only be grown in a special patch in Morytania, near the Mort Myre swamp. There the ground is especially dank and suited to growing poisonous fungi.",
                    "There is a special patch for growing Belladonna - I believe it's somewhere near Draynor Manor, where the ground is a tad 'unblessed'.",
                    "Don't just throw away your weeds after you've raked a patch - put them in a compost bin and make some compost.",
                    "Applying compost to a patch will not only reduce the chance that your crops will get diseased, but you will also grow more crops to harvest.",
                    "Supercompost is far better than normal compost, but more expensive to make. You need to rot the right type of item; show me an item, and I'll tell you if it's super-compostable or not.",
                    "Tree seeds must be grown in a plantpot of soil into a sapling, and then transferred to a tree patch to continue growing to adulthood.",
                    "You don't have to buy all your plantpots you know, you can make them yourself on a pottery wheel. If you're a good enough ${
                        if (player!!.isMale) {
                            "craftsman"
                        } else {
                            "craftswoman"
                        }
                    }, that is.",
                    "You can fill plantpots with soil from Farming patches, if you have a gardening trowel.",
                    "Vegetables, hops and flowers are far more likely to grow healthily if you water them periodically.",
                    "The only way to cure a bush or tree of disease is to prune away the diseased leaves with a pair of secateurs. For all other crops I would just apply some plant-cure.",
                    "If you need to be rid of your fruit trees for any reason, all you have to do is chop them down and then dig up the stump.",
                    "You can put up to ten potatoes, cabbages or onions in vegetable sacks, although you can't have a mix in the same sack.",
                    "You can put up to five tomatoes, strawberries, apples, bananas or oranges into a fruit basket, although you can't have a mix in the same basket.",
                    "If you want to make your own sacks and baskets you'll need to use the loom that's near the Farming shop in Falador. If you're a good enough ${
                        if (player!!.isMale) {
                            "craftsman"
                        } else {
                            "craftswoman"
                        }
                    }, that is.",
                    "You can buy all the farming tools from farming shops, which can be found close to the allotments.",
                    "Hops are good for brewing ales. I believe there's a brewery up in Keldagrim somewhere, and I've heard rumours that a place called Phasmatys used to be good for that type of thing. 'Fore they all died, of course.",
                )
                npcl(Chathead.NEUTRAL, advice.random()).also { stage = START_DIALOGUE }
            }
        }
        return true
    }

    private fun handleOffer(player: Player, id: Int) {
        val offer = offers[id] ?: return
        when (stage - id) {
            0 -> npc(offer.message, "Tell you what, I'll sell it to you for ${offer.price} gp if you like.").also { stage++ }
            1 -> showTopics(
                Topic("Yes, that sounds like a fair price.", id + 2, false),
                Topic("No thanks, I can get that much cheaper elsewhere.",END_DIALOGUE,false)
            )
            2 -> {
                if (removeItem(player, Item(Items.COINS_995, offer.price))) {
                    addItemOrDrop(player, offer.itemId)
                } else {
                    sendMessage(player, "You need ${offer.price} gp to pay for that.")
                }
                end()
            }
        }
    }

    private fun openPayGardenerDialogue(player: Player, fPatch: FarmingPatch) {
        end()
        openDialogue(player, FarmerPayOptionDialogue(fPatch.getPatchFor(player)), npc)
    }

    override fun getIds(): IntArray = Farmers.values().map(Farmers::id).toIntArray()
}
