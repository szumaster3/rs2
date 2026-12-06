package content.global.skill.magic.spells.teleport

import content.data.Quests

import content.data.GameAttributes
import content.global.skill.construction.HouseOptionInterface
import content.global.skill.magic.SpellListener
import content.global.skill.magic.TeleportMethod
import content.global.skill.magic.spells.ModernSpells
import core.ServerConstants
import content.region.kandarin.west_ardougne.diary.plugin.ArdougneCloakPlugin
import core.game.diary.DiaryLevel
import core.api.*
import core.game.event.TeleportEvent
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.node.entity.player.link.diary.Diary
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import shared.consts.Items

class ModernSpellbookTeleport : SpellListener("modern") {

    override fun defineListeners() {

        /*
         * Handles home teleport.
         */

        onCast(ModernSpells.HOME_TELEPORT, NONE) { player, _ ->
            requires(player)
            if (!getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false)) {
                player.teleporter.send(ServerConstants.HOME_LOCATION!!.location, TeleportManager.TeleportType.HOME)
            } else {
                player.teleporter.send(player.getRespawnLocation(), TeleportManager.TeleportType.HOME)
            }
            setDelay(player, true)
        }

        /*
         * Handles Mobilising Armies teleport.
         */

        onCast(ModernSpells.MOBILISING_ARMIES_TELEPORT, NONE) { player, _ ->
            requires(player = player, magicLevel = 10, runes = arrayOf(Item(Items.LAW_RUNE_563), Item(Items.WATER_RUNE_555), Item(Items.AIR_RUNE_556)))
            sendTeleport(player = player, xp = 19.0, location = Location.create(2413, 2848, 0))
        }

        /*
         * Handles varrock teleport.
         */

        onCast(ModernSpells.VARROCK_TELEPORT, NONE) { player, _ ->
            requires(player = player, magicLevel = 25, runes = arrayOf(Item(Items.FIRE_RUNE_554), Item(Items.AIR_RUNE_556, 3), Item(Items.LAW_RUNE_563)))
            val alternateTeleport = getAttribute(player, GameAttributes.ATTRIBUTE_VARROCK_ALT_TELE, false)
            val dest = if (alternateTeleport) Location.create(3165, 3472, 0) else Location.create(3213, 3424, 0)
            sendTeleport(player = player, xp = 35.0, location = dest)
        }

        /*
         * Handles lumbridge teleport.
         */

        onCast(ModernSpells.LUMBRIDGE_TELEPORT, NONE) { player, _ ->
            requires(player = player, magicLevel = 31, runes = arrayOf(Item(Items.EARTH_RUNE_557), Item(Items.AIR_RUNE_556, 3), Item(Items.LAW_RUNE_563)))
            sendTeleport(player = player, xp = 41.0, location = Location.create(3221, 3219, 0))
        }

        /*
         * Handles falador teleport.
         */

        onCast(ModernSpells.FALADOR_TELEPORT, NONE) { player, _ ->
            requires(player = player, magicLevel = 37, runes = arrayOf(Item(Items.WATER_RUNE_555), Item(Items.AIR_RUNE_556, 3), Item(Items.LAW_RUNE_563)))
            sendTeleport(player = player, xp = 47.0, location = Location.create(2965, 3378, 0))
        }

        /*
         * Handles camelot teleport.
         */

        onCast(ModernSpells.CAMELOT_TELEPORT, NONE) { player, _ ->
            requires(player = player, magicLevel = 45, runes = arrayOf(Item(Items.AIR_RUNE_556, 5), Item(Items.LAW_RUNE_563)))
            val claimedHard = Diary.hasClaimedLevelRewards(player, DiaryType.SEERS_VILLAGE, 2)
            val alternateTeleport = claimedHard && getAttribute(player, GameAttributes.ATTRIBUTE_CAMELOT_ALT_TELE, true)
            val dest = if (alternateTeleport) {
                Location.create(2731, 3485, 0)
            } else {
                Location.create(2758, 3478, 0)
            }
            sendTeleport(player = player, xp = 55.5, location = dest)
        }

        /*
         * Handles ardougne teleport.
         */

        onCast(ModernSpells.ARDOUGNE_TELEPORT, NONE) { player, _ ->
            if (!hasRequirement(player, Quests.PLAGUE_CITY.questName, true)) {
                return@onCast
            }
            requires(player = player, magicLevel = 51, runes = arrayOf(Item(Items.WATER_RUNE_555, 2), Item(Items.LAW_RUNE_563, 2)))
            sendTeleport(player = player, xp = 61.0, location = Location.create(2662, 3307, 0), diaryLevel = 1, diaryTask = 6)

        }

        /*
         * Handles watchtower teleport.
         */

        onCast(ModernSpells.WATCHTOWER_TELEPORT, NONE) { player, _ ->
            if (!getAttribute(player, GameAttributes.WATCHTOWER_TELEPORT, false)) {
                sendMessage(player, "You haven't learnt how to cast this spell yet.")
                return@onCast
            }
            requires(player = player, magicLevel = 58, runes = arrayOf(Item(Items.EARTH_RUNE_557, 2), Item(Items.LAW_RUNE_563, 2)))
            val alternate = ArdougneCloakPlugin.hasReward(player, DiaryLevel.HARD) &&
                getAttribute(player, GameAttributes.ATTRIBUTE_WATCHTOWER_ALT_TELE, false)
            val destination = if (alternate) Location.create(2606, 3093, 0) else Location.create(2549, 3112, 0)
            sendTeleport(player = player, xp = 68.0, location = destination, diaryLevel = 2, diaryTask = 11)
        }

        /*
         * Handles trollheim teleport.
         */

        onCast(ModernSpells.TROLLHEIM_TELEPORT, NONE) { player, _ ->
            if (!hasRequirement(player, Quests.EADGARS_RUSE.questName)) {
                return@onCast
            }
            requires(player = player, magicLevel = 61, runes = arrayOf(Item(Items.FIRE_RUNE_554, 2), Item(Items.LAW_RUNE_563, 2)))
            sendTeleport(player = player, xp = 68.0, location = Location.create(2891, 3678, 0))
        }

        /*
         * Handles ape atoll teleport.
         */

        onCast(ModernSpells.APE_ATOLL_TELEPORT, NONE) { player, _ ->
            if (!hasRequirement(player, Quests.MONKEY_MADNESS.questName)) {
                return@onCast
            }
            requires(player = player, magicLevel = 64, runes = arrayOf(Item(Items.FIRE_RUNE_554, 2), Item(Items.WATER_RUNE_555, 2), Item(Items.LAW_RUNE_563, 2), Item(Items.BANANA_1963)))
            sendTeleport(player, 74.0, Location.create(2754, 2784, 0))
        }

        /*
         * Handles poh teleport.
         */

        onCast(ModernSpells.TELEPORT_TO_HOUSE, NONE) { player, _ ->
            requires(player = player, magicLevel = 40, runes = arrayOf(Item(Items.LAW_RUNE_563), Item(Items.AIR_RUNE_556), Item(Items.EARTH_RUNE_557)))
            attemptHouseTeleport(player)
        }
    }

    private fun sendTeleport(player: Player, xp: Double, location: Location, diaryLevel: Int = -1, diaryTask: Int = -1) {
        if (player.isTeleBlocked) {
            removeAttribute(player, "spell:runes")
            sendMessage(player, "A magical force prevents you from teleporting.")
            return
        }

        val teleType = TeleportManager.TeleportType.NORMAL

        if (player.teleporter.send(location, teleType)) {
            player.dispatch(TeleportEvent(teleType, TeleportMethod.SPELL, -1, location))

            removeRunes(player)
            addXP(player, xp)
            if (diaryLevel >= 0) player.achievementDiaryManager.finishTask(player, DiaryType.ARDOUGNE, diaryLevel, diaryTask)
            setDelay(player, true)
        }
    }

    private fun attemptHouseTeleport(player: Player) {
        if (player.isTeleBlocked) {
            player.removeAttribute("spell:runes")
            sendMessage(player, "A magical force prevents you from teleporting.")
            return
        }

        val house = player.houseManager
        val portal = house.location.exitLocation
        if (portal == null) {
            player.removeAttribute("spell:runes")
            sendMessage(player, "You must have bought a house before you can use the spell.")
            return
        }

        val outside = getVarbit(player, HouseOptionInterface.TELEPORT_OUTSIDE_VARBIT) == 1
        if (!outside) house.preEnter(player, false)
        val enterLocation = if (outside) portal else house.enterLocation
        val teleType = TeleportManager.TeleportType.NORMAL
        if (!player.teleporter.send(enterLocation, teleType)) {
            player.removeAttribute("spell:runes")
            return
        }

        removeRunes(player)
        addXP(player, 30.0)
        setDelay(player, true)
        if (outside) return

        GameWorld.Pulser.submit(object : Pulse(4, player) {
            override fun pulse(): Boolean {
                house.postEnter(player, false)
                return true
            }
        })
    }
}
