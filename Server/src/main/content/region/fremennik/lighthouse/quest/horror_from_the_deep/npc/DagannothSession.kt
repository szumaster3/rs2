package content.region.fremennik.lighthouse.quest.horror_from_the_deep.npc

import content.data.Quests
import core.api.clearHintIcon
import core.api.getQuestStage
import core.api.location
import core.api.registerHintIcon
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import shared.consts.NPCs

class DagannothSession private constructor(val player: Player, private val stage: Int) {
    private var opponent: NPC? = null

    fun isCurrent(): Boolean = getSession(player) === this && inCavern(player) &&
        getQuestStage(player, Quests.HORROR_FROM_THE_DEEP.questName) == stage

    fun start() {
        if (!isCurrent()) {
            close()
            return
        }
        if (opponent != null) return
        val spawn = location(2520, 4645, 0)
        val npc = if (stage == 55) {
            DagannothBabyNPC(NPCs.HORROR_DAGANNOTH_JR4_1347, spawn, this)
        } else {
            DagannothMotherNPC(NPCs.DAGANNOTH_MOTHER_1351, spawn, this)
        }
        opponent = npc
        npc.init()
        npc.isRespawn = false
        registerHintIcon(player, npc)
        npc.attack(player)
    }

    fun close() {
        if (getSession(player) !== this) return
        player.removeExtension(DagannothSession::class.java)
        clearHintIcon(player)
        opponent?.takeIf { it.isActive }?.clear()
        opponent = null
    }

    companion object {
        fun inCavern(player: Player) = player.isActive && player.location.regionId == 10056 && player.location.z == 0

        fun create(player: Player, stage: Int): DagannothSession? {
            if ((stage != 55 && stage != 60) || getSession(player) != null || !inCavern(player) ||
                getQuestStage(player, Quests.HORROR_FROM_THE_DEEP.questName) != stage) return null
            return DagannothSession(player, stage).also { player.addExtension(DagannothSession::class.java, it) }
        }

        fun getSession(player: Player): DagannothSession? = player.getExtension(DagannothSession::class.java)
    }
}
