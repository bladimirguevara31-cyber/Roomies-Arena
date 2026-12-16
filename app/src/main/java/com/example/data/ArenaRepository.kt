package com.example.data

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.util.UUID

data class BattleResultOutcome(
    val battleId: String,
    val winnerBeforeLevel: Int,
    val winnerAfterLevel: Int,
    val loserBeforeLevel: Int,
    val loserAfterLevel: Int,
    val winnerName: String,
    val xpGainedWinner: Int,
    val xpGainedLoser: Int
)

class ArenaRepository(
    private val context: Context,
    private val db: ArenaDatabase
) {
    private val fighterDao = db.fighterDao()
    private val gymDao = db.gymDao()
    private val battleDao = db.battleRecordDao()
    private val tournamentDao = db.tournamentDao()

    val fightersFlow: Flow<List<FighterEntity>> = fighterDao.observeAllFighters()
    val gymsFlow: Flow<List<GymEntity>> = gymDao.observeAllGyms()
    val battlesFlow: Flow<List<BattleRecordEntity>> = battleDao.observeAllBattles()
    val tournamentConfigFlow: Flow<TournamentConfigEntity?> = tournamentDao.observeConfig()
    val tournamentMatchesFlow: Flow<List<TournamentMatchEntity>> = tournamentDao.observeMatches()

    suspend fun ensureSeeded() {
        if (gymDao.countGyms() == 0) {
            val defaultGyms = listOf(
                GymEntity(
                    id = "gym_san_agustin",
                    name = "Gimnasio San Agustín - Hornos de Cal",
                    badgeName = "Medalla Hornos de Cal",
                    badgeCode = "CAL",
                    accentColorHex = 0xFF4C88FF,
                    createdAt = 1000L
                ),
                GymEntity(
                    id = "gym_el_valle",
                    name = "Gimnasio El Valle - La Ceibita",
                    badgeName = "Medalla La Ceibita",
                    badgeCode = "CEI",
                    accentColorHex = 0xFFFF0000,
                    createdAt = 2000L
                ),
                GymEntity(
                    id = "gym_chacao",
                    name = "Gimnasio Chacao",
                    badgeName = "Medalla Chacao",
                    badgeCode = "CHC",
                    accentColorHex = 0xFFFFFFFF,
                    createdAt = 3000L
                )
            )
            gymDao.insertAll(defaultGyms)
        }

        if (fighterDao.countFighters() == 0) {
            val defaultFighters = listOf(
                FighterEntity(
                    id = "fighter_dante",
                    name = "Dante \"Relámpago\"",
                    team = DomainUtils.TEAM_ROOMIES,
                    archetype = "Francotirador",
                    drawableResName = "img_fighter_dante_1797427269592",
                    filterMode = DomainUtils.FILTER_BW_EDITORIAL,
                    xp = 240,
                    level = DomainUtils.calculateLevel(240),
                    wins = 2,
                    losses = 1,
                    currentStreak = 1,
                    bestStreak = 2,
                    totalPointsScored = 28,
                    earnedBadgeIds = "gym_san_agustin",
                    createdAt = 1000L
                ),
                FighterEntity(
                    id = "fighter_kairo",
                    name = "Kairo \"Asfalto\"",
                    team = DomainUtils.TEAM_ROOMIES,
                    archetype = "Slasher",
                    drawableResName = "img_fighter_kairo_1797427269768",
                    filterMode = DomainUtils.FILTER_BW_EDITORIAL,
                    xp = 150,
                    level = DomainUtils.calculateLevel(150),
                    wins = 1,
                    losses = 0,
                    currentStreak = 1,
                    bestStreak = 1,
                    totalPointsScored = 11,
                    earnedBadgeIds = "",
                    createdAt = 2000L
                ),
                FighterEntity(
                    id = "fighter_vega",
                    name = "Vega \"Candado\"",
                    team = DomainUtils.TEAM_CALLE,
                    archetype = "Defensor",
                    drawableResName = "img_fighter_vega_1797427269385",
                    filterMode = DomainUtils.FILTER_BW_EDITORIAL,
                    xp = 300,
                    level = DomainUtils.calculateLevel(300),
                    wins = 2,
                    losses = 0,
                    currentStreak = 2,
                    bestStreak = 2,
                    totalPointsScored = 22,
                    earnedBadgeIds = "gym_el_valle",
                    createdAt = 3000L
                ),
                FighterEntity(
                    id = "fighter_morro",
                    name = "Morro \"99\"",
                    team = DomainUtils.TEAM_CALLE,
                    archetype = "All-Around",
                    drawableResName = "img_fighter_morro_1797427269832",
                    filterMode = DomainUtils.FILTER_BW_EDITORIAL,
                    xp = 130,
                    level = DomainUtils.calculateLevel(130),
                    wins = 1,
                    losses = 1,
                    currentStreak = 0,
                    bestStreak = 1,
                    totalPointsScored = 19,
                    earnedBadgeIds = "",
                    createdAt = 4000L
                )
            )
            fighterDao.insertAll(defaultFighters)
        }

        if (tournamentDao.getConfigOnce() == null) {
            tournamentDao.upsertConfig(
                TournamentConfigEntity(
                    id = 1,
                    format = DomainUtils.FORMAT_KING_OF_COURT,
                    roomiesRosterIds = "fighter_dante,fighter_kairo",
                    calleRosterIds = "fighter_vega,fighter_morro"
                )
            )
        }
    }

    suspend fun registerFighter(
        name: String,
        team: String,
        archetype: String,
        photoPath: String?,
        filterMode: String
    ): FighterEntity {
        val fighter = FighterEntity(
            id = "fighter_${UUID.randomUUID()}",
            name = name.trim(),
            team = team.trim().uppercase(),
            archetype = archetype,
            photoPath = photoPath,
            filterMode = filterMode,
            xp = 0,
            level = 1,
            createdAt = System.currentTimeMillis()
        )
        fighterDao.insertFighter(fighter)
        return fighter
    }

    suspend fun createGym(name: String, badgeName: String, badgeCode: String, accentHex: Long): GymEntity {
        val gym = GymEntity(
            id = "gym_${UUID.randomUUID()}",
            name = name.trim(),
            badgeName = badgeName.trim(),
            badgeCode = badgeCode.trim().uppercase().take(4),
            accentColorHex = accentHex,
            createdAt = System.currentTimeMillis()
        )
        gymDao.insertGym(gym)
        return gym
    }

    suspend fun recordBattleResult(
        gym: GymEntity,
        player1Id: String,
        player2Id: String,
        winnerId: String,
        hpLimit: Int,
        winnerRemainingHp: Int,
        p1PointsScored: Int,
        p2PointsScored: Int,
        p1Fouls: Int,
        p2Fouls: Int,
        battleLogLines: List<String>,
        tournamentMatchId: String? = null
    ): BattleResultOutcome? {
        return db.withTransaction {
            val p1 = fighterDao.getFighterById(player1Id) ?: return@withTransaction null
            val p2 = fighterDao.getFighterById(player2Id) ?: return@withTransaction null
            val winner = if (winnerId == p1.id) p1 else p2
            val loser = if (winnerId == p1.id) p2 else p1

            val winnerPoints = if (winner.id == p1.id) p1PointsScored else p2PointsScored
            val loserPoints = if (loser.id == p1.id) p1PointsScored else p2PointsScored

            val newWinnerXp = winner.xp + DomainUtils.XP_WIN
            val newWinnerLevel = DomainUtils.calculateLevel(newWinnerXp)
            val newWinnerStreak = winner.currentStreak + 1
            val updatedWinner = winner.copy(
                xp = newWinnerXp,
                level = newWinnerLevel,
                wins = winner.wins + 1,
                currentStreak = newWinnerStreak,
                bestStreak = maxOf(winner.bestStreak, newWinnerStreak),
                totalPointsScored = winner.totalPointsScored + winnerPoints
            )

            val newLoserXp = loser.xp + DomainUtils.XP_LOSS
            val newLoserLevel = DomainUtils.calculateLevel(newLoserXp)
            val updatedLoser = loser.copy(
                xp = newLoserXp,
                level = newLoserLevel,
                losses = loser.losses + 1,
                currentStreak = 0,
                totalPointsScored = loser.totalPointsScored + loserPoints
            )

            fighterDao.updateFighter(updatedWinner)
            fighterDao.updateFighter(updatedLoser)

            val battleId = "battle_${UUID.randomUUID()}"
            battleDao.insertBattle(
                BattleRecordEntity(
                    id = battleId,
                    gymId = gym.id,
                    gymName = gym.name,
                    player1Id = p1.id,
                    player1Name = p1.name,
                    player1Team = p1.team,
                    player2Id = p2.id,
                    player2Name = p2.name,
                    player2Team = p2.team,
                    winnerId = winner.id,
                    winnerName = winner.name,
                    winnerTeam = winner.team,
                    hpLimit = hpLimit,
                    winnerRemainingHp = winnerRemainingHp,
                    player1Fouls = p1Fouls,
                    player2Fouls = p2Fouls,
                    tournamentMatchId = tournamentMatchId,
                    battleLogSummary = battleLogLines.take(12).joinToString("\n"),
                    timestamp = System.currentTimeMillis()
                )
            )

            if (tournamentMatchId != null) {
                advanceTournamentMatch(
                    matchId = tournamentMatchId,
                    winner = updatedWinner,
                    loserId = updatedLoser.id,
                    scoreSummary = "$hpLimit-${(hpLimit - winnerRemainingHp).coerceAtLeast(0)}"
                )
            }

            BattleResultOutcome(
                battleId = battleId,
                winnerBeforeLevel = winner.level,
                winnerAfterLevel = newWinnerLevel,
                loserBeforeLevel = loser.level,
                loserAfterLevel = newLoserLevel,
                winnerName = winner.name,
                xpGainedWinner = DomainUtils.XP_WIN,
                xpGainedLoser = DomainUtils.XP_LOSS
            )
        }
    }

    suspend fun awardGymBadge(fighterId: String, gymId: String) {
        val fighter = fighterDao.getFighterById(fighterId) ?: return
        val currentBadges = DomainUtils.parseBadgeIds(fighter.earnedBadgeIds)
        if (!currentBadges.contains(gymId)) {
            val updated = fighter.copy(
                earnedBadgeIds = DomainUtils.joinBadgeIds(currentBadges + gymId)
            )
            fighterDao.updateFighter(updated)
        }
    }

    suspend fun saveTournamentSetup(
        format: String,
        roomiesRosterIds: List<String>,
        calleRosterIds: List<String>
    ) {
        db.withTransaction {
            val cfg = TournamentConfigEntity(
                id = 1,
                format = format,
                roomiesRosterIds = roomiesRosterIds.joinToString(","),
                calleRosterIds = calleRosterIds.joinToString(","),
                roomiesWins = 0,
                calleWins = 0,
                championTeam = null,
                championPlayerId = null
            )
            tournamentDao.upsertConfig(cfg)
            tournamentDao.clearMatches()

            if (roomiesRosterIds.isNotEmpty() && calleRosterIds.isNotEmpty()) {
                if (format == DomainUtils.FORMAT_KING_OF_COURT) {
                    tournamentDao.insertMatch(
                        TournamentMatchEntity(
                            id = "tm_kotc_1",
                            format = format,
                            roundName = "Rey de Cancha • Duelo #1",
                            roundOrder = 1,
                            player1Id = roomiesRosterIds.first(),
                            player2Id = calleRosterIds.first()
                        )
                    )
                } else {
                    // Direct 1vs1 Elimination Bracket: 4 Quarterfinals (Roomies[i] vs Calle[i]), 2 Semifinals, 1 Final
                    val pairCount = minOf(roomiesRosterIds.size, calleRosterIds.size).coerceAtMost(4)
                    val matches = mutableListOf<TournamentMatchEntity>()
                    for (i in 0 until pairCount) {
                        matches.add(
                            TournamentMatchEntity(
                                id = "tm_qf_${i + 1}",
                                format = format,
                                roundName = if (pairCount > 2) "Cuartos ${i + 1}" else "Semifinal ${i + 1}",
                                roundOrder = i + 1,
                                player1Id = roomiesRosterIds[i],
                                player2Id = calleRosterIds[i]
                            )
                        )
                    }
                    if (pairCount >= 3) {
                        matches.add(
                            TournamentMatchEntity(
                                id = "tm_sf_1",
                                format = format,
                                roundName = "Semifinal 1",
                                roundOrder = 5,
                                player1Id = null,
                                player2Id = null
                            )
                        )
                        matches.add(
                            TournamentMatchEntity(
                                id = "tm_sf_2",
                                format = format,
                                roundName = "Semifinal 2",
                                roundOrder = 6,
                                player1Id = null,
                                player2Id = null
                            )
                        )
                    }
                    if (pairCount >= 2) {
                        matches.add(
                            TournamentMatchEntity(
                                id = "tm_final",
                                format = format,
                                roundName = "GRAN FINAL",
                                roundOrder = 7,
                                player1Id = null,
                                player2Id = null
                            )
                        )
                    }
                    tournamentDao.insertMatches(matches)
                }
            }
        }
    }

    private suspend fun advanceTournamentMatch(
        matchId: String,
        winner: FighterEntity,
        loserId: String,
        scoreSummary: String
    ) {
        val config = tournamentDao.getConfigOnce() ?: return
        val matches = tournamentDao.getMatchesOnce().toMutableList()
        val matchIdx = matches.indexOfFirst { it.id == matchId }
        if (matchIdx == -1) return

        val completedMatch = matches[matchIdx].copy(
            winnerId = winner.id,
            scoreSummary = scoreSummary,
            isCompleted = true
        )
        tournamentDao.insertMatch(completedMatch)
        matches[matchIdx] = completedMatch

        val roomiesIds = DomainUtils.parseIdList(config.roomiesRosterIds)
        val calleIds = DomainUtils.parseIdList(config.calleRosterIds)
        val winnerIsRoomies = roomiesIds.contains(winner.id) || winner.team == DomainUtils.TEAM_ROOMIES
        val newRoomiesWins = config.roomiesWins + if (winnerIsRoomies) 1 else 0
        val newCalleWins = config.calleWins + if (!winnerIsRoomies) 1 else 0

        if (config.format == DomainUtils.FORMAT_KING_OF_COURT) {
            val eliminatedIds = matches.filter { it.isCompleted }.mapNotNull { m ->
                if (m.winnerId == m.player1Id) m.player2Id else m.player1Id
            }.toSet() + loserId

            val nextRoomies = roomiesIds.firstOrNull { !eliminatedIds.contains(it) }
            val nextCalle = calleIds.firstOrNull { !eliminatedIds.contains(it) }

            val nextP1 = if (roomiesIds.contains(winner.id)) winner.id else nextRoomies
            val nextP2 = if (calleIds.contains(winner.id)) winner.id else nextCalle

            if (nextP1 == null || nextP2 == null) {
                val champTeam = if (nextP2 == null) DomainUtils.TEAM_ROOMIES else DomainUtils.TEAM_CALLE
                tournamentDao.upsertConfig(
                    config.copy(
                        roomiesWins = newRoomiesWins,
                        calleWins = newCalleWins,
                        championTeam = champTeam,
                        championPlayerId = winner.id
                    )
                )
            } else {
                tournamentDao.upsertConfig(
                    config.copy(roomiesWins = newRoomiesWins, calleWins = newCalleWins)
                )
                val nextOrder = (matches.maxOfOrNull { it.roundOrder } ?: 1) + 1
                tournamentDao.insertMatch(
                    TournamentMatchEntity(
                        id = "tm_kotc_$nextOrder",
                        format = config.format,
                        roundName = "Rey de Cancha • Duelo #$nextOrder",
                        roundOrder = nextOrder,
                        player1Id = nextP1,
                        player2Id = nextP2
                    )
                )
            }
        } else {
            // Bracket 1v1 progression
            when (matchId) {
                "tm_qf_1" -> {
                    val target = if (matches.any { it.id == "tm_sf_1" }) "tm_sf_1" else "tm_final"
                    matches.find { it.id == target }?.let {
                        tournamentDao.insertMatch(it.copy(player1Id = winner.id))
                    }
                }
                "tm_qf_2" -> {
                    val target = if (matches.any { it.id == "tm_sf_1" }) "tm_sf_1" else "tm_final"
                    matches.find { it.id == target }?.let {
                        tournamentDao.insertMatch(it.copy(player2Id = winner.id))
                    }
                }
                "tm_qf_3" -> {
                    matches.find { it.id == "tm_sf_2" }?.let {
                        tournamentDao.insertMatch(it.copy(player1Id = winner.id))
                    }
                }
                "tm_qf_4" -> {
                    matches.find { it.id == "tm_sf_2" }?.let {
                        tournamentDao.insertMatch(it.copy(player2Id = winner.id))
                    }
                }
                "tm_sf_1" -> {
                    matches.find { it.id == "tm_final" }?.let {
                        tournamentDao.insertMatch(it.copy(player1Id = winner.id))
                    }
                }
                "tm_sf_2" -> {
                    matches.find { it.id == "tm_final" }?.let {
                        tournamentDao.insertMatch(it.copy(player2Id = winner.id))
                    }
                }
            }

            val isFinal = matchId == "tm_final" || matches.none { !it.isCompleted && it.id != matchId }
            tournamentDao.upsertConfig(
                config.copy(
                    roomiesWins = newRoomiesWins,
                    calleWins = newCalleWins,
                    championTeam = if (isFinal) winner.team else config.championTeam,
                    championPlayerId = if (isFinal) winner.id else config.championPlayerId
                )
            )
        }
    }

    suspend fun exportBackupJson(): String {
        val payload = BackupPayload(
            fighters = fighterDao.getAllFightersOnce(),
            gyms = gymDao.getAllGymsOnce(),
            battles = battleDao.getAllBattlesOnce(),
            tournamentConfig = tournamentDao.getConfigOnce(),
            tournamentMatches = tournamentDao.getMatchesOnce()
        )
        return BackupManager.exportToJson(context, payload)
    }

    suspend fun importBackupJson(jsonStr: String) {
        val payload = BackupManager.importFromJson(context, jsonStr)
        db.withTransaction {
            fighterDao.deleteAll()
            gymDao.deleteAll()
            battleDao.deleteAll()
            tournamentDao.clearMatches()
            tournamentDao.clearConfig()

            if (payload.gyms.isNotEmpty()) gymDao.insertAll(payload.gyms)
            if (payload.fighters.isNotEmpty()) fighterDao.insertAll(payload.fighters)
            if (payload.battles.isNotEmpty()) battleDao.insertAll(payload.battles)
            payload.tournamentConfig?.let { tournamentDao.upsertConfig(it) }
            if (payload.tournamentMatches.isNotEmpty()) tournamentDao.insertMatches(payload.tournamentMatches)
        }
    }
}
