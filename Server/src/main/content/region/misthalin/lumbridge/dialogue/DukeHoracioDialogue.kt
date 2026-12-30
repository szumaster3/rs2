package content.region.misthalin.lumbridge.dialogue

import content.data.Quests

import content.region.misthalin.lumbridge.quest.rune_mysteries.dialogue.DukeHoracioRMDialogue
import content.region.misthalin.lumbridge.quest.lost_tribe.dialogue.DukeHoracioLostTribeDialogue
import content.region.misthalin.varrock.quest.dragon_slayer.DragonSlayer
import content.region.misthalin.varrock.quest.dragon_slayer.dialogue.DukeDragonSlayerDialogue
import core.api.getQuestStage
import core.api.isQuestComplete
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.tools.DIALOGUE_INITIAL_OPTIONS_HANDLE
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Duke Horacio dialogues.
 * @author Ceikry
 */
class DukeHoracioDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if ((
                    getQuestStage(player, Quests.DRAGON_SLAYER.questName) == 100 &&
                    !player.inventory.containsItem(DragonSlayer.SHIELD) &&
                    !player.bank.containsItem(DragonSlayer.SHIELD)
            ) ||
            (
                    getQuestStage(player, Quests.DRAGON_SLAYER.questName) > 0 &&
                            !isQuestComplete(player, Quests.DRAGON_SLAYER.questName)
            )
        ) {
            addOption(Quests.DRAGON_SLAYER.questName, DukeDragonSlayerDialogue(player.questRepository.getStage(Quests.DRAGON_SLAYER.questName)))
        }
        if (!isQuestComplete(player, Quests.THE_LOST_TRIBE.questName) &&
            getQuestStage(player, Quests.THE_LOST_TRIBE.questName) > 0
        ) {
            addOption(
                Quests.THE_LOST_TRIBE.questName,
                DukeHoracioLostTribeDialogue(player.questRepository.getStage(Quests.THE_LOST_TRIBE.questName)),
            )
        }
        if (!sendChoices()) {
            interpreter.sendDialogues(npc, Chathead.HALF_GUILTY, "Greetings. Welcome to my castle.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            DIALOGUE_INITIAL_OPTIONS_HANDLE -> {
                npc("Greetings. Welcome to my castle.")
                loadFile(optionFiles[buttonId - 1])
            }

            0 -> {
                options("Have you any quests for me?", "Where can I find money?")
                stage = 1
            }
            1 ->
                when (buttonId) {
                    1 -> {
                        player(Chathead.HALF_GUILTY, "Have any quests for me?")
                        stage = 20
                    }
                    2 -> {
                        npc(
                            Chathead.HALF_GUILTY,
                            "I hear many of the local people earn money by learning a",
                            "skill. Many people get by in life by becoming accomplished",
                            "smiths, cooks, miners and woodcutters.",
                        )
                        stage = END_DIALOGUE
                    }
                }
            20 -> {
                npc("Let me see...")
                if (!isQuestComplete(player, Quests.RUNE_MYSTERIES.questName)) {
                    loadFile(DukeHoracioRMDialogue(player.questRepository.getStage(Quests.RUNE_MYSTERIES.questName)))
                } else {
                    stage++
                }
            }
            21 -> {
                npc("Nope, I've got everything under control", "in the castle at the moment.")
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = DukeHoracioDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DUKE_OF_LUMBRIDGE_741)
}
