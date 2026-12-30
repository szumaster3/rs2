package content.global.activity.wise_old_man_tasks

import core.api.inInventory
import core.api.openDialogue
import core.api.sendNPCDialogue
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import shared.consts.Items
import shared.consts.NPCs

class WomDeliveryPlugin : InteractionListener {
    override fun defineListeners() {
        onUseAnyWith(IntType.NPC, NPCs.WISE_OLD_MAN_2253, NPCs.WISE_OLD_MAN_3820) { player, used, _ ->
            sendNPCDialogue(player, NPCs.WISE_OLD_MAN_2253, WomAssignments.offer(player, used.id), Chathead.HALF_GUILTY)
            return@onUseAnyWith true
        }

        on(Items.OLD_MANS_MESSAGE_5506, IntType.ITEM, "read") { player, _ ->
            WomDeliveryLetters.openLetter(player)
            return@on true
        }

        val recipients = WomDeliveryTasks.values().filter { it.isLetter }.map { it.npcId } + NPCs.RELDO_NORMAL_2661
        onUseWith(IntType.NPC, Items.OLD_MANS_MESSAGE_5506, *recipients.toIntArray()) { player, _, target ->
            handleNpcDelivery(player, target.asNpc())
            return@onUseWith true
        }

        // The High Priest already offers a delivery branch alongside the Holy Grail quest.
        for (id in recipients) {
            if (id == NPCs.HIGH_PRIEST_OF_ENTRANA_216) continue
            on(id, IntType.NPC, "talk-to") { player, node ->
                if (WomDeliveryTasks.current(player)?.addressedTo(id) == true && inInventory(player, Items.OLD_MANS_MESSAGE_5506)) {
                    handleNpcDelivery(player, node.asNpc())
                } else {
                    openDialogue(player, id, node.asNpc())
                }
                return@on true
            }
        }
    }

    companion object {
        fun handleNpcDelivery(player: Player, npc: NPC) {
            val task = WomDeliveryTasks.current(player)
            val (message, chathead) = when {
                task == null -> "Hello traveller, I don't believe the Wise Old Man sent you to me." to Chathead.FRIENDLY
                !task.addressedTo(npc.id) -> "I'm not expecting anything from you." to Chathead.HALF_GUILTY
                !WomAssignments.deliverLetter(player, npc.id) -> "You don't have the Old Man's message with you." to Chathead.HALF_GUILTY
                else -> "A message from the Wise Old Man? Thank you kindly!" to Chathead.HAPPY
            }
            sendNPCDialogue(player, npc.id, message, if (npc.id == NPCs.THURGO_604) Chathead.OLD_NORMAL else chathead)
        }
    }
}
