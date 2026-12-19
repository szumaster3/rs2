package content.region.misthalin.draynor.wizardstower.dialogue

import content.data.Quests

import content.region.misthalin.draynor.wizardstower.quest.imp.ImpCatcher
import core.api.*
import core.api.utils.PlayerCamera
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.*

/**
 * Represents Wizard Mizgog dialogue.
 *
 * # Relations [Imp Catcher quest][content.region.misthalin.quest.imp.ImpCatcher]
 */
@Initializable
class WizardMizgogDialogue(player: Player? = null) : Dialogue(player) {


    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (getQuestStage(player, Quests.IMP_CATCHER.questName) == 1) {
            npc(Chathead.ASKING, "So how are you doing finding my beads?").also { stage = 15 }
        } else {
            npc(Chathead.CALM_TALK, "What can I do for you, adventurer?")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> showTopics(
                IfTopic(Chathead.HAPPY, "Give me a quest!", 1, getQuestStage(player, Quests.IMP_CATCHER.questName) == 0),
                IfTopic(Chathead.HALF_ASKING, "Got any more quests?", 13, isQuestComplete(player, Quests.IMP_CATCHER.questName)),
                Topic(Chathead.HAPPY,"Do you know any interesting spells you could teach me?", 14, false)
            )

            1 -> npc(Chathead.ASKING, "Give me a quest what?").also { stage++ }
            2 -> showTopics(
                Topic(Chathead.HALF_GUILTY, "Give me a quest please.", 3),
                Topic(Chathead.FRIENDLY, "Give me a quest or else!", 10),
                Topic(Chathead.HAPPY, "Just stop messing around and give me a quest!", 12),
            )

            3 -> npc(Chathead.CALM, "Well seeing as you asked nicely... I could do with some", "help.").also { stage++ }
            4 -> npc(Chathead.HALF_GUILTY, "The wizard Grayzag next door decided he didn't like", "me so he enlisted an army of hundreds of imps.").also { stage++ }
            5 -> npc(Chathead.HALF_GUILTY, "The imps stole all sorts of my things. Most of these", "things I don't really care about, just eggs and balls of", "string and things.").also { stage++ }
            6 -> npc(Chathead.HALF_GUILTY, "But they stole my four magical beads. There was a red", "one, a yellow one, a black one, and a white one.").also { stage++ }
            7 -> npc(Chathead.HALF_GUILTY, "These imps have now spread out all over the kingdom.", "Could you get my beads back for me?").also { stage++ }

            8 -> showTopics(
                Topic(Chathead.HAPPY,"I'll try.", 9),
                Topic(Chathead.NEUTRAL,"I've better things to do than chase imps.", END_DIALOGUE)
            )

            9 -> {
                end()
                npc(Chathead.FRIENDLY, "That's great, thank you.")
                setQuestStage(player, Quests.IMP_CATCHER.questName, 1)
            }

            10 -> npc(Chathead.LAUGH, "Or else what? You'll attack me?").also { stage++ }
            11 -> npc(Chathead.LOUDLY_LAUGHING, "Hahaha!").also { stage = END_DIALOGUE }
            12 -> npc(Chathead.ROLLING_EYES, "Ah now you're assuming I have one to give.").also { stage = END_DIALOGUE }
            13 -> npc(Chathead.WORRIED,"No, everything is good with the world today.").also { stage = END_DIALOGUE }
            14 -> npc(Chathead.HALF_THINKING, "I don't think so, the type of magic I study involves", "years of meditation and research.").also { stage = END_DIALOGUE }
            15 -> {
                when {
                    anyInInventory(player, *ImpCatcher.beads) && !allInInventory(player, *ImpCatcher.beads) -> {
                        player(Chathead.HALF_GUILTY, "I have found some of your beads.").also { stage = 17 }
                    }
                    allInInventory(player, *ImpCatcher.beads) -> {
                        playerl(Chathead.FRIENDLY, "I've got all four beads. It was hard work I can tell you.").also { stage = 18 }
                    }
                    else -> {
                        player(Chathead.SAD, "I've not found any yet.").also { stage++ }
                    }
                }
            }
            16 -> npc(Chathead.HALF_GUILTY, "Well get on with it. I've lost a white bead, a read bead, a", "black bead, and a yellow bead. Go kill some imps!").also { stage = END_DIALOGUE }
            17 -> npc(Chathead.NEUTRAL,"Come back when you have them all. The colour of the", "four beads that I need are red, yellow, black, and white.", "Go chase some imps!").also { stage = END_DIALOGUE }
            18 -> npc(Chathead.HAPPY, "Give them here and I'll check that they really are MY", "beads, before I give you your reward. You'll like it, it's", "an amulet of accuracy.").also { stage++ }
            19 -> sendDialogueLines(player!!, "You give four coloured beads to Wizard Mizgog.").also { stage++ }
            20 -> {
                end()
                if (getQuestStage(player, Quests.IMP_CATCHER.questName) != 1 ||
                    !allInInventory(player, *ImpCatcher.beads)) return false
                val wizard = findLocalNPC(player, NPCs.WIZARD_MIZGOG_706) ?: return false
                if (!player.inventory.remove(*ImpCatcher.beads.map { Item(it) }.toTypedArray())) return false

                lock(player, 12)
                PlayerCamera(player).panTo(3103, 3161, 750, 100)
                PlayerCamera(player).rotateTo(3103, 3161, 4000, 100)
                player!!.pulseManager.run(
                    object : Pulse(1) {
                        var counter = 0
                        override fun pulse(): Boolean {
                            when (counter++) {
                                1 -> {
                                    face(wizard, location(3102, 3163, 2))
                                }
                                2 -> {
                                    animate(wizard, Animations.QIP_IMP_CATCHER_WIZARD_4285)
                                    playAudio(player!!, Sounds.MIZGOG_PLACEBEADS_1632, 0, 0, player.location)
                                }
                                6 -> {
                                    playAudio(player!!, Sounds.CURSE_LIFT_1634, 0, 0, player.location)
                                    replaceScenery(
                                        toReplace = Scenery(shared.consts.Scenery.TABLE_16169, Location(3102, 3163, 2), 10, 1),
                                        with = shared.consts.Scenery.TABLE_16170,
                                        forTicks = 80
                                    )
                                }
                                7 -> sendGraphics(Graphics(shared.consts.Graphics.HEAL_CASTING_84, 92), Location(3102, 3163, 2))
                                12 -> {
                                    PlayerCamera(player).reset()
                                    sendMessage(player!!, "The Wizard hands you an amulet.")
                                    finishQuest(player!!, Quests.IMP_CATCHER.questName)
                                    return true
                                }
                            }
                            return false
                        }
                    }
                )
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = WizardMizgogDialogue(player)
    override fun getIds(): IntArray = intArrayOf(NPCs.WIZARD_MIZGOG_706)
}
