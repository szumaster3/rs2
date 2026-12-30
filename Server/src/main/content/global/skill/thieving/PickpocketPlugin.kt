package content.global.skill.thieving

import content.data.Quests
import content.global.plugin.item.equipment.GlovesOfSilence
import content.region.kandarin.east_ardougne.diary.plugin.ArdougneCloakPlugin
import core.api.*
import core.api.utils.WeightBasedTable
import core.game.container.impl.EquipmentContainer
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.world.map.zone.ZoneBorders
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.*

class PickpocketPlugin : InteractionListener {

    override fun defineListeners() {
        on(IntType.NPC, "pickpocket", "pick-pocket") { player, node ->
            val npc = node.asNpc()
            val shown = npc.definition.getChildNPC(player)
            val data = Pickpocket.forID(shown.id) ?: return@on false
            val npcName = shown.name.lowercase()

            getBlockReason(player, npc, npcName, data)?.let {
                sendMessage(player, it)
                return@on true
            }

            if (npc.id in PickpocketLoot.FREMENNIK_CITIZEN.ids && !isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                data.message?.let { npc.sendChat(it) }
                sendMessage(player, "They are too suspicious of you for you to get close enough to steal from them.")
                return@on true
            }

            val knockedOut = BlackjackUtils.canPickpocket(npc)
            val delay = if (knockedOut) 1 else 2

            delayClock(player, Clocks.SKILLING, delay)
            animate(player, Animation(if (knockedOut) Animations.HUMAN_PICKUPFLOOR_827 else Animations.HUMAN_PICKPOCKET_881))
            sendMessage(player, "You attempt to pick the $npcName's pocket.")

            if (npc.id == NPCs.ARDOUGNE_GUARD_32 && npc.location.isInRegion(10547)) finishDiaryTask(player, DiaryType.ARDOUGNE, 0, 1)
            val loot = if (knockedOut) data.loot.roll() else pickpocketRoll(player, data.low, data.high, data.loot)

            if (loot == null) {
                onFail(player, npc, npcName, data)
            } else {
                onSuccess(player, npc, npcName, data, loot, delay)
                if (knockedOut) BlackjackUtils.onPickpocket(npc)
            }

            return@on true
        }
    }

    /**
     * Returns the message explaining why the player can't pickpocket the npc right now, or `null` if they can.
     */
    private fun getBlockReason(player: Player, npc: NPC, npcName: String, data: Pickpocket): String? = when {
        isStunned(player) -> "You're stunned!"
        player.inCombat() -> "You can't do this while in combat."
        getStatLevel(player, Skills.THIEVING) < data.requiredLevel -> "You need a Thieving level of ${data.requiredLevel} to do that."
        DeathTask.isDead(npc) -> "Too late, $npcName is already dead."
        npc.id == NPCs.CURATOR_646 && hasAnItem(player, Items.DISPLAY_CABINET_KEY_4617).container != null -> "You have no reason to do that."
        !data.loot.canRoll(player) -> "You don't have enough inventory space to do that."
        else -> null
    }

    private fun onFail(player: Player, npc: NPC, npcName: String, data: Pickpocket) {
        val animation = when (npc.id) {
            NPCs.GNOMEFEMALE_168, NPCs.GNOMEFEMALE_DSKINNED_169 -> 191
            else -> Animations.HUMAN_UNARMEDPUNCH_422
        }

        npc.faceLocation(player.location)
        npc.animator.animate(Animation(animation))
        data.message?.let { npc.sendChat(it) }
        sendMessage(player, "You fail to pick the $npcName's pocket.")
        playHurtAudio(player, 20)
        stun(player, data.stunTime)
        impact(player, RandomFunction.random(data.stunDamageMin, data.stunDamageMax))
        sendMessage(player, "You feel slightly concussed from the blow.")
        damageGloves(player)
        npc.face(null)
    }

    private fun onSuccess(player: Player, npc: NPC, npcName: String, data: Pickpocket, loot: List<Item>, delay: Int) {
        lock(player, delay)
        playAudio(player, Sounds.PICK_2581)
        loot.forEach { item ->
            if (player.inventory.hasSpaceFor(item)) player.inventory.add(item, player)
            else GroundItemManager.create(item, player)
        }

        sendMessage(player, if (npc.id == NPCs.CURATOR_646) "You steal a tiny key." else "You pick the $npcName's pocket.")
        rewardXP(player, Skills.THIEVING, data.xp)
        if (npc.id in intArrayOf(NPCs.MASTER_FARMER_1_2234, NPCs.MASTER_FARMER_2_2235) && npc.location.isInRegion(10548)) {
            finishDiaryTask(player, DiaryType.ARDOUGNE, 1, 12)
        }
        if (npc.id == NPCs.YANILLE_WATCHMAN_34 && inEquipment(player, Items.GLOVES_OF_SILENCE_10075)) {
            finishDiaryTask(player, DiaryType.ARDOUGNE, 2, 6)
        }

        when {
            inBorders(player, VARROCK_PALACE) && npc.id == NPCs.FAI_VARROCK_GUARD_CAPTAIN_5920 -> {
                finishDiaryTask(player, DiaryType.VARROCK, 1, 12)
            }
            inBorders(player, FALADOR) && npc.id in FALADOR_GUARDS -> {
                finishDiaryTask(player, DiaryType.FALADOR, 1, 6)
            }
        }
    }

    /**
     * Gloves of silence may break when the wearer gets caught.
     */
    private fun damageGloves(player: Player) {
        val gloves = player.equipment[EquipmentContainer.SLOT_HANDS]
            ?.takeIf { it.id == Items.GLOVES_OF_SILENCE_10075 } ?: return
        if (GlovesOfSilence.onFailedPickpocket(player, gloves)) {
            sendMessage(player, "Your gloves of silence fall apart.")
        }
    }

    companion object {
        private val VARROCK_PALACE = ZoneBorders(3201, 3456, 3227, 3468)
        private val FALADOR = ZoneBorders(2934, 3307, 3399, 3399)
        private val FALADOR_GUARDS = intArrayOf(NPCs.GUARD1_9, NPCs.FAI_FALADOR_GUARD3_3230, NPCs.FAI_FALADOR_GUARD1_3228, NPCs.FAI_FALADOR_GUARD2_3229)

        /**
         * Rolls for a pickpocket attempt.
         *
         * @param player The [Player] attempting to pickpocket.
         * @param low The minimum base success rate.
         * @param high The maximum base success rate.
         * @param table The [WeightBasedTable] loot for a pickpocket.
         * @return An [ArrayList] of [Item]s if the pickpocket succeeds, or `null` if the attempt fails.
         */
        @JvmStatic
        fun pickpocketRoll(player: Player, low: Double, high: Double, table: WeightBasedTable): ArrayList<Item>? {
            var successMod = 0.0
            if (inEquipment(player, Items.GLOVES_OF_SILENCE_10075)) {
                successMod += 5
            }
            val chance = RandomFunction.randomDouble(1.0, 100.0)
            val baseChance = RandomFunction.getSkillSuccessChance(low, high, getStatLevel(player, Skills.THIEVING))
            val multiplier = ArdougneCloakPlugin.thievingMultiplier(player, player.location, true)
            val failThreshold = (baseChance * multiplier + successMod).coerceAtMost(100.0)
            return if (chance > failThreshold) null else table.roll()
        }
    }
}

/**
 * Represents pickpocket data.
 */
private enum class Pickpocket(
    val target: PickpocketLoot,
    val requiredLevel: Int,
    val low: Double,
    val high: Double,
    val xp: Double,
    val stunDamageMin: Int,
    val stunDamageMax: Int,
    val stunTime: Int,
    val message: String?,
) {
    HUMAN(PickpocketLoot.HUMAN, 1, 180.0, 240.0, 8.0, 1, 1, 5, "What do you think you're doing?"),
    CURATOR_HAIG_HELEN(PickpocketLoot.CURATOR_HAIG_HELEN, 1, 180.0, 240.0, 8.0, 1, 1, 5, null),
    FARMER(PickpocketLoot.FARMER, 10, 180.0, 240.0, 14.5, 1, 1, 5, "What do you think you're doing?"),
    MALE_HAM_MEMBER(PickpocketLoot.MALE_HAM_MEMBER, 20, 117.0, 240.0, 22.2, 1, 3, 4, "What do you think you're doing?"),
    FEMALE_HAM_MEMBER(PickpocketLoot.FEMALE_HAM_MEMBER, 15, 135.0, 240.0, 18.5, 1, 3, 4, "What do you think you're doing?"),
    WARRIOR(PickpocketLoot.WARRIOR, 25, 84.0, 240.0, 26.0, 2, 2, 5, "What do you think you're doing?"),
    VILLAGER(PickpocketLoot.VILLAGER, 30, 74.0, 240.0, 8.0, 2, 2, 5, "Thief! Thief! Get away from me."),
    ROGUE(PickpocketLoot.ROGUE, 32, 74.0, 240.0, 35.5, 2, 2, 5, "What do you think you're doing?"),
    CAVE_GOBLIN(PickpocketLoot.CAVE_GOBLIN, 36, 72.0, 240.0, 40.0, 1, 1, 5, null),
    MASTER_FARMER(PickpocketLoot.MASTER_FARMER, 38, 90.0, 240.0, 43.0, 3, 3, 5, "Cor blimey, mate! What are ye doing in me pockets?"),
    GUARD(PickpocketLoot.GUARD, 40, 50.0, 240.0, 46.8, 2, 2, 5, "What do you think you're doing?"),
    FREMENNIK_CITIZEN(PickpocketLoot.FREMENNIK_CITIZEN, 45, 65.0, 240.0, 65.0, 2, 2, 5, "You stay away from me Outlander!"),
    BEARDED_BANDIT(PickpocketLoot.BEARDED_BANDIT, 45, 50.0, 240.0, 65.0, 2, 2, 5, "What do you think you're doing?"),
    DESERT_BANDIT(PickpocketLoot.DESERT_BANDIT, 53, 50.0, 240.0, 79.4, 3, 3, 5, "I'll kill you for that!"),
    POLLNIVNIAN_BANDIT(PickpocketLoot.POLLNIVNIAN_BANDIT, 55, 50.0, 240.0, 84.3, 5, 5, 5, "I'll kill you for that!"),
    KNIGHT_OF_ADROUGNE(PickpocketLoot.KNIGHT_OF_ADROUGNE, 55, 50.0, 240.0, 84.3, 3, 3, 6, null),
    YANILLE_WATCHMAN(PickpocketLoot.YANILLE_WATCHMAN, 65, 50.0, 240.0, 137.5, 3, 3, 5, "What do you think you're doing?"),
    MENAPHITE_THUG(PickpocketLoot.MENAPHITE_THUG, 65, 50.0, 240.0, 137.5, 5, 5, 5, "I'll kill you for that!"),
    PALADIN(PickpocketLoot.PALADIN, 70, 50.0, 150.0, 151.8, 3, 3, 5, "Hey! Get your hands off there!"),
    GNOME(PickpocketLoot.GNOME, 75, 8.0, 120.0, 198.3, 1, 1, 5, "What do you think you're doing?"),
    HERO(PickpocketLoot.HERO, 80, 6.0, 100.0, 273.3, 6, 6, 6, "What do you think you're doing?"),
    ELF(PickpocketLoot.ELF, 85, 4.0, 80.0, 353.3, 5, 5, 6, "What do you think you're doing?");

    val loot: WeightBasedTable get() = target.table

    companion object {
        /**
         * Map linking NPC ids to their [Pickpocket] enum.
         */
        val idMap: Map<Int, Pickpocket> = Pickpocket.values()
            .flatMap { pickpocket -> pickpocket.target.ids.map { it to pickpocket } }
            .toMap()

        /**
         * Returns the [Pickpocket] for a given npc id.
         */
        @JvmStatic
        fun forID(id: Int): Pickpocket? = idMap[id]
    }
}
