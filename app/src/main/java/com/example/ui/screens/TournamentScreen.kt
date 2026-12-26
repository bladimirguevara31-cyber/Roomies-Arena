package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.GroupTournamentLogic
import com.example.data.TournamentConfigEntity
import com.example.data.TournamentMatchEntity
import com.example.ui.components.BroadcastSectionHeader
import com.example.ui.components.CutBadgeShape
import com.example.ui.components.CutCardShape
import com.example.ui.components.EditorialStatTile
import com.example.ui.components.FighterAvatar
import com.example.ui.theme.AlertRedBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CalleAccent
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoomiesAccent
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TournamentScreen(
    fighters: List<FighterEntity>,
    config: TournamentConfigEntity?,
    matches: List<TournamentMatchEntity>,
    onSetupTournament: (format: String, roomiesIds: List<String>, calleIds: List<String>, tournamentName: String?, targetPlayerCount: Int?) -> Unit,
    onSetupGroupTournament: (groups: Map<String, List<String>>, tournamentName: String?, targetPlayerCount: Int?) -> Unit,
    onUpdateTournamentDetails: (tournamentName: String, targetPlayerCount: Int) -> Unit,
    onSendMatchToArena: (TournamentMatchEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFormat = config?.format ?: DomainUtils.FORMAT_KING_OF_COURT
    val tournamentTitle = config?.tournamentName?.takeIf { it.isNotBlank() } ?: "Copa Roomies Arena"
    val targetCount = config?.targetPlayerCount ?: 12
    val isGroupsMode = activeFormat == DomainUtils.FORMAT_GROUPS_KNOCKOUT
    var showRosterSheet by remember { mutableStateOf(false) }
    var showGroupBuilderSheet by remember { mutableStateOf(false) }
    var showDetailsDialog by remember { mutableStateOf(false) }

    val fightersById = remember(fighters) { fighters.associateBy { it.id } }
    val groupStandings = remember(isGroupsMode, matches, fightersById) {
        if (isGroupsMode) GroupTournamentLogic.computeAllGroupStandings(matches, fightersById)
        else emptyMap()
    }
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
                    .border(1.5.dp, RoyalBlueBright.copy(alpha = 0.7f), CutCardShape),
                shape = CutCardShape,
                color = ArenaSurface
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    ) {
                        drawCircle(
                            color = RoyalBlueBright.copy(alpha = 0.08f),
                            radius = size.height * 0.58f,
                            center = center,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                    }
                    Text(
                        text = if (isGroupsMode) "GRUPOS" else "4 VS 4",
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 58.sp,
                        color = PureWhite.copy(alpha = 0.04f),
                        modifier = Modifier.align(Alignment.Center)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Spacer(modifier = Modifier.width(36.dp))
                            Text(
                                text = tournamentTitle.uppercase(),
                                fontFamily = MontserratFont,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            IconButton(
                                onClick = { showDetailsDialog = true },
                                modifier = Modifier.testTag("edit_tournament_details_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Editar detalles del torneo",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = if (isGroupsMode) {
                                "GRUPOS • TOP 2 → LLAVES • META: $targetCount JUG."
                            } else {
                                "DUELOS 1vs1 • META: $targetCount JUG."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )

                        if (isGroupsMode) {
                            val participantCount = groupStandings.values.sumOf { it.size }
                            val groupCount = groupStandings.size
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("JUGADORES", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        text = "$participantCount/$targetCount",
                                        fontFamily = MontserratFont,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 30.sp,
                                        color = PureWhite
                                    )
                                }
                                Surface(shape = CutBadgeShape, color = RoyalBlueBright) {
                                    Text(
                                        text = if (config?.championPlayerId != null) "FINAL" else "COPA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("GRUPOS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        text = "$groupCount",
                                        fontFamily = MontserratFont,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 36.sp,
                                        color = ElectricCyan
                                    )
                                }
                            }
                        } else {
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

                                Surface(shape = CutBadgeShape, color = RoyalBlueBright) {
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
                        }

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
                                value = when (activeFormat) {
                                    DomainUtils.FORMAT_GROUPS_KNOCKOUT -> "GRUPOS"
                                    DomainUtils.FORMAT_KING_OF_COURT -> "REY"
                                    else -> "LLAVE"
                                },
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
                            val champFighter = fightersById[config.championPlayerId]
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, ElectricCyan, CutBadgeShape),
                                shape = CutBadgeShape,
                                color = RoyalBlue.copy(alpha = 0.28f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = ElectricCyan
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isGroupsMode && champFighter != null) {
                                            "CAMPEÓN: ${champFighter.name} (${champFighter.team})"
                                        } else {
                                            "CAMPEÓN: $champTeam" + (champFighter?.let { " • MVP: ${it.name}" } ?: "")
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. FORMAT SWITCHER & CONFIG
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaBorder, CutCardShape),
                shape = CutCardShape,
                color = ArenaSurface
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "FORMATO DE TORNEO",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isKotc = activeFormat == DomainUtils.FORMAT_KING_OF_COURT
                        val isBracket = activeFormat == DomainUtils.FORMAT_BRACKET_1V1
                        FormatCardButton(
                            title = "Rey de Cancha",
                            subtitle = "4v4 • Ganador sigue",
                            selected = isKotc,
                            onClick = {
                                val rIds = DomainUtils.parseIdList(config?.roomiesRosterIds ?: "")
                                    .ifEmpty { defaultRoster(fighters, DomainUtils.TEAM_ROOMIES) }
                                val cIds = DomainUtils.parseIdList(config?.calleRosterIds ?: "")
                                    .ifEmpty { defaultRoster(fighters, DomainUtils.TEAM_CALLE) }
                                onSetupTournament(DomainUtils.FORMAT_KING_OF_COURT, rIds, cIds, tournamentTitle, targetCount)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("format_king_of_court")
                        )
                        FormatCardButton(
                            title = "Llaves 4v4",
                            subtitle = "Eliminación directa",
                            selected = isBracket,
                            onClick = {
                                val rIds = DomainUtils.parseIdList(config?.roomiesRosterIds ?: "")
                                    .ifEmpty { defaultRoster(fighters, DomainUtils.TEAM_ROOMIES) }
                                val cIds = DomainUtils.parseIdList(config?.calleRosterIds ?: "")
                                    .ifEmpty { defaultRoster(fighters, DomainUtils.TEAM_CALLE) }
                                onSetupTournament(DomainUtils.FORMAT_BRACKET_1V1, rIds, cIds, tournamentTitle, targetCount)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("format_direct_bracket")
                        )
                    }

                    // Prominent New Format: Grupos + Eliminatoria (4+, Estándar 12 = 4×3)
                    FormatCardButton(
                        title = "Grupos + Eliminatoria (4+ / Estándar 12)",
                        subtitle = "4 grupos de 3 jugadores • Clasifican los 2 mejores a Cuartos, Semifinal y Final",
                        selected = isGroupsMode,
                        onClick = { showGroupBuilderSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("format_groups_knockout")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (isGroupsMode) showGroupBuilderSheet = true else showRosterSheet = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("configure_rosters_button"),
                            border = BorderStroke(1.dp, RoyalBlueBright.copy(alpha = 0.7f)),
                            shape = CutBadgeShape
                        ) {
                            Icon(
                                imageVector = if (isGroupsMode) Icons.Filled.Groups else Icons.Filled.Tune,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isGroupsMode) "Organizar Grupos" else "Armar 4 vs 4",
                                style = MaterialTheme.typography.labelLarge,
                                color = ElectricCyan
                            )
                        }
                    }
                }
            }

            // 3. CONTENT: GROUP STANDINGS + FIXTURES + BRACKET OR CLASSIC MATCHES
            if (matches.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArenaBorder, CutCardShape),
                    shape = CutCardShape,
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
                            tint = RoyalBlueBright,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "TORNEO LISTO PARA ARRANCAR",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = "Elige Grupos + Eliminatoria (desde 4 jugadores, estándar 12 en 4×3) o un cruce clásico 4 vs. 4.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showGroupBuilderSheet = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalBlueBright,
                                    contentColor = PureWhite
                                ),
                                shape = CutBadgeShape,
                                modifier = Modifier.testTag("start_groups_tournament_button")
                            ) {
                                Text("Torneo Grupos", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = {
                                    val rIds = defaultRoster(fighters, DomainUtils.TEAM_ROOMIES)
                                    val cIds = defaultRoster(fighters, DomainUtils.TEAM_CALLE)
                                    onSetupTournament(DomainUtils.FORMAT_KING_OF_COURT, rIds, cIds, tournamentTitle, rIds.size + cIds.size)
                                },
                                shape = CutBadgeShape,
                                modifier = Modifier.testTag("quick_start_tournament_button")
                            ) {
                                Text("Rápido 4v4", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                            }
                        }
                    }
                }
            } else if (isGroupsMode) {
                BroadcastSectionHeader(title = "TABLA DE POSICIONES", tag = "TOP 2 CLASIFICAN")
                GroupStandingsSection(
                    standingsByGroup = groupStandings,
                    matches = matches,
                    fightersById = fightersById
                )

                val groupMatches = matches.filter { GroupTournamentLogic.parseGroupLetter(it.roundName) != null }
                val qfMatches = matches.filter { it.id.startsWith("tm_gqf_") }
                val sfMatches = matches.filter { it.id.startsWith("tm_gsf_") }
                val finalMatches = matches.filter { it.id == "tm_gfinal" }

                if (groupMatches.isNotEmpty()) {
                    BroadcastSectionHeader(title = "FASE DE GRUPOS", tag = "${groupMatches.count { it.isCompleted }}/${groupMatches.size}")
                    groupMatches.forEach { match ->
                        TournamentMatchCard(
                            match = match,
                            player1 = fightersById[match.player1Id],
                            player2 = fightersById[match.player2Id],
                            onSendToArena = { onSendMatchToArena(match) }
                        )
                    }
                }
                if (qfMatches.isNotEmpty()) {
                    BroadcastSectionHeader(title = "CUARTOS DE FINAL", tag = "8 → 4", accent = RoyalBlueBright)
                    qfMatches.forEach { match ->
                        TournamentMatchCard(
                            match = match,
                            player1 = fightersById[match.player1Id],
                            player2 = fightersById[match.player2Id],
                            onSendToArena = { onSendMatchToArena(match) }
                        )
                    }
                }
                if (sfMatches.isNotEmpty()) {
                    BroadcastSectionHeader(title = "SEMIFINALES", tag = "4 → 2", accent = ElectricCyan)
                    sfMatches.forEach { match ->
                        TournamentMatchCard(
                            match = match,
                            player1 = fightersById[match.player1Id],
                            player2 = fightersById[match.player2Id],
                            onSendToArena = { onSendMatchToArena(match) }
                        )
                    }
                }
                if (finalMatches.isNotEmpty()) {
                    BroadcastSectionHeader(title = "GRAN FINAL", tag = "CAMPEÓN", accent = AlertRedBright)
                    finalMatches.forEach { match ->
                        TournamentMatchCard(
                            match = match,
                            player1 = fightersById[match.player1Id],
                            player2 = fightersById[match.player2Id],
                            onSendToArena = { onSendMatchToArena(match) }
                        )
                    }
                }
            } else {
                BroadcastSectionHeader(title = "CRUCES DEL TORNEO", tag = "1VS1")
                matches.forEach { match ->
                    TournamentMatchCard(
                        match = match,
                        player1 = fightersById[match.player1Id],
                        player2 = fightersById[match.player2Id],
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
            initialFormat = if (isGroupsMode) DomainUtils.FORMAT_KING_OF_COURT else activeFormat,
            initialTournamentName = tournamentTitle,
            initialRoomies = DomainUtils.parseIdList(config?.roomiesRosterIds ?: ""),
            initialCalle = DomainUtils.parseIdList(config?.calleRosterIds ?: ""),
            onDismiss = { showRosterSheet = false },
            onConfirm = { fmt, rIds, cIds, name, totalCount ->
                onSetupTournament(fmt, rIds, cIds, name, totalCount)
                showRosterSheet = false
            }
        )
    }

    if (showGroupBuilderSheet) {
        GroupTournamentBuilderSheet(
            fighters = fighters,
            initialTournamentName = tournamentTitle,
            initialTargetCount = targetCount,
            onDismiss = { showGroupBuilderSheet = false },
            onConfirm = { groupedMap, name, chosenTarget ->
                onSetupGroupTournament(groupedMap, name, chosenTarget)
                showGroupBuilderSheet = false
            }
        )
    }

    if (showDetailsDialog) {
        TournamentDetailsDialog(
            currentName = tournamentTitle,
            currentTargetCount = targetCount,
            onDismiss = { showDetailsDialog = false },
            onSave = { newName, newCount ->
                onUpdateTournamentDetails(newName, newCount)
                showDetailsDialog = false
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
            .clip(CutBadgeShape)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) RoyalBlueBright else ArenaBorder,
                shape = CutBadgeShape
            )
            .clickable(onClick = onClick),
        color = if (selected) RoyalBlue.copy(alpha = 0.25f) else ArenaSurfaceElevated,
        shape = CutBadgeShape
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureWhite else TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) ElectricCyan else TextSecondary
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
                if (match.isCompleted) ArenaBorder else RoyalBlueBright.copy(alpha = 0.65f),
                CutCardShape
            ),
        shape = CutCardShape,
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
                    Surface(shape = RoundedCornerShape(4.dp), color = RoyalBlue.copy(alpha = 0.28f)) {
                        Text(
                            text = "FINAL • ${match.scoreSummary ?: ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (canFight) {
                    Surface(shape = RoundedCornerShape(4.dp), color = RoyalBlueBright.copy(alpha = 0.22f)) {
                        Text(
                            text = "LISTO",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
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
                            color = if (match.winnerId == player1?.id && player1 != null) ElectricCyan else TextPrimary,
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
                    color = AlertRedBright,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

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
                            color = if (match.winnerId == player2?.id && player2 != null) ElectricCyan else TextPrimary,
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
                        containerColor = RoyalBlueBright,
                        contentColor = PureWhite
                    ),
                    shape = CutBadgeShape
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
    initialTournamentName: String,
    initialRoomies: List<String>,
    initialCalle: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, List<String>, List<String>, String, Int) -> Unit
) {
    var tournamentName by remember { mutableStateOf(initialTournamentName.ifBlank { "Copa Roomies Arena" }) }
    var perTeamLimit by remember { mutableIntStateOf(4) }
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
    val format by remember { mutableStateOf(initialFormat) }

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
                text = "CONFIGURAR TORNEO ${perTeamLimit} VS. ${perTeamLimit}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = PureWhite
            )

            OutlinedTextField(
                value = tournamentName,
                onValueChange = { if (it.length <= 80) tournamentName = it },
                label = { Text("Nombre del torneo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalBlueBright,
                    unfocusedBorderColor = ArenaBorder,
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedLabelColor = ElectricCyan,
                    unfocusedLabelColor = TextSecondary
                )
            )

            Text(
                text = "JUGADORES POR EQUIPO",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3, 4).forEach { count ->
                    FilterChip(
                        selected = perTeamLimit == count,
                        onClick = {
                            perTeamLimit = count
                            while (selectedRoomies.size > count) selectedRoomies.removeAt(selectedRoomies.lastIndex)
                            while (selectedCalle.size > count) selectedCalle.removeAt(selectedCalle.lastIndex)
                        },
                        label = { Text("${count}v$count (${count * 2})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlueBright,
                            selectedLabelColor = PureWhite,
                            containerColor = ArenaSurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Text(
                text = "TEAM ROOMIES (${selectedRoomies.size}/$perTeamLimit)",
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
                            else if (selectedRoomies.size < perTeamLimit) selectedRoomies.add(fighter.id)
                        },
                        label = { Text("${fighter.name} (L${fighter.level})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoomiesAccent.copy(alpha = 0.25f),
                            selectedLabelColor = PureWhite,
                            containerColor = ArenaSurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Text(
                text = "TEAM CALLE (${selectedCalle.size}/$perTeamLimit)",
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
                            else if (selectedCalle.size < perTeamLimit) selectedCalle.add(fighter.id)
                        },
                        label = { Text("${fighter.name} (L${fighter.level})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CalleAccent.copy(alpha = 0.25f),
                            selectedLabelColor = PureWhite,
                            containerColor = ArenaSurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Button(
                onClick = {
                    val cleanName = tournamentName.trim().ifEmpty { "Copa Roomies Arena" }
                    onConfirm(format, selectedRoomies.toList(), selectedCalle.toList(), cleanName, perTeamLimit * 2)
                },
                enabled = selectedRoomies.isNotEmpty() && selectedCalle.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite),
                shape = CutBadgeShape
            ) {
                Text("CONFIRMAR Y GENERAR LLAVES", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
