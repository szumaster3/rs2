package content.region.kharidian_desert.shantay_pass.dialogue

import content.global.skill.agility.AgilityHandler
import core.api.*
import core.game.node.entity.combat.DeathTask
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.map.path.Pathfinder
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Shantay Guard dialogue.
 * @author Vexia (original ShantayGuard)
 */
@Initializable
class ShantayGuardDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC
        if (args.size == 2) {
            npc("Can I see your Desert Pass please?")
            stage = 13
            return true
        }
        if (npc != null && npc.id != NPCs.SHANTAY_GUARD_837) {
            npc(Chathead.HALF_GUILTY, "Hello there!")
            stage = 0
        } else {
            npc("Go talk to Shantay. I'm on duty and I don't have time", "to talk to the likes of you!")
            stage = 100
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc(Chathead.HALF_GUILTY, "What can I do for you?").also { stage++ }
            1 -> options("I'd like to go into the desert please.", "Nothing thanks.").also { stage++ }
            2 -> when (buttonId) {
                1 -> player(Chathead.HALF_GUILTY, "I'd like to go into the desert please.").also { stage = 10 }
                2 -> end()
            }
            10 -> npc(Chathead.HALF_GUILTY, "Of course!").also { stage++ }
            11 -> if (!player.inventory.containsItem(PASS)) {
                npcl(Chathead.NEUTRAL, "You need a Shantay pass to get through this gate. See Shantay, he will sell you one for a very reasonable price.").also { stage = END_DIALOGUE }
            } else {
                npc("Can I see your Desert Pass please?").also { stage = 13 }
            }
            13 -> if (!player.inventory.containsItem(PASS)) {
                player("Sorry, I don't have one with me.").also { stage = END_DIALOGUE }
            } else {
                sendItemDialogue(player, PASS, "You hand over a Shantay Pass.").also { stage++ }
            }
            14 -> player("Sure, here you go!").also { stage++ }
            15 -> {
                val p = player
                val dest = if (p.location.x < 3304) Location.create(3303, 3117, 0) else Location.create(3305, 3117, 0)
                if (!p.inventory.containsItem(PASS)) {
                    player("Sorry, I don't have one with me.").also { stage = END_DIALOGUE }
                    return true
                }
                end()
                if (!p.location.withinDistance(dest, 5) || p.location.y < 3117) return true
                val path = Pathfinder.find(p, dest, false, Pathfinder.SMART)
                if (!path.isSuccessful || p.locks.isMovementLocked() || p.locks.isInteractionLocked()) return true
                if (p.location != dest) path.walkValidated(p)
                val timeout = path.stepCount + 3
                p.lock(timeout + 1)
                Pulser.submit(object : Pulse(1, p) {
                    private var elapsed = 0
                    override fun pulse(): Boolean {
                        if (p.isTeleporting || DeathTask.isDead(p) || ++elapsed > timeout ||
                            (p.location != dest && !p.walkingQueue.hasPath())) return true
                        if (p.location == dest) {
                            p.unlock()
                            if (p.inventory.remove(PASS)) handleShantayPass(p)
                            else sendMessage(p, "You need a Shantay pass to get through this gate.")
                            return true
                        }
                        return false
                    }
                })
            }
            100 -> sendDialogueLines(player!!, "The guard seems quite bad tempered, probably from having to wear", "heavy armour in this intense heat.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = ShantayGuardDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.SHANTAY_GUARD_837, NPCs.SHANTAY_GUARD_STILL_838)

    companion object {
        private val PASS = Item(Items.SHANTAY_PASS_1854)

        fun handleShantayPass(player: Player) {
            AgilityHandler.walk(
                player,
                -1,
                player.location,
                player.location.transform(0, if (player.location.y > 3116) -2 else 2, 0),
                null,
                0.0,
                null,
            )
        }
    }
}
