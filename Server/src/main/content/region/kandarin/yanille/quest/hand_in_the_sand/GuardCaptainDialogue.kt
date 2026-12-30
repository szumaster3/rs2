package content.region.kandarin.yanille.quest.hand_in_the_sand

import content.data.Quests

import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Handles the Guard Captain dialogue in The Hand in the Sand quest.
 * @author Edith
 */
@Initializable
class GuardCaptainDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val questStage = getQuestStage(player, Quests.THE_HAND_IN_THE_SAND.questName)
        when {
            questStage == 0 -> player(Chathead.FRIENDLY, "Excuse me...")
            questStage == 2 && hasAnItem(player, Items.BEER_SOAKED_HAND_6946).container == null -> player("Hello Sir!").also { stage = 11 }
            questStage >= 2 -> npc(Chathead.OLD_DRUNK_LEFT, "I don' need a hand drinkin me beer, go 'way!").also { stage = 14 }
            !allInInventory(player, Items.BEER_1917, Items.SANDY_HAND_6945) -> npc(Chathead.OLD_DRUNK_LEFT, "Need more beer...").also { stage = END_DIALOGUE }
            else -> player(Chathead.HALF_ASKING, "Sir? I have some more beer for you...").also { stage = 3 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.OLD_DRUNK_LEFT, "I don' need a hand drinkin me beer, go 'way!").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "But...").also { stage++ }
            2 -> npcl(Chathead.OLD_DRUNK_LEFT, "Talk to tha' hand coz thish face ain't lishtnin'!").also { stage = END_DIALOGUE }

            /*
             * The hand in the sand dialogue.
             */

            3 -> player.dialogueInterpreter.sendItemMessage(Items.BEER_1917, "You give the beer to the Guard Captain who takes a", "large gulp.").also {
                if (!removeItem(player, Items.BEER_1917)) {
                    stage = END_DIALOGUE
                } else stage++
            }
            4 -> npcl(Chathead.OLD_DRUNK_LEFT, "Ahh... jus' wha' I need, now, wha' did you wanna know?").also { stage++ }
            5 -> playerl(Chathead.THINKING, "I've come to report that Bert, the sandman, found a hand in the sand pit.").also { stage++ }
            6 -> npc(Chathead.OLD_DRUNK_LEFT, "Lucky for him, means he can get even more work", "done.").also { stage++ }
            7 -> playerl(Chathead.NEUTRAL, "But aren't you going to find out who it ... belonged to?").also { stage++ }
            8 -> {
                player.dialogueInterpreter.sendItemMessage(Items.BEER_SOAKED_HAND_6946, "You hand the... hand... to the Guard Captain, he", "fumbles with it, drops it in his beer, fishes it out and", "hands it back.")
                if (removeItem(player, Items.SANDY_HAND_6945)) {
                    addItemOrDrop(player, Items.BEER_SOAKED_HAND_6946, 1)
                    setQuestStage(player, Quests.THE_HAND_IN_THE_SAND.questName, 2)
                    stage++
                } else stage = END_DIALOGUE
            }
            9 -> npc(Chathead.OLD_DRUNK_LEFT, "Oops, No 'arm done. S'prob'ly a wizard, i's always the", "wizards fault, go ask them, jus' ring the bell outshide the", "guild and talk to the first pointy hatted ninny you shee!").also { stage++ }
            10 -> playerl(Chathead.NEUTRAL, "Err... ok, I'll go ring the bell and talk to a wizard then.").also {
                setQuestStage(player, Quests.THE_HAND_IN_THE_SAND.questName, 2)
                stage = END_DIALOGUE
            }
            11 -> npcl(Chathead.OLD_DRUNK_LEFT, "Go 'way! This pint'sh nearly finished! Unlessh you got more that ish....? Wizards, s'all the wizard's fault...prob'ly that Zavistic one, he'sh the worsht!").also { stage++ }
            12 -> npc(Chathead.OLD_DRUNK_LEFT, "E're, you left this 'and in me beer!").also { stage++ }
            13 -> {
                end()
                sendItemDialogue(player, Items.BEER_SOAKED_HAND_6946, "The Guard Captain fished the hand out of his beer and hands it to you.")
                if (hasAnItem(player, Items.BEER_SOAKED_HAND_6946).container == null) addItemOrDrop(player, Items.BEER_SOAKED_HAND_6946, 1)
            }

            14 -> player(Chathead.THINKING, "But...").also { stage++ }
            15 -> npcl(Chathead.OLD_DRUNK_LEFT, "Talk to tha' hand coz thish face ain't lishtnin'!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = GuardCaptainDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.HANDSAND_GUARD_CAPTAIN_3109)
}
