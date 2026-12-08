package content.region.misthalin.draynor.plugin

import content.global.dialogue.ZombieHeadDialogue
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.world.update.flag.context.Animation
import shared.consts.*

/**
 * @author Woah (original ToyHorseListener)
 */
class DiangoReclaimableOptionPlugin : InteractionListener {
    override fun defineListeners() {

        /*
         * Handles interaction with marionettes.
         */

        on(MARIONETTES, IntType.ITEM, "jump", "walk", "bow", "dance") { player, marionette ->
            val index = MARIONETTES.indexOf(marionette.id)
            lockInteractions(player, 2)
            when (getUsedOption(player)) {
                "jump" -> visualize(player,  MARIONETTE_JUMP, MARIONETTE_GFX[index][0])
                "walk" -> visualize(player,  MARIONETTE_WALK, MARIONETTE_GFX[index][1])
                "bow" -> visualize(player,   MARIONETTE_BOW, MARIONETTE_GFX[index][2])
                "dance" -> visualize(player, MARIONETTE_DANCE, MARIONETTE_GFX[index][3])
            }
            return@on true
        }

        /*
         * Handles interaction with spinning plate.
         */

        on(Items.SPINNING_PLATE_4613, IntType.ITEM, "spin") { player, _ ->
            lockInteractions(player, 2)
            animate(player, SPINNING_PLATE_SPIN)
            runTask(player, 2) {
                animate(player, SPINNING_PLATE_PUT_DOWN)
            }
            return@on true
        }

        /*
         * Handles interaction with yo-yo.
         */

        on(Items.YO_YO_4079, IntType.ITEM, "play", "loop", "walk", "crazy") { player, _ ->
            val option = getUsedOption(player)

            lockInteractions(player, 2)
            when (option) {
                "play" -> animate(player, YOYO_PLAY)
                "loop" -> animate(player, YOYO_LOOP)
                "walk" -> {
                    playAudio(player, Sounds.YOYO_WIND_2265)
                    animate(player, YOYO_WALK)

                }
                "crazy" -> animate(player, YOYO_CRAZY)
            }
            return@on true
        }

        /*
         * Handles interaction with rubber chicken.
         */

        on(Items.RUBBER_CHICKEN_4566, IntType.ITEM, "operate", "Dance") { player, _ ->
            lockInteractions(player, 2)
            animate(player, Animations.HUMAN_CHICKEN_DANCE_1835)
            playJingle(player, 99)
            playAudio(player, Sounds.CHICKEN_ATTACK_355, 100)
            return@on true
        }

        /*
         * Handles interaction with zombie head.
         */

        on(Items.ZOMBIE_HEAD_6722, IntType.ITEM, "talk-at", "display", "question") { player, _ ->
            val option = getUsedOption(player)
            lockInteractions(player, 2)
            when (option) {
                "talk-at" -> {
                    animate(player, ZOMBIE_HEAD_TALK_AT)
                    sendChat(player, "Alas!")
                }

                "display" -> {
                    animate(player, ZOMBIE_HEAD_DISPLAY)
                    sendChat(player, "MWAHAHAHAHAHAHAH")
                }

                "question" -> openDialogue(player, ZombieHeadDialogue())
            }
            return@on true
        }

        /*
         * Handles interaction with reindeer hat.
         */

        on(Items.REINDEER_HAT_10507, IntType.ITEM, "operate") { player, _ ->
            lockInteractions(player, 2)
            visualize(player, Animations.GUB_REINDEER_EMOTE_5059, Graphics.GUB_NOSE_GLOW_ANIM_859)
            return@on true
        }

        /*
         * Handles interaction with snow globe.
         */

        on(Items.SNOW_GLOBE_11949, IntType.ITEM, "shake") { player, _ ->
            lockInteractions(player, 2)
            animate(player, SNOWGLOBE_SHAKE)
            runTask(player, 3) {
                animate(player, SNOWGLOBE_HOLDFACE)
                runTask(player) {
                    openInterface(player, SNOWGLOBE_INTERFACE)
                }
            }
            return@on true
        }

        /*
         * Handles interaction with chocatrice cape.
         */

        on(Items.CHOCATRICE_CAPE_12645, IntType.ITEM, "operate") { player, _ ->
            lockInteractions(player, 2)
            visualize(player, 8903, Graphics.EASTER08_EMOTE_SPOTANIM_1566)
            return@on true
        }

        /*
         * Handles interaction with toy kite.
         */

        on(Items.TOY_KITE_12844, IntType.ITEM, "fly", "operate") { player, _ ->
            lockInteractions(player, 2)
            animate(player, TOY_KITE_FLY)
            return@on true
        }

        /*
         * Handles interaction with toy horsey.
         */

        on(horseyMap.keys.toIntArray(), IntType.ITEM, "play-with") { player, node ->
            stopWalk(player)
            animate(player, horseyMap[node.id])
            sendChat(player, pharses.random())
            return@on true
        }
    }

    companion object {
        private val pharses =
            arrayOf("Come-on Dobbin, we can win the race!", "Hi-ho Silver, and away", "Neaahhhyyy! Giddy-up horsey!")

        private val horseyMap =
            mapOf(
                Items.TOY_HORSEY_2520 to Animations.HUMAN_PLAYHORSEY_BROWN_918,
                Items.TOY_HORSEY_2522 to Animations.HUMAN_PLAYHORSEY_WHITE_919,
                Items.TOY_HORSEY_2524 to Animations.HUMAN_PLAYHORSEY_BLACK_920,
                Items.TOY_HORSEY_2526 to Animations.HUMAN_PLAYHORSEY_GREY_921,
            )

        private val SNOWGLOBE_SHAKE = Animation(Animations.MAH4_DIGSITE_PORTAL_7535)
        private val SNOWGLOBE_HOLDFACE = Animation(Animations.MAH4_ORB_ALTAR_BROKEN_7536)
        private val SNOWGLOBE_INTERFACE = Components.XMAS07_SNOWGLOBE_659

        private val SPINNING_PLATE_SPIN = Animation(Animations.START_SPINNING_PLATE_1902)
        private val SPINNING_PLATE_PUT_DOWN = Animation(Animations.STOP_SPINNING_PLATE_1904)

        private val TOY_KITE_FLY = Animation(Animations.APRIL08_PLAYER_KITE_PLAY_8990)

        private val YOYO_PLAY = Animation(Animations.YOYO_UPDOWN_1457)
        private val YOYO_LOOP = Animation(Animations.YOYO_ROUNDWORLD_1458)
        private val YOYO_WALK = Animation(Animations.YOYO_WALKDOG_1459)
        private val YOYO_CRAZY = Animation(Animations.YOYO_ADVANCED_1460)

        private val ZOMBIE_HEAD_TALK_AT = Animation(Animations.HAMLET_HEAD_ALL_2840)
        private val ZOMBIE_HEAD_DISPLAY = Animation(Animations.SCARE_KID_ZOMBIE_2844)

        private val MARIONETTES =
            intArrayOf(Items.RED_MARIONETTE_6867, Items.BLUE_MARIONETTE_6865, Items.GREEN_MARIONETTE_6866)
        private val MARIONETTE_JUMP = Animation(Animations.HUMAN_MARIONETTE_JUMP_3003)
        private val MARIONETTE_WALK = Animation(Animations.HUMAN_MARIONETTE_WALK_3004)
        private val MARIONETTE_BOW = Animation(Animations.HUMAN_MARIONETTE_BOW_3005)
        private val MARIONETTE_DANCE = Animation(Animations.HUMAN_MARIONETTE_DANCE_3006)
        private val MARIONETTE_GFX =
            arrayOf(
                intArrayOf(Graphics.MARIONETTE_JUMP_1_507, Graphics.MARIONETTE_WALK_1_508, Graphics.MARIONETTE_BOW_1_509, Graphics.MARIONETTE_DANCE_1_510),
                intArrayOf(Graphics.MARIONETTE_JUMP_2_511, Graphics.MARIONETTE_WALK_2_512, Graphics.MARIONETTE_BOW_2_513, Graphics.MARIONETTE_DANCE_2_514),
                intArrayOf(Graphics.MARIONETTE_JUMP_3_515, Graphics.MARIONETTE_WALK_3_516, Graphics.MARIONETTE_BOW_3_517, Graphics.MARIONETTE_DANCE_3_518),
            )
    }
}
