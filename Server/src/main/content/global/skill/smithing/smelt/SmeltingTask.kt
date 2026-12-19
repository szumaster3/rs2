package content.global.skill.smithing.smelt

import content.data.Quests

import content.data.GameAttributes
import content.global.skill.smithing.bar.BarItem
import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.event.ResourceProducedEvent
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Graphics
import core.tools.Log
import core.tools.RandomFunction
import core.tools.StringUtils
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

/**
 * @author 'Vexia
 */
class SmeltingTask(
    player: Player,
    node: Item?,
    private val barItem: BarItem?,
    private var amount: Int,
    private val castSuperheat: (() -> Boolean)? = null,
) : SkillingTask<Item>(
    player, node,
    cycleTicks = if (castSuperheat != null) 1 else 5,
    processDelay = if (castSuperheat != null) 0 else 4,
    resetAnimation = castSuperheat == null,
) {
    private val superHeat = castSuperheat != null
    private var ringDepleted = false

    override fun canStart(): Boolean = amount > 0

    override fun canContinue(): Boolean {
        closeChatBox(player)
        if (barItem == null || amount <= 0) {
            return false
        }
        if (getStatLevel(player, Skills.SMITHING) < barItem.level) {
            sendMessage(
                player,
                "You need a Smithing level of at least ${barItem.level} to smelt ${
                    barItem.product.name.lowercase().replace(" bar", ".")
                }"
            )
            return false
        }

        if (barItem == BarItem.BLURITE && !isQuestComplete(player, Quests.THE_KNIGHTS_SWORD.questName)) {
            sendDialogue(player, "You need complete the Knights' Sword to smelt this bar.")
            return false
        }

        for (item in barItem.ores) {
            val itemName = getItemName(item.id).lowercase()
            if (!player.inventory.contains(item.id, item.amount)) {
                sendMessage(player, "You have run out of $itemName to smelt.")
                return false
            }
        }
        return true
    }


    override fun playAnimation() {
        if (!superHeat) {
            animate(player, Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243)
            playAudio(player, Sounds.FURNACE_2725)
        }
    }

    override fun process(): Boolean {
        if (castSuperheat != null) {
            if (!castSuperheat.invoke()) return true
            visualize(
                player,
                Animations.HUMAN_CASTSUPERHEATITEM_725,
                Graphics(shared.consts.Graphics.SUPERHEAT_REWORK_SPOTANIM_1_148, 96),
            )
        } else {
            sendMessage(
                player,
                "You place a lump of " + StringUtils.formatDisplayName(barItem.toString()).lowercase() + " in the furnace.",
            )
        }
        for (i in barItem!!.ores) {
            if (!removeItem(player, i)) {
                return true
            }
        }
        if (success(player)) {
            var amt =
                if (((freeSlots(player) != 0 && !superHeat && withinDistance(
                        player,
                        Location(3107, 3500, 0)
                    ) && player.inventory.containsItems(*barItem.ores)) &&
                            player.achievementDiaryManager.getDiary(DiaryType.VARROCK)!!.level != -1 &&
                            player.achievementDiaryManager.checkSmithReward(barItem) &&
                            RandomFunction.random(100) <= 10)
                ) {
                    2
                } else {
                    1
                }
            if (amt != 1) {
                if (!player.inventory.remove(*barItem.ores)) {
                    amt = 1
                } else {
                    sendMessage(player, "The magic of the Varrock armour enables you to smelt 2 bars at the same time.")
                }
            }
            addItem(player, barItem.product.id, amt)
            player.dispatch(ResourceProducedEvent(barItem.product.id, 1, player, -1))
            var xp = barItem.experience * amt

            if (((player.equipment[EquipmentContainer.SLOT_HANDS] != null && player.equipment[EquipmentContainer.SLOT_HANDS]!!.id == Items.GOLDSMITH_GAUNTLETS_776)) && barItem.product.id == Items.GOLD_BAR_2357) {
                xp = 56.2 * amt
            }
            rewardXP(player, Skills.SMITHING, xp)
            if (!superHeat) {
                sendMessage(
                    player,
                    "You retrieve a bar of " +
                            barItem.product.name
                                .lowercase()
                                .replace(" bar", " from the furnace.")
                )
            }
        } else {
            sendMessage(player, "The ore is too impure and you fail to refine it.")
        }
        amount--
        return amount < 1 || ringDepleted
    }

    private fun hasForgingRing(player: Player): Boolean = inEquipment(player, RING_OF_FORGING,1)

    fun success(player: Player): Boolean {
        if (barItem === BarItem.IRON && !superHeat) {
            if (hasForgingRing(player)) {
                var charges = player.getAttribute(GameAttributes.ROF_CHARGES,140) - 1
                if (charges <= 0) {
                    if (removeItem(player, Items.RING_OF_FORGING_2568, Container.EQUIPMENT)) {
                        charges = 140
                        sendMessage(
                            player,
                            "Your Ring of forging uses up its last charge and disintegrates."
                        )
                        ringDepleted = true
                    } else {
                        log(this.javaClass, Log.ERR, "Failed to delete empty ring of forging for player " + player.name)
                        return false
                    }
                }
                setAttribute(player,"/save:${GameAttributes.ROF_CHARGES}",charges)
                return true
            } else {
                return RandomFunction.nextBool()
            }
        }
        return true
    }

    companion object {
        private const val RING_OF_FORGING = Items.RING_OF_FORGING_2568
    }
}
