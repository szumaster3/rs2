package content.global.skill.thieving.blackjack

import content.data.Quests

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.Rights

class BlackjackListener : InteractionListener {

    companion object {
        val npcs =
            (BlackjackNPC.values().flatMap { it.npcIds.asList() } + BlackjackNPC.WRAPPER_IDS.asList()).toIntArray()
    }

    override fun defineListeners() {
        on(npcs, IntType.NPC, "lure") { player, node ->
            if (canBlackjack(player)) BlackjackUtils.lure(player, node.asNpc())
            // TODO
            //Lure
            //Player: Psst. come here, I want to show you something.

            // If the bandit is fooled:
            //Bandit: What is it?
            //Player: It's a surprise! Follow me.

            // If the bandit is not fooled:
            //Bandit: Go away! I'm busy.
            return@on true
        }

        on(npcs, IntType.NPC, "knock-out", "talk-to") { player, node ->
            val npc = node.asNpc()

            if (BlackjackUtils.isUnconscious(npc)) {
                BlackjackUtils.notify(player, npc)
                return@on true
            }

            // TODO
            //  If there is another bandit or brigand around:
            // "Perhaps I shouldn't do this just yet. I think another bandit will see me."

            if (getUsedOption(player) != "knock-out") return@on false

            if (canBlackjack(player)) BlackjackUtils.knockOut(player, npc)
            return@on true
        }
    }

    private fun canBlackjack(player: Player): Boolean =
        player.rights == Rights.ADMINISTRATOR || hasRequirement(player, Quests.THE_FEUD.questName)
}
