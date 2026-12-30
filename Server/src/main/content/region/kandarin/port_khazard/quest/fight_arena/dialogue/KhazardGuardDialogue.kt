package content.region.kandarin.port_khazard.quest.fight_arena.dialogue

import content.data.Quests

import core.api.allInEquipment
import core.api.isQuestComplete
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class KhazardGuardDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC

        val hasArmour = allInEquipment(player, Items.KHAZARD_HELMET_74, Items.KHAZARD_ARMOUR_75)
        val hasCompleteFightArena = isQuestComplete(player, Quests.FIGHT_ARENA.questName)

        when{
            hasCompleteFightArena -> npcl(Chathead.FRIENDLY, "It's you! I don't believe it. You beat the General! You are a traitor to the uniform!").also { stage = END_DIALOGUE }
            !hasArmour -> playerl(Chathead.FRIENDLY, "Hi.").also { stage = 7 }
            else -> playerl(Chathead.FRIENDLY, "Hello.")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> when(npc.id){
                NPCs.ARENA_GUARD1_253 -> npcl(Chathead.ASKING, "Can I help you stranger?").also { stage = 14 }
                NPCs.ARENA_GUARD4_256 -> npcl(Chathead.ASKING, "Despicable thieving scum, that was good armour. Did you see anyone around here soldier?").also { stage = 15 }
                else -> npcl(Chathead.FRIENDLY, "I've never seen you around here before!").also { stage++ }
            }
            1 -> playerl(Chathead.FRIENDLY, "Long live General Khazard!").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "Erm.. yes.. soldier, I take it you're new around here?").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "You could say that.").also { stage++ }
            4 -> npcl(Chathead.FRIENDLY, "Khazard died two hundred years ago. However his dark spirit remains in the form of the undead maniac General Khazard.").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY, "Remember he is your master, always watching. Got that newbie?").also { stage++ }
            6 -> playerl(Chathead.FRIENDLY, "Undead, maniac, master. Got it, loud and clear.").also { stage = END_DIALOGUE }

            7 -> when(npc.id){
                NPCs.ARENA_GUARD1_253 -> npcl(Chathead.ANNOYED, "I don't know you stranger. Get off our land.").also { stage = END_DIALOGUE }
                NPCs.ARENA_GUARD3_255 -> npcl(Chathead.ANNOYED, "This area is restricted, leave now!").also { stage = 13 }
                NPCs.ARENA_GUARD4_256 -> npcl(Chathead.ANNOYED, "I don't know who you are. Get out of my house stranger.").also { stage = END_DIALOGUE }
                else -> npcl(Chathead.ANNOYED, "This area is restricted. Leave now! OUT! And don't come back.").also { stage++ }
            }
            8 -> options("I apologise, I stumbled in here by mistake.", "You have no right to tell me where I can and cannot go.").also { stage++ }
            9 -> when (buttonId) {
                1 -> playerl(Chathead.HALF_WORRIED, "I apologise, I stumbled in here by mistake.").also { stage++ }
                2 -> playerl(Chathead.HALF_WORRIED, "You have no right to tell me where I can and cannot go.").also { stage = 11 }
            }
            10 -> npcl(Chathead.FRIENDLY, "Well, don't just stand there - get out of here!").also { stage = END_DIALOGUE }
            11 -> npcl(Chathead.FRIENDLY, "Fair enough. Let's do this the hard way.").also { stage++ }
            12 -> {
                end()
                npc.attack(player)
            }
            13 -> npcl(Chathead.ANGRY, "OUT! And don't come back!").also { stage = END_DIALOGUE }
            14 -> npcl(Chathead.FRIENDLY, "Oh, you're a guard as well. That's ok then. We don't like strangers around here.").also { stage = END_DIALOGUE }
            15 -> playerl(Chathead.SILENT, "Me? No, no one!").also { stage++ }
            16 -> npcl(Chathead.SUSPICIOUS, "Hmmmm").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(
        NPCs.ARENA_GUARD1_253,
        NPCs.ARENA_GUARD2_254,
        NPCs.ARENA_GUARD3_255,
        NPCs.ARENA_GUARD4_256
    )
}
