package content.global.skill.runecrafting

import content.data.Quests
import content.minigame.greatorbproject.GOPSession

import content.global.plugins.item.equipment.fog_gloves.FOGGlovesManager
import core.game.node.entity.combat.spell.CombinationRune
import content.global.skill.runecrafting.item.Rune
import content.global.skill.runecrafting.item.Talisman
import content.region.asgarnia.falador.diary.FaladorAchievementDiary
import content.region.kandarin.west_ardougne.diary.ArdougneAchievementDiary
import content.region.kandarin.west_ardougne.diary.plugin.ArdougneCloakPlugin
import content.region.kandarin.west_ardougne.diary.ArdougneAchievementDiary.Companion.EliteTasks
import content.global.skill.summoning.familiar.npc.AbyssalTitanNPC
import core.ServerConstants
import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.impl.Animator.Priority
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.GameWorld.ticks
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds
import kotlin.math.max

/**
 * Handles the process of Runecrafting at altars.
 * @author Vexia (original RuneCraftPulse)
 * @author Player Name (original RuneCraftPulse)
 */
class RunecraftTask(
    player: Player,
    node: Item?,
    val altar: Altar,
    private val combination: Boolean,
    private val combo: CombinationRune?,
) : SkillingTask<Item>(player, node, cycleTicks = 1) {

    private val rune: Rune get() = requireNotNull(altar.rune)

    override fun canContinue(): Boolean {
        if (altar == Altar.ASTRAL) {
            if (!hasRequirement(player, Quests.LUNAR_DIPLOMACY.questName)) return false
        }
        if (altar == Altar.DEATH) {
            if (!hasRequirement(player, Quests.MOURNINGS_END_PART_II.questName)) return false
        }
        if (altar == Altar.BLOOD) {
            if (!hasRequirement(player, Quests.LEGACY_OF_SEERGAZE.questName)) return false
        }
        if (altar.isOurania() && !inInventory(player, PURE_ESSENCE)) {
            sendMessage(player, "You need pure essence to craft this rune.")
            return false
        }
        if (!altar.isOurania() && !rune.isNormal && !inInventory(player, PURE_ESSENCE)) {
            sendMessage(player, "You need pure essence to craft this rune.")
            return false
        }
        if (!altar.isOurania() && getStatLevel(player, Skills.RUNECRAFTING) < rune.level) {
            sendMessage(player, "You need a Runecrafting level of at least " + rune.level + " to craft this rune.")
            return false
        }
        if (!altar.isOurania() && rune.isNormal && !inInventory(player, PURE_ESSENCE) && !inInventory(player, RUNE_ESSENCE)) {
            sendMessage(player, "You need rune essence or pure essence in order to craft this rune.")
            return false
        }
        if (combination && !inInventory(player, PURE_ESSENCE)) {
            sendMessage(player, "You need pure essence to craft this rune.")
            return false
        }
        if (combination && getStatLevel(player, Skills.RUNECRAFTING) < combo!!.level) {
            sendMessage(player, "You need a Runecrafting level of at least " + combo.level + " to combine this rune.")
            return false
        }
        if (node != null) {
            if (node.name.contains("rune") && !hasSpellImbue()) {
                val r = Rune.forItem(node)
                val t = Talisman.forName(r!!.name)
                if (!inInventory(player, t!!.item)) {
                    sendMessage(player, "You don't have the correct talisman to combine this rune.")
                    return false
                }
            }
        }
        return true
    }

    override fun canStart(): Boolean = true

    override fun playAnimation() {
        lock(player, 4)
        visualize(player, ANIMATION, Graphics)
        playAudio(player, Sounds.BIND_RUNES_2710)
    }

    override fun process(): Boolean {
        if (!combination) {
            craft()
        } else {
            combine()
        }
        return true
    }

    /**
     * Handles craft the standard runes at an altar.
     */
    private fun craft() {
        val essenceCount = essenceAmount
        if (essenceCount <= 0) return
        val item = Item(essence.id, essenceCount)
        val amount = player.inventory.getAmount(item)

        if (!altar.isOurania()) {
            val hasExplorerRing = inEquipment(player, Items.EXPLORERS_RING_2_13561, 1) ||
                inEquipment(player, Items.EXPLORERS_RING_3_13562, 1)
            var bonus = 0
            var total = 0

            for (j in 0 until amount) {
                total += multiplier

                /*
                 * 10% chance of crafting an additional runes with explorer's ring 2.
                 */
                if (hasExplorerRing && rune in listOf(Rune.AIR, Rune.EARTH, Rune.FIRE, Rune.WATER)) {
                    if (RandomFunction.getRandom(9) == 0) {
                        total += 1
                        bonus++
                    }
                }
            }

            val craftedRunes = Item(rune.rune.id, total)
            if (inInventory(player, craftedRunes.id) && !hasSpaceFor(player, craftedRunes)) return
            if (removeItem(player, item)) {
                addItem(player, craftedRunes.id, craftedRunes.amount)
                sendMessage(player, "You bind the temple's power into " + rune.rune.name.lowercase() + "s.")

                if (bonus > 0) rewardXP(player, Skills.RUNECRAFTING, rune.experience * bonus)
                var xp = rune.experience * amount
                if ((altar == Altar.AIR && inEquipment(player, Items.AIR_RUNECRAFTING_GLOVES_12863, 1)) ||
                    (altar == Altar.WATER && inEquipment(player, Items.WATER_RUNECRAFTING_GLOVES_12864, 1)) ||
                    (altar == Altar.EARTH && inEquipment(player, Items.EARTH_RUNECRAFTING_GLOVES_12865, 1))
                ) {
                    xp += xp * FOGGlovesManager.updateCharges(player, amount) / amount
                }
                if (GOPSession.active?.isCurrentAltar(player, altar) == true) {
                    xp += rune.experience * amount
                }
                rewardXP(player, Skills.RUNECRAFTING, xp)

                /*
                 * Diary checks.
                 */

                if (altar == Altar.NATURE) {
                    finishDiaryTask(player, DiaryType.KARAMJA, 2, 3)
                }
                if (altar == Altar.MIND && !combination && craftedRunes.amount >= 140) {
                    finishDiaryTask(player, DiaryType.FALADOR, 2, FaladorAchievementDiary.Companion.HardTasks.CRAFT_140_MIND_RUNES_AT_ONCE)

                }
            }
        } else {
            if (removeItem(player, item)) {
                sendMessage(player, "You bind the temple's power into runes.")
                val cloakBonus = ArdougneCloakPlugin.equippedTier(player) >= 2
                for (i in 0 until amount) {
                    var rune: Rune? = null
                    while (rune == null) {
                        val temp = Rune.values()[RandomFunction.random(Rune.values().size)]
                        if (getStatLevel(player, Skills.RUNECRAFTING) >= temp.level) {
                            rune = temp
                        } else if (RandomFunction.random(3) == 1) {
                            rune = temp
                        }
                    }
                    rewardXP(player, Skills.RUNECRAFTING, rune.experience * 2)
                    val extraRune = cloakBonus && RandomFunction.random(10) == 0
                    addItemOrDrop(player, rune.rune.id, if (extraRune) 2 else 1)
                }

                if (amount > 0) {
                    finishDiaryTask(player, DiaryType.ARDOUGNE, 1, 3)
                    val titan = if (player.familiarManager.hasFamiliar()) player.familiarManager.familiar as? AbyssalTitanNPC else null
                    if (ArdougneAchievementDiary.isAtOuraniaAltar(player) && titan != null &&
                        (titan.container.contains(Items.RUNE_ESSENCE_1436, 1) || titan.container.contains(Items.PURE_ESSENCE_7936, 1))) {
                        finishDiaryTask(player, DiaryType.ARDOUGNE, 3, EliteTasks.CRAFT_RUNES_WITH_ABYSSAL_TITAN)
                    }
                }
            }
        }
    }

    /**
     * Handles craft the combination runes.
     */
    private fun combine() {
        val source = node ?: return
        val product = combo ?: return
        val element = Rune.forItem(source) ?: Talisman.forItem(source)?.let { Rune.forName(it.name) } ?: return
        val amount = minOf(player.inventory.getAmount(PURE_ESSENCE), player.inventory.getAmount(element.rune))
        if (amount <= 0) {
            sendMessage(player, "You need both pure essence and elemental runes to combine runes.")
            return
        }
        if (!hasSpellImbue()) {
            val talisman = Talisman.forName(element.name) ?: return
            if (!removeItem(player, talisman.item)) return
        }
        if (!player.inventory.remove(Item(PURE_ESSENCE, amount), Item(element.rune.id, amount))) return

        val bound = hasBindingNecklace()
        var produced = 0
        repeat(amount) {
            if (RandomFunction.random(1, 3) == 1 || bound) {
                addItemOrDrop(player, product.id, 1)
                player.skills.addExperience(Skills.RUNECRAFTING, product.experience, true)
                produced++
            }
        }
        if (produced > 0) sendMessage(player, "You bind the temple's power into " + getItemName(product.id) + ".")
        if (bound) {
            val necklace = player.equipment[EquipmentContainer.SLOT_AMULET]
            necklace.charge -= 1
            if (1000 - necklace.charge > 14) {
                player.equipment.remove(Item(Items.BINDING_NECKLACE_5521), true)
                player.packetDispatch.sendMessage("Your binding necklace crumbles into dust.")
            }
        }
    }

    /**
     * @return true if the player currently has the spell Imbue active.
     */
    private fun hasSpellImbue(): Boolean = player.getAttribute("spell:imbue", 0) > ticks

    /**
     * Determines the total number of essence that can be used,
     * depending on altar type and rune type.
     */
    private val essenceAmount: Int
        get() {
            if (altar.isOurania()) {
                return amountInInventory(player, Items.PURE_ESSENCE_7936)
            }
            return if (!rune.isNormal && inInventory(player, Items.PURE_ESSENCE_7936)) {
                amountInInventory(player, Items.PURE_ESSENCE_7936)
            } else if (rune.isNormal && inInventory(player, Items.PURE_ESSENCE_7936)) {
                amountInInventory(player, Items.PURE_ESSENCE_7936)
            } else {
                amountInInventory(player, Items.RUNE_ESSENCE_1436)
            }
        }

    /**
     * Determines which type of essence item will be consumed,
     * depending on altar type and rune type.
     */
    private val essence: Item
        get() {
            if (altar.isOurania()) {
                return Item(PURE_ESSENCE)
            }
            return if (!rune.isNormal && inInventory(player, Items.PURE_ESSENCE_7936)) {
                Item(PURE_ESSENCE)
            } else if (rune.isNormal && inInventory(player, Items.PURE_ESSENCE_7936)) {
                Item(PURE_ESSENCE)
            } else {
                Item(RUNE_ESSENCE)
            }
        }

    /**
     * Multiplier for runes created per essence at the altar.
     *
     * @see getMultiplier
     */
    val multiplier: Int
        get() {
            if (altar.isOurania()) {
                return 1
            }
            val rcLevel = getStatLevel(player, Skills.RUNECRAFTING)
            val runecraftingFormulaRevision = ServerConstants.RUNECRAFTING_FORMULA_REVISION
            return getMultiplier(rcLevel, rune, runecraftingFormulaRevision)
        }

    /**
     * @return true if the player has a Binding Necklace equipped.
     */
    private fun hasBindingNecklace(): Boolean = inEquipment(player, BINDING_NECKLACE)

    companion object {
        private const val RUNE_ESSENCE = Items.RUNE_ESSENCE_1436
        private const val PURE_ESSENCE = Items.PURE_ESSENCE_7936
        private const val BINDING_NECKLACE = Items.BINDING_NECKLACE_5521
        private val ANIMATION = Animation(Animations.HUMAN_RUNECRAFT_791, Priority.HIGH)
        private val Graphics = Graphics(shared.consts.Graphics.RUNECRAFTING_186, 100)

        /**
         * Calculates the multiplier of runes created per essence,
         * based on RC level and the altars rune type.
         */
        fun getMultiplier(rcLevel: Int, rune: Rune, rcFormulaRevision: Int): Int {
            val multipleLevels = rune.getMultiple() ?: return 1
            var i = 0

            for (level in multipleLevels) {
                if (rcLevel >= level) {
                    i++
                }
            }

            if (multipleLevels.size > i && rcFormulaRevision >= 573) {
                val a = max(multipleLevels[i - 1].toDouble(), rune.level.toDouble()).toInt()
                val b = multipleLevels[i]
                if (b <= 99 || rcFormulaRevision >= 581) {
                    val chance = (rcLevel - a).toDouble() / (b - a).toDouble()
                    if (RandomFunction.random(0.0, 1.0) < chance) {
                        i++
                    }
                }
            }

            return if (i > 0) i else 1
        }
    }
}
