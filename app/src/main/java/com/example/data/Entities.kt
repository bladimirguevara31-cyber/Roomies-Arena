package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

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

@Entity(tableName = "battle_records")
data class BattleRecordEntity(
    @PrimaryKey val id: String,
    val gymId: String,
    val gymName: String,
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
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournament_config")
data class TournamentConfigEntity(
    @PrimaryKey val id: Int = 1,
    val format: String = DomainUtils.FORMAT_KING_OF_COURT,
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
