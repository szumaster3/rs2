package content.region.underground.keldagrim.dialogue

import content.data.Quests

import core.api.addItemOrDrop
import core.api.hasRequirement
import core.api.removeItem
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Kjut dialogue.
 */
@Initializable
class KjutDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> npcl(
                Chathead.OLD_DEFAULT,
                "Kebabs! Get your kebabs here! One gold each!",
            ).also { stage++ }

            1 -> showTopics(
                Topic(Chathead.FRIENDLY, "Sure, one kebab please.", 2),
                Topic(Chathead.FRIENDLY, "I'm looking for a drunken dwarf.", 6),
                Topic(Chathead.FRIENDLY, "Do you have any quests?", 17),
            )

            2 -> if (!removeItem(player, Item(Items.COINS_995, 1))) {
                playerl(Chathead.FRIENDLY, "Sure, one kebab please.").also { stage = 3 }
            } else {
                playerl(Chathead.FRIENDLY, "Sure, one kebab please.")
                end()
                addItemOrDrop(player, Items.KEBAB_1971)
            }

            3 -> npcl(Chathead.OLD_ANGRY1, "Yes? Are you going to give me that one gold coin then?").also { stage++ }
            4 -> playerl(Chathead.FRIENDLY, "Sorry, I don't seem to have any money on me.").also { stage++ }
            5 -> npcl(Chathead.OLD_DEFAULT, "The bank is Keldagrim-West. Hurry back!").also { stage = END_DIALOGUE }
            6 -> if (hasRequirement(player, Quests.FORGETTABLE_TALE.questName)) {
                npcl(Chathead.OLD_DEFAULT, "I thought you would know plenty!").also { stage = 14 }
            } else {
                npcl(Chathead.OLD_DEFAULT, "Just go out in the streets, they can't be hard to find!").also { stage = 7 }
            }
            7 -> playerl(Chathead.FRIENDLY, "No, a specific drunken dwarf, he keeps harassing me.").also { stage++ }
            8 -> npcl(Chathead.OLD_DEFAULT, "That's still not very helpful. But let me see. There is one particularly drunken dwarf just to the northeast of here.").also { stage++ }
            9 -> npcl(Chathead.OLD_DEFAULT, "He's scaring away my customers, he says there's something wrong with my kebabs. Quite annoying fellow.").also { stage++ }
            10 -> playerl(Chathead.FRIENDLY, "I don't think that's who I mean.").also { stage++ }
            11 -> npcl(Chathead.OLD_DEFAULT, "Well, he does have a relative who wanders all over Gielinor. Comes back from time to time to buy more kebabs. Don't see him very often though.").also { stage++ }
            12 -> playerl(Chathead.FRIENDLY, "Do you think I'll have any chance of catching him here?").also { stage++ }
            13 -> npcl(Chathead.OLD_DEFAULT, "I think he was back here quite recently, so I doubt he'll be back any time soon.").also { stage = END_DIALOGUE }
            14 -> playerl(Chathead.FRIENDLY, "How do you mean?").also { stage++ }
            15 -> npcl(Chathead.OLD_DEFAULT, "Oh come on! You in the Laughing Miner? The whole city knows about you and your dwarven drinking buddies!").also { stage++ }
            16 -> playerl(Chathead.FRIENDLY, "Right, right.").also { stage = END_DIALOGUE }
            17 -> npcl(Chathead.OLD_DEFAULT, "Not really! I have a steady supply of meat coming in through the carts and I don't really need anything else!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = KjutDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.KJUT_2198)
}
