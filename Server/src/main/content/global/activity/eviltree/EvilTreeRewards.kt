package content.global.activity.eviltree

import com.google.gson.JsonObject
import content.global.activity.trails.ClueLevel
import content.global.activity.trails.ClueScroll
import content.global.activity.trails.TreasureTrailManager
import core.ServerStore
import core.ServerStore.Companion.getInt
import core.ServerStore.Companion.getLong
import core.ServerStore.Companion.getString
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Items
import shared.consts.Music
import shared.consts.NPCs
import java.time.LocalDate
import java.time.ZoneOffset

internal fun JsonObject.section(key: String): JsonObject =
    getAsJsonObject(key) ?: JsonObject().also { add(key, it) }

internal object EvilTreeRewards {
    private val accounts get() = ServerStore.getArchive("evil-tree-players")
    private fun profile(player: Player) = accounts.section(player.username.lowercase())

    fun login(player: Player) {
        if (player.isArtificial) return
        val data = profile(player)
        val today = LocalDate.now(ZoneOffset.UTC).toString()
        if (data.getString("date") != today) {
            data.addProperty("date", today)
            data.addProperty("used", 0)
        }
    }

    fun join(player: Player, participants: JsonObject): Boolean {
        if (player.isArtificial) return false
        val key = player.username.lowercase()
        if (participants.has(key)) return true
        val data = profile(player)
        val used = data.getInt("used")
        if (used >= 2) {
            sendMessage(player, "You have already helped fight two evil trees today.")
            return false
        }
        data.addProperty("used", used + 1)
        participants.addProperty(key, 0)
        player.musicPlayer.unlock(Music.TREES_ARENT_YOUR_FRIENDS_601, false)
        sendMessage(player, "This is your ${if (used == 0) "first" else "second"} evil tree today.")
        return true
    }

    fun finish(id: Long, type: EvilTreeType, participants: JsonObject, died: Long) {
        for ((key, amount) in participants.entrySet()) {
            if (amount.asInt <= 0) continue
            val pending = accounts.section(key).section("pending")
            val prize = pending.section(id.toString())
            prize.addProperty("type", type.name)
            prize.addProperty("percent", amount.asInt.coerceIn(1, 100))
            prize.addProperty("died", died)
        }
    }

    fun hasPending(player: Player) = (profile(player).getAsJsonObject("pending")?.size() ?: 0) > 0

    fun claim(player: Player, treeId: Long? = null, speaker: Int = NPCs.EVILTREE_LEPRECHAUN_418) {
        if (player.isArtificial) return
        val pending = profile(player).section("pending")
        val key = treeId?.toString() ?: pending.keySet().minOrNull()
        val prize = key?.let { pending.getAsJsonObject(it) }
        if (key == null || prize == null) {
            sendNPCDialogue(player, speaker, "You've no evil tree reward waiting for ya.")
            return
        }
        val type = EvilTreeType.valueOf(prize.getString("type"))
        val percent = prize.getInt("percent")
        val (log, maximum) = type.logs.entries.random()
        fun scale(max: Int) = (max * percent / 100).coerceAtLeast(1)
        val logCount = scale(maximum)
        val logs = note(Item(log, logCount))
        val coins = scale(type.coins)
        val extra = intArrayOf(Items.ACORN_5312, Items.WILLOW_SEED_5313, Items.MAPLE_SEED_5314,
            Items.YEW_SEED_5315, Items.MAGIC_SEED_5316, Items.BIRDS_NEST_5073).random()
        val half = if (kotlin.random.Random.nextBoolean()) Items.LOOP_HALF_OF_A_KEY_987 else Items.TOOTH_HALF_OF_A_KEY_985
        val loot = mutableListOf(logs, Item(Items.COINS_995, coins), Item(extra), Item(half))
        if (!TreasureTrailManager.getInstance(player).hasClue()) {
            ClueScroll.getClue(ClueLevel.EASY)?.let { loot.add(it) }
        }
        if (freeSlots(player) < loot.size) {
            sendNPCDialogue(player, speaker, "Make room for ${loot.size} items and ask again. Your reward is safe.")
            return
        }
        val late = System.currentTimeMillis() >= prize.getLong("died") + EvilTree.REMAINS_MS
        val seconds = maxOf(120, type.minutes * 60 * percent / 100) / if (late) 2 else 1
        pending.remove(key)
        for (item in loot) addItemOrDrop(player, item.id, item.amount)
        WoodcuttingBonus.grant(player, seconds)
        if (treeId != null) sendMessage(player, "There is something hidden in the dead trunk of the evil tree.")
        if (late) sendMessage(player, "Collecting later halves the duration of the magic.")
        openDialogue(player, EvilTreeRewardDialogue(log, logCount, extra, coins, seconds, treeId != null, speaker))
    }

    fun sell(player: Player): String {
        val amount = amountInInventory(player, Items.EVIL_TREE_KINDLING_14666)
        if (amount <= 0) {
            return "You've no evil tree kindling to sell."
        }
        val price = amount * 25L
        if (price > Int.MAX_VALUE - amountInInventory(player, Items.COINS_995)) {
            return "You can't carry that many coins."
        }
        if (!removeItem(player, Item(Items.EVIL_TREE_KINDLING_14666, amount))) return "I couldn't take your kindling."
        if (!addItem(player, Items.COINS_995, price.toInt())) {
            addItemOrDrop(player, Items.EVIL_TREE_KINDLING_14666, amount)
            return "Make some room for the coins and try again."
        }
        return "Here's $price coins for your $amount pieces of evil tree kindling."
    }
}
