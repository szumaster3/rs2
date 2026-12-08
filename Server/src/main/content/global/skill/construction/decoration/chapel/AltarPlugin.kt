package content.global.skill.construction.decoration.chapel

import content.global.skill.prayer.Bones
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.dialogue.SkillDialogueHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.map.Direction
import core.game.world.map.RegionManager
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

/**
 * @author Splinter (original BoneOfferPlugin)
 */
class AltarPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handle bones on altar.
         */

        onUseWith(IntType.SCENERY, BONES, *ALTAR) { player, used, with ->
            Bones.forId(used.id)?.let { bones ->
                val altar = with.asScenery()
                if (!canUseAltar(player)) return@onUseWith true
                val available = amountInInventory(player, bones.itemId)
                if (available <= 0) return@onUseWith true
                val start = player.location
                val handler = object : SkillDialogueHandler(player, SkillDialogue.OFFER_ONE_OPTION, Item(bones.itemId)) {
                    override val amountTitle = "How many would you like to offer?"

                    override fun create(amount: Int, index: Int) {
                        if (player.location == start && altar.isActive) worship(player, altar, bones, amount)
                    }
                }
                if (available == 1) handler.create(1, 0) else handler.open()
            }
            return@onUseWith true
        }

        /*
         * Handle blessing Spirit Shield.
         */

        onUseWith(IntType.SCENERY, intArrayOf(Items.SPIRIT_SHIELD_13734, Items.HOLY_ELIXIR_13754), *ALTAR) { player, used, with ->
            if (!canUseAltar(player)) return@onUseWith false
            if (getStatLevel(player, Skills.PRAYER) < 85) {
                sendMessage(player, "You need 85 Prayer to do this.")
                return@onUseWith false
            }

            animate(player, Animations.HUMAN_PRAY_645)
            playAudio(player, Sounds.POH_OFFER_BONES_958)

            val ids = setOf(used.id, with.id)
            if (ids.containsAll(listOf(Items.SPIRIT_SHIELD_13734, Items.HOLY_ELIXIR_13754))) {
                removeItem(player, Items.SPIRIT_SHIELD_13734)
                removeItem(player, Items.HOLY_ELIXIR_13754)
                addItem(player, Items.BLESSED_SPIRIT_SHIELD_13736)
                sendMessage(player, "You bless the spirit shield using the holy elixir and the power of Saradomin.")
            } else {
                sendMessage(player, "You need both a Spirit Shield and Holy Elixir.")
            }

            return@onUseWith true
        }
    }

    private fun worship(player: Player, altar: Scenery, bones: Bones, amount: Int) {
        if (!canUseAltar(player) || !altar.isActive) return
        val count = amount.coerceAtMost(amountInInventory(player, bones.itemId))
        if (count <= 0) return

        val start = player.location
        val dx = altar.location.x - player.location.x
        val dy = altar.location.y - player.location.y
        val direction = Direction.getDirection(dx.coerceIn(-1, 1), dy.coerceIn(-1, 1))
        val gfxLoc = player.location.transform(direction, 1)

        submitIndividualPulse(player, object : Pulse(1) {
            private var remaining = count
            private var counter = 0

            override fun pulse(): Boolean {
                if (player.location != start || !altar.isActive || !player.houseManager.isInHouse(player) ||
                    remaining <= 0 || !inInventory(player, bones.itemId)) return true
                counter++
                if (counter != 1 && counter % 5 != 0) return false
                if (!removeItem(player, bones.itemId)) return true
                val (left, right) = getAdjacentObjects(altar)
                val leftLit = isLit(left)
                val rightLit = isLit(right)
                animate(player, ANIM)
                playAudio(player, Sounds.POH_OFFER_BONES_958)
                sendGraphics(GFX, gfxLoc)
                sendMessage(player, getMessage(leftLit, rightLit))
                rewardXP(player, Skills.PRAYER, bones.experience * getMod(altar, leftLit, rightLit))
                remaining--
                return remaining == 0 || !inInventory(player, bones.itemId)
            }
        })
    }

    private fun canUseAltar(player: Player): Boolean {
        if (!player.houseManager.isInHouse(player)) {
            sendMessage(player, "You cannot do this on someone else's altar.")
            return false
        }
        return true
    }

    private fun getAdjacentObjects(altar: Scenery): Pair<Scenery?, Scenery?> =
        if (altar.rotation % 2 == 0) {
            Pair(
                RegionManager.getObject(altar.location.z, altar.location.x + 3, altar.location.y),
                RegionManager.getObject(altar.location.z, altar.location.x - 2, altar.location.y)
            )
        } else {
            Pair(
                RegionManager.getObject(altar.location.z, altar.location.x, altar.location.y + 3),
                RegionManager.getObject(altar.location.z, altar.location.x, altar.location.y - 2)
            )
        }

    private fun isLit(obj: Scenery?) =
        obj != null && obj.id != shared.consts.Scenery.LAMP_SPACE_15271 && !SceneryDefinition.forId(obj.id).hasAction("light")

    private fun getBase(altar: Scenery?) = when (altar?.id) {
        shared.consts.Scenery.ALTAR_13182 -> 110.0
        shared.consts.Scenery.ALTAR_13185 -> 125.0
        shared.consts.Scenery.ALTAR_13188 -> 150.0
        shared.consts.Scenery.ALTAR_13191 -> 175.0
        shared.consts.Scenery.ALTAR_13194 -> 200.0
        shared.consts.Scenery.ALTAR_13197 -> 250.0
        else -> 150.0
    }

    private fun getMod(altar: Scenery, isLeft: Boolean, isRight: Boolean): Double =
        (getBase(altar) + listOf(isLeft, isRight).count { it } * 50) / 100

    private fun getMessage(isLeft: Boolean, isRight: Boolean) = when {
        isLeft && isRight -> "The gods are very pleased with your offering."
        isLeft || isRight -> "The gods are pleased with your offering."
        else -> "The gods accept your offering."
    }

    companion object {
        private val GFX = Graphics(shared.consts.Graphics.BONE_SACRIFICE_MAGIC_624)
        private val ANIM = Animation(Animations.HUMAN_COOKING_896)
        private val BONES = Bones.array
        private val ALTAR = intArrayOf(
            shared.consts.Scenery.ALTAR_13185,
            shared.consts.Scenery.ALTAR_13188,
            shared.consts.Scenery.ALTAR_13191,
            shared.consts.Scenery.ALTAR_13194,
            shared.consts.Scenery.ALTAR_13197
        )
    }
}
