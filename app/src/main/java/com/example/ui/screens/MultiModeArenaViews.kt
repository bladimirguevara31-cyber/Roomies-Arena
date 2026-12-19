package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.ui.ClockState
import com.example.ui.KnockoutArenaState
import com.example.ui.TeamArenaState
import com.example.ui.TeamPlayerBox
import com.example.ui.TriplesArenaState
import com.example.ui.TriplesShooterState
import com.example.ui.components.FighterAvatar
import com.example.ui.components.teamAccentColor
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OptionalClockPanel(
    clockState: ClockState,
    isOperator: Boolean,
    showCloseByTime: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleRunning: () -> Unit,
    onResetShotClock: (Int?) -> Unit,
    onSetGameClockMode: (Boolean, Int?) -> Unit,
    onToggleAutoCloseByTime: (Boolean) -> Unit,
    onCloseMatchByTime: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                when {
                    clockState.shotClockViolation -> AlertRedBright
                    clockState.isEnabled -> RoyalBlueBright
                    else -> ArenaBorder
                },
                RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        color = ArenaSurface
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (clockState.isEnabled) Icons.Filled.Timer else Icons.Filled.TimerOff,
                        contentDescription = "Estado del reloj",
                        tint = if (clockState.isEnabled) ElectricCyan else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (clockState.isEnabled) "RELOJ: ON" else "RELOJ: OFF",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (clockState.isEnabled) PureWhite else TextSecondary
                        )
                        Text(
                            text = if (clockState.isEnabled) "Posesión y cronómetro activos" else "Modo libre sin límite de tiempo",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
                Switch(
                    checked = clockState.isEnabled,
                    onCheckedChange = onToggleEnabled,
                    enabled = isOperator,
                    modifier = Modifier.testTag("clock_master_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = RoyalBlueBright,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = ArenaSurfaceElevated
                    )
                )
            }

            if (clockState.isEnabled) {
                HorizontalDivider(color = ArenaBorder)

                if (clockState.shotClockViolation) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AlertRed.copy(alpha = 0.25f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, AlertRedBright, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "¡VIOLACIÓN DE POSESIÓN (0s)! TOCA RESET PARA REANUDAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = AlertRedBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // Shot Clock + Game Clock Readout Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Shot clock
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.dp,
                                if (clockState.shotClockRemaining <= 3) AlertRedBright else RoyalBlueBright.copy(alpha = 0.5f),
                                RoundedCornerShape(10.dp)
                            ),
                        shape = RoundedCornerShape(10.dp),
                        color = ArenaSurfaceElevated
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("POSESIÓN", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                            Text(
                                text = "${clockState.shotClockRemaining}s",
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = if (clockState.shotClockRemaining <= 3) AlertRedBright else PureWhite
                            )
                        }
                    }

                    // Game clock
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, ArenaBorder, RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        color = ArenaSurfaceElevated
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (clockState.isGameCountdown) "CUENTA REGRESIVA" else "CRONÓMETRO",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = formatClock(clockState.gameClockSeconds),
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = PureWhite
                            )
                        }
                    }

                    // Play / Pause + Reset Shot
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = onToggleRunning,
                            enabled = isOperator,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (clockState.isRunning) AlertRed else RoyalBlueBright,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("clock_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (clockState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (clockState.isRunning) "Pausar reloj" else "Iniciar reloj",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (clockState.isRunning) "Pausa" else "Iniciar", style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedButton(
                            onClick = { onResetShotClock(null) },
                            enabled = isOperator,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("shot_clock_reset_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset ${clockState.shotClockPresetSeconds}s", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        }
                    }
                }

                // Presets row (Shot 12/14/24 + Game mode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(12, 14, 24).forEach { sec ->
                        ClockPresetChip(
                            label = "${sec}s",
                            selected = clockState.shotClockPresetSeconds == sec,
                            enabled = isOperator,
                            onClick = { onResetShotClock(sec) }
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    ClockPresetChip(
                        label = "Libre",
                        selected = !clockState.isGameCountdown,
                        enabled = isOperator,
                        onClick = { onSetGameClockMode(false, null) }
                    )
                    listOf(300 to "5m", 420 to "7m", 600 to "10m").forEach { (sec, label) ->
                        ClockPresetChip(
                            label = label,
                            selected = clockState.isGameCountdown && clockState.gameClockPresetSeconds == sec,
                            enabled = isOperator,
                            onClick = { onSetGameClockMode(true, sec) }
                        )
                    }
                }

                if (showCloseByTime) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = clockState.autoCloseByTime,
                                onCheckedChange = onToggleAutoCloseByTime,
                                enabled = isOperator,
                                colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = RoyalBlueBright)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cerrar al llegar a 0:00", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        OutlinedButton(
                            onClick = onCloseMatchByTime,
                            enabled = isOperator,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AlertRedBright)
                        ) {
                            Text("Cerrar x Tiempo", style = MaterialTheme.typography.labelSmall, color = AlertRedBright)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockPresetChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, if (selected) RoyalBlueBright else ArenaBorder, RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick),
        color = if (selected) RoyalBlue.copy(alpha = 0.25f) else ArenaSurfaceElevated,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) PureWhite else TextSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        )
    }
}

private fun formatClock(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%02d:%02d".format(m, s)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamArenaView(
    state: TeamArenaState,
    fighters: List<FighterEntity>,
    isOperator: Boolean,
    onUpdateTargetScore: (Int) -> Unit,
    onSetSlotPlayer: (side: Int, slotIndex: Int, fighterId: String) -> Unit,
    onRecordAction: (fighterId: String, points: Int, isFoul: Boolean) -> Unit,
    onUndo: () -> Unit,
    onFinalize: () -> Unit,
    onReset: () -> Unit
) {
    var pickingSlot by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Target Score Strip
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
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("META ${state.teamSize}vs${state.teamSize}:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(11, 15, 21).forEach { target ->
                        ClockPresetChip(
                            label = "$target",
                            selected = state.targetScore == target,
                            enabled = isOperator && state.winnerTeam == null,
                            onClick = { onUpdateTargetScore(target) }
                        )
                    }
                }
            }
        }

        // Team Broadcast Scoreboard
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, RoyalBlueBright.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            color = ArenaSurface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.Start, modifier = Modifier.weight(1f)) {
                    Text(state.teamALabel, style = MaterialTheme.typography.labelSmall, color = RoyalBlueBright)
                    Text(
                        text = "${state.teamAScore}",
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 36.sp,
                        color = PureWhite
                    )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = RoyalBlue) {
                    Text(
                        text = if (state.winnerTeam != null) "FINAL" else "${state.teamSize}vs${state.teamSize}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                    Text(state.teamBLabel, style = MaterialTheme.typography.labelSmall, color = AlertRedBright)
                    Text(
                        text = "${state.teamBScore}",
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 36.sp,
                        color = PureWhite
                    )
                }
            }
        }

        if (state.winnerTeam != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, RoyalBlueBright, RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                color = RoyalBlue.copy(alpha = 0.22f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = PureWhite, modifier = Modifier.size(30.dp))
                    Text(
                        text = "GANADOR: ${state.winnerTeam} (${state.teamAScore} - ${state.teamBScore})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = PureWhite
                    )
                    Button(
                        onClick = onReset,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite)
                    ) {
                        Text("Nuevo Partido ${state.teamSize}vs${state.teamSize}")
                    }
                }
            }
        }

        // Team A Box Score Cards
        Text(state.teamALabel, style = MaterialTheme.typography.labelLarge, color = RoyalBlueBright)
        state.teamAIds.forEachIndexed { idx, fighterId ->
            val f = fighters.find { it.id == fighterId }
            val box = state.boxScores[fighterId] ?: TeamPlayerBox()
            TeamPlayerActionRow(
                fighter = f,
                box = box,
                accent = RoyalBlueBright,
                enabled = isOperator && state.winnerTeam == null,
                onSwap = { pickingSlot = 1 to idx },
                onPlus1 = { onRecordAction(fighterId, 1, false) },
                onPlus2 = { onRecordAction(fighterId, 2, false) },
                onFoul = { onRecordAction(fighterId, 0, true) }
            )
        }

        // Team B Box Score Cards
        Text(state.teamBLabel, style = MaterialTheme.typography.labelLarge, color = AlertRedBright)
        state.teamBIds.forEachIndexed { idx, fighterId ->
            val f = fighters.find { it.id == fighterId }
            val box = state.boxScores[fighterId] ?: TeamPlayerBox()
            TeamPlayerActionRow(
                fighter = f,
                box = box,
                accent = AlertRedBright,
                enabled = isOperator && state.winnerTeam == null,
                onSwap = { pickingSlot = 2 to idx },
                onPlus1 = { onRecordAction(fighterId, 1, false) },
                onPlus2 = { onRecordAction(fighterId, 2, false) },
                onFoul = { onRecordAction(fighterId, 0, true) }
            )
        }

        // Action Bar
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onUndo,
                enabled = isOperator && state.undoStack.isNotEmpty() && state.winnerTeam == null,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Deshacer", color = ElectricCyan)
            }
            Button(
                onClick = onFinalize,
                enabled = isOperator && state.winnerTeam == null,
                modifier = Modifier.weight(1f).height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Cerrar Partido")
            }
        }

        ArenaLogConsole(logs = state.logs)
    }

    pickingSlot?.let { (side, slotIndex) ->
        FighterQuickPickSheet(
            title = "ELEGIR JUGADOR (${if (side == 1) state.teamALabel else state.teamBLabel})",
            fighters = fighters,
            onDismiss = { pickingSlot = null },
            onSelect = { chosen ->
                onSetSlotPlayer(side, slotIndex, chosen.id)
                pickingSlot = null
            }
        )
    }
}

@Composable
private fun TeamPlayerActionRow(
    fighter: FighterEntity?,
    box: TeamPlayerBox,
    accent: Color,
    enabled: Boolean,
    onSwap: () -> Unit,
    onPlus1: () -> Unit,
    onPlus2: () -> Unit,
    onFoul: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = ArenaSurface
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    FighterAvatar(fighter = fighter, size = 40.dp, cornerRadius = 8.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = fighter?.name ?: "Jugador",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${box.totalPts} PTS (${box.pts1}×1p • ${box.pts2}×2p) • ${box.fouls} F",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                }
                IconButton(onClick = onSwap, enabled = enabled) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = "Cambiar jugador", tint = TextSecondary)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPlus1,
                    enabled = enabled,
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = PureWhite),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("+1", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onPlus2,
                    enabled = enabled,
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaSurfaceElevated, contentColor = PureWhite),
                    border = BorderStroke(1.dp, ElectricCyan),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("+2", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onFoul,
                    enabled = enabled,
                    modifier = Modifier.weight(1f).height(48.dp),
                    border = BorderStroke(1.dp, AlertRedBright.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Falta", style = MaterialTheme.typography.labelSmall, color = AlertRedBright)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TriplesArenaView(
    state: TriplesArenaState,
    fighters: List<FighterEntity>,
    isOperator: Boolean,
    onToggleParticipant: (String) -> Unit,
    onSelectShooter: (Int) -> Unit,
    onRecordShot: (points: Int, isMiss: Boolean) -> Unit,
    onAdvanceRound: () -> Unit,
    onCrownChampion: () -> Unit,
    onReset: () -> Unit
) {
    val activeId = state.participantIds.getOrNull(state.activeIndex)
    val activeFighter = fighters.find { it.id == activeId }
    val activeStat = activeId?.let { state.shooterStats[it] } ?: TriplesShooterState()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth().border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            color = ArenaSurface
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("COMPETENCIA DE TRIPLES", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                    Text("RONDA ${state.round}", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    fighters.forEach { f ->
                        val selected = state.participantIds.contains(f.id)
                        FilterChip(
                            selected = selected,
                            enabled = isOperator && state.championId == null,
                            onClick = { onToggleParticipant(f.id) },
                            label = { Text(f.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue.copy(alpha = 0.28f),
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }
        }

        // Shooter Turn Pills
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.participantIds.forEachIndexed { idx, id ->
                val f = fighters.find { it.id == id }
                val st = state.shooterStats[id] ?: TriplesShooterState()
                val isCurrent = idx == state.activeIndex
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.5.dp, if (isCurrent) RoyalBlueBright else ArenaBorder, RoundedCornerShape(10.dp))
                        .clickable(enabled = isOperator && state.championId == null) { onSelectShooter(idx) },
                    color = if (isCurrent) RoyalBlue.copy(alpha = 0.28f) else ArenaSurfaceElevated
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(f?.name ?: "Tirador", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                        Text("${st.totalPoints} PTS • Racha ${st.streak}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    }
                }
            }
        }

        // Active Shooter Spotlight
        Surface(
            modifier = Modifier.fillMaxWidth().border(1.5.dp, RoyalBlueBright, RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            color = ArenaSurface
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FighterAvatar(fighter = activeFighter, size = 56.dp, cornerRadius = 10.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TIRANDO AHORA", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        Text(activeFighter?.name ?: "---", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = PureWhite)
                        Text(
                            text = "${activeStat.totalPoints} PTS • ${activeStat.totalMade}/${activeStat.totalAttempts} • Mejor Racha ${activeStat.bestStreak}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onRecordShot(1, false) },
                        enabled = isOperator && state.championId == null,
                        modifier = Modifier.weight(1f).height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("+1 NORMAL", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { onRecordShot(2, false) },
                        enabled = isOperator && state.championId == null,
                        modifier = Modifier.weight(1f).height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed, contentColor = PureWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("+2 MONEY", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { onRecordShot(0, true) },
                        enabled = isOperator && state.championId == null,
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("FALLO", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onAdvanceRound,
                        enabled = isOperator && state.championId == null,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.SkipNext, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ronda +1", color = ElectricCyan)
                    }
                    Button(
                        onClick = onCrownChampion,
                        enabled = isOperator && state.championId == null,
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue, contentColor = PureWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Coronar")
                    }
                }
            }
        }

        state.championId?.let { champId ->
            val champ = fighters.find { it.id == champId }
            Surface(
                modifier = Modifier.fillMaxWidth().border(1.5.dp, RoyalBlueBright, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                color = RoyalBlue.copy(alpha = 0.25f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🏆 CAMPEÓN: ${champ?.name ?: champId} (+150 XP)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = PureWhite)
                    Button(onClick = onReset, colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite)) {
                        Text("Reiniciar")
                    }
                }
            }
        }

        ArenaLogConsole(logs = state.logs)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnockoutArenaView(
    state: KnockoutArenaState,
    fighters: List<FighterEntity>,
    isOperator: Boolean,
    onToggleParticipant: (String) -> Unit,
    onFrontScores: () -> Unit,
    onElimination: () -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit
) {
    val front = state.queueIds.getOrNull(0)?.let { id -> fighters.find { it.id == id } }
    val back = state.queueIds.getOrNull(1)?.let { id -> fighters.find { it.id == id } }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (state.eliminatedIds.isEmpty() && state.championId == null) {
            Surface(
                modifier = Modifier.fillMaxWidth().border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                color = ArenaSurface
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PARTICIPANTES EN FILA KNOCKOUT", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        fighters.forEach { f ->
                            val selected = state.participantIds.contains(f.id)
                            FilterChip(
                                selected = selected,
                                enabled = isOperator,
                                onClick = { onToggleParticipant(f.id) },
                                label = { Text(f.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AlertRed.copy(alpha = 0.25f),
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                }
            }
        }

        // Front vs Back Face-off
        Surface(
            modifier = Modifier.fillMaxWidth().border(1.5.dp, AlertRedBright.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            color = ArenaSurface
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("DUELO EN LA LÍNEA (${state.queueIds.size} ACTIVOS)", style = MaterialTheme.typography.labelLarge, color = AlertRedBright)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f).border(1.dp, RoyalBlueBright, RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        color = ArenaSurfaceElevated
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ADELANTE", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                            Spacer(modifier = Modifier.height(6.dp))
                            FighterAvatar(fighter = front, size = 50.dp, cornerRadius = 10.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(front?.name ?: "---", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = PureWhite, maxLines = 1)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f).border(1.dp, AlertRedBright, RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        color = ArenaSurfaceElevated
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ATRÁS (CAZADOR)", style = MaterialTheme.typography.labelSmall, color = AlertRedBright)
                            Spacer(modifier = Modifier.height(6.dp))
                            FighterAvatar(fighter = back, size = 50.dp, cornerRadius = 10.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(back?.name ?: "---", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = PureWhite, maxLines = 1)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onFrontScores,
                        enabled = isOperator && state.championId == null && state.queueIds.size >= 2,
                        modifier = Modifier.weight(1f).height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Anota Adelante", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onElimination,
                        enabled = isOperator && state.championId == null && state.queueIds.size >= 2,
                        modifier = Modifier.weight(1f).height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed, contentColor = PureWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Eliminado 💀", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onUndo,
                        enabled = isOperator && state.undoStack.isNotEmpty() && state.championId == null,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Deshacer", color = ElectricCyan)
                    }
                    OutlinedButton(
                        onClick = onReset,
                        enabled = isOperator,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reiniciar", color = TextSecondary)
                    }
                }
            }
        }

        state.championId?.let { champId ->
            val champ = fighters.find { it.id == champId }
            Surface(
                modifier = Modifier.fillMaxWidth().border(1.5.dp, RoyalBlueBright, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                color = RoyalBlue.copy(alpha = 0.25f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🏆 SOBREVIVIENTE: ${champ?.name ?: champId} (+150 XP)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = PureWhite)
                    Button(onClick = onReset, colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite)) {
                        Text("Otra Ronda")
                    }
                }
            }
        }

        ArenaLogConsole(logs = state.logs)
    }
}

@Composable
fun ArenaLogConsole(logs: List<String>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF040609)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "CONSOLA DE ARENA EN VIVO",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            logs.take(5).forEachIndexed { idx, line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idx == 0) TextPrimary else TextSecondary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FighterQuickPickSheet(
    title: String,
    fighters: List<FighterEntity>,
    onDismiss: () -> Unit,
    onSelect: (FighterEntity) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ArenaSurface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = TextPrimary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = TextSecondary)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(360.dp)
            ) {
                items(fighters, key = { it.id }) { fighter ->
                    val teamColor = teamAccentColor(fighter.team)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, ArenaBorder, RoundedCornerShape(10.dp))
                            .clickable { onSelect(fighter) },
                        color = ArenaSurfaceElevated
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            FighterAvatar(fighter = fighter, size = 46.dp, cornerRadius = 8.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fighter.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text("${fighter.team} • ${fighter.archetype} • LVL ${fighter.level}", style = MaterialTheme.typography.bodyMedium, color = teamColor)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
