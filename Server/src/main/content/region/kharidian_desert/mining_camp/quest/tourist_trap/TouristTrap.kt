package content.region.kharidian_desert.mining_camp.quest.tourist_trap

import content.data.Quests
import content.region.kharidian_desert.mining_camp.quest.tourist_trap.dialogue.*
import content.region.kharidian_desert.mining_camp.quest.tourist_trap.npc.*
import content.region.kharidian_desert.mining_camp.quest.tourist_trap.plugin.TouristTrapPlugin
import core.api.getVarp
import core.api.setVarp
import core.game.component.Component
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.plugin.ClassScanner
import core.plugin.Initializable
import shared.consts.*

/**
 * Represents the Tourist trap quest.
 * @author Aero, Vexia
 */
@Initializable
class TouristTrap : Quest(Quests.THE_TOURIST_TRAP, Vars.VARP_QUEST_TOURIST_TRAP_PROGRESS_197, 0, 1, 30) {
    override fun newInstance(arg: Any?): Quest {
        ClassScanner.definePlugins(TouristTrapPlugin(), AnaDialogue(), AnaNPC(), CaptainSiadDialogue(), DesertGuardDialogue(), IrenaDialogue(), MaleSlaveDialogue(), MercenaryCaptainDialogue(), MercenaryDialogue(), MinecartDriverDialogue(), MineSlaveNPC(), MiningCampZone(), RowdySlaveNPC(), AlShabimDialogue(), BedabinNomadDialogue(), DesertGuardNPC(), MercenaryCaptainNPC())
        return this
    }

    override fun drawJournal(player: Player, stage: Int) {
        super.drawJournal(player, stage)
        when (getStage(player)) {
            0 -> line(player, "<blue>I can start this quest by speaking to <red>Irena <blue>after I have<br><br><blue>gone through the <red>Shantay Pass, South of Al-Kharid.<br><br><blue>To complete this quest I need:-<br><br>" + (if (player.skills.getStaticLevel(Skills.FLETCHING) > 9) "<str>" else "<blue>") + "Level 10 Fletching <br><br>" + (if (player.skills.getStaticLevel(Skills.SMITHING) > 19) "<str>" else "<blue>") + "Level 20 Smithing" + (if (hasRequirements(player)) "<br><br><blue>I have all the <red>requirements<blue> to begin and complete this<br><br><red>quest." else ""), 11)
            10, 11, 30, 40 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I need to head into <red>the desert<blue> and search for <red>Ana", 11)
            50 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I need to find the guard a <red>Tenti Pineapple<blue> for the guard.", 11)
            51, 52 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I have found a way to get <red>Tenti Pineapple<blue> I need to find<br><br><blue>the research plans that <red>Captain Siad<blue> has.", 11)
            53 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I have found a way to get <red>Tenti Pineapple<blue><br><br><blue>I found the technical plans <red>Al Shabim<blue> was looking for.", 11)
            54 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I have found a way to get <red>Tenti Pineapple<blue><br><br><blue>I need to manufacture the <red>Prototype<blue> weapon for <red>Al Shabim<blue>.", 11)
            60 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I manufactured the <red>Prototype<blue> weapon and received<br><br><blue>a tasty <red>Tenti Pineapple<blue>.", 11)
            61 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I finally found <red>Anna<blue>. I just need to find a way to smuggle<br><br><blue>her out of here.", 11)
            71 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I need to operate the <red>Winch<blue> to lift <red>Ana<blue> back up here.", 11)
            72 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I need to get <red>Ana<blue> from one of the barrels lifted.", 11)
            80 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I loaded <red>Ana<blue> into the <red>Cart<blue> I now need to get the <red>cart driver<blue> <br><br><blue>to transport it.", 11)
            90 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I payed the <red>Mine cart driver<blue> and he agreed to smuggle me and <red>Anna<blue><br><br><blue>out of the <red>Mining camp<blue>.", 11)
            95, 98 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I smuggled both me and <red>Anna<blue> from the <red>Mining camp<blue>. I should<br><br><blue>go tell <red>Irena<blue> straight away.", 11)
            100 -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><str>I returned <str>Ana<str> back to her mother and was rewarded<br><br><str>with a <str>key<str> and the knowledge in two skills.<br><br><br><br><col=FF0000>QUEST COMPLETE!", 11)
            else -> line(player, "<str>Irena was distraught that her daughter Ana had vanished<br><br><str>somewhere in the desert, and I agreed to help find her.<br><br><blue>I need to head into <red>the desert<blue> and search for <red>Ana", 11)
        }
    }

    override fun finish(player: Player) {
        super.finish(player)
        drawReward(player, "2 Quest Points", 10)
        drawReward(player, "4650 XP in each of the two skills", 11)
        drawReward(player, "Ability to make throwing darts", 12)
        drawReward(player, "Access to desert mining camp", 13)
        drawReward(player, "mithril and adamantite rocks.", 14)
        player.packetDispatch.sendItemZoomOnInterface(Items.BRONZE_DART_806, 230, Components.QUESTSCROLL_VER3_277, 5)
        player.questRepository.syncronizeTab(player)
        player.inventory.remove(Item(ANNA_BARREL.id, player.inventory.getAmount(ANNA_BARREL)))
        player.bank.remove(Item(ANNA_BARREL.id, player.bank.getAmount(ANNA_BARREL)))
    }

    override fun hasRequirements(player: Player): Boolean =
        player.skills.getStaticLevel(Skills.FLETCHING) > 9 && player.skills.getStaticLevel(Skills.SMITHING) > 19

    companion object {
        val METAL_KEY = Item(Items.METAL_KEY_1839)
        val DESERT_CLOTHES = arrayOf(Item(Items.DESERT_SHIRT_1833), Item(Items.DESERT_ROBE_1835), Item(Items.DESERT_BOOTS_1837))
        val SLAVE_CLOTHES = arrayOf(Item(Items.SLAVE_SHIRT_1844), Item(Items.SLAVE_ROBE_1845), Item(Items.SLAVE_BOOTS_1846))
        val TENTI_PINEAPPLE = Item(Items.TENTI_PINEAPPLE_1851)
        val CELL_DOOR_KEY = Item(Items.CELL_DOOR_KEY_1840)
        val WROUGHT_IRON_KEY = Item(Items.WROUGHT_IRON_KEY_1843)
        val BEDABIN_KEY = Item(Items.BEDABIN_KEY_1852)
        const val CONFIG_ID = 907
        val TECHNICAL_PLANS = Item(Items.TECHNICAL_PLANS_1850)
        val PROTOTYPE_DART_TIP = Item(Items.PROTOTYPE_DART_TIP_1853)
        val PROTOTYPE_DART = Item(Items.PROTOTYPE_DART_1849)
        val BARREL = Item(Items.BARREL_1841)
        val ANNA_BARREL = Item(Items.ANA_IN_A_BARREL_1842)
        val JAIL = Location.create(3285, 3034, 0)
        val JAIL_BORDER = ZoneBorders(3284, 3032, 3287, 3037)
        val SLOTS = intArrayOf(EquipmentContainer.SLOT_WEAPON, EquipmentContainer.SLOT_FEET, EquipmentContainer.SLOT_SHIELD, EquipmentContainer.SLOT_HAT, EquipmentContainer.SLOT_CHEST, EquipmentContainer.SLOT_LEGS)

        fun jail(player: Player, dialogue: String = "Hey you! You're not supposed to be in here!") {
            if (inJail(player) || player.getAttribute("tourist-trap:jailing", false)) return
            player.setAttribute("tourist-trap:jailing", true)
            player.dialogueInterpreter.sendDialogues(NPCs.TOURTRAP_QIP_DESERT_MINING_GUARD_STILL_1_4999, null, dialogue)
            val origin = player.location
            player.lock(4)
            GameWorld.Pulser.submit(object : Pulse(1, player) {
                private var counter = 0
                private var overlayOpened = false

                override fun pulse(): Boolean {
                    if (DeathTask.isDead(player) || player.location != origin) return true
                    when (counter++) {
                        1 -> {
                            player.interfaceManager.openOverlay(Component(Components.EADGAR_FADE_TO_BLACK_115))
                            overlayOpened = true
                        }
                        3 -> {
                            player.properties.teleportLocation = JAIL
                            player.packetDispatch.sendMessage("You are roughed up by the guards and manhandled into a cell.")
                            player.interfaceManager.close()
                            return true
                        }
                    }
                    return false
                }

                override fun stop() {
                    super.stop()
                    player.removeAttribute("tourist-trap:jailing")
                    if (overlayOpened && player.isActive) player.interfaceManager.closeOverlay()
                }
            })
        }

        fun isJailable(player: Player): Boolean {
            if (inJail(player)) return false
            if (player.equipment.itemCount() > 3 || (!hasDesertClothes(player) && !hasSlaveClothes(player))) {
                return SLOTS.any { player.equipment.get(it) != null }
            }
            return false
        }

        /**
         * Updates only the slave, winch and cart morph bits used by this helper.
         */
        fun addConfig(player: Player, value: Int) {
            val mask = (1 shl 4) or (1 shl 11) or (1 shl 12)
            setVarp(player, CONFIG_ID, (getVarp(player, CONFIG_ID) and mask.inv()) or (value and mask), true)
        }

        fun hasDesertClothes(player: Player): Boolean = DESERT_CLOTHES.all { player.equipment.containsItem(it) }

        fun hasSlaveClothes(player: Player): Boolean = SLAVE_CLOTHES.all { player.equipment.containsItem(it) }

        fun hasArmour(player: Player): Boolean = player.equipment.itemCount() > 0 && !hasDesertClothes(player) && !hasSlaveClothes(player)

        fun inJail(player: Player): Boolean = JAIL_BORDER.insideBorder(player)
    }
}
