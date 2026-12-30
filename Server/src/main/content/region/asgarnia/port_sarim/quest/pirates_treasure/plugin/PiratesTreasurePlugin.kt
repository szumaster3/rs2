package content.region.asgarnia.port_sarim.quest.pirates_treasure.plugin

import content.data.Quests
import content.region.asgarnia.port_sarim.quest.pirates_treasure.PiratesTreasure
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import core.game.world.map.Location
import shared.consts.*
import kotlin.math.min

/**
 * @author Vexia (original PiratesTreasurePlugin)
 * @author 'Vexia (original PiratesTreasurePlugin.TreasureDigPlugin)
 */
class PiratesTreasurePlugin : InteractionListener {

    companion object {
        private val DIG_LOCATIONS = arrayOf(
            Location(2999, 3383, 0),
            Location(3000, 3383, 0)
        )
        private const val CRATE_CAPACITY = 10
    }

    override fun defineListeners() {

        /*
         * Handles opening chest upstairs in Blue Moon Inn.
         */

        on(Scenery.CHEST_2079, IntType.SCENERY, "open") { player, _ ->
            sendMessage(player, "The chest is locked.")
            return@on true
        }

        /*
         * Handles read the pirate message.
         */

        on(Items.PIRATE_MESSAGE_433, IntType.ITEM, "read") { player, _ ->
            openInterface(player, Components.MESSAGESCROLL_HANDWRITING_222)
            sendString(player, "Visit the city of the White Knights. In the park,", 222, 5)
            sendString(player, "Saradomin points to the X which marks the spot.", 222, 6)
            setAttribute(player, "/save:pirate-read", true)
            return@on true
        }

        /*
         * Handles opening reward casket.
         */

        on(Items.CASKET_7956, IntType.ITEM, "open") { player, node ->
            if (removeItem(player, node.asItem())) {
                for (reward in PiratesTreasure.CASKET_REWARDS) {
                    addItemOrDrop(player, reward.id, reward.amount)
                }
                sendMessage(player, "You open the casket, and find One-Eyed Hector's treasure.")
            }
            return@on true
        }

        /*
         * Handles dig at treasure locations.
         */

        DIG_LOCATIONS.forEach { location ->
            onDig(location) { player ->
                val quest = getQuest(player, Quests.PIRATES_TREASURE.questName)
                if (quest.getStage(player) != 20) {
                    sendMessage(player, "You dig a hole in the ground...")
                    sendMessage(player, "But find nothing.")
                    return@onDig
                }

                if (player.getAttribute(PiratesTreasure.GARDENER_ATTACK, false)) {
                    sendMessage(player, "You dig a hole in the ground...")
                    sendMessage(player, "and find a little chest of treasure.")
                    quest.finish(player)
                } else {
                    if (getAttribute(player, "gardener-dug", false)) return@onDig
                    val npc = core.game.node.entity.npc.
                    NPC.create(NPCs.FALADOR_GARDENER_1217, player.location.transform(0, 1, 0))
                    npc.setAttribute("target", player)
                    npc.isRespawn = false
                    npc.init()
                    npc.sendChat("First moles, now this! Take this, vandal!")
                    npc.properties.combatPulse.attack(player)
                    setAttribute(player, "gardener-dug", true)
                    registerHintIcon(player, npc)
                }
            }
        }

        /*
 * Handles stash the karamjan rum into the crate.
 */

        onUseWith(IntType.SCENERY, Items.KARAMJAN_RUM_431, Scenery.CRATE_2072) { player, used, _ ->
            if (!player.savedData.globalData.isLuthasTask()) {
                sendMessage(player, "I don't know what goes in there.")
                return@onUseWith true
            }
            if (getAttribute(player, "wydin-rum", false)) {
                sendMessage(player, "You still have rum waiting for you in Port Sarim.")
                return@onUseWith true
            }
            if (getAttribute(player, "stashed-rum", false)) {
                sendMessage(player, "There's already some rum in here...")
                return@onUseWith true
            }
            if (!inventoryTransaction(player) { removeFromSlot(used.asItem()) }) {
                return@onUseWith false
            }
            lock(player, 2)
            animate(player, Animations.HUMAN_PICKUPTABLE_832)
            sendDialogue(player, "You stash the rum in the crate.")
            setAttribute(player, "/save:stashed-rum", true)
            return@onUseWith true
        }

        /*
         * Handles stash the bananas into the crate.
         */

        onUseWith(IntType.SCENERY, Items.BANANA_1963, Scenery.CRATE_2072) { player, used, _ ->
            if (!player.savedData.globalData.isLuthasTask()) {
                sendMessage(player, "I don't know what goes in there.")
                return@onUseWith true
            }
            val currNumBananasInCrate = player.savedData.globalData.karamjaBananas
            if (currNumBananasInCrate >= CRATE_CAPACITY) {
                sendMessage(player, "The crate is already full.")
                return@onUseWith true
            }
            if (!inventoryTransaction(player) { removeFromSlot(used.asItem()) }) {
                return@onUseWith false
            }
            lock(player, 2)
            animate(player, Animations.HUMAN_PICKUPTABLE_832)
            sendDialogue(player, "You pack a banana into the crate.")
            player.savedData.globalData.setKaramjaBannanas(currNumBananasInCrate + 1)
            return@onUseWith true
        }

        /*
         * Handles search the crate interaction.
         */

        on(Scenery.CRATE_2072, IntType.SCENERY, "search") { player, _ ->
            if (!player.savedData.globalData.isLuthasTask()) {
                sendMessage(player, "I don't know what goes in there.")
                return@on true
            }
            val currNumBananasInCrate = player.savedData.globalData.karamjaBananas
            if (currNumBananasInCrate == 0 && getAttribute(player, "stashed-rum", false)) {
                sendMessage(player, "There is a bottle of rum in the crate.")
                return@on true
            }
            if (currNumBananasInCrate == 0) {
                sendMessage(player, "The crate is completely empty.")
                return@on true
            }
            if (currNumBananasInCrate >= CRATE_CAPACITY) {
                sendMessage(player, "The crate is full of bananas.")
                return@on true
            }
            sendMessage(
                player,
                "The crate has " + currNumBananasInCrate + " banana" + (if (currNumBananasInCrate > 1) "s" else "") +
                        " inside.",
            )
            return@on true
        }

        /*
         * Handles fill crate interaction.
         */

        on(Scenery.CRATE_2072, IntType.SCENERY, "fill") { player, _ ->
            if (!player.savedData.globalData.isLuthasTask()) {
                sendMessage(player, "I don't know what goes in there.")
                return@on true
            }
            val numBananas = amountInInventory(player, Items.BANANA_1963)
            val currNumBananasInCrate = player.savedData.globalData.karamjaBananas
            val bananasToBeAdded = min(numBananas, CRATE_CAPACITY - player.savedData.globalData.karamjaBananas)
            if (numBananas == 0) {
                return@on true
            }
            if (currNumBananasInCrate >= CRATE_CAPACITY) {
                sendMessage(player, "The crate is already full.")
                return@on true
            }
            if (!removeItem(player, Item(Items.BANANA_1963, bananasToBeAdded))) {
                return@on false
            }
            lock(player, 2)
            animate(player, Animations.HUMAN_PICKUPTABLE_832)
            sendMessage(player, "You pack all your bananas into the crate.")
            player.savedData.globalData.setKaramjaBannanas(
                player.savedData.globalData.karamjaBananas + bananasToBeAdded,
            )
            return@on true
        }

        /*
         * Handles using the chest key (Pirate's Treasure quest).
         */

        onUseWith(IntType.SCENERY, Items.CHEST_KEY_432, Scenery.CHEST_2079) { player, used, with ->
            val key = used.asItem()
            if (!inInventory(player, key) || !with.isActive || getScenery(with.location) !== with) return@onUseWith true
            replaceSlot(player, key.slot, Item(Items.PIRATE_MESSAGE_433))
            replaceScenery(with.asScenery(), 2080, 3)
            playAudio(player, Sounds.PIRATECHEST_UNLOCK_2308)
            sendMessage(player, "You unlock the chest.")
            sendMessage(player, "All that's in the chest is a message...",1)
            sendMessage(player, "You take the message from the chest.",2)
            return@onUseWith true
        }
    }
}
