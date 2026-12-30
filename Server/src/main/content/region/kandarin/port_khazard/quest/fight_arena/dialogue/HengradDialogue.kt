package content.region.kandarin.port_khazard.quest.fight_arena.dialogue

import content.data.Quests

import content.region.kandarin.port_khazard.quest.fight_arena.cutscene.ScorpionFightCutscene
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import shared.consts.NPCs

/**
 * Represents the Hengrad dialogue.
 *
 * # Relations
 * - [Fight Arena][content.region.kandarin.port_khazard.quest.fight_arena.FightArena]
 */
class HengradDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.HENGRAD_263)
        when (getQuestStage(player!!, Quests.FIGHT_ARENA.questName)) {
            in 72..88 ->
                when (stage) {
                    0 -> {
                        findLocalNPC(player!!, NPCs.HENGRAD_263)?.let { face(it, player!!, 1) }
                        npcl(Chathead.AFRAID, "Are you ok stranger?").also { stage++ }
                    }
                    1 -> {
                        findLocalNPC(player!!, NPCs.HENGRAD_263)?.let { face(player!!, it, 1) }
                        playerl(Chathead.FRIENDLY, "I'm fine thanks.").also { stage++ }
                    }
                    2 -> npcl(Chathead.ASKING, " So Khazard got his hand on you too?").also { stage++ }
                    3 -> playerl(Chathead.HALF_WORRIED, " I'm afraid so.").also { stage++ }
                    4 -> npcl(Chathead.FRIENDLY, " If you're lucky you may last as long as me.").also { stage++ }
                    5 -> playerl(Chathead.ASKING, " How long have you been here?").also { stage++ }
                    6 ->
                        npcl(
                            Chathead.FRIENDLY,
                            "I've been in Khazard's prisons ever since I can remember. I was a child when his men kidnapped me. My whole life as been spent killing and fighting, all in the hope that, one day, I might escape.",
                        ).also {
                            stage++
                        }
                    7 -> playerl(Chathead.FRIENDLY, "Don't give up.").also { stage++ }
                    8 -> npcl(Chathead.FRIENDLY, "Thanks friend.").also { stage++ }
                    9 ->
                        npcl(
                            Chathead.SILENT,
                            "Wait... Shhh, the guard is coming. Looks like you'll be going into the arena. Good luck, friend.",
                        ).also {
                            stage++
                        }

                    10 -> {
                        end()
                        setQuestStage(player!!, Quests.FIGHT_ARENA.questName, 88)
                        ScorpionFightCutscene(player!!).start()
                    }
                }
        }
    }
}
