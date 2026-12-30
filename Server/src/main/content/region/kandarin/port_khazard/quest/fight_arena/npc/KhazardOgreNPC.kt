package content.region.kandarin.port_khazard.quest.fight_arena.npc

import content.data.Quests

import content.region.kandarin.port_khazard.quest.fight_arena.plugin.FightArenaPlugin
import content.region.kandarin.port_khazard.quest.fight_arena.dialogue.GeneralKhazardDialogue
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

@Initializable
class KhazardOgreNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {
    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any,
    ): AbstractNPC = KhazardOgreNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.ARENA_OGRE_270)

    companion object {
        @JvmStatic
        fun spawnOgre(player: Player) {
            val ogre = KhazardOgreNPC(NPCs.ARENA_OGRE_270)
            ogre.location = location(2603, 3166, 0)
            ogre.isWalks = true
            ogre.isAggressive = true
            FightArenaPlugin.startFight(player, ogre, delay = 2)
        }
    }

    override fun finalizeDeath(killer: Entity?) {
        if (killer is Player && FightArenaPlugin.defeated(killer, this)) {
            if (getQuestStage(killer, Quests.FIGHT_ARENA.questName) == 68) {
                setQuestStage(killer, Quests.FIGHT_ARENA.questName, 72)
                openDialogue(killer, GeneralKhazardDialogue())
            }
        }
        super.finalizeDeath(killer)
    }
}
