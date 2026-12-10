package core.api.utils

import core.ServerConstants
import core.api.StartupListener
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.integration.mysql.SQLiteProvider
import core.tools.SystemLogger.logStartup
import kotlin.io.path.Path

class PlayerStatsCounter(
    private val dbPath: String = Path(ServerConstants.DATA_PATH ?: "", "playerstats", "player_stats.db").toString(),
) : StartupListener {
    override fun startup() {
        logStartup("Loading Player Stats")

        db = SQLiteProvider(dbPath, expectedTables)
        db.initTables()
    }

    companion object {
        lateinit var db: SQLiteProvider

        private val killsTableDefinition =
            """
            CREATE TABLE kills(
                    player_uid INTEGER,
                    entity_id INTEGER,
                    kills INTEGER,
                    PRIMARY KEY(player_uid, entity_id))
            """.trimIndent()

        private val rareDropsTableDefinition =
            """
            CREATE TABLE rare_drops(
                    player_uid INTEGER,
                    item_id INTEGER,
                    amount INTEGER,
                    PRIMARY KEY (player_uid, item_id))
            """.trimIndent()

        private val insertOrIncrementKillSql =
            """
            INSERT INTO kills (player_uid, entity_id, kills) 
            VALUES (?, ?, ?)
            ON CONFLICT(player_uid, entity_id) DO UPDATE SET kills = kills + ?;
            """.trimIndent()

        private val insertOrIncrementRareDropSql =
            """
            INSERT INTO rare_drops (player_uid, item_id, amount) 
            VALUES (?, ?, ?)
            ON CONFLICT(player_uid, item_id) DO UPDATE SET amount = amount + ?;
            """.trimIndent()

        private val getRareDropsSql =
            """
            SELECT amount FROM rare_drops WHERE player_uid=? AND item_id=?
            """.trimIndent()

        private fun createGetKillsSql(countOfEntitiesToSearchFor: Int): String {
            if (countOfEntitiesToSearchFor < 1) {
                throw Exception("Should be at least 1")
            }
            val entitySearchParameterMarkers = "?" + ",?".repeat(countOfEntitiesToSearchFor - 1)
            return """
                SELECT SUM(kills) FROM kills WHERE player_uid=? AND entity_id IN ($entitySearchParameterMarkers)
                """.trimIndent()
        }

        private val expectedTables =
            hashMapOf(
                "kills" to killsTableDefinition,
                "rare_drops" to rareDropsTableDefinition,
            )

        @JvmStatic
        private fun incrementKills(
            playerUid: Int,
            npcId: Int,
            kills: Long,
        ) {
            db.run { conn ->
                val statement = conn.prepareStatement(insertOrIncrementKillSql)
                statement.setInt(1, playerUid)
                statement.setInt(2, npcId)
                statement.setLong(3, kills)
                statement.setLong(4, kills)
                statement.execute()
            }
        }

        @JvmStatic
        fun incrementKills(
            player: Player,
            npcId: Int,
        ) {
            incrementKills(player.details.uid, npcId, 1)
        }

        @JvmStatic
        private fun incrementRareDrop(
            playerUid: Int,
            itemId: Int,
            amount: Long,
        ) {
            db.run { conn ->
                val statement = conn.prepareStatement(insertOrIncrementRareDropSql)
                statement.setInt(1, playerUid)
                statement.setInt(2, itemId)
                statement.setLong(3, amount)
                statement.setLong(4, amount)
                statement.execute()
            }
        }

        @JvmStatic
        fun incrementRareDrop(
            player: Player,
            item: Item,
        ) {
            incrementRareDrop(player.details.uid, item.id, item.amount.toLong())
        }

        @JvmStatic
        fun getKills(
            player: Player,
            npcIds: IntArray,
        ): Long {
            var kills: Long = 0
            db.run { conn ->
                val statement = conn.prepareStatement(createGetKillsSql(npcIds.size))
                statement.setInt(1, player.details.uid)
                for (npcIdParamIndex in npcIds.indices) {
                    // +2 because the statement parameterIndexes start at 1 and the first param is the player uid
                    statement.setInt(npcIdParamIndex + 2, npcIds[npcIdParamIndex])
                }
                val result = statement.executeQuery()
                if (result.next()) {
                    kills = result.getLong(1)
                }
            }
            return kills
        }

        @JvmStatic
        fun getRareDrops(
            player: Player,
            itemId: Int,
        ): Long {
            var rareDropsForItem: Long = 0
            db.run { conn ->
                val statement = conn.prepareStatement(getRareDropsSql)
                statement.setInt(1, player.details.uid)
                statement.setInt(2, itemId)
                val result = statement.executeQuery()
                if (result.next()) {
                    rareDropsForItem = result.getLong(1)
                }
            }
            return rareDropsForItem
        }
    }
}
