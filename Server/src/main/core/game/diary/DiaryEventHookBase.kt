package core.game.diary

import core.api.*
import core.api.Event
import core.game.event.*
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.world.map.zone.ZoneBorders

/**
 * Handles diary-related event hooks in the RSPS.
 *
 * @property diaryType The diary type associated with this hook.
 */
abstract class DiaryEventHookBase(
    private val diaryType: DiaryType,
) : MapArea, LoginListener {

    protected companion object {
        private val levelNames = DiaryLevel.values().map { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } }
        private fun <T> forEligibleEntityDo(
            entity: Entity,
            event: T,
            handler: (Player, T) -> Unit
        ) {
            if (entity !is Player || entity.isArtificial) return
            handler(entity, event)
        }
    }

    class EventHandler<T : core.game.event.Event>(
        private val owner: DiaryEventHookBase,
        private val handler: (Player, T) -> Unit,
    ) : EventHook<T> {
        override fun process(entity: Entity, event: T) =
            forEligibleEntityDo(entity, event, handler)
    }

    open val areaTasks: Array<DiaryAreaTask> = emptyArray()

    override fun defineAreaBorders(): Array<ZoneBorders> =
        areaTasks.map { it.zoneBorders }.toTypedArray()

    override fun areaEnter(entity: Entity) {
        if (entity !is Player || entity.isArtificial) return
        onAreaVisited(entity)
    }

    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (entity !is Player || entity.isArtificial) return
        onAreaLeft(entity)
    }

    override fun login(player: Player) {
        player.hook(Event.ResourceProduced, EventHandler(this, ::onResourceProduced))
        player.hook(Event.NPCKilled, EventHandler(this, ::onNpcKilled))
        player.hook(Event.Teleported, EventHandler(this, ::onTeleported))
        player.hook(Event.FireLit, EventHandler(this, ::onFireLit))
        player.hook(Event.LightSourceLit, EventHandler(this, ::onLightSourceLit))
        player.hook(Event.Interacted, EventHandler(this, ::onInteracted))
        player.hook(Event.ButtonClicked, EventHandler(this, ::onButtonClicked))
        player.hook(Event.DialogueOpened, EventHandler(this, ::onDialogueOpened))
        player.hook(Event.DialogueOptionSelected, EventHandler(this, ::onDialogueOptionSelected))
        player.hook(Event.DialogueClosed, EventHandler(this, ::onDialogueClosed))
        player.hook(Event.UsedWith, EventHandler(this, ::onUsedWith))
        player.hook(Event.PickedUp, EventHandler(this, ::onPickedUp))
        player.hook(Event.InterfaceOpened, EventHandler(this, ::onInterfaceOpened))
        player.hook(Event.InterfaceClosed, EventHandler(this, ::onInterfaceClosed))
        player.hook(Event.VarbitSet, EventHandler(this, ::onVarbitSet))
        player.hook(Event.VarbitRemoved, EventHandler(this, ::onVarbitRemoved))
        player.hook(Event.SpellCast, EventHandler(this, ::onSpellCast))
        player.hook(Event.ItemAlchemized, EventHandler(this, ::onItemAlchemized))
        player.hook(Event.ItemEquipped, EventHandler(this, ::onItemEquipped))
        player.hook(Event.ItemUnequipped, EventHandler(this, ::onItemUnequipped))
        player.hook(Event.ItemPurchased, EventHandler(this, ::onItemPurchasedFromShop))
        player.hook(Event.ItemSold, EventHandler(this, ::onItemSoldToShop))
        player.hook(Event.JobAssigned, EventHandler(this, ::onJobAssigned))
        player.hook(Event.FairyRingDialed, EventHandler(this, ::onFairyRingDialed))
        player.hook(Event.SummoningPointsRecharged, EventHandler(this, ::onSummoningPointsRecharged))
        player.hook(Event.PrayerPointsRecharged, EventHandler(this, ::onPrayerPointsRecharged))
    }

    protected fun fulfillTaskRequirement(player: Player, level: DiaryLevel, task: Int, varbitId: Int) {
        if (getVarbit(player, varbitId) >= 1) return

        finishTask(player, level, task, varbitId)
    }

    protected fun progressIncrementalTask(player: Player, progress: DiaryProgress) {
        progressTask(player, progress) { (it + 1).coerceAtMost(progress.target) }
    }

    protected fun progressFlaggedTask(player: Player, progress: DiaryProgress, bit: Int) {
        progressTask(player, progress) { it or bit }
    }

    private inline fun progressTask(player: Player, progress: DiaryProgress, advance: (Int) -> Int) {
        val diary = player.achievementDiaryManager.getDiary(diaryType) ?: return
        if (progress.type != diaryType || diary.isComplete(progress.levelIndex, progress.task)) return

        val current = diary.getProgress(player, progress)
        val next = advance(current)
        if (next == progress.target || current == progress.target) {
            player.achievementDiaryManager.finishTask(player, diaryType, progress.levelIndex, progress.task)
        } else if (next != current) {
            diary.setProgress(player, progress, next)
            player.achievementDiaryManager.updateTask(player, diaryType, progress.levelIndex, progress.task, false)
        }
    }

    protected fun finishTask(player: Player, level: DiaryLevel, task: Int, varbitId: Int, completedValue: Int = 1) {
        setVarbit(player, varbitId, completedValue, true)

        player.achievementDiaryManager.finishTask(
            player,
            diaryType,
            findIndexFor(level),
            task
        )
    }

    private fun findIndexFor(level: DiaryLevel): Int {
        val levelName = levelNames[level.ordinal]
        val idx = diaryType.levelNames.indexOf(levelName)
        require(idx >= 0) { "'$levelName' not found in diary $diaryType." }
        return idx
    }

    protected open fun onAreaVisited(player: Player) {
        areaTasks.forEach {
            it.whenSatisfied(player) {
                finishTask(player, it.diaryLevel, it.taskId, it.varbitId, it.requiredAmount)
            }
        }
    }

    protected open fun onAreaLeft(player: Player) {}

    protected open fun onResourceProduced(player: Player, event: ResourceProducedEvent) {}
    protected open fun onNpcKilled(player: Player, event: NPCKillEvent) {}
    protected open fun onTeleported(player: Player, event: TeleportEvent) {}
    protected open fun onFireLit(player: Player, event: LitFireEvent) {}
    protected open fun onLightSourceLit(player: Player, event: LitLightSourceEvent) {}
    protected open fun onInteracted(player: Player, event: InteractionEvent) {}
    protected open fun onButtonClicked(player: Player, event: ButtonClickEvent) {}
    protected open fun onDialogueOpened(player: Player, event: DialogueOpenEvent) {}
    protected open fun onDialogueClosed(player: Player, event: DialogueCloseEvent) {}
    protected open fun onDialogueOptionSelected(player: Player, event: DialogueOptionSelectionEvent) {}
    protected open fun onUsedWith(player: Player, event: UseWithEvent) {}
    protected open fun onPickedUp(player: Player, event: PickUpEvent) {}
    protected open fun onInterfaceOpened(player: Player, event: InterfaceOpenEvent) {}
    protected open fun onInterfaceClosed(player: Player, event: InterfaceCloseEvent) {}
    protected open fun onVarbitSet(player: Player, event: VarbitSetEvent) {}
    protected open fun onVarbitRemoved(player: Player, event: VarbitRemoveEvent) {}
    protected open fun onSpellCast(player: Player, event: SpellCastEvent) {}
    protected open fun onItemAlchemized(player: Player, event: ItemAlchemizationEvent) {}
    protected open fun onItemEquipped(player: Player, event: ItemEquipEvent) {}
    protected open fun onItemUnequipped(player: Player, event: ItemUnequipEvent) {}
    protected open fun onItemPurchasedFromShop(player: Player, event: ItemShopPurchaseEvent) {}
    protected open fun onItemSoldToShop(player: Player, event: ItemShopSellEvent) {}
    protected open fun onJobAssigned(player: Player, event: JobAssignmentEvent) {}
    protected open fun onFairyRingDialed(player: Player, event: FairyRingDialEvent) {}
    protected open fun onSummoningPointsRecharged(player: Player, event: SummoningPointsRechargeEvent) {}
    protected open fun onPrayerPointsRecharged(player: Player, event: PrayerPointsRechargeEvent) {}
}