package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreFighter(
    @DocumentId val id: String = "",
    val name: String = "",
    val team: String = "",
    val archetype: String = "",
    val photoPath: String? = null,
    val drawableResName: String? = null,
    val filterMode: String = DomainUtils.FILTER_BW_EDITORIAL,
    val xp: Long = 0L,
    val level: Long = 1L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val currentStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val totalPointsScored: Long = 0L,
    val pointsOf1: Long = 0L,
    val pointsOf2: Long = 0L,
    val totalFouls: Long = 0L,
    val pointsDifferential: Long = 0L,
    val triplesMade: Long = 0L,
    val knockoutWins: Long = 0L,
    val earnedBadgeIds: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(): FighterEntity = FighterEntity(
        id = id,
        name = name,
        team = team,
        archetype = archetype,
        photoPath = photoPath,
        drawableResName = drawableResName,
        filterMode = filterMode,
        xp = xp.toInt(),
        level = level.toInt().coerceAtLeast(1),
        wins = wins.toInt(),
        losses = losses.toInt(),
        currentStreak = currentStreak.toInt(),
        bestStreak = bestStreak.toInt(),
        totalPointsScored = totalPointsScored.toInt(),
        pointsOf1 = pointsOf1.toInt(),
        pointsOf2 = pointsOf2.toInt(),
        totalFouls = totalFouls.toInt(),
        pointsDifferential = pointsDifferential.toInt(),
        triplesMade = triplesMade.toInt(),
        knockoutWins = knockoutWins.toInt(),
        earnedBadgeIds = earnedBadgeIds,
        createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )

    companion object {
        fun fromEntityToCreateMap(entity: FighterEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "name" to entity.name.trim().take(80).ifEmpty { "Jugador" },
                "team" to entity.team.trim().take(60).ifEmpty { DomainUtils.TEAM_ROOMIES },
                "archetype" to entity.archetype.trim().take(40).ifEmpty { "All-Around" },
                "photoPath" to entity.photoPath?.take(500),
                "drawableResName" to entity.drawableResName?.take(120),
                "filterMode" to entity.filterMode.take(40).ifEmpty { DomainUtils.FILTER_BW_EDITORIAL },
                "xp" to entity.xp.coerceAtLeast(0).toLong(),
                "level" to entity.level.coerceIn(1, 999).toLong(),
                "wins" to entity.wins.coerceAtLeast(0).toLong(),
                "losses" to entity.losses.coerceAtLeast(0).toLong(),
                "currentStreak" to entity.currentStreak.coerceAtLeast(0).toLong(),
                "bestStreak" to entity.bestStreak.coerceAtLeast(0).toLong(),
                "totalPointsScored" to entity.totalPointsScored.coerceAtLeast(0).toLong(),
                "pointsOf1" to entity.pointsOf1.coerceAtLeast(0).toLong(),
                "pointsOf2" to entity.pointsOf2.coerceAtLeast(0).toLong(),
                "totalFouls" to entity.totalFouls.coerceAtLeast(0).toLong(),
                "pointsDifferential" to entity.pointsDifferential.coerceIn(-10_000_000, 10_000_000).toLong(),
                "triplesMade" to entity.triplesMade.coerceAtLeast(0).toLong(),
                "knockoutWins" to entity.knockoutWins.coerceAtLeast(0).toLong(),
                "earnedBadgeIds" to entity.earnedBadgeIds.take(1000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            return raw.filterValues { it != null } as Map<String, Any>
        }

        fun fromEntityToUpdateMap(entity: FighterEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "name" to entity.name.trim().take(80).ifEmpty { "Jugador" },
                "team" to entity.team.trim().take(60).ifEmpty { DomainUtils.TEAM_ROOMIES },
                "archetype" to entity.archetype.trim().take(40).ifEmpty { "All-Around" },
                "photoPath" to entity.photoPath?.take(500),
                "drawableResName" to entity.drawableResName?.take(120),
                "filterMode" to entity.filterMode.take(40).ifEmpty { DomainUtils.FILTER_BW_EDITORIAL },
                "xp" to entity.xp.coerceAtLeast(0).toLong(),
                "level" to entity.level.coerceIn(1, 999).toLong(),
                "wins" to entity.wins.coerceAtLeast(0).toLong(),
                "losses" to entity.losses.coerceAtLeast(0).toLong(),
                "currentStreak" to entity.currentStreak.coerceAtLeast(0).toLong(),
                "bestStreak" to entity.bestStreak.coerceAtLeast(0).toLong(),
                "totalPointsScored" to entity.totalPointsScored.coerceAtLeast(0).toLong(),
                "pointsOf1" to entity.pointsOf1.coerceAtLeast(0).toLong(),
                "pointsOf2" to entity.pointsOf2.coerceAtLeast(0).toLong(),
                "totalFouls" to entity.totalFouls.coerceAtLeast(0).toLong(),
                "pointsDifferential" to entity.pointsDifferential.coerceIn(-10_000_000, 10_000_000).toLong(),
                "triplesMade" to entity.triplesMade.coerceAtLeast(0).toLong(),
                "knockoutWins" to entity.knockoutWins.coerceAtLeast(0).toLong(),
                "earnedBadgeIds" to entity.earnedBadgeIds.take(1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            return raw.filterValues { it != null } as Map<String, Any>
        }
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreGym(
    @DocumentId val id: String = "",
    val name: String = "",
    val badgeName: String = "",
    val badgeCode: String = "",
    val accentColorHex: Long = 0xFF2563EB,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(): GymEntity = GymEntity(
        id = id,
        name = name,
        badgeName = badgeName,
        badgeCode = badgeCode,
        accentColorHex = accentColorHex,
        createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )

    companion object {
        fun fromEntityToCreateMap(entity: GymEntity): Map<String, Any> = mapOf(
            "name" to entity.name.trim().take(120).ifEmpty { "Cancha" },
            "badgeName" to entity.badgeName.trim().take(80).ifEmpty { "Medalla" },
            "badgeCode" to entity.badgeCode.trim().uppercase().take(10).ifEmpty { "GYM" },
            "accentColorHex" to entity.accentColorHex,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        fun fromEntityToUpdateMap(entity: GymEntity): Map<String, Any> = mapOf(
            "name" to entity.name.trim().take(120).ifEmpty { "Cancha" },
            "badgeName" to entity.badgeName.trim().take(80).ifEmpty { "Medalla" },
            "badgeCode" to entity.badgeCode.trim().uppercase().take(10).ifEmpty { "GYM" },
            "accentColorHex" to entity.accentColorHex,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreBattle(
    @DocumentId val id: String = "",
    val gymId: String = "",
    val gymName: String = "",
    val gameMode: String = DomainUtils.MODE_1V1,
    val player1Id: String = "",
    val player1Name: String = "",
    val player1Team: String = "",
    val player2Id: String = "",
    val player2Name: String = "",
    val player2Team: String = "",
    val winnerId: String = "",
    val winnerName: String = "",
    val winnerTeam: String = "",
    val hpLimit: Long = 11L,
    val winnerRemainingHp: Long = 0L,
    val player1Fouls: Long = 0L,
    val player2Fouls: Long = 0L,
    val tournamentMatchId: String? = null,
    val badgeAwardedId: String? = null,
    val battleLogSummary: String = "",
    val playerStats: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(): BattleRecordEntity {
        val parsedStats = playerStats.map { map ->
            PlayerMatchStat(
                playerId = (map["playerId"] as? String).orEmpty(),
                playerName = (map["playerName"] as? String).orEmpty(),
                team = (map["team"] as? String).orEmpty(),
                pts1 = (map["pts1"] as? Number)?.toInt() ?: 0,
                pts2 = (map["pts2"] as? Number)?.toInt() ?: 0,
                totalPts = (map["totalPts"] as? Number)?.toInt() ?: 0,
                fouls = (map["fouls"] as? Number)?.toInt() ?: 0,
                plusMinus = (map["plusMinus"] as? Number)?.toInt() ?: 0,
                won = (map["won"] as? Boolean) ?: false
            )
        }
        return BattleRecordEntity(
            id = id,
            gymId = gymId,
            gymName = gymName,
            gameMode = gameMode,
            player1Id = player1Id,
            player1Name = player1Name,
            player1Team = player1Team,
            player2Id = player2Id,
            player2Name = player2Name,
            player2Team = player2Team,
            winnerId = winnerId,
            winnerName = winnerName,
            winnerTeam = winnerTeam,
            hpLimit = hpLimit.toInt(),
            winnerRemainingHp = winnerRemainingHp.toInt(),
            player1Fouls = player1Fouls.toInt(),
            player2Fouls = player2Fouls.toInt(),
            tournamentMatchId = tournamentMatchId,
            badgeAwardedId = badgeAwardedId,
            battleLogSummary = battleLogSummary,
            playerStatsJson = PlayerMatchStat.listToJson(parsedStats),
            timestamp = createdAt?.toDate()?.time ?: System.currentTimeMillis()
        )
    }

    companion object {
        fun fromEntityToCreateMap(entity: BattleRecordEntity): Map<String, Any> {
            val statsMaps = PlayerMatchStat.listFromJson(entity.playerStatsJson)
                .take(16)
                .map { s ->
                    mapOf<String, Any>(
                        "playerId" to s.playerId.take(128),
                        "playerName" to s.playerName.take(100),
                        "team" to s.team.take(60),
                        "pts1" to s.pts1.toLong(),
                        "pts2" to s.pts2.toLong(),
                        "totalPts" to s.totalPts.toLong(),
                        "fouls" to s.fouls.toLong(),
                        "plusMinus" to s.plusMinus.toLong(),
                        "won" to s.won
                    )
                }
            val raw = mutableMapOf<String, Any?>(
                "gymId" to entity.gymId.take(128).ifEmpty { "gym_default" },
                "gymName" to entity.gymName.take(120).ifEmpty { "Gimnasio" },
                "gameMode" to entity.gameMode.take(40).ifEmpty { DomainUtils.MODE_1V1 },
                "player1Id" to entity.player1Id.take(128),
                "player1Name" to entity.player1Name.take(100).ifEmpty { "Jugador 1" },
                "player1Team" to entity.player1Team.take(60).ifEmpty { DomainUtils.TEAM_ROOMIES },
                "player2Id" to entity.player2Id.take(128),
                "player2Name" to entity.player2Name.take(100).ifEmpty { "Jugador 2" },
                "player2Team" to entity.player2Team.take(60).ifEmpty { DomainUtils.TEAM_CALLE },
                "winnerId" to entity.winnerId.take(128),
                "winnerName" to entity.winnerName.take(100).ifEmpty { "Ganador" },
                "winnerTeam" to entity.winnerTeam.take(60).ifEmpty { DomainUtils.TEAM_ROOMIES },
                "hpLimit" to entity.hpLimit.coerceIn(0, 200).toLong(),
                "winnerRemainingHp" to entity.winnerRemainingHp.coerceIn(0, 200).toLong(),
                "player1Fouls" to entity.player1Fouls.coerceIn(0, 1000).toLong(),
                "player2Fouls" to entity.player2Fouls.coerceIn(0, 1000).toLong(),
                "tournamentMatchId" to entity.tournamentMatchId?.take(128),
                "badgeAwardedId" to entity.badgeAwardedId?.take(128),
                "battleLogSummary" to entity.battleLogSummary.take(2000),
                "playerStats" to statsMaps,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            return raw.filterValues { it != null } as Map<String, Any>
        }
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreTournamentConfig(
    @DocumentId val id: String = "",
    val format: String = DomainUtils.FORMAT_KING_OF_COURT,
    val tournamentName: String = "Copa Roomies Arena",
    val targetPlayerCount: Long = 12L,
    val roomiesRosterIds: List<String> = emptyList(),
    val calleRosterIds: List<String> = emptyList(),
    val roomiesWins: Long = 0L,
    val calleWins: Long = 0L,
    val championTeam: String? = null,
    val championPlayerId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(): TournamentConfigEntity = TournamentConfigEntity(
        id = 1,
        format = format,
        tournamentName = tournamentName.ifBlank { "Copa Roomies Arena" },
        targetPlayerCount = targetPlayerCount.toInt().coerceIn(2, 32),
        roomiesRosterIds = roomiesRosterIds.joinToString(","),
        calleRosterIds = calleRosterIds.joinToString(","),
        roomiesWins = roomiesWins.toInt(),
        calleWins = calleWins.toInt(),
        championTeam = championTeam,
        championPlayerId = championPlayerId
    )

    companion object {
        fun fromEntityToCreateMap(entity: TournamentConfigEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "format" to entity.format.take(40).ifEmpty { DomainUtils.FORMAT_KING_OF_COURT },
                "tournamentName" to entity.tournamentName.trim().take(80).ifEmpty { "Copa Roomies Arena" },
                "targetPlayerCount" to entity.targetPlayerCount.coerceIn(2, 32).toLong(),
                "roomiesRosterIds" to DomainUtils.parseIdList(entity.roomiesRosterIds).take(16),
                "calleRosterIds" to DomainUtils.parseIdList(entity.calleRosterIds).take(16),
                "roomiesWins" to entity.roomiesWins.coerceAtLeast(0).toLong(),
                "calleWins" to entity.calleWins.coerceAtLeast(0).toLong(),
                "championTeam" to entity.championTeam?.take(60),
                "championPlayerId" to entity.championPlayerId?.take(128),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            return raw.filterValues { it != null } as Map<String, Any>
        }

        fun fromEntityToUpdateMap(entity: TournamentConfigEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "format" to entity.format.take(40).ifEmpty { DomainUtils.FORMAT_KING_OF_COURT },
                "tournamentName" to entity.tournamentName.trim().take(80).ifEmpty { "Copa Roomies Arena" },
                "targetPlayerCount" to entity.targetPlayerCount.coerceIn(2, 32).toLong(),
                "roomiesRosterIds" to DomainUtils.parseIdList(entity.roomiesRosterIds).take(16),
                "calleRosterIds" to DomainUtils.parseIdList(entity.calleRosterIds).take(16),
                "roomiesWins" to entity.roomiesWins.coerceAtLeast(0).toLong(),
                "calleWins" to entity.calleWins.coerceAtLeast(0).toLong(),
                "championTeam" to entity.championTeam?.take(60),
                "championPlayerId" to entity.championPlayerId?.take(128),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            return raw.filterValues { it != null } as Map<String, Any>
        }
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreTournamentMatch(
    @DocumentId val id: String = "",
    val format: String = DomainUtils.FORMAT_KING_OF_COURT,
    val roundName: String = "",
    val roundOrder: Long = 0L,
    val player1Id: String? = null,
    val player2Id: String? = null,
    val winnerId: String? = null,
    val scoreSummary: String? = null,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(): TournamentMatchEntity = TournamentMatchEntity(
        id = id,
        format = format,
        roundName = roundName,
        roundOrder = roundOrder.toInt(),
        player1Id = player1Id,
        player2Id = player2Id,
        winnerId = winnerId,
        scoreSummary = scoreSummary,
        isCompleted = completed
    )

    companion object {
        fun fromEntityToCreateMap(entity: TournamentMatchEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "format" to entity.format.take(40).ifEmpty { DomainUtils.FORMAT_KING_OF_COURT },
                "roundName" to entity.roundName.take(80).ifEmpty { "Duelo" },
                "roundOrder" to entity.roundOrder.coerceAtLeast(0).toLong(),
                "player1Id" to entity.player1Id?.take(128),
                "player2Id" to entity.player2Id?.take(128),
                "winnerId" to entity.winnerId?.take(128),
                "scoreSummary" to entity.scoreSummary?.take(60),
                "completed" to entity.isCompleted,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            return raw.filterValues { it != null } as Map<String, Any>
        }

        fun fromEntityToUpdateMap(entity: TournamentMatchEntity): Map<String, Any> {
            val raw = mutableMapOf<String, Any?>(
                "format" to entity.format.take(40).ifEmpty { DomainUtils.FORMAT_KING_OF_COURT },
                "roundName" to entity.roundName.take(80).ifEmpty { "Duelo" },
                "roundOrder" to entity.roundOrder.coerceAtLeast(0).toLong(),
                "player1Id" to entity.player1Id?.take(128),
                "player2Id" to entity.player2Id?.take(128),
                "winnerId" to entity.winnerId?.take(128),
                "scoreSummary" to entity.scoreSummary?.take(60),
                "completed" to entity.isCompleted,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            return raw.filterValues { it != null } as Map<String, Any>
        }
    }
}
