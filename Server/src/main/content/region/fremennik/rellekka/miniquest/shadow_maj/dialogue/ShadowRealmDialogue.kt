package content.region.fremennik.rellekka.miniquest.shadow_maj.dialogue

import content.region.fremennik.rellekka.miniquest.shadow_maj.GeneralShadow
import core.api.addItemOrDrop
import core.api.hasAnItem
import core.api.inEquipment
import core.api.sendDialogue
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Shadow Realm Ghost dialogue.
 *
 * # Relations
 * - [GeneralShadow]
 */
@Initializable
class ShadowRealmDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        return when {
            !GeneralShadow.hasGhostlySet(player) && !inEquipment(player, Items.RING_OF_VISIBILITY_4657) -> {
                npc("Whoooo wooo Whooooooooo")
                stage = END_DIALOGUE
                true
            }

            !GeneralShadow.isComplete(player) -> {
                sendDialogue(player, "Ghost seems too busy to talk.")
                stage = END_DIALOGUE
                true
            }

            else -> {
                playerl(Chathead.HALF_GUILTY, "I fought a really big ghost dog in here - is he gone now?")
                true
            }
        }
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        val hasShadowSword = hasAnItem(player, Items.SHADOW_SWORD_10858).container != null
        when (stage) {
            0 -> npc("Yes, he is gone from this place.", "You did a great thing removing him.").also { stage++ }
            1 -> if (!hasShadowSword) {
                playerl(Chathead.HALF_GUILTY, "But I lost my shadow sword and I don't know how to get it back.").also { stage++ }
            } else {
                npc("You were well rewarded for you effort.", "But you should leave this place, for it is not wise to tarry.").also { stage = END_DIALOGUE }
            }
            2 -> npc(Chathead.NEUTRAL, "Ah, so that is why you return. I can assist you in that", "and give you another.").also { stage++ }
            3 -> {
                player(Chathead.HALF_ASKING, "Who are you anyway...or were you...?")
                if (!hasShadowSword) addItemOrDrop(player, Items.SHADOW_SWORD_10858)
                stage++
            }
            4 -> npc(Chathead.NEUTRAL, "Who I was does not matter.").also { stage++ }
            5 -> npcl(Chathead.NEUTRAL, "Now, I am a guardian for the Shadow Realm and I am protecting this area from any more disturbances.").also { stage++ }
            6 -> npcl(Chathead.NEUTRAL, "There are those who walk in the Shadow Realm who should not.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.SHADOW_MAJ_GHOST_5572)
}
