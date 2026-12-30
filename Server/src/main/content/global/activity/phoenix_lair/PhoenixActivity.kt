package content.global.activity.phoenix_lair

import content.data.GameAttributes
import content.data.Quests
import content.region.kandarin.piscatoris.quest.in_pyre_need.InPyreNeed
import core.ServerStore
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Vars

object PhoenixActivity {
    private val dailyKills get() = ServerStore.getArchive("daily-phoenix-lair")
    private const val EGG = "/save:phoenix-activity:egg"
    private const val BOSS = "phoenix:boss"
    private const val NEEDS_PYRE = "/save:phoenix-activity:needs-pyre"
    private const val WOUNDED = "phoenix:wounded"
    const val PYRE_STATE = Vars.VARBIT_QUEST_IN_PYRE_NEED_PHOENIX_STATE_5774
    private const val REBORN = "phoenix:reborn"
    private const val PET = "phoenix:pet"
    const val SKIP_COST = 10

    fun eligible(player: Player) = isQuestComplete(player, Quests.IN_PYRE_NEED.questName) &&
        getStatLevel(player, Skills.SLAYER) >= 51

    fun canFight(player: Player) = eligible(player) && !dailyKills.has(player.username.lowercase())

    fun pending(player: Player) = player.getAttribute(GameAttributes.PHOENIX_LAIR_ACTIVITY_REWARD, false)

    fun needsPyre(player: Player) = pending(player) && player.getAttribute(NEEDS_PYRE, false)

    fun canStart(player: Player): Boolean {
        val reason = when {
            !eligible(player) -> "You must complete In Pyre Need and have level 51 Slayer to fight the Phoenix."
            needsPyre(player) -> "Light the funeral pyre with a tinderbox first."
            pending(player) -> "Speak to the reborn Phoenix to collect your quills first."
            !canFight(player) -> "You have defeated the Phoenix today."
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
        if (!canFight(player) || pending(player)) return false
        val first = !player.getAttribute(GameAttributes.PHOENIX_LAIR_FIRST_KILL, false)
        dailyKills.addProperty(player.username.lowercase(), true)
        player.setAttribute(GameAttributes.PHOENIX_LAIR_FIRST_KILL, true)
        player.setAttribute(GameAttributes.PHOENIX_LAIR_ACTIVITY_REWARD, true)
        player.setAttribute(NEEDS_PYRE, true)
        if (InPyreNeed.CHANCE_TO_RECEIVE_PET == 0) player.setAttribute(EGG, true)
        rewardXP(player, Skills.SLAYER, if (first) 5000.0 else 500.0)
        rewardXP(player, Skills.FIREMAKING, 7500.0)
        rewardXP(player, Skills.FLETCHING, 3000.0)
        rewardXP(player, Skills.CRAFTING, 1000.0)
        sendMessage(player, "The wounded Phoenix has returned to the pyre. Light it with a tinderbox.")
        return true
    }

    fun restoreEncounter(player: Player) {
        if (!pending(player)) return
        if (needsPyre(player)) {
            setVarbit(player, PYRE_STATE, 1)
            show(player, WOUNDED, NPCs.PHOENIX_QUESTPHOENIX_8547, Location.create(3534, 5203, 0))
        } else {
            setVarbit(player, PYRE_STATE, 4)
            showReborn(player)
        }
    }

    internal fun showReborn(player: Player): NPC =
        show(player, REBORN, NPCs.PHOENIX_QUESTPHOENIX_REBORN_8548, Location.create(3535, 5198, 0))

    fun lightPyre(player: Player): Boolean {
        if (PhoenixInstance.get(player)?.inChamber() != true || !needsPyre(player)) return false
        if (player.locks.isInteractionLocked() || !inInventory(player, Items.TINDERBOX_590)) return false
        val wounded = player.getAttribute<NPC>(WOUNDED) ?: return false
        if (!wounded.isActive || getVarbit(player, PYRE_STATE) != 1) return false
        PhoenixRebirthCutscene(player, wounded).start(true)
        return true
    }

    internal fun finishRebirth(player: Player) {
        if (!needsPyre(player) || PhoenixInstance.get(player)?.inChamber() != true) return
        if (player.getAttribute<NPC>(REBORN)?.isActive != true) return
        player.setAttribute(NEEDS_PYRE, false)
        player.removeAttribute(WOUNDED)
        sendMessage(player, "Speak to the reborn Phoenix to collect your quills.")
    }

    fun claim(player: Player): Boolean {
        if (PhoenixInstance.get(player)?.inChamber() != true || player.getAttribute<NPC>(REBORN)?.isActive != true) return false
        if (!isQuestComplete(player, Quests.IN_PYRE_NEED.questName) || !pending(player) || needsPyre(player)) return false
        player.setAttribute(GameAttributes.PHOENIX_LAIR_ACTIVITY_REWARD, false)
        addItemOrDrop(player, Items.PHOENIX_QUILL_14616, 5)
        return true
    }

    fun hasEgg(player: Player) = !needsPyre(player) && player.getAttribute(EGG, false) &&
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
        for (key in listOf(BOSS, WOUNDED, REBORN, PET)) {
            player.getAttribute<NPC>(key)?.takeIf { it.isActive }?.clear()
            player.removeAttribute(key)
        }
        PhoenixSwingHandler.restore(player)
    }
}
