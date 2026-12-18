package content.region.fremennik.rellekka.dialogue

import content.data.Quests
import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.NPCs

/**
 * Represents the Lokar Searunner dialogue.
 * @author Vexia
 */
@Initializable
class LokarSearunnerDialogue(player: Player? = null) : Dialogue(player) {

    private var atCove = false

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        atCove = npc.location.regionId == COVE.regionId
        if (!atCove && npc.location.regionId != RELLEKKA.regionId) return false
        when (atCove) {
            false -> if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                player("Hello there.")
            } else {
                options("Hi Lokar, can you take me back to your ship?", "It seems you've been charming Pauline Polaris.")
            }
            true -> if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                player("Hello there.")
            } else {
                player("Hello again Lokar.")
            }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (atCove) {
            true -> when (stage) {
                0 -> {
                    if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                        npcl(Chathead.ANNOYED, "Don't talk to me outerlander! I don't have time for the likes of you!")
                        stage = 40
                    } else {
                        npcl(Chathead.FRIENDLY, "Hi again ${player.getAttribute("fremennikname", "fremmyname") ?: "outerlander"}! What can I do for you?")
                        stage = 2
                    }
                }

                2 -> options("Can you take me back to Rellekka?", "It seems you've been charming Pauline Polaris.", "Nothing, thanks.").also { stage++ }
                3 -> when (buttonId) {
                    1 -> playerl(Chathead.FRIENDLY, "Can you take me back to Rellekka please?").also { stage++ }
                    2 -> playerl(Chathead.FRIENDLY, "It seems you've been charming Pauline Polaris.").also { stage = 8 }
                    3 -> playerl(Chathead.FRIENDLY, "Nothing thanks! I just saw you here and thought I'd say hello!").also { stage = 43 }
                }
                4 -> npcl(Chathead.FRIENDLY, "Hey, if you want to go back to Loserville with the Loser Gang, who am I to stop you?").also { stage++ }
                5 -> {
                    end()
                    travel(player, RELLEKKA)
                    return true
                }
                6 -> npcl(Chathead.FRIENDLY, "You are possibly the most indecisive person I have ever met...").also { stage++ }
                7 -> playerl(Chathead.FRIENDLY, "Well, 'bye then.").also { stage = END_DIALOGUE }
                8 -> npcl(Chathead.FRIENDLY, "What did you say?").also { stage = 10 }
                10 -> playerl(Chathead.FRIENDLY, "Sorry. I mean, she was, erm, telling me a little about your business deal with her farm.").also { stage++ }
                11 -> npcl(Chathead.FRIENDLY, "Oh. Right.").also { stage++ }
                12 -> npcl(Chathead.FRIENDLY, "So...").also { stage++ }
                13 -> npcl(Chathead.FRIENDLY, "Did she say much about me?").also { stage++ }
                14 -> playerl(Chathead.FRIENDLY, "Not really.").also { stage++ }
                15 -> npcl(Chathead.FRIENDLY, "Oh.").also { stage++ }
                16 -> playerl(Chathead.FRIENDLY, "She said you'd got the seeds from the Jade Vine and that she was making it into livid.").also { stage++ }
                17 -> npcl(Chathead.FRIENDLY, "Yeah, it stands for Lokar's Infernal Vine of Incredible Death!").also { stage++ }
                18 -> npcl(Chathead.FRIENDLY, "Muahahaha!").also { stage++ }
                19 -> playerl(Chathead.FRIENDLY, "Why am I not surprised.").also { stage++ }
                20 -> npcl(Chathead.FRIENDLY, "I stole them from that nuts Papa Mambo. Wasn't sure what to do with the seeds at the time, they just seemed valuable.").also { stage++ }
                21 -> npcl(Chathead.FRIENDLY, "Then, when I was at Lunar Isle, I remembered Pauline and wondered if she might be able to turn it into something truly deadly. Not that I said that to her, obviously.").also { stage++ }
                22 -> playerl(Chathead.FRIENDLY, "Obviously.").also { stage++ }
                23 -> npcl(Chathead.FRIENDLY, "I told her they could be used to help protect the people of Rellekka.").also { stage++ }
                24 -> playerl(Chathead.FRIENDLY, "So, you lied?").also { stage++ }
                25 -> npcl(Chathead.FRIENDLY, "Well...at first. Afterwards, I was pleased to find that Brundt would actually pay a hefty fee to get hold of them. Gullible idiot.").also { stage++ }
                26 -> playerl(Chathead.FRIENDLY, "I think Pauline would be very disappointed to hear that.").also { stage++ }
                27 -> npcl(Chathead.FRIENDLY, "Hey, don't you go telling her!").also { stage++ }
                28 -> playerl(Chathead.FRIENDLY, "Okay, okay!").also { stage++ }
                29 -> playerl(Chathead.FRIENDLY, "It's probably for the best. She might shut the whole enterprise down.").also { stage++ }
                30 -> playerl(Chathead.FRIENDLY, "Exactly!").also { stage++ }
                31 -> npcl(Chathead.FRIENDLY, "And, erm, then I won't have my deal with Brundt.").also { stage++ }
                32 -> playerl(Chathead.FRIENDLY, "Of course that's the reason.").also { stage++ }
                33 -> options("Well, Pauline is probably itching to see you again.", "Maybe you should leave Pauline alone.").also { stage++ }
                34 -> when (buttonId) {
                    1 -> player("Well, Pauline is probably itching to see you again.").also { stage++ }
                    2 -> player("Maybe you should leave Pauline alone.").also { stage = 37 }
                }
                35 -> playerl(Chathead.FRIENDLY, "Go visit her soon.").also { stage++ }
                36 -> npcl(Chathead.FRIENDLY, "Okay. Maybe I will.").also { stage = END_DIALOGUE }
                37 -> npcl(Chathead.FRIENDLY, "Why?").also { stage++ }
                38 -> playerl(Chathead.FRIENDLY, "She's not used to your ways. It will only spell trouble.").also { stage++ }
                39 -> npcl(Chathead.FRIENDLY, "Don't worry yourself. Luckily for me, you can't decide what I do.").also { stage = END_DIALOGUE }
                40 -> player("What makes you say that?").also { stage++ }
                41 -> if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                    npcl(Chathead.FRIENDLY, "You've experience yet to gain. Especially in keeping with the Fremenniks and their trials!").also { stage++ }
                } else {
                    npcl(Chathead.NEUTRAL, "Only people who've travelled on quests far from here can talk to me!").also { stage++ }
                }
                42 -> player("Oh.").also { stage = END_DIALOGUE }
                43 -> npcl(Chathead.FRIENDLY, "Hey, I knew you seemed cool when I met you ${player.getAttribute("fremennikname", "fremmyname") ?: "outerlander"}!").also { stage++ }
                44 -> end()
            }

            false -> when (stage) {
                0 -> {
                    if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                        npcl(Chathead.ANNOYED, "Don't talk to me outerlander! I don't have time for the likes of you!")
                        stage = 41
                    } else {
                        when (buttonId) {
                            1 -> {
                                player("Hi Lokar, can you take me back to your ship?")
                                stage = 3
                            }

                            2 -> {
                                player("It seems you've been charming Pauline Polaris.")
                                stage = 8
                            }
                        }
                    }
                }
                3 -> npcl(Chathead.FRIENDLY, "Sheesh! Make your mind up, lady, I'm not a taxi service! Do you want to go or not?").also { stage++ }
                4 -> options("Yes please.", "No thanks.").also { stage++ }
                5 -> when (buttonId) {
                    1 -> player("Yes please.").also { stage = 40 }
                    2 -> player("No thanks. I've changed my mind.").also { stage = 6 }
                }
                6 -> npcl(Chathead.FRIENDLY, "You are possibly the most indecisive person I have ever met...").also { stage++ }
                7 -> playerl(Chathead.FRIENDLY, "Well, 'bye then.").also { stage = END_DIALOGUE }
                8 -> npcl(Chathead.FRIENDLY, "What did you say?").also { stage = 10 }
                10 -> playerl(Chathead.FRIENDLY, "Sorry. I mean, she was, erm, telling me a little about your business deal with her farm.").also { stage++ }
                11 -> npcl(Chathead.FRIENDLY, "Oh. Right.").also { stage++ }
                12 -> npcl(Chathead.FRIENDLY, "So...").also { stage++ }
                13 -> npcl(Chathead.FRIENDLY, "Did she say much about me?").also { stage++ }
                14 -> playerl(Chathead.FRIENDLY, "Not really.").also { stage++ }
                15 -> npcl(Chathead.FRIENDLY, "Oh.").also { stage++ }
                16 -> playerl(Chathead.FRIENDLY, "She said you'd got the seeds from the Jade Vine and that she was making it into livid.").also { stage++ }
                17 -> npcl(Chathead.FRIENDLY, "Yeah, it stands for Lokar's Infernal Vine of Incredible Death!").also { stage++ }
                18 -> npcl(Chathead.FRIENDLY, "Muahahaha!").also { stage++ }
                19 -> playerl(Chathead.FRIENDLY, "Why am I not surprised.").also { stage++ }
                20 -> npcl(Chathead.FRIENDLY, "I stole them from that nuts Papa Mambo. Wasn't sure what to do with the seeds at the time, they just seemed valuable.").also { stage++ }
                21 -> npcl(Chathead.FRIENDLY, "Then, when I was at Lunar Isle, I remembered Pauline and wondered if she might be able to turn it into something truly deadly. Not that I said that to her, obviously.").also { stage++ }
                22 -> playerl(Chathead.FRIENDLY, "Obviously.").also { stage++ }
                23 -> npcl(Chathead.FRIENDLY, "I told her they could be used to help protect the people of Rellekka.").also { stage++ }
                24 -> playerl(Chathead.FRIENDLY, "So, you lied?").also { stage++ }
                25 -> npcl(Chathead.FRIENDLY, "Well...at first. Afterwards, I was pleased to find that Brundt would actually pay a hefty fee to get hold of them. Gullible idiot.").also { stage++ }
                26 -> playerl(Chathead.FRIENDLY, "I think Pauline would be very disappointed to hear that.").also { stage++ }
                27 -> npcl(Chathead.FRIENDLY, "Hey, don't you go telling her!").also { stage++ }
                28 -> playerl(Chathead.FRIENDLY, "Okay, okay!").also { stage++ }
                29 -> playerl(Chathead.FRIENDLY, "It's probably for the best. She might shut the whole enterprise down.").also { stage++ }
                30 -> playerl(Chathead.FRIENDLY, "Exactly!").also { stage++ }
                31 -> npcl(Chathead.FRIENDLY, "And, erm, then I won't have my deal with Brundt.").also { stage++ }
                32 -> playerl(Chathead.FRIENDLY, "Of course that's the reason.").also { stage++ }
                33 -> options("Well, Pauline is probably itching to see you again.", "Maybe you should leave Pauline alone.").also { stage++ }
                34 -> when (buttonId) {
                    1 -> player("Well, Pauline is probably itching to see you again.").also { stage++ }
                    2 -> player("Maybe you should leave Pauline alone.").also { stage = 37 }
                }
                35 -> playerl(Chathead.FRIENDLY, "Go visit her soon.").also { stage++ }
                36 -> npcl(Chathead.FRIENDLY, "Okay. Maybe I will.").also { stage = END_DIALOGUE }
                37 -> npcl(Chathead.FRIENDLY, "Why?").also { stage++ }
                38 -> playerl(Chathead.FRIENDLY, "She's not used to your ways. It will only spell trouble.").also { stage++ }
                39 -> npcl(Chathead.FRIENDLY, "Don't worry yourself. Luckily for me, you can't decide what I do.").also { stage = END_DIALOGUE }
                40 -> {
                    end()
                    travel(player, COVE)
                    return true
                }

                41 -> player("What makes you say that?").also { stage++ }
                42 -> if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                    npcl(Chathead.FRIENDLY, "You've experience yet to gain. Especially in keeping with the Fremenniks and their trials!").also { stage++ }
                } else {
                    npcl(Chathead.NEUTRAL, "Only people who've travelled on quests far from here can talk to me!").also { stage++ }
                }
                43 -> player("Oh.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    companion object {
        private val RELLEKKA = Location(2621, 3687, 0)
        private val COVE = Location(2213, 3794, 0)

        fun travelFrom(player: Player, regionId: Int) {
            if (!isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) return
            when (regionId) {
                RELLEKKA.regionId -> travel(player, COVE)
                COVE.regionId -> travel(player, RELLEKKA)
            }
        }

        private fun travel(
            player: Player,
            location: Location,
        ) {
            if (!hasRequirement(player, Quests.LUNAR_DIPLOMACY.questName)) return
            player.lock()
            Pulser.submit(
                object : Pulse(1, player) {
                    var counter = 0

                    override fun pulse(): Boolean {
                        when (counter++) {
                            1 -> openOverlay(player, Components.EADGAR_FADE_TO_BLACK_115)
                            3 -> setMinimapState(player, 2)
                            4 -> teleport(player, location)
                            5 -> {
                                unlock(player)
                                setMinimapState(player, 0)
                                closeInterface(player)
                                closeOverlay(player)
                                return true
                            }
                        }
                        return false
                    }
                },
            )
        }
    }

    override fun newInstance(player: Player?): Dialogue = LokarSearunnerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.LOKAR_SEARUNNER_413, NPCs.LOKAR_SEARUNNER_406, NPCs.LOKAR_SEARUNNER_4537)
}
