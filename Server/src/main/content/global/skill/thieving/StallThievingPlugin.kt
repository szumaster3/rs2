package content.global.skill.thieving

import content.data.Quests
import content.region.kandarin.east_ardougne.diary.plugin.ArdougneCloakPlugin
import core.api.*
import core.game.event.ResourceProducedEvent
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.combat.ImpactHandler
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import core.tools.StringUtils.isPlusN
import shared.consts.*
import shared.consts.Scenery as Objects

/**
 * Handles stealing from stalls.
 *
 * @author 'Vexia
 */
class StallThievingPlugin : InteractionListener {
    override fun defineListeners() {
        on(IntType.SCENERY, "steal-from", "steal from", "steal") { player, node ->
            val scenery = node as? Scenery ?: return@on true
            val stall = Stall.forId(scenery.id) ?: return@on true
            Stall.handleSteal(player, scenery, stall)
            lockInteractions(player, 6)
            return@on true
        }

        on(shared.consts.Scenery.CLOTHES_STALL_6165, IntType.SCENERY, "steal-from") { player, _ ->
            sendDialogue(player, "You don't really see anything you'd want to steal from this stall.")
            return@on true
        }
    }
}

/**
 * Represents stall data.
 * @author Ceikry, Woahscam
 */
enum class Stall(full: Array<Int>, empty: Array<Int>, var level: Int, var rewards: Array<Item>, var experience: Double, var delay: Int, var message: String) {
    VEGETABLE_STALL(arrayOf(Objects.VEG_STALL_4706, Objects.VEG_STALL_4708), arrayOf(Objects.MARKET_STALL_634, Objects.MARKET_STALL_634), 2, arrayOf(Item(Items.ONION_1957, 1), Item(Items.CABBAGE_1965, 1), Item(Items.POTATO_1942, 1), Item(Items.TOMATO_1982, 1), Item(Items.GARLIC_1550, 1)), 10.0, 4, "vegetables"),
    BAKER_STALL(arrayOf(Objects.BAKERS_STALL_2561, Objects.BAKERY_STALL_6163, Objects.BAKERS_STALL_34384), arrayOf(Objects.MARKET_STALL_634, Objects.MARKET_STALL_6984, Objects.MARKET_STALL_34381), 5, arrayOf(Item(Items.CAKE_1891, 1), Item(Items.BREAD_2309, 1), Item(Items.CHOCOLATE_SLICE_1901, 1)), 16.0, 4, "bread"),
    CRAFTING_STALL(arrayOf(Objects.CRAFTING_STALL_4874, Objects.CRAFTING_STALL_6166), arrayOf(Objects.BAMBOO_DESK_4797, Objects.MARKET_STALL_6984), 5, arrayOf(Item(Items.RING_MOULD_1592, 1), Item(Items.NECKLACE_MOULD_1597, 1), Item(Items.CHISEL_1755, 1)), 16.0, 12, "tool"),
    TEA_STALL(arrayOf(Objects.TEA_STALL_635, Objects.TEA_STALL_6574), arrayOf(Objects.MARKET_STALL_634, Objects.MARKET_STALL_6573), 5, arrayOf(Item(Items.CUP_OF_TEA_712, 1)), 16.0, 12, "tea"),
    SILK_STALL(arrayOf(Objects.SILK_STALL_34383, Objects.SILK_STALL_2560), arrayOf(Objects.MARKET_STALL_34381, Objects.MARKET_STALL_634), 20, arrayOf(Item(Items.SILK_950, 1)), 24.0, 13, "silk"),
    WINE_STALL(arrayOf(Objects.MARKET_STALL_14011), arrayOf(Objects.MARKET_STALL_634), 22, arrayOf(Item(Items.JUG_1935, 1), Item(Items.JUG_OF_WATER_1937, 1), Item(Items.JUG_OF_WINE_1993, 1), Item(Items.BOTTLE_OF_WINE_7919, 1)), 27.0, 27, "wine"),
    MARKET_SEED_STALL(arrayOf(Objects.SEED_STALL_7053), arrayOf(Objects.MARKET_STALL_634), 27, arrayOf(Item(Items.MARIGOLD_SEED_5096, 1), Item(Items.ROSEMARY_SEED_5097, 1), Item(Items.REDBERRY_SEED_5101, 1), Item(Items.POTATO_SEED_5318, 1), Item(Items.ONION_SEED_5319, 1), Item(Items.CABBAGE_SEED_5324, 1)), 10.0, 19, "seeds"),
    FUR_STALL(arrayOf(Objects.FUR_STALL_34387, Objects.FUR_STALL_2563, Objects.FUR_STALL_4278), arrayOf(Objects.MARKET_STALL_34381, Objects.MARKET_STALL_634, Objects.MARKET_STALL_634), 35, arrayOf(Item(Items.FUR_6814, 1), Item(Items.GREY_WOLF_FUR_958, 1)), 36.0, 25, "fur"),
    FISH_STALL(arrayOf(Objects.FISH_STALL_4277, Objects.FISH_STALL_4705, Objects.FISH_STALL_4707), arrayOf(Objects.MARKET_STALL_634, Objects.MARKET_STALL_634, Objects.MARKET_STALL_634), 42, arrayOf(Item(Items.RAW_SALMON_331, 1), Item(Items.RAW_TUNA_359, 1), Item(Items.RAW_LOBSTER_377, 1)), 42.0, 27, "fish"),
    CROSSBOW_STALL(arrayOf(Objects.CROSSBOW_STALL_17031), arrayOf(Objects.MARKET_STALL_6984), 49, arrayOf(Item(Items.BRONZE_BOLTS_877, 3), Item(Items.BRONZE_LIMBS_9420, 1), Item(Items.WOODEN_STOCK_9440, 1)), 52.0, 19, "crossbow parts"),
    SILVER_STALL(arrayOf(Objects.SILVER_STALL_2565, Objects.SILVER_STALL_6164, Objects.SILVER_STALL_34382), arrayOf(Objects.MARKET_STALL_634, Objects.MARKET_STALL_6984, Objects.MARKET_STALL_34381), 50, arrayOf(Item(Items.SILVER_ORE_442, 1)), 54.0, 50, "silver"),
    SPICE_STALL(arrayOf(Objects.SPICE_STALL_34386), arrayOf(Objects.MARKET_STALL_34381), 65, arrayOf(Item(Items.SPICE_2007, 1)), 81.0, 134, "spices"),
    GEM_STALL(arrayOf(Objects.GEM_STALL_2562, Objects.GEM_STALL_6162, Objects.GEM_STALL_34385), arrayOf(Objects.MARKET_STALL_634, Objects.MARKET_STALL_6984, Objects.MARKET_STALL_34381), 75, arrayOf(Item(Items.UNCUT_SAPPHIRE_1623, 1), Item(Items.EMERALD_1605, 1), Item(Items.RUBY_1603, 1), Item(Items.DIAMOND_1601, 1)), 160.0, 300, "gems"),
    SCIMITAR_STALL(arrayOf(Objects.SCIMITAR_STALL_4878), arrayOf(Objects.BAMBOO_DESK_4797), 65, arrayOf(Item(Items.IRON_SCIMITAR_1323, 1), Item(Items.STEEL_SCIMITAR_1325)), 100.0, 134, "equipment"),
    MAGIC_STALL(arrayOf(Objects.MAGIC_STALL_4877), arrayOf(Objects.BAMBOO_DESK_4797), 65, arrayOf(Item(Items.AIR_RUNE_556, 1), Item(Items.EARTH_RUNE_557, 1), Item(Items.FIRE_RUNE_554, 1), Item(Items.WATER_RUNE_555, 1), Item(Items.LAW_RUNE_563, 1)), 100.0, 134, "equipment"),
    GENERAL_STALL(arrayOf(Objects.GENERAL_STALL_4876), arrayOf(Objects.BAMBOO_DESK_4797), 5, arrayOf(Item(Items.EMPTY_POT_1931, 1), Item(Items.HAMMER_2347, 1), Item(Items.TINDERBOX_590, 1)), 16.0, 12, "goods"),
    FOOD_STALL(arrayOf(Objects.FOOD_STALL_4875), arrayOf(Objects.BAMBOO_DESK_4797), 5, arrayOf(Item(Items.BANANA_1963, 1)), 16.0, 12, "food"),
    CANDLES(arrayOf(Objects.CANDLES_19127), arrayOf(Objects.CANDLES_19127), 20, arrayOf(Item(Items.CANDLE_36, 1)), 20.0, 0, "candles"),
    COUNTER(arrayOf(Objects.COUNTER_2793), arrayOf(Objects.COUNTER_2791), 15, arrayOf(Item(Items.ROCK_CAKE_2379, 1)), 6.5, 12, "rocks");

    var fullIDs: List<Int> = full.toList()
    var empty_ids: List<Int> = empty.toList()

    fun getEmpty(id: Int): Int {
        val fullIndex = fullIDs.indexOf(id)
        return if (fullIndex == -1 || fullIndex >= empty_ids.size)
            empty_ids.first()
        else
            empty_ids[fullIndex]
    }

    val randomLoot: Item
        get() = rewards[RandomFunction.random(rewards.size)]

    companion object {
        private val stalls = values()

        fun forId(id: Int): Stall? = stalls.firstOrNull { id in it.fullIDs }

        /**
         * Handles the action of stealing from a market stall.
         * @param player The player attempting to steal from the stall.
         * @param node The scenery object representing the stall.
         * @param stall The [Stall] definition.
         */
        fun handleSteal(player: Player, node: Scenery, stall: Stall) {
            if (!clockReady(player, Clocks.SKILLING)) return

            if (player.inCombat()) {
                sendMessage(player, "You can't steal from the market stall during combat!")
                return
            }
            if (getStatLevel(player, Skills.THIEVING) < stall.level) {
                sendMessage(player, "You need to be level ${stall.level} to steal from the ${node.name.lowercase()}.")
                return
            }
            if (freeSlots(player) == 0) {
                sendMessage(player, "You don't have enough inventory space.")
                return
            }

            if (player.location.isInRegion(10553) && !isQuestComplete(player, Quests.THE_FREMENNIK_TRIALS.questName)) {
                if (stall.fullIDs.contains(4278)) {
                    sendDialogue(player, "The fur trader is staring at you suspiciously. You cannot steal from his stall while he distrusts you.")
                    return
                }
                if (stall.fullIDs.contains(4277)) {
                    sendDialogue(player, "The fishmonger is staring at you suspiciously. You cannot steal from his stall while he distrusts you.")
                    return
                }
            }

            if (node.location.isInRegion(10547)) finishDiaryTask(player, DiaryType.ARDOUGNE, 0, 1)
            player.animate(Animation(Animations.HUMAN_PICKUPTABLE_832))
            player.locks.lockInteractions(2)

            queueScript(player, 1, QueueStrength.WEAK) {
                val item = stall.randomLoot
                val multiplier = ArdougneCloakPlugin.thievingMultiplier(player, node.location, false)
                val success = if (multiplier == 1.0) RandomFunction.random(15) >= 4
                else RandomFunction.randomDouble(100.0) < (100.0 * 11 / 15 * multiplier).coerceAtMost(100.0)

                if (!success) {
                    val guard = RegionManager.getLocalNpcs(player.location, 16)
                        .firstOrNull {
                            it.id == NPCs.ARDOUGNE_GUARD_32 || it.id == NPCs.FARMING_MARKET_GUARD_2236
                        }

                    if (guard != null) {
                        guard.face(player)
                        guard.sendChat("Hey! Get your hands off there!")

                        Pulser.submit(object : Pulse(2) {
                            override fun pulse(): Boolean {
                                if (!guard.isActive) return true
                                guard.properties.combatPulse.stop()
                                guard.properties.combatPulse.attack(player)
                                return true
                            }
                        })
                    }

                    if (stall == CANDLES) {
                        stun(player, 15, false)
                        impact(player, 3, ImpactHandler.HitsplatType.NORMAL)
                        sendMessage(player, "A higher power smites you.")
                    }

                    return@queueScript stopExecuting(player)
                }


                addItem (player, item.id, item.amount)
                rewardXP(player, Skills.THIEVING, stall.experience)

                player.savedData.globalData.setStallSteal(
                    stall.name,
                    System.currentTimeMillis() + 1_800_000
                )

                if (node.isActive) {
                    replaceScenery(node, node.transform(stall.getEmpty(node.id)).id, stall.delay)
                }

                sendMessage(
                    player,
                    "You steal ${if (isPlusN(item.name)) "an" else "a"} ${item.name.lowercase()} from the ${
                        stall.name.lowercase().replace('_', ' ')
                    }."
                )
                player.dispatch(ResourceProducedEvent(item.id, item.amount, node, 0))
                delayClock(player, Clocks.SKILLING, 2)
                return@queueScript stopExecuting(player)
            }
        }

        /**
         * Handles the stall steal cooldown.
         * @param player The player.
         * @param stallName The name of the stall.
         * @param shopNpc The shop owner id.
         * @param guardNpcIds A list of npc ids that can attack player.
         * @param range The maximum distance to search for npc (default is 8 tiles).
         * @return `true` if the player is allowed to trade, `false` if still on cooldown.
         */
        fun handleStallCooldown(player: Player, stallName: String, shopNpc: NPC, guardNpcIds: List<Int>, range: Int = 8): Boolean {
            val stealCooldown = player.getSavedData().globalData.getStallSteal(stallName)
            if (stealCooldown > System.currentTimeMillis()) {
                closeDialogue(player)

                val guard = RegionManager.getLocalNpcs(player.location, range)
                    .firstOrNull { it.id in guardNpcIds && !it.properties.combatPulse.isAttacking }

                guard?.let {
                    sendChat(it, "Hey! Get your hands off there!")
                    it.attack(player)
                }

                queueScript(shopNpc, 1) { stage ->
                    when (stage) {
                        0 -> {
                            sendChat(shopNpc, "You're the one who stole something from me!")
                            false
                        }
                        1 -> false
                        2 -> {
                            sendChat(shopNpc, "Thief! Thief! Thief!")
                            true
                        }
                        else -> true
                    }
                }

                return false
            }

            return true
        }
    }
}
