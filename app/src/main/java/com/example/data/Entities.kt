package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "fighters")
data class FighterEntity(
    @PrimaryKey val id: String,
    val name: String,
    val team: String,
    val archetype: String,
    val photoPath: String? = null,
    val drawableResName: String? = null,
    val filterMode: String = DomainUtils.FILTER_BW_EDITORIAL,
    val xp: Int = 0,
    val level: Int = 1,
    val wins: Int = 0,
    val losses: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalPointsScored: Int = 0,
    val pointsOf1: Int = 0,
    val pointsOf2: Int = 0,
    val totalFouls: Int = 0,
    val pointsDifferential: Int = 0,
    val triplesMade: Int = 0,
    val knockoutWins: Int = 0,
    val earnedBadgeIds: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "gyms")
data class GymEntity(
    @PrimaryKey val id: String,
    val name: String,
    val badgeName: String,
    val badgeCode: String,
    val accentColorHex: Long,
    val createdAt: Long = System.currentTimeMillis()
)

data class PlayerMatchStat(
    val playerId: String,
    val playerName: String,
    val team: String,
    val pts1: Int,
    val pts2: Int,
    val totalPts: Int,
    val fouls: Int,
    val plusMinus: Int,
    val won: Boolean
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("playerId", playerId)
        put("playerName", playerName)
        put("team", team)
        put("pts1", pts1)
        put("pts2", pts2)
        put("totalPts", totalPts)
        put("fouls", fouls)
        put("plusMinus", plusMinus)
        put("won", won)
    }

    companion object {
        fun listToJson(list: List<PlayerMatchStat>): String {
            val arr = JSONArray()
            list.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun listFromJson(raw: String): List<PlayerMatchStat> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            PlayerMatchStat(
                                playerId = obj.getString("playerId"),
                                playerName = obj.optString("playerName", ""),
                                team = obj.optString("team", ""),
                                pts1 = obj.optInt("pts1", 0),
                                pts2 = obj.optInt("pts2", 0),
                                totalPts = obj.optInt("totalPts", 0),
                                fouls = obj.optInt("fouls", 0),
                                plusMinus = obj.optInt("plusMinus", 0),
                                won = obj.optBoolean("won", false)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}

@Entity(tableName = "battle_records")
data class BattleRecordEntity(
    @PrimaryKey val id: String,
    val gymId: String,
    val gymName: String,
    val gameMode: String = DomainUtils.MODE_1V1,
    val player1Id: String,
    val player1Name: String,
    val player1Team: String,
    val player2Id: String,
    val player2Name: String,
    val player2Team: String,
    val winnerId: String,
    val winnerName: String,
    val winnerTeam: String,
    val hpLimit: Int,
    val winnerRemainingHp: Int,
    val player1Fouls: Int,
    val player2Fouls: Int,
    val tournamentMatchId: String? = null,
    val badgeAwardedId: String? = null,
    val battleLogSummary: String = "",
    val playerStatsJson: String = "[]",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournament_config")
data class TournamentConfigEntity(
    @PrimaryKey val id: Int = 1,
    val format: String = DomainUtils.FORMAT_KING_OF_COURT,
    val tournamentName: String = "Copa Roomies Arena",
    val targetPlayerCount: Int = 12,
    val roomiesRosterIds: String = "",
    val calleRosterIds: String = "",
    val roomiesWins: Int = 0,
    val calleWins: Int = 0,
    val championTeam: String? = null,
    val championPlayerId: String? = null
)

@Entity(tableName = "tournament_matches")
data class TournamentMatchEntity(
    @PrimaryKey val id: String,
    val format: String,
    val roundName: String,
    val roundOrder: Int,
    val player1Id: String?,
    val player2Id: String?,
    val winnerId: String? = null,
    val scoreSummary: String? = null,
    val isCompleted: Boolean = false
)
