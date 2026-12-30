package content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.plugin

import content.region.kharidian_desert.bedabin_camp.quest.desert_treasure.DesertTreasure
import core.api.*
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery
import shared.consts.Animations

class DiamondOfBloodPlugin : InteractionListener {
    private fun mixPot(player: Player, pot: Item, ingredient: Item, result: Int): Boolean {
        return inventoryTransaction(player) {
            removeFromSlot(ingredient)
            replaceItem(pot, Item(result))
        }
    }

    override fun defineListeners() {

        // Silver pot conversions
        onUseWith(ITEM, Items.SILVER_POT_4660, Items.SPICE_2007) { player, used, with ->
            if (mixPot(player, used.asItem(), with.asItem(), Items.SILVER_POT_4664)) {
                sendMessage(player, "You add some spices to the pot.")
            }
            return@onUseWith true
        }
        onUseWith(ITEM, Items.SILVER_POT_4660, Items.GARLIC_POWDER_4668) { player, used, with ->
            if (mixPot(player, used.asItem(), with.asItem(), Items.SILVER_POT_4662)) {
                sendMessage(player, "You add some crushed garlic to the pot.")
            }
            return@onUseWith true
        }
        onUseWith(ITEM, Items.SILVER_POT_4662, Items.SPICE_2007) { player, used, with ->
            if (mixPot(player, used.asItem(), with.asItem(), Items.SILVER_POT_4666)) {
                sendMessage(player, "You add some spices to the pot.")
            }
            return@onUseWith true
        }
        onUseWith(ITEM, Items.SILVER_POT_4664, Items.GARLIC_POWDER_4668) { player, used, with ->
            if (mixPot(player, used.asItem(), with.asItem(), Items.SILVER_POT_4666)) {
                sendMessage(player, "You add some crushed garlic to the pot.")
            }
            return@onUseWith true
        }
        // Blessed pot conversions
        onUseWith(ITEM, Items.BLESSED_POT_4661, Items.SPICE_2007) { player, used, with ->
            if (mixPot(player, used.asItem(), with.asItem(), Items.BLESSED_POT_4665)) {
                sendMessage(player, "You add some spices to the pot.")
            }
            return@onUseWith true
        }
        onUseWith(ITEM, Items.BLESSED_POT_4661, Items.GARLIC_POWDER_4668) { player, used, with ->
            if (mixPot(player, used.asItem(), with.asItem(), Items.BLESSED_POT_4663)) {
                sendMessage(player, "You add some crushed garlic to the pot.")
            }
            return@onUseWith true
        }
        onUseWith(ITEM, Items.BLESSED_POT_4663, Items.SPICE_2007) { player, used, with ->
            if (mixPot(player, used.asItem(), with.asItem(), Items.BLESSED_POT_4667)) {
                sendMessage(player, "You add some spices to the pot.")
            }
            return@onUseWith true
        }
        onUseWith(ITEM, Items.BLESSED_POT_4665, Items.GARLIC_POWDER_4668) { player, used, with ->
            if (mixPot(player, used.asItem(), with.asItem(), Items.BLESSED_POT_4667)) {
                sendMessage(player, "You add some crushed garlic to the pot.")
            }
            return@onUseWith true
        }

        // You need to crush the garlic.
        onUseWith(
            ITEM,
            intArrayOf(
                Items.SILVER_POT_4660,
                Items.BLESSED_POT_4661,
                Items.SILVER_POT_4662,
                Items.BLESSED_POT_4663,
                Items.SILVER_POT_4664,
                Items.BLESSED_POT_4665,
                Items.SILVER_POT_4666,
                Items.BLESSED_POT_4667
            ),
            Items.GARLIC_1550
        ) { player, _, _ ->
            sendMessage(player, "You need to crush the garlic before adding it to the pot.")
            return@onUseWith true
        }

        // Dessous jumps out.
        onUseWith(SCENERY, Items.BLESSED_POT_4667, Scenery.VAMPIRE_TOMB_6437) { player, used, with ->
            if (getQuestStage(player, DesertTreasure.questName) != 9 ||
                DesertTreasure.getSubStage(player, DesertTreasure.attributeBloodStage) != 2 ||
                getAttribute(player, "deserttreasure:summoning-dessous", false) ||
                getAttribute<NPC?>(player, DesertTreasure.attributeDessousInstance, null)?.isActive == true
            ) return@onUseWith true
            val scenery = with.asScenery()
            val pot = used.asItem()
            if (!scenery.isActive || !inInventory(player, pot)) return@onUseWith true
            val origin = player.location
            setAttribute(player, "deserttreasure:summoning-dessous", true)
            // Swap to a splittable vampire tomb scenery.
            replaceScenery(scenery, Scenery.VAMPIRE_TOMB_6438, Animation(Animations.VAMPIRE_COFFIN_OPEN_1915).duration)
            // Vampire Tomb breaks open.
            animateScenery(player, scenery, 1915)
            // 8 Bat projectiles
            spawnProjectile(Location(3570, 3402), Location(3570, 3404), 350, 0, 0, 0, 60, 0)
            spawnProjectile(Location(3570, 3402), Location(3570, 3400), 350, 0, 0, 0, 60, 0)
            spawnProjectile(Location(3570, 3402), Location(3568, 3402), 350, 0, 0, 0, 60, 0)
            spawnProjectile(Location(3570, 3402), Location(3572, 3402), 350, 0, 0, 0, 60, 0)
            spawnProjectile(Location(3570, 3402), Location(3568, 3404), 350, 0, 0, 0, 60, 0)
            spawnProjectile(Location(3570, 3402), Location(3572, 3404), 350, 0, 0, 0, 60, 0)
            spawnProjectile(Location(3570, 3402), Location(3568, 3400), 350, 0, 0, 0, 60, 0)
            spawnProjectile(Location(3570, 3402), Location(3572, 3400), 350, 0, 0, 0, 60, 0)
            val npc = NPC(NPCs.DESSOUS_1914)
            val cleanup = {
                removeAttribute(player, "deserttreasure:summoning-dessous")
                Unit
            }
            val script = queueScript(player, 1, QueueStrength.SOFT, false, cleanup) { stage: Int ->
                if (player.location != origin || player.isTeleporting || !inInventory(player, pot) ||
                    getQuestStage(player, DesertTreasure.questName) != 9 ||
                    DesertTreasure.getSubStage(player, DesertTreasure.attributeBloodStage) != 2 ||
                    getAttribute<NPC?>(player, DesertTreasure.attributeDessousInstance, null)?.isActive == true
                ) return@queueScript stopExecuting(player)
                when (stage) {
                    0 -> {
                        // Projectile gfx for Dessous to jump out.
                        spawnProjectile(Location(3570, 3402), Location(3570, 3405), 351, 0, 0, 0, 40, 0)
                        return@queueScript delayScript(player, 1)
                    }

                    1 -> {
                        if (!inventoryTransaction(player) { removeFromSlot(pot) }) return@queueScript stopExecuting(player)
                        sendMessage(player, "You pour the blood from the pot onto the tomb.")
                        npc.isRespawn = false
                        npc.isWalks = false
                        npc.location = Location(3570, 3405, 0)
                        npc.direction = Direction.NORTH
                        setAttribute(player, DesertTreasure.attributeDessousInstance, npc)
                        setAttribute(npc, "target", player)

                        npc.init()
                        npc.attack(player)
                        return@queueScript stopExecuting(player)
                    }

                    else -> return@queueScript stopExecuting(player)
                }
            }

            if (script == null) cleanup()

            //sendGraphics(350, Location(3570, 3402))
            //sendGraphics(351, Location(3570, 3402))
            return@onUseWith true
        }
    }
}