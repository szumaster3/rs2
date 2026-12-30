package content.region.kharidian_desert.al_kharid.npc

import core.api.sendChat
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.world.GameWorld
import core.tools.RandomFunction
import shared.consts.NPCs

/**
 * Handles the Ali Leaflet Dropper NPC.
 */
class AliLeafletDropperNPC : NPCBehavior(NPCs.ALI_THE_LEAFLET_DROPPER_3680) {

    private val chatTickAttribute = "ali-leaflet:chat-tick"

    private val forceChat = listOf(
        "Keep west as you travel south...", "to avoid the killer scorpions!",
        "Visit Ranael's Super Skirt Store...", "for the most stylish protection money can buy!",
        "The world's finest market can be found to the south...", "in Al Kharid!",
        "Visit Louie's Armoured Legs Bazaar...", "Number one for clanky trousers!",
        "Dommik's crafting store...", "The place for all your crafting needs.",
        "Run your enemies through in style...", "with a Scimitar from Zeke's Superior Scimitars!",
        "Ellis' Tannery...", "The prices are better than the smell!",
        "Ali's Discount Wares...", "The finest store in the world!!"
    )

    override fun tick(self: NPC): Boolean {

        val now = GameWorld.ticks
        val nextChatTick = self.getAttribute<Int?>(chatTickAttribute)
        if (nextChatTick == null) {
            self.setAttribute(chatTickAttribute, now + RandomFunction.random(20, 40) - RandomFunction.random(5))
            return true
        }

        if (now >= nextChatTick) {
            self.setAttribute(chatTickAttribute, now + RandomFunction.random(40, 80))

            if (RandomFunction.random(2) == 1) {
                val index = RandomFunction.random(forceChat.size / 2) * 2
                val firstLine = forceChat[index]
                val secondLine = forceChat[index + 1]

                sendChat(self, firstLine)
                sendChat(self, secondLine, 3)
            }
        }

        return true
    }
}