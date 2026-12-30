package content.region.asgarnia.burthorpe.warriors_guild.dialogue

import core.api.hasSpaceFor
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.NPCs

class ClaimTokenDialogue(private val npcId: NPC) : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        npc = npcId

        val amount = player!!.getSavedData().activityData.warriorGuildTokens
        val faceAnimation = if (npc!!.id == NPCs.WARGUILD_GAMFRED_4287) Chathead.CHILD_NORMAL else Chathead.HALF_GUILTY
        when (stage) {
            0 -> player("May I claim my tokens please?").also { stage++ }
            1 -> if (amount < 1) {
                npc(faceAnimation, "I'm afraid you have not earned any tokens yet. Try", "some of the activities around the guild to earn some.")
                stage = 3
            } else {
                npc(faceAnimation, "Of course! Here you go, you've earned $amount tokens!")
                stage++
            }

            2 -> {
                val item = Item(Items.WARRIOR_GUILD_TOKEN_8851, amount)
                val p = player ?: return
                if (amount <= 0 || !hasSpaceFor(p, item) || !p.inventory.add(item)) {
                    player("Sorry, I don't seem to have enough inventory space.")
                } else {
                    p.savedData.activityData.warriorGuildTokens = 0
                    player("Thanks!")
                }
                stage++
            }

            3 -> end()
        }
    }
}
