package content.region.asgarnia.falador.quest.recruitment_drive.plugin

import content.region.asgarnia.falador.quest.recruitment_drive.RecruitmentDrive
import content.region.asgarnia.falador.quest.recruitment_drive.dialogue.SirSpishyusDialogue
import core.api.*
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.zone.ZoneBorders
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

class SirTinleyPlugin : InteractionListener {

    companion object {
        /**
         * Varbits tracking the starting and ending positions of the fox.
         */
        const val foxFromVarbit = 680
        const val foxToVarbit = 681

        /**
         * Varbits tracking the starting and ending positions of the chicken.
         */
        const val chickenFromVarbit = 682
        const val chickenToVarbit = 683

        /**
         * Varbits tracking the starting and ending positions of the grain.
         */
        const val grainFromVarbit = 684
        const val grainToVarbit = 685

        /**
         * Zone representing the "from" area in this room puzzle.
         */
        val fromZoneBorder = ZoneBorders(2479, 4967, 2490, 4977)

        /**
         * Zone representing the "to" area in this room puzzle.
         */
        val toZoneBorder = ZoneBorders(2471, 4967, 2478, 4977)

        /**
         * Counts how many of the puzzle items (grain, fox, chicken) the player currently has equipped.
         *
         * @param player The player whose equipment is checked.
         * @return The number of items currently equipped by the player.
         */
        fun countEquipmentItems(player: Player): Int {
            var count = 0
            if (inEquipment(player, Items.GRAIN_5607)) {
                count++
            }
            if (inEquipment(player, Items.FOX_5608)) {
                count++
            }
            if (inEquipment(player, Items.CHICKEN_5609)) {
                count++
            }
            return count
        }

        /**
         * Checks if the player has successfully moved all
         * puzzle items to their correct positions.
         *
         * @param player The player to check.
         */
        fun checkFinished(player: Player) {
            if (
                !getAttribute(player, RecruitmentDrive.stageFail, false) &&
                !getAttribute(player, RecruitmentDrive.stagePass, false) &&
                getVarbit(player, foxToVarbit) == 1 &&
                getVarbit(player, chickenToVarbit) == 1 &&
                getVarbit(player, grainToVarbit) == 1
            ) {
                sendMessage(player, "Congratulations! You have solved this room's puzzle!")
                setAttribute(player, RecruitmentDrive.stageFail, false)
                setAttribute(player, RecruitmentDrive.stagePass, true)
            }
        }

        /**
         * Checks if the player has made an invalid move that would fail the puzzle.
         *
         * @param player The player to check.
         * @return `true` if the puzzle conditions indicate failure, `false` otherwise.
         */
        fun checkFail(player: Player): Boolean {
            return ((getVarbit(player, foxFromVarbit) == 0 &&
                    getVarbit(player, chickenFromVarbit) == 0 &&
                    getVarbit(player, grainFromVarbit) == 1) ||
                    (getVarbit(player, foxFromVarbit) == 1 &&
                            getVarbit(player, chickenFromVarbit) == 0 &&
                            getVarbit(player, grainFromVarbit) == 0) ||
                    (getVarbit(player, foxToVarbit) == 1 &&
                            getVarbit(player, chickenToVarbit) == 1 &&
                            getVarbit(player, grainToVarbit) == 0) ||
                    (getVarbit(player, foxToVarbit) == 0 &&
                            getVarbit(player, chickenToVarbit) == 1 &&
                            getVarbit(player, grainToVarbit) == 1))
        }
    }

    override fun defineListeners() {
        on(Scenery.PRECARIOUS_BRIDGE_7286, SCENERY, "cross") { player, _ ->
            if (getAttribute(player, RecruitmentDrive.stageFail, false)) {
                openDialogue(player, SirSpishyusDialogue(2), NPC(NPCs.SIR_SPISHYUS_2282))
            } else if (countEquipmentItems(player) > 1) {
                sendDialogue(player, "I really don't think I should be carrying more than 5Kg across that rickety bridge...")
            } else if (checkFail(player)) {
                setAttribute(player, RecruitmentDrive.stageFail, true)
                openDialogue(player, SirSpishyusDialogue(2), NPC(NPCs.SIR_SPISHYUS_2282))
            } else {
                lock(player, 5)
                sendMessage(player, "You carefully walk across the rickety bridge...")
                player.walkingQueue.reset()
                player.walkingQueue.addPath(2476, 4972)
            }
            return@on true
        }

        on(Scenery.PRECARIOUS_BRIDGE_7287, SCENERY, "cross") { player, _ ->
            if (getAttribute(player, RecruitmentDrive.stageFail, false)) {
                openDialogue(player, SirSpishyusDialogue(2), NPC(NPCs.SIR_SPISHYUS_2282))
            } else if (countEquipmentItems(player) > 1) {
                sendDialogue(player, "I really don't think I should be carrying more than 5Kg across that rickety bridge...")
            } else if (checkFail(player)) {
                setAttribute(player, RecruitmentDrive.stageFail, true)
                openDialogue(player, SirSpishyusDialogue(2), NPC(NPCs.SIR_SPISHYUS_2282))
            } else {
                lock(player, 5)
                sendMessage(player, "You carefully walk across the rickety bridge...")
                player.walkingQueue.reset()
                player.walkingQueue.addPath(2484, 4972)
            }
            return@on true
        }

        on(Scenery.GRAIN_7284, SCENERY, "pick-up") { player, _ ->
            if (!getAttribute(player, RecruitmentDrive.stageFail, false) &&
                !getAttribute(player, RecruitmentDrive.stagePass, false) &&
                getItemFromEquipment(player, EquipmentSlot.CAPE) == null
            ) {
                if (fromZoneBorder.insideBorder(player) && getVarbit(player, grainFromVarbit) == 0) {
                    replaceSlot(player, EquipmentSlot.CAPE.ordinal, Item(Items.GRAIN_5607), null, Container.EQUIPMENT)
                    setVarbit(player, grainFromVarbit, 1)
                } else if (toZoneBorder.insideBorder(player) && getVarbit(player, grainToVarbit) == 1) {
                    replaceSlot(player, EquipmentSlot.CAPE.ordinal, Item(Items.GRAIN_5607), null, Container.EQUIPMENT)
                    setVarbit(player, grainToVarbit, 0)
                }
            }
            return@on true
        }

        onUnequip(Items.GRAIN_5607) { player, _ ->
            if (fromZoneBorder.insideBorder(player)) {
                if (removeItem(player, Items.GRAIN_5607, Container.EQUIPMENT)) {
                    setVarbit(player, grainFromVarbit, 0)
                }
            } else if (toZoneBorder.insideBorder(player)) {
                if (removeItem(player, Items.GRAIN_5607, Container.EQUIPMENT)) {
                    setVarbit(player, grainToVarbit, 1)
                    checkFinished(player)
                }
            }
            return@onUnequip false
        }

        on(Scenery.FOX_7277, SCENERY, "pick-up") { player, _ ->
            if (!getAttribute(player, RecruitmentDrive.stageFail, false) &&
                !getAttribute(player, RecruitmentDrive.stagePass, false) &&
                getItemFromEquipment(player, EquipmentSlot.WEAPON) == null
            ) {
                if (fromZoneBorder.insideBorder(player) && getVarbit(player, foxFromVarbit) == 0) {
                    replaceSlot(player, EquipmentSlot.WEAPON.ordinal, Item(Items.FOX_5608), null, Container.EQUIPMENT)
                    setVarbit(player, foxFromVarbit, 1)
                } else if (toZoneBorder.insideBorder(player) && getVarbit(player, foxToVarbit) == 1) {
                    replaceSlot(player, EquipmentSlot.WEAPON.ordinal, Item(Items.FOX_5608), null, Container.EQUIPMENT)
                    setVarbit(player, foxToVarbit, 0)
                }
            }
            return@on true
        }

        onUnequip(Items.FOX_5608) { player, _ ->
            if (fromZoneBorder.insideBorder(player)) {
                if (removeItem(player, Items.FOX_5608, Container.EQUIPMENT)) {
                    setVarbit(player, foxFromVarbit, 0)
                }
            } else if (toZoneBorder.insideBorder(player)) {
                if (removeItem(player, Items.FOX_5608, Container.EQUIPMENT)) {
                    setVarbit(player, foxToVarbit, 1)
                    checkFinished(player)
                }
            }
            return@onUnequip false
        }

        on(Scenery.CHICKEN_7281, SCENERY, "pick-up") { player, _ ->
            if (!getAttribute(player, RecruitmentDrive.stageFail, false) &&
                !getAttribute(player, RecruitmentDrive.stagePass, false) &&
                getItemFromEquipment(player, EquipmentSlot.SHIELD) == null
            ) {
                if (fromZoneBorder.insideBorder(player) && getVarbit(player, chickenFromVarbit) == 0) {
                    replaceSlot(player, EquipmentSlot.SHIELD.ordinal, Item(Items.CHICKEN_5609), null, Container.EQUIPMENT)
                    setVarbit(player, chickenFromVarbit, 1)
                } else if (toZoneBorder.insideBorder(player) && getVarbit(player, chickenToVarbit) == 1) {
                    replaceSlot(player, EquipmentSlot.SHIELD.ordinal, Item(Items.CHICKEN_5609), null, Container.EQUIPMENT)
                    setVarbit(player, chickenToVarbit, 0)
                }
            }
            return@on true
        }

        onUnequip(Items.CHICKEN_5609) { player, _ ->
            if (fromZoneBorder.insideBorder(player)) {
                if (removeItem(player, Items.CHICKEN_5609, Container.EQUIPMENT)) {
                    setVarbit(player, chickenFromVarbit, 0)
                }
            } else if (toZoneBorder.insideBorder(player)) {
                if (removeItem(player, Items.CHICKEN_5609, Container.EQUIPMENT)) {
                    setVarbit(player, chickenToVarbit, 1)
                    checkFinished(player)
                }
            }
            return@onUnequip false
        }
    }
}