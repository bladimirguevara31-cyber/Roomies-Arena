package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.TournamentConfigEntity
import com.example.data.TournamentMatchEntity
import com.example.ui.components.EditorialStatTile
import com.example.ui.components.FighterAvatar
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaSurfaceHighest
import com.example.ui.theme.CalleAccent
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HpGreen
import com.example.ui.theme.HpYellow
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoomiesAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TournamentScreen(
    fighters: List<FighterEntity>,
    config: TournamentConfigEntity?,
    matches: List<TournamentMatchEntity>,
    onSetupTournament: (format: String, roomiesIds: List<String>, calleIds: List<String>) -> Unit,
    onSendMatchToArena: (TournamentMatchEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFormat = config?.format ?: DomainUtils.FORMAT_KING_OF_COURT
    var showRosterSheet by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. GLOBAL BROADCAST SCOREBOARD BANNER
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = ArenaSurface
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    ) {
                        drawCircle(
                            color = PureWhite.copy(alpha = 0.04f),
                            radius = size.height * 0.55f,
                            center = center,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                    Text(
                        text = "4 VS 4",
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 62.sp,
                        color = PureWhite.copy(alpha = 0.04f),
                        modifier = Modifier.align(Alignment.Center)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "TORNEO OFICIAL • DUELOS 1vs1",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "TEAM ROOMIES",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoomiesAccent,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "${config?.roomiesWins ?: 0}",
                                    fontFamily = MontserratFont,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 40.sp,
                                    color = PureWhite
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CobaltBlue
                            ) {
                                Text(
                                    text = if (config?.championTeam != null) "FINAL" else "SERIE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "TEAM CALLE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CalleAccent,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "${config?.calleWins ?: 0}",
                                    fontFamily = MontserratFont,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 40.sp,
                                    color = PureWhite
                                )
                            }
                        }

                        // 3 Floating KPI Tiles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val completedCount = matches.count { it.isCompleted }
                            EditorialStatTile(
                                label = "JUGADOS",
                                value = "$completedCount",
                                isCenterDark = false,
                                modifier = Modifier.weight(1f)
                            )
                            EditorialStatTile(
                                label = "FORMATO",
                                value = if (activeFormat == DomainUtils.FORMAT_KING_OF_COURT) "REY" else "LLAVE",
                                isCenterDark = true,
                                modifier = Modifier.weight(1f)
                            )
                            EditorialStatTile(
                                label = "PENDIENTES",
                                value = "${matches.count { !it.isCompleted }}",
                                isCenterDark = false,
                                modifier = Modifier.weight(1f)
                            )
                        }

                    config?.championTeam?.let { champTeam ->
                        val champFighter = fighters.find { it.id == config.championPlayerId }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, HpYellow, RoundedCornerShape(10.dp)),
                            shape = RoundedCornerShape(10.dp),
                            color = HpYellow.copy(alpha = 0.18f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = HpYellow
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "CAMPEÓN: $champTeam" +
                                        (champFighter?.let { " • MVP: ${it.name}" } ?: ""),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = HpYellow
                                )
                            }
                        }
                    }
                }
            }
            }

            // 2. FORMAT SWITCHER & ROSTER CONFIG
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                color = ArenaSurface
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "FORMATO DE AVANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isKotc = activeFormat == DomainUtils.FORMAT_KING_OF_COURT
                        FormatCardButton(
                            title = "Rey de la Cancha",
                            subtitle = "Ganador sigue hasta eliminar 4",
                            selected = isKotc,
                            onClick = {
                                val rIds = DomainUtils.parseIdList(config?.roomiesRosterIds ?: "")
                                    .ifEmpty { defaultRoster(fighters, DomainUtils.TEAM_ROOMIES) }
                                val cIds = DomainUtils.parseIdList(config?.calleRosterIds ?: "")
                                    .ifEmpty { defaultRoster(fighters, DomainUtils.TEAM_CALLE) }
                                onSetupTournament(DomainUtils.FORMAT_KING_OF_COURT, rIds, cIds)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("format_king_of_court")
                        )
                        FormatCardButton(
                            title = "Llaves Directas 1v1",
                            subtitle = "Cuartos, Semifinal y Final",
                            selected = !isKotc,
                            onClick = {
                                val rIds = DomainUtils.parseIdList(config?.roomiesRosterIds ?: "")
                                    .ifEmpty { defaultRoster(fighters, DomainUtils.TEAM_ROOMIES) }
                                val cIds = DomainUtils.parseIdList(config?.calleRosterIds ?: "")
                                    .ifEmpty { defaultRoster(fighters, DomainUtils.TEAM_CALLE) }
                                onSetupTournament(DomainUtils.FORMAT_BRACKET_1V1, rIds, cIds)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("format_direct_bracket")
                        )
                    }

                    OutlinedButton(
                        onClick = { showRosterSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("configure_rosters_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (matches.isEmpty()) "Armar Equipos (4v4) e Iniciar Torneo" else "Reconfigurar Quintetos / Reiniciar Llave",
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricCyan
                        )
                    }
                }
            }

            // 3. ACTIVE MATCHES / BRACKET LIST
            if (matches.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    color = ArenaSurface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsBasketball,
                            contentDescription = null,
                            tint = HpGreen,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "TORNEO LISTO PARA ARRANCAR",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = "Selecciona hasta 4 combatientes por bando y genera automáticamente los cruces 1vs1.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                val rIds = defaultRoster(fighters, DomainUtils.TEAM_ROOMIES)
                                val cIds = defaultRoster(fighters, DomainUtils.TEAM_CALLE)
                                onSetupTournament(activeFormat, rIds, cIds)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HpGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("quick_start_tournament_button")
                        ) {
                            Text("Generar Cruces Rápidos", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            } else {
                Text(
                    text = "CRUCES DEL TORNEO",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                matches.forEach { match ->
                    val p1 = fighters.find { it.id == match.player1Id }
                    val p2 = fighters.find { it.id == match.player2Id }
                    TournamentMatchCard(
                        match = match,
                        player1 = p1,
                        player2 = p2,
                        onSendToArena = { onSendMatchToArena(match) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showRosterSheet) {
        RosterBuilderSheet(
            fighters = fighters,
            initialFormat = activeFormat,
            initialRoomies = DomainUtils.parseIdList(config?.roomiesRosterIds ?: ""),
            initialCalle = DomainUtils.parseIdList(config?.calleRosterIds ?: ""),
            onDismiss = { showRosterSheet = false },
            onConfirm = { fmt, rIds, cIds ->
                onSetupTournament(fmt, rIds, cIds)
                showRosterSheet = false
            }
        )
    }
}

private fun defaultRoster(fighters: List<FighterEntity>, team: String): List<String> {
    val teamFighters = fighters.filter { it.team == team }.take(4).map { it.id }
    if (teamFighters.isNotEmpty()) return teamFighters
    return fighters.take(2).map { it.id }
}

@Composable
private fun FormatCardButton(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) HpGreen else ArenaBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        color = if (selected) HpGreen.copy(alpha = 0.14f) else ArenaSurfaceElevated,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) HpGreen else TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun TournamentMatchCard(
    match: TournamentMatchEntity,
    player1: FighterEntity?,
    player2: FighterEntity?,
    onSendToArena: () -> Unit
) {
    val canFight = !match.isCompleted && player1 != null && player2 != null
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (match.isCompleted) ArenaBorder else ElectricCyan.copy(alpha = 0.55f),
                RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        color = ArenaSurface
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.roundName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                if (match.isCompleted) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = HpYellow.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "FINALIZADO • ${match.scoreSummary ?: ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = HpYellow,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (canFight) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = HpGreen.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "EN ESPERA",
                            style = MaterialTheme.typography.labelSmall,
                            color = HpGreen,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Text(
                        text = "POR DEFINIR",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Slot 1
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    FighterAvatar(fighter = player1, size = 44.dp, cornerRadius = 8.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = player1?.name ?: "Por definir",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (match.winnerId == player1?.id && player1 != null) FontWeight.Black else FontWeight.SemiBold,
                            color = if (match.winnerId == player1?.id && player1 != null) HpGreen else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = player1?.team ?: "---",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoomiesAccent,
                            maxLines = 1
                        )
                    }
                }

                Text(
                    text = "VS",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // Slot 2
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = player2?.name ?: "Por definir",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (match.winnerId == player2?.id && player2 != null) FontWeight.Black else FontWeight.SemiBold,
                            color = if (match.winnerId == player2?.id && player2 != null) HpGreen else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = player2?.team ?: "---",
                            style = MaterialTheme.typography.labelSmall,
                            color = CalleAccent,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FighterAvatar(fighter = player2, size = 44.dp, cornerRadius = 8.dp)
                }
            }

            if (canFight) {
                Button(
                    onClick = onSendToArena,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("send_to_arena_${match.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HpGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ENVIAR A LA ARENA", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RosterBuilderSheet(
    fighters: List<FighterEntity>,
    initialFormat: String,
    initialRoomies: List<String>,
    initialCalle: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, List<String>, List<String>) -> Unit
) {
    val selectedRoomies = remember {
        mutableStateListOf<String>().apply {
            addAll(initialRoomies.filter { id -> fighters.any { it.id == id } }.take(4))
        }
    }
    val selectedCalle = remember {
        mutableStateListOf<String>().apply {
            addAll(initialCalle.filter { id -> fighters.any { it.id == id } }.take(4))
        }
    }
    var format by remember { mutableStateOf(initialFormat) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ARMAR EQUIPOS 4 VS. 4",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )

            Text(
                text = "TEAM ROOMIES (${selectedRoomies.size}/4)",
                style = MaterialTheme.typography.labelLarge,
                color = RoomiesAccent
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fighters.forEach { fighter ->
                    val inRoomies = selectedRoomies.contains(fighter.id)
                    val inCalle = selectedCalle.contains(fighter.id)
                    FilterChip(
                        selected = inRoomies,
                        enabled = !inCalle,
                        onClick = {
                            if (inRoomies) selectedRoomies.remove(fighter.id)
                            else if (selectedRoomies.size < 4) selectedRoomies.add(fighter.id)
                        },
                        label = { Text("${fighter.name} (L${fighter.level})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoomiesAccent.copy(alpha = 0.2f),
                            selectedLabelColor = RoomiesAccent,
                            containerColor = ArenaSurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Text(
                text = "TEAM CALLE (${selectedCalle.size}/4)",
                style = MaterialTheme.typography.labelLarge,
                color = CalleAccent
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fighters.forEach { fighter ->
                    val inCalle = selectedCalle.contains(fighter.id)
                    val inRoomies = selectedRoomies.contains(fighter.id)
                    FilterChip(
                        selected = inCalle,
                        enabled = !inRoomies,
                        onClick = {
                            if (inCalle) selectedCalle.remove(fighter.id)
                            else if (selectedCalle.size < 4) selectedCalle.add(fighter.id)
                        },
                        label = { Text("${fighter.name} (L${fighter.level})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CalleAccent.copy(alpha = 0.2f),
                            selectedLabelColor = CalleAccent,
                            containerColor = ArenaSurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Button(
                onClick = { onConfirm(format, selectedRoomies.toList(), selectedCalle.toList()) },
                enabled = selectedRoomies.isNotEmpty() && selectedCalle.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HpGreen, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("CONFIRMAR Y GENERAR LLAVES", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
