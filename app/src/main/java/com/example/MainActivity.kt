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
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.outlined.EmojiEvents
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ArenaTab
import com.example.ui.ArenaViewModel
import com.example.ui.components.BackupDialog
import com.example.ui.components.TopArenaBar
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.RankingScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.HpGreen
import com.example.ui.theme.RoomiesArenaTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoomiesArenaTheme {
                RoomiesArenaApp()
            }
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
    viewModel: ArenaViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val fighters by viewModel.fighters.collectAsStateWithLifecycle()
    val gyms by viewModel.gyms.collectAsStateWithLifecycle()
    val battles by viewModel.battles.collectAsStateWithLifecycle()
    val tournamentConfig by viewModel.tournamentConfig.collectAsStateWithLifecycle()
    val tournamentMatches by viewModel.tournamentMatches.collectAsStateWithLifecycle()
    val battleState by viewModel.battleState.collectAsStateWithLifecycle()
    val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()
    val customTeams by viewModel.customTeams.collectAsStateWithLifecycle()
    val pokedexFighterId by viewModel.pokedexFighterId.collectAsStateWithLifecycle()

    var showBackupDialog by remember { mutableStateOf(false) }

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

    BackHandler(enabled = currentTab != ArenaTab.ARENA && pokedexFighterId == null) {
        viewModel.selectTab(ArenaTab.ARENA)
    }

    val destinations = remember {
        listOf(
            NavDestination(
                tab = ArenaTab.SCANNER,
                label = "Escáner",
                selectedIcon = Icons.Filled.QrCodeScanner,
                unselectedIcon = Icons.Outlined.QrCodeScanner,
                testTag = "nav_scanner"
            ),
            NavDestination(
                tab = ArenaTab.ARENA,
                label = "Arena 1v1",
                selectedIcon = Icons.Filled.SportsBasketball,
                unselectedIcon = Icons.Outlined.SportsBasketball,
                testTag = "nav_arena"
            ),
            NavDestination(
                tab = ArenaTab.TOURNAMENT,
                label = "Torneo 4v4",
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
                TopArenaBar(onOpenBackupDialog = { showBackupDialog = true })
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
                                    selectedIconColor = com.example.ui.theme.PureWhite,
                                    selectedTextColor = com.example.ui.theme.ElectricCyan,
                                    indicatorColor = HpGreen,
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
                                    selectedIconColor = com.example.ui.theme.PureWhite,
                                    selectedTextColor = com.example.ui.theme.ElectricCyan,
                                    indicatorColor = HpGreen,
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
                                battleState = battleState,
                                fighters = fighters,
                                gyms = gyms,
                                onSelectGym = viewModel::selectGym,
                                onCreateGym = viewModel::createNewGym,
                                onSelectPlayers = { p1, p2 -> viewModel.selectBattlePlayers(p1, p2) },
                                onUpdateHpLimit = viewModel::updateHpLimit,
                                onScorePoints = viewModel::scorePoints,
                                onRecordFoul = viewModel::recordFoul,
                                onUndo = viewModel::undoLastAction,
                                onResetBattle = viewModel::resetBattle,
                                onAwardBadge = viewModel::awardGymBadgeToKoWinner,
                                onBackToTournament = { viewModel.selectTab(ArenaTab.TOURNAMENT) }
                            )
                        }
                        ArenaTab.TOURNAMENT -> {
                            TournamentScreen(
                                fighters = fighters,
                                config = tournamentConfig,
                                matches = tournamentMatches,
                                onSetupTournament = viewModel::setupTournament,
                                onSendMatchToArena = viewModel::sendTournamentMatchToArena
                            )
                        }
                        ArenaTab.RANKING -> {
                            RankingScreen(
                                fighters = fighters,
                                gyms = gyms,
                                battles = battles,
                                selectedPokedexFighterId = pokedexFighterId,
                                onSelectFighterForPokedex = viewModel::openPokedex
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBackupDialog) {
        BackupDialog(
            onDismiss = { showBackupDialog = false },
            onExportJson = {
                exportBackupLauncher.launch("roomies_arena_backup_${System.currentTimeMillis()}.json")
            },
            onImportJson = {
                importBackupLauncher.launch(arrayOf("application/json", "*/*"))
            }
        )
    }
}
