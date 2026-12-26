package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ArenaDatabase
import com.example.data.ArenaRepository
import com.example.data.FirestoreSyncRepository
import com.example.data.HybridStorageService
import com.example.data.UserRole
import com.example.ui.ArenaTab
import com.example.ui.ArenaViewModel
import com.example.ui.components.CloudAndBackupDialog
import com.example.ui.components.PinPromptDialog
import com.example.ui.components.TopArenaBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.RankingScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.screens.signOutFromRoomies
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoomiesArenaTheme
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.TextMuted
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoomiesArenaTheme {
                RoomiesArenaAuthGate()
            }
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun RoomiesArenaAuthGate(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateListener updates automatically */ })
    } else {
        key(user.uid) {
            val vm: ArenaViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val firestore = FirebaseFirestore.getInstance(databaseId)
                        val firestoreSync = FirestoreSyncRepository(firestore, auth)
                        val localDb = ArenaDatabase.getInstance(app)
                        val storageService = HybridStorageService(app, localDb)
                        val repo = ArenaRepository(app, localDb, storageService, firestoreSync)
                        ArenaViewModel(repo, firestoreSync, user.uid)
                    }
                }
            )
            RoomiesArenaApp(
                viewModel = vm,
                signedInEmail = user.email
            )
        }
    }
}

private data class NavDestination(
    val tab: ArenaTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun RoomiesArenaApp(
    viewModel: ArenaViewModel,
    signedInEmail: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val rankingSubTab by viewModel.rankingSubTab.collectAsStateWithLifecycle()
    val activeArenaMode by viewModel.activeArenaMode.collectAsStateWithLifecycle()
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    val cloudConfig by viewModel.cloudConfig.collectAsStateWithLifecycle()
    val clockState by viewModel.clockState.collectAsStateWithLifecycle()

    val fighters by viewModel.fighters.collectAsStateWithLifecycle()
    val gyms by viewModel.gyms.collectAsStateWithLifecycle()
    val battles by viewModel.battles.collectAsStateWithLifecycle()
    val tournamentConfig by viewModel.tournamentConfig.collectAsStateWithLifecycle()
    val tournamentMatches by viewModel.tournamentMatches.collectAsStateWithLifecycle()
    val battleState by viewModel.battleState.collectAsStateWithLifecycle()
    val teamArenaState by viewModel.teamArenaState.collectAsStateWithLifecycle()
    val triplesState by viewModel.triplesState.collectAsStateWithLifecycle()
    val knockoutState by viewModel.knockoutState.collectAsStateWithLifecycle()
    val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()
    val customTeams by viewModel.customTeams.collectAsStateWithLifecycle()
    val pokedexFighterId by viewModel.pokedexFighterId.collectAsStateWithLifecycle()

    var showCloudBackupDialog by remember { mutableStateOf(false) }
    var showPinPromptDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.buildBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { os ->
                        os.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar("Respaldo JSON exportado con éxito.")
                }.onFailure { err ->
                    snackbarHostState.showSnackbar("Error al exportar: ${err.message}")
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader().readText()
                    } ?: ""
                }.onSuccess { jsonStr ->
                    if (jsonStr.isNotBlank()) {
                        viewModel.restoreFromBackupJson(jsonStr)
                    }
                }.onFailure { err ->
                    snackbarHostState.showSnackbar("No se pudo leer el archivo: ${err.message}")
                }
            }
        }
    }

    BackHandler(enabled = currentTab != ArenaTab.HUB && pokedexFighterId == null) {
        viewModel.selectTab(ArenaTab.HUB)
    }

    val destinations = remember {
        listOf(
            NavDestination(
                tab = ArenaTab.HUB,
                label = "Inicio",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_hub"
            ),
            NavDestination(
                tab = ArenaTab.SCANNER,
                label = "Registro",
                selectedIcon = Icons.Filled.QrCodeScanner,
                unselectedIcon = Icons.Outlined.QrCodeScanner,
                testTag = "nav_scanner"
            ),
            NavDestination(
                tab = ArenaTab.ARENA,
                label = "Arena",
                selectedIcon = Icons.Filled.SportsBasketball,
                unselectedIcon = Icons.Outlined.SportsBasketball,
                testTag = "nav_arena"
            ),
            NavDestination(
                tab = ArenaTab.TOURNAMENT,
                label = "Torneo",
                selectedIcon = Icons.Filled.EmojiEvents,
                unselectedIcon = Icons.Outlined.EmojiEvents,
                testTag = "nav_tournament"
            ),
            NavDestination(
                tab = ArenaTab.RANKING,
                label = "Ranking",
                selectedIcon = Icons.Filled.Leaderboard,
                unselectedIcon = Icons.Outlined.Leaderboard,
                testTag = "nav_ranking"
            )
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
    ) {
        val useNavigationRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ArenaBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopArenaBar(
                    userRole = userRole,
                    cloudConfig = cloudConfig,
                    isFirestoreActive = !signedInEmail.isNullOrBlank(),
                    onToggleRoleQuick = {
                        if (userRole == UserRole.OPERATOR) {
                            viewModel.switchRole(UserRole.PUBLIC)
                        } else if (cloudConfig.operatorPin.isNotBlank()) {
                            showPinPromptDialog = true
                        } else {
                            viewModel.switchRole(UserRole.OPERATOR)
                        }
                    },
                    onOpenCloudAndBackup = { showCloudBackupDialog = true }
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = ArenaSurface,
                        tonalElevation = 0.dp
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ArenaBlack,
                                    selectedTextColor = PureWhite,
                                    indicatorColor = PureWhite,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = ArenaSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PureWhite,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = RoyalBlueBright,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        ArenaTab.HUB -> {
                            HubScreen(
                                fighters = fighters,
                                battles = battles,
                                gyms = gyms,
                                selectedGymId = battleState.selectedGymId,
                                userRole = userRole,
                                onSelectMode = viewModel::launchMode,
                                onNavigateTab = viewModel::selectTab,
                                onOpenRankingSubTab = viewModel::selectRankingSubTab,
                                onOpenFighterPokedex = { fighterId ->
                                    viewModel.openPokedex(fighterId)
                                    viewModel.selectTab(ArenaTab.RANKING)
                                },
                                onSelectGym = viewModel::selectGym,
                                onCreateGym = viewModel::createNewGym
                            )
                        }
                        ArenaTab.SCANNER -> {
                            ScannerScreen(
                                scannerState = scannerState,
                                customTeams = customTeams,
                                gyms = gyms,
                                onNameChange = viewModel::updateScannerName,
                                onSelectTeam = viewModel::selectScannerTeam,
                                onCustomTeamNameChange = viewModel::updateCustomTeamName,
                                onSelectArchetype = viewModel::selectScannerArchetype,
                                onSelectFilter = viewModel::selectScannerFilter,
                                onPhotoReady = viewModel::onPhotoCapturedOrPicked,
                                onRegisterFighter = viewModel::registerFighter,
                                onClearLastCard = viewModel::clearLastRegisteredCard,
                                onGoToArena = { viewModel.selectTab(ArenaTab.ARENA) }
                            )
                        }
                        ArenaTab.ARENA -> {
                            BattleArenaScreen(
                                activeMode = activeArenaMode,
                                userRole = userRole,
                                clockState = clockState,
                                battleState = battleState,
                                teamArenaState = teamArenaState,
                                triplesState = triplesState,
                                knockoutState = knockoutState,
                                fighters = fighters,
                                gyms = gyms,
                                onSwitchMode = viewModel::launchMode,
                                onToggleClockEnabled = viewModel::toggleClockEnabled,
                                onToggleClockRunning = viewModel::toggleClockRunning,
                                onResetShotClock = viewModel::resetShotClock,
                                onSetGameClockMode = viewModel::setGameClockMode,
                                onToggleAutoCloseByTime = viewModel::toggleAutoCloseByTime,
                                onCloseMatchByTime = viewModel::closeCurrentMatchByTime,
                                onSelectGym = viewModel::selectGym,
                                onCreateGym = viewModel::createNewGym,
                                onSelectPlayers = { p1, p2 -> viewModel.selectBattlePlayers(p1, p2) },
                                onUpdateHpLimit = viewModel::updateHpLimit,
                                onScorePoints = viewModel::scorePoints,
                                onRecordFoul = viewModel::recordFoul,
                                onUndo = viewModel::undoLastAction,
                                onResetBattle = viewModel::resetBattle,
                                onAwardBadge = viewModel::awardGymBadgeToKoWinner,
                                onBackToTournament = { viewModel.selectTab(ArenaTab.TOURNAMENT) },
                                onSetTeamSlotPlayer = viewModel::setTeamSlotPlayer,
                                onRecordTeamAction = viewModel::recordTeamPlayerAction,
                                onUndoTeamAction = viewModel::undoTeamAction,
                                onFinalizeTeamMatch = viewModel::finalizeTeamMatchByTimeOrTarget,
                                onResetTeamMatch = viewModel::resetTeamMatch,
                                onToggleTriplesParticipant = viewModel::toggleTriplesParticipant,
                                onSelectTriplesShooter = viewModel::selectTriplesShooter,
                                onRecordTriplesShot = viewModel::recordTriplesShot,
                                onAdvanceTriplesRound = viewModel::advanceTriplesRound,
                                onCrownTriplesChampion = viewModel::crownTriplesChampion,
                                onResetTriples = viewModel::resetTriplesContest,
                                onToggleKnockoutParticipant = viewModel::toggleKnockoutParticipant,
                                onKnockoutFrontScores = viewModel::recordKnockoutFrontScores,
                                onKnockoutElimination = viewModel::recordKnockoutElimination,
                                onUndoKnockout = viewModel::undoKnockoutAction,
                                onResetKnockout = viewModel::resetKnockout
                            )
                        }
                        ArenaTab.TOURNAMENT -> {
                            TournamentScreen(
                                fighters = fighters,
                                config = tournamentConfig,
                                matches = tournamentMatches,
                                onSetupTournament = viewModel::setupTournament,
                                onSetupGroupTournament = viewModel::setupGroupTournament,
                                onUpdateTournamentDetails = viewModel::updateTournamentDetails,
                                onSendMatchToArena = viewModel::sendTournamentMatchToArena
                            )
                        }
                        ArenaTab.RANKING -> {
                            RankingScreen(
                                fighters = fighters,
                                gyms = gyms,
                                battles = battles,
                                selectedSubTab = rankingSubTab,
                                onSelectSubTab = viewModel::selectRankingSubTab,
                                selectedPokedexFighterId = pokedexFighterId,
                                onSelectFighterForPokedex = viewModel::openPokedex,
                                onDeleteFighter = viewModel::deleteFighter
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCloudBackupDialog) {
        CloudAndBackupDialog(
            userRole = userRole,
            cloudConfig = cloudConfig,
            signedInEmail = signedInEmail,
            onDismiss = { showCloudBackupDialog = false },
            onSwitchRole = viewModel::switchRole,
            onSaveCloudConfig = viewModel::saveCloudConfig,
            onPushToCloud = viewModel::pushToCloud,
            onPullFromCloud = viewModel::pullFromCloud,
            onExportJson = {
                exportBackupLauncher.launch("roomies_arena_backup_${System.currentTimeMillis()}.json")
            },
            onImportJson = {
                importBackupLauncher.launch(arrayOf("application/json", "*/*"))
            },
            onSignOut = {
                signOutFromRoomies(credentialManager, scope)
            }
        )
    }

    if (showPinPromptDialog) {
        PinPromptDialog(
            onDismiss = { showPinPromptDialog = false },
            onConfirmPin = { enteredPin ->
                if (viewModel.switchRole(UserRole.OPERATOR, enteredPin)) {
                    showPinPromptDialog = false
                }
            }
        )
    }
}
