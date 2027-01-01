package content.global.skill.agility.courses.werewolf

import content.global.skill.agility.courses.skullball.SkullballCourse.Companion.BALL
import content.global.skill.agility.courses.skullball.SkullballCourse.Companion.clearBall
import content.global.skill.agility.courses.skullball.SkullballCourse.Companion.startBall
import core.api.*
import core.game.dialogue.Chathead
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class SkullballBossDialogue(player: Player? = null) : Dialogue(player) {
    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (!anyInEquipment(player, Items.RING_OF_CHAROS_4202, Items.RING_OF_CHAROS_A_6465)) {
            npc(Chathead.WEREWOLF_ANGRY, "Grrr - you don't belong in here, human!")
            stage = END_DIALOGUE
        } else if (getAttribute<NPC?>(player, BALL, null) != null) {
            options("What are the instructions for using the skullball course?",
                "I seem to have lost my ball - can I have another one?",
                "I give up, I can't do it - take my ball away.")
            stage = 5
        } else {
            options("I would like to do the skullball course.",
                "What are the instructions for the skullball course?")
            stage = 0
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> when (buttonId) {
                1 -> {
                    end()
                    if (hasLevelDyn(player, Skills.AGILITY, 25)) {
                        startBall(player)
                    } else {
                        sendDialogue(player, "You need an Agility level of at least 25 to do this.")
                    }
                }
                2 -> playerl(Chathead.HALF_GUILTY,
                    "What are the instructions for using the skullball course?").also { stage = 1 }
            }
            1 -> npcl(Chathead.WEREWOLF_NORMAL, "The skullball comes out of one of these four spawnholes. Just kick the ball through the middle of each goal, through the skeleton's feet.").also { stage++ }
            2 -> npcl(Chathead.WEREWOLF_NORMAL, "There are 10 goals, which you must complete in order, and one final goal.").also { stage++ }
            3 -> npcl(Chathead.WEREWOLF_NORMAL, "An arrow will point to your ball, just in case lots of people are using the course at the same time as yourself.").also { stage++ }
            4 -> npcl(Chathead.WEREWOLF_NORMAL, "The better your time, the more agility XP you will be awarded. The timer starts when you score your first goal.").also { stage = END_DIALOGUE }
            5 -> when (buttonId) {
                1 -> playerl(Chathead.HALF_ASKING,
                    "What are the instructions for using the skullball course?").also { stage = 1 }
                2 -> npcl(Chathead.WEREWOLF_NORMAL,
                    "No problem, here's another one. You'll have to start from the beginning again, but the timer will be restarted too.").also { stage = 6 }
                3 -> npcl(Chathead.WEREWOLF_NORMAL, "Oh dear, such a defeatist.").also { stage = 7 }
            }
            6 -> {
                end()
                clearBall(player)
                startBall(player)
            }
            7 -> {
                end()
                clearBall(player)
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = SkullballBossDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.WEREWOLF_SKULLBALLBOSS_1660)
}
