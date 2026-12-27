package content.global.activity.jobs

import content.data.items.LampItem
import content.global.activity.jobs.impl.BoneBuryingJobs
import content.global.activity.jobs.impl.CombatJobs
import content.global.activity.jobs.impl.Employers
import content.global.activity.jobs.impl.ProductionJobs
import core.api.*
import core.game.event.BoneBuryEvent
import core.game.event.EventHook
import core.game.event.JobAssignmentEvent
import core.game.event.NPCKillEvent
import core.game.ge.GrandExchange
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.PlayerPlayTime
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.StringUtils
import shared.consts.Items
import java.util.concurrent.TimeUnit

/**
 * Manages the player job data & progression.
 *
 * @source https://runescape.wiki/w/Jobs?oldid=831782
 */
class JobManager(
    val player: Player? = null,
) : LoginListener {
    // Persist changes as they happen. PlayerSaver serializes attributes before content hooks.
    private data class Assignment(val job: Job, val employer: Employers)

    private var assignment: Assignment? = player?.let { owner ->
        val savedNpc = owner.getAttribute("jobs:employer", -1)
        val key = owner.getAttribute("jobs:key", "")
        jobsByEmployer[savedNpc]?.firstOrNull { it.job.saveKey == key }
    }
        set(value) {
            field = value
            player?.setAttribute("/save:jobs:key", value?.job?.saveKey ?: "")
            player?.setAttribute("/save:jobs:employer", value?.employer?.npcId ?: -1)
        }

    val employer: Employers? get() = assignment?.employer
    var job: Job?
        get() = assignment?.job
        set(value) {
            assignment = value?.let { Assignment(it, it.employers.first()) }
        }

    var jobAmount: Int = player?.getAttribute("jobs:amount", 0) ?: 0
        set(value) {
            field = value
            player?.setAttribute("/save:jobs:amount", value)
        }

    var jobOriginalAmount: Int = player?.getAttribute("jobs:original_amount", 0) ?: 0
        set(value) {
            field = value
            player?.setAttribute("/save:jobs:original_amount", value)
        }

    private fun hasLevelRequirement(job: ProductionJobs): Boolean {
        if (player == null) return false
        if (player.isArtificial) return false

        // Brother Jered blesses symbols upstairs in the Monastery.
        if (job == ProductionJobs.HOLY_SYMBOL && getStatLevel(player, Skills.PRAYER) < 31) return false
        return getStatLevel(player, job.skill) >= job.lvlReq
    }

    fun hasJob(): Boolean = this.job != null

    // Each accepted assignment occupies one slot for an hour of online time, even if replaced.
    private fun availableSlot(player: Player, now: Long): Int? =
        (0 until JOBS_PER_HOUR).firstOrNull { player.getAttribute("jobs:available:$it", 0L) <= now }

    fun hasReachedJobLimit(): Boolean =
        player != null && availableSlot(player, PlayerPlayTime.elapsedMillis(player)) == null

    fun generate(npc: NPC): Boolean {
        if (player == null || player.isArtificial) return false
        val now = PlayerPlayTime.elapsedMillis(player)
        val slot = availableSlot(player, now) ?: return false

        val potentialJobs = jobsByEmployer[npc.id].orEmpty().filter { (job, _) ->
            job !is ProductionJobs || hasLevelRequirement(job)
        }

        val selected = potentialJobs.randomOrNull() ?: return false
        assignment = selected
        val task = selected.job
        jobAmount = task.getAmount()
        jobOriginalAmount = jobAmount
        player.setAttribute("/save:jobs:available:$slot", now + TimeUnit.HOURS.toMillis(1))
        player.dispatch(JobAssignmentEvent(task.type, npc))
        return true
    }

    fun getAssignmentMessage(): String? {
        if (player == null) return null
        if (player.isArtificial) return null

        val instance = getInstance(player)
        val job = instance.job ?: return null

        return when (job.type) {
            JobType.PRODUCTION -> {
                job as ProductionJobs
                val itemName = Item(job.itemId).name.lowercase()
                val itemNamePluralized = if (this.jobAmount > 1) StringUtils.plusS(itemName) else itemName
                "Okay, your job is to bring me ${this.jobAmount} $itemNamePluralized."
            }

            JobType.BONE_BURYING -> {
                job as BoneBuryingJobs
                val boneName = Item(job.boneIds.first()).name.lowercase()
                val boneNamePluralized = if (this.jobAmount > 1) StringUtils.plusS(boneName) else boneName
                "Okay, your job is to bury ${this.jobAmount} $boneNamePluralized in the ${job.buryArea.title}."
            }

            JobType.COMBAT -> {
                job as CombatJobs
                val monsterName = NPC(job.monsterIds.first()).name.lowercase()
                val monsterNamePluralized = if (this.jobAmount > 1) StringUtils.plusS(monsterName) else monsterName
                "Okay, your job is to kill ${this.jobAmount} $monsterNamePluralized."
            }
        }
    }

    private fun deliveryIds(): Set<Int> {
        val id = (job as? ProductionJobs)?.itemId ?: return emptySet()
        return setOf(id, Item(id).noteChange)
    }

    fun deliveryAmount(): Int {
        if (player == null) return 0
        return deliveryIds().sumOf { amountInInventory(player, it) }
    }

    fun turnInItems(npcId: Int) {
        if (player == null || player.isArtificial || employer?.npcId != npcId) return
        for (id in deliveryIds()) {
            val amount = minOf(amountInInventory(player, id), jobAmount)
            if (amount > 0 && removeItem(player, Item(id, amount))) jobAmount -= amount
        }
    }

    fun rewardPlayer(npcId: Int) {
        if (player == null || player.isArtificial || employer?.npcId != npcId) return

        val assignment = job ?: return
        if (jobAmount != 0 || jobOriginalAmount <= 0) return
        val unitPrice = when (assignment.type) {
            JobType.COMBAT -> 250
            JobType.PRODUCTION -> minimumPrice((assignment as ProductionJobs).itemId)
            JobType.BONE_BURYING -> minimumPrice(Items.BONES_526)
        }
        val coins = unitPrice * jobOriginalAmount
        val completed = player.getAttribute("jobs:completed", 0) + 1
        job = null
        jobAmount = -1
        jobOriginalAmount = -1
        player.setAttribute("/save:jobs:completed", completed)
        addItemOrDrop(player, Items.COINS_995, coins)
        sendMessage(player, "You receive $coins coins for your work.")
        if (completed % JOBS_PER_LAMP == 0) {
            addItemOrDrop(player, LampItem.JOBS.item)
            sendMessage(player, "You also receive an XP lamp for completing $JOBS_PER_LAMP tasks.")
        }
    }

    override fun login(player: Player) {
        if (player.isArtificial) return

        val jobManager = JobManager(player)
        setAttribute(player, "job-manager", jobManager)

        player.hook(
            Event.BoneBuried,
            object : EventHook<BoneBuryEvent> {
                override fun process(
                    entity: Entity,
                    event: BoneBuryEvent,
                ) {
                    if (entity !is Player) return
                    if (entity.isArtificial) return

                    val instance = getInstance(entity)

                    if (!instance.hasJob()) return
                    if (instance.job?.type != JobType.BONE_BURYING) return
                    if (instance.jobAmount == 0) return

                    val job = (instance.job as BoneBuryingJobs)
                    if (inBorders(entity, job.buryArea.zoneBorder) && event.boneId in job.boneIds) {
                        instance.jobAmount--
                    }
                }
            },
        )
        player.hook(
            Event.NPCKilled,
            object : EventHook<NPCKillEvent> {
                override fun process(
                    entity: Entity,
                    event: NPCKillEvent,
                ) {
                    if (entity !is Player) return
                    if (entity.isArtificial) return

                    val instance = getInstance(entity)

                    if (!instance.hasJob()) return
                    if (instance.job?.type != JobType.COMBAT) return
                    if (instance.jobAmount == 0) return

                    val job = (instance.job as CombatJobs)
                    if (event.npc.id in job.monsterIds) {
                        instance.jobAmount--
                    }
                }
            },
        )
    }

    companion object {
        private const val JOBS_PER_HOUR = 6
        private const val JOBS_PER_LAMP = 15
        const val LIMIT_MESSAGE = "You can take six jobs per hour of play. Come back later!"

        private fun minimumPrice(id: Int) = (GrandExchange.getRecommendedPrice(id) * 0.95).toInt().coerceAtLeast(1)

        private val jobsByEmployer: Map<Int, List<Assignment>> by lazy {
            ArrayList<Job>().apply {
                addAll(ProductionJobs.values())
                addAll(BoneBuryingJobs.values())
                addAll(CombatJobs.values())
            }.flatMap { task -> task.employers.map { Assignment(task, it) } }
                .groupBy { it.employer.npcId }
        }

        @JvmStatic
        fun getInstance(player: Player): JobManager = player.getAttribute<JobManager>("job-manager")
            ?: JobManager(player).also { player.setAttribute("job-manager", it) }
    }
}
