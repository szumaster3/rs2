package content.global.skill.gather.mining

import content.data.Quests

import content.data.GameAttributes
import content.data.skill.SkillingTool
import content.global.skill.gather.SkillUtils
import content.data.EnchantedJewellery
import content.global.activity.shooting_star.timer.ShootingStarBonusTimer
import content.region.islands.tutorial_island.plugin.TutorialStage
import core.api.*
import core.game.event.ResourceProducedEvent
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.npc.drop.DropFrequency
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.item.ChanceItem
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.world.map.zone.ZoneBorders
import core.tools.RandomFunction
import core.tools.prependArticle
import shared.consts.Items

/**
 * @author: bushtail (original ProspectListener)
 */
class MiningPlugin : InteractionListener {
    private val witchavenDungeon = ZoneBorders(2728, 9696, 2742, 9681)
    private val gemRewards = arrayOf(
        ChanceItem(Items.UNCUT_SAPPHIRE_1623, 1, DropFrequency.COMMON),
        ChanceItem(Items.UNCUT_EMERALD_1621, 1, DropFrequency.COMMON),
        ChanceItem(Items.UNCUT_RUBY_1619, 1, DropFrequency.UNCOMMON),
        ChanceItem(Items.UNCUT_DIAMOND_1617, 1, DropFrequency.RARE),
    )

    override fun defineListeners() {

        /*
         * Handles mining the resources.
         */

        defineInteraction(
            IntType.SCENERY,
            MiningNode.values().map { it.id }.toIntArray(),
            "mine",
            persistent = true,
            allowedDistance = 1,
            approach = { player, _, _ ->
                apRange(player, -1)
                false
            },
            operate = ::handleMining,
        )

        /*
         * Handles prospecting the resources.
         */

        on(IntType.SCENERY, "prospect") { player, node ->
            val rock = MiningNode.forId(node.asScenery().id)

            if (rock == null) {
                sendMessage(player, "There is no ore currently available in this rock.")
                return@on true
            }

            sendMessage(player, "You examine the rock for ores...")

            val message = when (rock.identifier) {
                13.toByte() -> "This rock contains gems."
                15.toByte() -> "This rock is sandstone."
                16.toByte() -> "This rock is granite."
                18.toByte() -> "This rock contains a magical kind of stone."
                19.toByte() -> "This rock contains obsidian."
                else -> "This rock contains ${getItemName(rock.reward).lowercase()}."
            }

            if (rock.identifier == 1.toByte() || rock.identifier == 2.toByte()) {
                sendMessage(player, message,3)
                return@on true
            }

            queueScript(player, 3, QueueStrength.SOFT) {
                sendMessage(player, message)
                return@queueScript stopExecuting(player)
            }

            return@on true
        }

    }

    /*
    private fun destroyPickaxe(player: Player, pickaxe: SkillingTool) {
        val radius = 2
        val randomOffsetX = RandomFunction.random(-radius, radius)
        val randomOffsetY = RandomFunction.random(-radius, radius)
        val newLocation = player.location.transform(randomOffsetX, randomOffsetY, 0)

        val path = Pathfinder.find(player.location, newLocation)
        val destination = path.points.last()

        val headSpawn = Location(destination.x, destination.y, player.location.z)

        val pickHead = when (PickaxeHead.getProduct()) {
            Items.BRONZE_PICKAXE_1265.asItem() -> Items.PICKAXE_HEAD_480
            Items.IRON_PICKAXE_1267.asItem() -> Items.PICKAXE_HEAD_482
            Items.STEEL_PICKAXE_1269.asItem() -> Items.PICKAXE_HEAD_484
            Items.MITHRIL_PICKAXE_1273.asItem() -> Items.PICKAXE_HEAD_486
            Items.ADAMANT_PICKAXE_1271.asItem() -> Items.PICKAXE_HEAD_488
            Items.RUNE_PICKAXE_1275.asItem() -> Items.PICKAXE_HEAD_490
            else -> {
                log(this.javaClass, Log.ERR, "Unrecognized pickaxe for id: ${PickaxeHead.getProduct()}")
                return
            }
        }

       if (pickaxeHead != null) {
            var pickaxe = pickaxeHead.pickaxe.toInt()
            if (inEquipment(player, pickaxe)) {
                removeItem(player, pickaxe, Container.EQUIPMENT)
                addItem(player, Items.PICKAXE_HANDLE_466, pickaxe.asItem().slot, Container.EQUIPMENT)
                player.equipment.refresh()
            } else if (inInventory(player, pickaxe)) {
                replaceSlot(player, pickaxe.asItem().slot, Item(Items.PICKAXE_HANDLE_466))
                addItem(player, Items.PICKAXE_HANDLE_466)
            }
        } else {
            log(this.javaClass, Log.ERR, "Could not find PickaxeHead for id [$pickHead]")
        }
        playAudio(player, Sounds.LOST_PICKAXE_2306)
        sendMessage(player, colorize("%RThe head of your pickaxe snaps off and goes flying!"))
        GroundItemManager.create(Item(pickHead), headSpawn, player)
    }
     */

    private fun handleMining(player: Player, node: Node, state: Int): Boolean {
        val resource = MiningNode.forId(node.id) ?: return true
        val isEssence = resource.id == shared.consts.Scenery.RUNE_ESSENCE_2491 ||
                resource.id == shared.consts.Scenery.ROCK_16684 // Lunar essence rock.
        val isGems = resource.identifier == MiningNode.GEM_ROCK_0.identifier
        val isGranite = resource.identifier == MiningNode.GRANITE.identifier
        val isSandstone = resource.identifier == MiningNode.SANDSTONE.identifier
        val isMagicStone = resource.identifier == MiningNode.MAGIC_STONE_0.identifier
        val isObsidian = resource.identifier == MiningNode.OBSIDIAN_0.identifier
        val isTutorialIsland = getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false)

        if (!finishedMoving(player)) {
            return true
        }

        val tool = getUsablePickaxe(player, resource, node) ?: return clearScripts(player)
        if (state == 0) {
            if (!isEssence) {
                val message = if (isObsidian) {
                    "You swing your pick at the wall."
                } else {
                    "You swing your pickaxe at the rock."
                }
                sendMessage(player, message)
            }

            anim(player, resource, tool)
            return delayScript(player, getInitialDelay(resource, tool))
        }

        anim(player, resource, tool)
        if (!checkReward(player, resource, tool)) {
            return delayScript(player, if (resource.successRates != null && tool.miningRate != null) getDelay(resource, tool) - 1 else getDelay(resource, tool))
        }

        var reward = resource.reward
        var rewardAmount: Int
        if (reward > 0) {
            reward = calculateReward(player, resource, isEssence, isGems, reward)
            rewardAmount = calculateRewardAmount(player, isEssence, reward)

            val experience = resource.experience * rewardAmount
            rewardXP(player, Skills.MINING, experience)

            if (reward == Items.CLAY_434) {
                val bracelet = getItemFromEquipment(player, EquipmentSlot.HANDS)
                if (bracelet != null && bracelet.id == Items.BRACELET_OF_CLAY_11074) {
                    var charges = player.getAttribute("jewellery-charges:bracelet-of-clay", 28)
                    charges--
                    reward = Items.SOFT_CLAY_1761
                    sendMessage(player, "Your bracelet of clay softens the clay for you.")
                    if (charges <= 0) {
                        if (removeItem(player, bracelet, Container.EQUIPMENT)) {
                            sendMessage(player, "Your bracelet of clay crumbles to dust.")
                            charges = 28
                        }
                    }
                    setAttribute(player, "/save:jewellery-charges:bracelet-of-clay", charges)
                }
            }

            if (reward == Items.GOLD_ORE_444 && inBorders(player, witchavenDungeon)) {
                reward = Items.PERFECT_GOLD_ORE_446
            }

            val rewardName = if (reward == Items.PERFECT_GOLD_ORE_446) {
                getItemName(Items.GOLD_ORE_444).lowercase()
            } else {
                getItemName(reward).lowercase()
            }

            if (!isTutorialIsland) {
                val tutStage = getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)
                sendChatboxMessage(player, "You manage to mine some ${rewardName.lowercase()}.")
                TutorialStage.load(player, tutStage)
            } else if (isGems) {
                sendMessage(player, "You get ${prependArticle(rewardName)}.")
            } else if (isGranite) {
                sendMessage(player, "You manage to quarry some granite.")
            } else if (isSandstone) {
                sendMessage(player, "You manage to quarry some sandstone.")
            } else if (isMagicStone) {
                sendMessage(player, "You manage to mine some stone.")
            } else if (isObsidian) {
                sendMessage(player, "You manage to mine some obsidian.")
            } else if (!isEssence) {
                sendMessage(player, "You manage to mine some ${rewardName.lowercase()}.")
            }

            addItemOrDrop(player, reward, rewardAmount)
            player.dispatch(ResourceProducedEvent(reward, rewardAmount, node))
            if (!isEssence) {
                var chance = 282
                val ring = getItemFromEquipment(player, EquipmentSlot.RING)
                if (ring != null && ring.name.lowercase().contains("ring of wealth")) {
                    chance = (chance / 1.5).toInt()
                }
                val necklace = getItemFromEquipment(player, EquipmentSlot.NECK)
                if (necklace != null && necklace.id in Items.AMULET_OF_GLORY_1705..Items.AMULET_OF_GLORY_4_1713) {
                    chance = (chance / 1.5).toInt()
                }

                if (RandomFunction.roll(chance)) {
                    val gem = gemRewards.random()
                    sendMessage(player, "You find a ${gem.name}!")
                    if (freeSlots(player) == 0) {
                        sendMessage(
                            player,
                            "You do not have enough space in your inventory, so you drop the gem on the floor.",
                        )
                    }
                    addItemOrDrop(player, gem.id)
                }
            }
        }

        /*
         * Handles obsidian respawn.
         */

        if (resource.id == shared.consts.Scenery.OBSIDIAN_WALL_31229 && !isEssence && resource.respawnRate != 0) {
            SceneryBuilder.replaceWithTempBeforeNew(
                node.asScenery(),
                node.asScenery().transform(shared.consts.Scenery.OBSIDIAN_WALL_31230),
                node.asScenery().transform(shared.consts.Scenery.OBSIDIAN_WALL_9376),
                resource.respawnDuration,
                true,
            )
            return true
        }

        /*
         * Handles gem rocks.
         */

        if (resource.id in shared.consts.Scenery.GEM_ROCK_9030..shared.consts.Scenery.GEM_ROCK_9032) {
            SceneryBuilder.replaceWithTempBeforeNew(
                node.asScenery(),
                node.asScenery().transform(resource.emptyId + 4),
                node.asScenery().transform(resource.emptyId),
                25,
                true,
            )
        } else if (!isEssence && resource.respawnRate != 0) {
            /*
             * Limestone respawn.
             */
            if (resource == MiningNode.LIMESTONE_2) {
                SceneryBuilder.replaceWithTempBeforeNew(
                    node.asScenery(),
                    Scenery(resource.emptyId, node.asScenery().location, node.asScenery().type, node.asScenery().rotation),
                    Scenery(MiningNode.LIMESTONE_0.id, node.asScenery().location, node.asScenery().type, node.asScenery().rotation),
                    resource.respawnDuration,
                    true,
                )
            } else {
                /*
                 * Normal mining node respawn.
                 */
                SceneryBuilder.replace(
                    node.asScenery(),
                    Scenery(resource.emptyId, node.asScenery().location, node.asScenery().type, node.asScenery().rotation),
                    resource.respawnDuration,
                )
            }
            node.isActive = false
            return true
        }
        return true
    }

    private fun calculateRewardAmount(player: Player, isMiningEssence: Boolean, reward: Int): Int {
        var amount = 1

        if (!isMiningEssence && player.achievementDiaryManager.getDiary(DiaryType.VARROCK)!!.level != -1) {
            when (reward) {
                Items.CLAY_434, Items.COPPER_ORE_436, Items.TIN_ORE_438, Items.LIMESTONE_3211,
                Items.BLURITE_ORE_668, Items.IRON_ORE_440, Items.ELEMENTAL_ORE_2892, Items.SILVER_ORE_442,
                Items.COAL_453,
                -> if (player.achievementDiaryManager.armour >= 0 && RandomFunction.random(100) < 4) {
                    amount += 1
                    sendMessage(player, "The Varrock armour allows you to mine an additional ore.")
                }

                Items.GOLD_ORE_444, Items.GRANITE_500G_6979, Items.GRANITE_2KG_6981, Items.GRANITE_5KG_6983,
                Items.MITHRIL_ORE_447,
                -> if (player.achievementDiaryManager.armour >= 1 && RandomFunction.random(100) < 3) {
                    amount += 1
                    sendMessage(player, "The Varrock armour allows you to mine an additional ore.")
                }

                Items.ADAMANTITE_ORE_449 -> if (player.achievementDiaryManager.armour >= 2 && RandomFunction.random(100) < 2) {
                    amount += 1
                    sendMessage(player, "The Varrock armour allows you to mine an additional ore.")
                }
            }
        }

        if (hasTimerActive<ShootingStarBonusTimer>(player)) {
            if (RandomFunction.getRandom(5) == 3) {
                sendMessage(player, "...you manage to mine a second ore thanks to the Star Sprite.")
                amount += 1
            }
        }

        return amount
    }

    private fun calculateReward(player: Player, resource: MiningNode, isMiningEssence: Boolean, isMiningGems: Boolean, reward: Int): Int {
        var reward = reward

        if (resource == MiningNode.SANDSTONE || resource == MiningNode.GRANITE) {
            val value = RandomFunction.randomize(if (resource == MiningNode.GRANITE) 3 else 4)
            reward += value shl 1
            rewardXP(player, Skills.MINING, value * 10.toDouble())
        } else if (isMiningEssence && getDynLevel(player, Skills.MINING) >= 30) {
            reward = Items.PURE_ESSENCE_7936
        } else if (isMiningGems) {
            reward = RandomFunction.rollWeightedChanceTable(MiningNode.GEM_ROCK_REWARD).id
        }

        return reward
    }

    private fun checkReward(player: Player, resource: MiningNode?, tool: SkillingTool): Boolean {
        val rates = resource?.successRates
        if (rates != null && tool.miningRate != null) {
            val necklace = getItemFromEquipment(player, EquipmentSlot.NECK)?.id
            val glory = necklace != null && (necklace in EnchantedJewellery.AMULET_OF_GLORY.ids ||
                    necklace in EnchantedJewellery.AMULET_OF_GLORY_T.ids)
            val multiplier = if (rates == MiningRates.GEM_ROCK && glory) 3 else 1
            val effectiveLevel = getDynLevel(player, Skills.MINING) + getFamiliarBoost(player, Skills.MINING)
            return SkillUtils.statRandom(effectiveLevel, rates.low * multiplier, rates.high * multiplier)
        }
        // TODO: unverified rates or timing for this resource/tool combination.
        val level = 1 + getDynLevel(player, Skills.MINING) + getFamiliarBoost(player, Skills.MINING)
        val hostRatio = Math.random() * (100.0 * resource!!.rate)
        val clientRatio = Math.random() * ((level - resource.level) * (1.0 + tool.ratio))

        return hostRatio < clientRatio
    }

    /**
     * Schedules the first mining attempt independently of the animation.
     * Interaction scripts execute after their scheduled tick, so zero permits
     * the first ore roll on the following tick.
     */
    private fun getInitialDelay(resource: MiningNode, tool: SkillingTool): Int =
        when (resource.identifier) {
            MiningNode.RUNE_ESSENCE_0.identifier,
            MiningNode.MAGIC_STONE_0.identifier,
            MiningNode.OBSIDIAN_0.identifier -> getDelay(resource, tool)
            else -> 0
        }

    fun getDelay(resource: MiningNode, tool: SkillingTool): Int {
        if (resource.successRates != null ||
            resource == MiningNode.RUNE_ESSENCE_0 ||
            resource == MiningNode.RUNE_ESSENCE_1
        ) {
            tool.miningRate?.let { return it }
        }

        if (resource == MiningNode.RUNE_ESSENCE_0 ||
            resource == MiningNode.RUNE_ESSENCE_1
        ) {
            if (tool == SkillingTool.INFERNO_ADZE2) {
                return if (RandomFunction.random(2) == 0) 1 else 2
            }
        }

        return 4
    }

    fun anim(player: Player, resource: MiningNode?, tool: SkillingTool) {
        if (animationFinished(player)) {
            animate(
                player,
                tool.animation + when (resource?.identifier) {
                    14.toByte() -> 6128// Essences
                    19.toByte() -> 9718// Obsidian
                    else -> 0
                },
            )
        }
    }

    /**
     * Checks all requirements for mining a [resource] by [player].
     */
    fun checkRequirements(player: Player, resource: MiningNode, node: Node): Boolean =
        getUsablePickaxe(player, resource, node) != null

    private fun getUsablePickaxe(player: Player, resource: MiningNode, node: Node): SkillingTool? {
        val usablePickaxe = SkillingTool.getPickaxe(player)
        if (usablePickaxe == null && !SkillingTool.hasPickaxe(player)) {
            sendMessage(player, "You do not have a pickaxe to use.")
            return null
        }

        if (player.getSkills().getLevel(Skills.MINING) < resource.level) {
            sendMessage(player, "You need a Mining level of ${resource.level} to mine this rock.")
            return null
        }

        if (usablePickaxe == null) {
            sendMessage(player, "You need a pickaxe to mine this rock. " + "You do not have a pickaxe which you have the Mining level to use.")
            return null
        }

        if (resource.identifier == 19.toByte() && !hasRequirement(player, Quests.TOKTZ_KET_DILL.questName)) {
            sendDialogue(player, "You do not know the technique to mine stone slabs.")
            return null
        }

        if (resource.identifier == 19.toByte() && (usablePickaxe == SkillingTool.INFERNO_ADZE || usablePickaxe == SkillingTool.INFERNO_ADZE2)) {
            sendDialogue(player, "I don't think I should use the Inferno Adze in here.")
            return null
        }

        if (freeSlots(player) == 0) {
            val prefix = "Your inventory is too full to hold any more"
            val message = when (resource.identifier) {
                4.toByte()  -> "$prefix limestone."
                13.toByte() -> "$prefix gems."
                14.toByte() -> "$prefix essence."
                15.toByte() -> "$prefix sandstone."
                16.toByte() -> "$prefix granite."
                19.toByte() -> "$prefix obsidian."
                else -> "$prefix ${getItemName(resource.reward).lowercase()}."
            }
            sendDialogue(player, message)
            return null
        }
        return if (node.isActive) usablePickaxe else null
    }

}

/*

 Essence
 * Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_DESPAWN_REVERSED_6753
 * Animations.DUNGEON_ED3_GHOST_MASUTA_COMBAT_2012_ABILITY_STRENGTH_ULTIMATE_PULVERISE_TWO_HANDED_MAUL_6754
 * Animations.ED3_OREB_MAGIC_ATTACK_6755
 * Animations.ED3_OREB_POWER_BLAST_ATTACK_6756
 * Animations.ED3_BOGGOTH_DEATH_6757
 * Animations.ED3_ULTHVEN_KEITH_DEATH_WATER_6758
 * Animations.HUMAN_MINING_FIREDUP_ADZE_WALL_10223

 Obsidian
 * Animations.STAR_PLAYER_MINING_HIGH_BRONZE_10343
 * Animations.STAR_PLAYER_MINING_HIGH_IRON_10344
 * Animations.STAR_PLAYER_MINING_HIGH_STEEL_10345
 * Animations.STAR_PLAYER_MINING_HIGH_MITHRIL_10346
 * Animations.STAR_PLAYER_MINING_HIGH_ADAMANT_10347
 * Animations.STAR_PLAYER_MINING_HIGH_RUNE_10342

*/