package content.region.misthalin.varrock.quest.what_lies_below.plugin

import content.global.skill.runecrafting.Altar
import core.api.*
import core.game.interaction.NodeUsageEvent
import core.game.interaction.UseWithHandler
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Sounds

@Initializable
class MetalWandHandler : UseWithHandler(WhatLiesBelowListener.WAND) {
    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        addHandler(Altar.CHAOS.scenery, OBJECT_TYPE, this)
        return this
    }

    override fun handle(event: NodeUsageEvent): Boolean {
        val player = event.player
        if (!inInventory(player, WhatLiesBelowListener.CHAOS_RUNES, 15)) {
            sendMessage(player, "You need 15 chaos runes.")
            return true
        }

        val wand = event.usedItem ?: return false
        if (wand.id != WhatLiesBelowListener.WAND || player.inventory[wand.slot] !== wand) return false
        if (getStatLevel(player, Skills.RUNECRAFTING) >= 35) {
            if (removeItem(player, Item(WhatLiesBelowListener.CHAOS_RUNES, 15))) {
                if (player.inventory[wand.slot] !== wand) {
                    addItemOrDrop(player, WhatLiesBelowListener.CHAOS_RUNES, 15)
                    return true
                }
                lock(player, 5)
                playAudio(player, Sounds.SUROK_BINDWAND_3524)
                player.inventory.replace(Item(WhatLiesBelowListener.INFUSED_WAND), wand.slot)
                animate(player, 6104)
                sendDialogueLines(player, "The metal wand bursts into life and crackles with arcane", "power. This is a powerful instrument indeed!")
            }
            return true
        } else {
            sendDialogue(player, "You need a Runecrafting level of 35 to make the infused wand.")
            return false
        }
    }
}
