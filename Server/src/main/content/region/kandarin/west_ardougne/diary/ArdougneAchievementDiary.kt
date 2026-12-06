package content.region.kandarin.west_ardougne.diary

import content.global.skill.gather.fishing.Fish
import content.global.skill.magic.TeleportMethod
import content.global.travel.fairyring.FairyRing
import content.region.kandarin.port_khazard.dialogue.TindelMerchantDialogue
import content.region.kandarin.west_ardougne.dialogue.ChiefServantDialogue
import content.region.kandarin.west_ardougne.dialogue.CivilianDialogue
import content.region.kandarin.west_ardougne.dialogue.RecruiterDialogue
import content.region.kandarin.yanille.dialogue.AleckDialogue
import core.api.inBorders
import core.game.diary.DiaryEventHookBase
import core.game.diary.DiaryLevel
import core.game.event.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.Diary
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import shared.consts.*

class ArdougneAchievementDiary : DiaryEventHookBase(DiaryType.ARDOUGNE) {
    private val COMBAT_TRAINING_CAMP_AREA = ZoneBorders(2516, 3357, 2519, 3360)
    private val ARDOUGNE_NATURE_RUNE_CHEST_AREA = ZoneBorders(2670, 3298, 2678, 3304, 1, true)

    private val RING_OF_DUELING = arrayOf(Items.RING_OF_DUELLING_8_2552, Items.RING_OF_DUELLING_7_2554, Items.RING_OF_DUELLING_6_2556, Items.RING_OF_DUELLING_5_2558, Items.RING_OF_DUELLING_4_2560, Items.RING_OF_DUELLING_3_2562, Items.RING_OF_DUELLING_2_2564, Items.RING_OF_DUELLING_1_2566)
    private val WIZARD_PORTAL = intArrayOf(Scenery.MAGIC_PORTAL_2156, Scenery.MAGIC_PORTAL_2157, Scenery.MAGIC_PORTAL_2158)

    private val CASTLE_WARS_LOCATION = Location(2442, 3089)
    private val THORMAC_TOWER_LOCATION = Location(2703, 3406)

    private val MONASTERY_REGION = 10290
    private val BATTLEFIELD_REGION = 10034
    private val CREATURE_CREATION_UNDERGROUND_REGION = 12100
    private val CASTLE_WAR_REGION = 9776
    private val OBSERVATORY_REGION = 9777
    private val PLAGUE_CITY_REGION = 10035
    private val LEGEND_GUILD_BASEMENT = 10904
    private val OURANIA_SALAMANDERS_REGION = 9778
    private val FISHING_PLATFORM_REGION = 11059
    private val CHAOS_DRUID_TOWER_UNDERGROUND_REGION = 10392
    private val FIGHT_ARENA_REGION = 10545

    companion object {
        object EliteTasks {
            const val CATCH_MANTA_RAY = 0
            const val CRAFT_RUNES_WITH_ABYSSAL_TITAN = 1
            const val PICKLOCK_YANILLE_DUNGEON = 2
            const val EMPTY_GIANT_POUCH_AT_OURANIA = 3
        }

        private val OURANIA_ALTAR = Location(3315, 4810, 0)

        fun isAtOuraniaAltar(player: Player): Boolean =
            player.location.withinDistance(OURANIA_ALTAR, 4)

        private fun inCrossbowTown(location: Location): Boolean =
            location.z == 0 && (
                (location.x in 2544..2623 && location.y in 3072..3115) ||
                (location.x in 2700..2743 && location.y in 3265..3300)
            )

        fun makeRuneCrossbowFromScratch(player: Player, product: Int, source: Location = player.location, original: Int = -1) {
            if (player.isArtificial || !inCrossbowTown(player.location) || !inCrossbowTown(source)) return
            val diary = player.achievementDiaryManager.getDiary(DiaryType.ARDOUGNE) ?: return
            val step = when (product) {
                Items.SINEW_9436 -> Diary.CrossbowStep.SINEW
                Items.CROSSBOW_STRING_9438 -> Diary.CrossbowStep.STRING
                Items.YEW_STOCK_9452 -> Diary.CrossbowStep.STOCK
                Items.RUNITE_LIMBS_9431 -> Diary.CrossbowStep.LIMBS
                Items.RUNITE_CBOW_U_9465 -> Diary.CrossbowStep.ASSEMBLE
                Items.RUNE_CROSSBOW_9185 -> Diary.CrossbowStep.STRING_CROSSBOW
                else -> return
            }
            // Oak roots provide an alternative to sinew for the crossbow string.
            if (step == Diary.CrossbowStep.STRING && original == Items.OAK_ROOTS_6043) {
                diary.recordArdougneCrossbowStep(player, Diary.CrossbowStep.SINEW)
            }
            diary.recordArdougneCrossbowStep(player, step)
        }

        object EasyTasks {
            const val WIZARD_CROMPERTY_TELEPORT_TO_ESSENCE_MINE = 0
            const val STEAL_FROM_STALL_OR_GUARD = 1 // Outside
            const val SELL_SILK_TO_TRADER = 2
            const val USE_ALTAR_IN_WEST_ARD = 3
            const val ENTER_CASTLE_WARS_WAITING_ROOM = 4
            const val FISH_ON_FISHING_TRAWLER = 5 // Outside
            const val ENTER_COMBAT_TRAINING_CAMP = 6
            const val TALK_TO_CIVILIAN_ABOUT_CAT = 7
            const val KILL_UNICOW_IN_TOWER_OF_LIFE = 8
            const val GET_CIVILIAN_TO_THROW_TOMATO = 9
            const val SAIL_TO_KARAMJA = 10 // Outside
            const val PICK_LOCK_DOOR_EAST_OF_GEM_STALL = 11 // Outside
            const val SPEND_PENGUIN_POINTS_AT_ZOO = 12 // Outside
            const val USE_SUMMONING_OBELISK = 13 // Outside
            const val POP_BALLOON_IN_MONASTERY = 14 // Outside
            const val BUY_WATER_VIAL_FROM_GENERAL_STORE = 15
            const val USE_NOTICEBOARD_NEAR_OBSERVATORY = 16
            const val KILL_SOMETHING_ON_KHAZARD_BATTLEFIELD = 17
            const val BUY_SKEWERED_KEBAB_AT_POISON_ARROW = 18
            const val VIEW_HUNTER_EQUIPMENT_IN_ALECKS_SHOP = 19
            const val TALK_TO_HEAD_SERVANT_AT_SERVANTS_GUILD = 20
            const val USE_RING_OF_DUELING_TO_CASTLE_WARS = 21
            const val TALK_TO_TINDEL_MERCHANT_ABOUT_SWORDS = 22
        }

        object MediumTasks {
            const val ENTER_UNICORN_PEN_USING_FAIRY_RINGS = 0
            const val TELEPORT_TO_WILDERNESS_USING_LEVER = 1 // Outside
            const val GRAPPLE_OVER_YANILLE_SOUTHERN_WALL = 2 // Outside
            const val CRAFT_RUNES_AT_OURANIA_ALTAR = 3 // Outside
            const val SELL_RUBIUM_TO_EZEKIAL_LOVECRAFT = 4
            const val PICK_WATERMELONS_FROM_FARMING_PATCH = 5 // Outside
            const val CAST_ARDOUGNE_TELEPORT = 6 // Outside
            const val TRAVEL_TO_CASTLE_WARS_BY_BALLOON = 7 // Outside
            const val CLAIM_BUCKETS_OF_SAND_FROM_BERT = 8 // Outside
            const val RETURN_TO_PAST_AND_TALK_TO_SARAH = 9 // Outside
            const val CATCH_FISH_AT_FISHING_PLATFORM = 10
            const val CROSS_RIVER_DOUGNE_USING_LOG_BALANCE = 11 // Outside
            const val PICKPOCKET_MASTER_FARMER = 12 // Outside
            const val STEAL_NATURE_RUNE_FROM_CHEST = 13
            const val MINE_COAL_EAST_OF_ARD = 14
            const val KILL_SWORDCHICK_IN_TOWER_OF_LIFE = 15
        }

        object HardTasks {
            const val RECHARGE_BRACELET_OR_NECKLACE_AT_LEGENDS_GUILD = 0 // Outside
            const val KILL_SHADOW_WARRIOR_IN_LEGENDS_GUILD_BASEMENT = 1
            const val ENTER_MAGIC_GUILD_IN_YANILLE = 2 // Outside
            const val USE_MAGIC_GUILD_PORTAL_TO_THORMACS_TOWER = 3
            const val BE_ON_WINNING_SIDE_IN_CASTLE_WARS = 4
            const val CAST_OURANIA_TELEPORT_SPELL = 5 // Outside
            const val PICKPOCKET_WATCHMAN_WHILE_WEARING_GLOVES = 6 // Outside
            const val KILL_FROGEEL_IN_TOWER_OF_LIFE = 7
            const val ZOOKEEPER_PUT_YOU_IN_MONKEY_CAGE = 8 // Outside
            const val KILL_OWN_JADE_VINE_AFTER_BACK_TO_MY_ROOTS = 9
            const val USE_AIR_GUITAR_EMOTE_NEAR_MUSICIAN = 10 // Outside
            const val CAST_WATCHTOWER_TELEPORT = 11 // Outside
            const val CROSS_MONKEY_BARS_IN_AGILITY_DUNGEON = 12 // Outside
            const val CATCH_RED_SALAMANDER_OUTSIDE_OURANIA_ALTAR = 13
            const val PICK_PAPAYA_OR_COCONUT_NEAR_TREE_GNOME_VILLAGE = 14 // Outside
            const val STEAL_BLOOD_RUNES_FROM_CHAOS_DRUID_TOWER = 15
            const val USE_CATAPULT_IN_CASTLE_WARS_AFTER_CONSTRUCTION = 16
        }
    }

    override fun defineAreaBorders() = arrayOf(COMBAT_TRAINING_CAMP_AREA)

    override fun onAreaVisited(player: Player) {
        if (inBorders(player, COMBAT_TRAINING_CAMP_AREA)) {
            finishTask(player, DiaryLevel.EASY, EasyTasks.ENTER_COMBAT_TRAINING_CAMP)
        }
    }

    override fun onPrayerPointsRecharged(player: Player, event: PrayerPointsRechargeEvent) {
        if (player.viewport.region?.id == PLAGUE_CITY_REGION && event.altar.id == Scenery.ALTAR_34616) {
            finishTask(
                player,
                DiaryLevel.EASY,
                EasyTasks.USE_ALTAR_IN_WEST_ARD
            )
        }
    }

    override fun onInteracted(player: Player, event: InteractionEvent) {
        when (player.viewport.region?.id) {
            OBSERVATORY_REGION -> if (event.target.id == Scenery.SHOOTING_STAR_NOTICEBOARD_38669 && event.option == "read") {
                finishTask(
                    player,
                    DiaryLevel.EASY,
                    EasyTasks.USE_NOTICEBOARD_NEAR_OBSERVATORY,
                )
            }
            CASTLE_WAR_REGION -> if(event.target.id in intArrayOf(Scenery.ZAMORAK_PORTAL_4388, Scenery.GUTHIX_PORTAL_4408, Scenery.SARADOMIN_PORTAL_4387)  && event.option == "enter") {
                finishTask(
                    player,
                    DiaryLevel.EASY,
                    EasyTasks.ENTER_CASTLE_WARS_WAITING_ROOM,
                )

            }
         }
    }

    override fun onDialogueOptionSelected(player: Player, event: DialogueOptionSelectionEvent) {
        when (event.dialogue) {
            is CivilianDialogue -> {
                if (event.currentStage == 3) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.TALK_TO_CIVILIAN_ABOUT_CAT,
                    )
                }
            }

            is TindelMerchantDialogue -> {
                if (event.currentStage == 5) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.TALK_TO_TINDEL_MERCHANT_ABOUT_SWORDS,
                    )
                }
            }

            is AleckDialogue -> {
                if (event.currentStage == 10) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.VIEW_HUNTER_EQUIPMENT_IN_ALECKS_SHOP,
                    )
                }
            }

            is RecruiterDialogue -> {
                if(event.currentStage == 3) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.GET_CIVILIAN_TO_THROW_TOMATO,
                    )
                }
            }
        }
    }

    override fun onNpcKilled(player: Player, event: NPCKillEvent) {


        when (player.viewport.region?.id) {
            CREATURE_CREATION_UNDERGROUND_REGION -> {
                if (event.npc.id == NPCs.TOL_UNICOW_5603) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.KILL_UNICOW_IN_TOWER_OF_LIFE,
                    )
                }
                if (event.npc.id == NPCs.TOL_SWORDCHICK_5595) {
                    finishTask(
                        player,
                        DiaryLevel.MEDIUM,
                        MediumTasks.KILL_SWORDCHICK_IN_TOWER_OF_LIFE,
                    )
                }
                if (event.npc.id == NPCs.TOL_FROGEEL_5593) {
                    finishTask(
                        player,
                        DiaryLevel.HARD,
                        HardTasks.KILL_FROGEEL_IN_TOWER_OF_LIFE,
                    )
                }
            }

            BATTLEFIELD_REGION -> {
                val name = event.npc.name.lowercase()
                if (name.contains("gnome") || name.contains("khazard")) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.KILL_SOMETHING_ON_KHAZARD_BATTLEFIELD
                    )
                }
            }

            LEGEND_GUILD_BASEMENT -> if (event.npc.id == NPCs.SHADOW_WARRIOR_158) {
                finishTask(
                    player,
                    DiaryLevel.HARD,
                    HardTasks.KILL_SHADOW_WARRIOR_IN_LEGENDS_GUILD_BASEMENT
                )
            }
        }
    }

    override fun onTeleported(player: Player, event: TeleportEvent) {
        when (event.source) {
            is Item -> if (event.method == TeleportMethod.JEWELRY && event.source.id in RING_OF_DUELING) {
                if (event.location == CASTLE_WARS_LOCATION) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.USE_RING_OF_DUELING_TO_CASTLE_WARS,
                    )
                }
            }

            is core.game.node.scenery.Scenery -> if (event.source.id in WIZARD_PORTAL) {
                if (event.location == THORMAC_TOWER_LOCATION) {
                    finishTask(
                        player,
                        DiaryLevel.HARD,
                        HardTasks.USE_MAGIC_GUILD_PORTAL_TO_THORMACS_TOWER,
                    )
                }
            }

            is NPC ->
                if (event.method == TeleportMethod.NPC && event.source.id == NPCs.CROMPERTY_2328) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.WIZARD_CROMPERTY_TELEPORT_TO_ESSENCE_MINE,
                    )
                }
        }
    }

    override fun onResourceProduced(player: Player, event: ResourceProducedEvent) {
        when (player.viewport.region?.id) {
            MONASTERY_REGION -> {
                if (event.source.id == Scenery.ROCKS_2097 && event.itemId == Items.COAL_453) {
                    finishTask(
                        player,
                        DiaryLevel.MEDIUM,
                        MediumTasks.MINE_COAL_EAST_OF_ARD,
                    )
                }
            }

            OURANIA_SALAMANDERS_REGION -> {
                if (event.source.id == Scenery.YOUNG_TREE_19663 && event.itemId == Items.RED_SALAMANDER_10147) {
                    finishTask(
                        player,
                        DiaryLevel.HARD,
                        HardTasks.CATCH_RED_SALAMANDER_OUTSIDE_OURANIA_ALTAR,
                    )
                }
            }

            FISHING_PLATFORM_REGION -> {
                if (event.source.id == NPCs.FISHING_SPOT_316) {
                    if (event.itemId == Fish.SARDINE.id || event.itemId == Fish.HERRING.id || event.itemId == Fish.ANCHOVY.id) {
                        finishTask(
                            player,
                            DiaryLevel.MEDIUM,
                            MediumTasks.CATCH_FISH_AT_FISHING_PLATFORM,
                        )
                    }
                }
            }

            CHAOS_DRUID_TOWER_UNDERGROUND_REGION -> {
                if (event.source.id == Scenery.CHEST_2569 && event.itemId == Items.BLOOD_RUNE_565) {
                    finishTask(
                        player,
                        DiaryLevel.HARD,
                        HardTasks.STEAL_BLOOD_RUNES_FROM_CHAOS_DRUID_TOWER,
                    )
                }
            }
        }

        if (inBorders(player, ARDOUGNE_NATURE_RUNE_CHEST_AREA)) {
            if (event.source.id == Scenery.CHEST_2567 && event.itemId == Items.NATURE_RUNE_561) {
                finishTask(
                    player,
                    DiaryLevel.MEDIUM,
                    MediumTasks.STEAL_NATURE_RUNE_FROM_CHEST,
                )
            }
        }
    }

    override fun onDialogueOpened(player: Player, event: DialogueOpenEvent) {
        when (event.dialogue) {
            is ChiefServantDialogue -> {
                finishTask(
                    player,
                    DiaryLevel.EASY,
                    EasyTasks.TALK_TO_HEAD_SERVANT_AT_SERVANTS_GUILD,
                )
            }

        }
    }

    override fun onFairyRingDialed(player: Player, event: FairyRingDialEvent) {
        if (event.fairyRing == FairyRing.BIS) {
            finishTask(
                player,
                DiaryLevel.MEDIUM,
                MediumTasks.ENTER_UNICORN_PEN_USING_FAIRY_RINGS,
            )
        }
    }

    override fun onSummoningPointsRecharged(player: Player, event: SummoningPointsRechargeEvent) {
        when (player.viewport.region?.id) {
            FIGHT_ARENA_REGION -> {
                if (event.obelisk.id == Scenery.SMALL_OBELISK_29954) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.USE_SUMMONING_OBELISK,
                    )
                }
            }
        }
    }

}