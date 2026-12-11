package content.global.skill.farming.crop

import content.global.skill.farming.patch.FarmingPatch
import content.global.skill.farming.patch.PatchType
import content.global.skill.summoning.familiar.npc.GiantEntNPC
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

val livesBased = arrayOf(
    PatchType.HERB_PATCH,
    PatchType.CACTUS_PATCH,
    PatchType.HOPS_PATCH,
    PatchType.ALLOTMENT,
    PatchType.EVIL_TURNIP_PATCH,
    PatchType.SPECIAL_PATCH,
)

@Initializable
class CropHarvester : OptionHandler() {
    override fun newInstance(arg: Any?): Plugin<Any> {
        SceneryDefinition.setOptionHandler("harvest", this)
        SceneryDefinition.setOptionHandler("pick", this)
        return this
    }

    companion object {
        @JvmStatic
        fun harvestPulse(player: Player?, node: Node?, crop: Int): Pulse? {
            player ?: return null
            node ?: return null
            val fPatch = FarmingPatch.forObject(node.asScenery())
            fPatch ?: return null
            val patch = fPatch.getPatchFor(player)
            val patchName = patch.patch.type.displayName()
            val plantable = patch.plantable
            plantable ?: return null
            var firstHarvest = true

            return object : Pulse(0) {
                override fun pulse(): Boolean {
                    var reward = Item(crop)

                    val familiar = player.familiarManager.familiar
                    if (familiar != null && familiar is GiantEntNPC) {
                        familiar.modifyFarmingReward(fPatch, reward)
                    }
                    if (!hasSpaceFor(player, reward)) {
                        sendMessage(player, "You have run out of inventory space.")
                        return true
                    }
                    var requiredItem = when (fPatch.type) {
                        PatchType.TREE_PATCH -> Items.SECATEURS_5329
                        else -> Items.SPADE_952
                    }
                    if (requiredItem == Items.SECATEURS_5329) {
                        if (inInventory(player, Items.MAGIC_SECATEURS_7409)) {
                            requiredItem = Items.MAGIC_SECATEURS_7409
                        }
                    }
                    val anim = when (requiredItem) {
                        Items.SPADE_952 -> {
                            when (fPatch.type) {
                                PatchType.HERB_PATCH -> Animation(Animations.PICKING_LOW_2282)
                                PatchType.FLOWER_PATCH -> Animation(Animations.FARMING_PICK_MUSHROOM_2292)
                                else -> Animation(Animations.HUMAN_DIG_830)
                            }
                        }

                        Items.SECATEURS_5329 -> if (fPatch.type == PatchType.TREE_PATCH) {
                            Animation(Animations.PRUNING_HIGH_2277)
                        } else {
                            Animation(Animations.ROOTS_PLAYER_CUTTING_ROOTS_7227)
                        }

                        Items.MAGIC_SECATEURS_7409 -> if (fPatch.type == PatchType.TREE_PATCH) {
                            Animation(Animations.PRUNING_HIGH_FAIRY_3340)
                        } else {
                            Animation(Animations.ROOTS_PLAYER_MAGIC_CUTTING_ROOTS_7228)
                        }

                        else -> Animation(Animations.SWARM_WALK_0)
                    }
                    val sound = when (requiredItem) {
                        Items.SPADE_952 -> Sounds.DIGSPADE_1470
                        Items.SECATEURS_5329 -> Sounds.FARMING_PICK_2437
                        Items.MAGIC_SECATEURS_7409 -> Sounds.FARMING_PICK_2437
                        else -> 0
                    }
                    if (!inInventory(player, requiredItem)) {
                        sendMessage(player, "You lack the needed tool to harvest these crops.")
                        return true
                    }
                    val sendHarvestMessages = fPatch.type != PatchType.FLOWER_PATCH
                    if (sendHarvestMessages && firstHarvest) {
                        sendMessage(player, "You begin to harvest the $patchName.")
                        firstHarvest = false
                    }
                    animate(player, anim)
                    playAudio(player, sound)

                    delay = 2
                    if (!addItem(player, reward.id)) return true
                    if (plantable == Plantable.WATERMELON_SEED &&
                        patch.patch in arrayOf(FarmingPatch.ARDOUGNE_ALLOTMENT_N, FarmingPatch.ARDOUGNE_ALLOTMENT_S)) {
                        finishDiaryTask(player, DiaryType.ARDOUGNE, 1, 5)
                    }
                    fPatch.rewardExperience(player, plantable.harvestXP)
                    if (patch.patch.type in livesBased) {
                        patch.rollLivesDecrement(
                            getDynLevel(player, Skills.FARMING),
                            requiredItem == Items.MAGIC_SECATEURS_7409,
                        )
                    } else {
                        patch.harvestAmt--
                        if (patch.harvestAmt <= 0 && crop == plantable.harvestItem) {
                            patch.clear()
                        }
                    }
                    if (sendHarvestMessages && (patch.cropLives <= 0 || patch.harvestAmt <= 0)) {
                        sendMessage(player, "The $patchName is now empty.")
                    }
                    return patch.cropLives <= 0 || patch.harvestAmt <= 0
                }
            }
        }
    }

    override fun handle(player: Player?, node: Node?, option: String?): Boolean {
        player ?: return false
        node ?: return false
        val fPatch = FarmingPatch.forObject(node.asScenery())
        fPatch ?: return false
        val patch = fPatch.getPatchFor(player)
        val plantable = patch.plantable
        plantable ?: return false

        if (patch.isWeedy() || patch.isEmptyAndWeeded()) {
            sendMessage(player, "Something seems to have gone wrong here. Report this.")
            return true
        }

        if (!hasSpaceFor(player, Item(plantable.harvestItem))) {
            sendMessage(player, "You don't have enough inventory space to do that.")
            return true
        }

        val pulse = harvestPulse(player, node, plantable.harvestItem) ?: return false
        submitIndividualPulse(player, pulse)

        return true
    }
}
