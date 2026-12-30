package content.region.islands.tutorial_island.plugin

import content.global.skill.magic.spells.ModernSpells
import content.data.GameAttributes
import content.global.skill.gather.fishing.FishingSpot
import content.global.skill.gather.mining.MiningNode
import content.global.skill.gather.woodcutting.WoodcuttingNode
import core.api.*
import core.game.node.entity.combat.CombatStyle
import core.game.event.*
import core.game.interaction.QueueStrength
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.SpellBookManager
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

/**
 * @author Ceikry, Player Name
 */
object TutorialButtonReceiver : EventHook<ButtonClickEvent> {
    override fun process(entity: Entity, event: ButtonClickEvent) {
        if (entity !is Player || getAttribute(entity, GameAttributes.TUTORIAL_COMPLETE, false)) return
        val player = entity.asPlayer()
        when (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)) {
            0 -> if (event.iface == CharacterDesign.INTERFACE_ID && event.buttonId == CharacterDesign.CONFIRM && getAttribute(player, "char-design:accepted", false)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 39)
                TutorialStage.load(player, 39)
            }

            1 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 55) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 136)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 2)
                TutorialStage.load(player, 2)
            }

            5 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 85) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 128)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 6)
                TutorialStage.load(player, 6)
            }

            10 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 82) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 125)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 11)
                TutorialStage.load(player, 11)
            }

            21 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 57) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 138)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 22)
                TutorialStage.load(player, 22)
            }

            23 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 56) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 137)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 24)
                TutorialStage.load(player, 24)
            }

            24 -> if (event.iface == Components.EMOTES_464) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 25)
                TutorialStage.load(player, 25)
            }

            25 -> if (event.iface == Components.OPTIONS_261 && event.buttonId == 3 || event.iface == Components.TOPSTAT_RUN_750 && event.buttonId == 1) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 26)
                TutorialStage.load(player, 26)
            }

            27 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 83) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 126)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 28)
                TutorialStage.load(player, 28)
            }

            45 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 86) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 129)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 46)
                TutorialStage.load(player, 46)
                TutorialEquipReceiver.checkEquipment(player)
            }

            49 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 81) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 124)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 50)
                TutorialStage.load(player, 50)
            }

            61 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 87) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 130)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 62)
                TutorialStage.load(player, 62)
            }

            63 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 52) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 133)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 64)
                TutorialStage.load(player, 64)
            }

            64 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 53) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 134)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 65)
                TutorialStage.load(player, 65)
            }

            68 -> if ((event.iface == Components.TOPLEVEL_548 && event.buttonId == 88) || (event.iface == Components.TOPLEVEL_FULLSCREEN_746 && event.buttonId == 131)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 69)
                TutorialStage.load(player, 69)
            }
        }
    }
}

object TutorialInteractionReceiver : EventHook<InteractionEvent> {
    override fun process(entity: Entity, event: InteractionEvent) {
        if (entity !is Player || getAttribute(entity, GameAttributes.TUTORIAL_COMPLETE, false)) return
        val player = entity.asPlayer()
        when (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)) {
            6 -> if ((WoodcuttingNode.forId(event.target.id)?.identifier ?: -1) == 1.toByte()) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 7)
                TutorialStage.load(player, 7)
            }

            12 -> if (FishingSpot.forId(event.target.id) != null) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 13)
                TutorialStage.load(player, 13)
            }

            31 -> if (MiningNode.forId(event.target.id)?.identifier?.equals(2.toByte()) == true && event.option == "prospect") {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 32)
                TutorialStage.load(player, 32)
            }

            33 -> if (MiningNode.forId(event.target.id)?.identifier?.equals(1.toByte()) == true && event.option == "prospect") {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 34)
                TutorialStage.load(player, 34)
            }

            35 -> if (MiningNode.forId(event.target.id)?.identifier?.equals(2.toByte()) == true && event.option == "mine") {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 36)
                TutorialStage.load(player, 36)
            }

            51 -> if (event.target.id == NPCs.NEWBIEGIANTRAT_950 && event.option == "attack") {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 52)
                TutorialStage.load(player, 52)
            }

            56 -> {}
        }
    }
}

object TutorialResourceReceiver : EventHook<ResourceProducedEvent> {
    override fun process(entity: Entity, event: ResourceProducedEvent) {
        if (entity !is Player || getAttribute(entity, GameAttributes.TUTORIAL_COMPLETE, false)) return
        val player = entity.asPlayer()
        when (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)) {
            6, 7 -> if (event.itemId == Items.LOGS_1511 && inInventory(player, Items.LOGS_1511)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 8)
                TutorialStage.load(player, 8)
            }

            12, 13 -> if (event.itemId == Items.RAW_SHRIMPS_317 && inInventory(player, Items.RAW_SHRIMPS_317)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 14)
                TutorialStage.load(player, 14)
            }

            14, 15 -> if (event.itemId == Items.BURNT_SHRIMP_7954) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 15)
                TutorialStage.load(player, 15)
            } else if (event.itemId == Items.SHRIMPS_315 && inInventory(player, Items.SHRIMPS_315)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 16)
                TutorialStage.load(player, 16)
            } else if (event.itemId == Items.RAW_SHRIMPS_317) {
                TutorialStage.load(player, getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0))
            }

            8, 9 -> if (event.itemId == Items.LOGS_1511) TutorialStage.load(player, getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0))

            19 -> if (event.itemId == Items.BREAD_DOUGH_2307 && inInventory(player, Items.BREAD_DOUGH_2307)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 20)
                TutorialStage.load(player, 20)
            }

            20 -> when (event.itemId) {
                Items.BREAD_2309 -> if (inInventory(player, Items.BREAD_2309)) {
                    setAttribute(player, GameAttributes.TUTORIAL_STAGE, 21)
                    TutorialStage.load(player, 21)
                }
                Items.BURNT_BREAD_2311, Items.BREAD_DOUGH_2307 -> TutorialStage.load(player, 20)
            }

            35, 36 -> if (event.itemId == Items.TIN_ORE_438 && inInventory(player, Items.TIN_ORE_438)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 37)
                TutorialStage.load(player, 37)
            }

            37 -> if (event.itemId == Items.COPPER_ORE_436 && inInventory(player, Items.COPPER_ORE_436)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 38)
                TutorialStage.load(player, 38)
            }

            38 -> if (event.itemId == Items.BRONZE_BAR_2349 && inInventory(player, Items.BRONZE_BAR_2349)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 40)
                TutorialStage.load(player, 40)
            }

            41, 42 -> if (event.itemId == Items.BRONZE_DAGGER_1205 && inInventory(player, Items.BRONZE_DAGGER_1205)) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 43)
                TutorialStage.load(player, 43)
            }
        }
    }
}

object TutorialFireReceiver : EventHook<LitFireEvent> {
    override fun process(entity: Entity, event: LitFireEvent) {
        if (entity !is Player || getAttribute(entity, GameAttributes.TUTORIAL_COMPLETE, false)) return
        val player = entity.asPlayer()
        when (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)) {
            8, 9 -> {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 10)
                TutorialStage.load(player, 10)
            }
            14 -> TutorialStage.load(player, 14)
        }
    }
}

object TutorialUseWithReceiver : EventHook<UseWithEvent> {
    override fun process(entity: Entity, event: UseWithEvent) {
        if (entity !is Player || getAttribute(entity, GameAttributes.TUTORIAL_COMPLETE, false)) return
        val player = entity.asPlayer()
        when (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)) {
            8 -> if (event.used == Items.TINDERBOX_590 && event.with == Items.LOGS_1511) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 9)
                TutorialStage.load(player, 9)
            }

            41 -> if (event.used == Items.BRONZE_BAR_2349 && event.with == Scenery.ANVIL_2783) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 42)
                TutorialStage.load(player, 42)
            }
        }
    }
}

object TutorialKillReceiver : EventHook<NPCKillEvent> {
    override fun process(entity: Entity, event: NPCKillEvent) {
        if (entity !is Player || getAttribute(entity, GameAttributes.TUTORIAL_COMPLETE, false)) return
        val player = entity.asPlayer()
        when (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)) {
            51, 52 -> if (event.npc.id == NPCs.NEWBIEGIANTRAT_950 &&
                getAttribute(event.npc, "tutorial:killing-style", "") == CombatStyle.MELEE.name) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 53)
                TutorialStage.load(player, 53)
            }

            54 -> if (event.npc.id == NPCs.NEWBIEGIANTRAT_950 &&
                getAttribute(event.npc, "tutorial:killing-style", "") == CombatStyle.RANGE.name) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 55)
                TutorialStage.load(player, 55)
            }
        }
    }
}

object TutorialCastReceiver : EventHook<SpellCastEvent> {
    override fun process(entity: Entity, event: SpellCastEvent) {
        if (entity !is Player || getAttribute(entity, GameAttributes.TUTORIAL_COMPLETE, false)) return
        val player = entity.asPlayer()
        when (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)) {
            70 -> if (event.spellId == ModernSpells.AIR_STRIKE && event.spellBook == SpellBookManager.SpellBook.MODERN && event.target?.id == NPCs.NEWBIECHICKEN_951) {
                setAttribute(player, GameAttributes.TUTORIAL_STAGE, 71)
                TutorialStage.load(player, 71)
            }
        }
    }
}

object TutorialEquipReceiver : EventHook<ItemEquipEvent> {
    override fun process(entity: Entity, event: ItemEquipEvent) {
        if (entity !is Player || getAttribute(entity, GameAttributes.TUTORIAL_COMPLETE, false)) return
        checkEquipment(entity)
    }

    fun checkEquipment(player: Player) {
        val next = when (getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0)) {
            46 -> if (inEquipment(player, Items.BRONZE_DAGGER_1205)) 47 else return
            48 -> if (inEquipment(player, Items.BRONZE_SWORD_1277) && inEquipment(player, Items.WOODEN_SHIELD_1171)) 49 else return
            else -> return
        }
        setAttribute(player, GameAttributes.TUTORIAL_STAGE, next)
        TutorialStage.load(player, next)
    }
}

object TutorialDialogueCloseReceiver : EventHook<DialogueCloseEvent> {
    override fun process(entity: Entity, event: DialogueCloseEvent) {
        if (entity !is Player || getAttribute(entity, GameAttributes.TUTORIAL_COMPLETE, false)) return
        if (!event.dialogue.javaClass.name.startsWith("content.region.other.tutorial_island.dialogue.")) return
        queueScript(entity, 1, QueueStrength.SOFT) {
            if (entity.isActive && !getAttribute(entity, GameAttributes.TUTORIAL_COMPLETE, false) &&
                entity.dialogueInterpreter.dialogue == null && !entity.interfaceManager.hasChatbox() &&
                !entity.interfaceManager.isOpened()) {
                TutorialStage.load(entity, getAttribute(entity, GameAttributes.TUTORIAL_STAGE, 0))
            }
            return@queueScript stopExecuting(entity)
        }
    }
}

object TutorialInterfaceReceiver : EventHook<InterfaceOpenEvent> {
    override fun process(entity: Entity, event: InterfaceOpenEvent) {
        if (entity !is Player || event.component.id != Components.EQUIP_SCREEN2_667) return
        TutorialStage.showWornInterfaceInstruction(entity)
    }
}
