package content.global.skill.magic.item

import content.global.skill.magic.SpellListener
import content.global.skill.magic.spells.ModernSpells
import content.global.skill.prayer.Bones
import content.minigame.mage_training.plugin.rooms.CreatureGraveyardPlugin
import core.api.*
import core.game.node.entity.impl.Animator
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

class BonesConvertSpell : SpellListener("modern") {

    private val boneConvertAnimation = Animation(
        Animations.HUMAN_CASTBONESTOBANANAS_722,
        Animator.Priority.HIGH
    )

    private val boneConvertGraphics = Graphics(
        shared.consts.Graphics.BONESTOBANANAS_CASTING_141,
        92
    )

    override fun defineListeners() {
        onCast(ModernSpells.BONES_TO_BANANAS, NONE) { player, _ ->
            requires(
                player = player,
                magicLevel = 15,
                runes = arrayOf(
                    Item(Items.EARTH_RUNE_557, 2),
                    Item(Items.WATER_RUNE_555, 2),
                    Item(Items.NATURE_RUNE_561, 1),
                ),
            )

            boneConvert(player, bananas = true)
        }

        onCast(ModernSpells.BONES_TO_PEACHES, NONE) { player, _ ->
            requires(
                player = player,
                magicLevel = 60,
                runes = arrayOf(
                    Item(Items.EARTH_RUNE_557, 4),
                    Item(Items.WATER_RUNE_555, 4),
                    Item(Items.NATURE_RUNE_561, 2),
                ),
            )

            boneConvert(player, bananas = false)
        }
    }

    private fun boneConvert(player: Player, bananas: Boolean) {
        val isInMTA = player.zoneMonitor.isInZone("Creature Graveyard")
        val tablet = player.getAttribute("tablet-spell", false)

        if (isInMTA && tablet) {
            sendMessage(player, "You can not use this tablet in the Mage Training Arena.")
            return
        }

        if (!bananas && !player.savedData.activityData.unlockBoneToPeachSpell && !tablet) {
            sendMessage(player, "You can only learn this spell from the Mage Training Arena.")
            return
        }

        val bones = if (isInMTA) {
            intArrayOf(
                Items.ANIMALS_BONES_6904,
                Items.ANIMALS_BONES_6905,
                Items.ANIMALS_BONES_6906,
                Items.ANIMALS_BONES_6907,
            )
        } else {
            Bones.values().map { it.itemId }.toIntArray()
        }

        if(!anyInInventory(player, *bones)){
            //https://youtu.be/8S0wo9yxLjU?si=G9yD0Dblu-0rQ4NS&t=33
            sendMessage(player, "You aren't holding any bones!")
        }

        val product = if (bananas) Items.BANANA_1963 else Items.PEACH_6883

        val materials = mutableMapOf<Int, Int>()

        for (item in player.inventory.toArray()) {
            if (item == null || item.id !in bones) continue
            materials.merge(item.id, item.amount, Int::plus)
        }

        var amount = 0

        for ((id, quantity) in materials) {
            val multiplier = if (isInMTA) {
                val type = CreatureGraveyardPlugin.BoneType.forItem(Item(id)) ?: return
                type.ordinal + 1
            } else {
                1
            }

            amount += quantity * multiplier
        }

        val tabletItem = if (tablet) player.getAttribute<Item>("spell:tablet-item") ?: return else null
        val converted = transactRunes(player) {
            (tabletItem == null || removeFromSlot(tabletItem)) &&
                materials.all { (id, quantity) -> removeItem(id, quantity) } &&
                (amount == 0 || addItem(product, amount))
        }

        if (!converted) {
            sendMessage(player, "You don't have enough space in your inventory.")
            return
        }

        if (tablet) {
            lock(player, 5)
            playAudio(player, Sounds.POH_TABLET_BREAK_979)
            animate(player, Animations.POH_SMASH_MAGIC_TABLET_4069)
        }

        visualizeSpell(player, boneConvertAnimation, boneConvertGraphics)
        playAudio(player, Sounds.BONES_TO_BANANAS_ALL_114)
        addXP(player, if (bananas) 25.0 else 65.0)
        setDelay(player, false)
    }
}