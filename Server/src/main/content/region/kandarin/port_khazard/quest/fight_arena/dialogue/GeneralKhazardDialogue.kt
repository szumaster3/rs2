package content.region.kandarin.port_khazard.quest.fight_arena.dialogue

import content.data.Quests

import content.region.kandarin.port_khazard.quest.fight_arena.cutscene.KhazardPrisonCutscene
import content.region.kandarin.port_khazard.quest.fight_arena.npc.GeneralKhazardNPC
import content.region.kandarin.port_khazard.quest.fight_arena.plugin.FightArenaPlugin
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the General Khazard dialogue.
 *
 * # Relations
 * - [Fight Arena][content.region.kandarin.port_khazard.quest.fight_arena.FightArena]
 */
class GeneralKhazardDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.GENERAL_KHAZARD_7551)
        val general = findLocalNPC(player!!, FightArenaPlugin.General.id)
        when (getQuestStage(player!!, Quests.FIGHT_ARENA.questName)) {
            in 68..70 -> when (stage) {
                0 -> npcl(Chathead.FRIENDLY, "Out of the way, guard! I don't tolerate disruption when I'm watching slaves being slaughtered.").also { stage = END_DIALOGUE }
            }
            71 -> when (stage) {
                0 -> {
                    if (allInEquipment(player!!, Items.KHAZARD_HELMET_74, Items.KHAZARD_ARMOUR_75)) {
                        general?.let { face(player!!, it, 1) }
                        sendPlayerDialogue(player!!, "General Khazard?").also { stage = 2 }
                    } else {
                        general?.let { face(player!!, it, 1) }
                        general?.let { face(it, player!!, 1) }
                        sendNPCDialogue(player!!, NPCs.GENERAL_KHAZZARD_7552, "Who dares enter my home? You? A feeble traveller?", Chathead.FRIENDLY).also { stage = 6 }
                    }
                }

                2 -> npcl(Chathead.FRIENDLY, "What do you want guard? I'm a busy man.").also { stage++ }
                3 -> playerl(Chathead.FRIENDLY, "Of course sir.").also { stage++ }
                4 -> npcl(Chathead.FRIENDLY, "In the last two hundred years, I have survived all horrors imaginable. Now it is my turn to cover this land in darkness. One day you shall see, all will quake on hearing my name.").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "Now leave me.").also { stage = END_DIALOGUE }
                6 -> playerl(Chathead.ASKING, "Feeble?!").also { stage++ }
                7 -> npcl(Chathead.FRIENDLY, "Get out! Whoever let you in shall be severely punished for this.").also { stage = END_DIALOGUE }
            }

            72 -> when (stage) {
                0 -> {
                    lockInteractions(player!!, 2)
                    (findLocalNPC(player!!, NPCs.JUSTIN_SERVIL_267) ?: findLocalNPC(player!!, NPCs.JUSTIN_SERVIL_TATTY_7535))?.let {
                        face(player!!, it, 1)
                        face(it, player!!, 1)
                    }
                    sendNPCDialogue(player!!, NPCs.JUSTIN_SERVIL_TATTY_7535, "You saved my life and my son's, I am eternally in your debt brave traveller.").also { stage++ }
                }
                1 -> {
                    general?.let { face(it, player!!, 1) }
                    npcl(Chathead.FRIENDLY, "Haha, well done, well done that was rather entertaining. I am the great General Khazard, and the two men you just 'saved' are my property.").also { stage++ }
                }
                2 -> {
                    general?.let { face(player!!, it, 1) }
                    playerl(Chathead.ANGRY, "They belong to nobody.").also { stage++ }
                }
                3 -> npcl(Chathead.FRIENDLY, "Well, I suppose we could find some arrangement for their freedom... hmmm?").also { stage++ }
                4 -> playerl(Chathead.ASKING, "What do you mean?").also { stage++ }
                5 -> npcl(Chathead.FRIENDLY, "I'll let them go, but you must stay and fight for me. You'll make me double the gold if you manage to last a few fights.").also { stage++ }
                6 -> npcl(Chathead.FRIENDLY, "Guards! Take " + (if (player!!.isMale) "him" else "her") + " to the cells.").also { stage++ }
                7 -> {
                    end()
                    KhazardPrisonCutscene(player!!).start()
                }
            }

            87 -> when (stage) {
                0 -> {
                    general?.let { face(it, player!!) }
                    general?.let { face(player!!, it, 1) }
                    npcl(Chathead.FRIENDLY, "How dare you speak to me, you are a slave of this arena now.").also { stage = END_DIALOGUE }
                }
            }

            91 -> when (stage) {
                0 -> {
                    lockInteractions(player!!, 4)
                    npcl(Chathead.FRIENDLY, "Nooooo! Bouncer! How dare you? You've taken the life of my old friend. Now you'll suffer traveller, prepare to meet your maker.").also { stage++ }
                    general?.let { face(player!!, it, 1) }
                }
                1 -> playerl(Chathead.ANNOYED, "You agreed to let the Servils go if I stayed to fight.").also { stage++ }
                2 -> npcl(Chathead.FRIENDLY, "Indeed. I obviously underestimated you, although you still pale in comparsion to the might of General Khazard.").also { stage++ }
                3 -> npcl(Chathead.FRIENDLY, "You shall see that I am not cowardlly enough to make false promises. They may go.").also { stage++ }
                4 -> npcl(Chathead.FRIENDLY, "You however have coused me much trouble today. You must remain here so that I may at least have the pleasure of killing you myself.").also { stage++ }
                5 -> {
                    end()
                    setQuestStage(player!!, Quests.FIGHT_ARENA.questName, 97)
                    GeneralKhazardNPC.startFight(player!!, FightArenaPlugin.General.location)
                }
            }

            100 -> when (stage) {
                0 -> {
                    general?.let { face(player!!, it, 1) }
                    playerl(Chathead.ANNOYED, "Didn't I kill you?").also { stage++ }
                }

                1 -> {
                    general?.let { face(it, player!!, 1) }
                    npcl(Chathead.FRIENDLY, "You might not believe, it, young one, but you can't kill me.").also { stage = END_DIALOGUE }
                }
            }
            else -> if (stage == 0) {
                npcl(Chathead.FRIENDLY, "Out of the way, guard! I don't tolerate disruption when I'm watching slaves being slaughtered.")
                stage = END_DIALOGUE
            }
        }
    }
}
