package content.region.islands.entrana.plugin

import core.api.*
import core.cache.def.impl.ItemDefinition
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.Rights
import core.game.node.entity.player.link.TeleportManager
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.game.world.repository.Repository.findNPC
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.*
import shared.consts.Graphics as Gfx

class EntranaPlugin : InteractionListener, MapArea {

    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(
        getRegionBorders(11060), getRegionBorders(11316)
    )

    override fun areaEnter(entity: Entity) {
        if (entity is Player && entity.details.rights != Rights.ADMINISTRATOR) {
            if (!ItemDefinition.canEnterEntrana(entity)) {
                kickThemOut(entity)
            }
        }
    }

    override fun defineListeners() {

        /*
         * Handles searching the bookcase in the house near Fritz on Entrana.
         */

        on(Scenery.BOOKCASE_33964, IntType.SCENERY, "Search") { player, _ ->
            sendMessage(player, "You search the bookcase...")

            if (inInventory(player, Items.GLASSBLOWING_BOOK_11656)) {
                sendMessage(player, "You don't find anything that you'd ever want to read.")
                return@on true
            }

            if (freeSlots(player) == 0) {
                sendMessage(player, "You find a 'Glassblowing Book', but you don't have enough room to take it.")
            } else {
                sendMessage(player, "You find a 'Glassblowing Book'.")
                addItem(player, Items.GLASSBLOWING_BOOK_11656, 1)
            }

            return@on true
        }

        /*
         * Handles entering the Entrana dungeon (Lost City quest).
         */

        on(Scenery.LADDER_2408, IntType.SCENERY, "climb-down") { player, _ ->
            val monk = findNPC(NPCs.CAVE_MONK_656) ?: return@on true
            openDialogue(player, NPCs.CAVE_MONK_656, monk.asNpc())
            return@on true
        }

        /*
         * Handles exit from the Entrana dungeon.
         */

        on(Scenery.MAGIC_DOOR_2407, IntType.SCENERY, "open") { player, _ ->
            sendMessage(player, "You feel the world around you dissolve...")
            teleport(player, Location(3093, 3224, 0), TeleportManager.TeleportType.ENTRANA_MAGIC_DOOR)
            return@on true
        }

        /*
         * Handles talking to NPC.
         */

        on(NPCs.ENTRANA_MONK_222, IntType.NPC, "talk-to") { player, node ->
            sendNPCDialogue(player, node.id, "Greetings traveller.")
            return@on true
        }

        on(NPCs.GRAIL_CRONE_217, IntType.NPC, "talk-to") { player, node ->
            sendNPCDialogue(player, node.id, "Hello deary.",  Chathead.HALF_GUILTY)
            runTask(player, 3) {
                sendPlayerDialogue(player,  "Um... hello.", Chathead.HALF_GUILTY)
            }
            return@on true
        }
    }

    private fun kickThemOut(entity: Player) {
        val monk = core.game.node.entity.npc.NPC(NPCs.PARANOID_CHECK_MONK_4608).apply {
            isNeverWalks = true
            isWalks = false
            location = entity.location
            init()
        }

        entity.lock(10)
        sendGraphics(Graphics.create(Gfx.SMOKEPUFF_2_86, 96), monk.location)

        sendChat(monk, "Hey, ${entity.asPlayer().username}, get that stuff off our island!")
        sendMessage(entity.asPlayer(), "A passing monk objects to the items you are carrying!")

        runTask(monk, 1) {
            if (!entity.isActive) {
                poofClear(monk)
                return@runTask
            }
            monk.moveStep()
            monk.face(entity)
            monk.animate(Animation.create(Animations.XBOWS_HUMAN_FIRE_AND_CLIMB_GRAPPLE_WALL_IN_GRID_SQUARE_442))
            entity.asPlayer().animator.animate(Animation(Animations.HUMAN_DEATH_836))
            openInterface(entity.asPlayer(), Components.EADGAR_FADE_TO_BLACK_115)
            GameWorld.Pulser.submit(
                object : Pulse(3) {
                    override fun pulse(): Boolean {
                        if (!entity.isActive || getAttribute(entity, "teleporting-away", false) || defineAreaBorders().none { it.insideBorder(entity) }) {
                            poofClear(monk)
                            return true
                        }
                        teleport(entity.asPlayer(), Location.create(3047, 3231, 1))
                        openInterface(entity.asPlayer(), Components.FADE_FROM_BLACK_170)
                        entity.asPlayer().animator.animate(Animation(Animations.DTTD_HAM_CUT_SCENE_DEATH_4200))
                        sendGraphics(
                            Graphics(shared.consts.Graphics.STUNNED_1_80, 96), entity.asPlayer().location
                        )
                        sendChat(entity.asPlayer(), "Urrrrrgh!", 6)
                        poofClear(monk)
                        return true
                    }
                },
            )
        }
    }
}
