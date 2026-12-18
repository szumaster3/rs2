package content.global.dialogue

import content.global.plugins.iface.PuppyInterface
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Petshop owner dialogue.
 * @author 'Vexia (original PetshopOwnerTaverly)
 */
@Initializable
class PetshopOwnerDialogue(player: Player? = null) : Dialogue(player) {

    private var dogName: String? = null
    private var puppy: Item? = null

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (args.size == 3) {
            dogName = args[1].toString()
            puppy = Item(args[2] as Int)
            player("No, the $dogName.")
            stage = 699
            return true
        }
        options(
            "Can I see your shop, please?",
            "How much is that puppy in the window?",
            "So, what sorts of pets are available?",
        )
        stage = 1
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            1 -> when (buttonId) {
                1 -> player(Chathead.HAPPY, "Can I see your shop please?").also { stage = 100 }
                2 -> player(Chathead.HALF_ASKING, "How much is that puppy in the window?").also { stage = 200 }
                3 -> player(Chathead.HALF_ASKING, "So, what sorts of pets are available?").also { stage = 300 }
            }

            100 -> {
                end()
                openNpcShop(player, npc.id)
            }

            200 -> npc(Chathead.HALF_ASKING, "The one with the waggly tail?").also { stage++ }
            201 -> {
                end()
                PuppyInterface.open(player, npc)
            }

            300 -> npc(Chathead.FRIENDLY, "Well, here we sell dogs, but we also have supplies for any", "other creatures you might want to raise.").also { stage++ }
            301 -> player(Chathead.HALF_ASKING, "Such as?").also { stage++ }
            302 -> npc(Chathead.FRIENDLY, "Well, we sell nuts. Those can be used to feed squirrels. If", "you want to capture a squirrel, you'll need to use the nuts", "on the trap you set, as the little scamps won't be fooled", "by anything else.").also { stage++ }
            303 -> player(Chathead.FRIENDLY, "I'll bear that in mind.").also { stage++ }
            304 -> npc(Chathead.FRIENDLY, "There are also a number of fabulous and exotic lizards in", "Karamja. Some can be caught easily in a box trap, while", "other will need to be raised from an egg.").also { stage++ }
            305 -> player(Chathead.HAPPY, "Thanks a lot! You've been very helpfull.").also { stage++ }
            306 -> npc(Chathead.HAPPY, "It's always a pleasure to help a fellow animal-lover. Come", "back and visit soon.").also { stage = END_DIALOGUE }
            699 -> npc(Chathead.FRIENDLY, "500 gold.").also { stage++ }
            700 -> player(Chathead.HALF_ASKING, "Isn't that a little steep?").also { stage++ }
            701 -> npc(Chathead.FRIENDLY, "Well, if we gave them away for free then people would", "just buy them and dump them without a care.").also { stage++ }

            702 -> npc(Chathead.FRIENDLY, "Dogs are a big responsibility and should be cared for.").also { stage++ }
            703 -> npc(Chathead.FRIENDLY, "If a person in unwilling to invest 500 coins, then they", "don't deserve to have the puppy in the first place.").also { stage++ }
            704 -> npc(Chathead.HALF_ASKING, "So, do you still want one?").also { stage++ }
            705 -> options("Okay, I'll take the $dogName.", "No thanks.").also { stage++ }
            706 -> when (buttonId) {
                1 -> player(Chathead.FRIENDLY, "Okay, I'll take the $dogName.").also { stage = 707 }
                2 -> end()
            }
            707 -> {
                if (freeSlots(player) == 0) {
                    npc(Chathead.ASKING, "Where are you going to put it, on your head? You can't", "buy a puppy unless you have space to hold it.")
                    sendMessage(player, "You don't have enough inventory space.")
                    end()
                    return true
                }

                val coins = Item(Items.COINS_995, 500)
                val puppyId = puppy?.id ?: return true

                if (!removeItem(player, coins)) {
                    sendMessage(player, "You don't have the required coins in order to do this.")
                    end()
                    return true
                }

                addItem(player, puppyId, 1)
                npc(Chathead.HAPPY, "There you go! I hope you two get on.")
                stage = 708
            }
            708 -> end()
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(
        NPCs.PET_SHOP_OWNER_6750,
        NPCs.PET_SHOP_OWNER_6751,
        NPCs.LORE_PETSHOP_OWNER_YANILLE_6892,
        NPCs.LORE_PETSHOP_OWNER_TAVERLY_6893,
        NPCs.PET_SHOP_OWNER_6898,
    )
}
