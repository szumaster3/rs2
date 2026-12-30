package content.region.karamja.brimhaven.dialogue

import content.data.Quests

import content.global.travel.charter_ship.CharterShip
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.Location
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Vexia
 * @author Ported to Kotlin by oftheshire
 */
@Initializable
class CustomsOfficerDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (args.size > 1) {
            if (player.getQuestRepository().isComplete(Quests.PIRATES_TREASURE.questName)) {
                if (inInventory(player, Items.KARAMJAN_RUM_431)) {
                    npc(Chathead.HALF_THINKING,"Aha, trying to smuggle rum are we?").also { stage = 900 }
                    return true
                }
                npc(Chathead.HALF_GUILTY, "Well you've got some odd stuff, but it's all legal. Now", "you need to pay a boarding charge of 30 coins.").also { stage = 121 }
                return true
            }
        }
        npc(Chathead.HALF_ASKING, "Can I help you?")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        val amount = CharterShip.karamjaFare(player!!)
        when (stage) {
            0 -> options("Can I journey on this ship?", "Does Karamja have unusual customs then?").also { stage++ }
            1 -> when (buttonId) {
                1 -> player(Chathead.HALF_ASKING, "Can I journey on this ship?").also { stage = 10 }
                2 -> player(Chathead.HALF_ASKING, "Does Karamja have unusual customs then?").also { stage = 20 }
            }
            10 -> npc(Chathead.HALF_ASKING, "You need to be searched before you can board?").also { stage++ }
            11 -> options("Why?", "Search away, I have nothing to hide.", "You're not putting your hands on my things!").also { stage++ }
            12 -> when (buttonId) {
                1 -> player(Chathead.HALF_ASKING, "Why?").also { stage = 110 }
                2 -> player(Chathead.HALF_GUILTY, "Search away, I have nothing to hide.").also { stage = 120 }
                3 -> player(Chathead.HALF_GUILTY, "You're not putting your hands on my things!").also { stage = 130 }
            }
            20 -> npc(Chathead.HALF_GUILTY, "I'm not that sort of customs officer.").also { stage = END_DIALOGUE }
            110 -> npc(Chathead.HALF_GUILTY, "Because Asgarnia has banned the import of intoxicating", "spirits.").also { stage = END_DIALOGUE }
            120 -> {
                if (inInventory(player, Items.KARAMJAN_RUM_431)) {
                    npc("Aha, trying to smuggle rum are we?").also { stage = 900 }
                    return true
                }
                npc(Chathead.HALF_GUILTY, "Well you've got some odd stuff, but it's all legal. Now", "you need to pay a boarding charge of 30 coins.").also { stage++ }
            }
            121 -> {
                if (amount == 15) {
                    sendNPCDialogue(player, NPCs.CUSTOMS_OFFICER_380, "Hang on a sec, didn't you earn Karamja gloves? I thought I'd seen you helping around the island. You can go on half price, mate.").also { stage++ }
                } else {
                    options("Ok.", "Oh, I'll not bother then.").also { stage = 123 }
                }
            }
            122 -> options("Ok.", "Oh, I'll not bother then.").also { stage++ }
            123 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "Ok.").also { stage = 210 }
                2 -> player(Chathead.HALF_GUILTY, "Oh, I'll not bother then.").also { stage = END_DIALOGUE }
            }
            130 -> npc(Chathead.HALF_GUILTY, "You're not getting on this ship then.").also { stage = END_DIALOGUE }
            210 -> {
                if (inInventory(player, Items.KARAMJAN_RUM_431)) {
                    npc("Aha, trying to smuggle rum are we?").also { stage = 900 }
                    return true
                }
                val charter = when {
                    player.location.getDistance(LOCATIONS[0]) < 40 -> CharterShip.BRIMHAVEN_TO_ARDOUGNE
                    player.location.getDistance(LOCATIONS[1]) < 40 -> CharterShip.MUSA_POINT_TO_PORT_SARIM
                    else -> {
                        end()
                        return true
                    }
                }
                if (!inInventory(player, Items.COINS_995, amount)) {
                    sendMessage(player!!, "You can not afford that.").also { stage = END_DIALOGUE }
                    return true
                }
                if (!removeItem(player, Item(Items.COINS_995, amount))) {
                    sendMessage(player!!, "You can not afford that.").also { stage = END_DIALOGUE }
                    return true
                } else {
                    end()
                    sendMessage(player, "You pay $amount coins and board the ship.")
                    charter.sail(player)
                }
            }
            900 -> player(Chathead.HALF_ASKING, "Umm... it's for personal use?").also { stage = 901 }
            901 -> {
                if (inInventory(player, Items.KARAMJAN_RUM_431)) removeAll(player, Items.KARAMJAN_RUM_431)
                sendMessage(player, "The customs officer confiscates your rum.")
                sendMessage(player, "You will need to find some way to smuggle it off the island...")
                end()
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = CustomsOfficerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.CUSTOMS_OFFICER_380)

    companion object {
        private val LOCATIONS = arrayOf(Location.create(2771, 3227, 0), Location.create(2954, 3147, 0))
    }
}
