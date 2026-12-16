package content.global.plugins.item

import content.data.Quests

import core.api.hasRequirement
import core.api.visualize
import core.api.runTask
import core.game.node.entity.player.Player
import core.game.world.update.flag.context.Graphics
import core.api.isQuestComplete
import core.api.sendMessage
import core.game.interaction.InteractionListener
import core.game.node.entity.player.link.quest.QuestRepository
import shared.consts.Items

class QuestItemRequirementPlugin : InteractionListener {

    private val fremennikIslesEquipment = intArrayOf(Items.HELM_OF_NEITIZNOT_10828, Items.HELM_OF_NEITIZNOT_E_12680, Items.HELM_OF_NEITIZNOT_CHARGED_12681)
    private val fremennikTrialsEquipment = intArrayOf(Items.BERSERKER_HELM_3751, Items.BERSERKER_HELM_13408, Items.BERSERKER_HELM_E_12674, Items.BERSERKER_HELM_CHARGED_12675, Items.FREMENNIK_HELM_3748, Items.WARRIOR_HELM_3753, Items.WARRIOR_HELM_13409, Items.WARRIOR_HELM_CHARGED_12677, Items.WARRIOR_HELM_E_12676, Items.ARCHER_HELM_3749, Items.ARCHER_HELM_13407, Items.ARCHER_HELM_CHARGED_12673, Items.ARCHER_HELM_E_12672, Items.ROCK_SHELL_HELM_6128, Items.ROCK_SHELL_HELM_10613, Items.ROCK_SHELL_HELM_13411, Items.ROCK_SHELL_LEGS_6130, Items.ROCK_SHELL_LEGS_13413, Items.ROCK_SHELL_PLATE_6129, Items.ROCK_SHELL_PLATE_13412, Items.ROCK_SHELL_BOOTS_6145, Items.ROCK_SHELL_BOOTS_13421, Items.ROCK_SHELL_GLOVES_6151, Items.ROCK_SHELL_GLOVES_13424, Items.SPINED_HELM_6131, Items.SPINED_HELM_10614, Items.SPINED_HELM_13414, Items.SPINED_BODY_6133, Items.SPINED_BODY_13415, Items.SPINED_CHAPS_6135, Items.SPINED_CHAPS_13416, Items.SPINED_GLOVES_6149, Items.SPINED_GLOVES_13423, Items.SPINED_BOOTS_6143, Items.SPINED_BOOTS_13420, Items.SKELETAL_HELM_6137, Items.SKELETAL_HELM_10604, Items.SKELETAL_HELM_13417, Items.SKELETAL_TOP_6139, Items.SKELETAL_TOP_13418, Items.SKELETAL_BOTTOMS_6141, Items.SKELETAL_BOTTOMS_13419, Items.SKELETAL_GLOVES_6153, Items.SKELETAL_GLOVES_13425, Items.SKELETAL_BOOTS_6147, Items.SKELETAL_BOOTS_13422, Items.FREMENNIK_HAT_3798, Items.FREMENNIK_ROBE_3793, Items.FREMENNIK_SKIRT_3795, Items.FREMENNIK_BOOTS_3791, Items.FREMENNIK_CLOAK_3759, Items.FREMENNIK_CLOAK_3761, Items.FREMENNIK_CLOAK_3763, Items.FREMENNIK_CLOAK_3765, Items.FREMENNIK_CLOAK_3777, Items.FREMENNIK_CLOAK_3779, Items.FREMENNIK_CLOAK_3781, Items.FREMENNIK_CLOAK_3783, Items.FREMENNIK_CLOAK_3785, Items.FREMENNIK_CLOAK_3787, Items.FREMENNIK_CLOAK_3789, Items.FREMENNIK_SHIRT_3767, Items.FREMENNIK_SHIRT_3769, Items.FREMENNIK_SHIRT_3771, Items.FREMENNIK_SHIRT_3773, Items.FREMENNIK_SHIRT_3775, Items.FREMENNIK_BLADE_3757, Items.FREMENNIK_SHIELD_3758, Items.GLOVES_3799)
    private val fremennikIslesDuringQuestEquipment = intArrayOf(Items.YAK_HIDE_ARMOUR_10822, Items.YAK_HIDE_ARMOUR_10824, Items.FREMENNIK_ROUND_SHIELD_10826)
    private val avasBackpacks = intArrayOf(Items.AVAS_ACCUMULATOR_10499, Items.AVAS_ATTRACTOR_10498)
    private val lostCityWeapons = intArrayOf(Items.DRAGON_DAGGER_1215, Items.DRAGON_DAGGER_P_1231, Items.DRAGON_DAGGER_P_PLUS_5680, Items.DRAGON_DAGGER_P_PLUS_PLUS_5698, Items.DRAGON_LONGSWORD_1305)
    private val crystalEquipment = intArrayOf(Items.NEW_CRYSTAL_BOW_4212, Items.CRYSTAL_BOW_FULL_4214, Items.CRYSTAL_BOW_9_10_4215, Items.CRYSTAL_BOW_8_10_4216, Items.CRYSTAL_BOW_7_10_4217, Items.CRYSTAL_BOW_6_10_4218, Items.CRYSTAL_BOW_5_10_4219, Items.CRYSTAL_BOW_4_10_4220, Items.CRYSTAL_BOW_3_10_4221, Items.CRYSTAL_BOW_2_10_4222, Items.CRYSTAL_BOW_1_10_4223, Items.NEW_CRYSTAL_SHIELD_4224, Items.CRYSTAL_SHIELD_FULL_4225, Items.CRYSTAL_SHIELD_9_10_4226, Items.CRYSTAL_SHIELD_8_10_4227, Items.CRYSTAL_SHIELD_7_10_4228, Items.CRYSTAL_SHIELD_6_10_4229, Items.CRYSTAL_SHIELD_5_10_4230, Items.CRYSTAL_SHIELD_4_10_4231, Items.CRYSTAL_SHIELD_3_10_4232, Items.CRYSTAL_SHIELD_2_10_4233, Items.CRYSTAL_SHIELD_1_10_4234)
    private val dragonSlayerEquipment = intArrayOf(Items.RUNE_PLATEBODY_1127, Items.RUNE_PLATEBODY_G_10798, Items.RUNE_PLATEBODY_G_2615, Items.RUNE_PLATEBODY_G_13800, Items.RUNE_PLATEBODY_T_10800, Items.RUNE_PLATEBODY_T_13805, Items.RUNE_PLATEBODY_T_2623, Items.ZAMORAK_PLATEBODY_2653, Items.SARADOMIN_PLATEBODY_2661, Items.GUTHIX_PLATEBODY_2669, Items.GREEN_DHIDE_BODY_1135, Items.DHIDE_BODY_G_7370, Items.DHIDE_BODY_T_7372)
    private val questCapes = intArrayOf(Items.QUEST_POINT_CAPE_9813, Items.QUEST_POINT_HOOD_9814)
    private val godBooks = intArrayOf(Items.DAMAGED_BOOK_3839,Items.DAMAGED_BOOK_3841,Items.DAMAGED_BOOK_3843)
    private val pharaohScepters = intArrayOf(Items.PHARAOHS_SCEPTRE_3_9044, Items.PHARAOHS_SCEPTRE_3_9045, Items.PHARAOHS_SCEPTRE_2_9046, Items.PHARAOHS_SCEPTRE_2_9047, Items.PHARAOHS_SCEPTRE_1_9048, Items.PHARAOHS_SCEPTRE_1_9049, Items.PHARAOHS_SCEPTRE_9050, Items.PHARAOHS_SCEPTRE_9051)
    private val initiateArmour = intArrayOf(Items.INITIATE_SALLET_5574, Items.INITIATE_HAUBERK_5575, Items.INITIATE_CUISSE_5576)
    private val proselyteArmour = intArrayOf(Items.PROSELYTE_SALLET_9672, Items.PROSELYTE_HAUBERK_9674, Items.PROSELYTE_CUISSE_9676, Items.PROSELYTE_TASSET_9678)
    private val spiritShields = intArrayOf(Items.SPIRIT_SHIELD_13734, Items.BLESSED_SPIRIT_SHIELD_13736, Items.ARCANE_SPIRIT_SHIELD_13738, Items.DIVINE_SPIRIT_SHIELD_13740, Items.ELYSIAN_SPIRIT_SHIELD_13742, Items.SPECTRAL_SPIRIT_SHIELD_13744)
    private val dagonHaiRobes = intArrayOf(Items.DAGONHAI_HAT_14499, Items.DAGONHAI_ROBE_TOP_14497, Items.DAGONHAI_ROBE_BOTTOM_14501)
    override fun defineListeners() {
        onEquip(fremennikTrialsEquipment) { player, _ ->
            return@onEquip hasRequirement(player, Quests.THE_FREMENNIK_TRIALS.questName)
        }

        onEquip(fremennikIslesEquipment) { player, _ ->
            return@onEquip hasRequirement(player, Quests.THE_FREMENNIK_ISLES.questName)
        }

        onEquip(avasBackpacks) { player, _ ->
            return@onEquip hasRequirement(player, Quests.ANIMAL_MAGNETISM.questName)
        }

        onEquip(lostCityWeapons) { player, _ ->
            return@onEquip hasRequirement(player, Quests.LOST_CITY.questName)
        }

        onEquip(Items.CAPE_OF_LEGENDS_1052) { player, _ ->
            return@onEquip hasRequirement(player, Quests.LEGENDS_QUEST.questName)
        }

        onEquip(dagonHaiRobes) { player, _ ->
            val miniQuestCompleted = player.getSavedData().activityData.hasKilledBork()
            val questCompleted = isQuestComplete(player, Quests.WHAT_LIES_BELOW.questName)

            when {
                !miniQuestCompleted && !questCompleted -> {
                    sendMessage(player, "You need to finish What Lies Below and kill Bork once in order to wear any of the Dagon'hai armour.")
                    return@onEquip false
                }
                !miniQuestCompleted -> {
                    sendMessage(player, "You need to kill Bork once in order to wear any of the Dagon'hai armour.")
                    return@onEquip false
                }
                !questCompleted -> {
                    sendMessage(player, "You need to finish the quest 'What Lies Below' in order to wear any of the Dagon'hai armour.")
                    return@onEquip false
                }
            }
            return@onEquip true
        }

        onEquip(questCapes) { player, _ ->
            val maxQP = QuestRepository.getQuests().values.sumOf { it.questPoints }
            if (player.questRepository.points < maxQP) {
                sendMessage(player,"You cannot equip the Quest cape without completing all available quests.",)
                return@onEquip false
            }
            return@onEquip true
        }

        onEquip(Items.WOLFBANE_2952) { player, _ ->
            return@onEquip hasRequirement(player, Quests.PRIEST_IN_PERIL.questName)
        }

        onEquip(Items.ANCIENT_MACE_11061) { player, _ ->
            return@onEquip hasRequirement(player, Quests.ANOTHER_SLICE_OF_HAM.questName)
        }

        onEquip(Items.ANCIENT_STAFF_4675) { player, _ ->
            return@onEquip hasRequirement(player, Quests.DESERT_TREASURE.questName)
        }

        onEquip(Items.ELEMENTAL_SHIELD_2890) { player, _ ->
            return@onEquip equipElemental(player, Quests.ELEMENTAL_WORKSHOP_I.questName, shared.consts.Graphics.ELEMENTAL_SHIELD_APPEAR_1_244, true)
        }
        onEquip(Items.MIND_SHIELD_9731) { player, _ ->
            return@onEquip equipElemental(player, Quests.ELEMENTAL_WORKSHOP_II.questName, shared.consts.Graphics.ELEMENTAL_SHIELD_APPEAR_2_809, true)
        }
        onEquip(Items.ELEMENTAL_HELMET_9729) { player, _ ->
            return@onEquip equipElemental(player, Quests.ELEMENTAL_WORKSHOP_II.questName, shared.consts.Graphics.ELEM2_ELEM_HELM_EQUIP_SPOT_2_811, false)
        }
        onEquip(Items.MIND_HELMET_9733) { player, _ ->
            return@onEquip equipElemental(player, Quests.ELEMENTAL_WORKSHOP_II.questName, shared.consts.Graphics.ELEM2_ELEM_HELM_EQUIP_SPOT_1_810, false)
        }

        onEquip(crystalEquipment) { player, _ ->
            return@onEquip hasRequirement(player, Quests.ROVING_ELVES.questName)
        }

        onEquip(dragonSlayerEquipment) { player, _ ->
            return@onEquip hasRequirement(player, Quests.DRAGON_SLAYER.questName)
        }

        onEquip(Items.DRAGON_SCIMITAR_4587) { player, _ ->
            return@onEquip hasRequirement(player, Quests.MONKEY_MADNESS.questName)
        }

        onEquip(Items.GLOVES_7462) { player, _ ->
            return@onEquip hasRequirement(player, Quests.RECIPE_FOR_DISASTER.questName)
        }

        onEquip(Items.SLAYER_HELMET_13263) { player, _ ->
            return@onEquip hasRequirement(player, Quests.SMOKING_KILLS.questName)
        }

        onEquip(Items.DRAGON_HALBERD_3204) { player, _ ->
            return@onEquip hasRequirement(player, Quests.REGICIDE.questName)
        }

        onEquip(Items.CLIMBING_BOOTS_3105) { player, _ ->
            return@onEquip hasRequirement(player, Quests.DEATH_PLATEAU.questName)
        }

        onEquip(godBooks) { player, _ ->
            return@onEquip hasRequirement(player, Quests.HORROR_FROM_THE_DEEP.questName)
        }

        onEquip(pharaohScepters) { player, _ ->
            return@onEquip hasRequirement(player, Quests.ICTHLARINS_LITTLE_HELPER.questName)
        }

        onEquip(Items.DRAGON_SQ_SHIELD_1187) { player, _ ->
            return@onEquip hasRequirement(player, Quests.LEGENDS_QUEST.questName)
        }

        onEquip(initiateArmour) { player, _ ->
            return@onEquip hasRequirement(player, Quests.RECRUITMENT_DRIVE.questName)
        }

        onEquip(proselyteArmour) { player, _ ->
            return@onEquip hasRequirement(player, Quests.THE_SLUG_MENACE.questName)
        }

        onEquip(spiritShields) { player, _ ->
            return@onEquip hasRequirement(player, Quests.SUMMERS_END.questName)
        }

        onEquip(Items.DRAGON_MACE_1434) { player, _ ->
            return@onEquip hasRequirement(player, Quests.HEROES_QUEST.questName)
        }

        onEquip(Items.DRAGON_BATTLEAXE_1377) { player, _ ->
            return@onEquip hasRequirement(player, Quests.HEROES_QUEST.questName)
        }

        onEquip(Items.DARKLIGHT_6746) { player, _ ->
            return@onEquip hasRequirement(player, Quests.SHADOW_OF_THE_STORM.questName)
        }
    }
    private fun equipElemental(player: Player, quest: String, graphic: Int, shield: Boolean): Boolean {
        if (!hasRequirement(player, quest)) return false
        if (shield) {
            player.appearance.isHideShield = true
            player.updateAppearance()
            visualize(player, -1, Graphics(graphic, 95))
            runTask(player, 2) {
                player.appearance.isHideShield = false
                player.updateAppearance()
            }
        } else {
            visualize(player, -1, graphic)
        }
        return true
    }
}
