package com.example.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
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
    private val db: ArenaDatabase,
    private val storageService: StorageService = HybridStorageService(context, db),
    private val firestoreSync: FirestoreSyncRepository? = null
) {
    private val fighterDao = db.fighterDao()
    private val gymDao = db.gymDao()
    private val battleDao = db.battleRecordDao()
    private val tournamentDao = db.tournamentDao()

    val cloudConfigFlow: StateFlow<CloudConfig> = storageService.cloudConfig
    val fightersFlow: Flow<List<FighterEntity>> = storageService.fightersFlow
    val gymsFlow: Flow<List<GymEntity>> = storageService.gymsFlow
    val battlesFlow: Flow<List<BattleRecordEntity>> = storageService.battlesFlow
    val tournamentConfigFlow: Flow<TournamentConfigEntity?> = storageService.tournamentConfigFlow
    val tournamentMatchesFlow: Flow<List<TournamentMatchEntity>> = storageService.tournamentMatchesFlow

    suspend fun processFighterPhoto(sourceUri: Uri, filterMode: String): String? {
        return ImageProcessor.processAndSaveFighterPhoto(context, sourceUri, filterMode)
    }

    suspend fun reprocessFighterPhoto(rawSourceUri: Uri, filterMode: String): String? {
        return ImageProcessor.reprocessExistingFile(context, rawSourceUri, filterMode)
    }

    suspend fun bootstrapCloudOrSeed(): Result<String> {
        ensureSeeded()
        val sync = firestoreSync ?: return Result.success("Modo local activo.")
        val remoteCheck = sync.hasRemoteGyms()
        return remoteCheck.fold(
            onSuccess = { hasRemote ->
                if (!hasRemote) {
                    sync.pushFullSnapshot(
                        fighters = fighterDao.getAllFightersOnce(),
                        gyms = gymDao.getAllGymsOnce(),
                        battles = battleDao.getAllBattlesOnce(),
                        tournamentConfig = tournamentDao.getConfigOnce(),
                        tournamentMatches = tournamentDao.getMatchesOnce()
                    )
                } else {
                    Result.success("Sincronizado en tiempo real con Firebase Firestore.")
                }
            },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun applyRemoteFighters(remote: List<FighterEntity>) {
        if (remote.isEmpty()) return
        db.withTransaction {
            val localById = fighterDao.getAllFightersOnce().associateBy { it.id }
            val merged = remote.map { item ->
                // Preserve local absolute photo file path if cloud entry doesn't carry one
                val localPhoto = localById[item.id]?.photoPath
                if (item.photoPath.isNullOrBlank() && !localPhoto.isNullOrBlank()) {
                    item.copy(photoPath = localPhoto)
                } else {
                    item
                }
            }
            fighterDao.deleteAll()
            fighterDao.insertAll(merged)
        }
    }

    suspend fun applyRemoteGyms(remote: List<GymEntity>) {
        if (remote.isEmpty()) return
        db.withTransaction {
            gymDao.deleteAll()
            gymDao.insertAll(remote)
        }
    }

    suspend fun applyRemoteBattles(remote: List<BattleRecordEntity>) {
        db.withTransaction {
            battleDao.deleteAll()
            if (remote.isNotEmpty()) battleDao.insertAll(remote)
        }
    }

    suspend fun applyRemoteTournamentConfig(remote: TournamentConfigEntity?) {
        if (remote == null) return
        tournamentDao.upsertConfig(remote)
    }

    suspend fun applyRemoteTournamentMatches(remote: List<TournamentMatchEntity>) {
        db.withTransaction {
            tournamentDao.clearMatches()
            if (remote.isNotEmpty()) tournamentDao.insertMatches(remote)
        }
    }

    suspend fun ensureSeeded() {
        if (gymDao.countGyms() == 0) {
            val defaultGyms = listOf(
                GymEntity(
                    id = "gym_san_agustin",
                    name = "Gimnasio San Agustín - Hornos de Cal",
                    badgeName = "Medalla Hornos de Cal",
                    badgeCode = "CAL",
                    accentColorHex = 0xFF2563EB,
                    createdAt = 1000L
                ),
                GymEntity(
                    id = "gym_el_valle",
                    name = "Gimnasio El Valle - La Ceibita",
                    badgeName = "Medalla La Ceibita",
                    badgeCode = "CEI",
                    accentColorHex = 0xFFEF4444,
                    createdAt = 2000L
                ),
                GymEntity(
                    id = "gym_chacao",
                    name = "Gimnasio Chacao",
                    badgeName = "Medalla Chacao",
                    badgeCode = "CHC",
                    accentColorHex = 0xFFF8FAFC,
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
                    xp = 320,
                    level = DomainUtils.calculateLevel(320),
                    wins = 3,
                    losses = 1,
                    currentStreak = 2,
                    bestStreak = 2,
                    totalPointsScored = 39,
                    pointsOf1 = 15,
                    pointsOf2 = 12,
                    totalFouls = 3,
                    pointsDifferential = 11,
                    triplesMade = 9,
                    knockoutWins = 1,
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
                    xp = 210,
                    level = DomainUtils.calculateLevel(210),
                    wins = 2,
                    losses = 1,
                    currentStreak = 1,
                    bestStreak = 2,
                    totalPointsScored = 25,
                    pointsOf1 = 17,
                    pointsOf2 = 4,
                    totalFouls = 4,
                    pointsDifferential = 5,
                    triplesMade = 3,
                    knockoutWins = 0,
                    earnedBadgeIds = "",
                    createdAt = 2000L
                ),
                FighterEntity(
                    id = "fighter_santi",
                    name = "Santi \"Cobra\"",
                    team = DomainUtils.TEAM_ROOMIES,
                    archetype = "All-Around",
                    drawableResName = null,
                    filterMode = DomainUtils.FILTER_BW_EDITORIAL,
                    xp = 150,
                    level = DomainUtils.calculateLevel(150),
                    wins = 1,
                    losses = 0,
                    currentStreak = 1,
                    bestStreak = 1,
                    totalPointsScored = 14,
                    pointsOf1 = 8,
                    pointsOf2 = 3,
                    totalFouls = 1,
                    pointsDifferential = 4,
                    triplesMade = 5,
                    knockoutWins = 0,
                    earnedBadgeIds = "",
                    createdAt = 2500L
                ),
                FighterEntity(
                    id = "fighter_vega",
                    name = "Vega \"Candado\"",
                    team = DomainUtils.TEAM_CALLE,
                    archetype = "Defensor",
                    drawableResName = "img_fighter_vega_1797427269385",
                    filterMode = DomainUtils.FILTER_BW_EDITORIAL,
                    xp = 350,
                    level = DomainUtils.calculateLevel(350),
                    wins = 3,
                    losses = 0,
                    currentStreak = 3,
                    bestStreak = 3,
                    totalPointsScored = 33,
                    pointsOf1 = 19,
                    pointsOf2 = 7,
                    totalFouls = 2,
                    pointsDifferential = 14,
                    triplesMade = 4,
                    knockoutWins = 1,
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
                    xp = 180,
                    level = DomainUtils.calculateLevel(180),
                    wins = 1,
                    losses = 2,
                    currentStreak = 0,
                    bestStreak = 1,
                    totalPointsScored = 24,
                    pointsOf1 = 12,
                    pointsOf2 = 6,
                    totalFouls = 6,
                    pointsDifferential = -4,
                    triplesMade = 6,
                    knockoutWins = 0,
                    earnedBadgeIds = "",
                    createdAt = 4000L
                ),
                FighterEntity(
                    id = "fighter_rocco",
                    name = "Rocco \"Muralla\"",
                    team = DomainUtils.TEAM_CALLE,
                    archetype = "Defensor",
                    drawableResName = null,
                    filterMode = DomainUtils.FILTER_BW_EDITORIAL,
                    xp = 110,
                    level = DomainUtils.calculateLevel(110),
                    wins = 1,
                    losses = 1,
                    currentStreak = 0,
                    bestStreak = 1,
                    totalPointsScored = 12,
                    pointsOf1 = 10,
                    pointsOf2 = 1,
                    totalFouls = 5,
                    pointsDifferential = -2,
                    triplesMade = 2,
                    knockoutWins = 0,
                    earnedBadgeIds = "",
                    createdAt = 4500L
                )
            )
            fighterDao.insertAll(defaultFighters)
        }

        if (battleDao.getAllBattlesOnce().isEmpty()) {
            val now = System.currentTimeMillis()
            val sampleBattles = listOf(
                BattleRecordEntity(
                    id = "seed_battle_1",
                    gymId = "gym_san_agustin",
                    gymName = "Gimnasio San Agustín - Hornos de Cal",
                    gameMode = DomainUtils.MODE_1V1,
                    player1Id = "fighter_dante",
                    player1Name = "Dante \"Relámpago\"",
                    player1Team = DomainUtils.TEAM_ROOMIES,
                    player2Id = "fighter_morro",
                    player2Name = "Morro \"99\"",
                    player2Team = DomainUtils.TEAM_CALLE,
                    winnerId = "fighter_dante",
                    winnerName = "Dante \"Relámpago\"",
                    winnerTeam = DomainUtils.TEAM_ROOMIES,
                    hpLimit = 11,
                    winnerRemainingHp = 4,
                    player1Fouls = 1,
                    player2Fouls = 2,
                    battleLogSummary = "> [Dante] K.O. con tiro de 2 pts.",
                    playerStatsJson = PlayerMatchStat.listToJson(
                        listOf(
                            PlayerMatchStat("fighter_dante", "Dante \"Relámpago\"", DomainUtils.TEAM_ROOMIES, 5, 3, 11, 1, 4, true),
                            PlayerMatchStat("fighter_morro", "Morro \"99\"", DomainUtils.TEAM_CALLE, 3, 2, 7, 2, -4, false)
                        )
                    ),
                    timestamp = now - 86_400_000L
                ),
                BattleRecordEntity(
                    id = "seed_battle_2",
                    gymId = "gym_el_valle",
                    gymName = "Gimnasio El Valle - La Ceibita",
                    gameMode = DomainUtils.MODE_2V2,
                    player1Id = "fighter_vega",
                    player1Name = "TEAM CALLE (2v2)",
                    player1Team = DomainUtils.TEAM_CALLE,
                    player2Id = "fighter_kairo",
                    player2Name = "TEAM ROOMIES (2v2)",
                    player2Team = DomainUtils.TEAM_ROOMIES,
                    winnerId = "fighter_vega",
                    winnerName = "TEAM CALLE",
                    winnerTeam = DomainUtils.TEAM_CALLE,
                    hpLimit = 15,
                    winnerRemainingHp = 3,
                    player1Fouls = 2,
                    player2Fouls = 3,
                    battleLogSummary = "> Duelo 2vs2 cerrado 15-12.",
                    playerStatsJson = PlayerMatchStat.listToJson(
                        listOf(
                            PlayerMatchStat("fighter_vega", "Vega \"Candado\"", DomainUtils.TEAM_CALLE, 5, 2, 9, 1, 3, true),
                            PlayerMatchStat("fighter_rocco", "Rocco \"Muralla\"", DomainUtils.TEAM_CALLE, 4, 1, 6, 1, 3, true),
                            PlayerMatchStat("fighter_kairo", "Kairo \"Asfalto\"", DomainUtils.TEAM_ROOMIES, 6, 1, 8, 2, -3, false),
                            PlayerMatchStat("fighter_dante", "Dante \"Relámpago\"", DomainUtils.TEAM_ROOMIES, 2, 1, 4, 1, -3, false)
                        )
                    ),
                    timestamp = now - 43_200_000L
                )
            )
            battleDao.insertAll(sampleBattles)
        }

        if (tournamentDao.getConfigOnce() == null) {
            tournamentDao.upsertConfig(
                TournamentConfigEntity(
                    id = 1,
                    format = DomainUtils.FORMAT_KING_OF_COURT,
                    roomiesRosterIds = "fighter_dante,fighter_kairo,fighter_santi",
                    calleRosterIds = "fighter_vega,fighter_morro,fighter_rocco"
                )
            )
        }
    }

    fun updateCloudConfig(config: CloudConfig) {
        storageService.updateCloudConfig(config)
    }

    suspend fun syncToCloudNow(): Result<String> {
        val sync = firestoreSync
        if (sync != null) {
            return sync.pushFullSnapshot(
                fighters = fighterDao.getAllFightersOnce(),
                gyms = gymDao.getAllGymsOnce(),
                battles = battleDao.getAllBattlesOnce(),
                tournamentConfig = tournamentDao.getConfigOnce(),
                tournamentMatches = tournamentDao.getMatchesOnce()
            )
        }
        val json = exportBackupJson()
        return storageService.syncWithCloud(json)
    }

    suspend fun pullAndRestoreFromCloud(): Result<String> {
        val sync = firestoreSync
        if (sync != null) {
            return sync.pullFullSnapshot().mapCatching { payload ->
                if (payload.gyms.isEmpty() && payload.fighters.isEmpty()) {
                    "No se encontraron datos en Firebase Firestore aún."
                } else {
                    applyRemoteGyms(payload.gyms)
                    applyRemoteFighters(payload.fighters)
                    applyRemoteBattles(payload.battles)
                    applyRemoteTournamentConfig(payload.tournamentConfig)
                    applyRemoteTournamentMatches(payload.tournamentMatches)
                    "Datos descargados desde Firebase Firestore."
                }
            }
        }
        val res = storageService.pullFromCloud()
        return res.mapCatching { json ->
            if (json.isNullOrBlank()) {
                "No se encontró respaldo remoto aún."
            } else {
                importBackupJson(json)
                "Datos sincronizados desde la nube."
            }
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
        firestoreSync?.upsertFighter(fighter, isUpdate = false)
        maybeAutoSync()
        return fighter
    }

    suspend fun deleteFighter(fighterId: String): Result<Unit> {
        fighterDao.deleteFighterById(fighterId)
        val cloudResult = firestoreSync?.deleteFighter(fighterId) ?: Result.success(Unit)
        maybeAutoSync()
        return cloudResult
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
        firestoreSync?.upsertGym(gym, isUpdate = false)
        maybeAutoSync()
        return gym
    }

    suspend fun recordBattleResult(
        gym: GymEntity,
        player1Id: String,
        player2Id: String,
        winnerId: String,
        hpLimit: Int,
        winnerRemainingHp: Int,
        p1Pts1Count: Int,
        p1Pts2Count: Int,
        p2Pts1Count: Int,
        p2Pts2Count: Int,
        p1Fouls: Int,
        p2Fouls: Int,
        battleLogLines: List<String>,
        tournamentMatchId: String? = null
    ): BattleResultOutcome? {
        val outcome = db.withTransaction {
            val p1 = fighterDao.getFighterById(player1Id) ?: return@withTransaction null
            val p2 = fighterDao.getFighterById(player2Id) ?: return@withTransaction null
            val winner = if (winnerId == p1.id) p1 else p2
            val loser = if (winnerId == p1.id) p2 else p1

            val p1Total = p1Pts1Count + p1Pts2Count * 2
            val p2Total = p2Pts1Count + p2Pts2Count * 2
            val p1Diff = p1Total - p2Total
            val p2Diff = p2Total - p1Total

            val winnerPts1 = if (winner.id == p1.id) p1Pts1Count else p2Pts1Count
            val winnerPts2 = if (winner.id == p1.id) p1Pts2Count else p2Pts2Count
            val winnerFouls = if (winner.id == p1.id) p1Fouls else p2Fouls
            val winnerTotal = if (winner.id == p1.id) p1Total else p2Total
            val winnerDiff = if (winner.id == p1.id) p1Diff else p2Diff

            val loserPts1 = if (loser.id == p1.id) p1Pts1Count else p2Pts1Count
            val loserPts2 = if (loser.id == p1.id) p1Pts2Count else p2Pts2Count
            val loserFouls = if (loser.id == p1.id) p1Fouls else p2Fouls
            val loserTotal = if (loser.id == p1.id) p1Total else p2Total
            val loserDiff = if (loser.id == p1.id) p1Diff else p2Diff

            val newWinnerXp = winner.xp + DomainUtils.XP_WIN
            val newWinnerLevel = DomainUtils.calculateLevel(newWinnerXp)
            val newWinnerStreak = winner.currentStreak + 1
            val updatedWinner = winner.copy(
                xp = newWinnerXp,
                level = newWinnerLevel,
                wins = winner.wins + 1,
                currentStreak = newWinnerStreak,
                bestStreak = maxOf(winner.bestStreak, newWinnerStreak),
                totalPointsScored = winner.totalPointsScored + winnerTotal,
                pointsOf1 = winner.pointsOf1 + winnerPts1,
                pointsOf2 = winner.pointsOf2 + winnerPts2,
                totalFouls = winner.totalFouls + winnerFouls,
                pointsDifferential = winner.pointsDifferential + winnerDiff
            )

            val newLoserXp = loser.xp + DomainUtils.XP_LOSS
            val newLoserLevel = DomainUtils.calculateLevel(newLoserXp)
            val updatedLoser = loser.copy(
                xp = newLoserXp,
                level = newLoserLevel,
                losses = loser.losses + 1,
                currentStreak = 0,
                totalPointsScored = loser.totalPointsScored + loserTotal,
                pointsOf1 = loser.pointsOf1 + loserPts1,
                pointsOf2 = loser.pointsOf2 + loserPts2,
                totalFouls = loser.totalFouls + loserFouls,
                pointsDifferential = loser.pointsDifferential + loserDiff
            )

            fighterDao.updateFighter(updatedWinner)
            fighterDao.updateFighter(updatedLoser)

            val stats = listOf(
                PlayerMatchStat(p1.id, p1.name, p1.team, p1Pts1Count, p1Pts2Count, p1Total, p1Fouls, p1Diff, winner.id == p1.id),
                PlayerMatchStat(p2.id, p2.name, p2.team, p2Pts1Count, p2Pts2Count, p2Total, p2Fouls, p2Diff, winner.id == p2.id)
            )

            val battleId = "battle_${UUID.randomUUID()}"
            battleDao.insertBattle(
                BattleRecordEntity(
                    id = battleId,
                    gymId = gym.id,
                    gymName = gym.name,
                    gameMode = DomainUtils.MODE_1V1,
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
                    playerStatsJson = PlayerMatchStat.listToJson(stats),
                    timestamp = System.currentTimeMillis()
                )
            )

            if (tournamentMatchId != null) {
                val winnerScore = maxOf(p1Total, p2Total)
                val loserScore = minOf(p1Total, p2Total)
                val summary = if (winnerScore > 0 || loserScore > 0) {
                    "$winnerScore-$loserScore"
                } else {
                    "$hpLimit-${(hpLimit - winnerRemainingHp).coerceAtLeast(0)}"
                }
                advanceTournamentMatch(
                    matchId = tournamentMatchId,
                    winner = updatedWinner,
                    loserId = updatedLoser.id,
                    scoreSummary = summary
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
        firestoreSync?.let { sync ->
            val p1After = fighterDao.getFighterById(player1Id)
            val p2After = fighterDao.getFighterById(player2Id)
            if (p1After != null) sync.upsertFighter(p1After, isUpdate = true)
            if (p2After != null) sync.upsertFighter(p2After, isUpdate = true)
            outcome?.let { out ->
                battleDao.getAllBattlesOnce().find { it.id == out.battleId }?.let { rec ->
                    sync.createBattle(rec)
                }
            }
            if (tournamentMatchId != null) {
                tournamentDao.getConfigOnce()?.let { sync.upsertTournamentConfig(it) }
                tournamentDao.getMatchesOnce().forEach { sync.upsertTournamentMatch(it) }
            }
        }
        maybeAutoSync()
        return outcome
    }

    /**
     * Records multi-player match results for 2vs2, 3vs3, Triples, and Knockout modes,
     * updating each participant's historical stats, XP, levels, and match history.
     */
    suspend fun recordMultiPlayerMatch(
        gym: GymEntity,
        gameMode: String,
        teamALabel: String,
        teamBLabel: String,
        winnerTeamLabel: String,
        targetScore: Int,
        margin: Int,
        playerStats: List<PlayerMatchStat>,
        triplesCountByPlayer: Map<String, Int> = emptyMap(),
        knockoutChampionId: String? = null,
        summaryLog: String
    ): String {
        val battleId = "battle_${UUID.randomUUID()}"
        db.withTransaction {
            for (stat in playerStats) {
                val fighter = fighterDao.getFighterById(stat.playerId) ?: continue
                val xpGain = if (stat.won) DomainUtils.XP_WIN else DomainUtils.XP_LOSS
                val newXp = fighter.xp + xpGain
                val newLevel = DomainUtils.calculateLevel(newXp)
                val newStreak = if (stat.won) fighter.currentStreak + 1 else 0
                val extraTriples = triplesCountByPlayer[fighter.id] ?: 0
                val extraKoWin = if (knockoutChampionId == fighter.id) 1 else 0

                fighterDao.updateFighter(
                    fighter.copy(
                        xp = newXp,
                        level = newLevel,
                        wins = fighter.wins + if (stat.won) 1 else 0,
                        losses = fighter.losses + if (!stat.won) 1 else 0,
                        currentStreak = newStreak,
                        bestStreak = maxOf(fighter.bestStreak, newStreak),
                        totalPointsScored = fighter.totalPointsScored + stat.totalPts,
                        pointsOf1 = fighter.pointsOf1 + stat.pts1,
                        pointsOf2 = fighter.pointsOf2 + stat.pts2,
                        totalFouls = fighter.totalFouls + stat.fouls,
                        pointsDifferential = fighter.pointsDifferential + stat.plusMinus,
                        triplesMade = fighter.triplesMade + extraTriples,
                        knockoutWins = fighter.knockoutWins + extraKoWin
                    )
                )
            }

            val firstSide = playerStats.firstOrNull()
            val secondSide = playerStats.lastOrNull()
            val winnerSide = playerStats.firstOrNull { it.won }
            val teamAFouls = playerStats.filter { it.team == teamALabel }.sumOf { it.fouls }
            val teamBFouls = playerStats.filter { it.team == teamBLabel }.sumOf { it.fouls }

            battleDao.insertBattle(
                BattleRecordEntity(
                    id = battleId,
                    gymId = gym.id,
                    gymName = gym.name,
                    gameMode = gameMode,
                    player1Id = firstSide?.playerId ?: "",
                    player1Name = teamALabel,
                    player1Team = teamALabel,
                    player2Id = secondSide?.playerId ?: "",
                    player2Name = teamBLabel,
                    player2Team = teamBLabel,
                    winnerId = winnerSide?.playerId ?: "",
                    winnerName = winnerTeamLabel,
                    winnerTeam = winnerTeamLabel,
                    hpLimit = targetScore,
                    winnerRemainingHp = margin.coerceAtLeast(0),
                    player1Fouls = teamAFouls,
                    player2Fouls = teamBFouls,
                    battleLogSummary = summaryLog,
                    playerStatsJson = PlayerMatchStat.listToJson(playerStats),
                    timestamp = System.currentTimeMillis()
                )
            )
        }
        firestoreSync?.let { sync ->
            playerStats.map { it.playerId }.distinct().forEach { pid ->
                fighterDao.getFighterById(pid)?.let { sync.upsertFighter(it, isUpdate = true) }
            }
            battleDao.getAllBattlesOnce().find { it.id == battleId }?.let { sync.createBattle(it) }
        }
        maybeAutoSync()
        return battleId
    }

    suspend fun awardGymBadge(fighterId: String, gymId: String) {
        val fighter = fighterDao.getFighterById(fighterId) ?: return
        val currentBadges = DomainUtils.parseBadgeIds(fighter.earnedBadgeIds)
        if (!currentBadges.contains(gymId)) {
            val updated = fighter.copy(
                earnedBadgeIds = DomainUtils.joinBadgeIds(currentBadges + gymId)
            )
            fighterDao.updateFighter(updated)
            firestoreSync?.upsertFighter(updated, isUpdate = true)
            maybeAutoSync()
        }
    }

    suspend fun saveTournamentSetup(
        format: String,
        roomiesRosterIds: List<String>,
        calleRosterIds: List<String>,
        tournamentName: String? = null,
        targetPlayerCount: Int? = null
    ) {
        db.withTransaction {
            val prev = tournamentDao.getConfigOnce()
            val resolvedName = tournamentName?.trim()?.take(80)?.takeIf { it.isNotEmpty() }
                ?: prev?.tournamentName?.takeIf { it.isNotBlank() }
                ?: "Copa Roomies Arena"
            val resolvedCount = (targetPlayerCount ?: (roomiesRosterIds.size + calleRosterIds.size))
                .coerceIn(2, 32)
            val cfg = TournamentConfigEntity(
                id = 1,
                format = format,
                tournamentName = resolvedName,
                targetPlayerCount = resolvedCount,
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
        firestoreSync?.let { sync ->
            tournamentDao.getConfigOnce()?.let { sync.upsertTournamentConfig(it) }
            sync.clearTournamentMatches()
            tournamentDao.getMatchesOnce().forEach { sync.upsertTournamentMatch(it) }
        }
        maybeAutoSync()
    }

    suspend fun saveGroupTournamentSetup(
        groups: Map<String, List<String>>,
        tournamentName: String? = null,
        targetPlayerCount: Int? = null
    ) {
        val orderedGroups = GroupTournamentLogic.GROUP_LETTERS.mapNotNull { letter ->
            val list = groups[letter].orEmpty().distinct()
            if (list.isNotEmpty()) letter to list else null
        }.toMap()
        val allPlayerIds = orderedGroups.values.flatten().distinct()
        if (allPlayerIds.size < 4) return

        val firstHalf = allPlayerIds.take(16)
        val secondHalf = allPlayerIds.drop(16).take(16)
        val fixturesAndBracket = GroupTournamentLogic.buildFixturesAndBracket(orderedGroups)

        db.withTransaction {
            val prev = tournamentDao.getConfigOnce()
            val resolvedName = tournamentName?.trim()?.take(80)?.takeIf { it.isNotEmpty() }
                ?: prev?.tournamentName?.takeIf { it.isNotBlank() }
                ?: "Copa Roomies Arena"
            val resolvedCount = (targetPlayerCount ?: allPlayerIds.size).coerceIn(4, 32)
            val cfg = TournamentConfigEntity(
                id = 1,
                format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                tournamentName = resolvedName,
                targetPlayerCount = resolvedCount,
                roomiesRosterIds = firstHalf.joinToString(","),
                calleRosterIds = secondHalf.joinToString(","),
                roomiesWins = 0,
                calleWins = 0,
                championTeam = null,
                championPlayerId = null
            )
            tournamentDao.upsertConfig(cfg)
            tournamentDao.clearMatches()
            tournamentDao.insertMatches(fixturesAndBracket)
        }
        firestoreSync?.let { sync ->
            tournamentDao.getConfigOnce()?.let { sync.upsertTournamentConfig(it) }
            sync.clearTournamentMatches()
            tournamentDao.getMatchesOnce().forEach { sync.upsertTournamentMatch(it) }
        }
        maybeAutoSync()
    }

    suspend fun updateTournamentDetails(tournamentName: String, targetPlayerCount: Int) {
        val cleanName = tournamentName.trim().take(80).ifEmpty { "Copa Roomies Arena" }
        val cleanCount = targetPlayerCount.coerceIn(2, 32)
        val updated = db.withTransaction {
            val current = tournamentDao.getConfigOnce() ?: TournamentConfigEntity(id = 1)
            val next = current.copy(
                tournamentName = cleanName,
                targetPlayerCount = cleanCount
            )
            tournamentDao.upsertConfig(next)
            next
        }
        firestoreSync?.upsertTournamentConfig(updated)
        maybeAutoSync()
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
        } else if (config.format == DomainUtils.FORMAT_GROUPS_KNOCKOUT) {
            val fightersById = fighterDao.getAllFightersOnce().associateBy { it.id }
            val hasQuarterfinals = matches.any { it.id == "tm_gqf_1" }

            suspend fun patchMatchSlot(targetId: String, p1: String? = null, p2: String? = null) {
                val idx = matches.indexOfFirst { it.id == targetId }
                if (idx == -1) return
                val current = matches[idx]
                val updated = current.copy(
                    player1Id = p1 ?: current.player1Id,
                    player2Id = p2 ?: current.player2Id
                )
                if (updated != current) {
                    tournamentDao.insertMatch(updated)
                    matches[idx] = updated
                }
            }

            // If this was a group stage match, check if its group finished and auto-seed top 2
            val finishedGroupLetter = GroupTournamentLogic.parseGroupLetter(completedMatch.roundName)
            if (finishedGroupLetter != null) {
                val thisGroupMatches = matches.filter {
                    GroupTournamentLogic.parseGroupLetter(it.roundName) == finishedGroupLetter
                }
                if (thisGroupMatches.isNotEmpty() && thisGroupMatches.all { it.isCompleted }) {
                    val standings = GroupTournamentLogic.computeAllGroupStandings(matches, fightersById)
                    val groupRows = standings[finishedGroupLetter].orEmpty()
                    val firstSeed = groupRows.getOrNull(0)?.playerId
                    val secondSeed = groupRows.getOrNull(1)?.playerId
                    if (hasQuarterfinals) {
                        when (finishedGroupLetter) {
                            "A" -> {
                                patchMatchSlot("tm_gqf_1", p1 = firstSeed)
                                patchMatchSlot("tm_gqf_3", p2 = secondSeed)
                            }
                            "B" -> {
                                patchMatchSlot("tm_gqf_3", p1 = firstSeed)
                                patchMatchSlot("tm_gqf_1", p2 = secondSeed)
                            }
                            "C" -> {
                                patchMatchSlot("tm_gqf_2", p1 = firstSeed)
                                patchMatchSlot("tm_gqf_4", p2 = secondSeed)
                            }
                            "D" -> {
                                patchMatchSlot("tm_gqf_4", p1 = firstSeed)
                                patchMatchSlot("tm_gqf_2", p2 = secondSeed)
                            }
                        }
                    } else {
                        when (finishedGroupLetter) {
                            "A" -> {
                                patchMatchSlot("tm_gsf_1", p1 = firstSeed)
                                patchMatchSlot("tm_gsf_2", p2 = secondSeed)
                            }
                            "B" -> {
                                patchMatchSlot("tm_gsf_2", p1 = firstSeed)
                                patchMatchSlot("tm_gsf_1", p2 = secondSeed)
                            }
                        }
                    }
                }
            } else {
                // Advance knockout bracket winners
                when (matchId) {
                    "tm_gqf_1" -> patchMatchSlot("tm_gsf_1", p1 = winner.id)
                    "tm_gqf_2" -> patchMatchSlot("tm_gsf_1", p2 = winner.id)
                    "tm_gqf_3" -> patchMatchSlot("tm_gsf_2", p1 = winner.id)
                    "tm_gqf_4" -> patchMatchSlot("tm_gsf_2", p2 = winner.id)
                    "tm_gsf_1" -> patchMatchSlot("tm_gfinal", p1 = winner.id)
                    "tm_gsf_2" -> patchMatchSlot("tm_gfinal", p2 = winner.id)
                }
            }

            val isFinal = matchId == "tm_gfinal"
            tournamentDao.upsertConfig(
                config.copy(
                    roomiesWins = newRoomiesWins,
                    calleWins = newCalleWins,
                    championTeam = if (isFinal) winner.team else config.championTeam,
                    championPlayerId = if (isFinal) winner.id else config.championPlayerId
                )
            )
        } else {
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

    private suspend fun maybeAutoSync() {
        val cfg = storageService.cloudConfig.value
        if (firestoreSync == null && cfg.autoSync && cfg.provider != CloudProvider.LOCAL && cfg.endpointUrl.isNotBlank()) {
            runCatching { storageService.syncWithCloud(exportBackupJson()) }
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
        firestoreSync?.pushFullSnapshot(
            fighters = payload.fighters,
            gyms = payload.gyms,
            battles = payload.battles,
            tournamentConfig = payload.tournamentConfig,
            tournamentMatches = payload.tournamentMatches
        )
    }
}
