package content.region.kandarin.tree_gnome_village.quest.tree_gnome_village.npc

import content.data.Quests

import core.api.addItemOrDrop
import core.api.getQuestStage
import core.api.hasAnItem
import core.api.sendDialogue
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class KhazardWarlordNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {

    override fun construct(id: Int, location: Location?, vararg objects: Any?): AbstractNPC = KhazardWarlordNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.KHAZARD_WARLORD_477)

    override fun finalizeDeath(killer: Entity?) {
        if (killer is Player && getQuestStage(killer, Quests.TREE_GNOME_VILLAGE.questName) == 40 &&
            hasAnItem(killer, Items.ORBS_OF_PROTECTION_588).container == null
        ) {
            sendDialogue(killer, "As the warlord falls to the ground, a ghostly vapour floats upwards from his battle-worn armour. You search his satchel and find the orbs of protection.")
            addItemOrDrop(killer, Items.ORBS_OF_PROTECTION_588)
        }
        super.finalizeDeath(killer)
    }
}
