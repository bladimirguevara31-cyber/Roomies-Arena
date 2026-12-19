package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.GymEntity
import com.example.data.UserRole
import com.example.ui.BattleImpactEvent
import com.example.ui.ClockState
import com.example.ui.KnockoutArenaState
import com.example.ui.LiveBattleState
import com.example.ui.TeamArenaState
import com.example.ui.TriplesArenaState
import com.example.ui.components.BroadcastCourtLinesBackdrop
import com.example.ui.components.CutBadgeShape
import com.example.ui.components.CutCardShape
import com.example.ui.components.CutTileShape
import com.example.ui.components.FighterAvatar
import com.example.ui.components.MyTeamStarburstBackdrop
import com.example.ui.components.OvrShieldBadge
import com.example.ui.components.SkewedStatPill
import com.example.ui.components.teamAccentColor
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBright
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaSurfaceHighest
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HpHealthyGreen
import com.example.ui.theme.HpRed
import com.example.ui.theme.HpWarningAmber
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BattleArenaScreen(
    activeMode: String,
    userRole: UserRole,
    clockState: ClockState,
    battleState: LiveBattleState,
    teamArenaState: TeamArenaState,
    triplesState: TriplesArenaState,
    knockoutState: KnockoutArenaState,
    fighters: List<FighterEntity>,
    gyms: List<GymEntity>,
    onSwitchMode: (String) -> Unit,
    onToggleClockEnabled: (Boolean) -> Unit,
    onToggleClockRunning: () -> Unit,
    onResetShotClock: (Int?) -> Unit,
    onSetGameClockMode: (Boolean, Int?) -> Unit,
    onToggleAutoCloseByTime: (Boolean) -> Unit,
    onCloseMatchByTime: () -> Unit,
    onSelectGym: (String) -> Unit,
    onCreateGym: (String, String, String, Long) -> Unit,
    onSelectPlayers: (String, String) -> Unit,
    onUpdateHpLimit: (Int) -> Unit,
    onScorePoints: (attackerSide: Int, points: Int) -> Unit,
    onRecordFoul: (playerSide: Int) -> Unit,
    onUndo: () -> Unit,
    onResetBattle: () -> Unit,
    onAwardBadge: () -> Unit,
    onBackToTournament: () -> Unit,
    onSetTeamSlotPlayer: (side: Int, slotIndex: Int, fighterId: String) -> Unit,
    onRecordTeamAction: (fighterId: String, points: Int, isFoul: Boolean) -> Unit,
    onUndoTeamAction: () -> Unit,
    onFinalizeTeamMatch: () -> Unit,
    onResetTeamMatch: () -> Unit,
    onToggleTriplesParticipant: (String) -> Unit,
    onSelectTriplesShooter: (Int) -> Unit,
    onRecordTriplesShot: (points: Int, isMiss: Boolean) -> Unit,
    onAdvanceTriplesRound: () -> Unit,
    onCrownTriplesChampion: () -> Unit,
    onResetTriples: () -> Unit,
    onToggleKnockoutParticipant: (String) -> Unit,
    onKnockoutFrontScores: () -> Unit,
    onKnockoutElimination: () -> Unit,
    onUndoKnockout: () -> Unit,
    onResetKnockout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOperator = userRole == UserRole.OPERATOR
    val activeGym = gyms.find { it.id == battleState.selectedGymId } ?: gyms.firstOrNull()
    val player1 = fighters.find { it.id == battleState.player1Id } ?: fighters.firstOrNull()
    val player2 = fighters.find { it.id == battleState.player2Id } ?: fighters.getOrNull(1) ?: fighters.firstOrNull()

    var showGymSheet by remember { mutableStateOf(false) }
    var showCreateGymDialog by remember { mutableStateOf(false) }
    var pickingSide by remember { mutableStateOf<Int?>(null) }
    var showCustomHpDialog by remember { mutableStateOf(false) }

    var visibleBanner by remember { mutableStateOf<BattleImpactEvent?>(null) }
    LaunchedEffect(battleState.impactEvent?.eventId) {
        val ev = battleState.impactEvent
        if (ev != null) {
            visibleBanner = ev
            delay(1700L)
            if (visibleBanner?.eventId == ev.eventId) {
                visibleBanner = null
            }
        }
    }

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Read-Only Guard Banner for Public Role
            if (!isOperator) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, RoyalBlueBright, RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalBlue.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Public, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Modo Público / Espectador activo (Solo lectura). Cambia a Mesa en la barra superior para anotar.",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite
                        )
                    }
                }
            }

            // Mode Switcher Strip
            val arenaModes = remember {
                listOf(
                    DomainUtils.MODE_1V1,
                    DomainUtils.MODE_2V2,
                    DomainUtils.MODE_3V3,
                    DomainUtils.MODE_TRIPLES,
                    DomainUtils.MODE_KNOCKOUT
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                arenaModes.forEach { mode ->
                    val selected = activeMode == mode
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CutBadgeShape)
                            .border(
                                1.dp,
                                if (selected) RoyalBlueBright else ArenaBorder,
                                CutBadgeShape
                            )
                            .clickable { onSwitchMode(mode) }
                            .testTag("arena_mode_${mode.lowercase()}"),
                        color = if (selected) RoyalBlue.copy(alpha = 0.34f) else ArenaSurface,
                        shape = CutBadgeShape
                    ) {
                        Text(
                            text = mode.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) PureWhite else TextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Gym / Court Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                color = ArenaSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showGymSheet = true }
                            .padding(vertical = 2.dp)
                            .testTag("gym_selector_button")
                    ) {
                        val gymColor = activeGym?.let { Color(it.accentColorHex) } ?: RoyalBlueBright
                        Icon(Icons.Filled.LocationOn, contentDescription = "Gimnasio", tint = gymColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("GIMNASIO / CANCHA", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(
                                text = activeGym?.name ?: "Seleccionar sede",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = TextSecondary)
                    }
                    if (isOperator) {
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { showCreateGymDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("create_gym_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sede", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        }
                    }
                }
            }

            // Optional Clock Panel (OFF by default)
            OptionalClockPanel(
                clockState = clockState,
                isOperator = isOperator,
                showCloseByTime = activeMode == DomainUtils.MODE_1V1 || activeMode == DomainUtils.MODE_2V2 || activeMode == DomainUtils.MODE_3V3,
                onToggleEnabled = onToggleClockEnabled,
                onToggleRunning = onToggleClockRunning,
                onResetShotClock = onResetShotClock,
                onSetGameClockMode = onSetGameClockMode,
                onToggleAutoCloseByTime = onToggleAutoCloseByTime,
                onCloseMatchByTime = onCloseMatchByTime
            )

            // MODE-SPECIFIC BODY
            when (activeMode) {
                DomainUtils.MODE_2V2, DomainUtils.MODE_3V3 -> {
                    TeamArenaView(
                        state = teamArenaState,
                        fighters = fighters,
                        isOperator = isOperator,
                        onUpdateTargetScore = onUpdateHpLimit,
                        onSetSlotPlayer = onSetTeamSlotPlayer,
                        onRecordAction = onRecordTeamAction,
                        onUndo = onUndoTeamAction,
                        onFinalize = onFinalizeTeamMatch,
                        onReset = onResetTeamMatch
                    )
                }

                DomainUtils.MODE_TRIPLES -> {
                    TriplesArenaView(
                        state = triplesState,
                        fighters = fighters,
                        isOperator = isOperator,
                        onToggleParticipant = onToggleTriplesParticipant,
                        onSelectShooter = onSelectTriplesShooter,
                        onRecordShot = onRecordTriplesShot,
                        onAdvanceRound = onAdvanceTriplesRound,
                        onCrownChampion = onCrownTriplesChampion,
                        onReset = onResetTriples
                    )
                }

                DomainUtils.MODE_KNOCKOUT -> {
                    KnockoutArenaView(
                        state = knockoutState,
                        fighters = fighters,
                        isOperator = isOperator,
                        onToggleParticipant = onToggleKnockoutParticipant,
                        onFrontScores = onKnockoutFrontScores,
                        onElimination = onKnockoutElimination,
                        onUndo = onUndoKnockout,
                        onReset = onResetKnockout
                    )
                }

                else -> {
                    // 1vs1 RPG HP ARENA
                    OneVsOneHpLimitBar(
                        hpLimit = battleState.hpLimit,
                        isOperator = isOperator,
                        onUpdateHpLimit = onUpdateHpLimit,
                        onOpenCustom = { showCustomHpDialog = true }
                    )

                    // Animated Critical Hit / Foul Banner
                    AnimatedVisibility(
                        visible = visibleBanner != null && (visibleBanner?.isCritical == true || visibleBanner?.isFoul == true),
                        enter = scaleIn(spring()) + fadeIn(),
                        exit = fadeOut()
                    ) {
                        visibleBanner?.let { banner ->
                            val bannerColor = if (banner.isFoul) HpWarningAmber else AlertRedBright
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, bannerColor, RoundedCornerShape(10.dp)),
                                shape = RoundedCornerShape(10.dp),
                                color = bannerColor.copy(alpha = 0.22f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (banner.isFoul) Icons.Filled.Warning else Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = bannerColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = banner.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = bannerColor
                                    )
                                }
                            }
                        }
                    }

                    // NBA 2K Broadcast Scorebug Strip
                    val p1Accent = player1?.let { teamAccentColor(it.team) } ?: RoyalBlueBright
                    val p2Accent = player2?.let { teamAccentColor(it.team) } ?: AlertRedBright
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, RoyalBlueBright.copy(alpha = 0.75f), CutCardShape),
                        shape = CutCardShape,
                        color = ArenaSurface
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            p1Accent.copy(alpha = 0.22f),
                                            ArenaSurface,
                                            p2Accent.copy(alpha = 0.22f)
                                        )
                                    )
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(horizontalAlignment = Alignment.Start, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = player1?.name?.substringBefore(" ")?.uppercase() ?: "J1",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p1Accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${battleState.p1Hp} HP",
                                        fontFamily = MontserratFont,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 26.sp,
                                        color = PureWhite
                                    )
                                }

                                Surface(shape = CutBadgeShape, color = RoyalBlue) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = if (battleState.koOutcome != null) "FINAL K.O." else "2K EN VIVO",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                            fontSize = 9.sp
                                        )
                                        Text(
                                            text = "META ${battleState.hpLimit}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite.copy(alpha = 0.85f),
                                            fontSize = 10.sp
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = player2?.name?.substringBefore(" ")?.uppercase() ?: "J2",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p2Accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${battleState.p2Hp} HP",
                                        fontFamily = MontserratFont,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 26.sp,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    // Face-Off Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CombatantCard(
                            sideLabel = "JUGADOR 1",
                            fighter = player1,
                            currentHp = battleState.p1Hp,
                            maxHp = battleState.hpLimit,
                            fouls = battleState.p1Fouls,
                            impactEvent = visibleBanner?.takeIf { it.targetSide == 1 },
                            canPick = isOperator,
                            onPickFighter = { pickingSide = 1 },
                            modifier = Modifier.weight(1f)
                        )
                        CombatantCard(
                            sideLabel = "JUGADOR 2",
                            fighter = player2,
                            currentHp = battleState.p2Hp,
                            maxHp = battleState.hpLimit,
                            fouls = battleState.p2Fouls,
                            impactEvent = visibleBanner?.takeIf { it.targetSide == 2 },
                            canPick = isOperator,
                            onPickFighter = { pickingSide = 2 },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FighterActionColumn(
                            playerName = player1?.name?.substringBefore(" ") ?: "J1",
                            accent = player1?.let { teamAccentColor(it.team) } ?: RoyalBlueBright,
                            enabled = isOperator && battleState.koOutcome == null,
                            onPlusOne = { onScorePoints(1, 1) },
                            onPlusTwo = { onScorePoints(1, 2) },
                            onFoul = { onRecordFoul(1) },
                            tagPrefix = "p1",
                            modifier = Modifier.weight(1f)
                        )
                        FighterActionColumn(
                            playerName = player2?.name?.substringBefore(" ") ?: "J2",
                            accent = player2?.let { teamAccentColor(it.team) } ?: AlertRedBright,
                            enabled = isOperator && battleState.koOutcome == null,
                            onPlusOne = { onScorePoints(2, 1) },
                            onPlusTwo = { onScorePoints(2, 2) },
                            onFoul = { onRecordFoul(2) },
                            tagPrefix = "p2",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Undo & Reset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onUndo,
                            enabled = isOperator && battleState.undoStack.isNotEmpty() && battleState.koOutcome == null,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("undo_action_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(18.dp), tint = ElectricCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Deshacer acción",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isOperator && battleState.undoStack.isNotEmpty() && battleState.koOutcome == null) ElectricCyan else TextMuted
                            )
                        }
                        OutlinedButton(
                            onClick = onResetBattle,
                            enabled = isOperator,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_battle_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reiniciar", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                        }
                    }

                    ArenaLogConsole(logs = battleState.battleLog)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // CINEMATIC K.O. VICTORY OVERLAY (1vs1)
        AnimatedVisibility(
            visible = activeMode == DomainUtils.MODE_1V1 && battleState.koOutcome != null,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut()
        ) {
            battleState.koOutcome?.let { outcome ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ArenaBlack.copy(alpha = 0.92f))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val winnerFighter = if (battleState.p2Hp <= 0 || battleState.p1Hp >= battleState.p2Hp) player1 else player2
                    val accent = winnerFighter?.let { teamAccentColor(it.team) } ?: RoyalBlueBright
                    val leveledUp = outcome.winnerAfterLevel > outcome.winnerBeforeLevel

                    Surface(
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .border(2.dp, accent, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        color = ArenaSurface
                    ) {
                        Column(
                            modifier = Modifier
                                .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.22f), ArenaSurface)))
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(8.dp), color = AlertRedBright) {
                                Text(
                                    text = "¡K.O.! DUELO FINALIZADO",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            FighterAvatar(fighter = winnerFighter, size = 100.dp, cornerRadius = 16.dp, borderWidth = 3.dp)
                            Text(
                                text = "GANADOR: ${outcome.winnerName.uppercase()}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ElectricCyan.copy(alpha = 0.16f),
                                    modifier = Modifier.border(1.dp, ElectricCyan, RoundedCornerShape(8.dp))
                                ) {
                                    Text(
                                        text = "+${outcome.xpGainedWinner} XP GANADOR",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = ArenaSurfaceElevated) {
                                    Text(
                                        text = "+${outcome.xpGainedLoser} XP RIVAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (leveledUp) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = RoyalBlue.copy(alpha = 0.25f),
                                    modifier = Modifier.border(1.dp, RoyalBlueBright, RoundedCornerShape(8.dp))
                                ) {
                                    Text(
                                        text = "⬆ ¡SUBIÓ DE NIVEL! LVL ${outcome.winnerBeforeLevel} → LVL ${outcome.winnerAfterLevel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ElectricCyan,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (!battleState.badgeGrantedInKo && activeGym != null && isOperator) {
                                OutlinedButton(
                                    onClick = onAwardBadge,
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("grant_gym_badge_button"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = Color(activeGym.accentColorHex))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Otorgar ${activeGym.badgeName}", style = MaterialTheme.typography.labelLarge, color = Color(activeGym.accentColorHex))
                                }
                            } else if (battleState.badgeGrantedInKo && activeGym != null) {
                                Text("🏅 ${activeGym.badgeName} otorgada!", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                            }

                            if (battleState.activeTournamentMatchId != null) {
                                Button(
                                    onClick = {
                                        onResetBattle()
                                        onBackToTournament()
                                    },
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("VOLVER AL TORNEO 4v4", style = MaterialTheme.typography.labelLarge)
                                }
                            } else {
                                Button(
                                    onClick = onResetBattle,
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("ko_new_battle_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("NUEVA BATALLA", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGymSheet) {
        ModalBottomSheet(onDismissRequest = { showGymSheet = false }, containerColor = ArenaSurface) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("SELECCIONAR GIMNASIO / CANCHA", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = TextPrimary)
                gyms.forEach { gym ->
                    val selected = gym.id == battleState.selectedGymId
                    val gymColor = Color(gym.accentColorHex)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(if (selected) 1.5.dp else 1.dp, if (selected) gymColor else ArenaBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                onSelectGym(gym.id)
                                showGymSheet = false
                            },
                        color = if (selected) gymColor.copy(alpha = 0.14f) else ArenaSurfaceElevated
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(gym.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text("${gym.badgeName} (${gym.badgeCode})", style = MaterialTheme.typography.bodyMedium, color = gymColor)
                            }
                            Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = gymColor)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    pickingSide?.let { side ->
        FighterQuickPickSheet(
            title = "ELEGIR JUGADOR $side",
            fighters = fighters,
            onDismiss = { pickingSide = null },
            onSelect = { chosen ->
                val newP1 = if (side == 1) chosen.id else battleState.player1Id
                val newP2 = if (side == 2) chosen.id else battleState.player2Id
                onSelectPlayers(newP1, newP2)
                pickingSide = null
            }
        )
    }

    if (showCreateGymDialog) {
        CreateGymDialog(
            onDismiss = { showCreateGymDialog = false },
            onCreate = { name, badgeName, code, hex ->
                onCreateGym(name, badgeName, code, hex)
                showCreateGymDialog = false
            }
        )
    }

    if (showCustomHpDialog) {
        CustomHpLimitDialog(
            currentLimit = battleState.hpLimit,
            onDismiss = { showCustomHpDialog = false },
            onConfirm = { newVal ->
                onUpdateHpLimit(newVal)
                showCustomHpDialog = false
            }
        )
    }
}

@Composable
private fun OneVsOneHpLimitBar(
    hpLimit: Int,
    isOperator: Boolean,
    onUpdateHpLimit: (Int) -> Unit,
    onOpenCustom: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = ArenaSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("META HP:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(7, 11, 15, 21).forEach { target ->
                    val selected = hpLimit == target
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, if (selected) RoyalBlueBright else ArenaBorder, RoundedCornerShape(8.dp))
                            .clickable(enabled = isOperator) { onUpdateHpLimit(target) }
                            .testTag("hp_limit_$target"),
                        color = if (selected) RoyalBlue.copy(alpha = 0.25f) else ArenaSurfaceElevated,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$target",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureWhite else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, if (hpLimit !in listOf(7, 11, 15, 21)) ElectricCyan else ArenaBorder, RoundedCornerShape(8.dp))
                        .clickable(enabled = isOperator) { onOpenCustom() }
                        .testTag("hp_limit_custom"),
                    color = ArenaSurfaceElevated,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (hpLimit !in listOf(7, 11, 15, 21)) "$hpLimit*" else "Otro",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CombatantCard(
    sideLabel: String,
    fighter: FighterEntity?,
    currentHp: Int,
    maxHp: Int,
    fouls: Int,
    impactEvent: BattleImpactEvent?,
    canPick: Boolean,
    onPickFighter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val teamColor = fighter?.let { teamAccentColor(it.team) } ?: RoyalBlueBright
    val hpFraction = if (maxHp > 0) (currentHp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedFraction by animateFloatAsState(
        targetValue = hpFraction,
        animationSpec = spring(stiffness = 380f),
        label = "hp_fraction"
    )

    val isMatchPointDanger = currentHp == 1
    val isPenalized = fouls >= DomainUtils.FOUL_PENALTY_THRESHOLD

    // Dynamic HP colors: Royal Blue / Healthy Green > 50%, Warning Amber 25-50%, Blinking Red <= 25% / Match Point
    val baseHpColor = when {
        hpFraction > 0.50f -> HpHealthyGreen
        hpFraction > 0.25f -> HpWarningAmber
        else -> HpRed
    }
    val animatedHpColor by animateColorAsState(targetValue = baseHpColor, label = "hp_color")

    val infiniteTransition = rememberInfiniteTransition(label = "danger_pulse")
    val dangerAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(animation = tween(420), repeatMode = RepeatMode.Reverse),
        label = "danger_alpha"
    )

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(impactEvent?.eventId) {
        if (impactEvent != null && impactEvent.isCritical) {
            listOf(-16f, 16f, -12f, 12f, -6f, 6f, 0f).forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(40))
            }
        }
    }

    val cardBorderColor = when {
        isMatchPointDanger || isPenalized -> HpRed
        else -> teamColor.copy(alpha = 0.65f)
    }

    Surface(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .border(1.8.dp, cardBorderColor, RoundedCornerShape(6.dp)),
        shape = RoundedCornerShape(6.dp),
        color = com.example.ui.theme.PureBlack
    ) {
        Box {
            MyTeamStarburstBackdrop(
                accent = teamColor,
                modifier = Modifier.fillMaxWidth().height(145.dp)
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(sideLabel, style = MaterialTheme.typography.labelSmall, color = teamColor)
                    IconButton(
                        onClick = onPickFighter,
                        enabled = canPick,
                        modifier = Modifier.testTag("pick_${sideLabel.lowercase().replace(" ", "_")}")
                    ) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Cambiar $sideLabel", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FighterAvatar(fighter = fighter, size = 62.dp, cornerRadius = 5.dp, borderWidth = 1.8.dp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val ovr = fighter?.let { DomainUtils.calculateOvr(it.level, it.wins, it.losses) } ?: 70
                            val archCode = fighter?.archetype?.take(2)?.uppercase() ?: "1V"
                            OvrShieldBadge(ovr = ovr, accent = teamColor, subLabel = archCode)
                            if ((fighter?.currentStreak ?: 0) > 0) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Whatshot, contentDescription = null, tint = HpRed, modifier = Modifier.size(12.dp))
                                    Text("${fighter?.currentStreak}W", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                                }
                            }
                        }
                    }

                    SkewedStatPill(
                        valueText = "$currentHp HP",
                        accent = if (isMatchPointDanger) HpRed else teamColor,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(top = 46.dp)
                    )
                }

                HorizontalDivider(color = ArenaBorder.copy(alpha = 0.6f), thickness = 0.7.dp)

                Text(
                    text = (fighter?.name ?: "Jugador").uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = fighter?.team ?: "SIN EQUIPO",
                    style = MaterialTheme.typography.labelSmall,
                    color = teamColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("HP", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("$currentHp / $maxHp", style = MaterialTheme.typography.labelLarge, color = animatedHpColor, fontWeight = FontWeight.Black)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(ArenaSurfaceHighest)
                            .border(1.dp, ArenaBorder, RoundedCornerShape(7.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedFraction)
                                .height(14.dp)
                                .alpha(if (isMatchPointDanger || hpFraction <= 0.25f) dangerAlpha else 1f)
                                .background(animatedHpColor)
                        )
                    }
                }

                if (isMatchPointDanger) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().alpha(dangerAlpha),
                        shape = RoundedCornerShape(6.dp),
                        color = HpRed.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = "DANGER / MATCH POINT",
                            style = MaterialTheme.typography.labelSmall,
                            color = HpRed,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isPenalized) "PENALIZACIÓN" else "FALTAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPenalized) HpRed else TextMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (i in 1..3) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            i <= fouls && isPenalized -> HpRed
                                            i <= fouls -> HpWarningAmber
                                            else -> ArenaSurfaceHighest
                                        }
                                    )
                            )
                        }
                        if (fouls > 3) {
                            Text("+${fouls - 3}", style = MaterialTheme.typography.labelSmall, color = HpRed)
                        }
                    }
                }
            }

            if (impactEvent != null && !impactEvent.isFoul) {
                Surface(
                    modifier = Modifier.align(Alignment.Center).padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = if (impactEvent.isCritical) AlertRed else RoyalBlueBright
                ) {
                    Text(
                        text = if (impactEvent.isCritical) "-2 HP CRÍTICO!" else "-1 HP",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FighterActionColumn(
    playerName: String,
    accent: Color,
    enabled: Boolean,
    onPlusOne: () -> Unit,
    onPlusTwo: () -> Unit,
    onFoul: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "ATAQUE: ${playerName.uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Button(
            onClick = onPlusOne,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("${tagPrefix}_plus_1_button"),
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = PureWhite),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("+1 CANASTA", style = MaterialTheme.typography.labelLarge, fontSize = 14.sp)
        }
        Button(
            onClick = onPlusTwo,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("${tagPrefix}_plus_2_button"),
            colors = ButtonDefaults.buttonColors(containerColor = ArenaSurfaceElevated, contentColor = PureWhite),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, ElectricCyan)
        ) {
            Icon(Icons.Filled.Bolt, contentDescription = null, tint = AlertRedBright, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("+2 TIRO LEJANO", style = MaterialTheme.typography.labelLarge, fontSize = 12.sp)
        }
        OutlinedButton(
            onClick = onFoul,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("${tagPrefix}_foul_button"),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, AlertRedBright.copy(alpha = 0.6f))
        ) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = AlertRedBright, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("FALTA (FOUL)", style = MaterialTheme.typography.labelSmall, color = AlertRedBright)
        }
    }
}

@Composable
private fun CreateGymDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var badgeName by remember { mutableStateOf("") }
    var badgeCode by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(0xFF2563EBL) }
    val palette = listOf(0xFF2563EBL, 0xFF60A5FAL, 0xFFEF4444L)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        title = {
            Text("NUEVO GIMNASIO / CANCHA", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la cancha / sede") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlueBright,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = badgeName,
                    onValueChange = { badgeName = it },
                    label = { Text("Nombre de su Medalla") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlueBright,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = badgeCode,
                    onValueChange = { badgeCode = it.take(4) },
                    label = { Text("Código (3-4 letras)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlueBright,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    palette.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(if (selectedColor == hex) 3.dp else 0.dp, PureWhite, CircleShape)
                                .clickable { selectedColor = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && badgeName.isNotBlank()) {
                        onCreate(name, badgeName, badgeCode.ifBlank { name.take(3) }, selectedColor)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite)
            ) {
                Text("Crear Sede", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}

@Composable
private fun CustomHpLimitDialog(
    currentLimit: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var input by remember { mutableStateOf(currentLimit.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        title = {
            Text("LÍMITE DE HP PERSONALIZADO", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = TextPrimary)
        },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { v -> input = v.filter { it.isDigit() }.take(2) },
                label = { Text("Puntos / HP (1 - 99)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = ArenaBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(input.toIntOrNull()?.coerceIn(1, 99) ?: currentLimit) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite)
            ) {
                Text("Aplicar", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}
