package content.region.kandarin.gnome_stronghold.quest.grand_tree.dialogue

import content.data.Quests

import core.api.getAttribute
import core.api.getQuestStage
import core.api.setAttribute
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.tools.END_DIALOGUE

/**
 * Represents the Shipyard Worker dialogue.
 *
 * # Relations
 * [The Grand Tree][content.region.kandarin.quest.grandtree.TheGrandTree]
 */
class ShipyardWorkerDialogueFile : DialogueFile(){
    override fun handle(componentID: Int, buttonID: Int) {
        when(stage){
            0 -> npcl("Hey you! What are you up to?").also {
                if(getQuestStage(player!!, Quests.THE_GRAND_TREE.questName) == 55) {
                    setAttribute(player!!, "/save:grandtree:opt1", false)
                    setAttribute(player!!, "/save:grandtree:opt2", false)
                    setAttribute(player!!, "/save:grandtree:opt3", false)
                }
                stage++
            }
            1 -> playerl("I'm trying to open the gate!").also { stage++ }
            2 -> npcl("I can see that! Why?").also { stage++ }
            3 -> options("I'm from the Ministry of Health and Safety.","Glough sent me.","I'm just looking around.").also { stage++ }
            4 -> when(buttonID){
                1 -> playerl("I'm from the Ministry of Health and Safety.").also { stage = 40}
                2 -> playerl("Glough sent me.").also{ stage = 50 }
                3 -> playerl("I'm just looking around.").also { stage = 11 }
            }
            11 -> npc(Chathead.CALM_TALK,"This ain't a museum! Leave now!").also { stage++ }
            12 -> player("I'll leave when I choose!").also { stage++ }
            13 -> npc(Chathead.ANNOYED,"Well you're not on the list so you're not", "coming in. Go away.").also { stage++ }
            14 -> player("Well I'll just stand here then until you let me in.").also { stage++ }
            15 -> npc(Chathead.ANNOYED,"You do that!").also { stage++ }
            16 -> player(Chathead.ANNOYED,"I will!").also { stage++ }
            17 -> npc(Chathead.HALF_ASKING, "Yeah?").also { stage++ }
            18 -> player(Chathead.ANNOYED,"Yeah!").also { stage++ }
            19 -> npc(Chathead.CALM, "...").also { stage++ }
            20 -> player(Chathead.CALM, "...").also { stage++ }
            21 -> player(Chathead.ASKING, "So are you going to let me in then?").also { stage++ }
            22 -> npcl(Chathead.NEUTRAL,"No.").also { stage++ }
            23 -> playerl(Chathead.NEUTRAL,"...").also { stage++ }
            24 -> npcl(Chathead.NEUTRAL,"...").also { stage++ }
            25 -> player(Chathead.HALF_ASKING, "You bored yet?").also { stage++ }
            26 -> npc(Chathead.NEUTRAL, "No, I can stand here all day.").also { stage++ }
            27 -> player(Chathead.NEUTRAL,"...").also { stage++ }
            28 -> npc(Chathead.NEUTRAL,"...").also { stage++ }
            29 -> player(Chathead.NEUTRAL,"Alright you win. I'll find another way in.").also { stage++ }
            30 -> npc(Chathead.NEUTRAL,"No you won't.").also { stage++ }
            31 -> player(Chathead.HAPPY,"Yes I will.").also { stage++ }
            32 -> npc(Chathead.THINKING,"I'm not starting that again. Maybe if", "I ignore you you'll go away...").also { stage = END_DIALOGUE }
            40 -> npc(Chathead.NEUTRAL,"Never 'erd of 'em.").also { stage++ }
            41 -> player("You will respect my authority!").also { stage++ }
            42 -> npc("Get out of here before I give you a beating!").also { stage = END_DIALOGUE }
            50 -> npc(Chathead.ASKING,"Hmm... really? What for?").also { stage++ }
            51 -> player(Chathead.NEUTRAL,"You're wasting my time! Take me to your superior!").also { stage++ }
            52 -> npc(Chathead.NEUTRAL,"OK. Password.").also { stage++ }
            53 -> options("Ka.","Ko.","Ke.").also { stage++ }
            54 -> when(buttonID){
                1 -> playerl(Chathead.NEUTRAL,"Ka.").also {
                    setAttribute(player!!, "/save:grandtree:opt1", true)
                    stage++
                }
                2 -> playerl(Chathead.NEUTRAL,"Ko.").also { stage++ }
                3 -> playerl(Chathead.NEUTRAL,"Ke.").also { stage++ }
            }
            55 -> options("Lo.","Lu.","Le.").also { stage++ }
            56 -> when(buttonID){
                1 -> player(Chathead.NEUTRAL,"Lo.").also { stage++ }
                2 -> player(Chathead.NEUTRAL,"Lu.").also {
                    setAttribute(player!!, "/save:grandtree:opt2", true)
                    stage++
                }
                3 -> player(Chathead.NEUTRAL,"Le.").also { stage++ }
            }
            57 -> options("Mon.","Min.","Men.").also { stage++ }
            58 -> when(buttonID){
                1 -> player(Chathead.NEUTRAL,"Mon.").also { stage++ }
                2 -> player(Chathead.NEUTRAL,"Min.").also {
                    setAttribute(player!!, "/save:grandtree:opt3", true)
                    stage++
                }
                3 -> player(Chathead.NEUTRAL,"Men.").also { stage++ }
            }

            /*
             * Correct answer Ka-Lu-Min:
             */

            59 -> {
                if(getAttribute(player!!, "/save:grandtree:opt1", false)
                    && getAttribute(player!!, "/save:grandtree:opt2", false)
                    && getAttribute(player!!, "/save:grandtree:opt3", false)
                ) {
                    DoorActionHandler.autowalkFence(
                        player!!,
                        Scenery(2438, Location(2945, 3041, 0)),
                        2438,
                        2439
                    )
                    npc(Chathead.HALF_GUILTY,"Sorry to have kept you.").also { stage = END_DIALOGUE }
                } else {
                    npc(Chathead.HALF_THINKING, "You have no idea!").also { stage = END_DIALOGUE }
                }
            }
        }
    }
}