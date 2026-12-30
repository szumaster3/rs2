package content.region.asgarnia.port_sarim.dialogue

import content.global.travel.charter_ship.CharterShip
import core.api.sendDialogue
import core.cache.def.impl.ItemDefinition
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Monk Of Entrana dialogue.
 * @author 'Vexia
 * @author Player Name (original EntranaListeners.sail)
 */
class MonkOfEntranaDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        if (player == null || npc == null) return

        val monkLeaveIds = intArrayOf(NPCs.SHIPMONK2_B_2730, NPCs.SHIPMONK2_658, NPCs.SHIPMONK2_C_2731)

        when (stage) {
            0 -> if (npc!!.id in monkLeaveIds) {
                npc(Chathead.HALF_ASKING, "Do you wish to leave holy Entrana?").also { stage = 25 }
            } else {
                npc(Chathead.HALF_ASKING, "Do you seek passage to holy Entrana? If so, you must", "leave your weaponry and armour behind. This is", "Saradomin's will.").also { stage = 1 }
            }
            1 -> showTopics(
                Topic(Chathead.NEUTRAL, "No, not right now.", 10),
                Topic(Chathead.HAPPY, "Yes, okay, I'm ready to go.", 20)
            )
            10 -> npc(Chathead.HAPPY, "Very well.").also { stage = END_DIALOGUE }
            20 -> npc(Chathead.FRIENDLY, "Very well. One moment please.").also { stage++ }
            21 -> sendDialogue(player!!, "The monk quickly searches you.").also { stage++ }
            22 -> if (!ItemDefinition.canEnterEntrana(player)) {
                npc(Chathead.ANGRY, "NO WEAPONS OR ARMOUR are permitted on holy", "Entrana AT ALL. We will not allow you to travel there", "in breach of mighty Saradomin's edict.").also { stage++ }
            } else {
                npc(Chathead.FRIENDLY, "All is satisfactory. You may board the boat now.").also { stage = 24 }
            }
            23 -> npc(Chathead.ANGRY, "Do not try and decieve us again. Come back when you", "have liad down your Zamorakian instruments of death.").also { stage = END_DIALOGUE }
            24 -> {
                end()
                CharterShip.PORT_SARIM_TO_ENTRANA.sail(player!!)
            }
            25 -> showTopics(
                Topic(Chathead.HAPPY, "Yes, I'm ready to go.", 26),
                Topic(Chathead.NEUTRAL, "Not just yet.", END_DIALOGUE)
            )
            26 -> npc(Chathead.HAPPY, "Okay, let's board...").also { stage++ }
            27 -> {
                end()
                CharterShip.ENTRANA_TO_PORT_SARIM.sail(player!!)
            }
        }
    }
}

class TakeBoatDialogue() : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        if (player == null || npc == null) return

        val monkLeaveIds = intArrayOf(NPCs.SHIPMONK2_B_2730, NPCs.SHIPMONK2_658, NPCs.SHIPMONK2_C_2731)

        when (stage) {
            0 -> if (npc!!.id in monkLeaveIds) {
                end()
                CharterShip.ENTRANA_TO_PORT_SARIM.sail(player!!)
            } else {
                if (!ItemDefinition.canEnterEntrana(player)) {
                    npc(
                        Chathead.ANGRY,
                        "NO WEAPONS OR ARMOUR are permitted on holy",
                        "Entrana AT ALL. We will not allow you to travel there",
                        "in breach of mighty Saradomin's edict."
                    ).also { stage++ }
                } else {
                    npc(Chathead.FRIENDLY, "All is satisfactory. You may board the boat now.").also { stage += 2 }
                }
            }
            1 -> npc(Chathead.ANGRY, "Do not try and deceive us again. Come back when you", "have liad down your Zamorakian instruments of death.").also { stage = END_DIALOGUE }
            2 -> {
                end()
                CharterShip.PORT_SARIM_TO_ENTRANA.sail(player!!)
            }
        }
    }
}