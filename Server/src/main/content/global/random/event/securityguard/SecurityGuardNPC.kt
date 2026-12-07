package content.global.random.event.securityguard

import content.global.random.RandomEventNPC
import core.api.*
import core.api.utils.WeightBasedTable
import core.game.dialogue.FaceAnim
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.system.timer.impl.AntiMacro
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Security guard NPC.
 */
class SecurityGuardNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(NPCs.SOS_GUARD_4375) {
    private var timeLeft = 0
    val randomChat = arrayOf("Ah, time I was off now, bye!", "Well, I best be off!")

    override fun init() {
        super.init()
        sendChat("Stop right there " + player.username + "!")
    }

    override fun talkTo(npc: NPC) {

        if (freeSlots(player) == 0) {
            sendPlayerDialogue(player, "I don't have space to take anything from you at the moment.")
            return
        }

        sendNPCDialogueLines(
            player,
            npc.id,
            FaceAnim.OLD_DEFAULT,
            false,
            "My records show you have your recovery questions",
            "set. Here, take this small gift and book and explore the",
            "Stronghold of Security. There's some great rewards to",
            "be had there!"
        )

        AntiMacro.rollEventLoot(player)
            .forEach { addItemOrDrop(player, it.id, it.amount) }

        addItemOrDrop(player, Items.SECURITY_BOOK_9003, 1)
        AntiMacro.terminateEventNpc(player)
    }

    override fun finalizeDeath(killer: Entity?) {
        super.finalizeDeath(killer)
    }

    override fun tick() {
        if (ticksLeft <= 10) {
            ticksLeft = 10
            if (timeLeft <= getWorldTicks()) {
                if (inBorders(player, getRegionBorders(7505))) {
                    sendChat(if (player.isMale) "He" else "She" + " got away!")
                } else {
                    sendChat(randomChat.random())
                }
            }
            AntiMacro.terminateEventNpc(player)
        }
        super.tick()
        if (isActive && player.viewport.currentPlane?.npcs?.contains(this) != true) {
            this.clear()
        }
    }
}
