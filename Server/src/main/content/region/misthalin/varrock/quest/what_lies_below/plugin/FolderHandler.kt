package content.region.misthalin.varrock.quest.what_lies_below.plugin

import core.api.sendDialogueLines
import core.api.sendMessage
import core.game.interaction.NodeUsageEvent
import core.game.interaction.UseWithHandler
import core.game.node.item.Item
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Items


@Initializable
class FolderHandler : UseWithHandler(WhatLiesBelowListener.EMPTY_FOLDER, WhatLiesBelowListener.USED_FOLDER) {
    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        addHandler(WhatLiesBelowListener.RATS_PAPER, ITEM_TYPE, this)
        return this
    }

    override fun handle(event: NodeUsageEvent): Boolean {
        val player = event.player
        val used = event.usedItem ?: return false
        val target = event.baseItem ?: return false
        val paper = if (used.id == WhatLiesBelowListener.RATS_PAPER) used else target
        val folder = if (paper === used) target else used
        if (paper.id != WhatLiesBelowListener.RATS_PAPER ||
            folder.id !in intArrayOf(WhatLiesBelowListener.EMPTY_FOLDER, WhatLiesBelowListener.USED_FOLDER)) return false
        if (player.inventory[paper.slot] !== paper || player.inventory[folder.slot] !== folder) return false

        if (player.inventory.remove(Item(paper.id), paper.slot, true)) {
            val charge = if (folder.id == Items.AN_EMPTY_FOLDER_11003) {
                Item(WhatLiesBelowListener.USED_FOLDER).charge + 1
            } else {
                folder.charge + 1
            }
            val remainingPages = 1005 - charge

            sendMessage(player, "You add the page to the folder that Rat gave to you.")
            if (remainingPages <= 0) {
                player.inventory.replace(Item(WhatLiesBelowListener.FULL_FOLDER), folder.slot)
                sendMessage(player, "You add the last page to Rat's folder. You should take this back to Rat as soon as possible.")
                sendDialogueLines(player, "You have added all the pages to the folder that Rat gave to you.", "You should take this folder back to Rat.")
            } else {
                player.inventory.replace(Item(WhatLiesBelowListener.USED_FOLDER, 1, charge), folder.slot)
                sendMessage(player, "You need to find $remainingPages more page${if (remainingPages > 1) "s" else "."}")
            }
        }
        return true
    }
}
