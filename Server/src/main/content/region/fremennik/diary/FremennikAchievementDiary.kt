package content.region.fremennik.diary

import content.global.plugins.iface.AppearanceInterface
import content.global.travel.fairyring.FairyRing
import content.minigame.barbassault.dialogue.CaptainCainDialogue
import content.region.fremennik.rellekka.dialogue.RellekkaHuntingExpertDialogue
import content.region.fremennik.rellekka.quest.viking.dialogue.ChieftanBrundtDialogue
import core.api.getStatLevel
import core.api.inBorders
import core.api.inEquipment
import core.game.diary.DiaryAreaTask
import core.game.diary.DiaryEventHookBase
import core.game.diary.DiaryLevel
import core.game.event.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.world.map.zone.ZoneBorders
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

class FremennikAchievementDiary : DiaryEventHookBase(DiaryType.FREMENNIK) {
    companion object {
        private const val ATTRIBUTE_SEAWEED_PICKED = "diary:fremennik:seaweed-picked"
        private const val ATTRIBUTE_ROCK_CRAB_KILLCOUNT = "diary:fremennik:rock-crabs-killed"
        private const val ATTRIBUTE_BARBARIAN_FISHING_TRAINING = "barbtraining:fishing"
        private const val ATTRIBUTE_BARBARIAN_HUNTING_TRAINING = "barbtraining:hunting"
        private const val ATTRIBUTE_DAGANNOTHS_KILLCOUNT = "diary:fremennik:dagannoths-killed"

        private val WINDSWEPT_TREE_AREA = ZoneBorders(2743, 3718, 2750, 3737)
        private val RELLEKKA_HUNTING_AREA = ZoneBorders(2723, 3776, 2743, 3796)
        private val ECTERNIA_TREE_AREA = ZoneBorders(2592, 3887, 2620, 3899)
        private val RELLEKKA_BLACKSMITH_AREA = ZoneBorders(2616, 3658, 2621, 3668)

        private val FISHING_SPOTS = arrayOf(NPCs.FISHING_SPOT_309, NPCs.FISHING_SPOT_334, NPCs.FISHING_SPOT_324, NPCs.FISHING_SPOT_322)
        private val ROCK_CRABS = arrayOf(NPCs.HORROR_ROCKCRAB_1265, NPCs.HORROR_ROCKCRAB_SMALL_1267)
        private val CAVE_CRAWLERS = arrayOf(NPCs.SLAYER_CAVE_CRAWLER_1_1600, NPCs.SLAYER_CAVE_CRAWLER_2_1601, NPCs.SLAYER_CAVE_CRAWLER_3_1602, NPCs.SLAYER_CAVE_CRAWLER_4_1603)
        private val DAGANNOTHS = arrayOf(NPCs.DAGANNOTH_2455, NPCs.DAGANNOTH_2456, NPCs.DAGANNOTH_PRIME_2882, NPCs.DAGANNOTH_REX_2883, NPCs.DAGANNOTH_SUPREME_2881)
        private val ICE_TROLLS = arrayOf(NPCs.FRIS_BABY_TROLL_5521, NPCs.FRIS_TROLLM_5522, NPCs.FRIS_TROLLF_5523, NPCs.ICE_TROLL_GRUNT_5524, NPCs.FRIS_BABY_TROLL_PC_5525, NPCs.FRIS_TROLLM_PC_5526, NPCs.FRIS_TROLLF_PC_5527, NPCs.FRIS_TROLL_BODYGUARD_PC_5528, NPCs.FRIS_BABY_TROLL_LOWXP_5473, NPCs.FRIS_TROLLM_LOWXP_5474, NPCs.FRIS_TROLLF_LOWXP_5475, NPCs.FRIS_TROLL_BODYGUARD_LOWXP_5476)

        object EasyTasks {
            const val SLAYER_CAVE_KILL_CAVE_CRAWLER = 0
            const val KILL_5_ROCK_CRABS = 1
            const val MAINLAND_FIND_HIGHEST_TREE = 2
            const val BARBARIAN_ASSAULT_VIEW_REWARDS = 3
            const val OTTO_GODBLESSED_LEARN_BARBARIAN_FISHING = 4
            const val PICK_3_SEAWEED = 5
            const val FIND_HUNTING_EXPERT = 6
            const val PIER_CATCH_FISH = 7
            const val GATE_OBELISK_RECHARGE_POINTS = 8
            const val KILL_ADULT_BLACK_UNICORN = 9
        }

        object MediumTasks {
            const val LEARN_HISTORY_FROM_CHIEFTAIN_BRUNDT = 0
            const val TOWER_GUARDS_WATCH_SHOUTING_MATCH = 1
            const val INTERACT_WITH_PET_ROCK = 2
            const val MAKE_3_VIALS = 3
            const val CHARM_FOSSEGRIMEN_RAW_BASS = 4
            const val KILL_ICE_TROLL_WHILE_WEARING_YAK_ARMOR = 5
            const val MAKE_CHEESE_WITH_CHURN = 6
            const val DIAL_FAIRY_RING_MOUNTAINTOP = 7
            const val BROWSE_BOOT_COLORS_YRSA = 8
            const val HUNT_SABRE_TOOTHED_KYATT = 9
            const val STEAL_FISH_FROM_STALL = 10
        }

        object HardTasks {
            const val KILL_3_DAGANNOTHS = 0
            const val FREMENNIK_HONORIFIC_ARMOR = 1
            const val COMPLETE_BARBARIAN_OUTPOST_AGILITY_COURSE = 2
            const val LUNAR_ISLE_MINE_PURE_ESSENCE = 3
            const val MAKE_BARBARIAN_PYRE_SHIP_ARCTIC_PINE = 4
            const val CATCH_TUNA_WITHOUT_HARPOON = 5
            const val BAKE_PIE_WITH_MAGIC = 6 // Outside
            const val KILL_MITHRIL_DRAGON = 7
            const val GET_MAHOGANY_FROM_ETCETERIA = 8
        }
    }

    override val areaTasks
        get() =
            arrayOf(
                DiaryAreaTask(
                    WINDSWEPT_TREE_AREA,
                    DiaryLevel.EASY,
                    EasyTasks.MAINLAND_FIND_HIGHEST_TREE,
                    5650
                ),
            )

    // when (event.attribute) {
    //            "/save:$ATTRIBUTE_BARBARIAN_FISHING_TRAINING" -> {
    //                if (event.value !is Boolean) return
    //                if (event.value) {
    //                    finishTask(
    //                        player,
    //                        DiaryLevel.EASY,
    //                        EasyTasks.OTTO_GODBLESSED_LEARN_BARBARIAN_FISHING,
    //                        5652
    //                    )
    //                }
    //            }
    //        }

    override fun onDialogueOpened(
        player: Player,
        event: DialogueOpenEvent,
    ) {
        when (event.dialogue) {
            is CaptainCainDialogue -> {
                finishTask(
                    player,
                    DiaryLevel.EASY,
                    EasyTasks.BARBARIAN_ASSAULT_VIEW_REWARDS,
                    5651
                )
            }

            is RellekkaHuntingExpertDialogue -> {
                finishTask(
                    player,
                    DiaryLevel.EASY,
                    EasyTasks.FIND_HUNTING_EXPERT,
                    5654
                )
            }
        }
    }

    override fun onDialogueOptionSelected(
        player: Player,
        event: DialogueOptionSelectionEvent,
    ) {
        when (event.dialogue) {
            is ChieftanBrundtDialogue -> {
                if (event.currentStage == 632) {
                    finishTask(
                        player,
                        DiaryLevel.MEDIUM,
                        MediumTasks.LEARN_HISTORY_FROM_CHIEFTAIN_BRUNDT,
                        5658
                    )
                }
            }
        }
    }

    override fun onResourceProduced(
        player: Player,
        event: ResourceProducedEvent,
    ) {
        when (player.viewport.region!!.id) {
            10553 ->
                if (event.source.id in FISHING_SPOTS) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.PIER_CATCH_FISH,
                        5655
                    )
                } else if (event.itemId == Items.CHEESE_1985) {
                    finishTask(
                        player,
                        DiaryLevel.MEDIUM,
                        MediumTasks.MAKE_CHEESE_WITH_CHURN,
                        5664
                    )
                } else if (event.source.id == Scenery.FISH_STALL_4277) {
                    finishTask(
                        player,
                        DiaryLevel.MEDIUM,
                        MediumTasks.STEAL_FISH_FROM_STALL,
                        5668
                    )
                }
        }
    }

    override fun onNpcKilled(
        player: Player,
        event: NPCKillEvent,
    ) {
        when (player.viewport.region!!.id) {
            10042, 10554 ->
                if (event.npc.id in ROCK_CRABS) {
                    progressIncrementalTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.KILL_5_ROCK_CRABS,
                        5649,
                        1,
                    )//todo
                }

            11164 ->
                if (event.npc.id in CAVE_CRAWLERS) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.SLAYER_CAVE_KILL_CAVE_CRAWLER,
                        5648
                    )
                }

            10808, 10809 ->
                if (event.npc.id == NPCs.BLACK_UNICORN_133) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.KILL_ADULT_BLACK_UNICORN,
                        5657
                    )
                }

            9886, 10142, 11589 ->
                if (event.npc.id in DAGANNOTHS) {
                    progressIncrementalTask(
                        player,
                        DiaryLevel.HARD,
                        HardTasks.KILL_3_DAGANNOTHS,
                        5669,
                        1,
                    )//todo
                }

            6995 ->
                if (event.npc.id == NPCs.BRUT_MITHRIL_DRAGON_5363) {
                    finishTask(
                        player,
                        DiaryLevel.HARD,
                        HardTasks.KILL_MITHRIL_DRAGON,
                        5676
                    )
                }

            9276, 9532 ->
                if (event.npc.id in ICE_TROLLS && inEquipment(player, Items.YAK_HIDE_ARMOUR_10822, 1)) {
                    finishTask(
                        player,
                        DiaryLevel.MEDIUM,
                        MediumTasks.KILL_ICE_TROLL_WHILE_WEARING_YAK_ARMOR,
                        5663
                    )
                }
        }
    }

    override fun onPickedUp(
        player: Player,
        event: PickUpEvent,
    ) {
        when (player.viewport.region!!.id) {
            10810 ->
                if (event.itemId == Items.SEAWEED_401) {
                    progressIncrementalTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.PICK_3_SEAWEED,
                        5653,
                        3,
                    )
                }
        }
    }

    override fun onFairyRingDialed(
        player: Player,
        event: FairyRingDialEvent,
    ) {
        if (event.fairyRing == FairyRing.DKS) {
            finishTask(
                player,
                DiaryLevel.MEDIUM,
                MediumTasks.DIAL_FAIRY_RING_MOUNTAINTOP,
                5665
            )
        }
    }

    override fun onSummoningPointsRecharged(
        player: Player,
        event: SummoningPointsRechargeEvent,
    ) {
        when (player.viewport.region!!.id) {
            10552 ->
                if (event.obelisk.id == Scenery.SMALL_OBELISK_29944) {
                    finishTask(
                        player,
                        DiaryLevel.EASY,
                        EasyTasks.GATE_OBELISK_RECHARGE_POINTS,
                        5656
                    )
                }
        }
    }

    override fun onInterfaceClosed(
        player: Player,
        event: InterfaceCloseEvent,
    ) {
        when (event.component.id) {
            AppearanceInterface.YRSA_SHOE_STORE_INTERFACE_ID ->
                if (player.viewport.region!!.id == 10297) {
                    finishTask(
                        player,
                        DiaryLevel.MEDIUM,
                        MediumTasks.BROWSE_BOOT_COLORS_YRSA,
                        5666
                    )
                }
        }
    }

    override fun onInteracted(
        player: Player,
        event: InteractionEvent,
    ) {
        when (player.viewport.region!!.id) {
            9377 ->
                if (event.target.id == Scenery.ROCK_16684 && event.option == "mine") {
                    finishTask(
                        player,
                        DiaryLevel.HARD,
                        HardTasks.LUNAR_ISLE_MINE_PURE_ESSENCE,
                        5672
                    )
                }

            10811 ->
                if (event.target.id == Scenery.COLLAPSED_TRAP_19233 &&
                    inBorders(
                        player,
                        RELLEKKA_HUNTING_AREA,
                    ) &&
                    event.option == "dismantle"
                ) {
                    finishTask(
                        player,
                        DiaryLevel.MEDIUM,
                        MediumTasks.HUNT_SABRE_TOOTHED_KYATT,
                        5667
                    )
                }
        }

        if (event.option == "watch-shouting") {
            finishTask(
                player,
                DiaryLevel.MEDIUM,
                MediumTasks.TOWER_GUARDS_WATCH_SHOUTING_MATCH,
                5659
            )
        }

        if (event.target.id == Items.PET_ROCK_3695 && event.option == "interact") {
            finishTask(
                player,
                DiaryLevel.MEDIUM,
                MediumTasks.INTERACT_WITH_PET_ROCK,
                5660
            )
        }
    }

    override fun onButtonClicked(
        player: Player,
        event: ButtonClickEvent,
    ) {
        when {
            inBorders(player, RELLEKKA_BLACKSMITH_AREA) -> {
                if (event.iface == Components.CRAFTING_GLASS_542 &&
                    event.buttonId == 38 &&
                    getStatLevel(
                        player,
                        Skills.CRAFTING,
                    ) >= 33
                ) {
                    finishTask(
                        player,
                        DiaryLevel.MEDIUM,
                        MediumTasks.MAKE_3_VIALS,
                        5661
                    )
                }
            }
        }
    }
}
