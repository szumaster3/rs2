package content.region.kharidian_desert.pollnivneach.dialogue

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
 * Represents the Ali The Hag dialogue.
 * @author qmqz
 */
@Initializable
class AliTheHagDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        if (canEnchant()) {
            options("Good day, Ali.", "Could you enchant this broom for me?")
            stage = 10
        } else if (hasRequirement(player, Quests.THE_FEUD.questName)) {
            player("Good day, Hag.").also { stage = 20 }
        } else {
            player(Chathead.FRIENDLY, "Good day, old hag.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.LAUGH, "Old hag indeed! I have a name you know!").also { stage++ }
            1 -> player(Chathead.THINKING, "Let me guess it wouldn't be Ali would it?").also { stage++ }
            2 -> npc(Chathead.ANNOYED, "Well how else would you abbreviate Alice then?", "And no, you can't call me Al!").also { stage++ }
            3 -> npc(Chathead.ASKING, "Now what do you want from the Old hag of Pollnivneach?", "To hex someone? Power, beauty, eternal youth", "or something else drab like that?").also { stage++ }
            4 -> player(Chathead.HALF_GUILTY, "Actually none of those, I'm new in town and", "I just wanted to get to know the locals.").also { stage++ }
            5 -> npc(Chathead.ANNOYED, "I'm busy brewing potions, so if you", "disturb me again without reason,", "I will turn you into a frog!").also { stage++ }
            6 -> player(Chathead.SCARED, "Oh I'm sorry I won't let it happen again.").also { stage = END_DIALOGUE }
            10 -> when (buttonId) {
                1 -> if (hasRequirement(player, Quests.THE_FEUD.questName)) {
                    player("Good day, Hag.").also { stage = 20 }
                } else {
                    player(Chathead.FRIENDLY, "Good day, old hag.").also { stage = 0 }
                }

                2 -> player("Could you enchant this broom for me?").also { stage = 25 }
            }

            20 -> npcl(Chathead.HALF_GUILTY, "Good day to you too, Blockhead.").also { stage++ }
            21 -> npcl(Chathead.HALF_GUILTY, "Now what do you want from the old hag of Pollnivneach? Hexes? Curses? Eternal youth? Poisons? You name it, I can brew it.").also { stage++ }
            22 -> playerl(Chathead.HALF_GUILTY, "Actually I don't want any of that stuff, I'm new in town and I wanted to get to know the locals.").also { stage++ }
            23 -> npcl(Chathead.HALF_GUILTY, "I'm busy brewing potions, so if you disturb me again without reason, I will turn you into a frog!").also { stage++ }
            24 -> playerl(Chathead.HALF_GUILTY, "Sorry! I won't let it happen again.").also { stage = END_DIALOGUE }
            25 -> npc("Ah, this is Maggie's broom, is it? Yes, I can enchant it", "for you. Just one moment").also { stage++ }
            26 -> {
                end()
                if (!canEnchant()) return true
                lock(player, 1)
                visualize(player, -1, SweptUtils.BROOM_ENCHANTMENT_GFX)
                setAttribute(player, GameAttributes.QUEST_SWEPT_AWAY_ALI_THE_HAG_ENCH_RECEIVED, true)
                sendItemDialogue(player, Items.BROOMSTICK_14057, "You receive 1,997 Magic experience.")
                rewardXP(player, Skills.MAGIC, 1997.0)
            }
        }
        return true
    }

    private fun canEnchant(): Boolean =
        isQuestComplete(player, Quests.SWEPT_AWAY.questName) &&
            getDynLevel(player, Skills.MAGIC) >= 33 &&
            inInventory(player, Items.BROOMSTICK_14057) &&
            !getAttribute(player, GameAttributes.QUEST_SWEPT_AWAY_ALI_THE_HAG_ENCH_RECEIVED, false)

    override fun newInstance(player: Player?): Dialogue = AliTheHagDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FEUD_HAG_1871)
}
