package content.global.skill.magic.spells.modern

import content.global.skill.magic.SpellListener
import content.global.skill.magic.SpellUtils
import content.global.skill.magic.spells.ModernSpells
import content.global.skill.smithing.Bar
import content.global.skill.smithing.SmeltingTask
import content.minigame.barrows.BarrowsSession
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Graphics
import shared.consts.Items
import shared.consts.Sounds

/**
 * Represents the Super heat spell.
 */
class SuperHeatSpell : SpellListener("modern") {

    val SOUND_EFFECT = Sounds.SUPERHEAT_FAIL_191
    val GRAPHICS = Graphics.TREK_SNAIL_ACID_HIT_629

    override fun defineListeners() {
        onCast(ModernSpells.SUPERHEAT, ITEM) { player, node ->
            val item = node?.asItem() ?: return@onCast
            requires(player, magicLevel = 43, runes = requiredRunes)
            player.removeAttribute("spell:runes")
            if (!item.name.contains("ore") && !item.name.equals("coal", true)) {
                playAudio(player, SOUND_EFFECT)
                sendGraphics(player, GRAPHICS)
                sendMessage(player, "You need to cast superheat item on ore.")
                return@onCast
            }

            if (item.id == Items.ELEMENTAL_ORE_2892) {
                playAudio(player, SOUND_EFFECT)
                sendGraphics(player, GRAPHICS)
                sendMessage(player, "Even this spell is not hot enough to heat this item.")
                return@onCast
            }

            if(inBorders(player, BarrowsSession.BORDERS)) {
                sendMessage(player, "The flames of your magic are snuffed out by the darkness of the barrow!")
                return@onCast
            }

            fun returnBar(player: Player, item: Item): Bar? {
                for (potentialBar in barsByPriority) {
                    if (potentialBar.ores.none { it.id == item.id }) continue
                    val playerHasNecessaryOres =
                        potentialBar.ores.all { ore -> inInventory(player, ore.id, ore.amount) }
                    if (playerHasNecessaryOres) return potentialBar
                }
                sendMessage(player, "You do not have the required ores to make this bar.")
                return null
            }

            val bar = returnBar(player, item) ?: return@onCast

            if (getStatLevel(player, Skills.SMITHING) < bar.level) {
                sendMessage(player, "You need a Smithing level of ${bar.level} to superheat that ore.")
                return@onCast
            }

            val fromTablet = player.getAttribute("tablet-spell", false)
            player.removeAttribute("tablet-spell")
            showMagicTab(player)
            SmeltingTask(player, item, bar, 1, prepareSuperheat = {
                prepareCast(player, fromTablet)
            }, completeSuperheat = {
                completeCast(player, fromTablet)
            }).start()
        }
    }

    private fun prepareCast(player: Player, fromTablet: Boolean): List<Item>? {
        if (player.getAttribute("magic-delay", 0) > getWorldTicks()) return null
        if (fromTablet) return emptyList()
        if (player.skills.getLevel(Skills.MAGIC) < 43) {
            sendMessage(player, "You need a Magic level of 43 to cast this spell.")
            return null
        }
        return SpellUtils.runeCost(player, requiredRunes, true)
    }

    private fun completeCast(player: Player, fromTablet: Boolean) {
        if (!fromTablet) player.skills.addExperience(Skills.MAGIC, 53.0)
        lock(player, 3)
        playAudio(player, Sounds.SUPERHEAT_ALL_190)
        setDelay(player)
    }

    companion object {
        private val requiredRunes = arrayOf(Item(Items.FIRE_RUNE_554, 4), Item(Items.NATURE_RUNE_561))
        private val barsByPriority by lazy { Bar.values().reversed() }
    }
}
