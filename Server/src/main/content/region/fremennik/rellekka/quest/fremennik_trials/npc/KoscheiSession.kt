package content.region.fremennik.rellekka.quest.fremennik_trials.npc

import content.data.GameAttributes
import content.region.fremennik.rellekka.quest.fremennik_trials.FremennikTrials
import core.api.*
import core.game.node.entity.player.Player
import shared.consts.NPCs

/**
 * Manages the session for the Koschei the Deathless warrior's trial during the Fremennik Trials quest.
 *
 * @property player The player participating in the trial.
 * @author NixWigton
 */
class KoscheiSession(
    val player: Player,
) {
    /**
     * The instance of Koschei the Deathless tied to this session.
     */
    private val koschei: KoscheiNPC =
        KoscheiNPC(
            NPCs.KOSCHEI_THE_DEATHLESS_1290,
            player.location?.transform(1, 0, 0),
            this,
        )

    private var hintSlot: Int? = null
    private var closed = false

    val isCurrent: Boolean
        get() = !closed && getSession(player) === this && inArena(player)

    init {
        /*
         * Ensures a player only has one active session by replacing any existing session.
         */
        getSession(player)?.close()
        player.addExtension(KoscheiSession::class.java, this)
    }

    /**
     * Starts the session.
     */
    fun start() {
        if (isCurrent) koschei.init() else close()
    }

    fun showHint() {
        if (getAttribute(player, "hinticon", -1) != -1) return
        registerHintIcon(player, koschei)
        hintSlot = getAttribute(player, "hinticon", -1).takeIf { it >= 0 }
    }

    fun awardVote(): Boolean {
        if (!isCurrent || getAttribute(player, GameAttributes.QUEST_VIKING_THORVALD_VOTE, false) ||
            !getAttribute(player, GameAttributes.QUEST_VIKING_THORVALD_START, false)
        ) return false
        setAttribute(player, GameAttributes.QUEST_VIKING_THORVALD_VOTE, true)
        setAttribute(player, GameAttributes.QUEST_VIKING_VOTES, FremennikTrials.voteCount(player))
        removeAttribute(player, GameAttributes.QUEST_VIKING_THORVALD_START)
        return true
    }

    /**
     * Ends the session.
     */
    fun close() {
        if (closed) return
        closed = true
        if (getSession(player) === this) {
            player.removeExtension(KoscheiSession::class.java)
            if (hintSlot != null && hintSlot == getAttribute(player, "hinticon", -1)) clearHintIcon(player)
        }
        if (player.properties.combatPulse.getVictim() === koschei) player.properties.combatPulse.stop()
        if (koschei.isActive) koschei.clear()
    }

    companion object {

        fun inArena(player: Player): Boolean =
            player.isActive && player.location.regionId == 10653 && player.location.z == 2

        fun create(player: Player): KoscheiSession = KoscheiSession(player)

        fun getSession(player: Player): KoscheiSession? = player.getExtension(KoscheiSession::class.java)
    }
}
