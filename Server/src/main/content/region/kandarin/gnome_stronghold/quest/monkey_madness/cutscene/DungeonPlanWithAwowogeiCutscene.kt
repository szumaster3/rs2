package content.region.kandarin.gnome_stronghold.quest.monkey_madness.cutscene

import core.game.activity.Cutscene
import core.game.component.Component
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import shared.consts.Components
import shared.consts.NPCs

class DungeonPlanWithAwowogeiCutscene(player: Player) : Cutscene(player) {

    override fun setup() {
        setExit(player.location.transform(Location.create(2805, 2760, 0)))
        if (player.settings.isRunToggled) {
            player.settings.toggleRun()
        }
        loadRegion(10895)
        addNPC(NPCs.MM_CARANOCK_1427, 48, 15, Direction.WEST)
        addNPC(NPCs.WAYDAR_1408, 46, 15, Direction.EAST)
        addNPC(NPCs.MM_AWOWOGEI_CUTSCENE_1448, 47, 15, Direction.NORTH)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                fadeToBlack()
                player.interfaceManager.open(Component(Components.QUESTSCROLL_VER3_277))
                for (i in 0..17) {
                    when (i) {
                        9 -> player.packetDispatch.sendString("Meanwhile, somewhere far below the Ape Atoll...", Components.QUESTSCROLL_VER3_277, i)
                        else -> player.packetDispatch.sendString("", Components.QUESTSCROLL_VER3_277, i)
                    }
                }
                teleport(player, 47, 25)
                moveCamera(47, 20)
                rotateCamera(47, 15, 65)
                fadeFromBlack()
                player.interfaceManager.close(Component(Components.QUESTSCROLL_VER3_277))
                timedUpdate(4)
            }
            1 -> dialogueUpdate(NPCs.MM_CARANOCK_1427, Chathead.NEUTRAL, "Good evening, Awowogei.")
            2 -> dialogueUpdate(NPCs.MM_AWOWOGEI_CUTSCENE_1448, Chathead.NEUTRAL, "It is always dark here, Gnome. Why have you asked to see me in private?")
            3 -> dialogueUpdate(NPCs.WAYDAR_1408, Chathead.NEUTRAL, "Caranock and I have a suggestion to make.")
            4 -> dialogueUpdate(NPCs.MM_AWOWOGEI_CUTSCENE_1448, Chathead.NEUTRAL, "Then be quick about it.")
            5 -> dialogueUpdate(NPCs.WAYDAR_1408, Chathead.NEUTRAL, "The foot soldiers of the Royal Guard in your jail...")
            6 -> dialogueUpdate(NPCs.MM_CARANOCK_1427, Chathead.NEUTRAL, "Would it not be easier if they were somehow just to ... die?")
            7 -> dialogueUpdate(NPCs.MM_AWOWOGEI_CUTSCENE_1448, Chathead.NEUTRAL, "Why would I want to do that? Your king would declare war on my island.")
            8 -> dialogueUpdate(NPCs.MM_CARANOCK_1427, Chathead.NEUTRAL, "I assure you he will not. We will lay the blame at the human's feet.")
            9 -> dialogueUpdate(NPCs.MM_CARANOCK_1427, Chathead.NEUTRAL, "Narnode will indeed declare war: not against you, but against humankind.")
            10 -> dialogueUpdate(NPCs.WAYDAR_1408, Chathead.NEUTRAL, "You are of course welcome to your share of the profits.")
            11 -> dialogueUpdate(NPCs.NPC_100_MM_AWOWOGEI_CUTSCENE_3396, Chathead.NEUTRAL, "Intriguing. I have recently secured an alliance with the northern monkeys, which may prove useful.")
            12 -> dialogueUpdate(NPCs.MM_AWOWOGEI_CUTSCENE_1448, Chathead.NEUTRAL, "What would you have me do?")
            13 -> dialogueUpdate(NPCs.MM_CARANOCK_1427, Chathead.NEUTRAL, "Kill the foot soldiers and the rest of the 10th squad. My superior has sent you a few tricks which may prove useful.")
            14 -> dialogueUpdate(NPCs.MM_AWOWOGEI_CUTSCENE_1448, Chathead.NEUTRAL, "Such as?")
            15 -> dialogueUpdate(NPCs.MM_CARANOCK_1427, Chathead.NEUTRAL, "High magic: the ability to summon the entire 10th squad to a single location. And - ")
            16 -> dialogueUpdate(NPCs.MM_AWOWOGEI_CUTSCENE_1448, Chathead.NEUTRAL, "Even those who escaped?")
            17 -> dialogueUpdate(NPCs.MM_CARANOCK_1427, Chathead.NEUTRAL, "Yes. And of course, you will also receive access to one of his 'pets'.")
            18 -> dialogueUpdate(NPCs.MM_CARANOCK_1427, Chathead.NEUTRAL, "You must be careful with these, as you have only one use of each. Ensure you set your trap well - none must survive lest they spread the truth.")
            19 -> dialogueUpdate(NPCs.WAYDAR_1408, Chathead.NEUTRAL, "What of my human?")
            20 -> dialogueUpdate(NPCs.MM_AWOWOGEI_CUTSCENE_1448, Chathead.NEUTRAL, "What human??")
            21 -> dialogueUpdate(NPCs.MM_CARANOCK_1427, Chathead.NEUTRAL, "Ignore ${if (player.isMale) "him" else "her"}. My colleague's official mission was to look after a human in the area, but don't worry: it is probably dead already.")
            22 -> dialogueUpdate(NPCs.MM_AWOWOGEI_CUTSCENE_1448, Chathead.NEUTRAL, "I should hope so, for both of your sakes.")
            23 -> dialogueUpdate(NPCs.MM_AWOWOGEI_CUTSCENE_1448, Chathead.NEUTRAL, "Very well. I shall let you know when I have dealt with the Royal Guard.")
            24 -> dialogueUpdate(NPCs.MM_CARANOCK_1427, Chathead.NEUTRAL, "Good luck, Awowogei.")
            25 -> {
                dialogueUpdate(NPCs.MM_AWOWOGEI_CUTSCENE_1448, Chathead.NEUTRAL, "With success to one of Glough's 'pets', I don't think I'll need it...")
                end {
                    exitLocation = Location.create(2805, 2760, 0)
                }
            }
        }
    }
}
