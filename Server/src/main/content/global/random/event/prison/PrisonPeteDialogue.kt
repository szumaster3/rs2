package content.global.random.event.prison

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.system.timer.impl.AntiMacro
import core.game.world.map.Location
import core.tools.END_DIALOGUE
import shared.consts.Animations
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Prison Pete random event dialogue.
 * @author szu
 */
class PrisonPeteDialogue(val dialOpt: Int) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int)
    {
        val energyBarrier = getVarbit(player!!, 1547)
        npc = NPC(NPCs.PRISONPETE_BALLOON_L_3118)

        val ticks = PrisonTimer.getTicksLeft(player!!)
        val hours = ticks / 6000
        val minutes = (ticks % 6000) / 100

        when (dialOpt) {
            1 -> {
                when (stage) {
                    0 -> npc(Chathead.HAPPY, "Great, now you've got a key!", "Bring it to me so I can try it on the door.").also { stage++ }
                    1 -> end().also{
                        PrisonPeteUtils.getKey(player!!)
                    }
                }
            }

            2 -> {
                when (stage) {
                    0 -> {
                        findLocalNPC(player!!, npc!!.id)?.let {
                            face(it, player!!)
                            if (removeItem(player!!, Items.PRISON_KEY_6966)) {
                                npc(Chathead.NOD_YES, "Ooh, thanks! I'll see if it's the right one...")
                                if (energyBarrier == 3) {
                                    npc(Chathead.FRIENDLY, "You did it, you got all the keys right!", "Thank you! You're my friend FOREVER!")
                                    stage = 1
                                } else if (energyBarrier in 1..2) {
                                    npc?.faceLocation(Location.create(2095, 4466, 0))
                                    animate(npc!!, Animations.ALUFT_PLAYER_HANDING_OVER_4540)
                                    npc(Chathead.HAPPY, "Hooray, you got the right one! Now pull the lever again", "and let's get the next lock unlocked.")
                                    stage = 2
                                } else if (getAttribute(player!!, PrisonPeteUtils.POP_KEY_FALSE, false)) {
                                    playJingle(player!!, 149)
                                    npc(Chathead.SAD, "Aww, that was the wrong key! Try the lever again", "to see which balloon you need.")
                                    removeAttribute(player!!, PrisonPeteUtils.POP_KEY_FALSE)
                                    stage = 2
                                }
                            }
                        }
                    }
                    1 -> player(Chathead.NOD_YES, "Let's get out of here before that cat notices.").also { stage = 3 }
                    2 -> end()
                    3 -> {
                        openOverlay(player!!, Components.EADGAR_FADE_TO_BLACK_115)
                        PrisonPeteUtils.cleanup(player!!)
                        queueScript(player!!, 5, QueueStrength.SOFT) {
                            sendMessage(player!!, " ")
                            sendMessage(player!!, "You quickly escape the prison with Pete.")
                            openOverlay(player!!, Components.FADE_FROM_BLACK_170)
                            openDialogue(player!!, PrisonPeteDialogue(3))
                            return@queueScript stopExecuting(player!!)
                        }
                    }
                }
            }

            3 ->  {
                // https://youtu.be/DX5ZVwvMazc?si=ZfeVeFd0agoFCEiZ&t=154
                when (stage) {
                    0 -> npc(Chathead.NOD_YES, "Thanks a lot for your help!", "Here, have a present:").also { stage++ }
                    1 -> player(Chathead.NEUTRAL, "Thanks! See you around!").also { stage++ }
                    2 -> end().also{
                        AntiMacro.rollEventLoot(player!!).forEach {
                        addItemOrDrop(player!!, it.id, it.amount)
                    }}
                }
            }
            0 -> {
                // https://youtu.be/xJA2mNsEYeg?si=58NahFdKeBbDirFE&t=9
                when (stage) {
                    0 -> {
                        setTitle(player!!, 2)
                        sendOptions(player!!, "What would you like to say?", "What is this place?", "How do I get out of here?").also { stage++ }
                    }
                    1 -> when (buttonID) {
                        1 -> player(Chathead.THINKING, "What is this place?").also { stage++ }
                        2 -> player(Chathead.THINKING, "How do I get out of here?", "I can't be held captive by a cat!").also { stage = 6 }
                    }
                    2 -> npc(Chathead.SAD, "Don't You remember? This is ScapeRune's prison.", "Evil Bob caught you and brought you here.").also { stage++ }
                    3 -> player(Chathead.ANNOYED, "What gives him the right to lock me up?", "I demand to see a lawyer! I know my rights!").also { stage++ }
                    4 -> npc(Chathead.SAD, "Evil Bob doesn't care about people's rights.", "He's cruel and utterly merciless. He's a cat.").also { stage++ }
                    5 -> player(Chathead.ANNOYED, "How do I get out of here?", "I can't be held captive by a cat!").also { stage++ }
                    6 -> npc(Chathead.SAD, "Some of these balloon animals have keys in them, and if", "you pull the big lever it tells you which shape animal", "contains the correct key, but I can never find it.").also { stage++ }
                    7 -> npc(Chathead.SAD, "You need to pull the lever to find out which shape", "animal contains the key, then pop that sort of animal to", "get the key.").also { stage++ }
                    8 -> npc(Chathead.SAD, "Bring me any keys you get and", "I'll try them on the doors.").also { stage++ }
                    9 -> player(Chathead.THINKING, "What happens if I get it wrong?").also { stage++ }
                    10 -> npc(Chathead.SAD, "You haven't got a life sentence, so they'll let you out in", "$hours hours $minutes minutes. You should be able to escape", "much faster if you go pull that lever and pop the right", "balloon animals.").also { stage = END_DIALOGUE }
                }
            }
        }
    }
}
