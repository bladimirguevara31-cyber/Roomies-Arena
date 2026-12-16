package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ArenaDatabase
import com.example.data.ArenaRepository
import com.example.data.BattleRecordEntity
import com.example.data.BattleResultOutcome
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.GymEntity
import com.example.data.ImageProcessor
import com.example.data.TournamentConfigEntity
import com.example.data.TournamentMatchEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ArenaTab {
    SCANNER,
    ARENA,
    TOURNAMENT,
    RANKING
}

data class BattleImpactEvent(
    val eventId: Long,
    val targetSide: Int, // 1 or 2
    val label: String,
    val isCritical: Boolean = false,
    val isFoul: Boolean = false
)

data class BattleSnapshot(
    val p1Hp: Int,
    val p2Hp: Int,
    val p1PointsScored: Int,
    val p2PointsScored: Int,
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
    val p1PointsScored: Int = 0,
    val p2PointsScored: Int = 0,
    val p1Fouls: Int = 0,
    val p2Fouls: Int = 0,
    val hasStarted: Boolean = false,
    val battleLog: List<String> = listOf("> Arena lista. Check ball para iniciar el duelo 1vs1."),
    val undoStack: List<BattleSnapshot> = emptyList(),
    val impactEvent: BattleImpactEvent? = null,
    val koOutcome: BattleResultOutcome? = null,
    val badgeGrantedInKo: Boolean = false,
    val activeTournamentMatchId: String? = null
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

class ArenaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = ArenaDatabase.getInstance(application)
    private val repository = ArenaRepository(application, db)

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

    private val _currentTab = MutableStateFlow(ArenaTab.ARENA)
    val currentTab: StateFlow<ArenaTab> = _currentTab.asStateFlow()

    private val _battleState = MutableStateFlow(LiveBattleState())
    val battleState: StateFlow<LiveBattleState> = _battleState.asStateFlow()

    private val _scannerState = MutableStateFlow(ScannerUiState())
    val scannerState: StateFlow<ScannerUiState> = _scannerState.asStateFlow()

    private val _pokedexFighterId = MutableStateFlow<String?>(null)
    val pokedexFighterId: StateFlow<String?> = _pokedexFighterId.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    val customTeams: StateFlow<List<String>> = fighters.combine(MutableStateFlow(Unit)) { list, _ ->
        list.map { it.team }
            .distinct()
            .filter { it != DomainUtils.TEAM_ROOMIES && it != DomainUtils.TEAM_CALLE }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: ArenaTab) {
        _currentTab.value = tab
    }

    fun openPokedex(fighterId: String?) {
        _pokedexFighterId.value = fighterId
    }

    // --- SCANNER ACTIONS ---
    fun updateScannerName(name: String) {
        _scannerState.update { it.copy(name = name) }
    }

    fun selectScannerTeam(team: String, isCustom: Boolean = false) {
        _scannerState.update {
            it.copy(
                selectedTeam = team,
                isCustomTeam = isCustom
            )
        }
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
            val savedPath = ImageProcessor.processAndSaveFighterPhoto(
                context = getApplication(),
                sourceUri = uri,
                filterMode = currentFilter
            )
            _scannerState.update {
                it.copy(
                    processedPhotoPath = savedPath,
                    isProcessingPhoto = false
                )
            }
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
                val savedPath = ImageProcessor.reprocessExistingFile(
                    context = getApplication(),
                    rawSourceUri = uri,
                    filterMode = filterMode
                )
                _scannerState.update {
                    it.copy(
                        processedPhotoPath = savedPath,
                        isProcessingPhoto = false
                    )
                }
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
            _scannerState.value = ScannerUiState(
                lastRegisteredFighter = created
            )
            _snackbarMessages.tryEmit("Combatiente ${created.name} registrado en $finalTeam.")
        }
    }

    fun clearLastRegisteredCard() {
        _scannerState.update { it.copy(lastRegisteredFighter = null) }
    }

    // --- BATTLE ARENA ACTIONS ---
    fun selectGym(gymId: String) {
        _battleState.update { it.copy(selectedGymId = gymId) }
    }

    fun createNewGym(name: String, badgeName: String, badgeCode: String, accentHex: Long) {
        if (name.isBlank() || badgeName.isBlank()) return
        viewModelScope.launch {
            val gym = repository.createGym(name, badgeName, badgeCode.ifBlank { "GYM" }, accentHex)
            _battleState.update { it.copy(selectedGymId = gym.id) }
            _snackbarMessages.tryEmit("Cancha creada: ${gym.name}")
        }
    }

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
            battleLog = listOf("> Duelo preparado a $limit HP. ¡Check ball!")
        )
    }

    fun sendTournamentMatchToArena(match: TournamentMatchEntity) {
        val p1 = match.player1Id ?: return
        val p2 = match.player2Id ?: return
        selectBattlePlayers(p1, p2, tournamentMatchId = match.id)
        _currentTab.value = ArenaTab.ARENA
        _snackbarMessages.tryEmit("Cruce cargado en la Arena: ${match.roundName}")
    }

    fun updateHpLimit(newLimit: Int) {
        val clampedLimit = newLimit.coerceIn(1, 99)
        _battleState.update { st ->
            if (st.koOutcome != null) return@update st
            val newP1Hp = if (st.hasStarted) {
                (clampedLimit - st.p2PointsScored).coerceIn(1, clampedLimit)
            } else clampedLimit
            val newP2Hp = if (st.hasStarted) {
                (clampedLimit - st.p1PointsScored).coerceIn(1, clampedLimit)
            } else clampedLimit
            st.copy(
                hpLimit = clampedLimit,
                p1Hp = newP1Hp,
                p2Hp = newP2Hp,
                battleLog = listOf("> Límite de duelo ajustado a $clampedLimit HP.") + st.battleLog
            )
        }
    }

    fun scorePoints(attackerSide: Int, points: Int) {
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
            p1PointsScored = state.p1PointsScored,
            p2PointsScored = state.p2PointsScored,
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

        val newP1Points = if (attackerSide == 1) state.p1PointsScored + points else state.p1PointsScored
        val newP2Points = if (attackerSide == 2) state.p2PointsScored + points else state.p2PointsScored

        val isCrit = points >= 2
        val logEntry = if (isCrit) {
            "> [${attacker.name}] conecta tiro lejano de +$points pts. ¡Golpe crítico! A [${defender.name}] le quedan $remainingDefenderHp HP."
        } else {
            "> [${attacker.name}] anota canasta (+1 pt). A [${defender.name}] le quedan $remainingDefenderHp HP."
        }
        val newLog = listOf(logEntry) + state.battleLog

        val bannerText = if (isCrit) "¡GOLPE CRÍTICO! (-$points HP)" else "-$points HP"
        val impact = BattleImpactEvent(
            eventId = System.nanoTime(),
            targetSide = targetSide,
            label = bannerText,
            isCritical = isCrit
        )

        _battleState.update {
            it.copy(
                p1Hp = newP1Hp,
                p2Hp = newP2Hp,
                p1PointsScored = newP1Points,
                p2PointsScored = newP2Points,
                hasStarted = true,
                battleLog = newLog,
                undoStack = it.undoStack + snapshot,
                impactEvent = impact
            )
        }

        if (remainingDefenderHp <= 0) {
            finalizeBattleKo(
                winner = attacker,
                winnerRemainingHp = if (attackerSide == 1) newP1Hp else newP2Hp,
                p1Points = newP1Points,
                p2Points = newP2Points,
                p1Fouls = state.p1Fouls,
                p2Fouls = state.p2Fouls,
                logs = newLog
            )
        }
    }

    fun recordFoul(playerSide: Int) {
        val state = _battleState.value
        if (state.koOutcome != null) return
        val allFighters = fighters.value
        val p1 = allFighters.find { it.id == state.player1Id } ?: return
        val p2 = allFighters.find { it.id == state.player2Id } ?: return
        val player = if (playerSide == 1) p1 else p2

        val snapshot = BattleSnapshot(
            p1Hp = state.p1Hp,
            p2Hp = state.p2Hp,
            p1PointsScored = state.p1PointsScored,
            p2PointsScored = state.p2PointsScored,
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
        val state = _battleState.value
        if (state.koOutcome != null || state.undoStack.isEmpty()) return
        val prev = state.undoStack.last()
        _battleState.update {
            it.copy(
                p1Hp = prev.p1Hp,
                p2Hp = prev.p2Hp,
                p1PointsScored = prev.p1PointsScored,
                p2PointsScored = prev.p2PointsScored,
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
        p1Points: Int,
        p2Points: Int,
        p1Fouls: Int,
        p2Fouls: Int,
        logs: List<String>
    ) {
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
                p1PointsScored = p1Points,
                p2PointsScored = p2Points,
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
        val st = _battleState.value
        val outcome = st.koOutcome ?: return
        val winnerId = if (st.p2Hp <= 0) st.player1Id else st.player2Id
        viewModelScope.launch {
            repository.awardGymBadge(winnerId, st.selectedGymId)
            _battleState.update { it.copy(badgeGrantedInKo = true) }
            val gymName = gyms.value.find { it.id == st.selectedGymId }?.badgeName ?: "Medalla"
            _snackbarMessages.tryEmit("🏅 ${outcome.winnerName} conquistó $gymName.")
        }
    }

    // --- TOURNAMENT ACTIONS ---
    fun setupTournament(
        format: String,
        roomiesRosterIds: List<String>,
        calleRosterIds: List<String>
    ) {
        if (roomiesRosterIds.isEmpty() || calleRosterIds.isEmpty()) {
            _snackbarMessages.tryEmit("Selecciona al menos 1 jugador por bando para iniciar.")
            return
        }
        viewModelScope.launch {
            repository.saveTournamentSetup(format, roomiesRosterIds, calleRosterIds)
            _snackbarMessages.tryEmit("Torneo 4v4 configurado (${if (format == DomainUtils.FORMAT_KING_OF_COURT) "Rey de Cancha" else "Llaves 1vs1"}). ")
        }
    }

    // --- BACKUP ACTIONS ---
    suspend fun buildBackupJson(): String {
        return repository.exportBackupJson()
    }

    fun restoreFromBackupJson(json: String) {
        viewModelScope.launch {
            runCatching {
                repository.importBackupJson(json)
            }.onSuccess {
                _snackbarMessages.tryEmit("Respaldo importado correctamente. Todo restaurado offline.")
            }.onFailure { err ->
                _snackbarMessages.tryEmit("Error al importar JSON: ${err.message ?: "Formato inválido"}")
            }
        }
    }
}
