package content.region.kandarin.port_khazard.quest.fight_arena.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.Vars

/**
 * Represents the A Lazy guard dialogue.
 *
 * # Relations
 * - [Fight Arena][content.region.kandarin.port_khazard.quest.fight_arena.FightArena]
 */
class ALazyGuardDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        val guardLocation = npc?.location?.transform(1, 1, 0) ?: return end()
        val questStage = getQuestStage(player!!, Quests.FIGHT_ARENA.questName)
        if (questStage in 50..67 && stage == 0 && getVarbit(player!!, Vars.VARBIT_QUEST_FIGHT_ARENA_LAZY_GUARD_STATE_5627) == 1) {
            stage = 5
        }
        when (questStage) {
            in 0..39 -> npcl(Chathead.DRUNK, "Please, leave me alone. I'm sure the walls never used to sway that much.").also { stage = END_DIALOGUE }
            in 40..49 -> when (stage) {
                0 -> {
                    face(player!!, guardLocation)
                    playerl(Chathead.NEUTRAL, "Long live General Khazard!").also { stage++ }
                }
                1 -> npcl(Chathead.DRUNK, "Erm.. yes.. quite right.").also { stage++ }
                2 -> npcl(Chathead.DRUNK, "Have you come to laugh at the fight slaves? I used to really enjoy it, but after a while they become quite boring. ").also { stage++ }
                3 -> npcl(Chathead.DRUNK, "Now I just want a decent drink. Mind you, too much Khali brew and I'll fall asleep.").also { stage++ }
                4 -> {
                    end()
                    setQuestStage(player!!, Quests.FIGHT_ARENA.questName, 50)
                }
            }

            in 50..67 -> when (stage) {
                0 -> {
                    if (getVarbit(player!!, Vars.VARBIT_QUEST_FIGHT_ARENA_LAZY_GUARD_STATE_5627) == 2) {
                        end()
                        return
                    }
                    if (!allInEquipment(player!!, Items.KHAZARD_HELMET_74, Items.KHAZARD_ARMOUR_75)) {
                        face(player!!, guardLocation)
                        npcl(Chathead.DRUNK, "Go away. Thish areash resh... restricted! We don't like strangersh, 'specially ones who sway. Oooh!").also { stage = END_DIALOGUE }
                    } else if (!inInventory(player!!, Items.KHALI_BREW_77)) {
                        face(player!!, guardLocation)
                        playerl(Chathead.NEUTRAL, "Hello, how's the job?").also { stage++ }
                    } else {
                        face(player!!, guardLocation)
                        playerl(Chathead.FRIENDLY, "Hello again.").also { stage = 2 }
                    }
                }

                1 -> npcl(Chathead.HALF_GUILTY, "Please, leave me alone. I'm sure the walls never used to sway that much.").also { stage = END_DIALOGUE }

                2 -> player(Chathead.HALF_ASKING,"Do you still fancy a drink?").also { stage++ }
                3 -> npcl(Chathead.HALF_GUILTY, "I really shouldn't... oh... ok then just the one.").also { stage++ }
                4 -> {
                    if (!allInEquipment(player!!, Items.KHAZARD_HELMET_74, Items.KHAZARD_ARMOUR_75) || !removeItem(player!!, Items.KHALI_BREW_77)) {
                        end()
                        return
                    }
                    sendItemDialogue(player!!, Item(Items.KHALI_BREW_77), "You hand a bottle of Khali brew to the guard. He takes a mouthful of the drink.").also {
                        setVarbit(player!!, Vars.VARBIT_QUEST_FIGHT_ARENA_LAZY_GUARD_STATE_5627, 1, true)
                        stage = 5
                    }
                }
                5 -> npcl(Chathead.DRUNK, "Blimey this stuff is pretty good. It's not too strong is it?").also { stage++ }
                6 -> playerl(Chathead.HALF_GUILTY, "No, not at all. You'll be fine.").also { stage++ }
                7 -> sendDialogue(player!!, "The guard quickly finishes the rest of the bottle and begins to sway slightly.").also { stage++ }
                8 -> npcl(Chathead.DRUNK, "That is some gooood stuff... yeah... wooh yeah!").also { stage++ }
                9 -> playerl(Chathead.HALF_WORRIED, "Are you alright?").also { stage++ }
                10 -> npcl(Chathead.DRUNK, "Yeesshh, hiccup! Oooh, maybe I sshould relax for a while.").also { stage++ }
                11 -> playerl(Chathead.NEUTRAL, "Good idea. I'll look after the prisoners.").also { stage++ }
                12 -> npcl(Chathead.DRUNK, "Yeesh, yes that shounds reasonable. Here, hiccup', take the keysch. Any trouble, you give... you givem a good beating.").also { stage++ }
                13 -> playerl(Chathead.NEUTRAL, "No problem. I'll keep them in line.").also { stage++ }
                14 -> {
                    end()
                    setVarbit(player!!, Vars.VARBIT_QUEST_FIGHT_ARENA_LAZY_GUARD_STATE_5627, 2, true)
                }
            }

            in 68..99 -> when (stage) {
                0 -> {
                    if (inBank(player!!, Items.KHAZARD_CELL_KEYS_76) && !inInventory(player!!, Items.KHAZARD_CELL_KEYS_76)) {
                        end()
                        sendMessage(player!!, "Your Khazard cell keys are in the bank.")
                    } else if (hasAnItem(player!!, Items.KHAZARD_CELL_KEYS_76).container == null) {
                        face(player!!, guardLocation)
                        playerl(Chathead.HALF_GUILTY, "Hi, er.. I lost the keys.").also { stage = 2 }
                    } else {
                        face(player!!, guardLocation)
                        playerl(Chathead.HALF_ASKING, "Hello, how's the job?").also { stage++ }
                    }
                }

                1 -> npcl(Chathead.DRUNK, "Please, leave me alone. I'm sure the walls never used to sway that much.").also { stage = END_DIALOGUE }
                2 -> npcl(Chathead.DRUNK, "What?! You're foolish...").also { stage++ }
                3 -> npcl(Chathead.DRUNK, "...and I'm drunk. Here, take my spare set.").also { stage++ }
                4 -> {
                    end()
                    if (allInEquipment(player!!, Items.KHAZARD_HELMET_74, Items.KHAZARD_ARMOUR_75) &&
                        hasAnItem(player!!, Items.KHAZARD_CELL_KEYS_76).container == null &&
                        !addItem(player!!, Items.KHAZARD_CELL_KEYS_76)) {
                        sendMessage(player!!, "You need some free inventory space.")
                    }
                }
            }

            100 -> when (stage) {
                0 -> {
                    face(player!!, guardLocation)
                    playerl(Chathead.HALF_ASKING, "Hello, how's the job?").also { stage++ }
                }
                1 -> npcl(Chathead.DRUNK, "Please, leave me alone. I'm sure the walls never used to sway that much.").also { stage++ }
                2 -> end()
            }
        }
    }
}
