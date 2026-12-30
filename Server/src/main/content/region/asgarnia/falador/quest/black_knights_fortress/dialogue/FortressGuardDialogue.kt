package content.region.asgarnia.falador.quest.black_knights_fortress.dialogue

import core.api.allInEquipment
import core.api.sendChat
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.RegionManager.getLocalNpcs
import core.game.world.map.RegionManager.getObject
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * Represents the Fortress Guard dialogue.
 *
 * # Relations
 * - [Black Knights Fortress][content.region.asgarnia.falador.quest.black_knights_fortress.BlackKnightsFortress]
 * @author 'Vexia
 */
@Initializable
class FortressGuardDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (args.size == 2) {
            npc(Chathead.ANGRY, "Hey! You can't come in here! This is a high security", "military installation!").also { stage = 40 }
            return true
        }
        if (args.size == 3) {
            npc(Chathead.NEUTRAL, "I wouldn't go in there if I were you. Those Black", "Knights are in an important meeting. They said they'd", "kill anyone who went in there!").also { stage = 46 }
            return true
        }

        if (!allInEquipment(player, Items.BRONZE_MED_HELM_1139, Items.IRON_CHAINBODY_1101)) {
            npc(Chathead.ANGRY, "Get lost. This is private property.")
        } else {
            npc(Chathead.FURIOUS, "Hey! Get back on duty!").also { stage = 30 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(Chathead.HALF_GUILTY, "Yes, but I work here!").also { stage++ }
            1 -> npc(Chathead.NEUTRAL, "Well, this is the guards' entrance. I might be new here", "but I can tell you're not a guard.").also { stage++ }
            2 -> player(Chathead.ASKING, "How can you tell?").also { stage++ }
            3 -> npc(Chathead.ANGRY, "You're not even wearing proper guards uniform!").also { stage++ }

            4 -> options("Oh pleeeaase let me in!", "So what is this uniform?").also { stage++ }
            5 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "Oh pleeeaaase let me in!").also { stage = 10 }
                2 -> player(Chathead.ASKING, "So what is this uniform?").also { stage = 20 }
            }
            10 -> npc(Chathead.ANNOYED, "Go away. You're getting annoying.").also { stage = END_DIALOGUE }
            20 -> npc(Chathead.NEUTRAL, "Well you can see me wearing it. It's an iron chainbody", "and a medium bronze helm.").also { stage++ }
            21 -> player(Chathead.HALF_ASKING, "Hmmm... I wonder if I can make that or get some in", "the local towns...").also { stage++ }
            22 -> npc(Chathead.HALF_ASKING, "What was that you muttered?").also { stage++ }
            23 -> player(Chathead.SUSPICIOUS, "Oh, nothing important!").also { stage = END_DIALOGUE }
            30 -> player(Chathead.SUSPICIOUS, "Uh...").also { stage = END_DIALOGUE }

            40 -> options("Yes, but I work here!", "Oh, sorry.", "So who does it belong to?").also { stage++ }
            41 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "Yes, but I work here!").also { stage = 1 }
                2 -> player(Chathead.HALF_GUILTY, "Oh, sorry.").also { stage++ }
                3 -> player(Chathead.ASKING, "So who does it belong to?").also { stage = 44 }
            }

            42 -> npc(Chathead.NEUTRAL, "Don't let it happen again.").also { stage = END_DIALOGUE }
            44 -> npc(Chathead.NEUTRAL, "This fortress belongs to the order of Black Knights", "known as the Kinshra.").also { stage = 45 }
            45 -> player(Chathead.FRIENDLY, "Oh. Okay, thanks.").also { stage = END_DIALOGUE }

            46 -> options("Okay, I won't.", "I don't care. I'm going in anyway.").also { stage++ }
            47 -> when (buttonId) {
                1 -> player(Chathead.NEUTRAL, "Okay, I won't.").also { stage++ }
                2 -> player(Chathead.NEUTRAL, "I don't care. I'm going in anyway.").also { stage = 49 }
            }
            48 -> npc(Chathead.NEUTRAL, "Wise move.").also { stage = END_DIALOGUE }
            49 -> {
                end()
                val door = getObject(0, 3020, 3515, Scenery.DOOR_2338) ?: return true
                if (!DoorActionHandler.handleAutowalkDoor(player, door)) return true
                val npcs = getLocalNpcs(player)
                for (npc in npcs) {
                    if (npc.id == NPCs.AGGRESSIVE_BLACK_KNIGHT_179) {
                        npc.attack(player)
                        sendChat(npc, "Die, intruder!")
                        return true
                    }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(
        NPCs.FORTRESS_GUARD_609,
        NPCs.FORTRESS_GUARD_4603,
        NPCs.FORTRESS_GUARD_4604,
        NPCs.FORTRESS_GUARD_4605,
        NPCs.FORTRESS_GUARD_4606,
    )
}
