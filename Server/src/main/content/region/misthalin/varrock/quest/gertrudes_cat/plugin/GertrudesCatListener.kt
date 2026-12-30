package content.region.misthalin.varrock.quest.gertrudes_cat.plugin

import content.data.Quests

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.map.path.Path
import core.game.world.map.path.Pathfinder
import core.tools.RandomFunction
import shared.consts.*

/**
 * @author 'Vexia (original GertrudeCatUsePlugin)
 */
class GertrudesCatListener : InteractionListener {
    private val CRATE = intArrayOf(Scenery.CRATE_2620)

    override fun defineListeners() {
        on(CRATE, IntType.SCENERY, "search") { player, node ->
            val stage = getQuestStage(player, Quests.GERTRUDES_CAT.questName)
            if (stage == 40 || stage == 50) {
                if (hasAnItem(player, Items.THREE_LITTLE_KITTENS_13236).container != null) {
                    if (stage == 40) setQuestStage(player, Quests.GERTRUDES_CAT.questName, 50)
                    sendMessage(player, "You have already found the kittens.")
                    return@on true
                }
                if (getAttribute(player, "findkitten", false) && freeSlots(player) > 0 &&
                    addItem(player, Items.THREE_LITTLE_KITTENS_13236)
                ) {
                    setQuestStage(player, Quests.GERTRUDES_CAT.questName, 50)
                    removeAttribute(player, "findkitten")
                    sendDialogue(player, "You find a kitten! You carefully place it in your backpack.")
                    return@on true
                }

                sendMessage(player, "You search the crate.")
                sendMessage(player, "You find nothing.")
                if (RandomFunction.random(0, 3) == 1) {
                    sendMessage(player, "You can hear kittens mewing close by...")
                    setAttribute(player, "findkitten", true)
                }
            } else {
                sendMessage(player, "You search the crate.")
                sendMessage(player, "You find nothing.")
            }
            return@on true
        }

        onUseWith(IntType.NPC, Items.BUCKET_OF_MILK_1927, NPCs.VC_GERTRUDESCAT_2997) { player, used, with ->
            if (getQuestStage(player, Quests.GERTRUDES_CAT.questName) == 20 && removeItem(player, used.asItem())) {
                addItemOrDrop(player, Items.BUCKET_1925)
                animate(player, Animations.HUMAN_PICKUPFLOOR_827)
                sendChat(with.asNpc(), "Mew!")
                setQuestStage(player, Quests.GERTRUDES_CAT.questName, 30)
            }
            return@onUseWith true
        }

        onUseWith(IntType.NPC, Items.DOOGLE_SARDINE_1552, NPCs.VC_GERTRUDESCAT_2997) { player, used, with ->
            if (getQuestStage(player, Quests.GERTRUDES_CAT.questName) != 30) {
                sendMessage(player, "Fluffs doesn't seem to be hungry right now.")
                return@onUseWith true
            }
            if(removeItem(player, used.asItem())) {
                animate(player, Animations.HUMAN_PICKUPFLOOR_827)
                sendChat(with.asNpc(), "Mew!")
                playAudio(player, Sounds.KITTENS_MEW_339)
                setQuestStage(player, Quests.GERTRUDES_CAT.questName, 40)
            }
            return@onUseWith true
        }

        onUseWith(IntType.NPC, Items.RAW_SARDINE_327, NPCs.VC_GERTRUDESCAT_2997) { player, _, _ ->
            sendMessage(player, "The cat doesn't seem interested in that.")
            return@onUseWith true
        }

        onUseWith(IntType.NPC, Items.THREE_LITTLE_KITTENS_13236, NPCs.VC_GERTRUDESCAT_2997) { player, used, with ->
            if (getQuestStage(player, Quests.GERTRUDES_CAT.questName) == 50 && removeItem(player, used.asItem())) {
                setQuestStage(player, Quests.GERTRUDES_CAT.questName, 60)
                Pulser.submit(
                    object : Pulse(1) {
                        var count = 0
                        val kitten =
                            core.game.node.entity.npc.NPC
                                .create(NPCs.KITTENPET1_761, player.location)

                        override fun pulse(): Boolean {
                            when (count) {
                                0 -> {
                                    kitten.init()
                                    kitten.face(with.asNpc())
                                    with.asNpc().face(kitten)
                                    with.asNpc().sendChat("Pur...")
                                    kitten.sendChat("Pur...")
                                    playAudio(player, Sounds.PURR_340)
                                    val firstPath: Path = Pathfinder.find(with.asNpc(), Location(3310, 3510, 1))
                                    firstPath.walk(with.asNpc())
                                    val secondPath = Pathfinder.find(kitten, Location(3310, 3510, 1))
                                    secondPath.walk(kitten)
                                }

                                5 -> {
                                    kitten.clear()
                                    setAttribute(player, "hidefluff", System.currentTimeMillis() + 60000)
                                }
                            }
                            count++
                            return count == 6
                        }
                    },
                )
            }

            return@onUseWith true
        }
    }
}
