package content.region.fremennik.jatizso.plugin

import content.region.fremennik.rellekka.npc.FremennikGuardNPC.Companion.WATCH_SHOUTING
import content.region.fremennik.diary.FremennikAchievementDiary
import core.game.diary.DiaryLevel
import core.game.node.entity.player.link.diary.DiaryType
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.system.task.Pulse
import core.game.world.map.Location
import shared.consts.NPCs
import shared.consts.Scenery
import shared.consts.Sounds

class JatizsoPlugin : InteractionListener {

    companion object {
        val GUARDS_CHAT = arrayOf(
            arrayOf("YOU WOULDN'T KNOW HOW TO FIGHT A TROLL IF IT CAME UP AND BIT YER ARM OFF", "YAK LOVERS", "CALL THAT A TOWN? I'VE SEEN BETTER HAMLETS!", "AND YOUR FATHER SMELLED OF WINTERBERRIES!", "WOODEN BRIDGES ARE RUBBISH!", "OUR KING'S BETTER THAN YOUR BURGHER!"),
            arrayOf("YOU WOULDN'T KNOW HOW TO SHAVE A YAK IF YOUR LIFE DEPENDED ON IT", "MISERABLE LOSERS", "YOUR MOTHER WAS A HAMSTER!", "AT LEAST WE HAVE SOMETHING OTHER THAN SMELLY FISH!", "AT LEAST WE CAN COOK!")
        )
        private val gates = mapOf(Scenery.GATE_21403 to Scenery.GATE_21404, Scenery.GATE_21405 to Scenery.GATE_21406)
        val TOWER_GUARDS = intArrayOf(NPCs.GUARD_5490, NPCs.GUARD_5489)
        val GUARDS       = intArrayOf(NPCs.FRIS_R_GUARDIZSO_5491, NPCs.FRIS_R_GUARDIZSO2_5492)
    }

    override fun defineListeners() {
        on(gates.keys.toIntArray(), IntType.SCENERY, "open") { player, node ->
            val scenery = node.asScenery()
            DoorActionHandler.getSecondDoor(scenery)?.let { second ->
                val secondId = gates[second.id] ?: return@on false
                DoorActionHandler.open(scenery, second, gates.getValue(scenery.id), secondId, true, 500, false)
            }
            return@on true
        }

        on(Scenery.BELL_21394, IntType.SCENERY, "ring-bell") { player, _ ->
            playAudio(player, Sounds.STEEL_15)
            sendMessage(player, "You ring the warning bell, but everyone ignores it!")
            return@on true
        }

        on(Scenery.CHEST_21299, IntType.SCENERY, "open") { player, _ ->
            sendPlayerDialogue(player, "I probably shouldn't mess with that.", Chathead.HALF_THINKING)
            return@on true
        }

        on(Scenery.CHEST_21300, IntType.SCENERY, "search") { player, _ ->
            sendPlayerDialogue(player, "I probably shouldn't mess with that.", Chathead.HALF_THINKING)
            return@on true
        }

        setDest(IntType.NPC, NPCs.MAGNUS_GRAM_5488) { _, _ ->
            return@setDest Location.create(2416, 3801, 0)
        }

        on(GUARDS, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, JatizsoGuardDialogue() , node.id)
            return@on true
        }

        on(TOWER_GUARDS, IntType.NPC, "watch-shouting") { player, _ ->
            val local = findLocalNPC(player, NPCs.GUARD_5489) ?: return@on true
            val other = findLocalNPC(player, NPCs.GUARD_5490) ?: return@on true
            if (getAttribute(local, WATCH_SHOUTING, false) || getAttribute(other, WATCH_SHOUTING, false)) return@on true

            lock(player, 200)
            face(local, Location.create(2371, 3801, 2))
            setAttribute(local, WATCH_SHOUTING, true)
            setAttribute(other, WATCH_SHOUTING, true)
            submitIndividualPulse(
                player,
                object : Pulse(4, player, local, other) {
                    private var line = 0

                    override fun pulse(): Boolean {
                        val index = line % 2
                        val message = GUARDS_CHAT[index].getOrNull(line / 2) ?: return true
                        sendChat(if (index == 0) local else other, message)
                        if (line == 0) {
                            finishDiaryTask(
                                player, DiaryType.FREMENNIK, DiaryType.FREMENNIK.levelIndex(DiaryLevel.MEDIUM),
                                FremennikAchievementDiary.Companion.MediumTasks.TOWER_GUARDS_WATCH_SHOUTING_MATCH
                            )
                        }
                        line++
                        return false
                    }

                    override fun stop() {
                        unlock(player)
                        removeAttribute(local, WATCH_SHOUTING)
                        removeAttribute(other, WATCH_SHOUTING)
                        super.stop()
                    }
                },
            )
            return@on true
        }
    }

    inner class JatizsoGuardDialogue : DialogueFile() {
        override fun handle(componentID: Int, buttonID: Int) {
            when(stage) {
                0  -> sendNPCDialogue(player!!, NPCs.FRIS_R_GUARDIZSO_5491, "Are you all right? Leftie?").also { stage++ }
                1  -> sendNPCDialogue(player!!, NPCs.FRIS_R_GUARDIZSO2_5492, "No, I'm on the left.").also { stage++ }
                2  -> sendNPCDialogue(player!!, NPCs.FRIS_R_GUARDIZSO_5491, "Only from your perspective. Someone entering the gate should call you Rightie, right Leftie?").also { stage++ }
                3  -> sendNPCDialogue(player!!, NPCs.FRIS_R_GUARDIZSO2_5492, "Right, Rightie. So you'd be Leftie not Rightie, right?").also { stage++ }
                4  -> sendNPCDialogue(player!!, NPCs.FRIS_R_GUARDIZSO_5491, "That's right Leftie, that's right.").also { stage++ }
                5  -> sendNPCDialogue(player!!, NPCs.FRIS_R_GUARDIZSO2_5492, "Rightie-oh Rightie, or should I call you Leftie?").also { stage++ }
                6  -> sendNPCDialogue(player!!, NPCs.FRIS_R_GUARDIZSO_5491, "No, Rightie's fine Leftie.").also { stage++ }
                7  -> playerl(Chathead.ANGRY, "Aaagh! Enough! If either of you mention left or right in my presence I'll have to scream! Can I come through the gate?").also { stage++ }
                8  -> sendNPCDialogue(player!!, NPCs.FRIS_R_GUARDIZSO2_5492, "Don't let us stop you.").also { stage++ }
                9  -> sendNPCDialogue(player!!, NPCs.FRIS_R_GUARDIZSO_5491, "Yes, head right on in, sir.").also { stage++ }
                10 -> playerl(Chathead.ANGRY, "You said it! You said it! ARRRRRRRRGH!").also { stage++ }
                11 -> end()
            }
        }
    }
}
