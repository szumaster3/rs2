package content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.dialogue

import content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.DesertTreasure
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

private const val FATHER_REUNION_NPC_ID = 1947
private const val MOTHER_REUNION_NPC_ID = 1949

@Initializable
class FatherTrollDialogue(player: Player? = null) : Dialogue(player) {
    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        if (DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) == 3 &&
            getVarbit(player, DesertTreasure.varbitFrozenFather) == 1 &&
            getVarbit(player, DesertTreasure.varbitFrozenMother) == 1
        ) {
            openDialogue(player!!, ChatFatherAndMotherTrollDialogueFile(), npc)
        } else if (DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) == 3 &&
            getVarbit(player, DesertTreasure.varbitFrozenFather) == 1
        ) {
            openDialogue(player, object : DialogueFile() {
                override fun handle(componentID: Int, buttonID: Int) {
                    when (stage) {
                        0 -> npcl(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK2, "Oh thank you! It was really cold in there! But please, you must free my wife as well! Our son is depending on us!").also { stage = END_DIALOGUE }
                    }
                }
            }, npc)
        } else if (DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) == 4) {
            openDialogue(player!!, ChatFatherAndMotherTrollAfterDialogueFile(), npc)
        } else if ((getQuestStage(player, DesertTreasure.questName) == 9 &&
                    DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) >= 5) ||
            getQuestStage(player, DesertTreasure.questName) >= 10
        ) {
            openDialogue(player, object : DialogueFile() {
                override fun handle(componentID: Int, buttonID: Int) {
                    when (stage) {
                        0 -> npcl(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK2, "Thanks again for freeing me from that ice block! I might be a troll, but it was real uncomfortable in there!").also { stage = END_DIALOGUE }
                    }
                }
            }, npc)
        }
        return false
    }

    override fun newInstance(player: Player?): Dialogue {
        return FatherTrollDialogue(player)
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.ICE_TROLL_1943, FATHER_REUNION_NPC_ID, NPCs.FD_TROLL_DAD_1948)
    }
}

@Initializable
class MotherTrollDialogue(player: Player? = null) : Dialogue(player) {
    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        if (DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) == 3 &&
            getVarbit(player, DesertTreasure.varbitFrozenFather) == 1 &&
            getVarbit(player, DesertTreasure.varbitFrozenMother) == 1
        ) {
            openDialogue(player!!, ChatFatherAndMotherTrollDialogueFile(), npc)
        } else if (DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) == 3 &&
            getVarbit(player, DesertTreasure.varbitFrozenMother) == 1
        ) {
            openDialogue(player, object : DialogueFile() {
                override fun handle(componentID: Int, buttonID: Int) {
                    when (stage) {
                        0 -> npcl(NPCs.FD_TROLL_MUM_1950, Chathead.OLD_CALM_TALK2, "Wow, thanks for breaking me out of that ice! But please, my husband is still trapped in there!").also { stage = END_DIALOGUE }
                    }
                }
            }, npc)
        } else if (DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) == 4) {
            openDialogue(player!!, ChatFatherAndMotherTrollAfterDialogueFile(), npc)
        } else if ((getQuestStage(player, DesertTreasure.questName) == 9 &&
                    DesertTreasure.getSubStage(player, DesertTreasure.attributeIceStage) >= 5) ||
            getQuestStage(player, DesertTreasure.questName) >= 10
        ) {
            openDialogue(player, object : DialogueFile() {
                override fun handle(componentID: Int, buttonID: Int) {
                    when (stage) {
                        0 -> npcl(NPCs.FD_TROLL_MUM_1950, Chathead.OLD_CALM_TALK2, "Thanks again for freeing me from that ice block! I don't know what my little snookums would have done without us!").also { stage = END_DIALOGUE }
                    }
                }
            }, npc)
        }
        return false
    }

    override fun newInstance(player: Player?): Dialogue {
        return MotherTrollDialogue(player)
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.ICE_BLOCK_1945, MOTHER_REUNION_NPC_ID, NPCs.FD_TROLL_MUM_1950)
    }
}

class ChatFatherAndMotherTrollDialogueFile : DialogueFile() {
    // We gon do like this as the old way allows to easily jump between npcs.
    override fun handle(componentID: Int, buttonID: Int) {
        if (getQuestStage(player!!, DesertTreasure.questName) != 9 ||
            DesertTreasure.getSubStage(player!!, DesertTreasure.attributeIceStage) !in 3..4 ||
            getVarbit(player!!, DesertTreasure.varbitFrozenFather) != 1 ||
            getVarbit(player!!, DesertTreasure.varbitFrozenMother) != 1
        ) {
            end()
            return
        }
        when (stage) {
            0 -> npcl(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK2, "Phew! Am I glad to be out of that big ice cube! Are you okay too darling?").also { stage++ }
            1 -> npcl(NPCs.FD_TROLL_MUM_1950, Chathead.OLD_CALM_TALK2, "Yes, I thought we were done for! Why ever did that nasty Kamil freeze us up there anyway?").also { stage++ }
            2 -> playerl("He must have been trying to protect his Diamond...").also { stage++ }
            3 -> npcl(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK2, "You mean that diamond I found the other day belonged to him? But why didn't he just ask for it back? It's not like I really want it or anything!").also { stage++ }
            4 -> npcl(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK2, "And how did you know we had that diamond anyway, fleshy?").also { stage++ }
            5 -> playerl("Your son told me. That's why I rescued you, it is very important that I have that diamond...").also { stage++ }
            6 -> npcl(NPCs.FD_TROLL_MUM_1950, Chathead.OLD_CALM_TALK2, "Ooohhhhh, my poor baby! He must have been so worried about us...").also { stage++ }
            7 -> npcl(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK2, "Yes, but he certainly inherited his Dad's smarts!").also { stage++ }
            8 -> npcl(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK2, "If he'd told this fleshy that he had the Diamond and not us, we might never have been rescued!").also { stage++ }
            9 -> playerl("Wait... what? That stupid little troll kid had the diamond all along?").also { stage++ }
            10 -> npcl(NPCs.FD_TROLL_MUM_1950, Chathead.OLD_CALM_TALK2, "Don't you talk about my baby like that!").also { stage++ }
            11 -> npcl(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK2, "Now, now dear, all's well that ends well. We've been freed and this fleshy has certainly earned himself that diamond.").also { stage++ }
            12 -> npcl(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK2, "Let's get out of this terrible place and see our son!").also {
                stage++
                if (DesertTreasure.getSubStage(player!!, DesertTreasure.attributeIceStage) == 3) {
                    DesertTreasure.setSubStage(player!!, DesertTreasure.attributeIceStage, 4)
                }
            }

            13 -> {
                val start = player!!.location
                stopWalk(player!!)
                lock(player!!, 15)
                queueScript(player!!, 0, QueueStrength.SOFT) { stage: Int ->
                    when (stage) {
                        0 -> {
                            if (!player!!.isActive || player!!.location != start ||
                                getQuestStage(player!!, DesertTreasure.questName) != 9 ||
                                DesertTreasure.getSubStage(player!!, DesertTreasure.attributeIceStage) != 4
                            ) return@queueScript stopExecuting(player!!)
                            closeOverlay(player!!)
                            openOverlay(player!!, Components.FADE_TO_BLACK_120)
                            return@queueScript delayScript(player!!, 6)
                        }

                        1 -> {
                            if (!player!!.isActive || player!!.location != start ||
                                getQuestStage(player!!, DesertTreasure.questName) != 9 ||
                                DesertTreasure.getSubStage(player!!, DesertTreasure.attributeIceStage) != 4
                            ) {
                                closeOverlay(player!!)
                                return@queueScript stopExecuting(player!!)
                            }
                            teleport(player!!, Location(2836, 3739, 0))
                            return@queueScript delayScript(player!!, 1)
                        }

                        2 -> {
                            openOverlay(player!!, Components.FADE_FROM_BLACK_170)
                            return@queueScript delayScript(player!!, 6)
                        }

                        3 -> {
                            closeOverlay(player!!)
                            if (player!!.isActive && player!!.location == Location(2836, 3739, 0) &&
                                getQuestStage(player!!, DesertTreasure.questName) == 9 &&
                                DesertTreasure.getSubStage(player!!, DesertTreasure.attributeIceStage) == 4
                            ) {
                                openDialogue(player!!, ChatFatherAndMotherTrollAfterDialogueFile())
                            }
                            return@queueScript stopExecuting(player!!)
                        }

                        else -> return@queueScript stopExecuting(player!!)
                    }
                }
                end()
            }
        }
    }
}

class ChatFatherAndMotherTrollAfterDialogueFile : DialogueFile() {
    // We gon do like this as the old way allows to easily jump between npcs.
    override fun handle(componentID: Int, buttonID: Int) {
        if (stage <= 5 && (getQuestStage(player!!, DesertTreasure.questName) != 9 ||
                DesertTreasure.getSubStage(player!!, DesertTreasure.attributeIceStage) != 4)
        ) {
            end()
            return
        }
        when (stage) {
            0 -> {
                // Substage 4 is persisted only after both parents were freed.
                setVarbit(player!!, DesertTreasure.varbitFrozenFather, 1)
                setVarbit(player!!, DesertTreasure.varbitFrozenMother, 1)
                setVarbit(player!!, DesertTreasure.varbitChildReunite, 4)
                npcl(NPCs.FOURDIAMONDS_TROLL_CHILD_OKAY_1933, Chathead.OLD_CALM_TALK2, "Mommy! Daddy! You're free!")
                stage++
            }
            1 -> npc(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK1, "That's right son, and it's all thanks to this brave", "adventurer here.", "Now, make sure you hand over that diamond he was", "looking for.").also { stage++ }
            2 -> npcl(NPCs.FD_TROLL_DAD_1948, Chathead.OLD_CALM_TALK1, "It has been nothing but trouble for us, let's just get back to our cave and have dinner.").also { stage++ }
            3 -> npcl(NPCs.FD_TROLL_MUM_1950, Chathead.OLD_CALM_TALK2, "That's right son, it's your favorite tonight too! A big plate of raw mackerel!").also { stage++ }
            4 -> npcl(NPCs.FOURDIAMONDS_TROLL_CHILD_OKAY_1933, Chathead.OLD_CALM_TALK2, "RAW MACKEREL! YUMMY!").also { stage++ }
            5 -> npcl(NPCs.FOURDIAMONDS_TROLL_CHILD_OKAY_1933, Chathead.OLD_CALM_TALK1, "Here ya go mister! Thanks for getting my mom and dad away from the bad man!").also {
                stage++
                if (DesertTreasure.getSubStage(player!!, DesertTreasure.attributeIceStage) == 4) {
                    addItemOrDrop(player!!, Items.ICE_DIAMOND_4671)
                    DesertTreasure.setSubStage(player!!, DesertTreasure.attributeIceStage, 100)
                    setVarbit(player!!, DesertTreasure.varbitChildReunite, 5)
                }
            }

            6 -> playerl("Don't worry about it, just as long as I don't have to go back into that blizzard.").also {
                stage = END_DIALOGUE
            }
        }
    }
}