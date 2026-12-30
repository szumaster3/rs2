package content.region.kandarin.camelot.quest.merlins_crystal.dialogue

import content.data.GameAttributes
import content.region.kandarin.camelot.quest.merlins_crystal.npc.BeggarNPC
import core.api.sendDialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.global.action.DoorActionHandler
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Beggar dialogue.
 *
 * # Relations
 * - [Merlin Crystal][content.region.kandarin.camelot.quest.merlins_crystal.MerlinCrystal]
 * @author 'Vexia (original BeggarDialogue)
 * @author Splinter (original BeggarDialogue)
 */
class BeggarDialogueFile(val door: Scenery?) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.LAKE_BEGGAR_252)

        when (stage) {
            0 -> {
                if (player!!.getAttribute(GameAttributes.ATTR_STATE_TALK_BEGGAR, false) == true) {
                    npcl(Chathead.NEUTRAL, "Have you got any bread for me yet?")
                    stage = 30
                } else {
                    npcl(Chathead.SAD, "Please kind sir... my family and I are starving...").also { stage++ }
                }
            }

            1 -> npcl(Chathead.SAD, "Could you find it in your heart to spare me a simple loaf of bread?").also { stage++ }
            2 -> showTopics(
                Topic(Chathead.NEUTRAL, "Yes certainly.", 3),
                Topic(Chathead.NEUTRAL, "No I don't have any bread with me.", 20),
            )
            3 -> {
                player!!.setAttribute(GameAttributes.ATTR_STATE_TALK_BEGGAR, true)
                if (player!!.inventory.contains(Items.BREAD_2309, 1)) {
                    sendDialogue(player!!, "You give the bread to the beggar.")
                    stage++
                } else {
                    playerl(Chathead.NEUTRAL, "... except I don't have any bread on me at the moment...")
                    stage = END_DIALOGUE
                }
            }

            4 -> {
                if (!player!!.inventory.remove(Item(Items.BREAD_2309, 1))) {
                    playerl(Chathead.NEUTRAL, "I don't have any bread on me.")
                    stage = END_DIALOGUE
                    return
                }
                npcl(Chathead.HAPPY, "Thank you very much!")
                stage++
            }

            5 -> {
                transformToLady(player!!)
                sendDialogue(player!!, "The beggar has turned into the Lady of the Lake!")
                stage++
            }

            6 -> {
                npc = NPC(NPCs.LADYOFTHELAKE_250)
                npcl(Chathead.NEUTRAL, "Well done. You have passed my test.")
                stage++
            }

            7 -> {
                npc = NPC(NPCs.LADYOFTHELAKE_250)
                npcl(Chathead.NEUTRAL, "Here is Excalibur, guard it well.")
                stage++
            }

            8 -> {
                if (!player!!.getAttribute(GameAttributes.ATTR_STATE_CLAIM_EXCALIBUR, false)) {
                    core.api.addItemOrDrop(player!!, Items.EXCALIBUR_35)
                    player!!.setAttribute(GameAttributes.ATTR_STATE_CLAIM_EXCALIBUR, true)
                }
                disappearLady(player!!)
                end()
                stage = END_DIALOGUE
            }

            20 -> {
                npcl(Chathead.NEUTRAL, "Well, if you get some, you know where to come.").also { stage++ }
            }

            21 -> {
                player!!.setAttribute(GameAttributes.ATTR_STATE_TALK_BEGGAR, true)
                door?.let { DoorActionHandler.handleAutowalkDoor(player!!, it, Location.create(3015, it.location.y, 0)) }
                end()
                stage = END_DIALOGUE
            }

            30 -> {
                showTopics(
                    Topic(Chathead.NEUTRAL, "Yes, here you go.", 4),
                    Topic(Chathead.NEUTRAL, "No, I still have none.", END_DIALOGUE),
                )
            }
        }
    }

    private fun disappearLady(player: Player) {
        val lady = player.getAttribute<NPC?>(GameAttributes.TEMP_ATTR_LADY, null)
        lady?.clear()
        player.removeAttribute(GameAttributes.TEMP_ATTR_LADY)
    }

    private fun transformToLady(player: Player) {
        val beggar = player.getAttribute<NPC?>(GameAttributes.TEMP_ATTR_BEGGAR, null) ?: return
        beggar.transform(NPCs.LADYOFTHELAKE_250)
        beggar.face(player)

        player.removeAttribute(GameAttributes.TEMP_ATTR_BEGGAR)
        player.setAttribute(GameAttributes.TEMP_ATTR_LADY, beggar)
    }

    fun initBeggar(player: Player) {
        if (player.getAttribute<NPC?>(GameAttributes.TEMP_ATTR_BEGGAR, null)?.isActive == true) return
        val beggar = BeggarNPC(NPCs.LAKE_BEGGAR_252, Location.create(3016, 3247, 0))
        player.setAttribute(GameAttributes.TEMP_ATTR_BEGGAR, beggar)
        beggar.player = player
        beggar.lock()
        beggar.face(player)
        beggar.init()
    }
}
