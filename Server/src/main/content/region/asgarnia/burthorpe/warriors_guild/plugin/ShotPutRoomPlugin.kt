package content.region.asgarnia.burthorpe.warriors_guild.plugin

import core.api.animate
import core.api.removeAttribute
import core.game.container.impl.EquipmentContainer
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueInterpreter
import core.game.dialogue.Chathead
import core.game.node.entity.combat.ImpactHandler.HitsplatType
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.GroundItem
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.repository.Repository
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import kotlin.math.ceil

/**
 * @author Emperor (original ShotPutRoom)
 */
@Initializable
class ShotPutRoomPlugin(player: Player? = null) : Dialogue(player) {

    private var lowWeight = false
    private lateinit var lane: Location

    override fun open(vararg args: Any?): Boolean {
        lowWeight = args[0] as Boolean
        lane = player.location
        interpreter.sendOptions("Choose your style", "Standing throw", "Step and throw", "Spin and throw")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        if (player.location != lane || player.settings.runEnergy < 10 || !handsFree(player)) {
            end()
            return true
        }
        when (buttonId) {
            1 -> {
                animate(player, Animation.create(Animations.WC_UPDATE09_PLAYER_SPLITTING_LOGS_ANMA_AXE_4181))
                throwShotPut(player, 5, lowWeight, "You throw the shot as hard as you can.")
            }

            2 -> {
                animate(player, Animation.create(Animations.BRUT_HUMAN_CANOEING_CARVE_ANMA_AXE_4182))
                throwShotPut(player, 2, lowWeight, "You take a step and throw the shot as hard as you can.")
            }

            3 -> {
                animate(player, Animation.create(Animations.MAH1_PLAYER_MAKE_CANOE_ANMA_AXE_4183))
                throwShotPut(player, 5, lowWeight, "You spin around and release the shot.")
            }

            else -> return false
        }
        end()
        return true
    }

    override fun getIds(): IntArray = intArrayOf(DialogueInterpreter.getDialogueKey("shot_put"))

    companion object {
        internal fun tokens(yards: Int, light: Boolean) = yards + if (light) 1 else 3

        private fun handsFree(p: Player) = p.equipment[EquipmentContainer.SLOT_SHIELD] == null &&
            p.equipment[EquipmentContainer.SLOT_HANDS] == null &&
            (p.equipment[EquipmentContainer.SLOT_WEAPON]?.name?.contains("knife", ignoreCase = true) != false)

        internal fun pickUp(player: Player, pile: Scenery) {
            if (!handsFree(player)) {
                player.dialogueInterpreter.sendDialogue("To throw the shot you need your hands free!")
                return
            }
            if (player.settings.runEnergy < 10) {
                player.dialogueInterpreter.sendDialogue("You're too exhausted to throw the shot at this time. Take a break.")
                return
            }
            val start = pile.location.transform(0, -1, 0)
            if (player.location != start) return
            player.lock(2)
            player.animate(Animation.create(Animations.HUMAN_PICKUPFLOOR_827))
            Pulser.submit(object : Pulse(2, player) {
                override fun pulse(): Boolean {
                    if (player.location == start) {
                        player.faceLocation(start.transform(3, 0, 0))
                        player.dialogueInterpreter.open("shot_put", pile.id == shared.consts.Scenery.SHOT_15664)
                    }
                    return true
                }
            })
        }

        private fun throwShotPut(
            player: Player,
            delay: Int,
            lowWeight: Boolean,
            message: String,
        ) {
            player.lock(16)
            var cost = if (lowWeight) 6 else 12
            if (player.getAttribute("hand_dust", false)) {
                removeAttribute(player, "hand_dust")
                cost = 0
            }
            var distance = 1
            if (RandomFunction.randomize(25 - cost) != 0) {
                val mod = (RandomFunction.randomize(cost) * (1 - (player.settings.runEnergy / (100 + cost)))).toInt()
                distance += RandomFunction.randomize(12 - mod)
            }
            val failed = distance < 2
            val refereeId = if (lowWeight) NPCs.STRENGTH_REFERREE1_4299 else NPCs.STRENGTH_REFERREE2_4300
            val referee = if (failed && RandomFunction.randomize(10) == 0) Repository.findNPC(refereeId) else null
            val tiles = distance
            val yards = tiles - 1
            player.packetDispatch.sendMessage("You take a deep breath and prepare yourself.")
            Pulser.submit(
                object : Pulse(delay, player) {
                    var loc: Location = player.location
                    var thrown: Boolean = false

                    override fun pulse(): Boolean {
                        if (!thrown) {
                            player.settings.updateRunEnergy(10.0)
                            player.packetDispatch.sendMessage(message)
                            if (failed && referee == null) {
                                player.packetDispatch.sendMessage("You fumble and drop the shot on your toe. Ow!")
                                player.impactHandler.manualHit(player, 1, HitsplatType.NORMAL, 2)
                            }
                            val speed = 30 + (tiles * 10)
                            val projectile =
                                Projectile.create(
                                    loc,
                                    (referee?.location ?: loc.transform(tiles, 0, 0)).also { loc = it },
                                    690,
                                    40,
                                    0,
                                    if (getDelay() == 5) 5 else 12,
                                    speed,
                                    20,
                                    11,
                                )
                            projectile.send()
                            setDelay(1 + ceil(tiles * 0.3).toInt())
                            thrown = true
                            return false
                        }
                        player.unlock()
                        referee?.sendChat("Oi! ${player.name}, Don't throw the ball outside the range!")
                        if (!failed) {
                            player.getSavedData().activityData.updateWarriorTokens(tokens(yards, lowWeight))
                            player.getSkills().addExperience(Skills.STRENGTH, yards * (9 + RandomFunction.randomize(4)).toDouble())
                            player.dialogueInterpreter.sendDialogues(
                                refereeId,
                                Chathead.HALF_GUILTY,
                                "Well done. You threw the shot " + yards + " yard" +
                                    (if (yards > 1) "s!" else "!"),
                            )
                        }
                        GroundItemManager.create(
                            GroundItem(Item(if (lowWeight) Items.OBJ_18LB_SHOT_8858 else Items.OBJ_22LB_SHOT_8859), loc, 20, player),
                        )
                        return true
                    }
                },
            )
        }
    }
}
