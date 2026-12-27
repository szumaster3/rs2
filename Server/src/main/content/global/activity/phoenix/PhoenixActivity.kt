package content.global.activity.phoenix

import content.data.GameAttributes
import content.data.Quests
import content.region.kandarin.piscatoris.quest.phoenix.InPyreNeed
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import shared.consts.Items
import shared.consts.NPCs
import java.time.LocalDate
import java.time.ZoneOffset

object PhoenixActivity {
    private const val LAST_KILL = "/save:phoenix-activity:kill-day"
    private const val EGG = "/save:phoenix-activity:egg"
    private const val BOSS = "phoenix:boss"
    private const val REBORN = "phoenix:reborn"
    private const val PET = "phoenix:pet"
    const val SKIP_COST = 10

    private fun today() = LocalDate.now(ZoneOffset.UTC).toEpochDay()

    fun eligible(player: Player) = isQuestComplete(player, Quests.IN_PYRE_NEED.questName) &&
        getStatLevel(player, Skills.SLAYER) >= 51

    fun canFight(player: Player) = eligible(player) && player.getAttribute(LAST_KILL, -1L) != today()

    fun pending(player: Player) = player.getAttribute(GameAttributes.PHOENIX_LAIR_ACTIVITY_REWARD, false)

    fun canStart(player: Player): Boolean {
        val reason = when {
            !eligible(player) -> "You must complete In Pyre Need and have level 51 Slayer to fight the Phoenix."
            pending(player) -> "Speak to the reborn Phoenix to collect your quills first."
            !canFight(player) -> "You have defeated the Phoenix today. Return after midnight UTC."
            player.getAttribute<NPC>(BOSS)?.isActive == true -> "The Phoenix is already waiting for you."
            else -> return true
        }
        sendMessage(player, reason)
        return false
    }

    fun spawn(player: Player) {
        if (!player.isActive || PhoenixInstance.get(player)?.inChamber() != true || !canStart(player)) return
        val boss = PhoenixNPC(NPCs.PHOENIX_BOSSPHOENIX_8549, PhoenixInstance.get(player)!!.east.baseLocation.transform(14, 13, 0), player)
        player.setAttribute(BOSS, boss)
        boss.init()
        boss.properties.combatPulse.attack(player)
    }

    fun complete(player: Player): Boolean {
        val day = today()
        if (!eligible(player) || pending(player) || player.getAttribute(LAST_KILL, -1L) == day) return false
        val first = !player.getAttribute(GameAttributes.PHOENIX_LAIR_FIRST_KILL, false)
        player.setAttribute(LAST_KILL, day)
        player.setAttribute(GameAttributes.PHOENIX_LAIR_FIRST_KILL, true)
        player.setAttribute(GameAttributes.PHOENIX_LAIR_ACTIVITY_REWARD, true)
        if (InPyreNeed.CHANCE_TO_RECEIVE_PET == 0) player.setAttribute(EGG, true)
        rewardXP(player, Skills.SLAYER, if (first) 5000.0 else 500.0)
        rewardXP(player, Skills.FIREMAKING, 7500.0)
        rewardXP(player, Skills.FLETCHING, 3000.0)
        rewardXP(player, Skills.CRAFTING, 1000.0)
        sendMessage(player, "Speak to the reborn Phoenix to collect your quills.")
        return true
    }

    fun showReborn(player: Player) {
        if (!pending(player) || player.getAttribute<NPC>(REBORN)?.isActive == true) return
        show(player, REBORN, NPCs.PHOENIX_QUESTPHOENIX_REBORN_8548, Location.create(3536, 5197, 0))
    }

    fun claim(player: Player): Boolean {
        if (!isQuestComplete(player, Quests.IN_PYRE_NEED.questName) || !pending(player)) return false
        player.setAttribute(GameAttributes.PHOENIX_LAIR_ACTIVITY_REWARD, false)
        addItemOrDrop(player, Items.PHOENIX_QUILL_14616, 5)
        return true
    }

    fun hasEgg(player: Player) = player.getAttribute(EGG, false) &&
        isQuestComplete(player, Quests.IN_PYRE_NEED.questName)

    fun showEgg(player: Player) {
        if (hasEgg(player)) show(player, PET, NPCs.PHOENIX_UNHATCHED_EGGLING_8552, Location.create(3567, 5230, 0))
    }

    fun ownsPet(player: Player, npc: NPC) = player.getAttribute<NPC>(PET) === npc && npc.isActive

    fun hatch(player: Player): NPC {
        player.setAttribute(EGG, false)
        return show(player, PET, NPCs.PHOENIX_EGGLING_CUTSCENE_8550, Location.create(3567, 5230, 0))
    }

    private fun show(player: Player, key: String, id: Int, location: Location): NPC {
        player.getAttribute<NPC>(key)?.takeIf { it.isActive }?.clear()
        val npc = NPC(id, requireNotNull(PhoenixInstance.get(player)).local(location))
        npc.isRespawn = false
        npc.isWalks = false
        npc.init()
        player.setAttribute(key, npc)
        return npc
    }

    fun leave(player: Player) {
        for (key in listOf(BOSS, REBORN, PET)) {
            player.getAttribute<NPC>(key)?.takeIf { it.isActive }?.clear()
            player.removeAttribute(key)
        }
        PhoenixSwingHandler.restore(player)
    }
}
