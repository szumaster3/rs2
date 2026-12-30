package content.region.kandarin.gnome_stronghold.quest.grand_tree.dialogue

import content.data.Quests

import core.api.*
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.GameWorld.settings
import core.game.world.map.Direction
import core.game.world.map.Location
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Charlie dialogue.
 *
 * # Relations
 * [The Grand Tree][content.region.kandarin.gnome_stronghold.quest.grand_tree.TheGrandTree]
 */
@Initializable
class CharlieDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (getQuestStage(player!!, Quests.THE_GRAND_TREE.questName)) {
            46 -> {
                when (stage) {
                    0 ->
                        playerl(
                            Chathead.FRIENDLY,
                            "Tell me. Why would you want to kill the Grand Tree?",
                        ).also { stage++ }

                    1 -> npcl(Chathead.FRIENDLY, "What do you mean?").also { stage++ }
                    2 ->
                        playerl(
                            Chathead.FRIENDLY,
                            "Don't tell me, you just happened to be caught carrying Daconia rocks!",
                        ).also {
                            stage++
                        }

                    3 -> npcl(Chathead.FRIENDLY, "All I know is that I did what I was asked.").also { stage++ }
                    4 -> playerl(Chathead.FRIENDLY, "I don't understand.").also { stage++ }
                    5 ->
                        npcl(
                            Chathead.FRIENDLY,
                            "Glough paid me to go to this gnome on a hill. I gave the gnome a seal and he gave me some Daconia rocks to give to Glough.",
                        ).also {
                            stage++
                        }

                    6 ->
                        npcl(
                            Chathead.FRIENDLY,
                            "I've been doing it for weeks, this time though Glough locked me up here! I just don't understand it.",
                        ).also {
                            stage++
                        }

                    7 -> playerl(Chathead.FRIENDLY, "Sounds like Glough is hiding something.").also { stage++ }
                    8 ->
                        npcl(
                            Chathead.FRIENDLY,
                            "I don't know what he's up to. If you want to find out, you'd better search his home.",
                        ).also {
                            stage++
                        }

                    9 -> playerl(Chathead.FRIENDLY, "OK. Thanks Charlie.").also { stage++ }
                    10 ->
                        npcl(Chathead.FRIENDLY, "Good luck!").also {
                            setQuestStage(player!!, Quests.THE_GRAND_TREE.questName, 47)
                            stage = END_DIALOGUE
                        }
                }
            }

            47 -> {
                when (stage) {
                    0 ->
                        npcl(
                            Chathead.FRIENDLY,
                            "Hello adventurer. Have you figured out what's going on?",
                        ).also { stage++ }

                    1 -> playerl(Chathead.FRIENDLY, "No idea.").also { stage++ }
                    2 ->
                        npcl(
                            Chathead.FRIENDLY,
                            "To get to the bottom of this you'll need to search Glough's home.",
                        ).also {
                            stage =
                                END_DIALOGUE
                        }
                }
            }

            50 -> {
                when (stage) {
                    0 -> npcl(Chathead.FRIENDLY, "So they got you as well?").also { stage++ }
                    1 -> playerl(Chathead.FRIENDLY, "It's Glough! He's trying to cover something up.").also { stage++ }
                    2 ->
                        npcl(
                            Chathead.FRIENDLY,
                            "I shouldn't tell you this adventurer. But if you want to get to the bottom of this you should go and talk to the Karamja Shipyard foreman.",
                        ).also {
                            stage++
                        }

                    3 -> playerl(Chathead.FRIENDLY, "Why?").also { stage++ }
                    4 ->
                        npcl(
                            Chathead.FRIENDLY,
                            "Glough sent me to Karamja to meet him. I delivered a large amount of gold. For what? I don't know. He may be able to tell you what Glough's up to. That's if you can get out of here. You'll find him",
                        ).also {
                            stage++
                        }

                    5 ->
                        npcl(
                            Chathead.FRIENDLY,
                            "in the Karamja Shipyard, east of Shilo Village. Be careful! If he discovers you're not working for Glough, there'll be trouble! The sea men use the password Ka-Lu-Min.",
                        ).also {
                            stage++
                        }

                    6 ->
                        playerl(Chathead.FRIENDLY, "Thanks Charlie!").also {
                            stage = END_DIALOGUE
                            GameWorld.Pulser.submit(
                                object : Pulse(0) {
                                    var count = 0
                                    val npc =
                                        NPC.create(NPCs.GRANDTREE_NARNODE_670, Location.create(2467, 3496, 3), null)

                                    override fun pulse(): Boolean {
                                        when (count) {
                                            0 -> {
                                                npc.init()
                                                lock(player!!, 10)
                                                forceWalk(npc, player!!.location.transform(Direction.EAST, 2), "smart")
                                            }

                                            2 -> {
                                                sendNPCDialogue(
                                                    player!!,
                                                    npc.id,
                                                    "Traveller please accept my apologies! Glough had no right to arrest you! I just think he's scared of humans. Let me get you out of there.",
                                                    Chathead.OLD_DEFAULT,
                                                )
                                            }

                                            4 -> {
                                                DoorActionHandler.handleAutowalkDoor(
                                                    player!!,
                                                    getScenery(2465, 3496, 3)!!,
                                                )
                                                openDialogue(player!!, KingNarnodeUpstairsDialogue(), npc)
                                            }

                                            8 -> {
                                                unlock(player!!)
                                                npc.clear()
                                                setQuestStage(player!!, Quests.THE_GRAND_TREE.questName, 55)
                                                return true
                                            }
                                        }
                                        count++
                                        return false
                                    }
                                },
                            )
                        }
                }
            }

            55 -> {
                if (player!!.hasItem(Item(Items.LUMBER_ORDER_787))) {
                    when (stage) {
                        0 -> playerl(Chathead.FRIENDLY, "How are you doing Charlie?").also { stage++ }
                        1 -> npcl(Chathead.FRIENDLY, "I've been better.").also { stage++ }
                        2 ->
                            playerl(
                                Chathead.FRIENDLY,
                                "Glough has some plan to rule " + settings!!.name + "!",
                            ).also { stage++ }

                        3 -> npcl(Chathead.FRIENDLY, "I wouldn't put it past him, the gnome's crazy!").also { stage++ }
                        4 -> playerl(Chathead.FRIENDLY, "I need some proof to convince the King.").also { stage++ }
                        5 ->
                            npcl(
                                Chathead.FRIENDLY,
                                "Hmm...you could be in luck! Before Glough had me locked up I heard him mention that he'd left his chest keys at his girlfriend's.",
                            ).also {
                                stage++
                            }

                        6 -> playerl(Chathead.FRIENDLY, "Where does she live?").also { stage++ }
                        7 -> npcl(Chathead.FRIENDLY, "Just west of the toad swamp.").also { stage++ }
                        8 ->
                            playerl(Chathead.FRIENDLY, "OK, I'll see what I can find.").also {
                                setQuestStage(player!!, Quests.THE_GRAND_TREE.questName, 60)
                                stage = END_DIALOGUE
                            }
                    }
                } else {
                    when (stage) {
                        0 -> playerl(Chathead.FRIENDLY, "I can't figure this out Charlie!").also { stage++ }
                        1 ->
                            npcl(
                                Chathead.FRIENDLY,
                                "Go and see the foreman in the Karamja jungle, there's a shipyard there, you might find some clues. Don't forget the password is Ka-Lu-Min;",
                            ).also {
                                stage++
                            }

                        2 ->
                            npcl(
                                Chathead.FRIENDLY,
                                "Tf they realise that you're not working for Glough there'll be trouble!",
                            ).also {
                                stage =
                                    END_DIALOGUE
                            }
                    }
                }
            }

            else -> {
                when (stage) {
                    0 -> sendDialogue(player!!, "The prisoner is in no mood to talk.").also { stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GRANDTREE_CHARLIE_673)
}
