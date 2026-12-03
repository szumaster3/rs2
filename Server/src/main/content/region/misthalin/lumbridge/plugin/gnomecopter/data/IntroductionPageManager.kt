package content.region.misthalin.lumbridge.plugin.gnomecopter.data

import core.api.sendMessage
import core.game.node.entity.player.Player

object IntroductionPageManager {
    fun sendIntroduction(player: Player, data: IntroductionPage) {
        // The 530 flight panel's group 728 is Yrsa's shoe store in 578.
        data.pages.firstOrNull().orEmpty().filter(String::isNotBlank).forEach {
            sendMessage(player, it)
        }
    }
}
