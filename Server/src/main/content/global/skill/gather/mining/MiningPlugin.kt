package content.global.skill.gather.mining

import content.data.GameAttributes
import content.data.Quests
import content.data.skill.SkillingTool
import content.global.activity.shooting_star.timer.ShootingStarBonusTimer
import content.global.skill.gather.delayAttempt
import content.global.skill.gather.readyToGather
import content.global.skill.gather.rewardGatheringXP
import content.region.islands.tutorial_island.plugin.TutorialStage
import core.api.*
import core.game.event.ResourceProducedEvent
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.scenery.SceneryBuilder
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.tools.RandomFunction
import core.tools.prependArticle
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

private const val AWARD_ORE = 3

class MiningPlugin : InteractionListener {
    private val MiningMagnusRockLocation = Location(2526, 3892, 0)

    override fun defineListeners() {
        defineInteraction(
            IntType.SCENERY,
            MiningNode.mineIds,
            "mine",
            persistent = true,
            allowedDistance = -1,
            handler = ::handleMining,
        )

        // bushtail (original ProspectListener)
        on(IntType.SCENERY, "prospect") { player, node ->
            val rock = MiningNode.forId(node.asScenery().id)

            if (rock == null) {
                sendMessage(player, "There is no ore currently available in this rock.")
                return@on true
            }

            sendMessage(player, "You examine the rock for ores...")

            val message = when (rock.type) {
                Ore.GEM -> "This rock contains gems."
                Ore.SANDSTONE -> "This rock is sandstone."
                Ore.GRANITE -> "This rock is granite."
                Ore.MAGIC_STONE -> "This rock contains a magical kind of stone."
                Ore.OBSIDIAN -> "This rock contains obsidian."
                else -> "This rock contains ${getItemName(rock.reward).lowercase()}."
            }

            queueScript(player, 3, QueueStrength.WEAK) {
                sendMessage(player, message)
                return@queueScript stopExecuting(player)
            }

            return@on true
        }
    }

    private fun handleMining(player: Player, node: Node, state: Int): Boolean {
        if (!finishedMoving(player)) return restartScript(player)
        val resource = MiningNode.forId(node.id)
        if (resource == null) {
            sendMessage(player, "There is no ore currently available in this rock.")
            return clearScripts(player)
        }
        val tool = getUsablePickaxe(player, resource, node) ?: return clearScripts(player)
        val isEssence = resource.type == Ore.ESSENCE
        val isGems = resource.type == Ore.GEM
        val isObsidian = resource.type == Ore.OBSIDIAN
        val animation = when (resource.type) {
            Ore.ESSENCE -> tool.wallAnimation
            Ore.DAEYALT -> tool.veinAnimation
            Ore.OBSIDIAN -> tool.highAnimation
            else -> tool.animation
        }
        val ready = readyToGather(player, state, { tool.miningDelay }) {
            if (!isEssence) {
                sendMessage(player, if (isObsidian) "You swing your pick at the wall." else "You swing your pick at the rock.")
            }
            animate(player, animation)
        }
        if (!ready) return false

        val glory = when (getItemFromEquipment(player, EquipmentSlot.NECK)?.id) {
            Items.AMULET_OF_GLORY_1_1706, Items.AMULET_OF_GLORY_2_1708,
            Items.AMULET_OF_GLORY_3_1710, Items.AMULET_OF_GLORY_4_1712,
            Items.AMULET_OF_GLORY_T1_10360, Items.AMULET_OF_GLORY_T2_10358,
            Items.AMULET_OF_GLORY_T3_10356, Items.AMULET_OF_GLORY_T4_10354 -> true
            else -> false
        }
        val normal = resource.type in Ore.COPPER..Ore.RUNITE || resource.type == Ore.PUNISHMENT
        val ore = when {
            state == AWARD_ORE -> resource.reward
            normal && GameWorld.settings?.isMembers == true && RandomFunction.roll(if (glory) 86 else 256) -> {
                val gem = when (RandomFunction.random(128)) {
                    in 0..1 -> Items.UNCUT_DIAMOND_1617
                    in 2..9 -> Items.UNCUT_RUBY_1619
                    in 10..25 -> Items.UNCUT_EMERALD_1621
                    in 26..57 -> Items.UNCUT_SAPPHIRE_1623
                    else -> null
                }
                if (gem != null) {
                    addItem(player, gem)
                    sendMessage(player, "You just found ${prependArticle(getItemName(gem).lowercase())}!")
                    if (freeSlots(player) == 0) return clearScripts(player)
                }
                null
            }
            else -> rollOre(player, resource, tool, glory)
        }
        if (ore == null) {
            if (animationFinished(player)) animate(player, animation)
            return delayAttempt(player, tool.miningDelay)
        }

        // get_ore_normal has one extra tick before depletion. Fast rocks and gems do not.
        if (normal && resource.type != Ore.IRON && state != AWARD_ORE) {
            setCurrentScriptState(player, AWARD_ORE)
            return delayScript(player, 0)
        }
        if (!isEssence) clearScripts(player)
        var reward = ore
        val rewardAmount = calculateRewardAmount(player, isEssence, reward)
        val experience = when (reward) {
            Items.GRANITE_2KG_6981 -> 60.0
            Items.GRANITE_5KG_6983 -> 75.0
            Items.SANDSTONE_2KG_6973 -> 40.0
            Items.SANDSTONE_5KG_6975 -> 50.0
            Items.SANDSTONE_10KG_6977 -> 60.0
            else -> resource.experience
        }
        rewardGatheringXP(player, Skills.MINING, tool, experience * rewardAmount)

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

        if (reward == Items.GOLD_ORE_444 && inZone(player, "WitchavenDungeonMapArea")) {
            reward = Items.PERFECT_GOLD_ORE_446
        }

        val rewardName = if (reward == Items.PERFECT_GOLD_ORE_446) {
            getItemName(Items.GOLD_ORE_444).lowercase()
        } else {
            getItemName(reward).lowercase()
        }

        if (!getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false)) {
            val tutStage = getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)
            sendChatboxMessage(player, "You manage to mine some $rewardName.")
            TutorialStage.load(player, tutStage)
        } else if (isGems) {
            sendMessage(player, "You get ${prependArticle(rewardName)}.")
        } else if (resource.type == Ore.GRANITE) {
            sendMessage(player, "You manage to quarry some granite.")
        } else if (resource.type == Ore.SANDSTONE) {
            sendMessage(player, "You manage to quarry some sandstone.")
        } else if (resource.type == Ore.MAGIC_STONE) {
            sendMessage(player, "You manage to mine some stone.")
        } else if (isObsidian) {
            sendMessage(player, "You manage to mine some obsidian.")
        } else if (!isEssence) {
            sendMessage(player, "You manage to mine some $rewardName.")
        }

        addItemOrDrop(player, reward, rewardAmount)
        player.dispatch(ResourceProducedEvent(reward, rewardAmount, node))
        if (isEssence) {
            if (freeSlots(player) == 0) return clearScripts(player)
            if (animationFinished(player)) animate(player, animation)
            return delayAttempt(player, tool.miningDelay)
        }

        val rock = node.asScenery()
        val restore = when {
            resource.id == Scenery.DAEYALT_ROCKS_17964 -> Scenery.DAEYALT_ROCKS_17962
            resource.id == Scenery.OBSIDIAN_WALL_31229 -> Scenery.OBSIDIAN_WALL_9376
            resource.id in Scenery.GEM_ROCK_9030..Scenery.GEM_ROCK_9032 -> resource.emptyId
            resource == MiningNode.LIMESTONE_2 -> MiningNode.LIMESTONE_0.id
            else -> null
        }
        if (restore != null) {
            val jungle = resource.type == Ore.GEM
            val empty = if (jungle) resource.emptyId + 4 else resource.emptyId
            SceneryBuilder.replaceWithTempBeforeNew(
                rock, rock.transform(empty), rock.transform(restore),
                if (jungle) 25 else resource.respawnDuration, true,
            )
        } else if (resource.type == Ore.DAEYALT) {
            replaceScenery(rock, resource.emptyId, -1)
        } else if (resource.type.respawn > 0) {
            replaceScenery(rock, resource.emptyId, resource.respawnDuration)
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

    private fun rollOre(player: Player, resource: MiningNode, tool: SkillingTool, glory: Boolean): Int? {
        val level = getDynLevel(player, Skills.MINING) + getFamiliarBoost(player, Skills.MINING)
        val rates = resource.successRates
        when (resource.type) {
            Ore.GRANITE -> return when {
                MiningRates.GRANITE_5KG.success(level) -> Items.GRANITE_5KG_6983
                MiningRates.GRANITE_2KG.success(level) -> Items.GRANITE_2KG_6981
                MiningRates.GRANITE_500G.success(level) -> Items.GRANITE_500G_6979
                else -> null
            }
            Ore.SANDSTONE -> return when {
                MiningRates.SANDSTONE_10KG.success(level) -> Items.SANDSTONE_10KG_6977
                MiningRates.SANDSTONE_5KG.success(level) -> Items.SANDSTONE_5KG_6975
                MiningRates.SANDSTONE_2KG.success(level) -> Items.SANDSTONE_2KG_6973
                MiningRates.SANDSTONE_1KG.success(level) -> Items.SANDSTONE_1KG_6971
                else -> null
            }
            else -> Unit
        }
        if (rates != null && tool.miningRate != null) {
            if (!rates.success(level, if (resource.type == Ore.GEM && glory) 3 else 1)) return null
        } else {
            // Legacy fallback for resources and minigame tools without a reference table.
            val difficulty = RandomFunction.randomDouble(100.0) * resource.type.rate
            if (difficulty >= RandomFunction.randomDouble(1.0) * (level + 1 - resource.level) * (1.0 + tool.ratio)) return null
        }
        return when (resource.type) {
            Ore.ESSENCE -> if (GameWorld.settings?.isMembers == true && getDynLevel(player, Skills.MINING) >= 30) Items.PURE_ESSENCE_7936 else resource.reward
            Ore.GEM -> RandomFunction.rollWeightedChanceTable(MiningNode.GEM_ROCK_REWARD).id
            else -> resource.reward
        }
    }

    private fun getUsablePickaxe(player: Player, resource: MiningNode, node: Node): SkillingTool? {
        val usablePickaxe = SkillingTool.getPickaxe(player)
        if (usablePickaxe == null && !SkillingTool.hasPickaxe(player)) {
            sendMessage(player, "You do not have a pickaxe to use.")
            return null
        }

        if (getDynLevel(player, Skills.MINING) < resource.level) {
            sendMessage(player, "You need a Mining level of ${resource.level} to mine this rock.")
            return null
        }

        if (usablePickaxe == null) {
            sendMessage(player, "You need a pickaxe to mine this rock. You do not have a pickaxe which you have the Mining level to use.")
            return null
        }

        if (resource.type == Ore.DAEYALT && !hasRequirement(player, Quests.DARKNESS_OF_HALLOWVALE.questName)) return null
        if (resource.type == Ore.LUNAR && !hasRequirement(player, Quests.LUNAR_DIPLOMACY.questName)) return null
        if (resource.type == Ore.ESSENCE && !isQuestComplete(player, Quests.RUNE_MYSTERIES.questName)) {
            sendMessage(player, "You need to complete Rune Mysteries before you can mine rune essence.")
            return null
        }
        if (resource.type == Ore.COAL && node.location == MiningMagnusRockLocation) {
            sendMessage(player, "Mining Magnus is already mining that.")
            return null
        }

        val regionId = player.location.regionId
        if (regionId == 10044) {
            sendNPCDialogue(player, NPCs.MISC_MINER_1396, "Hey! These are the King's coal rocks. You'll need his approval to make use of them.")
            return null
        }

        if (resource.type == Ore.OBSIDIAN && !hasRequirement(player, Quests.TOKTZ_KET_DILL.questName)) {
            sendDialogue(player, "You do not know the technique to mine stone slabs.")
            return null
        }

        if (resource.type == Ore.OBSIDIAN && usablePickaxe == SkillingTool.INFERNO_ADZE2) {
            sendDialogue(player, "I don't think I should use the Inferno Adze in here.")
            return null
        }

        if (freeSlots(player) == 0) {
            val prefix = "Your inventory is too full to hold any more"
            val message = when (resource.type) {
                Ore.LIMESTONE -> "$prefix limestone."
                Ore.GEM -> "$prefix gems."
                Ore.ESSENCE -> "$prefix essence."
                Ore.SANDSTONE -> "$prefix sandstone."
                Ore.GRANITE -> "$prefix granite."
                Ore.OBSIDIAN -> "$prefix obsidian."
                else -> "$prefix ${getItemName(resource.reward).lowercase()}."
            }
            sendDialogue(player, message)
            return null
        }

        return if (node.isActive) usablePickaxe else null
    }
}
