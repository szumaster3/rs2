package content.region.morytania.mort_myre.dialogue

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.system.task.Pulse
import core.game.world.map.Location
import shared.consts.Animations
import shared.consts.Graphics

/**
 * Represents the Abidor Crank dialogue.
 */
class AbidorCrankDialogue : DialogueFile() {
    override fun handle(
        componentID: Int,
        buttonID: Int,
    ) {
        when (stage) {
            0 -> npcl(Chathead.WORRIED, "Oh this is no good, you surely will not survive here. Let me take you back.").also { stage++ }

            1 -> {
                end()
                visualize(npc!!, Animations.HUMAN_TELEPORT_OTHER_CASTING_1818, Graphics.TELEPORT_OTHER_CASTING_343)
                sendGraphics(Graphics.TELEPORT_OTHER_IMPACT_342, player!!.location)
                setAttribute(player!!, "teleporting-away", true)
                val traveller = player!!
                val guide = npc!!
                submitWorldPulse(object : Pulse(3) {
                    override fun pulse(): Boolean {
                        if (guide.isActive) poofClear(guide)
                        if (traveller.isActive && traveller.session?.isActive == true && getAttribute(traveller, "teleporting-away", false)) {
                            teleport(traveller, Location.create(3402, 3485, 0))
                        }
                        unlock(traveller)
                        removeAttribute(traveller, "teleporting-away")
                        return true
                    }
                })
            }
        }
    }
}
