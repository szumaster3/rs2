package content.region.fremennik.lunar_isle.dialogue

import content.data.Quests

import content.data.GameAttributes
import content.region.misthalin.draynor.quest.swept_away.plugin.SweptUtils
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author qmqz
 */
@Initializable
class BabaYagaDialogue(player: Player? = null) : Dialogue(player) {

    private fun canEnchant(): Boolean =
        isQuestComplete(player, Quests.SWEPT_AWAY.questName) &&
            inInventory(player, Items.BROOMSTICK_14057) &&
            getDynLevel(player, Skills.MAGIC) >= 73 &&
            !getAttribute(player, GameAttributes.QUEST_SWEPT_AWAY_BABA_YAGA_ENCH_RECEIVED, false)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (canEnchant()) {
            options("Talk about brooms.", "Talk about something else...")
            stage = 20
            return true
        }
        player(Chathead.FRIENDLY, "Hello there.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.ASKING, "Ah, a stranger to our island. How can I help?").also { stage++ }
            1 -> options("Have you got anything to trade?", "It's a very interesting house you have here.", "I'm good thanks, bye.").also { stage++ }
            2 -> when (buttonId) {
                1 -> {
                    end()
                    openNpcShop(player, NPCs.LUNAR_MOONCLAN_BABA_YAGA_4513)
                }
                2 -> playerl(Chathead.ASKING, "It's a very interesting house you have here. Does he have a name?").also { stage = 10 }
                3 -> end()
            }
            10 -> npc(Chathead.FRIENDLY, "Why of course. It's Berty.").also { stage++ }
            11 -> player(Chathead.THINKING, "Berty? Berty the Chicken leg house?").also { stage++ }
            12 -> npc(Chathead.LAUGH, "Yes.").also { stage++ }
            13 -> player(Chathead.ASKING, "May I ask why?").also { stage++ }
            14 -> npcl(Chathead.LAUGH, "It just has that certain ring to it, don't you think? Beeerteeee!").also { stage++ }
            15 -> player(Chathead.HALF_WORRIED, "You're ins...").also { stage++ }
            16 -> npc("Insane? Very.").also { stage = END_DIALOGUE }
            20 -> when (buttonId) {
                1 -> player("Could you enchant this broom for me?").also { stage++ }
                2 -> player(Chathead.FRIENDLY, "Hello there.").also { stage = 0 }
            }
            21 -> npc("Ah, this looks like Maggie's broom. Of course I can", "enchant it for you. Just one moment.").also { stage++ }
            22 -> {
                end()
                if (!canEnchant()) return true
                lock(player, 1)
                visualize(player, -1, SweptUtils.BROOM_ENCHANTMENT_GFX)
                setAttribute(player, GameAttributes.QUEST_SWEPT_AWAY_BABA_YAGA_ENCH_RECEIVED, true)
                sendItemDialogue(player, Items.BROOMSTICK_14057, "You receive 10,338 Magic experience.")
                rewardXP(player, Skills.MAGIC, 10338.0)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = BabaYagaDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.LUNAR_MOONCLAN_BABA_YAGA_4513)
}
