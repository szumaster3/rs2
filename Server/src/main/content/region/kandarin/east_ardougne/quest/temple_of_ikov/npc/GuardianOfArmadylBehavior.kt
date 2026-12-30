package content.region.kandarin.east_ardougne.quest.temple_of_ikov.npc

import content.data.Quests

import core.api.isQuestComplete
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs

class GuardianOfArmadylBehavior : NPCBehavior(NPCs.IKOV_GUARDIANMALE_274, NPCs.IKOV_GUARDIANFEMALE_275) {
    override fun onDropTableRolled(self: NPC, killer: Entity, drops: ArrayList<Item>) {
        super.onDropTableRolled(self, killer, drops)
        if (killer is Player && isQuestComplete(killer, Quests.TEMPLE_OF_IKOV.questName)) {
            if (RandomFunction.roll(4)) {
                drops.add(Item(Items.ARMADYL_PENDANT_87))
            }
        }
    }
}
