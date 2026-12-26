package com.example.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ArenaRepository
import com.example.data.BattleRecordEntity
import com.example.data.BattleResultOutcome
import com.example.data.CloudConfig
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.FirestoreSyncRepository
import com.example.data.GymEntity
import com.example.data.PlayerMatchStat
import com.example.data.TournamentConfigEntity
import com.example.data.TournamentMatchEntity
import com.example.data.UserRole
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ArenaTab {
    HUB,
    SCANNER,
    ARENA,
    TOURNAMENT,
    RANKING
}

enum class RankingSubTab {
    LEADERBOARD,
    STATS_CENTER
}

data class ClockState(
    val isEnabled: Boolean = false, // OFF by default
    val isRunning: Boolean = false,
    val shotClockPresetSeconds: Int = 14,
    val shotClockRemaining: Int = 14,
    val shotClockViolation: Boolean = false,
    val isGameCountdown: Boolean = true,
    val gameClockPresetSeconds: Int = 420, // 7:00
    val gameClockSeconds: Int = 420,
    val autoCloseByTime: Boolean = false
)

data class BattleImpactEvent(
    val eventId: Long,
    val targetSide: Int,
    val label: String,
    val isCritical: Boolean = false,
    val isFoul: Boolean = false
)

data class BattleSnapshot(
    val p1Hp: Int,
    val p2Hp: Int,
    val p1Pts1Count: Int,
    val p1Pts2Count: Int,
    val p2Pts1Count: Int,
    val p2Pts2Count: Int,
    val p1Fouls: Int,
    val p2Fouls: Int,
    val battleLog: List<String>
)

data class LiveBattleState(
    val selectedGymId: String = "gym_san_agustin",
    val player1Id: String = "fighter_dante",
    val player2Id: String = "fighter_vega",
    val hpLimit: Int = 11,
    val p1Hp: Int = 11,
    val p2Hp: Int = 11,
    val p1Pts1Count: Int = 0,
    val p1Pts2Count: Int = 0,
    val p2Pts1Count: Int = 0,
    val p2Pts2Count: Int = 0,
    val p1Fouls: Int = 0,
    val p2Fouls: Int = 0,
    val hasStarted: Boolean = false,
    val battleLog: List<String> = listOf("> Arena lista. Check ball para iniciar el duelo 1vs1."),
    val undoStack: List<BattleSnapshot> = emptyList(),
    val impactEvent: BattleImpactEvent? = null,
    val koOutcome: BattleResultOutcome? = null,
    val badgeGrantedInKo: Boolean = false,
    val activeTournamentMatchId: String? = null
) {
    val p1PointsScored: Int get() = p1Pts1Count + p1Pts2Count * 2
    val p2PointsScored: Int get() = p2Pts1Count + p2Pts2Count * 2
}

data class TeamPlayerBox(
    val pts1: Int = 0,
    val pts2: Int = 0,
    val fouls: Int = 0
) {
    val totalPts: Int get() = pts1 + pts2 * 2
}

data class TeamArenaSnapshot(
    val boxScores: Map<String, TeamPlayerBox>,
    val logs: List<String>
)

data class TeamArenaState(
    val teamSize: Int = 2, // 2 for 2vs2, 3 for 3vs3
    val teamALabel: String = DomainUtils.TEAM_ROOMIES,
    val teamBLabel: String = DomainUtils.TEAM_CALLE,
    val teamAIds: List<String> = listOf("fighter_dante", "fighter_kairo"),
    val teamBIds: List<String> = listOf("fighter_vega", "fighter_morro"),
    val targetScore: Int = 15,
    val boxScores: Map<String, TeamPlayerBox> = emptyMap(),
    val logs: List<String> = listOf("> Duelo por equipos listo."),
    val undoStack: List<TeamArenaSnapshot> = emptyList(),
    val winnerTeam: String? = null
) {
    val teamAScore: Int get() = teamAIds.sumOf { boxScores[it]?.totalPts ?: 0 }
    val teamBScore: Int get() = teamBIds.sumOf { boxScores[it]?.totalPts ?: 0 }
}

data class TriplesShooterState(
    val madeNormal: Int = 0,
    val madeMoneyBall: Int = 0,
    val misses: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0
) {
    val totalPoints: Int get() = madeNormal + madeMoneyBall * 2
    val totalMade: Int get() = madeNormal + madeMoneyBall
    val totalAttempts: Int get() = totalMade + misses
}

data class TriplesArenaState(
    val participantIds: List<String> = listOf("fighter_dante", "fighter_morro", "fighter_santi", "fighter_vega"),
    val activeIndex: Int = 0,
    val round: Int = 1,
    val shooterStats: Map<String, TriplesShooterState> = emptyMap(),
    val championId: String? = null,
    val logs: List<String> = listOf("> Competencia de Triples lista. Ronda 1.")
)

data class KnockoutSnapshot(
    val queueIds: List<String>,
    val eliminatedIds: List<String>,
    val shotsMade: Map<String, Int>,
    val logs: List<String>
)

data class KnockoutArenaState(
    val participantIds: List<String> = listOf("fighter_dante", "fighter_vega", "fighter_kairo", "fighter_morro"),
    val queueIds: List<String> = listOf("fighter_dante", "fighter_vega", "fighter_kairo", "fighter_morro"),
    val eliminatedIds: List<String> = emptyList(),
    val shotsMade: Map<String, Int> = emptyMap(),
    val undoStack: List<KnockoutSnapshot> = emptyList(),
    val championId: String? = null,
    val logs: List<String> = listOf("> Eliminación Knockout lista. ¡A tirar!")
)

data class ScannerUiState(
    val name: String = "",
    val selectedTeam: String = DomainUtils.TEAM_ROOMIES,
    val customTeamName: String = "",
    val isCustomTeam: Boolean = false,
    val archetype: String = DomainUtils.ARCHETYPES.first(),
    val filterMode: String = DomainUtils.FILTER_BW_EDITORIAL,
    val sourceUri: Uri? = null,
    val processedPhotoPath: String? = null,
    val isProcessingPhoto: Boolean = false,
    val lastRegisteredFighter: FighterEntity? = null
)

class ArenaViewModel(
    private val repository: ArenaRepository,
    private val firestoreSync: FirestoreSyncRepository,
    private val currentUserId: String
) : ViewModel() {

    val cloudConfig: StateFlow<CloudConfig> = repository.cloudConfigFlow

    private val _cloudSyncError = MutableStateFlow<String?>(null)
    val cloudSyncError: StateFlow<String?> = _cloudSyncError.asStateFlow()

    val fighters: StateFlow<List<FighterEntity>> = repository.fightersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gyms: StateFlow<List<GymEntity>> = repository.gymsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val battles: StateFlow<List<BattleRecordEntity>> = repository.battlesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tournamentConfig: StateFlow<TournamentConfigEntity?> = repository.tournamentConfigFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tournamentMatches: StateFlow<List<TournamentMatchEntity>> = repository.tournamentMatchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentTab = MutableStateFlow(ArenaTab.HUB)
    val currentTab: StateFlow<ArenaTab> = _currentTab.asStateFlow()

    private val _rankingSubTab = MutableStateFlow(RankingSubTab.LEADERBOARD)
    val rankingSubTab: StateFlow<RankingSubTab> = _rankingSubTab.asStateFlow()

    private val _activeArenaMode = MutableStateFlow(DomainUtils.MODE_1V1)
    val activeArenaMode: StateFlow<String> = _activeArenaMode.asStateFlow()

    private val _userRole = MutableStateFlow(UserRole.OPERATOR)
    val userRole: StateFlow<UserRole> = _userRole.asStateFlow()

    private val _clockState = MutableStateFlow(ClockState())
    val clockState: StateFlow<ClockState> = _clockState.asStateFlow()

    private val _battleState = MutableStateFlow(LiveBattleState())
    val battleState: StateFlow<LiveBattleState> = _battleState.asStateFlow()

    private val _teamArenaState = MutableStateFlow(TeamArenaState())
    val teamArenaState: StateFlow<TeamArenaState> = _teamArenaState.asStateFlow()

    private val _triplesState = MutableStateFlow(TriplesArenaState())
    val triplesState: StateFlow<TriplesArenaState> = _triplesState.asStateFlow()

    private val _knockoutState = MutableStateFlow(KnockoutArenaState())
    val knockoutState: StateFlow<KnockoutArenaState> = _knockoutState.asStateFlow()

    private val _scannerState = MutableStateFlow(ScannerUiState())
    val scannerState: StateFlow<ScannerUiState> = _scannerState.asStateFlow()

    private val _pokedexFighterId = MutableStateFlow<String?>(null)
    val pokedexFighterId: StateFlow<String?> = _pokedexFighterId.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    val customTeams: StateFlow<List<String>> = fighters.combine(MutableStateFlow(Unit)) { list, _ ->
        list.map { it.team }
            .distinct()
            .filter { it != DomainUtils.TEAM_ROOMIES && it != DomainUtils.TEAM_CALLE }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var clockTickerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.bootstrapCloudOrSeed()
                .onSuccess { msg ->
                    _cloudSyncError.value = null
                    if (msg.contains("Firestore")) {
                        Log.i("RoomiesSync", msg)
                    }
                }
                .onFailure { err ->
                    val friendly = err.localizedMessage ?: "No se pudo conectar con Firebase Firestore."
                    _cloudSyncError.value = friendly
                    _snackbarMessages.tryEmit("Aviso Cloud: $friendly")
                }
            startFirestoreRealtimeObservers()
        }
    }

    private fun startFirestoreRealtimeObservers() {
        if (currentUserId.isBlank()) return
        viewModelScope.launch {
            firestoreSync.observeGyms(currentUserId)
                .catch { error -> handleStreamError("gyms", error) }
                .collect { remoteGyms -> repository.applyRemoteGyms(remoteGyms) }
        }
        viewModelScope.launch {
            firestoreSync.observeFighters(currentUserId)
                .catch { error -> handleStreamError("fighters", error) }
                .collect { remoteFighters -> repository.applyRemoteFighters(remoteFighters) }
        }
        viewModelScope.launch {
            firestoreSync.observeBattles(currentUserId)
                .catch { error -> handleStreamError("battles", error) }
                .collect { remoteBattles -> repository.applyRemoteBattles(remoteBattles) }
        }
        viewModelScope.launch {
            firestoreSync.observeTournamentConfig(currentUserId)
                .catch { error -> handleStreamError("tournamentConfig", error) }
                .collect { remoteConfig -> repository.applyRemoteTournamentConfig(remoteConfig) }
        }
        viewModelScope.launch {
            firestoreSync.observeTournamentMatches(currentUserId)
                .catch { error -> handleStreamError("tournamentMatches", error) }
                .collect { remoteMatches -> repository.applyRemoteTournamentMatches(remoteMatches) }
        }
    }

    private fun handleStreamError(streamName: String, error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w("ArenaViewModel", "Error observing $streamName", rootError)
        val msg = rootError.message ?: "Error de sincronización ($streamName)"
        _cloudSyncError.value = msg
        _snackbarMessages.tryEmit("Cloud ($streamName): $msg")
    }

    // --- NAVIGATION & ROLES ---
    fun selectTab(tab: ArenaTab) {
        _currentTab.value = tab
    }

    fun selectRankingSubTab(subTab: RankingSubTab) {
        _rankingSubTab.value = subTab
    }

    fun launchMode(mode: String) {
        when (mode) {
            DomainUtils.MODE_TOURNAMENT_4V4 -> {
                _currentTab.value = ArenaTab.TOURNAMENT
            }
            DomainUtils.MODE_2V2 -> {
                _activeArenaMode.value = DomainUtils.MODE_2V2
                initTeamRosterIfNeeded(2)
                _currentTab.value = ArenaTab.ARENA
            }
            DomainUtils.MODE_3V3 -> {
                _activeArenaMode.value = DomainUtils.MODE_3V3
                initTeamRosterIfNeeded(3)
                _currentTab.value = ArenaTab.ARENA
            }
            DomainUtils.MODE_TRIPLES -> {
                _activeArenaMode.value = DomainUtils.MODE_TRIPLES
                initTriplesIfNeeded()
                _currentTab.value = ArenaTab.ARENA
            }
            DomainUtils.MODE_KNOCKOUT -> {
                _activeArenaMode.value = DomainUtils.MODE_KNOCKOUT
                initKnockoutIfNeeded()
                _currentTab.value = ArenaTab.ARENA
            }
            else -> {
                _activeArenaMode.value = DomainUtils.MODE_1V1
                _currentTab.value = ArenaTab.ARENA
            }
        }
    }

    fun openPokedex(fighterId: String?) {
        _pokedexFighterId.value = fighterId
    }

    fun switchRole(targetRole: UserRole, pinInput: String = ""): Boolean {
        if (targetRole == UserRole.PUBLIC) {
            _userRole.value = UserRole.PUBLIC
            _snackbarMessages.tryEmit("Modo Público / Espectador activo (Solo lectura en Arena).")
            return true
        }
        val configuredPin = cloudConfig.value.operatorPin
        if (configuredPin.isNotBlank() && pinInput.trim() != configuredPin) {
            _snackbarMessages.tryEmit("PIN incorrecto para Modo Mesa / Operador.")
            return false
        }
        _userRole.value = UserRole.OPERATOR
        _snackbarMessages.tryEmit("Modo Mesa / Operador desbloqueado.")
        return true
    }

    private fun requireOperator(): Boolean {
        if (_userRole.value != UserRole.OPERATOR) {
            _snackbarMessages.tryEmit("Modo Público activo. Cambia a Modo Mesa para anotar.")
            return false
        }
        return true
    }

    // --- OPTIONAL CLOCK ENGINE (OFF BY DEFAULT) ---
    fun toggleClockEnabled(enabled: Boolean) {
        if (!requireOperator()) return
        if (!enabled) {
            clockTickerJob?.cancel()
            _clockState.update { it.copy(isEnabled = false, isRunning = false, shotClockViolation = false) }
        } else {
            _clockState.update {
                it.copy(
                    isEnabled = true,
                    isRunning = false,
                    shotClockRemaining = it.shotClockPresetSeconds,
                    shotClockViolation = false,
                    gameClockSeconds = if (it.isGameCountdown) it.gameClockPresetSeconds else 0
                )
            }
        }
    }

    fun toggleClockRunning() {
        if (!requireOperator()) return
        val curr = _clockState.value
        if (!curr.isEnabled) return
        val nextRunning = !curr.isRunning
        _clockState.update { it.copy(isRunning = nextRunning) }
        if (nextRunning) startClockTicker() else clockTickerJob?.cancel()
    }

    fun resetShotClock(newPresetSeconds: Int? = null) {
        if (!requireOperator()) return
        _clockState.update { st ->
            val preset = newPresetSeconds ?: st.shotClockPresetSeconds
            st.copy(
                shotClockPresetSeconds = preset,
                shotClockRemaining = preset,
                shotClockViolation = false
            )
        }
    }

    fun setGameClockMode(isCountdown: Boolean, presetSeconds: Int? = null) {
        if (!requireOperator()) return
        clockTickerJob?.cancel()
        _clockState.update { st ->
            val preset = presetSeconds ?: st.gameClockPresetSeconds
            st.copy(
                isRunning = false,
                isGameCountdown = isCountdown,
                gameClockPresetSeconds = preset,
                gameClockSeconds = if (isCountdown) preset else 0
            )
        }
    }

    fun toggleAutoCloseByTime(autoClose: Boolean) {
        if (!requireOperator()) return
        _clockState.update { it.copy(autoCloseByTime = autoClose) }
    }

    private fun startClockTicker() {
        clockTickerJob?.cancel()
        clockTickerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val st = _clockState.value
                if (!st.isEnabled || !st.isRunning) break

                val nextShot = (st.shotClockRemaining - 1).coerceAtLeast(0)
                val nextGame = if (st.isGameCountdown) {
                    (st.gameClockSeconds - 1).coerceAtLeast(0)
                } else {
                    st.gameClockSeconds + 1
                }
                val shotViolated = nextShot == 0
                val gameEndedByClock = st.isGameCountdown && nextGame == 0

                _clockState.update {
                    it.copy(
                        shotClockRemaining = nextShot,
                        shotClockViolation = shotViolated,
                        gameClockSeconds = nextGame,
                        isRunning = if (gameEndedByClock) false else it.isRunning
                    )
                }

                if (gameEndedByClock && st.autoCloseByTime) {
                    closeCurrentMatchByTime()
                    break
                }
            }
        }
    }

    fun closeCurrentMatchByTime() {
        if (!requireOperator()) return
        clockTickerJob?.cancel()
        _clockState.update { it.copy(isRunning = false) }
        when (_activeArenaMode.value) {
            DomainUtils.MODE_1V1 -> {
                val st = _battleState.value
                if (st.koOutcome != null) return
                val all = fighters.value
                val p1 = all.find { it.id == st.player1Id } ?: return
                val p2 = all.find { it.id == st.player2Id } ?: return
                val winner = if (st.p1Hp >= st.p2Hp) p1 else p2
                val winnerHp = maxOf(st.p1Hp, st.p2Hp)
                finalizeBattleKo(
                    winner = winner,
                    winnerRemainingHp = winnerHp,
                    p1Pts1 = st.p1Pts1Count,
                    p1Pts2 = st.p1Pts2Count,
                    p2Pts1 = st.p2Pts1Count,
                    p2Pts2 = st.p2Pts2Count,
                    p1Fouls = st.p1Fouls,
                    p2Fouls = st.p2Fouls,
                    logs = listOf("> ⏱️ Partido cerrado por reloj (${st.p1Hp} HP vs ${st.p2Hp} HP).") + st.battleLog
                )
            }
            DomainUtils.MODE_2V2, DomainUtils.MODE_3V3 -> {
                finalizeTeamMatchByTimeOrTarget()
            }
        }
    }

    // --- SCANNER / PUBLIC REGISTRATION ---
    fun updateScannerName(name: String) {
        _scannerState.update { it.copy(name = name) }
    }

    fun selectScannerTeam(team: String, isCustom: Boolean = false) {
        _scannerState.update { it.copy(selectedTeam = team, isCustomTeam = isCustom) }
    }

    fun updateCustomTeamName(name: String) {
        _scannerState.update { it.copy(customTeamName = name) }
    }

    fun selectScannerArchetype(archetype: String) {
        _scannerState.update { it.copy(archetype = archetype) }
    }

    fun onPhotoCapturedOrPicked(uri: Uri) {
        val currentFilter = _scannerState.value.filterMode
        _scannerState.update { it.copy(sourceUri = uri, isProcessingPhoto = true) }
        viewModelScope.launch {
            val savedPath = repository.processFighterPhoto(
                sourceUri = uri,
                filterMode = currentFilter
            )
            _scannerState.update { it.copy(processedPhotoPath = savedPath, isProcessingPhoto = false) }
            if (savedPath == null) {
                _snackbarMessages.tryEmit("No se pudo procesar la foto seleccionada.")
            }
        }
    }

    fun selectScannerFilter(filterMode: String) {
        val uri = _scannerState.value.sourceUri
        _scannerState.update { it.copy(filterMode = filterMode) }
        if (uri != null) {
            _scannerState.update { it.copy(isProcessingPhoto = true) }
            viewModelScope.launch {
                val savedPath = repository.reprocessFighterPhoto(
                    rawSourceUri = uri,
                    filterMode = filterMode
                )
                _scannerState.update { it.copy(processedPhotoPath = savedPath, isProcessingPhoto = false) }
            }
        }
    }

    fun registerFighter() {
        val state = _scannerState.value
        val cleanName = state.name.trim()
        if (cleanName.isBlank()) {
            _snackbarMessages.tryEmit("Ingresa el nombre o apodo del combatiente.")
            return
        }
        val finalTeam = if (state.isCustomTeam) {
            state.customTeamName.trim().uppercase().ifBlank { DomainUtils.TEAM_ROOMIES }
        } else {
            state.selectedTeam
        }

        viewModelScope.launch {
            val created = repository.registerFighter(
                name = cleanName,
                team = finalTeam,
                archetype = state.archetype,
                photoPath = state.processedPhotoPath,
                filterMode = state.filterMode
            )
            _scannerState.value = ScannerUiState(lastRegisteredFighter = created)
            _snackbarMessages.tryEmit("Combatiente ${created.name} registrado en $finalTeam.")
        }
    }

    fun clearLastRegisteredCard() {
        _scannerState.update { it.copy(lastRegisteredFighter = null) }
    }

    fun deleteFighter(fighterId: String) {
        if (!requireOperator()) return
        val target = fighters.value.find { it.id == fighterId } ?: return
        viewModelScope.launch {
            val remaining = fighters.value.filterNot { it.id == fighterId }
            val result = repository.deleteFighter(fighterId)
            if (_pokedexFighterId.value == fighterId) {
                _pokedexFighterId.value = null
            }
            val currentBattle = _battleState.value
            if (currentBattle.player1Id == fighterId || currentBattle.player2Id == fighterId) {
                val fallbackP1 = remaining.firstOrNull()?.id ?: ""
                val fallbackP2 = remaining.getOrNull(1)?.id ?: fallbackP1
                val newP1 = if (currentBattle.player1Id == fighterId) fallbackP1 else currentBattle.player1Id
                val newP2 = if (currentBattle.player2Id == fighterId) fallbackP2 else currentBattle.player2Id
                _battleState.update {
                    it.copy(
                        player1Id = newP1,
                        player2Id = newP2,
                        activeTournamentMatchId = null,
                        koOutcome = null
                    )
                }
            }
            result.onSuccess {
                _snackbarMessages.tryEmit("Jugador ${target.name} eliminado correctamente.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit("Eliminado local (${target.name}). Aviso nube: ${err.message}")
            }
        }
    }

    // --- GYM MANAGEMENT ---
    fun selectGym(gymId: String) {
        _battleState.update { it.copy(selectedGymId = gymId) }
    }

    fun createNewGym(name: String, badgeName: String, badgeCode: String, accentHex: Long) {
        if (!requireOperator()) return
        if (name.isBlank() || badgeName.isBlank()) return
        viewModelScope.launch {
            val gym = repository.createGym(name, badgeName, badgeCode.ifBlank { "GYM" }, accentHex)
            _battleState.update { it.copy(selectedGymId = gym.id) }
            _snackbarMessages.tryEmit("Cancha creada: ${gym.name}")
        }
    }

    // --- 1VS1 BATTLE ARENA ACTIONS ---
    fun selectBattlePlayers(p1Id: String, p2Id: String, tournamentMatchId: String? = null) {
        val limit = _battleState.value.hpLimit
        _battleState.value = LiveBattleState(
            selectedGymId = _battleState.value.selectedGymId,
            player1Id = p1Id,
            player2Id = p2Id,
            hpLimit = limit,
            p1Hp = limit,
            p2Hp = limit,
            activeTournamentMatchId = tournamentMatchId,
            battleLog = listOf("> Duelo 1vs1 preparado a $limit HP. ¡Check ball!")
        )
    }

    fun sendTournamentMatchToArena(match: TournamentMatchEntity) {
        val p1 = match.player1Id ?: return
        val p2 = match.player2Id ?: return
        _activeArenaMode.value = DomainUtils.MODE_1V1
        selectBattlePlayers(p1, p2, tournamentMatchId = match.id)
        _currentTab.value = ArenaTab.ARENA
        _snackbarMessages.tryEmit("Cruce cargado en la Arena: ${match.roundName}")
    }

    fun updateHpLimit(newLimit: Int) {
        if (!requireOperator()) return
        val clampedLimit = newLimit.coerceIn(1, 99)
        if (_activeArenaMode.value == DomainUtils.MODE_2V2 || _activeArenaMode.value == DomainUtils.MODE_3V3) {
            _teamArenaState.update { it.copy(targetScore = clampedLimit) }
            return
        }
        _battleState.update { st ->
            if (st.koOutcome != null) return@update st
            val newP1Hp = if (st.hasStarted) (clampedLimit - st.p2PointsScored).coerceIn(1, clampedLimit) else clampedLimit
            val newP2Hp = if (st.hasStarted) (clampedLimit - st.p1PointsScored).coerceIn(1, clampedLimit) else clampedLimit
            st.copy(
                hpLimit = clampedLimit,
                p1Hp = newP1Hp,
                p2Hp = newP2Hp,
                battleLog = listOf("> Límite de duelo ajustado a $clampedLimit HP.") + st.battleLog
            )
        }
    }

    fun scorePoints(attackerSide: Int, points: Int) {
        if (!requireOperator()) return
        val state = _battleState.value
        if (state.koOutcome != null) return
        if (state.player1Id == state.player2Id) {
            _snackbarMessages.tryEmit("Selecciona 2 jugadores distintos para iniciar el duelo.")
            return
        }
        val allFighters = fighters.value
        val p1 = allFighters.find { it.id == state.player1Id } ?: return
        val p2 = allFighters.find { it.id == state.player2Id } ?: return

        val snapshot = BattleSnapshot(
            p1Hp = state.p1Hp,
            p2Hp = state.p2Hp,
            p1Pts1Count = state.p1Pts1Count,
            p1Pts2Count = state.p1Pts2Count,
            p2Pts1Count = state.p2Pts1Count,
            p2Pts2Count = state.p2Pts2Count,
            p1Fouls = state.p1Fouls,
            p2Fouls = state.p2Fouls,
            battleLog = state.battleLog
        )

        val attacker = if (attackerSide == 1) p1 else p2
        val defender = if (attackerSide == 1) p2 else p1
        val targetSide = if (attackerSide == 1) 2 else 1

        val newP1Hp = if (targetSide == 1) (state.p1Hp - points).coerceAtLeast(0) else state.p1Hp
        val newP2Hp = if (targetSide == 2) (state.p2Hp - points).coerceAtLeast(0) else state.p2Hp
        val remainingDefenderHp = if (targetSide == 1) newP1Hp else newP2Hp

        val p1Pts1 = state.p1Pts1Count + if (attackerSide == 1 && points == 1) 1 else 0
        val p1Pts2 = state.p1Pts2Count + if (attackerSide == 1 && points >= 2) 1 else 0
        val p2Pts1 = state.p2Pts1Count + if (attackerSide == 2 && points == 1) 1 else 0
        val p2Pts2 = state.p2Pts2Count + if (attackerSide == 2 && points >= 2) 1 else 0

        val isCrit = points >= 2
        val logEntry = if (isCrit) {
            "> [${attacker.name}] conecta tiro de +$points pts. ¡Golpe crítico! A [${defender.name}] le quedan $remainingDefenderHp HP."
        } else {
            "> [${attacker.name}] anota canasta (+1 pt). A [${defender.name}] le quedan $remainingDefenderHp HP."
        }
        val newLog = listOf(logEntry) + state.battleLog

        val impact = BattleImpactEvent(
            eventId = System.nanoTime(),
            targetSide = targetSide,
            label = if (isCrit) "¡GOLPE CRÍTICO! (-$points HP)" else "-$points HP",
            isCritical = isCrit
        )

        _battleState.update {
            it.copy(
                p1Hp = newP1Hp,
                p2Hp = newP2Hp,
                p1Pts1Count = p1Pts1,
                p1Pts2Count = p1Pts2,
                p2Pts1Count = p2Pts1,
                p2Pts2Count = p2Pts2,
                hasStarted = true,
                battleLog = newLog,
                undoStack = it.undoStack + snapshot,
                impactEvent = impact
            )
        }

        // Auto-reset shot clock on basket if clock is ON
        if (_clockState.value.isEnabled) {
            resetShotClock()
        }

        if (remainingDefenderHp <= 0) {
            finalizeBattleKo(
                winner = attacker,
                winnerRemainingHp = if (attackerSide == 1) newP1Hp else newP2Hp,
                p1Pts1 = p1Pts1,
                p1Pts2 = p1Pts2,
                p2Pts1 = p2Pts1,
                p2Pts2 = p2Pts2,
                p1Fouls = state.p1Fouls,
                p2Fouls = state.p2Fouls,
                logs = newLog
            )
        }
    }

    fun recordFoul(playerSide: Int) {
        if (!requireOperator()) return
        val state = _battleState.value
        if (state.koOutcome != null) return
        val allFighters = fighters.value
        val p1 = allFighters.find { it.id == state.player1Id } ?: return
        val p2 = allFighters.find { it.id == state.player2Id } ?: return
        val player = if (playerSide == 1) p1 else p2

        val snapshot = BattleSnapshot(
            p1Hp = state.p1Hp,
            p2Hp = state.p2Hp,
            p1Pts1Count = state.p1Pts1Count,
            p1Pts2Count = state.p1Pts2Count,
            p2Pts1Count = state.p2Pts1Count,
            p2Pts2Count = state.p2Pts2Count,
            p1Fouls = state.p1Fouls,
            p2Fouls = state.p2Fouls,
            battleLog = state.battleLog
        )

        val newP1Fouls = if (playerSide == 1) state.p1Fouls + 1 else state.p1Fouls
        val newP2Fouls = if (playerSide == 2) state.p2Fouls + 1 else state.p2Fouls
        val totalPlayerFouls = if (playerSide == 1) newP1Fouls else newP2Fouls

        val penaltyNote = if (totalPlayerFouls >= DomainUtils.FOUL_PENALTY_THRESHOLD) {
            " ¡PENALIZACIÓN / DANGER ($totalPlayerFouls faltas)!"
        } else {
            " ($totalPlayerFouls/${DomainUtils.FOUL_PENALTY_THRESHOLD})"
        }
        val logEntry = "> ⚠️ Falta registrada contra [${player.name}]$penaltyNote"

        _battleState.update {
            it.copy(
                p1Fouls = newP1Fouls,
                p2Fouls = newP2Fouls,
                hasStarted = true,
                battleLog = listOf(logEntry) + it.battleLog,
                undoStack = it.undoStack + snapshot,
                impactEvent = BattleImpactEvent(
                    eventId = System.nanoTime(),
                    targetSide = playerSide,
                    label = if (totalPlayerFouls >= DomainUtils.FOUL_PENALTY_THRESHOLD) {
                        "⚠️ PENALIZACIÓN ($totalPlayerFouls FALTAS)"
                    } else {
                        "⚠️ FALTA REGISTRADA"
                    },
                    isFoul = true
                )
            )
        }
    }

    fun undoLastAction() {
        if (!requireOperator()) return
        val state = _battleState.value
        if (state.koOutcome != null || state.undoStack.isEmpty()) return
        val prev = state.undoStack.last()
        _battleState.update {
            it.copy(
                p1Hp = prev.p1Hp,
                p2Hp = prev.p2Hp,
                p1Pts1Count = prev.p1Pts1Count,
                p1Pts2Count = prev.p1Pts2Count,
                p2Pts1Count = prev.p2Pts1Count,
                p2Pts2Count = prev.p2Pts2Count,
                p1Fouls = prev.p1Fouls,
                p2Fouls = prev.p2Fouls,
                battleLog = listOf("> ↺ Acción revertida por mesa de control.") + prev.battleLog,
                undoStack = it.undoStack.dropLast(1),
                impactEvent = null
            )
        }
    }

    fun resetBattle() {
        val st = _battleState.value
        selectBattlePlayers(st.player1Id, st.player2Id, tournamentMatchId = null)
    }

    private fun finalizeBattleKo(
        winner: FighterEntity,
        winnerRemainingHp: Int,
        p1Pts1: Int,
        p1Pts2: Int,
        p2Pts1: Int,
        p2Pts2: Int,
        p1Fouls: Int,
        p2Fouls: Int,
        logs: List<String>
    ) {
        clockTickerJob?.cancel()
        _clockState.update { it.copy(isRunning = false) }
        val st = _battleState.value
        val activeGym = gyms.value.find { it.id == st.selectedGymId } ?: gyms.value.firstOrNull() ?: return
        viewModelScope.launch {
            val outcome = repository.recordBattleResult(
                gym = activeGym,
                player1Id = st.player1Id,
                player2Id = st.player2Id,
                winnerId = winner.id,
                hpLimit = st.hpLimit,
                winnerRemainingHp = winnerRemainingHp,
                p1Pts1Count = p1Pts1,
                p1Pts2Count = p1Pts2,
                p2Pts1Count = p2Pts1,
                p2Pts2Count = p2Pts2,
                p1Fouls = p1Fouls,
                p2Fouls = p2Fouls,
                battleLogLines = logs,
                tournamentMatchId = st.activeTournamentMatchId
            )
            _battleState.update {
                it.copy(
                    koOutcome = outcome,
                    battleLog = listOf("> 🏆 ¡K.O.! GANADOR: ${winner.name} (+150 XP)") + it.battleLog
                )
            }
        }
    }

    fun awardGymBadgeToKoWinner() {
        if (!requireOperator()) return
        val st = _battleState.value
        val outcome = st.koOutcome ?: return
        val winnerId = if (st.p2Hp <= 0 || st.p1Hp >= st.p2Hp) st.player1Id else st.player2Id
        viewModelScope.launch {
            repository.awardGymBadge(winnerId, st.selectedGymId)
            _battleState.update { it.copy(badgeGrantedInKo = true) }
            val gymName = gyms.value.find { it.id == st.selectedGymId }?.badgeName ?: "Medalla"
            _snackbarMessages.tryEmit("🏅 ${outcome.winnerName} conquistó $gymName.")
        }
    }

    // --- 2VS2 & 3VS3 TEAM ARENA ---
    private fun initTeamRosterIfNeeded(size: Int) {
        val all = fighters.value
        val roomies = all.filter { it.team == DomainUtils.TEAM_ROOMIES }.map { it.id }
        val calle = all.filter { it.team == DomainUtils.TEAM_CALLE }.map { it.id }
        val fallbackA = (roomies + all.map { it.id }).distinct().take(size)
        val fallbackB = (calle + all.map { it.id }.filterNot { fallbackA.contains(it) }).distinct().take(size)
        _teamArenaState.value = TeamArenaState(
            teamSize = size,
            teamALabel = DomainUtils.TEAM_ROOMIES,
            teamBLabel = DomainUtils.TEAM_CALLE,
            teamAIds = fallbackA,
            teamBIds = fallbackB,
            targetScore = if (size == 2) 15 else 21,
            logs = listOf("> Partido ${size}vs$size listo. Meta ${if (size == 2) 15 else 21} pts.")
        )
    }

    fun setTeamSlotPlayer(side: Int, slotIndex: Int, fighterId: String) {
        if (!requireOperator()) return
        _teamArenaState.update { st ->
            val list = (if (side == 1) st.teamAIds else st.teamBIds).toMutableList()
            if (slotIndex in list.indices) {
                list[slotIndex] = fighterId
            }
            if (side == 1) st.copy(teamAIds = list) else st.copy(teamBIds = list)
        }
    }

    fun recordTeamPlayerAction(fighterId: String, points: Int, isFoul: Boolean = false) {
        if (!requireOperator()) return
        val st = _teamArenaState.value
        if (st.winnerTeam != null) return
        val fighter = fighters.value.find { it.id == fighterId } ?: return
        val snapshot = TeamArenaSnapshot(st.boxScores, st.logs)

        val currentBox = st.boxScores[fighterId] ?: TeamPlayerBox()
        val updatedBox = if (isFoul) {
            currentBox.copy(fouls = currentBox.fouls + 1)
        } else {
            currentBox.copy(
                pts1 = currentBox.pts1 + if (points == 1) 1 else 0,
                pts2 = currentBox.pts2 + if (points >= 2) 1 else 0
            )
        }
        val nextBoxes = st.boxScores.toMutableMap().apply { put(fighterId, updatedBox) }
        val logMsg = if (isFoul) {
            "> ⚠️ Falta de ${fighter.name} (${updatedBox.fouls} F)"
        } else {
            "> 🏀 ${fighter.name} anota +$points (Total: ${updatedBox.totalPts} pts)"
        }
        val nextState = st.copy(
            boxScores = nextBoxes,
            logs = listOf(logMsg) + st.logs,
            undoStack = st.undoStack + snapshot
        )
        _teamArenaState.value = nextState

        if (!isFoul && _clockState.value.isEnabled) resetShotClock()

        if (nextState.teamAScore >= nextState.targetScore || nextState.teamBScore >= nextState.targetScore) {
            finalizeTeamMatchByTimeOrTarget()
        }
    }

    fun undoTeamAction() {
        if (!requireOperator()) return
        val st = _teamArenaState.value
        if (st.winnerTeam != null || st.undoStack.isEmpty()) return
        val prev = st.undoStack.last()
        _teamArenaState.update {
            it.copy(
                boxScores = prev.boxScores,
                logs = listOf("> ↺ Acción revertida.") + prev.logs,
                undoStack = it.undoStack.dropLast(1)
            )
        }
    }

    fun resetTeamMatch() {
        initTeamRosterIfNeeded(_teamArenaState.value.teamSize)
    }

    fun finalizeTeamMatchByTimeOrTarget() {
        if (!requireOperator()) return
        val st = _teamArenaState.value
        if (st.winnerTeam != null) return
        val scoreA = st.teamAScore
        val scoreB = st.teamBScore
        val aWon = scoreA >= scoreB
        val winnerLabel = if (aWon) st.teamALabel else st.teamBLabel
        val diff = kotlin.math.abs(scoreA - scoreB)
        val gym = gyms.value.find { it.id == _battleState.value.selectedGymId } ?: gyms.value.firstOrNull() ?: return
        val allFighters = fighters.value

        val stats = buildList {
            st.teamAIds.forEach { id ->
                val f = allFighters.find { it.id == id } ?: return@forEach
                val box = st.boxScores[id] ?: TeamPlayerBox()
                add(
                    PlayerMatchStat(
                        playerId = f.id,
                        playerName = f.name,
                        team = st.teamALabel,
                        pts1 = box.pts1,
                        pts2 = box.pts2,
                        totalPts = box.totalPts,
                        fouls = box.fouls,
                        plusMinus = scoreA - scoreB,
                        won = aWon
                    )
                )
            }
            st.teamBIds.forEach { id ->
                val f = allFighters.find { it.id == id } ?: return@forEach
                val box = st.boxScores[id] ?: TeamPlayerBox()
                add(
                    PlayerMatchStat(
                        playerId = f.id,
                        playerName = f.name,
                        team = st.teamBLabel,
                        pts1 = box.pts1,
                        pts2 = box.pts2,
                        totalPts = box.totalPts,
                        fouls = box.fouls,
                        plusMinus = scoreB - scoreA,
                        won = !aWon
                    )
                )
            }
        }

        val modeLabel = if (st.teamSize == 2) DomainUtils.MODE_2V2 else DomainUtils.MODE_3V3
        viewModelScope.launch {
            repository.recordMultiPlayerMatch(
                gym = gym,
                gameMode = modeLabel,
                teamALabel = st.teamALabel,
                teamBLabel = st.teamBLabel,
                winnerTeamLabel = winnerLabel,
                targetScore = st.targetScore,
                margin = diff,
                playerStats = stats,
                summaryLog = "> $modeLabel Final: ${st.teamALabel} $scoreA - $scoreB ${st.teamBLabel}"
            )
            _teamArenaState.update {
                it.copy(
                    winnerTeam = winnerLabel,
                    logs = listOf("> 🏆 VICTORIA $winnerLabel ($scoreA - $scoreB) +150 XP") + it.logs
                )
            }
        }
    }

    // --- 3-POINT CONTEST (TRIPLES) ---
    private fun initTriplesIfNeeded() {
        val ids = fighters.value.take(4).map { it.id }
        _triplesState.value = TriplesArenaState(
            participantIds = ids,
            logs = listOf("> Competencia de Triples lista. Ronda 1.")
        )
    }

    fun toggleTriplesParticipant(fighterId: String) {
        if (!requireOperator()) return
        _triplesState.update { st ->
            if (st.championId != null) return@update st
            val next = st.participantIds.toMutableList()
            if (next.contains(fighterId)) {
                if (next.size > 2) next.remove(fighterId)
            } else if (next.size < 8) {
                next.add(fighterId)
            }
            st.copy(participantIds = next, activeIndex = 0)
        }
    }

    fun selectTriplesShooter(index: Int) {
        if (!requireOperator()) return
        _triplesState.update { it.copy(activeIndex = index.coerceIn(0, (it.participantIds.size - 1).coerceAtLeast(0))) }
    }

    fun recordTriplesShot(points: Int, isMiss: Boolean = false) {
        if (!requireOperator()) return
        val st = _triplesState.value
        if (st.championId != null || st.participantIds.isEmpty()) return
        val shooterId = st.participantIds.getOrNull(st.activeIndex) ?: return
        val shooter = fighters.value.find { it.id == shooterId } ?: return
        val prev = st.shooterStats[shooterId] ?: TriplesShooterState()

        val nextStat = if (isMiss) {
            prev.copy(misses = prev.misses + 1, streak = 0)
        } else {
            val newStreak = prev.streak + 1
            prev.copy(
                madeNormal = prev.madeNormal + if (points == 1) 1 else 0,
                madeMoneyBall = prev.madeMoneyBall + if (points >= 2) 1 else 0,
                streak = newStreak,
                bestStreak = maxOf(prev.bestStreak, newStreak)
            )
        }

        val logLine = if (isMiss) {
            "> ✖️ ${shooter.name} falla el triple (Ronda ${st.round})."
        } else {
            val tag = if (points >= 2) "MONEY BALL +2" else "TRIPLE +1"
            "> 🔥 ${shooter.name}: $tag • Racha ${nextStat.streak} (${nextStat.totalPoints} pts)"
        }

        _triplesState.update {
            it.copy(
                shooterStats = it.shooterStats + (shooterId to nextStat),
                logs = listOf(logLine) + it.logs
            )
        }
    }

    fun advanceTriplesRound() {
        if (!requireOperator()) return
        _triplesState.update { st ->
            if (st.championId != null) return@update st
            val nextRound = st.round + 1
            st.copy(
                round = nextRound,
                activeIndex = 0,
                logs = listOf("> 📣 Inicia Ronda $nextRound de Triples.") + st.logs
            )
        }
    }

    fun crownTriplesChampion() {
        if (!requireOperator()) return
        val st = _triplesState.value
        if (st.championId != null || st.participantIds.isEmpty()) return
        val ranked = st.participantIds.sortedByDescending { id ->
            val s = st.shooterStats[id] ?: TriplesShooterState()
            s.totalPoints * 100 + s.bestStreak
        }
        val champId = ranked.first()
        val champ = fighters.value.find { it.id == champId } ?: return
        val gym = gyms.value.find { it.id == _battleState.value.selectedGymId } ?: gyms.value.firstOrNull() ?: return
        val allFighters = fighters.value

        val stats = st.participantIds.mapNotNull { id ->
            val f = allFighters.find { it.id == id } ?: return@mapNotNull null
            val s = st.shooterStats[id] ?: TriplesShooterState()
            PlayerMatchStat(
                playerId = f.id,
                playerName = f.name,
                team = f.team,
                pts1 = s.madeNormal,
                pts2 = s.madeMoneyBall,
                totalPts = s.totalPoints,
                fouls = 0,
                plusMinus = if (f.id == champId) s.totalPoints else -1,
                won = f.id == champId
            )
        }
        val triplesMap = st.participantIds.associateWith { id ->
            (st.shooterStats[id]?.totalMade ?: 0)
        }

        viewModelScope.launch {
            repository.recordMultiPlayerMatch(
                gym = gym,
                gameMode = DomainUtils.MODE_TRIPLES,
                teamALabel = champ.name,
                teamBLabel = "Competencia (${st.participantIds.size})",
                winnerTeamLabel = champ.name,
                targetScore = st.shooterStats[champId]?.totalPoints ?: 0,
                margin = 0,
                playerStats = stats,
                triplesCountByPlayer = triplesMap,
                summaryLog = "> 🎯 Campeón de Triples: ${champ.name} (${st.shooterStats[champId]?.totalPoints ?: 0} pts)"
            )
            _triplesState.update {
                it.copy(
                    championId = champId,
                    logs = listOf("> 🏆 ¡CAMPEÓN DE TRIPLES: ${champ.name} (+150 XP)!") + it.logs
                )
            }
        }
    }

    fun resetTriplesContest() {
        initTriplesIfNeeded()
    }

    // --- KNOCKOUT / ELIMINACIÓN RÁPIDA ---
    private fun initKnockoutIfNeeded() {
        val ids = fighters.value.take(5).map { it.id }
        _knockoutState.value = KnockoutArenaState(
            participantIds = ids,
            queueIds = ids,
            logs = listOf("> Knockout iniciado con ${ids.size} jugadores en fila.")
        )
    }

    fun toggleKnockoutParticipant(fighterId: String) {
        if (!requireOperator()) return
        _knockoutState.update { st ->
            if (st.eliminatedIds.isNotEmpty() || st.championId != null) return@update st
            val next = st.participantIds.toMutableList()
            if (next.contains(fighterId)) {
                if (next.size > 2) next.remove(fighterId)
            } else if (next.size < 8) {
                next.add(fighterId)
            }
            st.copy(participantIds = next, queueIds = next)
        }
    }

    fun recordKnockoutFrontScores() {
        if (!requireOperator()) return
        val st = _knockoutState.value
        if (st.championId != null || st.queueIds.size < 2) return
        val frontId = st.queueIds.first()
        val front = fighters.value.find { it.id == frontId } ?: return
        val snap = KnockoutSnapshot(st.queueIds, st.eliminatedIds, st.shotsMade, st.logs)
        val rotated = st.queueIds.drop(1) + frontId
        val nextShots = st.shotsMade + (frontId to ((st.shotsMade[frontId] ?: 0) + 1))

        _knockoutState.update {
            it.copy(
                queueIds = rotated,
                shotsMade = nextShots,
                undoStack = it.undoStack + snap,
                logs = listOf("> ✅ ${front.name} anota primero y vuelve al final de la fila.") + it.logs
            )
        }
    }

    fun recordKnockoutElimination() {
        if (!requireOperator()) return
        val st = _knockoutState.value
        if (st.championId != null || st.queueIds.size < 2) return
        val frontId = st.queueIds[0]
        val backId = st.queueIds[1]
        val front = fighters.value.find { it.id == frontId } ?: return
        val back = fighters.value.find { it.id == backId } ?: return
        val snap = KnockoutSnapshot(st.queueIds, st.eliminatedIds, st.shotsMade, st.logs)

        // Back player scores first -> Front player eliminated; Back player rotates to end of queue
        val remaining = st.queueIds.drop(2) + backId
        val nextShots = st.shotsMade + (backId to ((st.shotsMade[backId] ?: 0) + 1))
        val nextElim = st.eliminatedIds + frontId
        val nextLogs = listOf("> 💀 ${back.name} elimina a ${front.name} en Knockout!") + st.logs

        if (remaining.size == 1) {
            val champId = remaining.first()
            finalizeKnockoutChampion(champId, nextElim, nextShots, nextLogs)
        } else {
            _knockoutState.update {
                it.copy(
                    queueIds = remaining,
                    eliminatedIds = nextElim,
                    shotsMade = nextShots,
                    undoStack = it.undoStack + snap,
                    logs = nextLogs
                )
            }
        }
    }

    fun undoKnockoutAction() {
        if (!requireOperator()) return
        val st = _knockoutState.value
        if (st.championId != null || st.undoStack.isEmpty()) return
        val prev = st.undoStack.last()
        _knockoutState.update {
            it.copy(
                queueIds = prev.queueIds,
                eliminatedIds = prev.eliminatedIds,
                shotsMade = prev.shotsMade,
                logs = listOf("> ↺ Jugada Knockout revertida.") + prev.logs,
                undoStack = it.undoStack.dropLast(1)
            )
        }
    }

    private fun finalizeKnockoutChampion(
        champId: String,
        eliminated: List<String>,
        shotsMade: Map<String, Int>,
        logs: List<String>
    ) {
        val champ = fighters.value.find { it.id == champId } ?: return
        val gym = gyms.value.find { it.id == _battleState.value.selectedGymId } ?: gyms.value.firstOrNull() ?: return
        val all = fighters.value
        val stats = _knockoutState.value.participantIds.mapNotNull { id ->
            val f = all.find { it.id == id } ?: return@mapNotNull null
            val shots = shotsMade[id] ?: 0
            PlayerMatchStat(
                playerId = f.id,
                playerName = f.name,
                team = f.team,
                pts1 = shots,
                pts2 = 0,
                totalPts = shots,
                fouls = 0,
                plusMinus = if (id == champId) shots else -1,
                won = id == champId
            )
        }

        viewModelScope.launch {
            repository.recordMultiPlayerMatch(
                gym = gym,
                gameMode = DomainUtils.MODE_KNOCKOUT,
                teamALabel = champ.name,
                teamBLabel = "Knockout (${stats.size})",
                winnerTeamLabel = champ.name,
                targetScore = shotsMade[champId] ?: 1,
                margin = 1,
                playerStats = stats,
                knockoutChampionId = champId,
                summaryLog = "> ⚡ Campeón Knockout: ${champ.name}"
            )
            _knockoutState.update {
                it.copy(
                    queueIds = listOf(champId),
                    eliminatedIds = eliminated,
                    shotsMade = shotsMade,
                    championId = champId,
                    logs = listOf("> 🏆 ¡CAMPEÓN KNOCKOUT: ${champ.name} (+150 XP)!") + logs
                )
            }
        }
    }

    fun resetKnockout() {
        initKnockoutIfNeeded()
    }

    // --- TOURNAMENT ACTIONS ---
    fun setupTournament(
        format: String,
        roomiesRosterIds: List<String>,
        calleRosterIds: List<String>,
        tournamentName: String? = null,
        targetPlayerCount: Int? = null
    ) {
        if (!requireOperator()) return
        if (roomiesRosterIds.isEmpty() || calleRosterIds.isEmpty()) {
            _snackbarMessages.tryEmit("Selecciona al menos 1 jugador por bando para iniciar.")
            return
        }
        viewModelScope.launch {
            repository.saveTournamentSetup(
                format = format,
                roomiesRosterIds = roomiesRosterIds,
                calleRosterIds = calleRosterIds,
                tournamentName = tournamentName,
                targetPlayerCount = targetPlayerCount
            )
            val displayName = tournamentName?.trim()?.takeIf { it.isNotEmpty() }
                ?: tournamentConfig.value?.tournamentName?.takeIf { it.isNotBlank() }
                ?: "Torneo 4v4"
            _snackbarMessages.tryEmit(
                "$displayName configurado (${if (format == DomainUtils.FORMAT_KING_OF_COURT) "Rey de Cancha" else "Llaves 1vs1"})."
            )
        }
    }

    fun setupGroupTournament(
        groups: Map<String, List<String>>,
        tournamentName: String? = null,
        targetPlayerCount: Int? = null
    ) {
        if (!requireOperator()) return
        val nonEmpty = groups.filterValues { it.isNotEmpty() }
        val allIds = nonEmpty.values.flatten().distinct()
        if (allIds.size < 4) {
            _snackbarMessages.tryEmit("Necesitas al menos 4 jugadores para el torneo por grupos.")
            return
        }
        if (nonEmpty.values.any { it.distinct().size < 2 }) {
            _snackbarMessages.tryEmit("Cada grupo debe tener al menos 2 jugadores.")
            return
        }
        viewModelScope.launch {
            repository.saveGroupTournamentSetup(
                groups = nonEmpty,
                tournamentName = tournamentName,
                targetPlayerCount = targetPlayerCount
            )
            val groupCount = nonEmpty.size
            val displayName = tournamentName?.trim()?.takeIf { it.isNotEmpty() } ?: "Torneo por grupos"
            _snackbarMessages.tryEmit(
                "$displayName creado: ${allIds.size} jugadores en $groupCount grupos. ¡Clasifican los 2 mejores!"
            )
        }
    }

    fun updateTournamentDetails(tournamentName: String, targetPlayerCount: Int) {
        if (!requireOperator()) return
        val cleanName = tournamentName.trim().ifEmpty { "Copa Roomies Arena" }
        val cleanCount = targetPlayerCount.coerceIn(2, 32)
        viewModelScope.launch {
            repository.updateTournamentDetails(cleanName, cleanCount)
            _snackbarMessages.tryEmit("Detalles actualizados: $cleanName ($cleanCount jugadores).")
        }
    }

    // --- CLOUD STORAGE & BACKUP ACTIONS ---
    fun saveCloudConfig(config: CloudConfig) {
        repository.updateCloudConfig(config)
        _snackbarMessages.tryEmit("Configuración de almacenamiento guardada.")
    }

    fun pushToCloud() {
        viewModelScope.launch {
            repository.syncToCloudNow()
                .onSuccess { msg -> _snackbarMessages.tryEmit(msg) }
                .onFailure { err -> _snackbarMessages.tryEmit("Error Cloud: ${err.message}") }
        }
    }

    fun pullFromCloud() {
        viewModelScope.launch {
            repository.pullAndRestoreFromCloud()
                .onSuccess { msg -> _snackbarMessages.tryEmit(msg) }
                .onFailure { err -> _snackbarMessages.tryEmit("Error al descargar Cloud: ${err.message}") }
        }
    }

    suspend fun buildBackupJson(): String {
        return repository.exportBackupJson()
    }

    fun restoreFromBackupJson(json: String) {
        viewModelScope.launch {
            runCatching {
                repository.importBackupJson(json)
            }.onSuccess {
                _snackbarMessages.tryEmit("Respaldo importado correctamente.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit("Error al importar JSON: ${err.message ?: "Formato inválido"}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        clockTickerJob?.cancel()
    }
}
