package content.global.random.event.mime

import content.data.GameAttributes
import content.data.RandomEvent
import content.global.random.event.CostumeReward
import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.emote.Emotes
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.map.Location
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

object MimeUtils {
    val MIME_EVENT_LOCATION = Location(2008, 4764, 0)
    val MIME_LOCATION = Location(2008, 4762, 0)
    val PLAYER_LOCATION = Location(2007, 4761, 0)
    val SCENERY_LOCATION = Location(2010, 4761, 0)

    const val SPOTLIGHT_ON = 3644
    const val SPOTLIGHT_OFF = 3645

    fun cleanup(player: Player) {
        player.properties.teleportLocation = getAttribute(player, RandomEvent.save(), null)
        clearLogoutListener(player, RandomEvent.logout())
        removeAttributes(
            player,
            RandomEvent.logout(),
            RandomEvent.save(),
            GameAttributes.RE_MIME_EMOTE,
            GameAttributes.RE_MIME_INDEX,
            GameAttributes.RE_MIME_CORRECT,
            GameAttributes.RE_MIME_WRONG,
        )
        restoreTabs(player)
        closeInterface(player)
        unlock(player)
    }

    fun reward(player: Player) {
        val hasMask = CostumeReward.hasEarned(player, Items.MIME_MASK_3057)
        val hasTop = CostumeReward.hasEarned(player, Items.MIME_TOP_3058)
        val hasLegs = CostumeReward.hasEarned(player, Items.MIME_LEGS_3059)
        val hasBoots = CostumeReward.hasEarned(player, Items.MIME_BOOTS_3061)
        val hasGloves = CostumeReward.hasEarned(player, Items.MIME_GLOVES_3060)
        when {
            (!hasMask) -> {
                sendDialogue(player, "You can now use Lean on air emote!")
                CostumeReward.earn(player, Items.MIME_MASK_3057)
                unlockEmote(player, 28)
            }

            (!hasTop) -> {
                sendDialogue(player, "You can now use Climb Rope emote!")
                CostumeReward.earn(player, Items.MIME_TOP_3058)
                unlockEmote(player, 27)
            }

            (!hasLegs) -> {
                sendDialogue(player, "You can now use GlassProduct Wall emote!")
                CostumeReward.earn(player, Items.MIME_LEGS_3059)
                unlockEmote(player, 29)
            }

            !hasBoots || !hasGloves -> {
                sendDialogue(player, "You can now use GlassProduct Box emote!")
                val pieces = listOfNotNull(Items.MIME_GLOVES_3060.takeUnless { hasGloves }, Items.MIME_BOOTS_3061.takeUnless { hasBoots })
                CostumeReward.earn(player, *pieces.toIntArray())
                unlockEmote(player, 26)
            }

            else -> addItemOrDrop(player, Items.COINS_995, 500)
        }
    }

    fun getEmote(player: Player) {
        val npc = findNPC(NPCs.MACRO_MIME_1056) ?: return
        val emoteId = getAttribute(player, GameAttributes.RE_MIME_EMOTE, -1)

        sendUnclosablePlainDialogue(player, true, "", "Watch the Mime.", "See what emote he performs.")

        val emoteAnimations = mapOf(
            2 to Emotes.THINK.animation,
            3 to Emotes.CRY.animation,
            4 to Emotes.LAUGH.animation,
            5 to Emotes.DANCE.animation,
            6 to Emotes.CLIMB_ROPE.animation,
            7 to Emotes.LEAN_ON_AIR.animation,
            8 to Emotes.GLASS_BOX.animation,
            9 to Emotes.GLASS_WALL.animation,
        )

        submitIndividualPulse(npc, object : Pulse() {
            var tick = 0

            override fun pulse(): Boolean = when (tick++) {

                0 -> npc.faceLocation(location(2011, 4759, 0)).let { false }

                1 -> replaceScenery(Scenery(SPOTLIGHT_ON, PLAYER_LOCATION), SPOTLIGHT_OFF, -1).let { false }

                3 -> {
                    emoteAnimations[emoteId]?.let { animate(npc, it) }
                    setAttribute(player, GameAttributes.RE_MIME_INDEX, emoteId)
                    false
                }

                10 -> npc.faceLocation(player.location).let { false }

                11 -> animate(npc, Emotes.BOW.animation).let { false }

                14 -> replaceScenery(Scenery(SPOTLIGHT_ON, SCENERY_LOCATION), SPOTLIGHT_OFF, -1).let { false }

                15 -> {
                    replaceScenery(Scenery(SPOTLIGHT_OFF, PLAYER_LOCATION), SPOTLIGHT_ON, -1)
                    openInterface(player, Components.MACRO_MIME_EMOTES_188)
                    true
                }

                else -> false
            }
        })
    }

    fun getContinue(player: Player) {
        submitIndividualPulse(player, object : Pulse() {
            var tick = 0

            override fun pulse(): Boolean {
                if (tick++ != 4) return false

                val correct = getAttribute(player, GameAttributes.RE_MIME_CORRECT, -1)
                if (correct == 2) {
                    cleanup(player)
                    openChatbox(player, Components.CHATDEFAULT_137)
                    queueScript(player, 2, QueueStrength.STRONG) {
                        reward(player)
                        stopExecuting(player)
                    }
                    return false
                }

                val wrong = getAttribute(player, GameAttributes.RE_MIME_WRONG, -1)
                if (wrong == 1) {
                    setAttribute(player, GameAttributes.RE_MIME_EMOTE, (2..9).random())
                    removeAttribute(player, GameAttributes.RE_MIME_WRONG)

                    closeInterface(player)
                    openChatbox(player, Components.CHATDEFAULT_137)
                    replaceScenery(Scenery(SPOTLIGHT_ON, PLAYER_LOCATION), SPOTLIGHT_OFF, -1)
                    replaceScenery(Scenery(SPOTLIGHT_OFF, SCENERY_LOCATION), SPOTLIGHT_ON, -1)

                    sendUnclosablePlainDialogue(player, true, "", "Watch the Mime.", "See what emote he performs.")
                    getEmote(player)
                }

                return false
            }
        })
    }
}
