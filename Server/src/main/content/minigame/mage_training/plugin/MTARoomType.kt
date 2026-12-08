package content.minigame.mage_training.plugin

import content.minigame.mage_training.plugin.rooms.AlchemistPlaygroundPlugin
import content.minigame.mage_training.plugin.rooms.CreatureGraveyardPlugin
import content.minigame.mage_training.plugin.rooms.EnchantmentChamberPlugin
import content.minigame.mage_training.plugin.rooms.TelekineticTheatrePlugin
import core.api.*
import core.game.component.Component
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import shared.consts.Components
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Vars

/**
 * Represents a room type in the Magic Training Arena (MTA) minigame.
 * @author Vexia (original MTAType)
 */
enum class MTARoomType(val sceneryId: Int, val overlay: Component, val varbit: Int, private val startLocation: Location? = null, private val endLocation: Location, val mtaZone: MTAZone)
{
    TELEKINETIC(Scenery.TELEKINETIC_TELEPORT_10778, Component(Components.MAGICTRAINING_TELE_198), Vars.VARBIT_MTA_TELEKINETIC_POINTS_1485, null, Location.create(3363, 3316, 0), TelekineticTheatrePlugin()) {
        override fun hasRequirement(player: Player): Boolean {
            val magicLevel = getStatLevel(player, Skills.MAGIC)
            if (magicLevel < 33) {
                sendDialogueLines(player, "You need to be able to cast the Telekinetic Grab spell in order to", "enter.")
                return false
            }
            return true
        }
    },

    ALCHEMISTS(Scenery.ALCHEMISTS_TELEPORT_10780, Component(Components.MAGICTRAINING_ALCHEM_194), Vars.VARBIT_MTA_ALCHEMIST_POINTS_1489, Location(3366, 9623, 2), Location(3363, 3320, 0), AlchemistPlaygroundPlugin.ZONE) {
        override fun hasRequirement(player: Player): Boolean {
            val magicLevel = getStatLevel(player, Skills.MAGIC)
            if (magicLevel < 21) {
                sendDialogueLines(player, "You need to be able to cast the Low Alchemy spell in order to", "enter.")
                return false
            }
            if (amountInInventory(player, Items.COINS_995) > 0) {
                sendDialogue(player, "You cannot take money into the Alchemists' Playground.")
                return false
            }
            return true
        }

        override fun exit(player: Player) {
            val earn = player.getAttribute("alch-earn", 0)
            if (earn != 0) {
                val coins = Item(Items.COINS_995, earn)
                if (player.bank.hasSpaceFor(coins)) {
                    player.bank.add(coins)
                }
                sendDialogue(player, "You've been awarded $earn coins straight into your bank as a reward!")
            }
            super.exit(player)
        }
    },

    ENCHANTERS(Scenery.ENCHANTERS_TELEPORT_10779, Component(Components.MAGICTRAINING_ENCHA_195), Vars.VARBIT_MTA_ENCHANTMENT_POINTS_1488, Location(3363, 9649, 0), Location(3361, 3318, 0), EnchantmentChamberPlugin.ZONE) {
        override fun hasRequirement(player: Player): Boolean {
            val magicLevel = getStatLevel(player, Skills.MAGIC)
            if (magicLevel < 7) {
                sendDialogueLines(player, "You need to be able to cast the Lvl-1 Enchant spell in order to", "enter.")
                return false
            }
            return true
        }
    },

    GRAVEYARD(Scenery.GRAVEYARD_TELEPORT_10781, Component(Components.MAGICTRAINING_GRAVE_196), Vars.VARBIT_MTA_GRAVEYARD_POINTS_1486, Location(3363, 9639, 1), Location(3365, 3318, 0), CreatureGraveyardPlugin.ZONE) {
        override fun hasRequirement(player: Player): Boolean {
            val magicLevel = getStatLevel(player, Skills.MAGIC)
            if (magicLevel < 15) {
                sendDialogueLines(
                    player,
                    "You need to be able to cast the Bones to Bananas spell in order to",
                    "enter.",
                )
                return false
            }
            if (inInventory(player, Items.BANANA_1963, 1) || inInventory(player, Items.PEACH_6883, 1)) {
                sendDialogue(player, "You can't take bananas or peaches into the arena.")
                return false
            }
            return true
        }
    }, ;

    fun enter(player: Player) {
        if (!player.getSavedData().activityData.startMageTrainingArena || !anyInInventory(player, *ProgressHat.hatIds) && !anyInEquipment(player, *ProgressHat.hatIds)) {
            sendDialogueLines(player, "You need a Pizazz Progress Hat in order to enter. Talk to the", "Entrance Guardian if you don't have one.")
            return
        }

        if (!hasRequirement(player)) {
            return
        }

        if (this !== TELEKINETIC) {
            teleport(player, startLocation!!)
        } else {
            TelekineticTheatrePlugin.start(player)
        }

        sendMessage(player, "You've entered the " + mtaZone.name + ".")
    }

    open fun exit(player: Player) {
        teleport(player, endLocation)
    }

    open fun hasRequirement(player: Player): Boolean = false

    fun getZone(): MTAZone = mtaZone

    companion object {
        private val roomTypes = values()
        private val zoneCache: MutableSet<MTARoomType> = HashSet(roomTypes.toList())

        /**
         * Gets the [MTARoomType] for the given [MTAZone].
         *
         * @param mtaZone The zone to check.
         * @return The MTA type for this zone.
         */
        @JvmStatic
        fun forZone(mtaZone: MTAZone) = zoneCache.firstOrNull { it.getZone() === mtaZone } ?: TELEKINETIC

        /**
         * Gets the [MTARoomType] by scenery object id.
         *
         * @param id The object id to match.
         * @return The matching MTA type.
         */
        @JvmStatic
        fun forId(id: Int) = roomTypes.firstOrNull { it.sceneryId == id }
    }
}