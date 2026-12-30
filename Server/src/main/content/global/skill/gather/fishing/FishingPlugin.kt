package content.global.skill.gather.fishing

import content.data.GameAttributes
import content.global.plugin.item.equipment.fog_gloves.FOGGlovesManager
import content.global.skill.summoning.familiar.Forager
import content.region.kandarin.baxtorian.BarbarianTraining
import core.api.*
import core.game.event.ResourceProducedEvent
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.world.GameWorld
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Ceikry (original FishingPulse)
 */
class FishingPlugin : InteractionListener {
    override fun defineListeners() {
        defineInteraction(
            IntType.NPC, FishingSpot.getAllIds(), "net", "lure", "bait", "harpoon", "cage", "fish",
            allowedDistance = 1,
        ) { player, node, _ ->
            val spot = FishingSpot.forId(node.id) ?: return@defineInteraction true
            val option = spot.getOptionByName(getUsedOption(player)) ?: return@defineInteraction true
            FishingTask(player, node.asNpc(), option).start()
            true
        }
    }
}

private class FishingTask(
    player: Player,
    private val npc: NPC,
    private val option: FishingOption,
) : SkillingTask<NPC>(
    player, npc, cycleTicks = 5, strength = QueueStrength.WEAK, resetAnimation = true, interactionRange = 1,
) {
    override fun canStart(): Boolean {
        if (npc.id == NPCs.NPC_0_48_48_NEWBIEFISHING_952 &&
            !getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false) &&
            !inInventory(player, Items.SMALL_FISHING_NET_303)
        ) {
            sendNPCDialogue(
                player,
                NPCs.SURVIVAL_EXPERT_943,
                "Hang on a minute! Let's first make sure you know how to make a fire to cook those."
            )
            return false
        }
        return true
    }

    override fun onStart() {
        (player.familiarManager.familiar as? Forager)?.let {
            walkTo(it, player.location.transform(player.direction), near = true)
        }
        if (isBarehandEnabled(player) && option.isHarpoonType()) {
            sendMessage(player, "You start to lure the fish.")
            return
        }

        when (option.optionName) {
            "cage" ->
                sendMessage(
                    player,
                    if (option == FishingOption.LobsterCage)
                        "You attempt to catch a lobster."
                    else
                        "You attempt to catch a crayfish."
                )

            "harpoon" -> sendMessage(player, "You start harpooning fish.")
            "net" -> sendMessage(player, "You cast out your net...")
            "bait", "lure" -> {
                sendMessage(player, "You cast out your line...")
                sendMessage(player, "You attempt to catch a fish.")
            }

            else -> sendMessage(player, "You attempt to catch some fish...")
        }
    }

    override fun playAnimation() {
        val animationId =
            if (isBarehandEnabled(player) && option.isHarpoonType())
                Animations.ROMCOM_PLAYER_LISTENING_EXTRA_6709
            else
                option.animationId

        player.animate(Animation(animationId))
    }

    override fun process(): Boolean {
        (player.familiarManager.familiar as? Forager)?.handlePassiveAction()
        val bait = option.selectBait(player)
        if (option.bait != null && bait == null) return true
        val fish = option.rollFish(player, bait, isBarehandEnabled(player) && option.isHarpoonType()) ?: return false
        val bigFishId = Fish.getBigFish(fish)
        val chance = if (GameWorld.settings?.isDevMode == true) 10 else 5000
        val caughtId = if (bigFishId != null && RandomFunction.roll(chance)) bigFishId else fish.id
        val caught = inventoryTransaction(player) {
            (bait == null || removeItem(bait)) && addItem(caughtId)
        }
        if (!caught) return true

        val name = getItemName(fish.id).lowercase().removePrefix("raw ").removePrefix("big ")
        sendMessage(player, if (caughtId != fish.id) "You catch an enormous $name!" else "You catch a $name.")
        var xp = fish.xp

        // Barehand
        if (isBarehandEnabled(player) && option.isHarpoonType()) {
            val strXp = when (fish) {
                Fish.TUNA -> 8.0
                Fish.SWORDFISH -> 10.0
                Fish.SHARK -> 11.0
                else -> 0.0
            }
            rewardXP(player, Skills.STRENGTH, strXp)
        }

        // Gloves bonus
        if ((fish.id == Items.RAW_SWORDFISH_371 && inEquipment(player, Items.SWORDFISH_GLOVES_12860)) ||
            (fish.id == Items.RAW_SHARK_383 && inEquipment(player, Items.SHARK_GLOVES_12861))
        ) {
            xp += 100
            FOGGlovesManager.updateCharges(player)
        }

        if (isBarehandEnabled(player) &&
            option.isHarpoonType() &&
            !getAttribute(player, BarbarianTraining.FISHING_FULL, false)
        ) {
            sendDialogueLines(
                player,
                "You feel you have learned more of barbarian ways.",
                "Otto might wish to talk to you more."
            )
            setAttribute(player, BarbarianTraining.FISHING_FULL, true)
        }

        rewardXP(player, Skills.FISHING, xp)
        player.dispatch(ResourceProducedEvent(caughtId, 1, npc))
        return !canContinue()
    }

    override fun canContinue(): Boolean {
        if (isBarehandEnabled(player) && option.isHarpoonType()) {
            if (option.fishId.none { it.canCatchBarehanded(player) }) {
                sendDialogue(player, "You don't meet the requirements to barehand these fish.")
                return false
            }
        } else {
            if (!inInventory(player, option.tool) && !hasBarbTail(player, option)) {
                sendDialogue(player, "You need the proper equipment to fish here.")
                return false
            }
            if (option == FishingOption.Lure && !inInventory(player, Items.FEATHER_314) &&
                inInventory(player, Items.STRIPY_FEATHER_10087) &&
                !hasLevelDyn(player, Skills.FISHING, Fish.RAINBOW_FISH.requiredLevel)
            ) {
                sendDialogue(player, "You need a Fishing level of at least ${Fish.RAINBOW_FISH.requiredLevel} to catch rainbow fish.")
                return false
            }
            if (option.bait != null && option.selectBait(player) == null) {
                sendDialogue(player, "You don't have any ${option.getBaitName().lowercase()} left.")
                return false
            }
            if (!hasLevelDyn(player, Skills.FISHING, option.minimumLevel)) {
                sendDialogue(
                    player,
                    "You need a Fishing level of at least ${option.minimumLevel} to ${option.optionName} these fish."
                )
                return false
            }
        }

        if (freeSlots(player) == 0) {
            sendDialogue(player, "You can't carry any more fish.")
            return false
        }

        return true
    }

    private fun hasBarbTail(player: Player, option: FishingOption): Boolean {
        val bh = FishingOption.BarbHarpoon.tool
        return (option == FishingOption.Harpoon || option == FishingOption.SharkHarpoon) &&
                (inInventory(player, bh) || inEquipment(player, bh))
    }

    private fun isBarehandEnabled(player: Player): Boolean {
        return player.savedData.activityData.barbarianBarehandFishing
    }

    private fun FishingOption.isHarpoonType() =
        this == FishingOption.Harpoon || this == FishingOption.SharkHarpoon
}

private fun Fish.canCatchBarehanded(player: Player): Boolean {
    val fishing = getStatLevel(player, Skills.FISHING)
    val strength = getStatLevel(player, Skills.STRENGTH)
    return when (this) {
        Fish.TUNA -> fishing >= 55 && strength >= 35
        Fish.SWORDFISH -> fishing >= 70 && strength >= 50
        Fish.SHARK -> fishing >= 96 && strength >= 76
        else -> false
    }
}

/**
 * Represents fishing options.
 */
enum class FishingOption(
    val tool: Int,
    val requiredLevel: Int,
    val animationId: Int,
    val bait: IntArray?,
    val optionName: String,
    vararg val fishId: Fish
) {
    CrayfishCage(Items.CRAYFISH_CAGE_13431, 1, Animations.HUMAN_CRAYFISH_10009, null, "cage", Fish.CRAYFISH),
    SmallNet(Items.SMALL_FISHING_NET_303, 1, Animations.HUMAN_SMALLNET_621, null, "net", Fish.SHRIMP, Fish.ANCHOVY),
    Bait(Items.FISHING_ROD_307, 5, Animations.HUMAN_FISHING_CASTING_622, intArrayOf(Items.FISHING_BAIT_313), "bait", Fish.SARDINE, Fish.HERRING),
    Lure(Items.FLY_FISHING_ROD_309, 20, Animations.HUMAN_FISHING_CASTING_622, intArrayOf(Items.FEATHER_314, Items.STRIPY_FEATHER_10087), "lure", Fish.TROUT, Fish.SALMON, Fish.RAINBOW_FISH),
    PikeBait(Items.FISHING_ROD_307, 25, Animations.HUMAN_FISHING_CASTING_622, intArrayOf(Items.FISHING_BAIT_313), "bait", Fish.PIKE),
    LobsterCage(Items.LOBSTER_POT_301, 40, Animations.HUMAN_LOBSTER_619, null, "cage", Fish.LOBSTER),
    FrogspawnNet(Items.SMALL_FISHING_NET_303, 33, Animations.HUMAN_SMALLNET_621, null, "net", Fish.FROG_SPAWN, Fish.SWAMP_WEED),
    Harpoon(Items.HARPOON_311, 35, Animations.HUMAN_HARPOON_618, null, "harpoon", Fish.TUNA, Fish.SWORDFISH),
    BarbHarpoon(Items.BARB_TAIL_HARPOON_10129, 35, Animations.HUMAN_HARPOON_618, null, "harpoon", Fish.TUNA, Fish.SWORDFISH),
    BigNet(Items.BIG_FISHING_NET_305, 16, Animations.HUMAN_LARGENET_620, null, "net", Fish.MACKEREL, Fish.COD, Fish.BASS, Fish.SEAWEED),
    SharkHarpoon(Items.HARPOON_311, 76, Animations.HUMAN_HARPOON_618, null, "harpoon", Fish.SHARK),
    MonkfishNet(Items.SMALL_FISHING_NET_303, 62, Animations.HUMAN_SMALLNET_621, null, "net", Fish.MONKFISH),
    MortMyreSwampBait(Items.FISHING_ROD_307, 5, Animations.HUMAN_FISHING_CASTING_622, intArrayOf(Items.FISHING_BAIT_313), "bait", Fish.SLIMY_EEL),
    LumbridgeSwampCavesBait(Items.FISHING_ROD_307, 5, Animations.HUMAN_FISHING_CASTING_622, intArrayOf(Items.FISHING_BAIT_313), "bait", Fish.SLIMY_EEL, Fish.CAVE_EEL),
    KbwanjiNet(Items.SMALL_FISHING_NET_303, 5, Animations.HUMAN_SMALLNET_621, null, "net", Fish.KARAMBWANJI),
    KarambwanVes(Items.KARAMBWAN_VESSEL_3157, 65, Animations.HUMAN_OCTOPUS_POT_1193, intArrayOf(Items.RAW_KARAMBWANJI_3150), "fish", Fish.KARAMBWAN),
    OilyFishingRod(Items.OILY_FISHING_ROD_1585, 53, Animations.HUMAN_FISHING_CASTING_622, intArrayOf(Items.FISHING_BAIT_313), "bait", Fish.LAVA_EEL),
    GiantCarpRod(Items.FISHING_ROD_307, 10, Animations.HUMAN_FISHING_CASTING_622, intArrayOf(Items.RED_VINE_WORM_25), "bait", Fish.GIANT_CARP),
    SardinesRod(Items.FISHING_ROD_307, 10, Animations.HUMAN_FISHING_CASTING_622, intArrayOf(Items.RED_VINE_WORM_25), "bait", Fish.SARDINE);

    val minimumLevel = maxOf(requiredLevel, fishId.minOf { it.requiredLevel })

    fun selectBait(player: Player): Int? {
        if (this != Lure) return bait?.firstOrNull { inInventory(player, it) }
        if (hasLevelDyn(player, Skills.FISHING, Fish.RAINBOW_FISH.requiredLevel) &&
            inInventory(player, Items.STRIPY_FEATHER_10087)
        ) return Items.STRIPY_FEATHER_10087
        return Items.FEATHER_314.takeIf { inInventory(player, it) }
    }

    fun rollFish(player: Player, selectedBait: Int?, barehand: Boolean): Fish? {
        if (this == BigNet) {
            when (RandomFunction.randomize(100)) {
                0  -> return Fish.OYSTER
                50 -> return Fish.CASKET
                90 -> return Fish.SEAWEED
            }
        }
        val level = getDynLevel(player, Skills.FISHING)
        val invisibleLevelBoost = level + player.familiarManager.getBoost(Skills.FISHING)
        for (id in fishId) {
            if (id.requiredLevel > level || (barehand && !id.canCatchBarehanded(player))) {
                continue
            }
            if (this == Lure && (selectedBait == Items.STRIPY_FEATHER_10087) != (id == Fish.RAINBOW_FISH)) {
                continue
            }
            val chance = id.getSuccessChance(invisibleLevelBoost)
            if (RandomFunction.random(0.0, 1.0) < chance) {
                return id
            }
        }
        return null
    }

    /**
     * Returns the name of the bait.
     */
    fun getBaitName(): String = bait?.firstOrNull()?.let { getItemName(it) } ?: "none"
}

/**
 * Represents fishing spots and their available fishing options.
 */
enum class FishingSpot(
    vararg val options: FishingOption,
    val ids: IntArray
) {
    NetBait(
        FishingOption.SmallNet, FishingOption.Bait,
        ids = intArrayOf(NPCs.NPC_0_48_48_NEWBIEFISHING_952, NPCs.FISHING_SPOT_316, NPCs.FISHING_SPOT_319, NPCs.FISHING_SPOT_320, NPCs.FISHING_SPOT_323, NPCs.FISHING_SPOT_325, NPCs.FISHING_SPOT_326, NPCs.FISHING_SPOT_327, NPCs.FISHING_SPOT_330, NPCs.FISHING_SPOT_332, NPCs.FISHING_SPOT_1331, NPCs.FISHING_SPOT_2724, NPCs.FISHING_SPOT_4908, NPCs.FISHING_SPOT_7045)
    ),

    Cage(
        FishingOption.CrayfishCage,
        ids = intArrayOf(NPCs.FISHING_SPOT_6267, NPCs.FISHING_SPOT_6996, NPCs.FISHING_SPOT_7862, NPCs.FISHING_SPOT_7863, NPCs.FISHING_SPOT_7864)
    ),

    LureBait(
        FishingOption.Lure, FishingOption.PikeBait,
        ids = intArrayOf(NPCs.FISHING_SPOT_309, NPCs.FISHING_SPOT_310, NPCs.FISHING_SPOT_311, NPCs.FISHING_SPOT_314, NPCs.FISHING_SPOT_315, NPCs.FISHING_SPOT_317, NPCs.FISHING_SPOT_318, NPCs.FISHING_SPOT_328, NPCs.FISHING_SPOT_329, NPCs.FISHING_SPOT_331, NPCs.FISHING_SPOT_927, NPCs.FISHING_SPOT_1189, NPCs.FISHING_SPOT_1190, NPCs.FISHING_SPOT_3019)
    ),

    CageHarpoon(
        FishingOption.LobsterCage, FishingOption.Harpoon,
        ids = intArrayOf(NPCs.FISHING_SPOT_312, NPCs.FISHING_SPOT_321, NPCs.FISHING_SPOT_324, NPCs.FISHING_SPOT_333, NPCs.FISHING_SPOT_1332, NPCs.FISHING_SPOT_1399, NPCs.FISHING_SPOT_3804, NPCs.FISHING_SPOT_5470, NPCs.FISHING_SPOT_7046)
    ),

    NetHarpoon(
        FishingOption.BigNet, FishingOption.SharkHarpoon,
        ids = intArrayOf(NPCs.FISHING_SPOT_313, NPCs.FISHING_SPOT_322, NPCs.FISHING_SPOT_334, NPCs.FISHING_SPOT_1191, NPCs.FISHING_SPOT_1333, NPCs.FISHING_SPOT_1405, NPCs.FISHING_SPOT_1406, NPCs.FISHING_SPOT_3574, NPCs.FISHING_SPOT_3575, NPCs.FISHING_SPOT_5471, NPCs.FISHING_SPOT_7044)
    ),

    HarpoonNet(
        FishingOption.Harpoon, FishingOption.MonkfishNet,
        ids = intArrayOf(NPCs.SWAN_FISHINGSPOT_3848)
    ),

    EelsBait(
        FishingOption.MortMyreSwampBait,
        ids = intArrayOf(NPCs.FISHING_SPOT_1236, NPCs.FISHING_SPOT_1237)
    ),

    SwampNetBait(
        FishingOption.FrogspawnNet, FishingOption.LumbridgeSwampCavesBait,
        ids = intArrayOf(NPCs.FISHING_SPOT_2067, NPCs.FISHING_SPOT_2068)
    ),

    SpotKbwanji(
        FishingOption.KbwanjiNet,
        ids = intArrayOf(NPCs.FISHING_SPOT_1174)
    ),

    SpotKarambwan(
        FishingOption.KarambwanVes,
        ids = intArrayOf(NPCs.FISHING_SPOT_1177)
    ),

    LavaEelBait(
        FishingOption.OilyFishingRod,
        ids = intArrayOf(NPCs.FISHING_SPOT_800)
    ),

    FishingContestGiantCarp(
        FishingOption.GiantCarpRod,
        ids = intArrayOf(NPCs.NPC_0_41_53_COMPOFISHSPOT_233)
    ),

    FishingContestSardines(
        FishingOption.SardinesRod,
        ids = intArrayOf(NPCs.NPC_0_41_53_SINISTERFISHSPOT_234)
    );

    private val optionsList: List<FishingOption> = options.toList()

    private val optionName: Map<String, FishingOption> =
        optionsList.associateBy { it.optionName }

    /**
     * Finds a [FishingOption] by its menu option text.
     *
     * @param op the menu option text
     * @return matching [FishingOption] or `null` if none exists
     */
    fun getOptionByName(op: String): FishingOption? =
        this.optionName[op.lowercase()]

    companion object {
        private val byNpcId: Map<Int, FishingSpot> =
            values().flatMap { spot -> spot.ids.asSequence().map { it to spot } }.toMap()

        /**
         * Returns the [FishingSpot] for the npc id.
         */
        fun forId(npcId: Int): FishingSpot? = byNpcId[npcId]

        /**
         * Returns all npc ids corresponding to fishing spots.
         */
        fun getAllIds(): IntArray =
            values().flatMap { it.ids.asSequence() }.toList().toIntArray()
    }
}
