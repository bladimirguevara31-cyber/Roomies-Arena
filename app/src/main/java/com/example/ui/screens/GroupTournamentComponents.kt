package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FighterEntity
import com.example.data.GroupStandingRow
import com.example.data.GroupTournamentLogic
import com.example.data.TournamentMatchEntity
import com.example.ui.components.CutBadgeShape
import com.example.ui.components.CutCardShape
import com.example.ui.components.FighterAvatar
import com.example.ui.theme.AlertRedBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GroupStandingsSection(
    standingsByGroup: Map<String, List<GroupStandingRow>>,
    matches: List<TournamentMatchEntity>,
    fightersById: Map<String, FighterEntity>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        standingsByGroup.forEach { (letter, rows) ->
            val groupMatches = matches.filter { GroupTournamentLogic.parseGroupLetter(it.roundName) == letter }
            val completedCount = groupMatches.count { it.isCompleted }
            val allFinished = groupMatches.isNotEmpty() && completedCount == groupMatches.size

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.2.dp,
                        color = if (allFinished) RoyalBlueBright else ArenaBorder,
                        shape = CutCardShape
                    ),
                shape = CutCardShape,
                color = ArenaSurface
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (allFinished) RoyalBlue.copy(alpha = 0.35f) else ArenaSurfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(16.dp)
                                    .background(if (allFinished) ElectricCyan else RoyalBlueBright)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "GRUPO $letter",
                                fontFamily = MontserratFont,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = PureWhite,
                                letterSpacing = 1.sp
                            )
                        }
                        Surface(
                            shape = CutBadgeShape,
                            color = if (allFinished) RoyalBlueBright else PureBlack
                        ) {
                            Text(
                                text = if (allFinished) "TOP 2 CLASIFICADOS" else "$completedCount/${groupMatches.size} PJ",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (allFinished) PureWhite else ElectricCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PureBlack.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("#", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(24.dp))
                        Text("JUGADOR", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.weight(1f))
                        Text("PJ", style = MaterialTheme.typography.labelSmall, color = TextMuted, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                        Text("G", style = MaterialTheme.typography.labelSmall, color = TextMuted, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                        Text("P", style = MaterialTheme.typography.labelSmall, color = TextMuted, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                        Text("PF", style = MaterialTheme.typography.labelSmall, color = TextMuted, textAlign = TextAlign.Center, modifier = Modifier.width(30.dp))
                        Text("DIF", style = MaterialTheme.typography.labelSmall, color = TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(36.dp))
                    }

                    rows.forEachIndexed { idx, row ->
                        val fighter = fightersById[row.playerId]
                        val isTopTwo = idx < 2
                        val highlightColor = if (row.qualified) RoyalBlueBright else if (isTopTwo) RoyalBlue.copy(alpha = 0.16f) else ArenaSurface
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (row.qualified) RoyalBlue.copy(alpha = 0.24f)
                                    else if (isTopTwo) RoyalBlue.copy(alpha = 0.08f)
                                    else ArenaSurface
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(26.dp)
                                    .background(if (isTopTwo) highlightColor else ArenaBorder.copy(alpha = 0.3f))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${idx + 1}",
                                fontFamily = MontserratFont,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = if (isTopTwo) ElectricCyan else TextMuted,
                                modifier = Modifier.width(16.dp)
                            )
                            FighterAvatar(fighter = fighter, size = 26.dp, cornerRadius = 4.dp, borderWidth = 1.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fighter?.name ?: "Jugador",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isTopTwo) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isTopTwo) PureWhite else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (row.qualified) {
                                    Text(
                                        text = "CLASIFICA",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        color = ElectricCyan
                                    )
                                }
                            }
                            Text("${row.played}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                            Text("${row.wins}", style = MaterialTheme.typography.labelLarge, color = PureWhite, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                            Text("${row.losses}", style = MaterialTheme.typography.bodyMedium, color = TextMuted, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                            Text("${row.pointsFor}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.width(30.dp))
                            val diffSign = if (row.diff > 0) "+${row.diff}" else "${row.diff}"
                            Text(
                                text = diffSign,
                                style = MaterialTheme.typography.labelLarge,
                                color = when {
                                    row.diff > 0 -> ElectricCyan
                                    row.diff < 0 -> AlertRedBright
                                    else -> TextSecondary
                                },
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(36.dp)
                            )
                        }
                        if (idx < rows.lastIndex) {
                            HorizontalDivider(color = ArenaBorder.copy(alpha = 0.45f), thickness = 0.6.dp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GroupTournamentBuilderSheet(
    fighters: List<FighterEntity>,
    initialTournamentName: String = "Copa Roomies Arena",
    initialTargetCount: Int = 12,
    onDismiss: () -> Unit,
    onConfirm: (groups: Map<String, List<String>>, tournamentName: String, targetPlayerCount: Int) -> Unit
) {
    var tournamentName by remember { mutableStateOf(initialTournamentName.ifBlank { "Copa Roomies Arena" }) }
    var targetPlayerCount by remember { mutableIntStateOf(initialTargetCount.coerceIn(4, 32)) }

    val selectedIds = remember(fighters) {
        mutableStateListOf<String>().apply {
            val defaultCount = minOf(targetPlayerCount, fighters.size)
            addAll(fighters.take(defaultCount).map { it.id })
        }
    }

    val assignments = remember {
        mutableStateMapOf<String, String>().apply {
            val initial = GroupTournamentLogic.autoDistributeGroups(selectedIds.toList(), shuffle = false)
            initial.forEach { (letter, ids) ->
                ids.forEach { id -> put(id, letter) }
            }
        }
    }

    fun redistribute(shuffle: Boolean) {
        val next = GroupTournamentLogic.autoDistributeGroups(selectedIds.toList(), shuffle = shuffle)
        assignments.clear()
        next.forEach { (letter, ids) ->
            ids.forEach { id -> assignments[id] = letter }
        }
    }

    fun applyTargetCount(newCount: Int) {
        val clamped = newCount.coerceIn(4, 32)
        targetPlayerCount = clamped
        val desiredSelection = minOf(clamped, fighters.size)
        if (selectedIds.size > desiredSelection) {
            val keep = selectedIds.take(desiredSelection)
            selectedIds.clear()
            selectedIds.addAll(keep)
        } else if (selectedIds.size < desiredSelection) {
            val toAdd = fighters.map { it.id }.filterNot { selectedIds.contains(it) }
                .take(desiredSelection - selectedIds.size)
            selectedIds.addAll(toAdd)
        }
        if (selectedIds.size >= 4) {
            redistribute(shuffle = false)
        }
    }

    val groupCount = if (selectedIds.size >= 8) 4 else 2
    val activeLetters = remember(groupCount) {
        GroupTournamentLogic.GROUP_LETTERS.take(groupCount)
    }

    val groupedMap: Map<String, List<String>> = activeLetters.associateWith { letter ->
        selectedIds.filter { id -> assignments[id] == letter }
    }
    val hasValidGroups = selectedIds.size >= 4 && groupedMap.values.all { it.size >= 2 }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = null,
                    tint = RoyalBlueBright,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "CONFIGURAR TORNEO POR GRUPOS",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = PureWhite
                    )
                    Text(
                        text = "Personaliza nombre, cantidad (4–32) y armado de grupos",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }
            }

            // Custom Tournament Name
            OutlinedTextField(
                value = tournamentName,
                onValueChange = { if (it.length <= 80) tournamentName = it },
                label = { Text("Nombre del torneo") },
                placeholder = { Text("Ej. Copa San Agustín Nocturna") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("group_tournament_name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalBlueBright,
                    unfocusedBorderColor = ArenaBorder,
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedLabelColor = ElectricCyan,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = ElectricCyan
                )
            )

            // Custom Target Player Count (Stepper + Quick Presets)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaBorder, CutCardShape),
                shape = CutCardShape,
                color = ArenaSurfaceElevated
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CANTIDAD DE JUGADORES",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                            Text(
                                text = if (targetPlayerCount >= 8) "4 grupos • Top 2 → Cuartos → Final"
                                else "2 grupos • Top 2 → Semifinal → Final",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { applyTargetCount(targetPlayerCount - 1) },
                                modifier = Modifier.testTag("decrease_player_count")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Reducir jugadores", tint = PureWhite)
                            }
                            Text(
                                text = "$targetPlayerCount",
                                fontFamily = MontserratFont,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(
                                onClick = { applyTargetCount(targetPlayerCount + 1) },
                                modifier = Modifier.testTag("increase_player_count")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Aumentar jugadores", tint = PureWhite)
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(4, 6, 8, 10, 12, 16, 20, 24).forEach { preset ->
                            val isSelected = targetPlayerCount == preset
                            FilterChip(
                                selected = isSelected,
                                onClick = { applyTargetCount(preset) },
                                label = { Text(if (preset == 12) "12 ★" else "$preset") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBlueBright,
                                    selectedLabelColor = PureWhite,
                                    containerColor = PureBlack,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }

            if (fighters.size < targetPlayerCount) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (fighters.size < 4) AlertRedBright else RoyalBlueBright.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp),
                    color = if (fighters.size < 4) AlertRedBright.copy(alpha = 0.14f) else RoyalBlue.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (fighters.size < 4) {
                            "Tienes ${fighters.size} jugador(es) registrados. Registra al menos 4 para poder iniciar el torneo."
                        } else {
                            "Meta configurada: $targetPlayerCount jugadores. Tienes ${fighters.size} registrados; puedes arrancar con ${selectedIds.size} ahora o registrar ${targetPlayerCount - fighters.size} más."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        selectedIds.clear()
                        selectedIds.addAll(fighters.map { it.id })
                        if (selectedIds.size >= 4) redistribute(shuffle = false)
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    border = BorderStroke(1.dp, RoyalBlueBright.copy(alpha = 0.7f)),
                    shape = CutBadgeShape
                ) {
                    Text("Todos (${fighters.size})", style = MaterialTheme.typography.labelSmall, color = PureWhite, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { redistribute(shuffle = true) },
                    enabled = selectedIds.size >= 4,
                    modifier = Modifier.weight(1f).height(48.dp),
                    border = BorderStroke(1.dp, ArenaBorder),
                    shape = CutBadgeShape
                ) {
                    Icon(Icons.Filled.Shuffle, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mezclar al azar", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, maxLines = 1)
                }
            }

            Text(
                text = "1. SELECCIONAR PARTICIPANTES (${selectedIds.size}/$targetPlayerCount)",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                fighters.forEach { fighter ->
                    val isSelected = selectedIds.contains(fighter.id)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (isSelected) {
                                selectedIds.remove(fighter.id)
                                assignments.remove(fighter.id)
                            } else if (selectedIds.size < 32) {
                                selectedIds.add(fighter.id)
                            }
                            if (selectedIds.size >= 4) {
                                redistribute(shuffle = false)
                            }
                        },
                        label = { Text(fighter.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlue.copy(alpha = 0.35f),
                            selectedLabelColor = PureWhite,
                            containerColor = ArenaSurfaceElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            if (selectedIds.size >= 4) {
                HorizontalDivider(color = ArenaBorder)
                val bracketDesc = if (groupCount == 4) {
                    "4 grupos → Clasifican 8 (Top 2) → Cuartos → Semifinal → Final"
                } else {
                    "2 grupos → Clasifican 4 (Top 2) → Semifinal → Final"
                }
                Text(
                    text = "2. GRUPOS (Toca un jugador para moverlo de grupo)",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Text(
                    text = bracketDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                val fightersById = fighters.associateBy { it.id }
                activeLetters.forEach { letter ->
                    val members = groupedMap[letter].orEmpty()
                    val groupInvalid = members.size < 2
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (groupInvalid) AlertRedBright else RoyalBlueBright.copy(alpha = 0.65f),
                                CutCardShape
                            ),
                        shape = CutCardShape,
                        color = ArenaSurfaceElevated
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "GRUPO $letter",
                                    fontFamily = MontserratFont,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = PureWhite
                                )
                                Text(
                                    text = "${members.size} jug." + if (groupInvalid) " (mín. 2)" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (groupInvalid) AlertRedBright else ElectricCyan
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                members.forEach { pid ->
                                    val fighter = fightersById[pid]
                                    val nextLetterIdx = (activeLetters.indexOf(letter) + 1) % activeLetters.size
                                    val nextLetter = activeLetters[nextLetterIdx]
                                    Surface(
                                        modifier = Modifier
                                            .clip(CutBadgeShape)
                                            .border(1.dp, ArenaBorder, CutBadgeShape)
                                            .clickable { assignments[pid] = nextLetter },
                                        shape = CutBadgeShape,
                                        color = PureBlack
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = fighter?.name ?: pid,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PureWhite,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Filled.SwapHoriz,
                                                contentDescription = "Mover al Grupo $nextLetter",
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = nextLetter,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ElectricCyan
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val cleanName = tournamentName.trim().ifEmpty { "Copa Roomies Arena" }
                    onConfirm(groupedMap, cleanName, targetPlayerCount)
                },
                enabled = hasValidGroups,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_group_tournament_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlueBright,
                    contentColor = PureWhite
                ),
                shape = CutBadgeShape
            ) {
                Text(
                    text = if (hasValidGroups) "INICIAR TORNEO (${selectedIds.size} JUG.)" else "SELECCIONA AL MENOS 4 JUGADORES",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TournamentDetailsDialog(
    currentName: String,
    currentTargetCount: Int,
    onDismiss: () -> Unit,
    onSave: (newName: String, newTargetCount: Int) -> Unit
) {
    var nameInput by remember(currentName) { mutableStateOf(currentName.ifBlank { "Copa Roomies Arena" }) }
    var countInput by remember(currentTargetCount) { mutableIntStateOf(currentTargetCount.coerceIn(2, 32)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        title = {
            Text(
                text = "Personalizar torneo",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = PureWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 80) nameInput = it },
                    label = { Text("Nombre del torneo") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_tournament_name_input"),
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
                    text = "CANTIDAD DE JUGADORES",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { countInput = (countInput - 1).coerceAtLeast(2) }) {
                        Icon(Icons.Filled.Remove, contentDescription = "Reducir", tint = PureWhite)
                    }
                    Text(
                        text = "$countInput jugadores",
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    IconButton(onClick = { countInput = (countInput + 1).coerceAtMost(32) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Aumentar", tint = PureWhite)
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(4, 6, 8, 12, 16, 20).forEach { preset ->
                        FilterChip(
                            selected = countInput == preset,
                            onClick = { countInput = preset },
                            label = { Text("$preset") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlueBright,
                                selectedLabelColor = PureWhite,
                                containerColor = PureBlack,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nameInput.trim().ifEmpty { "Copa Roomies Arena" }, countInput) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlueBright,
                    contentColor = PureWhite
                ),
                modifier = Modifier.testTag("save_tournament_details_button")
            ) {
                Text("Guardar", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}
