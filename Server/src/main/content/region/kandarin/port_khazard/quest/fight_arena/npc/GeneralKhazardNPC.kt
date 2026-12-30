package content.region.kandarin.port_khazard.quest.fight_arena.npc

import content.data.Quests

import content.data.GameAttributes
import content.region.kandarin.port_khazard.quest.fight_arena.plugin.FightArenaPlugin
import core.api.getQuestStage
import core.api.setAttribute
import core.api.setQuestStage
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

@Initializable
class GeneralKhazardNPC(id: Int = 0, location: Location? = null) : AbstractNPC(id, location) {

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = GeneralKhazardNPC(id, location)

    companion object {
        const val GIANT = NPCs.GENERAL_KHAZZARD_GIANT_7553

        fun startFight(player: Player, location: Location, id: Int = NPCs.GENERAL_KHAZZARD_7552) {
            val general = GeneralKhazardNPC(id, location)
            FightArenaPlugin.startFight(player, general)
        }
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GENERAL_KHAZZARD_7552, GIANT)

    override fun finalizeDeath(killer: Entity?) {
        if (killer is Player && FightArenaPlugin.defeated(killer, this) &&
            getQuestStage(killer, Quests.FIGHT_ARENA.questName) == 97) {
            if (id == GIANT) {
                setAttribute(killer, GameAttributes.FIGHT_ARENA_OPTIONAL_KILL, true)
                setQuestStage(killer, Quests.FIGHT_ARENA.questName, 98)
            } else {
                startFight(killer, location, GIANT)
            }
        }
        super.finalizeDeath(killer)
    }
}
