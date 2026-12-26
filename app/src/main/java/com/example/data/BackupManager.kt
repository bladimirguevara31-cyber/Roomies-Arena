package com.example.data

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class BackupPayload(
    val fighters: List<FighterEntity>,
    val gyms: List<GymEntity>,
    val battles: List<BattleRecordEntity>,
    val tournamentConfig: TournamentConfigEntity?,
    val tournamentMatches: List<TournamentMatchEntity>
)

object BackupManager {

    suspend fun exportToJson(context: Context, payload: BackupPayload): String =
        withContext(Dispatchers.IO) {
            val root = JSONObject()
            root.put("schemaVersion", 2)
            root.put("app", "ROOMIES_ARENA_V2_1")
            root.put("exportedAt", System.currentTimeMillis())

            val fightersArr = JSONArray()
            payload.fighters.forEach { f ->
                val obj = JSONObject().apply {
                    put("id", f.id)
                    put("name", f.name)
                    put("team", f.team)
                    put("archetype", f.archetype)
                    put("drawableResName", f.drawableResName ?: JSONObject.NULL)
                    put("filterMode", f.filterMode)
                    put("xp", f.xp)
                    put("level", f.level)
                    put("wins", f.wins)
                    put("losses", f.losses)
                    put("currentStreak", f.currentStreak)
                    put("bestStreak", f.bestStreak)
                    put("totalPointsScored", f.totalPointsScored)
                    put("pointsOf1", f.pointsOf1)
                    put("pointsOf2", f.pointsOf2)
                    put("totalFouls", f.totalFouls)
                    put("pointsDifferential", f.pointsDifferential)
                    put("triplesMade", f.triplesMade)
                    put("knockoutWins", f.knockoutWins)
                    put("earnedBadgeIds", f.earnedBadgeIds)
                    put("createdAt", f.createdAt)

                    val photoBase64 = f.photoPath?.let { path ->
                        val file = File(path)
                        if (file.exists()) {
                            Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
                        } else null
                    }
                    put("photoBase64", photoBase64 ?: JSONObject.NULL)
                }
                fightersArr.put(obj)
            }
            root.put("fighters", fightersArr)

            val gymsArr = JSONArray()
            payload.gyms.forEach { g ->
                gymsArr.put(JSONObject().apply {
                    put("id", g.id)
                    put("name", g.name)
                    put("badgeName", g.badgeName)
                    put("badgeCode", g.badgeCode)
                    put("accentColorHex", g.accentColorHex)
                    put("createdAt", g.createdAt)
                })
            }
            root.put("gyms", gymsArr)

            val battlesArr = JSONArray()
            payload.battles.forEach { b ->
                battlesArr.put(JSONObject().apply {
                    put("id", b.id)
                    put("gymId", b.gymId)
                    put("gymName", b.gymName)
                    put("gameMode", b.gameMode)
                    put("player1Id", b.player1Id)
                    put("player1Name", b.player1Name)
                    put("player1Team", b.player1Team)
                    put("player2Id", b.player2Id)
                    put("player2Name", b.player2Name)
                    put("player2Team", b.player2Team)
                    put("winnerId", b.winnerId)
                    put("winnerName", b.winnerName)
                    put("winnerTeam", b.winnerTeam)
                    put("hpLimit", b.hpLimit)
                    put("winnerRemainingHp", b.winnerRemainingHp)
                    put("player1Fouls", b.player1Fouls)
                    put("player2Fouls", b.player2Fouls)
                    put("tournamentMatchId", b.tournamentMatchId ?: JSONObject.NULL)
                    put("badgeAwardedId", b.badgeAwardedId ?: JSONObject.NULL)
                    put("battleLogSummary", b.battleLogSummary)
                    put("playerStatsJson", b.playerStatsJson)
                    put("timestamp", b.timestamp)
                })
            }
            root.put("battles", battlesArr)

            payload.tournamentConfig?.let { cfg ->
                root.put("tournamentConfig", JSONObject().apply {
                    put("format", cfg.format)
                    put("tournamentName", cfg.tournamentName)
                    put("targetPlayerCount", cfg.targetPlayerCount)
                    put("roomiesRosterIds", cfg.roomiesRosterIds)
                    put("calleRosterIds", cfg.calleRosterIds)
                    put("roomiesWins", cfg.roomiesWins)
                    put("calleWins", cfg.calleWins)
                    put("championTeam", cfg.championTeam ?: JSONObject.NULL)
                    put("championPlayerId", cfg.championPlayerId ?: JSONObject.NULL)
                })
            }

            val matchesArr = JSONArray()
            payload.tournamentMatches.forEach { m ->
                matchesArr.put(JSONObject().apply {
                    put("id", m.id)
                    put("format", m.format)
                    put("roundName", m.roundName)
                    put("roundOrder", m.roundOrder)
                    put("player1Id", m.player1Id ?: JSONObject.NULL)
                    put("player2Id", m.player2Id ?: JSONObject.NULL)
                    put("winnerId", m.winnerId ?: JSONObject.NULL)
                    put("scoreSummary", m.scoreSummary ?: JSONObject.NULL)
                    put("isCompleted", m.isCompleted)
                })
            }
            root.put("tournamentMatches", matchesArr)

            root.toString(2)
        }

    suspend fun importFromJson(context: Context, jsonStr: String): BackupPayload =
        withContext(Dispatchers.IO) {
            val root = JSONObject(jsonStr)
            val outDir = File(context.filesDir, "fighters").apply { mkdirs() }

            val fighters = mutableListOf<FighterEntity>()
            val fightersArr = root.optJSONArray("fighters") ?: JSONArray()
            for (i in 0 until fightersArr.length()) {
                val obj = fightersArr.getJSONObject(i)
                val id = obj.getString("id")
                val b64 = if (obj.isNull("photoBase64")) null else obj.optString("photoBase64", "")
                val restoredPhotoPath = if (!b64.isNullOrBlank()) {
                    runCatching {
                        val bytes = Base64.decode(b64, Base64.DEFAULT)
                        val file = File(outDir, "fighter_restored_$id.jpg")
                        file.writeBytes(bytes)
                        file.absolutePath
                    }.getOrNull()
                } else null

                fighters.add(
                    FighterEntity(
                        id = id,
                        name = obj.getString("name"),
                        team = obj.getString("team"),
                        archetype = obj.getString("archetype"),
                        photoPath = restoredPhotoPath,
                        drawableResName = if (obj.isNull("drawableResName")) null else obj.optString("drawableResName"),
                        filterMode = obj.optString("filterMode", DomainUtils.FILTER_BW_EDITORIAL),
                        xp = obj.optInt("xp", 0),
                        level = obj.optInt("level", 1),
                        wins = obj.optInt("wins", 0),
                        losses = obj.optInt("losses", 0),
                        currentStreak = obj.optInt("currentStreak", 0),
                        bestStreak = obj.optInt("bestStreak", 0),
                        totalPointsScored = obj.optInt("totalPointsScored", 0),
                        pointsOf1 = obj.optInt("pointsOf1", 0),
                        pointsOf2 = obj.optInt("pointsOf2", 0),
                        totalFouls = obj.optInt("totalFouls", 0),
                        pointsDifferential = obj.optInt("pointsDifferential", 0),
                        triplesMade = obj.optInt("triplesMade", 0),
                        knockoutWins = obj.optInt("knockoutWins", 0),
                        earnedBadgeIds = obj.optString("earnedBadgeIds", ""),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            val gyms = mutableListOf<GymEntity>()
            val gymsArr = root.optJSONArray("gyms") ?: JSONArray()
            for (i in 0 until gymsArr.length()) {
                val obj = gymsArr.getJSONObject(i)
                gyms.add(
                    GymEntity(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        badgeName = obj.getString("badgeName"),
                        badgeCode = obj.getString("badgeCode"),
                        accentColorHex = obj.getLong("accentColorHex"),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            val battles = mutableListOf<BattleRecordEntity>()
            val battlesArr = root.optJSONArray("battles") ?: JSONArray()
            for (i in 0 until battlesArr.length()) {
                val obj = battlesArr.getJSONObject(i)
                battles.add(
                    BattleRecordEntity(
                        id = obj.getString("id"),
                        gymId = obj.getString("gymId"),
                        gymName = obj.getString("gymName"),
                        gameMode = obj.optString("gameMode", DomainUtils.MODE_1V1),
                        player1Id = obj.getString("player1Id"),
                        player1Name = obj.getString("player1Name"),
                        player1Team = obj.getString("player1Team"),
                        player2Id = obj.getString("player2Id"),
                        player2Name = obj.getString("player2Name"),
                        player2Team = obj.getString("player2Team"),
                        winnerId = obj.getString("winnerId"),
                        winnerName = obj.getString("winnerName"),
                        winnerTeam = obj.getString("winnerTeam"),
                        hpLimit = obj.getInt("hpLimit"),
                        winnerRemainingHp = obj.getInt("winnerRemainingHp"),
                        player1Fouls = obj.optInt("player1Fouls", 0),
                        player2Fouls = obj.optInt("player2Fouls", 0),
                        tournamentMatchId = if (obj.isNull("tournamentMatchId")) null else obj.optString("tournamentMatchId"),
                        badgeAwardedId = if (obj.isNull("badgeAwardedId")) null else obj.optString("badgeAwardedId"),
                        battleLogSummary = obj.optString("battleLogSummary", ""),
                        playerStatsJson = obj.optString("playerStatsJson", "[]"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }

            val cfgObj = root.optJSONObject("tournamentConfig")
            val config = cfgObj?.let {
                TournamentConfigEntity(
                    id = 1,
                    format = it.optString("format", DomainUtils.FORMAT_KING_OF_COURT),
                    tournamentName = it.optString("tournamentName", "Copa Roomies Arena"),
                    targetPlayerCount = it.optInt("targetPlayerCount", 12).coerceIn(2, 32),
                    roomiesRosterIds = it.optString("roomiesRosterIds", ""),
                    calleRosterIds = it.optString("calleRosterIds", ""),
                    roomiesWins = it.optInt("roomiesWins", 0),
                    calleWins = it.optInt("calleWins", 0),
                    championTeam = if (it.isNull("championTeam")) null else it.optString("championTeam"),
                    championPlayerId = if (it.isNull("championPlayerId")) null else it.optString("championPlayerId")
                )
            }

            val matches = mutableListOf<TournamentMatchEntity>()
            val matchesArr = root.optJSONArray("tournamentMatches") ?: JSONArray()
            for (i in 0 until matchesArr.length()) {
                val obj = matchesArr.getJSONObject(i)
                matches.add(
                    TournamentMatchEntity(
                        id = obj.getString("id"),
                        format = obj.getString("format"),
                        roundName = obj.getString("roundName"),
                        roundOrder = obj.getInt("roundOrder"),
                        player1Id = if (obj.isNull("player1Id")) null else obj.optString("player1Id"),
                        player2Id = if (obj.isNull("player2Id")) null else obj.optString("player2Id"),
                        winnerId = if (obj.isNull("winnerId")) null else obj.optString("winnerId"),
                        scoreSummary = if (obj.isNull("scoreSummary")) null else obj.optString("scoreSummary"),
                        isCompleted = obj.optBoolean("isCompleted", false)
                    )
                )
            }

            BackupPayload(
                fighters = fighters,
                gyms = gyms,
                battles = battles,
                tournamentConfig = config,
                tournamentMatches = matches
            )
        }
}
