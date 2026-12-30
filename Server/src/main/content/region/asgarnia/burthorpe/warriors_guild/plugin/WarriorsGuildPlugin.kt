package content.region.asgarnia.burthorpe.warriors_guild.plugin

import content.region.asgarnia.burthorpe.warriors_guild.dialogue.ClaimTokenDialogue
import core.api.*
import core.game.component.Component
import core.game.container.impl.EquipmentContainer
import core.game.global.action.DoorActionHandler.handleAutowalkDoor
import core.game.global.action.DoorActionHandler.handleDoor
import core.game.global.action.DoorActionHandler.getEndLocation
import core.game.global.action.DoorActionHandler.getSecondDoor
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import shared.consts.*

/**
 * @author 'Vexia (original WarriorsGuild)
 * @author 'Vexia (original WarriorsGuild.ClaimTokenDialogue)
 */
class WarriorsGuildPlugin : InteractionListener, InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.WARGUILD_DEFENCE_MINI_411) { player, _, operation, button, slot, _ ->
            operation == InterfaceOperation.OP1 && slot == -1 && CatapultRoomPlugin.selectDefence(player, button)
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, SHOTS, "throw") { _, pile -> pile.location.transform(0, -1, 0) }
    }

    override fun defineListeners() {
        on(SHOTS, IntType.SCENERY, "throw") { player, pile ->
            ShotPutRoomPlugin.pickUp(player, pile.asScenery())
            return@on true
        }
        on(intArrayOf(Items.OBJ_18LB_SHOT_8858, Items.OBJ_22LB_SHOT_8859), IntType.GROUND_ITEM, "take") { player, shot ->
            val ref = if (shot.id == Items.OBJ_18LB_SHOT_8858) NPCs.STRENGTH_REFERREE1_4299 else NPCs.STRENGTH_REFERREE2_4300
            sendNPCDialogue(player, ref, "Hey! You can't take that, it's guild property. Take one from the pile.")
            return@on true
        }
        on(intArrayOf(Scenery.DOOR_15641, Scenery.DOOR_15644), IntType.SCENERY, "open") { player, node ->
            CyclopesRoomPlugin.useDoor(player, node.asScenery())
        }
        onUseWith(IntType.NPC, CyclopesRoomPlugin.DEFENDERS, NPCs.WARGUILD_KAMFREENA_4289) { player, _, _ ->
            CyclopesRoomPlugin.showDefender(player)
            return@onUseWith true
        }
        on(intArrayOf(Scenery.HEAVY_DOOR_15658, Scenery.HEAVY_DOOR_15660), IntType.SCENERY, "open") { player, node ->
            val door = node.asScenery()
            val other = getSecondDoor(door)
            handleAutowalkDoor(player, door, getEndLocation(player, door), other, door.id + 1, other?.id?.plus(1) ?: -1) {
                if (kotlin.random.Random.nextInt(10) == 0) rewardXP(player, Skills.STRENGTH, 1.0)
            }
            return@on true
        }

        on(Items.GROUND_ASHES_8865, IntType.ITEM, "dust-hands") { player, node ->
            val inShotputArea = withinDistance(player, Location(2861, 3553, 1), 1) ||
                    withinDistance(player, Location(2861, 3547, 1), 1)

            if (!inShotputArea) {
                sendMessage(player, "You may only dust your hands while in the shotput throwing areas.")
                return@on true
            }

            val item = node as Item
            if (removeItem(player, item)) {
                sendMessage(player, "You dust your hands with the finely ground ash.")
                setAttribute(player, "hand_dust", true)
            }

            return@on true
        }

        on(Scenery.INFORMATION_SCROLL_15657, IntType.SCENERY, "view") { player, _ ->
            openInterface(player, Components.WARGUILD_DEFENCE_410)
            return@on true
        }

        onEquip(Items.DEFENSIVE_SHIELD_8856) { player, node ->
            if (node is Item) {
                if (player.location != CatapultRoomPlugin.TARGET) {
                    sendMessage(
                        player,
                        "You may not equip this shield outside the target area in the Warrior's Guild.",
                    )
                    return@onEquip false
                }
                if (player.equipment[EquipmentContainer.SLOT_WEAPON] != null) {
                    sendDialogueLines(
                        player,
                        "You will need to make sure your sword hand is free to equip this",
                        "shield.",
                    )
                    return@onEquip false
                }
                // Equip handlers run before the container commits the change.
                runTask(player, 1) {
                    if (player.location == CatapultRoomPlugin.TARGET &&
                        player.equipment.getAsId(EquipmentContainer.SLOT_SHIELD) == Items.DEFENSIVE_SHIELD_8856) {
                        player.interfaceManager.removeTabs(2, 3, 5, 6, 7, 11, 12)
                        player.interfaceManager.openTab(4, Component(Components.WARGUILD_DEFENCE_MINI_411))
                        player.interfaceManager.setViewedTab(4)
                    }
                }
                return@onEquip true
            }

            return@onEquip false
        }

        onUnequip(Items.DEFENSIVE_SHIELD_8856) { player, _ ->
            removeAttribute(player, "catapult_def")
            player.interfaceManager.restoreTabs()
            player.interfaceManager.openTab(4, Component(Components.WORNITEMS_387))
            return@onUnequip true
        }

        on(intArrayOf(Scenery.DOOR_15653, Scenery.DOOR_1530), IntType.SCENERY, "open") { player, node ->
            val doorScenery = node.asScenery()

            if (node.id == Scenery.DOOR_1530 && node.location != Location(2837, 3549, 0)) {
                handleDoor(player, doorScenery)
                return@on true
            }

            if (canEnter(player)) {
                player.musicPlayer.unlock(Music.WARRIORS_GUILD_634)
                handleAutowalkDoor(player, doorScenery)
                return@on true
            }

            sendNPCDialogue(player, NPCs.WARGUILD_GHOMMAL_4285, "You not pass. You too weedy.")
            return@on true
        }

        on(NPCs.WARGUILD_GAMFRED_4287, IntType.NPC, "claim-shield") { player, node ->
            player.dialogueInterpreter.open(NPCs.WARGUILD_GAMFRED_4287, node, true)
            return@on true
        }

        on(intArrayOf(NPCs.WARGUILD_GAMFRED_4287, NPCs.WARGUILD_AJJAT_4288, NPCs.WARGUILD_KAMFREENA_4289,
            NPCs.WARGUILD_SHANOMI_4290, NPCs.WARGUILD_SLOANE_4297, NPCs.STRENGTH_REFERREE1_4299, NPCs.STRENGTH_REFERREE2_4300), IntType.NPC, "claim-tokens") { player, node ->
            openDialogue(player, ClaimTokenDialogue(node.asNpc()))
            return@on true
        }
    }

    companion object {
        private val SHOTS = intArrayOf(Scenery.SHOT_15664, Scenery.SHOT_15665)

        internal fun canEnter(player: Player): Boolean =
            meetsRequirement(getStatLevel(player, Skills.ATTACK), getStatLevel(player, Skills.STRENGTH))

        internal fun meetsRequirement(attack: Int, strength: Int) =
            attack + strength >= 130 || attack >= 99 || strength >= 99
    }
}
